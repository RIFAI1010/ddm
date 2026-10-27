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
     * Mengecek apakah hari sudah berganti sejak terakhir kali diperiksa.
     * Mengembalikan jumlah hari baru yang perlu diproses (bisa > 1 jika waktu
     * melompat, misalnya karena tidur atau /time set ke depan).
     * <p>
     * Jika waktu mundur (misalnya /time set ke masa lalu), lastProcessedDay
     * di-update ke currentDay tanpa menambah progres agar tidak double-count
     * saat waktu maju kembali.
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
