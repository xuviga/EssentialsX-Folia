# Changelog

## 2.22.0-folia.1 — 2026-11-27

Fork of EssentialsX 2.22.0 with Folia 26.3 support.

### Added

- `folia-supported: true` in all module descriptors.
- `SchedulerUtil` on top of `AsyncScheduler`, `GlobalRegionScheduler`,
  `RegionScheduler` and `EntityScheduler`.
- Region-aware `executeFor/scheduleFor/scheduleAt/executeGlobal` helpers in
  `IEssentials`/`Essentials`.

### Changed

- Teleports use `Player#teleportAsync` and load the target chunk on the global
  region thread.
- `EssentialsTimer` ticks each player in their own region.
- `AsyncTimedTeleport` countdown uses the player's `EntityScheduler`.
- `RandomTeleport` loads chunks globally and checks locations in the target
  region.
- Discord/DiscordLink/XMPP scheduler calls use the new helpers.
- `VersionUtil` treats Folia as a supported platform.

### Removed

- Synchronous `BukkitScheduler` usage (including the bundled PaperLib teleport
  path).

### Notes

- bStats is disabled on Folia; it still works on Paper.
- Optional modules need their own configuration (Discord token, XMPP, GeoIP
  database).
