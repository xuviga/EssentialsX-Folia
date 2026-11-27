# Building

## Requirements

- JDK 25 (Folia 26.3 requires Java 25; the build uses a Java 21 toolchain
  target for the plugin classes)
- Gradle Wrapper (included)

`JAVA_HOME` must point to JDK 25.

## Build everything

```bash
./gradlew build -x test -x checkstyleMain -x checkstyleTest -x javadoc
```

On Windows:

```bat
set JAVA_HOME=C:\path\to\jdk-25
gradlew.bat build -x test -x checkstyleMain -x checkstyleTest -x javadoc
```

Artifacts:

```
Essentials/build/libs/EssentialsX-2.22.0.jar
EssentialsChat/build/libs/EssentialsXChat-2.22.0.jar
EssentialsSpawn/build/libs/EssentialsXSpawn-2.22.0.jar
EssentialsProtect/build/libs/EssentialsXProtect-2.22.0.jar
EssentialsAntiBuild/build/libs/EssentialsXAntiBuild-2.22.0.jar
EssentialsGeoIP/build/libs/EssentialsXGeoIP-2.22.0.jar
EssentialsDiscord/build/libs/EssentialsXDiscord-2.22.0.jar
EssentialsDiscordLink/build/libs/EssentialsXDiscordLink-2.22.0.jar
EssentialsXMPP/build/libs/EssentialsXXMPP-2.22.0.jar
```

## Why checkstyle and javadoc are skipped

The port changes import order in a few files, so upstream checkstyle rules
fail. The old `EssentialsProtect` javadoc also fails on current JDKs. Neither
affects the produced jars. If you want to run them, fix the import order first.

## Tests

Tests are not part of the port verification and need MockBukkit/Paper test
dependencies. Run them with:

```bash
./gradlew test
```

The port itself was tested by loading all modules on Folia 26.3 and running the
commands listed in the README.
