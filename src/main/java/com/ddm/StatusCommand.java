package com.ddm;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public final class StatusCommand implements CommandExecutor {

    private final DifficultyRotationManager manager;

    public StatusCommand(DifficultyRotationManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        RotationConfig config = manager.config();
        RotationData data = manager.data();
        List<RotationConfig.Stage> stages = config.stages();

        int idx = data.stageIndex();
        if (idx < 0 || idx >= stages.size()) idx = 0;

        RotationConfig.Stage current = stages.get(idx);
        int daysLeft = current.days() - data.dayProgress();
        int nextIdx = (idx + 1) % stages.size();
        RotationConfig.Stage next = stages.get(nextIdx);

        Component header = Component.text("═══ ", NamedTextColor.GOLD)
                .append(Component.text("Dynamic Difficulty Manager", NamedTextColor.YELLOW, TextDecoration.BOLD))
                .append(Component.text(" ═══", NamedTextColor.GOLD));

        Component diffLine = Component.text("  Difficulty: ", NamedTextColor.GRAY)
                .append(Component.text(current.difficulty().name(), NamedTextColor.AQUA, TextDecoration.BOLD));

        Component stageLine = Component.text("  Phase: ", NamedTextColor.GRAY)
                .append(Component.text((idx + 1) + "/" + stages.size(), NamedTextColor.WHITE));

        Component progressLine = Component.text("  Progress: ", NamedTextColor.GRAY)
                .append(Component.text(data.dayProgress() + "/" + current.days() + " days", NamedTextColor.GREEN));

        Component remainLine = Component.text("  Remaining: ", NamedTextColor.GRAY)
                .append(Component.text(daysLeft + " days", NamedTextColor.YELLOW))
                .append(Component.text(" before switching to ", NamedTextColor.GRAY))
                .append(Component.text(next.difficulty().name(), NamedTextColor.LIGHT_PURPLE));

        sender.sendMessage(header);
        sender.sendMessage(diffLine);
        sender.sendMessage(stageLine);
        sender.sendMessage(progressLine);
        sender.sendMessage(remainLine);

        return true;
    }
}
