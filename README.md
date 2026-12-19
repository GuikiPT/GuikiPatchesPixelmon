# GuikiPatchesPixelmon

A small NeoForge sidemod that patches Pixelmon bugs until they're fixed upstream. Install it on the server for the server fixes and on each player's game for the client fixes. Either side works without the other, and it also works in singleplayer.

This branch is for Pixelmon 9.4.4 only. It uses Minecraft 1.21.1, NeoForge 21.1.248 and Java 21, and won't load with other Pixelmon versions.

## Fixes

### Raids and evolving Pokémon

Starting a Dynamax or Tera raid while one of your Pokémon is evolving crashes the server: Pixelmon refuses the battle, then tries to use it anyway. There's a second problem too. The raid screen can close the "learn a new move" screen that shows up after the evolution, which leaves your camera stuck, and left-clicking after that kicks you with `Attempting to attack an invalid entity`.

The mod blocks this at three points:

- Right-clicking a den while a party Pokémon is evolving doesn't open the raid screen.
- Pressing Start does nothing until the evolution is done.
- Right before the battle, the raid is checked again and cancelled instead of crashing.

Pixelmon 9.4.4 added its own check when a player joins a raid, but it doesn't check again when the raid starts, so a Pokémon that starts evolving after joining can still trigger the crash. The last two checks above cover that.

The player gets a red chat message, at most once a second. Each blocked attempt is also logged as a warning tagged `[RaidEvolutionBug]`, with the player, the den's location and the evolving Pokémon. Most of these will just be bad timing, not someone abusing the bug.

**Known issue:** if a Pokémon starts evolving while the raid screen is already open, the camera can still get stuck. Fixing that properly needs a change in Pixelmon's client code.

### Imposter Ditto crashes the opponent's game (client)

When a battle starts with a Ditto that has Imposter as the lead, it transforms straight away, and the other player's game crashes on the battle screen:

```text
NullPointerException: Cannot invoke "Stats.getGenderProperties(Gender)" because the return value of "PixelmonClientData.getBaseStats()" is null
```

The opponent's client is sent a species and form name that don't go together, and the HP bar code doesn't expect that. With the mod installed on the player's game, the battle screen falls back to the species' default form instead of crashing. Each unknown species and form pair is logged once as a warning tagged `[ImposterTransformCrash]`, which shows which form Pixelmon sent.

The player whose game would crash is the one who needs the mod: the opponent of the Ditto. A server can't fix this one on its own.

## Installing

Grab the jar from [Releases](https://github.com/GuikiPT/GuikiPatchesPixelmon/releases) and drop it in the `mods` folder next to Pixelmon 9.4.4, on the server, on players' games, or both. Pixelmon isn't included.

## Building

You need JDK 21. Pixelmon isn't in the repo, so download the [9.4.4 jar](https://modrinth.com/mod/pixelmon/version/9.4.4) and put it here:

```text
libs/Pixelmon-1.21.1-9.4.4-universal.jar
```

Then:

```bash
./gradlew build
```

The jar ends up at `build/libs/GuikiPatchesPixelmon-9.4.4_v1.1.0.jar`. Use `./gradlew runClient` to start a dev client (`gradlew.bat` on Windows). In VS Code, the **Minecraft Client** launch config starts the game and attaches the debugger on port 5005.

To read Pixelmon's code, run `./gradlew decompilePixelmon`. It writes the sources to `decompiled/pixelmon-9.4.4/`. Neither `libs/*.jar` nor `decompiled/` is committed.

## Releases

Pushes and pull requests only run the build. To publish a release and mark it as latest, push a tag made of the Pixelmon version and the mod version:

```bash
git tag 9.4.4_v1.1.0
git push origin 9.4.4_v1.1.0
```

The tag has to match `pixelmon_version` and `mod_version` in `gradle.properties`. Release notes go in `.github/release-notes/<tag>.md`.

## License

MIT, see [LICENSE.txt](LICENSE.txt). The files from the NeoForge MDK template keep their own MIT licence ([TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt)). Pixelmon and Minecraft are under their own licences, and the dev environment uses Mojang's mappings ([notice](https://github.com/NeoForged/NeoForm/blob/main/Mojang.md)).

This is an unofficial project, not affiliated with Pixelmon or NeoForged.
