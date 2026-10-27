package com.ddm;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class RotationData {

    private static final String KEY_LAST_DAY = "last-processed-day";
    private static final String KEY_STAGE_INDEX = "stage-index";
    private static final String KEY_DAY_PROGRESS = "day-progress";

    private final File file;
    private final Logger logger;

    private long lastProcessedDay;
    private int stageIndex;
    private int dayProgress;
    private boolean firstRun;

    public RotationData(File dataFolder, Logger logger) {
        this.file = new File(dataFolder, "data.yml");
        this.logger = logger;
        this.firstRun = false;
    }

    public void load() {
        if (!file.exists()) {
            firstRun = true;
            lastProcessedDay = -1;
            stageIndex = 0;
            dayProgress = 0;
            return;
        }

        try {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
            lastProcessedDay = yaml.getLong(KEY_LAST_DAY, -1);
            stageIndex = yaml.getInt(KEY_STAGE_INDEX, 0);
            dayProgress = yaml.getInt(KEY_DAY_PROGRESS, 0);
            firstRun = (lastProcessedDay == -1);
        } catch (Exception e) {
            logger.log(Level.WARNING, "Gagal membaca data.yml, memulai dari awal.", e);
            firstRun = true;
            lastProcessedDay = -1;
            stageIndex = 0;
            dayProgress = 0;
        }
    }

    public void save() {
        try {
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.set(KEY_LAST_DAY, lastProcessedDay);
            yaml.set(KEY_STAGE_INDEX, stageIndex);
            yaml.set(KEY_DAY_PROGRESS, dayProgress);
            file.getParentFile().mkdirs();
            yaml.save(file);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Gagal menyimpan data.yml!", e);
        }
    }

    public long lastProcessedDay() {
        return lastProcessedDay;
    }

    public void setLastProcessedDay(long day) {
        this.lastProcessedDay = day;
    }

    public int stageIndex() {
        return stageIndex;
    }

    public void setStageIndex(int index) {
        this.stageIndex = index;
    }

    public int dayProgress() {
        return dayProgress;
    }

    public void setDayProgress(int progress) {
        this.dayProgress = progress;
    }

    public boolean isFirstRun() {
        return firstRun;
    }

    public void setFirstRun(boolean firstRun) {
        this.firstRun = firstRun;
    }
}
