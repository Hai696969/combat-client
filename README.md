# Combat Client (Fabric, Minecraft 26.4)

An original, client-side combat mod with an in-game GUI. Press **Right Shift** to open it
(rebind in Options > Controls > Key Binds > Combat Client). Everything is off by default.

| Module | What it does | Settings |
|---|---|---|
| Hitboxes | Enlarges the targeting box of other entities (real collision is untouched) | expand size 0-64 blocks (slider or exact text box), players only |
| Auto Totem | Moves a Totem of Undying into your off-hand | delay in ticks |
| Triggerbot | Attacks when your crosshair is on a target | players only, wait for cooldown |
| Kill Aura | Attacks the closest target in range | range, players only, wait for cooldown, face target |

Settings are saved to `config/bighitboxes.json`.

Most servers ban these modules and anti-cheats detect them. Use in singleplayer or where allowed.

## Build

Needs JDK 25 and Gradle 9.x.

    gradle wrapper --gradle-version 9.5.1   # once, to create ./gradlew
    ./gradlew build

The jar is in `build/libs/`. Install with Fabric Loader 0.19.5+ and Fabric API 0.169.4+26.4.

This was written against 26.x names without compiling. If the build reports a missing or renamed class, the
likely spots are: `KeyMappingHelper` import (BigHitboxesClient), `handleInventoryMouseClick`/`ClickType` (AutoTotemModule),
`Entity#getPickRadius` (EntityMixin), `client.gui.setScreen` and the widget classes (gui/).
