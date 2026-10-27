# AI coding agent guide: DDM

[Index](../README.md) · [Development](DEVELOPMENT.md) · [Validation](VALIDATION.md)

DDM rotates difficulty using fullTime days from one world. Inspect current code instead of treating documentation as an implementation substitute. Follow workspace agent instructions.

| Change | Sources to inspect |
|---|---|
| Keys/defaults/notifications | `src/main/resources/config.yml`, `RotationConfig.load`, `DifficultyRotationManager.broadcastChange` |
| Days/rotation | `DayTracker.pollAndReturnNewDays`, `DifficultyRotationManager.tick/applyCurrentDifficulty` |
| State/migration | `RotationData.load/save`, all save callers, world state |
| Commands/permissions | `plugin.yml`, `StatusCommand`, `DDMPlugin.startPlugin` |
| Lifecycle/scheduler | `DDMPlugin.onEnable/scheduleWorldWait/startPlugin/onDisable` |
| Build/version | `build.gradle.kts`, `settings.gradle.kts`, wrapper, resource processing |

From the root: `rtk proxy .\gradlew.bat build --no-daemon`, then `rtk proxy .\gradlew.bat test --no-daemon` if tests have been added. Use RTK where required by the workspace; otherwise use the wrapper directly. Check actual results in VALIDATION. Java 21, Gradle 8.10.2, Paper API 1.21.1 are build targets, not evidence of a tested runtime support range.

Preserve the immutable configuration snapshot and separation between tracking, rotation, and persistence. FullTime is not wall-clock time. Stored stage indices are zero-based; display indices are one-based. The world must exist before the status executor and tickTask are active. YAML writes are synchronous, with no migration or atomic transaction. There is no world-load listener for immediate reapplication. Synchronous Bukkit scheduling does not establish Folia support.

Before finishing: check all stage validation/fallbacks, first-run, restart, invalid indices, backward/forward time, one/all-world targets, final-stage notifications, and configuration changes with old state. Run the build and distinguish NO-SOURCE from actual tests. Do not change production worlds for testing. Commands update USAGE; keys update CONFIGURATION; state/operations update OPERATIONS and DEVELOPMENT; results/findings update VALIDATION. Areas needing more review include long-to-int day conversion, corrupt progress, malformed sound keys, delayed world loading, and failed saves.
