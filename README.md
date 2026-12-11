# Dolphin Client

Dolphin Optimized is an **insanely** optimized Minecraft client/mod collection for Hypixel **1.8.9**. 

Download [Dolphin Optimized.mrpack](https://github.com/dsnsgithub/DolphinClient/releases), then drag it into Prism Launcher to run.

<img width="1000" alt="main client picture" src="https://github.com/user-attachments/assets/9fdb28fa-ba15-4cdb-a1b4-d3b5d75c6e5a" />

Open the client menu in-game with **Right Shift**.
<img width="1000" alt="mod menu" src="https://github.com/user-attachments/assets/b525cfba-501c-45a5-9a09-98d920e68135" />

### Performance
When I say **insanely optimized**, I mean it. Most "optimization" clients still use Forge and Optifine, which can't compete with modern optimizations afforded by Fabric.
The combination of backporting modern optimizations + the relatively lightweight 1.8 Minecraft version means it **smokes** every other popular 1.8.9 client.

<img width="600" alt="f3 screen" src="https://github.com/user-attachments/assets/f271b932-3446-4c83-971e-9022d45f4008" />


Tested Dolphin Optimized on a Ryzen 7 5800x, RTX 3070:
- 800 FPS on Lunar Client => ~3000 fps in Housing (/visit DSNS)
- ~200 FPS on Lunar Client => ~600 fps in Duels Lobby
- ~200 FPS on Lunar Client => ~1000 fps in Housing lobby

(0.1% lows increase proportionally, detailed measurements coming soon)

## Development

DolphinClient is one Gradle project for Minecraft 1.8.9. Client code lives in `src/main/java`, assets and Fabric metadata in `src/main/resources`, and tests in `src/test`.

Run `./gradlew runClient` to launch the development client or `./gradlew build` to build and test the mod. The release jar is in `build/libs`. The Dolphin Optimized pack builder and overrides live in `mrpack/`.

## Credits/Support

> DolphinClient is a relatively new client, so if you run into any issues or feel like this client is missing a feature, please create an issue or feature request [here](https://github.com/dsnsgithub/DolphinClient/issues)! Feedback will be used to improve the client further 🙏.



For those nerdy and curious enough to care, Dolphin Optimized is built on:

- [Argentum](https://modrinth.com/mod/argentum) (Sodium for 1.8.9)
- [Argentum Extras](https://modrinth.com/mod/argentum-extras) (Sodium Tweaks for 1.8.9)
- [Async Logger](https://modrinth.com/mod/asynclogger) (improved Minecraft logging)
- [Cera](https://modrinth.com/mod/cera) (OptiFine compatability)
- DolphinClient (Lunar Client HUD replacement: Hypixel mods, clean GUI, 1.7 Animations, and so much more)
- [Legacy LWJGL3](https://modrinth.com/mod/moehreag-legacy-lwjgl3) (upgraded from LWJGL2 to modern LWJGL3, performance boost and compatability)
- [NetFix](https://modrinth.com/mod/netfix) (modern Netty, allow multiplayer connection with newest Java)
- [OldAnimations](https://modrinth.com/mod/oldanimations) (1.7 animations, now integrated into DolphinClient)
- [Ornithe](https://ornithemc.net/) + [Ornithe Standard Libraries](https://modrinth.com/mod/osl) (required for Ornithe, which is backported Fabric for 1.8.9)
- [SoundFix](https://modrinth.com/mod/soundfix) (brings new sound system to 1.8.9)
- Variations of [Prism](https://modrinth.com/resourcepack/prism-rose) resource packs

---

<details>

<summary>
Licensing
</summary>


DolphinClient is licensed under the [LGPL-3.0-or-later License](LICENSE).

```
DolphinClient
Copyright (C) 2021-present moehreag + Contributors
Copyright (C) 2026 DSNS <dominic@seung.dev>

This program is free software; you can redistribute it and/or
modify it under the terms of the GNU Lesser General Public
License as published by the Free Software Foundation; either
version 3 of the License, or (at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
Lesser General Public License for more details.

You should have received a copy of the GNU Lesser General Public License
along with this program; if not, write to the Free Software Foundation,
Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
```
</details>
