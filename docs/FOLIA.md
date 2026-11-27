# Folia port notes

This fork keeps EssentialsX 2.22.0 as close to upstream as possible. This page
lists what had to change and why, so the diff is easy to review.

## Scheduler layer

New class: `com.earth2me.essentials.utils.SchedulerUtil`.

It wraps the regionised scheduler API:

| API | Used for |
|---|---|
| `AsyncScheduler` | database/IO/update checks, old `runTaskAsynchronously` |
| `GlobalRegionScheduler` | global tickers, command registration, chunk loads |
| `RegionScheduler` | block/chunk work in the owning region |
| `EntityScheduler` | player actions: inventory, AFK, teleport, power tools |

`IEssentials` and `Essentials` now return `ScheduledTask` instead of
`BukkitTask`/`int`, and expose:

```java
executeFor(Entity, Runnable)
scheduleFor(Entity, Runnable, delay)
scheduleForTimer(Entity, Runnable, delay, period)
executeAt(Location, Runnable)
scheduleAt(Location, Runnable, delay)
executeGlobal(Runnable)
scheduleGlobal(Runnable, delay)
scheduleGlobalTimer(Runnable, delay, period)
cancelTask(ScheduledTask)
```

`plugin.yml` in every module has `folia-supported: true`.

## Teleports

`AsyncTeleport`:

- event and passenger dismount run on the teleportee's region;
- the target chunk is loaded from the **global region thread** via
  `PaperLib.getChunkAtAsync`;
- the safety check runs in the **target region**;
- the actual move is `Player#teleportAsync(...)`.

Why not `PaperLib.teleportAsync`? EssentialsX shades its own PaperLib fork
(`com.earth2me.essentials.paperlib`), and that fork calls the synchronous
`CraftEntity.teleport` on Paper. On Folia this throws
`Must use teleportAsync while in region threading`.

## Timers

`EssentialsTimer` used to iterate all players in one task. Now the global task
only does TPS bookkeeping and dispatches one `executeFor(player, ...)` per
online player. AFK, mute, jail and invulnerability checks run in the player's
region.

`AsyncTimedTeleport` runs its countdown on the teleportee's `EntityScheduler`
instead of an async timer.

## Random teleport

`RandomTeleport` used to load chunks from an async thread. Folia rejects that
with `Thread failed main thread check: Async chunk retrieval`. The new chain is:

```
executeGlobal -> getChunkAtAsync -> executeAt(location) -> read blocks/biome -> teleportAsync
```

## bStats

bStats 2.2.1 starts a `java.util.Timer` which calls `Bukkit.getScheduler()`.
That is not available on Folia. `MetricsWrapper` skips metrics when
`SchedulerUtil.isFolia()`, and `addCustomChart` is null-safe. On Paper metrics
work as before.

## Server version check

`VersionUtil.getServerSupportStatus()` reported Folia as unsupported. The fork
returns `FULL` for Folia so the plugin does not print
`You are running an unsupported server version!`.

## Modules

- **Chat** uses the same events, no scheduler changes needed.
- **Spawn** join teleports now run on the player's scheduler.
- **Protect** / **AntiBuild** are event listeners; their events fire on the
  owning region, so no changes were required.
- **Discord** sends JDA callbacks to the global region
  (`SchedulerUtil.executeGlobal`) and uses `AsyncScheduler` for its queue
  timers.
- **DiscordLink** role sync runs on `AsyncScheduler`.
- **XMPP** presence/message tasks use async/global schedulers.

## Known limitations

- Optional modules still need their own configuration: Discord token, XMPP
  account, `GeoIP2-Country.mmdb`.
- Third-party economy/permission/chat providers must be Folia-safe themselves;
  EssentialsX only delegates calls to them.
- `checkstyle`/`javadoc` are skipped in the build (see BUILDING.md).
