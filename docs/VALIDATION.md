# DDM validation and findings

## 2.0.0, 2026-12-24

Clean build passed with Java 25, Gradle 9.2.1 and Paper API `26.4.build.60-alpha`. No automated tests ran (`test NO-SOURCE`). Verified the packaged version and `api-version: 26.4`. No live Paper test.

[Index](../README.md) · [Development](DEVELOPMENT.md) · [Operations](OPERATIONS.md)

The following results are translated from the existing documentation and record checks on **26 October 2026**. Translation does not rerun these tests.

## Recorded checks

| Type | Result and evidence limits |
|---|---|
| Static review | Six Java files, configuration/metadata resources, Gradle/settings/wrapper reviewed; `/ddm`, one permission, and all keys cross-checked with parser/consumers. Old documentation and `.md`/`.mdx` build copies were not used in that review |
| Initial build | `rtk proxy .\gradlew.bat build --no-daemon` succeeded after an initially blocked download; compilation used UP-TO-DATE output |
| Forced rebuild | `rtk proxy .\gradlew.bat build --rerun-tasks --no-daemon` succeeded in 18 seconds; compileJava, processResources, and jar ran |
| Automated tests | The build's test task reported `NO-SOURCE`; no test cases were found. No separate test task was run |
| Artifact | `build/libs/DynamicDifficultyManager-1.0.0.jar` found after the build |
| Minecraft runtime | No server was started; time changes, worlds, and notifications were not tested directly |
| Documentation | Local links, key coverage, and structural consistency checked only for newly written files |

## Manual test plan, not executed

Use a separate world/server and an initial backup. The vanilla commands below require administrator access; do not run them on production worlds.

| Scenario | Steps and checks |
|---|---|
| First-run | Without prior state: EASY, stage 1/3, progress 0; difficulty applied at startup |
| Day boundary | In the test source world, run `/time add 24000`, wait for the poll, then `/ddm`. With defaults, three added days from first-run advance to NORMAL |
| Multiple stages | On a clean copy, add several days at once; progress is calculated and only the final stage is announced |
| Backward time | Record progress, move fullTime backward in the test environment, confirm baseline changes without reducing progress; move forward and observe counting |
| Restart | Stop normally, inspect the three state keys, restart, and match stage/progress |
| World scope | Compare apply-all-worlds true/false; load a new world after startup and observe the absence of immediate world-load application |
| Delayed world | Use a source name not yet loaded; check waiting log, load world, and confirm timer activation and command registration |
| Configuration validation | Interval <1, invalid difficulty, days 0/non-integer, empty list; check warnings/fallbacks |
| Notifications | Enable each channel, check placeholders/title timings, single action bar, all-player audience |
| Invalid state | Only on a stopped copy, test out-of-range indices and unusual progress; back up before editing |
| Permission/console | Player and console `/ddm`, denied node through a permission manager, `reload` argument still shows status |
| Save failure | On an isolated copy, simulate an unwritable folder and inspect errors without assuming successful persistence |

## Separate code findings, not fixed

1. [DifficultyRotationManager.tick](../src/main/java/com/ddm/DifficultyRotationManager.java) casts `long newDays` to int and adds it to int progress. Very large fullTime jumps may overflow. There is no validation for negative or excessively large progress from `data.yml`.
2. Sound uses `Key.key` without load-time validation or a local broadcast catch. A malformed key may fail the task invocation after state is saved. Scheduler behavior after the exception needs runtime testing.
3. `apply-all-worlds` only iterates worlds loaded at application time; there is no listener for new worlds. Status reports internal stages, not actual world difficulty. External changes can make them differ until the next application.
4. Moving time backward updates the baseline. Advancing again can recount previously traversed days from that new baseline. A comment about preventing double-counting is not a behavioral guarantee; the documentation follows [DayTracker](../src/main/java/com/ddm/DayTracker.java).
5. [RotationData.save](../src/main/java/com/ddm/RotationData.java) catches IOException without returning status. Callers can continue applying/broadcasting or print `Data rotasi disimpan.` even when saving failed. No atomic replacement, automatic backup, or schema migration was found.

Runtime server/world behavior, cross-version/Folia compatibility, and the project license remain unconfirmed. No code, runtime configuration, or dependencies were changed for the documentation task.
