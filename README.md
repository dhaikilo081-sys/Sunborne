# Sunborne (0.1.0, foundation)

An original solar-powered hero for Minecraft 1.20.1, Fabric, Java 17.

**Status: not yet compiled against Minecraft or played.** Only the energy and
flight maths (tests/CoreTest.java) have been run.

## Build
- Locally (JDK 17, internet): `./gradlew build` (Windows: `gradlew.bat build`). JAR in `build/libs/`.
- On GitHub: push this folder to a new repo, open Actions, download `sunborne-jar`.

## Install
Install Fabric Loader for 1.20.1, then put Fabric API and the Sunborne JAR
(not the -sources one) in `.minecraft/mods`.

## Controls
- Double-tap jump: start or stop flight (survival/adventure)
- WASD: fly where you look. Jump / sneak: up / down
- Sprint: boost from Normal to Fast
- R: cycle Precision, Normal, Fast, Supersonic
- V (hold): air brake

## Included
Solar charging, overload and recovery, momentum flight, flight pose and body
lean, energy HUD, saving, multiplayer state sync, no fall damage while charged.

## Not yet built
Sonic boom, trails, cape, first-person effects, sounds, heat beams, breath,
strength and combat, vision modes, ability wheel, transformations, weakness,
config file.

## Known limits
- Every player has powers.
- The server checks flight state and energy, but trusts client movement
  (as vanilla does) and does not enforce speed per mode.
- Dependency versions in gradle.properties are not verified by a build here.
