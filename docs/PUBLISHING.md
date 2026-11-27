# Publishing to Hangar

The suite is published as five Hangar projects under the `PAPER` platform with
the `SUPPORTS_FOLIA` tag. Folia is not a separate Hangar platform.

| Module | Hangar project | Jar |
|---|---|---|
| Core | `XuViGaN/EssentialsReborn` | `EssentialsX-2.22.0.jar` |
| Chat | `XuViGaN/EssentialsRebornChat` | `EssentialsXChat-2.22.0.jar` |
| Spawn | `XuViGaN/EssentialsRebornSpawn` | `EssentialsXSpawn-2.22.0.jar` |
| Protect | `XuViGaN/EssentialsRebornProtect` | `EssentialsXProtect-2.22.0.jar` |
| AntiBuild | `XuViGaN/EssentialsRebornAntiBuild` | `EssentialsXAntiBuild-2.22.0.jar` |

The core project ID is `7907`; addon versions declare it as a dependency.

## One-time setup

1. Create a Hangar API key scoped to the five projects with the
   `create_version` and `edit_page` permissions.
2. In GitHub: **Settings → Secrets and variables → Actions → New repository
   secret**.
3. Name it `HANGAR_API_TOKEN` and paste the key. Never commit the key.

The current local key lives at
`C:\Users\XuViGaN\.hangar\essentials-publisher.key` (outside the repository)
and expires on 2027-11-27. Rotate it before then and update the GitHub secret.

## Release

A plain version tag publishes all five modules to `Release`:

```bash
git tag v2.22.1
git push origin v2.22.1
```

A tag with a suffix publishes to the hidden `Snapshot` channel:

```bash
git tag v2.22.1-folia
git push origin v2.22.1-folia
```

The tag version must match the built jar version. Bump `version` in
`build.gradle` before tagging.

You can also run the `publish` workflow manually (**Actions → publish → Run
workflow**) with an explicit version and channel.

## Local publish

```bash
./gradlew build -x test -x checkstyleMain -x checkstyleTest -x javadoc
HANGAR_API_TOKEN=... ./scripts/publish-hangar.sh 2.22.0 Release
```

Dry run (prints the discovered jars, no upload):

```bash
DRY_RUN=1 ./scripts/publish-hangar.sh 2.22.0 Release
```

The script publishes the core first, then Chat, Spawn, Protect and AntiBuild
with the core as a plugin dependency.
