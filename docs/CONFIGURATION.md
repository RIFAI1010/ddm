# DDM configuration

[Index](../README.md) · [Usage](USAGE.md) · [Operations](OPERATIONS.md)

Edit `plugins/DynamicDifficultyManager/config.yml` while the server is stopped, then start it again. Configuration reload is not implemented. The table shows resource defaults for a new installation; Java fallbacks differ for some messages. Sources: [resource config.yml](../src/main/resources/config.yml), [RotationConfig.load](../src/main/java/com/ddm/RotationConfig.java).

| Key | Type | Resource default | Values/effect |
|---|---|---|---|
| `time-world` | string | `world` | Source world for `getFullTime`; if missing, wait until it becomes available |
| `apply-all-worlds` | boolean | `true` | `true`: all loaded worlds; `false`: source world only |
| `check-interval-ticks` | integer | `20` | >=1; values <1 log a warning and use 20; ticks do not guarantee wall-clock seconds |
| `stages` | list of maps | EASY 3, NORMAL 2, HARD 1 | Repeating stage order |
| `stages[].difficulty` | string | `EASY`, `NORMAL`, `HARD` in the three entries | Enum `PEACEFUL`, `EASY`, `NORMAL`, `HARD`; case-insensitive through uppercasing |
| `stages[].days` | integer | `3`, `2`, `1` in the three entries | Must be >=1; input is parsed as an integer |
| `messages.chat.enabled` | boolean | `false` | Send chat on stage changes |
| `messages.chat.text` | string | `&e[DDM] &fDifficulty changed to &b{difficulty} &ffor &a{days} &fdays! (Stage {stage}/{total_stages})` | Legacy ampersand formatting |
| `messages.title.enabled` | boolean | `false` | Send title on stage changes |
| `messages.title.text` | string | `&b{difficulty}` | Legacy ampersand formatting |
| `messages.subtitle.enabled` | boolean | `false` | Can be enabled while the title is disabled |
| `messages.subtitle.text` | string | `&fFor {days} days` | Legacy ampersand formatting |
| `messages.actionbar.enabled` | boolean | `true` | Send action bar once per stage change |
| `messages.actionbar.text` | string | `&fDifficulty changed to &b{difficulty} &7\| &fFor &e{days} &fdays` | Legacy ampersand; the pipe is part of the value |
| `messages.sound.enabled` | boolean | `false` | Sound on stage changes |
| `messages.sound.name` | string | `entity.ender_dragon.growl` | Adventure `Key.key`, such as the default or a namespaced key; empty skips sound |
| `messages.sound.volume` | number | `1.0` | Cast to float; no plugin validation/clamping |
| `messages.sound.pitch` | number | `1.0` | Cast to float; no plugin validation/clamping |

The action bar value contains a pipe escaped for the Markdown table. The literal YAML to copy is:

```yaml
messages:
  actionbar:
    enabled: true
    text: "&fDifficulty changed to &b{difficulty} &7| &fFor &e{days} &fdays"
```

Merge this section into the existing `messages` map instead of adding a duplicate. A minimal cycle change:

```yaml
stages:
  - difficulty: NORMAL
    days: 2
  - difficulty: HARD
    days: 1
```

Invalid difficulty, non-integer `days`, or `days` <1 skips the entry with a warning. An empty list or a list without valid entries becomes one NORMAL stage lasting 1 day. Objects other than maps/ConfigurationSection are ignored. When changing order/duration, consider `data.yml`: an in-range saved index still selects the same position even if the stage's meaning changed, and progress is not automatically reset. Out-of-range indices reset to stage 0 with progress 0 in `applyCurrentDifficulty`.

## Java fallbacks and placeholders

When message keys are missing, `RotationConfig.load` defaults chat/title/subtitle/sound enabled to `true` and actionbar enabled to `false`. The chat fallback is `&e[DDM] &fDifficulty berubah menjadi &b{difficulty} &fselama &a{days} &fhari berikutnya!`; subtitle is `&fSelama {days} hari berikutnya`; actionbar text is empty. Title text and sound name/volume/pitch match the resource. These literal Indonesian fallbacks are intentionally unchanged. Deleting keys is not equivalent to restoring the fresh-installation resource defaults.

All four message texts support `{difficulty}` (enum name), `{days}` (full stage duration), `{stage}` (one-based stage number), and `{total_stages}`. `formatMessage` replaces strings before `LegacyComponentSerializer.legacyAmpersand` parses them; there is no MiniMessage or PlaceholderAPI support. Empty strings produce empty messages. Sound keys are constructed during broadcast rather than validated during load; malformed keys may throw an exception in the rotation task.

## Internal data, not administrator configuration

`data.yml` stores `last-processed-day` (long day baseline), `stage-index` (zero-based integer), and `day-progress` (integer days accumulated in the stage). A missing file initializes -1/0/0 and first-run state. Do not edit it while the server runs; memory will overwrite edits. There is no schema-version field or reset/migration command. See [backup/restore](OPERATIONS.md) and [RotationData](../src/main/java/com/ddm/RotationData.java).
