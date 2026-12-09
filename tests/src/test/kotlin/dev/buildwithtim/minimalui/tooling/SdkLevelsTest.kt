package dev.buildwithtim.minimalui.tooling

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The SDK levels the app builds against. CONTRIBUTING, `docs/testing.md`, `Dockerfile.sandbox` and `ci.yml` name
 * `app/build.gradle.kts` as the place `compileSdk` lives, but `e2e/build.gradle.kts` (#236) declares its own
 * `compileSdk`, `minSdk` and `targetSdk` too. A bump made only in the app would leave the end-to-end tests on the old
 * levels, so a module that declares a level different from the app's fails here (#296).
 *
 * `compileSdk` comes in two forms: `compileSdk = 37`, and AGP 9's block for a minor API level,
 * `compileSdk { version = release(37) { minorApiLevel = 1 } }` (#492). Both read as `major.minor`, so `37` and
 * `release(37)` agree and `37.1` differs from them.
 *
 * `Dockerfile.sandbox` and CONTRIBUTING also install the `compileSdk` platform by name, so the build finds it without
 * downloading it; each must name the app's level.
 */
class SdkLevelsTest {
    private val levels = listOf("compileSdk", "minSdk", "targetSdk")

    private val compileSdkBlock =
        Regex(
            """(?m)^\s*compileSdk\s*\{\s*version\s*=\s*release\((\d+)\)\s*""" +
                """(?:\{\s*minorApiLevel\s*=\s*(\d+)\s*}\s*)?}""",
        )

    /** The values [module]'s build script assigns to each SDK level, by level; levels it never assigns are left out. */
    private fun declared(module: String): Map<String, List<String>> {
        val code =
            Repo
                .read("$module/build.gradle.kts")
                .lines()
                .joinToString("\n") { it.substringBefore("//") }
        return levels
            .associateWith { level ->
                val assigned =
                    Regex("""(?m)^\s*$level\s*=\s*(\S+)\s*$""")
                        .findAll(code)
                        .map { it.groupValues[1] }
                        .toList()
                if (level == "compileSdk") {
                    assigned.map { if (it.all(Char::isDigit)) "$it.0" else it } +
                        compileSdkBlock
                            .findAll(code)
                            .map { "${it.groupValues[1]}.${it.groupValues[2].ifEmpty { "0" }}" }
                } else {
                    assigned
                }
            }.filterValues { it.isNotEmpty() }
    }

    @Test
    fun `the app declares each SDK level once`() {
        val app = declared("app")

        assertEquals(levels.associateWith { 1 }, levels.associateWith { app[it].orEmpty().size })
    }

    @Test
    fun `every module that declares an SDK level declares the app's`() {
        val app = declared("app").mapValues { it.value.single() }
        val others =
            Repo
                .modules()
                .filterNot { it == "app" }
                .associateWith(::declared)
                .filterValues { it.isNotEmpty() }
        assertTrue("e2e declares no SDK level; modules declaring one: ${others.keys}", "e2e" in others)

        val differing =
            others.flatMap { (module, declaredLevels) ->
                declaredLevels.flatMap { (level, values) ->
                    values
                        .filter { it != app[level] }
                        .map { "$module/build.gradle.kts: $level = $it, app/build.gradle.kts has ${app[level]}" }
                }
            }

        assertEquals(emptyList<String>(), differing)
    }

    // A compileSdk bump that leaves the sandbox image or a terminal-installed SDK on the old platform is green in CI,
    // whose runner has its own SDK; Gradle then has to fetch the platform at build time (#542).
    @Test
    fun `the sandbox image and CONTRIBUTING install the app's compileSdk platform`() {
        val compileSdk = declared("app").getValue("compileSdk").single()
        val platform = Regex("""platforms[;/]android-(\d+)(?:\.(\d+))?""")

        val installed =
            mapOf(
                "Dockerfile.sandbox" to Repo.read("Dockerfile.sandbox"),
                "CONTRIBUTING.md" to Repo.read("CONTRIBUTING.md"),
            ).mapValues { (_, text) ->
                platform
                    .findAll(text)
                    .map { "${it.groupValues[1]}.${it.groupValues[2].ifEmpty { "0" }}" }
                    .toList()
            }

        assertEquals(installed.mapValues { listOf(compileSdk) }, installed)
    }
}
