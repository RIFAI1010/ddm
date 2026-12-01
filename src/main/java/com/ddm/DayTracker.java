package com.ddm;

import org.bukkit.World;

public final class DayTracker {

    private static final long TICKS_PER_DAY = 24_000L;

    private final World world;
    private final RotationData data;

    public DayTracker(World world, RotationData data) {
        this.world = world;
        this.data = data;
    }

    /**
     * Returns the number of new days since the last check, including multiple
     * days skipped by sleeping or moving time forward with /time set.
     * <p>
     * When time moves backward, resets lastProcessedDay to currentDay without
     * advancing progress, so the backward jump itself adds no days.
     */
    public long pollAndReturnNewDays() {
        long currentDay = world.getFullTime() / TICKS_PER_DAY;

        if (data.isFirstRun()) {
            data.setLastProcessedDay(currentDay);
            data.setFirstRun(false);
            data.save();
            return 0;
        }

        long lastDay = data.lastProcessedDay();

        if (currentDay > lastDay) {
            long newDays = currentDay - lastDay;
            data.setLastProcessedDay(currentDay);
            return newDays;
        }

        if (currentDay < lastDay) {
            data.setLastProcessedDay(currentDay);
            data.save();
        }

        return 0;
    }

    public World world() {
        return world;
    }
}
