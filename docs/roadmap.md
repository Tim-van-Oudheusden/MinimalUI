# Roadmap

Where MinimalUI goes after the planned launcher scope. The plan it started from is the decision list (D1 to D22) in
[the MinUI and Cannoli research](research/minui-cannoli-ui.md); it stays there as the record. This page picks up from
it: where the project stands, the next milestone, the one after that, and what is deliberately left off. Every number
below comes from `main`, the GitHub releases or the issues named next to it, as of 2026-12-06.

The owner decides when a milestone is reached. The checklists here are what the evidence should show when they do.

## Where things stand

**The planned scope has shipped.** Every decision point in the research is in the app except three optional ones,
listed under [Deferred](#deferred). The last launcher feature, Export and Import setup (#208), shipped in v0.1.3.

| Release | Published | APK downloads |
| --- | --- | --- |
| v0.1.0 | 2026-10-14 | 9 |
| v0.1.1 | 2026-10-14 | 7 |
| v0.1.2 | 2026-10-19 | 7 |
| v0.1.3 | 2026-10-23 | 13 |
| v0.1.4 | 2026-11-05 | 8 |
| v0.1.5 | 2026-11-14 | 12 |

**Baseline**, to measure the next milestones against:

| Signal | Value |
| --- | --- |
| Stars / forks / watchers | 0 / 0 / 0 |
| Release APK downloads, all releases | 56. One person updating through several releases counts once per release, so fewer phones than that |
| Device reports | 1: a Xiaomi Poco F6, touch only, on v0.1.1 (#173) |
| Device reports from a phone with a hardware keyboard | 0 |
| Store listings | none; held until the owner judges the app mature (#164) |

**Where the work went.** Of the 51 commits on `main` from v0.1.5 (2026-11-14) to 2026-12-06, three change the app's
own code: one fix that logs a press on a removed work profile (#475) and two refactors (#490, #523). The rest are
tests, build and dependency updates, CI, tooling and docs. With the planned scope done and nothing written about what
came next, the hardening work filled the gap.

## Next: Release candidate

**Goal:** the evidence the owner asked for on #164 before a store listing: the app "test driven ... for at least two
weeks so bugs and QA problems can be ironed out". On 2026-10-14 the owner called it "a stable alpha, not a release
candidate". This milestone proposes what a release candidate would have to show.

| Track | Work | Who |
| --- | --- | --- |
| Device reports | Bring the device-report checklist up to date with Export and Import setup, rotation and dark mode, and work apps and clones (#482), so a report answers the questions below | An agent, once the owner labels the issue `ai-fix-requested` |
| Testers | A call for testers among owners of keyboard phones (#501, waiting on the owner's choice) | The owner posts; an agent drafts and tracks replies |
| Updates | Tell release users how to get the next release without checking GitHub by hand (#500) | An agent, once the owner labels the issue `ai-fix-requested` |
| Input | Handle a gamepad's A, B and Select buttons, for Android handhelds (#514). Not an exit criterion: it widens the audience rather than proving the main one | An agent, once the owner labels the issue `ai-fix-requested` |
| Developer verification | Register the package and release key with Google before 2027-03-01, or warn release users (#522, waiting on the owner's choice) | The owner |
| Releases | Cut a patch release once user-visible fixes are waiting on `main` that no release carries, following the contributing guide's [Cutting a release](../CONTRIBUTING.md#cutting-a-release) | The owner tags |

No agent starts these tracks on its own. Hive filed #482, #500 and #514 as roadmap items for someone else to implement,
and none of its agents has taken them up: on 2026-12-07 #482 had waited 14 days with no claim and no pull request.
Claude Code in CI takes an issue when a person labels it `ai-fix-requested` ([`docs/multi-agent.md`](multi-agent.md)); a
label Hive applies does not start it. Label #500 first, since it is an exit criterion and changes only the README
(#529).

**Exit criteria** (a proposal for the owner to edit on #164):

- [ ] The owner has used the latest release as their launcher for at least two weeks.
- [ ] No open bug where a press opens the wrong app, an app cannot be opened, or Import setup loses part of a setup.
- [ ] At least one device report from a phone with a hardware keyboard, on the latest release, listed as **Works** in
  [`DEVICES.md`](../DEVICES.md).
- [ ] That report checks Export and Import setup, so a restore has worked somewhere other than the owner's phone.
- [ ] The README tells a user how to stay on the latest release (#500).
- [ ] Developer verification is decided (#522).

## Then: First store listing

**Goal:** a keyboard-phone owner can find and install MinimalUI from a store, and gets its updates from there.

Nothing on this milestone is decided here. #164 holds the order: IzzyOnDroid first, then F-Droid, with Google Play
optional and last. The store text and screenshots are already in
[`fastlane/metadata/android/`](../fastlane/metadata/android/en-US). #400 holds the registration of the package with
Google. Both stay on hold until the owner lifts them.

## Deferred

These three decision points from the research are left out on purpose. Nobody should start them without an issue the
owner has agreed to.

| Item | Why it waits |
| --- | --- |
| D10: a dedicated font (BPreplay Bold or M PLUS 1 Code) | The system font is decided for now. A bundled font adds APK size and a licence file, and no report so far asks for a different font |
| D14: a brightness and volume overlay | Volume keys already work through Android. System brightness needs the special `WRITE_SETTINGS` access, which conflicts with "no permission that needs your approval" in the README |
| D16: an icon for the selected app | Branding says text over icons. An icon costs loading time and puts more on screen. It mainly helps tell apps with similar names apart, which Rename already allows |
