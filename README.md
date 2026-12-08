# GuikiPatchesPixelmon

A sidemod with temporary server-side fixes for Pixelmon, starting with the raid evolution bug.

## Supported versions

| Component | Version |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.248 development baseline |
| Pixelmon | 9.4.3 |
| Java | 21 |

The mod currently requires Pixelmon 9.4.3. Other Pixelmon versions have not been tested.

## Raid evolution fix

Starting a Dynamax or Tera raid with an evolving Pokémon can leave Pixelmon without a battle controller and cause a crash.

The sidemod checks three places:

- `DenEvent.Interact` blocks opening the raid screen while a party Pokémon is evolving.
- `RaidData.start()` checks the participants before the countdown begins.
- `RaidData.startRaid()` checks again before the battle starts, as a fallback.

Blocked attempts are logged with the `[GuikiPatchesPixelmon] [RaidEvolutionBug]` prefix, including the player's name and UUID, the evolving Pokémon, and the raid's location and details. Logs are limited to once every 20 ticks per player and check. A blocked attempt does not necessarily mean the player was trying to cause the bug.

### Known limitation

The camera problem is not fully fixed. If evolution starts after the raid screen is already open, the raid's screen updates can interrupt the move learning screen before it restores the player's view. The camera can remain attached to a removed entity, and left-clicking to punch the air can disconnect the player with `Attempting to attack an invalid entity`.

The earlier checks avoid that situation when evolution is already in progress, but the final `startRaid()` fallback does not repair the camera. This is still a temporary workaround.

## Installation

1. Install Minecraft 1.21.1, NeoForge, and Pixelmon 9.4.3 in your server or singleplayer instance.
2. Download the sidemod's JAR from [Releases](https://github.com/GuikiPT/GuikiPatchesPixelmon/releases).
3. Put it in that instance's `mods` folder and restart it.

Pixelmon must be installed separately. Its JAR and decompiled code are not included in this repository or the sidemod's JAR.

## Building and debugging

Install JDK 21, clone the repository, and place the [official Pixelmon 9.4.3 JAR](https://modrinth.com/mod/pixelmon/version/9.4.3) at:

```text
libs/Pixelmon-1.21.1-9.4.3-universal.jar
```

Build with:

```bash
./gradlew build
```

The compiled mod is written to `build/libs/guikipatchespixelmon-1.0.0.jar`.

For VS Code, install the Java extensions, let the Gradle project import finish, then choose **Minecraft Client** in **Run and Debug** and press **F5**. The launch task starts the development client and attaches the debugger on port 5005.

To launch without the debugger:

```bash
./gradlew runClient
```

On Windows, use `.\gradlew.bat` instead of `./gradlew`.

### Inspecting Pixelmon locally

```bash
./gradlew decompilePixelmon
```

This writes the decompiled sources to `decompiled/pixelmon-9.4.3/` for local inspection. Both `libs/*.jar` and `decompiled/` are ignored by Git.

## Releases

Normal branch pushes and pull requests run the build checks. Releases are only published when a tag matching `<pixelmon-version>_v<mod-version>` is pushed, for example:

```bash
git tag 9.4.3_v1.0.0
git push origin 9.4.3_v1.0.0
```

Create the tag on the committed version you want to release. The workflow checks that the tag matches `pixelmon_version` and `mod_version` in `gradle.properties`, downloads and verifies Pixelmon, then builds the sidemod. After a successful build, it publishes a pre-release with the mod JAR attached. Release notes are kept in `.github/release-notes/<tag>.md`.

## Licensing

The sidemod's original code is licensed under [MIT](LICENSE.txt), copyright GuikiPT.

The NeoForge MDK template files retain their original MIT licence in [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt). That licence applies to the template files, not automatically to the sidemod's original code.

Pixelmon, Minecraft, and their mappings remain subject to their own licences. See the [Mojang mapping notice](https://github.com/NeoForged/NeoForm/blob/main/Mojang.md) for the mappings used by the development environment.

This is an unofficial sidemod and is not affiliated with Pixelmon or NeoForged.
