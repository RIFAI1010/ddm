# Using DDM

[Index](../README.md) · [Configuration](CONFIGURATION.md) · [Operations](OPERATIONS.md)

## Players: viewing status

Run `/ddm`. Output shows the active difficulty, `Phase`, `Progress`, and `Remaining`, including the next stage's difficulty. A calculated default initial example is stage 1/3, EASY, progress 0/3 days, with 3 days left until NORMAL. This is a calculation from the existing description, not a recorded server test.

| Syntax | Aliases | Sender and permission | Behavior and example |
|---|---|---|---|
| `/ddm` | None declared | Player/console; `ddm.status` | Show status; console uses `ddm` |

The handler ignores arguments. `/ddm reload` still shows status and does not reload configuration. No subcommands, stage-changing commands, custom tab completer, GUI, items, or custom events were found. Sources: [StatusCommand.onCommand](../src/main/java/com/ddm/StatusCommand.java), registration in [DDMPlugin.startPlugin](../src/main/java/com/ddm/DDMPlugin.java).

| Node | Metadata default | Check and purpose |
|---|---|---|
| `ddm.status` | `true` | Permission in `/ddm` command metadata; view status |

The code has no parent/children/wildcard permissions or additional permission checks. The executor does not check permissions again; command restrictions come from [plugin.yml](../src/main/resources/plugin.yml).

## Administrators: understanding the cycle

A day is `world.getFullTime() / 24000`, using integer division in `time-world`. It is not a calendar day or player online time. On the first startup, the current day becomes the baseline without adding past progress. The first stage is applied immediately. Later startups apply the saved stage; newly elapsed days are processed on the next poll.

With defaults, three source-world day changes move EASY to NORMAL. Two more days move to HARD; one more returns to EASY. When time jumps across several stages, the loop processes all progress but applies and announces only the final stage. Moving time backward changes `last-processed-day` without reducing stage progress. When time advances again, the difference from the new baseline may be counted again. Do not assume time manipulation leaves rotation unaffected. Sources: [DayTracker.pollAndReturnNewDays](../src/main/java/com/ddm/DayTracker.java), [DifficultyRotationManager.tick](../src/main/java/com/ddm/DifficultyRotationManager.java).

`apply-all-worlds=true` affects all worlds loaded when startup or a stage change applies difficulty. `false` affects only the source world. There is no world-load listener to immediately synchronize worlds loaded later. Manual difficulty changes by administrators or other plugins are not checked or corrected every tick; difficulty is reapplied at startup and stage changes.

Chat notifications use the server audience. Titles, action bars, and sounds go to all online players, even when difficulty applies only to the source world. Title timings are 500 ms fade-in, 3 seconds displayed, and 1 second fade-out. The action bar is sent on stage changes, not continuously. `{days}` means the full stage duration, not progress or remaining days after a time jump. Startup applies difficulty without broadcasting a stage-change notification. Sources: `setDifficultyToWorlds`, `broadcastChange`, and `formatMessage` in `DifficultyRotationManager`.
