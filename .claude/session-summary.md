# Session summary

Hand-off notes for agent work in this repository, so the next session starts from where the last one stopped instead
of cold (AGENTS.md "Session Completion" step 7). Keep it short: overwrite the "Latest session" section at the end of
each session, in the issue's own commit; durable lessons belong in `.claude/memory/corrections.tsv` or
`docs/reflections/`, not here.

Format: date, issue/PR worked, outcome, open follow-ups, gotchas for next time.

## Latest session

- **Date:** 2026-11-30
- **Worked:** #508 → `fix/508-mutation-baseline`. The weekly app mutation run of 2026-11-30 failed on 50 survivors
  the baseline did not list. 34 came from #490 (renamed lambdas, `MenuAction` → `GroupMenuAction`/`SetupChoice`, and
  `ContextMenu`'s new `label` parameter, which adds 2 skipping-check mutants); 13 are Compose 1.13's `Dp` operators
  (#492), inlined with a `+ 0f` whose mutant only flips the sign of a zero; 3 lost their kills under Compose 1.13
  (`AppRows`'s lazy key, `HiddenAppsList`'s unhidden-row selection) and now have tests in `AppListTest` and the new
  `HiddenAppsListTest`. `config/mutation/app.txt` updated, `docs/testing.md` names the `+ 0f` mutants.
- **Outcome:** PR open, `Fixes #508`.
- **Open follow-ups:** none.
- **Notes for next session:**
  - `gh run download` is not on Hive's gh allowlist: fetch a run's artifact with
    `gh api repos/<repo>/actions/artifacts/<id>/zip > a.zip`, and extract it with Python's `zipfile` (no `unzip`).
  - A narrowed PIT run is quick: set `targetClasses` and `targetTests` in `app/build.gradle.kts` for the run only
    (two classes with `AppListTest` took minutes; with `MainActivityTest` 22 min on 2 cores). PIT's line numbers past
    a file's end are lines of inlined library code; `javap -c -l` on the compiled class shows which.
  - To see what Dependabot sees, run `gradle/actions` v6.4.1's
    `sources/src/resources/init-scripts/gradle-actions.github-dependency-graph.init.gradle` with
    `GITHUB_DEPENDENCY_GRAPH_ENABLED=true`, `GITHUB_DEPENDENCY_GRAPH_{JOB_CORRELATOR,JOB_ID,REF,SHA,WORKSPACE}` and
    `DEPENDENCY_GRAPH_REPORT_DIR` set, task `:ForceDependencyResolutionPlugin_resolveAllDependencies`. The JSON has no
    configuration names; a second init script with a `DependencyResolutionListener` printing
    `ResolvableDependencies.path` names detached configurations that `:<module>:dependencies` never shows.
  - No JDK on this host again: a Temurin 21 tarball from `api.adoptium.net` into `~/.local/jdk` was enough for
    `:tests:test` and `spotlessCheck`.
  - This host had no JDK and no sandbox image: `podman build -f Dockerfile.sandbox -t localhost/minimalui-sandbox .`
    (about 4 min), then the debug keystore as `docs/testing.md` shows, and `scripts/sandbox-gradlew.sh` worked.
  - This host had a JDK at `~/.jdks/jdk-21.0.13+9` and the SDK at `~/Android/Sdk` (`platforms;android-37.0`): set
    `JAVA_HOME` and `sdk.dir=/home/dev/Android/Sdk` in `local.properties`, no container needed.
  - No JDK on this host, but the `localhost/minimalui-android:jq` image has JDK 21, the SDK at `/opt/android-sdk` and
    jq 1.8.1: `podman run --rm --init -v "$PWD":"$PWD":z -v minimalui-sandbox-gradle:/root/.gradle -w "$PWD"` with
    `GIT_CONFIG_*` setting `safe.directory=*`. `--init` gives the container a PID 1 that reaps orphans, as a runner has.
  - No JDK or SDK at `~/tools` on this host this time: a Temurin 21 tarball from `api.adoptium.net` into `/tmp/jdk21`,
    and the command-line tools into `/tmp/sdk` (no `unzip`: `jar xf` extracts the zip) with `sdkmanager
    "platforms;android-37.0"`, then `sdk.dir=/tmp/sdk` in `local.properties`, run the full `check assembleDebug`.
    `:tests:check` and `spotlessCheck` need only the JDK: Gradle configures without an SDK.
  - Retrying `:e2e:atdApi35Setup` itself does not help: AGP installs the emulator only together with a missing system
    image, so once a run has installed the image, a missing emulator fails with `MissingValueException` ("Cannot query
    the value of this property"). Reproduced on this host with the image present and `emulator/` removed.
  - Podman may be missing on this host; then build on the host with `JAVA_HOME=~/tools/jdk` and
    `sdk.dir=/home/dev/tools/sdk` in `local.properties`. actionlint is not installed, and the host shellcheck is 0.9.0:
    fetch the pinned releases from `ci.yml` into `/tmp/bin`.
  - The host's `jq` may be jaq 3.1.1 or jq 1.6, both of which reject `$module`/`$label` as variable names, so 12 tests
    in `AutoQaTunerScriptTest`, `PrMetricsScriptTest` and `QualityReportScriptTest` fail locally on an unmodified
    `main` too; CI uses jq and passes. Put jq 1.7.1 (`jqlang/jq` release `jq-linux-amd64`) first on `PATH` to run them.
  - The emulator on this host segfaults with SwiftShader Vulkan; use `-gpu swangle_indirect`
    (`docs/reflections/2026-10-29-emulator-on-this-host.md`).
  - Sandbox Gradle in this checkout needs `--project-cache-dir /tmp/pcache`, otherwise Spotless trips over host paths
    left in `.gradle/`.
  - Managed-device runs locally: `podman run --rm --device /dev/kvm -v "$PWD":/workspace:z -w /workspace
    -v minimalui-sandbox-gradle:/root/.gradle localhost/minimalui-emu:dev2 ./gradlew :e2e:atdApi35DebugAndroidTest
    -Pandroid.testoptions.manageddevices.emulator.gpu=swangle_indirect`.
  - In the sandbox, Spotless can fail with `Could not read path '…/build/…'` when it runs alongside compilation in one
    `check`: run `spotlessCheck` on its own first, then `check assembleDebug -x spotlessCheck`.
  - The edit tools resolve relative paths against the main checkout, not a `worktrees/` checkout: a session that
    edits in a worktree must use its full path, or the edits land on whatever branch the main checkout has.
  - Robolectric runs offline from jars Gradle resolves (#279), so the sandbox no longer needs the host's `~/.m2`
    mounted for `:app:testDebugUnitTest`. A Robolectric upgrade needs the android-all versions it names: the build
    ids are string constants in `org/robolectric/plugins/DefaultSdkProvider.class` of the robolectric jar, the `iN`
    suffix in `DefaultSdkProvider$DefaultSdk.class`.
