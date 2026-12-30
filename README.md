# Super Instinct

Super Instinct predicts whether an arrow will hit a moving player in [Minecraft: Java Edition](https://www.minecraft.net/) and how many ticks the player has to react. We built this fork of [Alto Clef](https://github.com/gaucho-matrero/altoclef) so a bot following a [Baritone](https://github.com/cabaletta/baritone) path could dodge or block an incoming shot.

**Minecraft 1.19.2** · **Fabric** · **Java 17** · **2021–2022 prototype** · [Mathematical guide](docs/math/README.md) · [Build and run](#build-and-run)

## In-game demos

| [Dodge by stopping][stop] | [Dodge by jumping][jump] | [Dodge skeleton arrows][skeleton] |
| :---: | :---: | :---: |
| [![An arrow in flight just after the bow fires](https://i.ytimg.com/vi/kbSDZqueH8c/mqdefault.jpg)][stop] | [![A bow aimed at a player crossing a grass field](https://i.ytimg.com/vi/xZwwnwIu9Ic/mqdefault.jpg)][jump] | [![Skeletons facing the bot in a test world](https://i.ytimg.com/vi/tdR7Gxb9jjk/mqdefault.jpg)][skeleton] |

The early tests explored [different arrow trajectories](https://www.youtube.com/watch?v=amOkU9PKZEo) and [vertical motion](https://www.youtube.com/watch?v=Rnh-gSojYYI). You can also watch a second run of the [stopping experiment](https://www.youtube.com/watch?v=t7_LrYOVkU4) and the [skeleton encounter](https://www.youtube.com/watch?v=8MFC06wTh4E).

[stop]: https://www.youtube.com/watch?v=kbSDZqueH8c
[jump]: https://www.youtube.com/watch?v=xZwwnwIu9Ic
[skeleton]: https://www.youtube.com/watch?v=tdR7Gxb9jjk

## How prediction works

An arrow can cross the player's path and still miss. What matters is **when** each gets there. We reverse-engineered Minecraft's movement rules and derived formulas for arrow flight and player motion, accounting for gravity, drag, and friction underfoot.

The tracer calculates when the arrow is inside the player's moving hitbox along each axis. Suppose those intervals are ticks 8–10 on X, 6–9 on Y, and 9–11 on Z. All three overlap only on **tick 9**. If stopping delays the X overlap until tick 10, the arrow has already cleared the player vertically.

The [mathematical guide](docs/math/README.md) derives the motion formulas from the tick updates, explains [how a single shot can cross a moving face twice](docs/math/moving.md), and walks through [the tick 9 example](docs/math/intervals.md).

### From detection to defense

1. [`ArrowThreadManager`](src/main/java/welomehandmeloweh/superinstinct/ArrowThreadManager.java) detects nearby arrows in flight and queues the calculations for worker threads.
2. [`BowArrowIntersectionTracer`](src/main/java/welomehandmeloweh/superinstinct/BowArrowIntersectionTracer.java) projects the arrow's flight and uses [`CSAlgorithm`](src/main/java/welomehandmeloweh/superinstinct/CSAlgorithm.java) to account for player movement.
3. [`IntersectionHelper`](src/main/java/welomehandmeloweh/superinstinct/IntersectionHelper.java) finds the ticks shared by all three axes. [`TraceResult`](src/main/java/welomehandmeloweh/superinstinct/TraceResult.java) records the entry and exit ticks, the side the arrow enters from, and whether it hits high or low.
4. [`BasicDefenseManager`](src/main/java/welomehandmeloweh/superinstinct/BasicDefenseManager.java) considers the earliest threats together. Depending on the time left, incoming direction, and available equipment, it can raise a shield, place a block, or attempt to teleport out of the way.

## Findings and limitations

We aimed to reproduce the server's trajectory exactly. Our calculations use double precision, but the server sends each component of the arrow's velocity as a 16-bit integer. The client starts with a rounded velocity, so the predicted position can drift from the server's trajectory as the arrow flies.

On a PC that was about ten years old at the time, predictions typically took **3–10 ms**, with a measured range of 0.5–15 ms. Running the calculations in the background lets the game continue while the bot evaluates a shot.

The [vertical solver](src/main/java/welomehandmeloweh/superinstinct/CSAlgorithmY.java) finds the intervals when the arrow is between the player's lower and upper faces. It keeps fractional times until the tracer combines the axes, including contacts during the first tick. It assumes uninterrupted free flight while the player is moving vertically. Landing before the predicted hit can change the outcome.

The [regression tests](src/test/java/welomehandmeloweh/superinstinct/CollisionTracerTest.java) cover the original Y-axis crash and a false hit on a stationary player where the tracer used the X result twice. They also compare predicted intervals with a tick-by-tick simulation.

## Build and run

Use **JDK 17** and the included Gradle wrapper. You'll need to supply the **custom Baritone JAR** separately. The [build script](build.gradle) looks in `../baritone/dist/` for the version set in [`gradle.properties`](gradle.properties).

```text
parent/
├── SuperInstinct/
└── baritone/
    └── dist/
        └── baritone-fabric-unoptimized-1.19.2_Mel_1.jar
```

From the `SuperInstinct` directory, run `./gradlew test` to check the tracer, `./gradlew build` to produce the mod in `build/libs/` or `./gradlew runClient` to launch a development client. On Windows, use `.\gradlew.bat` in place of `./gradlew`.

### Try it in a single-player test world

1. Enter `@idle` in chat to keep Alto Clef's task runner active. With `mobDefense` enabled (the default), the [mob defense chain](src/main/java/adris/altoclef/chains/MobDefenseChain.java) checks for incoming arrows.
2. Let a skeleton shoot at the bot. Look for `Strategy:` in the console to see the response and the number of ticks until predicted impact.
3. Enter `@stop` to end the task.

See [Alto Clef's usage guide](usage.md) for more commands. The [upstream development guide](develop.md) describes an older Java and Baritone setup.

## Related work

This fork also connects Baritone's schematic builder to Alto Clef's resource gathering. For example, `@build house.schem` loads `schematics/house.schem` from the game directory. The [build task](src/main/java/adris/altoclef/tasks/SchematicBuildTask.java) checks which materials are missing and asks Alto Clef to collect them.

Mob traps, teleportation during trap construction, and fixes for tasks that got stuck helped the bot [finish a build on Hard difficulty](https://www.youtube.com/watch?v=xA-V-ruogsk).

## Credits and licensing

Welomeh and Meloweh developed [Super Instinct](src/main/java/welomehandmeloweh/superinstinct/) in their spare time over twelve months, completing the prototype at the end of 2022. The [mathematical guide](docs/math/README.md) presents selected proofs from their research notebook.

The repository includes Alto Clef's [MIT license](LICENSE). The Super Instinct source files carry GPL-3.0-or-later notices. [`MeteorClientPlace`](src/main/java/welomehandmeloweh/superinstinct/MeteorClientPlace.java) credits [Meteor Client](https://github.com/MeteorDevelopment/meteor-client) for its block placement code.
