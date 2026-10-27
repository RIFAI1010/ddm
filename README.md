# DynamicDifficultyManager (DDM)

A Paper plugin that automatically changes difficulty as Minecraft days pass. The default cycle is **EASY for 3 days → NORMAL for 2 days → HARD for 1 day**, then repeats. Progress is saved so the cycle can continue after a restart.

Build target: **Paper API 1.21.1 and Java 21**. See [validation notes](docs/VALIDATION.md) for compatibility and testing limits. [Original Indonesian documentation](docs-id/README.md).

## Minecraft server setup

1. Build the plugin using the steps below, stop the server, and copy `build/libs/DynamicDifficultyManager-1.0.0.jar` to `plugins/`.
2. Prepare `plugins/DynamicDifficultyManager/config.yml` from the [default configuration](src/main/resources/config.yml), then adjust these settings.
3. Start the server and look for `DynamicDifficultyManager aktif!`. The plugin immediately applies the active stage's difficulty.

| Setting | Purpose |
|---|---|
| `time-world` | World used to count days; defaults to `world` |
| `apply-all-worlds` | Apply difficulty to all loaded worlds; defaults to `true` |
| `stages` | Difficulty sequence and number of days for each stage |
| `messages` | Chat, title, subtitle, action bar, and sound notifications |

Use `/ddm` to see the stage, progress, and remaining days. It is available to players and console through `ddm.status` (granted to all players by default). Configuration changes require a **server restart**; there is no reload command.

Days are based on Minecraft time in the source world, not calendar days. See the [usage guide](docs/USAGE.md) for sleeping and time changes.

## Local development setup

Install **JDK 21**, clone the repository, and build from its root. The Gradle wrapper is included; no separate Gradle installation is needed.

```powershell
git clone https://github.com/RIFAI1010/ddm.git
cd ddm
.\gradlew.bat build --no-daemon
```

On Linux/macOS, use `./gradlew build --no-daemon`. If your workspace requires RTK, prefix commands with `rtk proxy`.

Output: `build/libs/DynamicDifficultyManager-1.0.0.jar`. Use a test server and world when trying time or difficulty changes. The build includes the test task, but no automated test cases are present.

## Detailed documentation

- [Usage, commands, permissions, and day cycles](docs/USAGE.md)
- [Configuration and defaults](docs/CONFIGURATION.md)
- [Installation, backups, restore, and troubleshooting](docs/OPERATIONS.md)
- [Architecture, persistence, and development](docs/DEVELOPMENT.md)
- [Verification results, testing limits, and code findings](docs/VALIDATION.md)
- [AI coding agent guide](docs/AI_GUIDE.md)
