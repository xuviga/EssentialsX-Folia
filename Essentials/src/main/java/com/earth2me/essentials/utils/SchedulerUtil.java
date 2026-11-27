package com.earth2me.essentials.utils;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.logging.Level;

/**
 * Folia-safe scheduling helpers.
 *
 * <p>Paper implements the same regionised scheduler API on its main thread, so
 * the same calls work on both Paper and Folia. Everything that used to go
 * through {@code Bukkit.getScheduler()} must go through this class.</p>
 */
public final class SchedulerUtil {

    private SchedulerUtil() {
    }

    public static boolean isFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (final ClassNotFoundException ignored) {
            return false;
        }
    }

    private static long ticksToMillis(final long ticks) {
        return Math.max(1L, ticks * 50L);
    }

    private static ScheduledTask schedule(final Plugin plugin, final Supplier<ScheduledTask> supplier) {
        try {
            return supplier.get();
        } catch (final Throwable throwable) {
            plugin.getLogger().log(Level.WARNING, "Failed to schedule Essentials task", throwable);
            return null;
        }
    }

    private static void dispatch(final Plugin plugin, final Runnable action) {
        try {
            action.run();
        } catch (final Throwable throwable) {
            plugin.getLogger().log(Level.WARNING, "Failed to schedule Essentials task", throwable);
        }
    }

    // ---------------------------------------------------------------- async

    public static ScheduledTask runAsync(final Plugin plugin, final Runnable run) {
        return schedule(plugin, () -> Bukkit.getAsyncScheduler().runNow(plugin, task -> run.run()));
    }

    public static ScheduledTask runAsyncLater(final Plugin plugin, final Runnable run, final long delayTicks) {
        return schedule(plugin, () -> Bukkit.getAsyncScheduler().runDelayed(plugin,
                task -> run.run(), ticksToMillis(delayTicks), TimeUnit.MILLISECONDS));
    }

    public static ScheduledTask runAsyncTimer(final Plugin plugin, final Runnable run, final long delayTicks, final long periodTicks) {
        return schedule(plugin, () -> Bukkit.getAsyncScheduler().runAtFixedRate(plugin,
                task -> run.run(), ticksToMillis(delayTicks), ticksToMillis(periodTicks), TimeUnit.MILLISECONDS));
    }

    // --------------------------------------------------------------- global

    public static void executeGlobal(final Plugin plugin, final Runnable run) {
        dispatch(plugin, () -> Bukkit.getGlobalRegionScheduler().execute(plugin, run));
    }

    public static ScheduledTask runGlobal(final Plugin plugin, final Runnable run) {
        return schedule(plugin, () -> Bukkit.getGlobalRegionScheduler().run(plugin, task -> run.run()));
    }

    public static ScheduledTask runGlobalLater(final Plugin plugin, final Runnable run, final long delayTicks) {
        return schedule(plugin, () -> Bukkit.getGlobalRegionScheduler().runDelayed(plugin,
                task -> run.run(), Math.max(1L, delayTicks)));
    }

    public static ScheduledTask runGlobalTimer(final Plugin plugin, final Runnable run, final long delayTicks, final long periodTicks) {
        return schedule(plugin, () -> Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin,
                task -> run.run(), Math.max(1L, delayTicks), Math.max(1L, periodTicks)));
    }

    // --------------------------------------------------------------- region

    public static void executeAt(final Plugin plugin, final Location location, final Runnable run) {
        if (location == null || location.getWorld() == null) {
            return;
        }
        dispatch(plugin, () -> Bukkit.getRegionScheduler().execute(plugin, location, run));
    }

    public static ScheduledTask runAtLater(final Plugin plugin, final Location location, final Runnable run, final long delayTicks) {
        if (location == null || location.getWorld() == null) {
            return null;
        }
        return schedule(plugin, () -> Bukkit.getRegionScheduler().runDelayed(plugin, location,
                task -> run.run(), Math.max(1L, delayTicks)));
    }

    public static ScheduledTask runAtTimer(final Plugin plugin, final Location location, final Runnable run, final long delayTicks, final long periodTicks) {
        if (location == null || location.getWorld() == null) {
            return null;
        }
        return schedule(plugin, () -> Bukkit.getRegionScheduler().runAtFixedRate(plugin, location,
                task -> run.run(), Math.max(1L, delayTicks), Math.max(1L, periodTicks)));
    }

    // --------------------------------------------------------------- entity

    public static void executeFor(final Plugin plugin, final Entity entity, final Runnable run) {
        if (entity == null) {
            return;
        }
        dispatch(plugin, () -> entity.getScheduler().execute(plugin, run, null, 1L));
    }

    public static ScheduledTask runForLater(final Plugin plugin, final Entity entity, final Runnable run, final long delayTicks) {
        if (entity == null) {
            return null;
        }
        return schedule(plugin, () -> entity.getScheduler().runDelayed(plugin,
                task -> run.run(), null, Math.max(1L, delayTicks)));
    }

    public static ScheduledTask runForTimer(final Plugin plugin, final Entity entity, final Runnable run, final long delayTicks, final long periodTicks) {
        if (entity == null) {
            return null;
        }
        return schedule(plugin, () -> entity.getScheduler().runAtFixedRate(plugin,
                task -> run.run(), null, Math.max(1L, delayTicks), Math.max(1L, periodTicks)));
    }

    // --------------------------------------------------------------- cancel

    public static void cancel(final ScheduledTask task) {
        if (task == null) {
            return;
        }
        try {
            task.cancel();
        } catch (final IllegalStateException ignored) {
            // already finished
        }
    }
}
