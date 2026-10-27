# DDM development

[Index](../README.md) · [AI guide](AI_GUIDE.md) · [Validation](VALIDATION.md)

## Local build

Use JDK 21 from the `ddm` root with access to Maven Central, the Paper repository, and the Gradle distribution:

```powershell
rtk proxy .\gradlew.bat build --no-daemon
rtk proxy .\gradlew.bat test --no-daemon
```

Unix uses `rtk proxy ./gradlew build --no-daemon` and `rtk proxy ./gradlew test --no-daemon`. RTK follows the original workspace instructions; outside that requirement, invoke the Gradle wrapper directly. The wrapper version is 8.10.2. The artifact is `build/libs/DynamicDifficultyManager-1.0.0.jar`, based on [settings.gradle.kts](../settings.gradle.kts) and [build.gradle.kts](../build.gradle.kts). Paper API 1.21.1-R0.1-SNAPSHOT is compile-only. `processResources` expands `${version}` in `plugin.yml` to project version `1.0.0`; there is no shading.

No test sources/framework, CI, signing, publishing, or release workflow was found. The Java plugin still provides a test task; `NO-SOURCE` is not a passed test case. Recorded results are in VALIDATION. Suggested manual release steps: update the Gradle version value, build, inspect processed metadata, test on server data/world copies, and distribute the JAR. This is not a discovered official automated process.

## Architecture and lifecycle

| Area | Main class/method | Responsibility |
|---|---|---|
| Entry point | [DDMPlugin.onEnable/startPlugin/onDisable](../src/main/java/com/ddm/DDMPlugin.java) | Configuration, data, world lookup, scheduler, command |
| Configuration | [RotationConfig.load](../src/main/java/com/ddm/RotationConfig.java) | Immutable snapshot, Stage/MessageEntry/SoundEntry records, stage validation |
| Persistence | [RotationData.load/save](../src/main/java/com/ddm/RotationData.java) | Three YAML state keys, first-run, getters/setters |
| Day source | [DayTracker.pollAndReturnNewDays](../src/main/java/com/ddm/DayTracker.java) | Integer fullTime day differences, backward time handling |
| Rotation | [DifficultyRotationManager.tick](../src/main/java/com/ddm/DifficultyRotationManager.java) | Accumulate days, loop stages, save, apply, broadcast |
| Command | [StatusCommand.onCommand](../src/main/java/com/ddm/StatusCommand.java) | Display state without changing it |

Enable copies defaults and loads configuration/state snapshots. If the world is unavailable, a synchronous timer checks every 20 ticks. Once found, the timer cancels itself and starts the plugin. `startPlugin` creates DayTracker, initializes first-run state, applies the active stage, schedules ticks with configured delay/period, and installs the `/ddm` executor. There are no event listeners.

Each poll reads world fullTime and updates the day baseline/progress. Once a threshold is crossed, the loop advances the index modulo the number of stages. Data is saved before the final difficulty and notification are applied. Disable cancels tickTask if present and saves state. The waiting timer is not retained in a field for explicit cancellation on disable; its scheduler task belongs to the plugin. There is no configuration reload, cross-server cache, or migration.

All created scheduler tasks are synchronous Bukkit tasks. World reads, difficulty writes, commands, broadcasts, and YAML I/O use that synchronous path. Slow persistence can block the main thread; do not move world access to an asynchronous thread without an appropriate design. There is no `folia-supported` declaration, region/entity scheduler, or Folia verification.

## Extensions and change patterns

Public classes/records and getters exist, but there is no API module, service registration, custom event, or external compatibility promise. `DifficultyRotationManager.config()`/`data()` expose internal objects; do not assume they are stable extension points. No externally verified integration example is available.

To add an option, update the resource and snapshot parser together, then its consumer and CONFIGURATION table. Rotation changes require checking day boundaries, first-run, restart, forward/backward jumps, overflow, save/apply ordering, and saved stages after configuration changes. New commands require metadata, handler, registration, and permission changes. Preserve explicit token substitution and audience behavior in notifications. Run the VALIDATION manual plan only on test worlds.

Glossary: **day** = fullTime/24000 index; **stage** = one difficulty entry and duration; **progress** = days accumulated within the stage; **time-world/source world** = the single world defining time; **apply-all-worlds** = application scope, not an additional time source.
