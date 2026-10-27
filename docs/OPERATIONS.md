# DDM installation and operations

[Index](../README.md) · [Configuration](CONFIGURATION.md) · [Validation](VALIDATION.md)

## First installation

1. Prepare Java 21 and a Paper test server targeting 1.21.1. The [build](DEVELOPMENT.md) produces `build/libs/DynamicDifficultyManager-1.0.0.jar`.
2. Stop the server, copy the JAR to `plugins/`, and avoid duplicate versions.
3. To prepare before first enable, create `plugins/DynamicDifficultyManager/` and copy the [configuration resource](../src/main/resources/config.yml) as `config.yml`. Match `time-world` and decide whether all worlds should be affected.
4. Start the server, check the activation log and applied difficulty, then run `/ddm`.

DDM declares no required/optional plugin dependencies and implements no network endpoints or credentials. Players only have the status command. Editing configuration, difficulty, or server time is an administrative action outside DDM commands.

## Data, backups, restore, and upgrades

The data folder is `getDataFolder()`, normally `plugins/DynamicDifficultyManager/`, containing `config.yml` and `data.yml`. Rotation state is saved when days advance, time moves backward, first-run initializes, and the plugin disables. There is no automatic backup or schema migration. YAML is written directly with `YamlConfiguration.save`; do not assume crash-safe transactions. Sources: [RotationData.save](../src/main/java/com/ddm/RotationData.java), [DayTracker](../src/main/java/com/ddm/DayTracker.java), [DDMPlugin.onDisable](../src/main/java/com/ddm/DDMPlugin.java).

Stop the server normally, wait for `Data rotasi disimpan.`, check that `Gagal menyimpan data.yml!` did not occur, and copy the JAR, plugin folder, and source-world backup at a consistent point. The day baseline depends on the world's `getFullTime`, so restoring only YAML without the world can cause progress jumps. Restore matching copies while the server is stopped, start it, and check status/difficulty. Deleting `data.yml` initializes a new state from the world's time at the next enable; back it up before doing so.

For upgrades, test the new JAR on copies of the world and plugin folder, compare the new resource configuration, and assess stage changes against the saved index/progress. No cross-version data-compatibility policy was found. `saveDefaultConfig` is not a separate migration that adds new keys to an old file.

## Troubleshooting

| Condition/log | Cause identified in the implementation | What to check |
|---|---|---|
| `World '...' belum tersedia. Menunggu world load...` | Source world missing at enable | Match the name and world loading; polling runs every 20 ticks without a timeout |
| Status command unavailable while waiting for the world | Executor is installed only in `startPlugin` | Ensure the world is found and the activation log appears |
| `check-interval-ticks terlalu kecil` | Value <1 | Use an integer >=1; the effective fallback is 20 |
| `Stage #...` warning | Invalid difficulty/days | Correct each entry using the reference, then restart |
| `Tidak ada tahap difficulty valid ...` | All entries rejected or list empty | Plugin uses NORMAL for 1 day; inspect the list before restarting |
| `Gagal membaca data.yml, memulai dari awal.` | Exception while loading | Preserve the problem file, inspect YAML, and restore a backup; the YAML parser can also report errors itself |
| `Gagal menyimpan data.yml!` | IOException on save | Check directory access and disk space; the disable log does not prove save success |
| Actual difficulty differs from `/ddm` | Status reads stages, not actual world difficulty | Check other administrators/plugins and newly loaded worlds |
| Days do not advance | `getFullTime()/24000` has not increased, wrong world, or stopped time | Check the source world and time game rule on a test server |
| Only one notification after a time jump | The loop broadcasts only the final stage | Expected behavior; inspect progress using `/ddm` |
| Sound error on stage change | Malformed `Key.key` without a local catch | Use a valid/empty key or disable sound, then restart |

Sources: [DDMPlugin](../src/main/java/com/ddm/DDMPlugin.java), [RotationConfig](../src/main/java/com/ddm/RotationConfig.java), [DifficultyRotationManager](../src/main/java/com/ddm/DifficultyRotationManager.java). No DDM administrative recovery command exists; restore files while the server is stopped. Quoted log messages retain their original language.
