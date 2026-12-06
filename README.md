<div align="center">

<img src="docs/brand/banner/readme-banner.svg" alt="MinimalUI: a minimal Android launcher for keyboard-centric phones">

[Download](https://github.com/Tim-van-Oudheusden/MinimalUI/releases/latest) · [Introduction video](https://youtu.be/pnP0TemZbZI) ·
[Devices](DEVICES.md) · [Project page](https://buildwithtim.dev/projects/minimal-android-launcher)

[![CI](https://github.com/Tim-van-Oudheusden/MinimalUI/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Tim-van-Oudheusden/MinimalUI/actions/workflows/ci.yml)
[![Coverage gate](https://github.com/Tim-van-Oudheusden/MinimalUI/actions/workflows/coverage-gate.yml/badge.svg?branch=main)](https://github.com/Tim-van-Oudheusden/MinimalUI/actions/workflows/coverage-gate.yml)
[![Latest release](https://img.shields.io/github/v/release/Tim-van-Oudheusden/MinimalUI?include_prereleases)](https://github.com/Tim-van-Oudheusden/MinimalUI/releases/latest)
[![Android 9+](https://img.shields.io/badge/Android-9%2B%20(API%2028)-3DDC84?logo=android&logoColor=white)](#requirements)
[![Licence](https://img.shields.io/github/license/Tim-van-Oudheusden/MinimalUI)](LICENSE)
[![Last commit](https://img.shields.io/github/last-commit/Tim-van-Oudheusden/MinimalUI)](https://github.com/Tim-van-Oudheusden/MinimalUI/commits/main)

</div>

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1_home.png" width="190" alt="The home screen: two favourites marked with a star, two recently used apps, then every app in alphabetical order, with the status pill at the top and MENU and OPEN hints at the bottom">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2_filter.png" width="190" alt="Typing ca filters the list to Calculator, Calendar and Camera">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3_app_menu.png" width="190" alt="The app menu for Calendar: App info, Uninstall, Add to favourites, Add to collection, Add to group, Rename, Hide and Clear recently used">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4_settings.png" width="190" alt="MinimalUI settings: Clock On, Battery percentage On, Recently used 3, Export setup, Import setup, Hidden apps and About">
</p>

## Status

Early development: the [latest release](https://github.com/Tim-van-Oudheusden/MinimalUI/releases/latest) is a 0.x
version. No phone is listed as supported until it has been tested on one: [`DEVICES.md`](DEVICES.md) lists the phones
reported so far and how to report yours. Today the launcher shows your favourites, the apps you opened last and then
every app in alphabetical order, with collections of your own and groups by category. It hides Android's status bar
and shows its own pill in the top-right corner instead: Wi-Fi (when connected), battery level and the time.

## About

A minimal Android launcher for keyboard-centric phones, such as those from Zinwa, Clicks and Unihertz. Inspired by
[MinUI](https://github.com/shauninman/MinUI) and [Cannoli](https://github.com/CannoliHQ/cannoli): a plain list of
apps, driven entirely by keys.

[![MinimalUI introduction video on YouTube](https://img.youtube.com/vi/pnP0TemZbZI/maxresdefault.jpg)](https://youtu.be/pnP0TemZbZI)

Watch the [introduction video](https://youtu.be/pnP0TemZbZI) on YouTube.

- **Keyboard first.** Every action has a key, and the bottom row of each screen names the keys that work there. Touch
  works too, but is never needed.
- **One list.** Favourites, then the apps you opened last, then every app in alphabetical order. Type to filter it.
- **Collections and groups.** Named lists of apps in your own order, and groups by the category each app declares, with
  work-profile apps in a group of their own.
- **Your names, your list.** Rename or hide any app; hidden apps stay findable by typing their name.
- **Less on screen.** Black and white, no icons, no transition animations. A small pill replaces Android's status bar
  with Wi-Fi, battery and the time.
- **Offline.** No internet permission, and no permission that needs your approval.
  If a press or an import fails, `adb logcat -s MinimalUI` shows why; the log stays on the device.

## Requirements

Android 9 (API 28) or newer. A hardware keyboard or D-pad is the intended input; touch also works.

## Installing

Pick one:

- **Download a release.** [Releases](https://github.com/Tim-van-Oudheusden/MinimalUI/releases) lists every published
  version with `minimalui-v<version>.apk` attached; no GitHub account is needed. Open the file on the phone and allow
  installs from that source, or run `adb install minimalui-v<version>.apk`. A release installs over an earlier one and
  keeps your settings. A debug build (the next two options) is signed with a different key, so uninstall it first;
  that erases your favourites, collections, renames, hidden apps, groups and settings unless you first save them with
  **Export setup** in MinimalUI settings, to bring them back with **Import setup**
  ([Where your setup is kept](docs/usage.md#where-your-setup-is-kept)).
- **Download a CI build.** Every CI run on GitHub uploads a debug APK of the latest code as the `minimalui-debug-apk`
  artifact, kept for 14 days. Open a recent run of the `CI` workflow under the repository's **Actions** tab (you must
  be signed in to GitHub), download the artifact, unzip it, and install `app-debug.apk` on the phone. You can do this
  with `adb install app-debug.apk`, or by opening the file on the phone and allowing installs from that source.
- **Build from source.** Follow [Getting started](CONTRIBUTING.md#getting-started) in `CONTRIBUTING.md`, then run
  `./gradlew installDebug` with the phone connected. No phone at hand? [Running it in an emulator on
  Linux](CONTRIBUTING.md#running-it-in-an-emulator-on-linux) sets one up.

**Keeping up to date.** The app has no internet permission, so it can't tell you about a new release. To find out,
watch the repository on GitHub (**Watch**, then **Custom**, then **Releases**; this needs a GitHub account), or follow
the [releases feed](https://github.com/Tim-van-Oudheusden/MinimalUI/releases.atom) in a feed reader (no account
needed). To update, install the new release over the old one.

**Check the download.** Every release so far is signed with the same certificate, whose SHA-256 digest is:

```text
8c6a340f653f3e481059c2a84b53462735bbf1c659b9ed2ccd45935839306fb2
```

To check an APK against it, use `apksigner` from the Android SDK build-tools:

```bash
apksigner verify --print-certs minimalui-v<version>.apk | grep 'certificate SHA-256'
```

The [release key runbook](docs/runbooks/release-key.md) says more about the key.

## Making it your home screen

After installing, choose MinimalUI as the default home app. On most phones the setting is under **Settings → Apps →
Default apps → Home app**; the exact wording varies by manufacturer.

To switch back, open **Settings** from the MinimalUI list (MinimalUI keeps it in the list for this) and choose
another home app in the same place.

## Keys

The bottom row of every screen is a hint row, as in MinUI: it names the keys that work on the screen and the selected
row by their glyphs, `⏎` Enter, `⎋` Esc (or Back), `☰` Menu and `⌫` Backspace, with what each does, for example
`☰ MENU` on the left and `⏎ OPEN` on the right of the home screen, `⌫ DELETE` while filtering, `⎋ BACK  ⏎ OPEN` in
a list opened from it and `⎋ CANCEL  ⏎ SAVE` in the text editor. Tapping a hint does the same as pressing its key, so
the keys also work by touch. Screens narrower than 320 dp show only the right-hand hints.

| Key                                  | Action                                                                        |
| ------------------------------------ | ----------------------------------------------------------------------------- |
| Up / Down (arrows, D-pad)            | Move one row. A fresh press past either end wraps around; holding stops there |
| Left / Right (arrows, D-pad)         | Turn a page, stopping at the first or last app                                |
| Left / Right in settings             | Change the highlighted setting to its previous / next value, wrapping around  |
| Enter, Space or D-pad centre         | Open the highlighted app, collection, group or list; in a menu, do the action |
| Enter in settings                    | Change the highlighted setting to its next value; on a link row, open it      |
| Enter in Hidden apps                 | Unhide the highlighted app                                                    |
| Menu, or hold Enter / Space / centre | Open the highlighted app's or group's menu (touch: long-press it)             |
| Letters, digits, Backspace           | Filter the home screen; in the text editor, type the name                     |
| Enter in the text editor             | Save the name (Esc or Back cancels)                                           |
| Back or Esc                          | Close the open list, one at a time; does nothing on the home screen           |
| Home                                 | Close every open list and return to the top of the home screen                |

How each screen behaves (the home screen's blocks, the app menu, renaming, hiding, collections, groups, work apps, app
clones and MinimalUI's own settings) is described in [`docs/usage.md`](docs/usage.md).

## Tech stack

- **App:** Kotlin, Jetpack Compose with Material 3, AndroidX Activity
- **Modules:** `app` (the Android shell and Compose UI), `core` (plain Kotlin/JVM logic, no Android dependencies),
  `e2e` (end-to-end tests on an emulator), `pitest-compose` (a PIT plugin for `app`'s mutation run that filters the
  Compose compiler's mutants), `tests` (tests over the CI workflows and scripts)
- **Build:** Gradle with the Kotlin DSL and a version catalog (`gradle/libs.versions.toml`), Android Gradle Plugin, JDK 21
- **Testing:** JUnit, Robolectric with Compose UI tests on the JVM (no emulator), UiAutomator end-to-end tests on a
  Gradle Managed Device emulator, Kover coverage floors
- **CI/CD:** GitHub Actions, GitHub Releases for signed APKs, Dependabot

## Architecture

```mermaid
flowchart LR
  subgraph android["Android"]
    pm["PackageManager<br/>LauncherApps"]
    system["Battery, network,<br/>clock broadcasts"]
    picker["File picker<br/>(setup export, import)"]
  end

  subgraph app["app: Android shell"]
    activity["MainActivity, LauncherState,<br/>AppActions: keys, screens, intents"]
    watcher["StatusWatcher"]
    stores[("Stores<br/>SharedPreferences")]
    ui["ui/<br/>Compose lists, menus,<br/>status pill, hint row"]
  end

  core["core: plain Kotlin<br/>ordering, filtering, groups,<br/>navigation, menus, settings,<br/>setup file"]

  pm -->|"installed apps"| activity
  system --> watcher -->|"status pill"| activity
  activity <-->|"favourites, recents, names,<br/>hidden apps, groups, settings"| stores
  activity <-->|"state and keys in,<br/>rows, hints, next screen out"| core
  activity --> ui
  activity -->|"open, App info, Uninstall"| pm
  activity <-->|"setup file"| picker
```

Everything that can be decided without the Android framework lives in `core` and is tested with plain JUnit; `app` reads
from Android, keeps state and renders it.

```mermaid
flowchart LR
  pr["Pull request"] --> ci["CI: test, lint,<br/>assembleDebug"]
  ci --> artifact["Debug APK artifact<br/>(14 days)"]
  pr -->|"merge"| main["main"]
  main -->|"new versionName"| release["Release workflow"]
  release --> gh["GitHub Release<br/>signed minimalui-vX.Y.Z.apk"]
```

`main` changes only through pull requests whose required checks pass (an admin can bypass them on a pull request; see
[CONTRIBUTING.md](CONTRIBUTING.md)). A merge that raises `versionName` in
`app/build.gradle.kts` publishes a release signed with the release key; see [Releasing](CONTRIBUTING.md#releasing).

## Building from source

Prerequisites: JDK 21 and the Android SDK, set up as in [Getting started](CONTRIBUTING.md#getting-started). Gradle itself
comes with the wrapper.

```bash
git clone https://github.com/Tim-van-Oudheusden/MinimalUI.git
cd MinimalUI
./gradlew installDebug   # build and install on the connected phone
```

| Command | What it does |
| --- | --- |
| `./gradlew assembleDebug` | Debug APK at `app/build/outputs/apk/debug/app-debug.apk` |
| `./gradlew installDebug` | Builds the debug APK and installs it on the connected phone or emulator |
| `./gradlew test` | Unit tests of every module: `core`, `app` (Robolectric) and `tests` |
| `./gradlew :e2e:atdApi35DebugAndroidTest` | End-to-end tests on an emulator Gradle starts itself; needs KVM ([End-to-end tests](docs/testing.md#end-to-end-tests)) |
| `./gradlew lint` | Android lint, with warnings as errors |
| `./gradlew :core:koverXmlReport` | Coverage report the coverage gate checks (also `:app:koverXmlReport`) |
| `./gradlew :core:pitest` | Mutation report the mutation check reads (also `:app:pitestDebug`; [Mutation testing](docs/testing.md#mutation-testing)) |
| `./gradlew :app:testDebugUnitTest -PstoreScreenshots` | Regenerates the screenshots above, without a phone or emulator |
| `./gradlew assembleRelease` | Release APK, signed only when the release key is passed in ([Releasing](CONTRIBUTING.md#releasing)) |

CI runs `./gradlew check assembleDebug` on every pull request. No phone? [Running it in an emulator on
Linux](CONTRIBUTING.md#running-it-in-an-emulator-on-linux) sets one up.

## Documentation

| Document | Covers |
| --- | --- |
| [`docs/usage.md`](docs/usage.md) | Every screen in detail: the home screen, menus, collections, groups, work apps, app clones, settings, where your setup is kept |
| [`DEVICES.md`](DEVICES.md) | Phones MinimalUI has been tried on, and how to report yours |
| [`docs/roadmap.md`](docs/roadmap.md) | Where the project stands, the next milestones and what is deferred |
| [`CONTRIBUTING.md`](CONTRIBUTING.md) | Setup, emulator, project layout, workflow, quality gates, releasing |
| [`docs/testing.md`](docs/testing.md) | Where each test runs, coverage floors, quality reports, store screenshots |
| [`docs/risk-tiers.md`](docs/risk-tiers.md) | How pull requests are classified by risk |
| [`docs/metrics/README.md`](docs/metrics/README.md) | Quality, coverage and agent-work metrics |
| [`docs/multi-agent.md`](docs/multi-agent.md) | How the Hive agents, Claude Code and local agents share issues, branches and reviews |
| [`docs/agent-tasks/README.md`](docs/agent-tasks/README.md) | Tracing agent changes back to their issues, and issues forward to their changes |
| [`docs/ai-ops-runbook.md`](docs/ai-ops-runbook.md) | Monitoring agent work and debugging stuck or misbehaving agents |
| [`SECURITY.md`](SECURITY.md) | Supported versions and how to report a vulnerability privately |
| [`docs/security/SECURITY-AI.md`](docs/security/SECURITY-AI.md) | Security model for AI agents in this repository |
| [`docs/research/minui-cannoli-ui.md`](docs/research/minui-cannoli-ui.md) | Research on the MinUI and Cannoli interfaces |
| [`BRANDING.md`](BRANDING.md) | Name, voice, colours and type |
| [`docs/brand/README.md`](docs/brand/README.md) | Icon, wordmark, banners, social images and poster |
| [`fastlane/metadata/android/`](fastlane/metadata/android/en-US) | Store listing for F-Droid, IzzyOnDroid and Google Play |

## Contributing

See [`CONTRIBUTING.md`](CONTRIBUTING.md) for setup, project layout and the quality gates. AI agents follow
[`AGENTS.md`](AGENTS.md).

Participation in this project is governed by the [Code of Conduct](CODE_OF_CONDUCT.md).

## Acknowledgments

- [MinUI](https://github.com/shauninman/MinUI) by Shaun Inman, for the one-list interface, the inverted selection and
  the hint row.
- [Cannoli](https://github.com/CannoliHQ/cannoli), which brought MinUI's experience to Android as a retro gaming setup,
  for its Android take on the status pill, the settings list and launching apps without a transition.

## Contact

- [GitHub](https://github.com/Tim-van-Oudheusden)
- [LinkedIn](https://www.linkedin.com/in/tim-van-oudheusden)
- [buildwithtim.dev](https://buildwithtim.dev)

## Licence

| Path | Licence |
| --- | --- |
| Code and everything not listed below | [GNU General Public License v3.0](LICENSE) |
| `docs/brand/` and its copies in `fastlane/metadata/android/en-US/images/` | [GPL-3.0](LICENSE); the outlined text is [Roboto](https://github.com/googlefonts/roboto-2), © Google, Apache License 2.0 |
