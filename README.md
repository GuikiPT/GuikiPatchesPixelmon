# GuikiPatchesPixelmon

A small NeoForge sidemod that patches Pixelmon bugs until they're fixed upstream. It only runs on the server, so players don't need it installed, and it also works in singleplayer.

This branch is for Pixelmon 9.4.3 only. It uses Minecraft 1.21.1, NeoForge 21.1.248 and Java 21, and won't load with other Pixelmon versions.

## Fixes

### Raids and evolving Pokémon

Starting a Dynamax or Tera raid while one of your Pokémon is evolving crashes the server: Pixelmon refuses the battle, then tries to use it anyway. There's a second problem too. The raid screen can close the "learn a new move" screen that shows up after the evolution, which leaves your camera stuck, and left-clicking after that kicks you with `Attempting to attack an invalid entity`.

The mod blocks this at three points:

- Right-clicking a den while a party Pokémon is evolving doesn't open the raid screen.
- Pressing Start does nothing until the evolution is done.
- Right before the battle, the raid is checked again and cancelled instead of crashing.

The player gets a red chat message, at most once a second. Each blocked attempt is also logged as a warning tagged `[RaidEvolutionBug]`, with the player, the den's location and the evolving Pokémon. Most of these will just be bad timing, not someone abusing the bug.

**Known issue:** if a Pokémon starts evolving while the raid screen is already open, the camera can still get stuck. Fixing that properly needs a change in Pixelmon's client code.

## Installing

Grab the jar from [Releases](https://github.com/GuikiPT/GuikiPatchesPixelmon/releases) and drop it in the `mods` folder next to Pixelmon 9.4.3. Pixelmon isn't included.

## Building

You need JDK 21. Pixelmon isn't in the repo, so download the [9.4.3 jar](https://modrinth.com/mod/pixelmon/version/9.4.3) and put it here:

```text
libs/Pixelmon-1.21.1-9.4.3-universal.jar
```

Then:

```bash
./gradlew build
```

The jar ends up at `build/libs/GuikiPatchesPixelmon-9.4.3_v1.0.0.jar`. Use `./gradlew runClient` to start a dev client (`gradlew.bat` on Windows). In VS Code, the **Minecraft Client** launch config starts the game and attaches the debugger on port 5005.

To read Pixelmon's code, run `./gradlew decompilePixelmon`. It writes the sources to `decompiled/pixelmon-9.4.3/`. Neither `libs/*.jar` nor `decompiled/` is committed.

## Releases

Pushes and pull requests only run the build. To publish a release and mark it as latest, push a tag made of the Pixelmon version and the mod version:

```bash
git tag 9.4.3_v1.0.0
git push origin 9.4.3_v1.0.0
```

The tag has to match `pixelmon_version` and `mod_version` in `gradle.properties`. Release notes go in `.github/release-notes/<tag>.md`.

## License

MIT, see [LICENSE.txt](LICENSE.txt). The files from the NeoForge MDK template keep their own MIT licence ([TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt)). Pixelmon and Minecraft are under their own licences, and the dev environment uses Mojang's mappings ([notice](https://github.com/NeoForged/NeoForm/blob/main/Mojang.md)).

This is an unofficial project, not affiliated with Pixelmon or NeoForged.
