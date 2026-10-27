package com.ddm;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.World;

import java.time.Duration;
import java.util.List;
import java.util.logging.Logger;

public final class DifficultyRotationManager {

    private final RotationConfig config;
    private final RotationData data;
    private final DayTracker dayTracker;
    private final Logger logger;

    public DifficultyRotationManager(RotationConfig config, RotationData data,
                                     DayTracker dayTracker, Logger logger) {
        this.config = config;
        this.data = data;
        this.dayTracker = dayTracker;
        this.logger = logger;
    }

    /**
     * Dipanggil saat plugin pertama kali enable, agar difficulty
     * world sesuai tahap saat ini (terutama setelah restart).
     */
    public void applyCurrentDifficulty() {
        int idx = data.stageIndex();
        if (idx < 0 || idx >= config.stages().size()) {
            idx = 0;
            data.setStageIndex(0);
            data.setDayProgress(0);
        }
        Difficulty diff = config.stages().get(idx).difficulty();
        setDifficultyToWorlds(diff);
        logger.info("Difficulty diterapkan: " + diff.name()
                + " (Tahap " + (idx + 1) + "/" + config.stages().size()
                + ", Hari " + data.dayProgress() + "/" + config.stages().get(idx).days() + ")");
    }

    /**
     * Dipanggil secara berkala oleh scheduler. Cek hari baru, update progres,
     * dan lakukan rotasi jika diperlukan.
     */
    public void tick() {
        long newDays = dayTracker.pollAndReturnNewDays();
        if (newDays <= 0) {
            return;
        }

        int progress = data.dayProgress() + (int) newDays;
        data.setDayProgress(progress);

        List<RotationConfig.Stage> stages = config.stages();
        boolean changed = false;

        while (data.dayProgress() >= stages.get(data.stageIndex()).days()) {
            int leftover = data.dayProgress() - stages.get(data.stageIndex()).days();
            int nextIndex = (data.stageIndex() + 1) % stages.size();
            data.setStageIndex(nextIndex);
            data.setDayProgress(leftover);
            changed = true;
        }

        data.save();

        if (changed) {
            RotationConfig.Stage current = stages.get(data.stageIndex());
            setDifficultyToWorlds(current.difficulty());
            broadcastChange(current);
            // logger.info("Difficulty berubah ke " + current.difficulty().name()
            //         + " (Tahap " + (data.stageIndex() + 1) + "/" + stages.size() + ")");
        }
    }

    private void setDifficultyToWorlds(Difficulty difficulty) {
        if (config.applyAllWorlds()) {
            for (World w : Bukkit.getWorlds()) {
                w.setDifficulty(difficulty);
            }
        } else {
            dayTracker.world().setDifficulty(difficulty);
        }
    }

    private void broadcastChange(RotationConfig.Stage stage) {
        LegacyComponentSerializer legacy = LegacyComponentSerializer.legacyAmpersand();

        if (config.chat().enabled()) {
            String text = formatMessage(config.chat().text(), stage);
            Bukkit.getServer().sendMessage(legacy.deserialize(text));
        }

        boolean showTitle = config.title().enabled();
        boolean showSubtitle = config.subtitle().enabled();
        if (showTitle || showSubtitle) {
            Component titleComp = showTitle
                    ? legacy.deserialize(formatMessage(config.title().text(), stage))
                    : Component.empty();
            Component subComp = showSubtitle
                    ? legacy.deserialize(formatMessage(config.subtitle().text(), stage))
                    : Component.empty();
            Title title = Title.title(titleComp, subComp,
                    Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(3), Duration.ofMillis(1000)));
            Bukkit.getOnlinePlayers().forEach(p -> p.showTitle(title));
        }

        if (config.actionbar().enabled()) {
            String text = formatMessage(config.actionbar().text(), stage);
            Component actionbarComp = legacy.deserialize(text);
            Bukkit.getOnlinePlayers().forEach(p -> p.sendActionBar(actionbarComp));
        }

        if (config.sound().enabled() && !config.sound().name().isEmpty()) {
            Sound sound = Sound.sound(
                    Key.key(config.sound().name()),
                    Sound.Source.MASTER,
                    config.sound().volume(),
                    config.sound().pitch());
            Bukkit.getOnlinePlayers().forEach(p -> p.playSound(sound));
        }
    }

    private String formatMessage(String template, RotationConfig.Stage stage) {
        if (template == null || template.isEmpty()) return "";
        return template
                .replace("{difficulty}", stage.difficulty().name())
                .replace("{days}", String.valueOf(stage.days()))
                .replace("{stage}", String.valueOf(data.stageIndex() + 1))
                .replace("{total_stages}", String.valueOf(config.stages().size()));
    }

    public RotationConfig config() {
        return config;
    }

    public RotationData data() {
        return data;
    }
}
