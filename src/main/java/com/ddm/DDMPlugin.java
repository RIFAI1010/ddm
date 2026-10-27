package com.ddm;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class DDMPlugin extends JavaPlugin {

    private RotationData data;
    private DifficultyRotationManager manager;
    private BukkitTask tickTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        RotationConfig config = RotationConfig.load(getConfig(), getLogger());

        data = new RotationData(getDataFolder(), getLogger());
        data.load();

        World timeWorld = Bukkit.getWorld(config.timeWorldName());
        if (timeWorld == null) {
            getLogger().warning("World '" + config.timeWorldName() + "' belum tersedia. Menunggu world load...");
            scheduleWorldWait(config);
            return;
        }

        startPlugin(config, timeWorld);
    }

    private void scheduleWorldWait(RotationConfig config) {
        Bukkit.getScheduler().runTaskTimer(this, task -> {
            World w = Bukkit.getWorld(config.timeWorldName());
            if (w != null) {
                task.cancel();
                startPlugin(config, w);
            }
        }, 20L, 20L);
    }

    private void startPlugin(RotationConfig config, World timeWorld) {
        DayTracker dayTracker = new DayTracker(timeWorld, data);

        if (data.isFirstRun()) {
            long currentDay = timeWorld.getFullTime() / 24_000L;
            data.setLastProcessedDay(currentDay);
            data.setFirstRun(false);
            data.save();
        }

        manager = new DifficultyRotationManager(config, data, dayTracker, getLogger());
        manager.applyCurrentDifficulty();

        tickTask = Bukkit.getScheduler().runTaskTimer(this,
                () -> manager.tick(), config.checkIntervalTicks(), config.checkIntervalTicks());

        PluginCommand cmd = getCommand("ddm");
        if (cmd != null) {
            cmd.setExecutor(new StatusCommand(manager));
        }

        getLogger().info("DynamicDifficultyManager aktif! Interval cek: "
                + config.checkIntervalTicks() + " tick.");
    }

    @Override
    public void onDisable() {
        if (tickTask != null) {
            tickTask.cancel();
        }
        if (data != null) {
            data.save();
            getLogger().info("Data rotasi disimpan.");
        }
    }
}
