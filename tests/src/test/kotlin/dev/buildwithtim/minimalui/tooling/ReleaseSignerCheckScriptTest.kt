package dev.buildwithtim.minimalui.tooling

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/**
 * A replaced RELEASE_KEYSTORE_BASE64 secret signs a release that installs over no earlier one, and nothing noticed
 * before the APK was published (#524). `apksigner` is a stub here that prints what the real one prints for `verify
 * --print-certs`, in the forms of build-tools 34 and 37, and refuses any other arguments.
 */
class ReleaseSignerCheckScriptTest {
    private val dir: File = Files.createTempDirectory("release-signer-check").toFile()
    private val apk = dir.resolve("minimalui-v1.0.0.apk").apply { writeText("not read by the stub") }

    @After
    fun cleanUp() {
        dir.deleteRecursively()
    }

    private val releaseDigest = Repo.read(DIGEST_FILE).trim()
    private val otherDigest = "0123456789abcdef".repeat(4)

    /** The four lines apksigner prints for one certificate, each starting with [label]. */
    private fun certificate(
        label: String,
        digest: String,
    ): String =
        """
        $label DN: CN=MinimalUI
        $label SHA-256 digest: $digest
        $label SHA-1 digest: 0123456789abcdef0123456789abcdef01234567
        $label MD5 digest: 0123456789abcdef0123456789abcdef
        """.trimIndent()

    /** build-tools 34 and earlier: "Signer #1 certificate ...", one block per signer. */
    private fun buildTools34(vararg digests: String): String =
        digests
            .mapIndexed { index, digest -> certificate("Signer #${index + 1} certificate", digest) }
            .joinToString("\n")

    /** build-tools 37: "V2 Signer: certificate ..." for one signer, "V2 Signer #1: certificate ..." for several. */
    private fun buildTools37(vararg digests: String): String =
        digests
            .mapIndexed { index, digest ->
                val signer = if (digests.size == 1) "V2 Signer:" else "V2 Signer #${index + 1}:"
                certificate("$signer certificate", digest)
            }.joinToString("\n")

    private val buildTools = listOf(::buildTools34, ::buildTools37)

    /**
     * An executable at [file] that prints [output] (on stderr when [toStderr]) and exits [exitCode] for `verify
     * --print-certs <apk>`, and exits 3 for any other arguments.
     */
    private fun apksigner(
        output: String,
        exitCode: Int = 0,
        toStderr: Boolean = false,
        file: File = dir.resolve("apksigner"),
    ): File =
        file.apply {
            parentFile.mkdirs()
            val redirect = if (toStderr) " >&2" else ""
            writeText(
                "#!/usr/bin/env bash\n" +
                    "[ \"\$#\" -eq 3 ] && [ \"\$1\" = verify ] && [ \"\$2\" = --print-certs ] && " +
                    "[ \"\$3\" = \"${apk.path}\" ] || exit 3\n" +
                    "cat <<'OUTPUT'$redirect\n$output\nOUTPUT\n" +
                    "exit $exitCode\n",
            )
            setExecutable(true)
        }

    private fun check(
        vararg args: String = arrayOf(apk.path),
        env: Map<String, String>,
    ): ScriptResult = runScript("scripts/release-signer-check.sh", *args, env = env)

    /** Runs the check with an `apksigner` that prints [output] and exits [exitCode]. */
    private fun checkSignedBy(
        output: String,
        exitCode: Int = 0,
        toStderr: Boolean = false,
    ): ScriptResult = check(env = mapOf("APKSIGNER" to apksigner(output, exitCode, toStderr).path))

    private fun ScriptResult.error(): String = stdout.lines().single { it.startsWith("::error::") }

    @Test
    fun `passes an APK signed by the release certificate alone`() {
        val outputs =
            buildTools.map { it(arrayOf(releaseDigest)) } + certificate("V3.0 Signer: certificate", releaseDigest)

        for (output in outputs) {
            val result = checkSignedBy(output)

            assertEquals(output + "\n" + result.stdout + result.stderr, 0, result.exitCode)
            assertTrue(result.stdout, releaseDigest in result.stdout)
        }
    }

    // A source stamp is not a signer: Android does not compare it when it installs an update.
    @Test
    fun `reads only the signer certificates, not a source stamp's`() {
        val stamps = listOf("Source Stamp Signer certificate", "Source Stamp Signer: certificate")

        for ((printer, stamp) in buildTools.zip(stamps)) {
            val output = printer(arrayOf(releaseDigest)) + "\n" + certificate(stamp, otherDigest)

            val result = checkSignedBy(output)

            assertEquals(output + "\n" + result.stdout, 0, result.exitCode)
        }
    }

    @Test
    fun `refuses an APK signed by another certificate`() {
        for (printer in buildTools) {
            val result = checkSignedBy(printer(arrayOf(otherDigest)))

            assertEquals(result.stdout, 1, result.exitCode)
            val error = result.error()
            assertTrue(error, otherDigest in error && releaseDigest in error)
            assertTrue(error, "RELEASE_KEYSTORE_BASE64" in error && "docs/runbooks/release-key.md" in error)
        }
    }

    // Android installs an update only when its signers match the installed copy's: a second signer is a mismatch too.
    @Test
    fun `refuses an APK with a second signer that is not the release certificate`() {
        for (printer in buildTools) {
            val result = checkSignedBy(printer(arrayOf(releaseDigest, otherDigest)))

            assertEquals(result.stdout, 1, result.exitCode)
            assertTrue(result.error(), otherDigest in result.error())
        }
    }

    // Without --rotation-min-sdk-version 28, a rotated release still signs Android 9 to 12 with the old key
    // (docs/runbooks/release-key.md, step 4).
    @Test
    fun `refuses a rotation that keeps another certificate for older Android versions`() {
        val android13On = "(minSdkVersion=33, maxSdkVersion=2147483647) certificate SHA-256 digest: $releaseDigest"
        val android9To12 = "(minSdkVersion=24, maxSdkVersion=32) certificate SHA-256 digest: $otherDigest"
        val outputs =
            listOf(
                "Signer $android13On\nSigner $android9To12",
                "V3.1 Signer: $android13On\nV3.0 Signer: $android9To12",
            )

        for (output in outputs) {
            val result = checkSignedBy(output)

            assertEquals(result.stdout, 1, result.exitCode)
            assertTrue(result.error(), otherDigest in result.error())
        }
    }

    @Test
    fun `refuses an APK that apksigner names no signer for`() {
        val result = checkSignedBy("Verifies")

        assertEquals(result.stdout, 1, result.exitCode)
        assertTrue(result.error(), "no signer" in result.error())
        assertTrue(result.stdout, "Verifies" in result.stdout)
    }

    // apksigner prints DOES NOT VERIFY and why (an unsigned or tampered APK) on stderr, and exits 1.
    @Test
    fun `refuses an APK that apksigner does not verify, with apksigner's reason`() {
        val result =
            checkSignedBy("DOES NOT VERIFY\nERROR: Missing META-INF/MANIFEST.MF", exitCode = 1, toStderr = true)

        assertEquals(result.stdout, 1, result.exitCode)
        assertTrue(result.error(), apk.path in result.error())
        assertTrue(result.stdout, "ERROR: Missing META-INF/MANIFEST.MF" in result.stdout)
    }

    // A GitHub-hosted runner has no apksigner on PATH; its SDK holds one per build-tools version.
    @Test
    fun `without APKSIGNER, runs the newest build-tools' apksigner under ANDROID_HOME`() {
        val sdk = dir.resolve("sdk")
        apksigner(buildTools34(otherDigest), file = sdk.resolve("build-tools/9.0.0/apksigner"))
        apksigner(buildTools37(releaseDigest), file = sdk.resolve("build-tools/10.0.0/apksigner"))

        val result = check(env = mapOf("APKSIGNER" to "", "ANDROID_HOME" to sdk.path))

        assertEquals(result.stdout + result.stderr, 0, result.exitCode)
    }

    @Test
    fun `exits 2 when there is no apksigner`() {
        val sdk = dir.resolve("empty-sdk").apply { mkdirs() }

        val result = check(env = mapOf("APKSIGNER" to "", "ANDROID_HOME" to sdk.path))

        assertEquals(result.stdout, 2, result.exitCode)
        assertTrue(result.error(), "apksigner" in result.error())
    }

    @Test
    fun `exits 2 without exactly one APK argument`() {
        val env = mapOf("APKSIGNER" to apksigner(buildTools37(releaseDigest)).path)

        for (args in listOf(emptyArray(), arrayOf(apk.path, apk.path, apk.path))) {
            val result = check(*args, env = env)

            assertEquals(result.stdout, 2, result.exitCode)
            assertTrue(result.stderr, result.stderr.startsWith("usage: release-signer-check.sh APK [DIGEST_FILE]"))
        }
    }

    @Test
    fun `checks against the digest in the file given after the APK`() {
        val digestFile = dir.resolve("other.sha256").apply { writeText("$otherDigest\n") }
        val env = mapOf("APKSIGNER" to apksigner(buildTools37(otherDigest)).path)

        val result = check(apk.path, digestFile.path, env = env)

        assertEquals(result.stdout + result.stderr, 0, result.exitCode)
    }

    // A truncated or uppercase digest would match no signer and fail every release, for the wrong reason.
    @Test
    fun `exits 2 when the digest file does not hold one lowercase SHA-256 digest`() {
        val env = mapOf("APKSIGNER" to apksigner(buildTools37(releaseDigest)).path)
        val contents =
            listOf("", releaseDigest.dropLast(1), releaseDigest.uppercase(), "$releaseDigest\n$releaseDigest")

        for (text in contents) {
            val digestFile = dir.resolve("digest.sha256").apply { writeText(text) }

            val result = check(apk.path, digestFile.path, env = env)

            assertEquals(text, 2, result.exitCode)
            assertTrue(result.stdout, digestFile.path in result.error())
        }
        assertEquals(2, check(apk.path, dir.resolve("missing.sha256").path, env = env).exitCode)
    }

    private companion object {
        const val DIGEST_FILE = ".github/release-signing-certificate.sha256"
    }
}
