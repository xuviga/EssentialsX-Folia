# EssentialsX для Folia

![build](https://github.com/xuviga/EssentialsX-Folia/actions/workflows/build.yml/badge.svg)

[![Folia 26.3](https://img.shields.io/badge/Folia-26.3-6f42c1)](https://papermc.io/software/folia)
[![Paper 1.21+](https://img.shields.io/badge/Paper-1.21%2B-1f6feb)](https://papermc.io)
[![Java 21+](https://img.shields.io/badge/Java-21%2B-orange)](https://adoptium.net)
[![License GPLv3](https://img.shields.io/badge/License-GPLv3-blue)](LICENSE)
[![Hangar](https://img.shields.io/badge/Hangar-EssentialsReborn-6f42c1?logo=papermc)](https://hangar.papermc.io/XuViGaN/EssentialsReborn)

Это **EssentialsX 2.22.0, портированный на Folia**. Те же команды, конфиги,
экономика, права и чат — но планировщик, телепорты и загрузка чанков
переделаны под регионную многопоточность Folia.

Это неофициальный форк, не связанный с командой EssentialsX. Официальные сборки — [EssentialsX](https://github.com/EssentialsX/Essentials).

**Скачать:** [Hangar — ядро](https://hangar.papermc.io/XuViGaN/EssentialsReborn) · [Chat](https://hangar.papermc.io/XuViGaN/EssentialsRebornChat) · [Spawn](https://hangar.papermc.io/XuViGaN/EssentialsRebornSpawn) · [Protect](https://hangar.papermc.io/XuViGaN/EssentialsRebornProtect) · [AntiBuild](https://hangar.papermc.io/XuViGaN/EssentialsRebornAntiBuild) · [все 9 jar](https://github.com/xuviga/EssentialsX-Folia/releases/tag/v2.22.0-folia.1)

Это форк, а не переписывание с нуля: код EssentialsX остался на месте,
изменены только несовместимые с Folia места. Технические детали —
в [docs/FOLIA.md](docs/FOLIA.md).

## Зачем форк

Folia не грузит плагины без `folia-supported: true`, а после добавления флага
оригинальный EssentialsX всё равно ломается:

- на Folia нет `Bukkit.getScheduler()`;
- синхронный `Player#teleport` бросает `Must use teleportAsync`;
- bStats 2.x запускает `Timer`, который дёргает Bukkit-планировщик;
- `getChunkAtAsync` можно вызывать только с global region thread;
- таймер игроков читает их состояние из чужого потока.

Всё остальное — оригинальный плагин.

## Модули

| Модуль | Статус |
|---|---|
| EssentialsX (ядро) | работает |
| EssentialsXChat | работает |
| EssentialsXSpawn | работает (async-телепорты) |
| EssentialsXProtect | работает |
| EssentialsXAntiBuild | работает |
| EssentialsGeoIP | нужен `GeoIP2-Country.mmdb` |
| EssentialsDiscord | нужен токен бота |
| EssentialsDiscordLink | нужен модуль Discord |
| EssentialsXXMPP | нужен XMPP-аккаунт/конфиг |

Все девять модулей собираются из этого дерева.

## Установка

1. Положи нужные jar в `plugins/`.
2. Запусти сервер — создастся `plugins/Essentials/`.
3. Настрой `config.yml`, киты, варпы и права.
4. Перезапусти сервер.

Нужна **Folia 26.3** или **Paper 1.21+**, **Java 21+** (для Folia 26.3 — Java 25).

## Сборка

Нужен JDK 25 и Gradle Wrapper:

```bash
./gradlew build -x test -x checkstyleMain -x checkstyleTest -x javadoc
```

Jar'ы появятся в `*/build/libs/`. `checkstyle` и `javadoc` пропущены: форк
менял порядок импортов, а старый javadoc Protect падает на новых JDK. На
работу плагина это не влияет. Подробнее — [docs/BUILDING.md](docs/BUILDING.md).

## Особенности Folia

- Асинхронные задачи — `AsyncScheduler`.
- Глобальные задачи и регистрация команд — `GlobalRegionScheduler`.
- Действия игроков — `EntityScheduler`.
- Блоки и чанки — `RegionScheduler`, только свои чанки.
- Загрузка чанка для random teleport — на global thread, проверка точки — уже
  в регионе.
- bStats на Folia отключён (это только телеметрия).

## Что проверено

- Folia 26.3-28: все модули загружаются, `/vault-info` показывает
  `Economy: EssentialsX Economy`, `/ess version`, `/ess reload`, `/bal`,
  `/baltop`, `/spawn`, `/warp`, `/sethome` + `/home`, `/kit`, `/ah`,
  `/hive ...` (HiveWorks) — без ошибок регионов.
- Paper 26.3: тот же jar собирается и работает.
- Discord/XMPP/GeoIP не включались — нужны токен/конфиг/mmdb; модули
  компилируются и загружаются.

Если что-то падает на Folia — создай issue со строкой из лога и командой.
Так быстрее, чем угадывать.

## Благодарности

Оригинал: [EssentialsX](https://github.com/EssentialsX/Essentials), команда
EssentialsX (Zenexer, ementalo, Aelux, Brettflan, KimKandor, snowleo, ceulemans,
Xeology, KHobbits, md_5, Iaccidentally, drtshock, vemacs, SupaHam, mdcfe, JRoy,
pop4959 и участники).

Порт на Folia и поддержка: [xuviga](https://github.com/xuviga).

Лицензия GPLv3 — см. [LICENSE](LICENSE).

---

English: [README.md](README.md)
