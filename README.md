# EssentialsX for Folia

![build](https://github.com/xuviga/EssentialsX-Folia/actions/workflows/build.yml/badge.svg)

[![Folia 26.3](https://img.shields.io/badge/Folia-26.3-6f42c1)](https://papermc.io/software/folia)
[![Paper 1.21+](https://img.shields.io/badge/Paper-1.21%2B-1f6feb)](https://papermc.io)
[![Java 21+](https://img.shields.io/badge/Java-21%2B-orange)](https://adoptium.net)
[![License GPLv3](https://img.shields.io/badge/License-GPLv3-blue)](LICENSE)
[![Hangar](https://img.shields.io/badge/Hangar-EssentialsReborn-6f42c1?logo=papermc)](https://hangar.papermc.io/XuViGaN/EssentialsReborn)

This is **EssentialsX 2.22.0 ported to Folia**. Same commands, same configs,
same economy/permissions/chat behaviour — but the scheduler, teleports and
chunk loading are adapted for Folia's regionised threading.

This is an unofficial fork and is not affiliated with or endorsed by the EssentialsX team. For official builds use [EssentialsX](https://github.com/EssentialsX/Essentials).

**Download:** [Hangar — core](https://hangar.papermc.io/XuViGaN/EssentialsReborn) · [Chat](https://hangar.papermc.io/XuViGaN/EssentialsRebornChat) · [Spawn](https://hangar.papermc.io/XuViGaN/EssentialsRebornSpawn) · [Protect](https://hangar.papermc.io/XuViGaN/EssentialsRebornProtect) · [AntiBuild](https://hangar.papermc.io/XuViGaN/EssentialsRebornAntiBuild) · [all 9 jars](https://github.com/xuviga/EssentialsX-Folia/releases/tag/v2.22.0-folia.1)

It is a fork, not a rewrite: the original EssentialsX code stays in place, and
only the Folia-unsafe parts were changed. See [docs/FOLIA.md](docs/FOLIA.md)
for the technical details.

## Why this fork exists

Folia refuses to load plugins without `folia-supported: true`, and after adding
that flag the original EssentialsX still breaks in a few places:

- `Bukkit.getScheduler()` does not exist on Folia;
- synchronous `Player#teleport` throws `Must use teleportAsync`;
- bStats 2.x starts a `Timer` that calls the Bukkit scheduler;
- `getChunkAtAsync` must run on the global region thread;
- the per-player timer reads player state from the wrong thread.

Everything else is the upstream plugin.

## Modules

| Module | Status |
|---|---|
| EssentialsX (core) | works |
| EssentialsXChat | works |
| EssentialsXSpawn | works (async teleports) |
| EssentialsXProtect | works |
| EssentialsXAntiBuild | works |
| EssentialsGeoIP | needs `GeoIP2-Country.mmdb` |
| EssentialsDiscord | needs a bot token |
| EssentialsDiscordLink | needs Discord module |
| EssentialsXXMPP | needs XMPP account/config |

All nine modules are built from this source tree.

## Install

1. Drop the jars you need into `plugins/`.
2. Start the server once — EssentialsX creates `plugins/Essentials/`.
3. Edit `plugins/Essentials/config.yml`, kits, warps and permissions.
4. Restart.

Requires **Folia 26.3** or **Paper 1.21+** and **Java 21+** (Folia 26.3 runs
on Java 25).

## Build

You need JDK 25 and Gradle Wrapper:

```bash
./gradlew build -x test -x checkstyleMain -x checkstyleTest -x javadoc
```

Jars appear in `*/build/libs/`. `checkstyle` and `javadoc` are skipped because
the fork changed import order and the old Protect javadoc fails on modern JDKs;
this does not affect the runtime. More details in [docs/BUILDING.md](docs/BUILDING.md).

## Folia notes

- Async work uses `AsyncScheduler`.
- Global tasks and command registration use `GlobalRegionScheduler`.
- Player actions use `EntityScheduler`.
- Block/chunk work uses `RegionScheduler` and only touches owned chunks.
- Chunk loads for random teleport happen on the global thread, then the
  location check runs in the target region.
- bStats is disabled on Folia (telemetry only, no gameplay impact).

## What was tested

- Folia 26.3-28: all modules load, `/vault-info` shows
  `Economy: EssentialsX Economy`, `/ess version`, `/ess reload`, `/bal`,
  `/baltop`, `/spawn`, `/warp`, `/sethome` + `/home`, `/kit`, `/ah`,
  `/hive ...` (HiveWorks) run without region exceptions.
- Paper 26.3: builds and runs with the same jar.
- Discord/XMPP/GeoIP were not enabled because they need external
  credentials/database; the modules compile and load.

If something throws on Folia, open an issue with the log line and the command
you ran. That is faster than guessing.

## Credits

Original project: [EssentialsX](https://github.com/EssentialsX/Essentials) by
the EssentialsX team (Zenexer, ementalo, Aelux, Brettflan, KimKandor, snowleo,
ceulemans, Xeology, KHobbits, md_5, Iaccidentally, drtshock, vemacs, SupaHam,
mdcfe, JRoy, pop4959 and contributors).

Folia port and maintenance: [xuviga](https://github.com/xuviga).

Licensed under GPLv3 — see [LICENSE](LICENSE).

---

Русская версия: [README.ru.md](README.ru.md)
