package com.ddm;

import org.bukkit.Difficulty;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

public final class RotationConfig {

    private final String timeWorldName;
    private final boolean applyAllWorlds;
    private final int checkIntervalTicks;
    private final List<Stage> stages;
    private final MessageEntry chat;
    private final MessageEntry title;
    private final MessageEntry subtitle;
    private final MessageEntry actionbar;
    private final SoundEntry sound;

    public record Stage(Difficulty difficulty, int days) {}

    public record MessageEntry(boolean enabled, String text) {}

    public record SoundEntry(boolean enabled, String name, float volume, float pitch) {}

    private RotationConfig(String timeWorldName, boolean applyAllWorlds, int checkIntervalTicks,
                           List<Stage> stages, MessageEntry chat, MessageEntry title,
                           MessageEntry subtitle, MessageEntry actionbar, SoundEntry sound) {
        this.timeWorldName = timeWorldName;
        this.applyAllWorlds = applyAllWorlds;
        this.checkIntervalTicks = checkIntervalTicks;
        this.stages = Collections.unmodifiableList(stages);
        this.chat = chat;
        this.title = title;
        this.subtitle = subtitle;
        this.actionbar = actionbar;
        this.sound = sound;
    }

    public static RotationConfig load(FileConfiguration config, Logger logger) {
        String worldName = config.getString("time-world", "world");
        boolean allWorlds = config.getBoolean("apply-all-worlds", true);
        int interval = config.getInt("check-interval-ticks", 20);
        if (interval < 1) {
            logger.warning("check-interval-ticks terlalu kecil, diset ke 20.");
            interval = 20;
        }

        List<Stage> stages = new ArrayList<>();
        List<?> rawList = config.getList("stages");
        if (rawList != null) {
            for (int i = 0; i < rawList.size(); i++) {
                Object entry = rawList.get(i);
                if (entry instanceof ConfigurationSection section) {
                    parseStage(section, i, stages, logger);
                } else if (entry instanceof java.util.Map<?, ?> map) {
                    String diffName = String.valueOf(map.get("difficulty"));
                    Object daysObj = map.get("days");
                    addStageFromRaw(diffName, daysObj, i, stages, logger);
                }
            }
        }

        if (stages.isEmpty()) {
            logger.warning("Tidak ada tahap difficulty valid di config. Menggunakan default: NORMAL 1 hari.");
            stages.add(new Stage(Difficulty.NORMAL, 1));
        }

        MessageEntry chat = new MessageEntry(
                config.getBoolean("messages.chat.enabled", true),
                config.getString("messages.chat.text",
                        "&e[DDM] &fDifficulty berubah menjadi &b{difficulty} &fselama &a{days} &fhari berikutnya!"));
        MessageEntry title = new MessageEntry(
                config.getBoolean("messages.title.enabled", true),
                config.getString("messages.title.text", "&b{difficulty}"));
        MessageEntry subtitle = new MessageEntry(
                config.getBoolean("messages.subtitle.enabled", true),
                config.getString("messages.subtitle.text", "&fSelama {days} hari berikutnya"));
        MessageEntry actionbar = new MessageEntry(
                config.getBoolean("messages.actionbar.enabled", false),
                config.getString("messages.actionbar.text", ""));
        SoundEntry sound = new SoundEntry(
                config.getBoolean("messages.sound.enabled", true),
                config.getString("messages.sound.name", "entity.ender_dragon.growl"),
                (float) config.getDouble("messages.sound.volume", 1.0),
                (float) config.getDouble("messages.sound.pitch", 1.0));

        return new RotationConfig(worldName, allWorlds, interval, stages, chat, title, subtitle, actionbar, sound);
    }

    private static void addStageFromRaw(String diffName, Object daysObj, int index,
                                        List<Stage> stages, Logger logger) {
        Difficulty diff;
        try {
            diff = Difficulty.valueOf(diffName.toUpperCase());
        } catch (IllegalArgumentException e) {
            logger.warning("Stage #" + (index + 1) + ": difficulty '" + diffName + "' tidak valid, dilewati.");
            return;
        }

        int days;
        try {
            days = Integer.parseInt(String.valueOf(daysObj));
        } catch (NumberFormatException e) {
            logger.warning("Stage #" + (index + 1) + ": days '" + daysObj + "' bukan angka, dilewati.");
            return;
        }

        if (days < 1) {
            logger.warning("Stage #" + (index + 1) + ": days harus >= 1, dilewati.");
            return;
        }

        stages.add(new Stage(diff, days));
    }

    private static void parseStage(ConfigurationSection section, int index,
                                   List<Stage> stages, Logger logger) {
        String diffName = section.getString("difficulty", "");
        Object daysObj = section.get("days");
        addStageFromRaw(diffName, daysObj, index, stages, logger);
    }

    public String timeWorldName() {
        return timeWorldName;
    }

    public boolean applyAllWorlds() {
        return applyAllWorlds;
    }

    public int checkIntervalTicks() {
        return checkIntervalTicks;
    }

    public List<Stage> stages() {
        return stages;
    }

    public MessageEntry chat() {
        return chat;
    }

    public MessageEntry title() {
        return title;
    }

    public MessageEntry subtitle() {
        return subtitle;
    }

    public MessageEntry actionbar() {
        return actionbar;
    }

    public SoundEntry sound() {
        return sound;
    }
}
