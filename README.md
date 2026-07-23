# Lucky's UI 💜

A **crystal-PvP focused client toolkit** for Fabric — a full HUD suite, render optimizations and cosmetics in one mod. Every single feature can be toggled and repositioned from the in-game menu.

**No automation. No unfair advantages. Just clean utility.** Lucky's UI never presses a button, places a block, or swaps an item for you — it shows you information and makes the game render the way crystal players want it to.

- Minecraft **1.21.11** · Fabric
- Requires: [Fabric API](https://modrinth.com/mod/fabric-api)
- Optional: [ModMenu](https://modrinth.com/mod/modmenu) (adds a Configure button in your mods list)

## HUD modules

Each module is individually togglable, draggable and scalable in the HUD editor:

| Module | What it shows |
|---|---|
| Totem counter | Totems left in your inventory, big and readable |
| Pop counter | Your totem pops this session (+ your target's) |
| Armor HUD | All four pieces with live durability bars |
| CPS | Left/right clicks per second |
| Keystrokes | WASD + mouse buttons, lights up in your accent color |
| Item counters | End crystals, obsidian, gapples, pearls, XP |
| Potion effects | Compact effect list with timers |
| Coordinates | XYZ + automatic Nether conversion |
| Direction | Facing + yaw |
| Speed | Your movement in blocks/sec |
| Ping & FPS | Connection + frame rate at a glance |
| Clock | Session timer or real time |

## Render optimizations

- **Instant crystal break** — attacked crystals disappear client-side immediately, no lingering ghost render
- **Explosion particles** — vanilla / reduced / off
- **Fire overlay** — vanilla / low fire / off
- **No hurt camera shake**
- **No totem pop flash**
- **Fullbright**
- **No vignette**

## Cosmetics & deep customization

- **Theme presets** — Lucky Purple, Ocean, Blood, Mint, Sunset, Mono (one click restyles the whole HUD)
- Accent color with optional **chroma** mode — adjustable speed, and wave mode that varies the hue per element
- **Per-element style editor** (click any element in the HUD list): its own color (theme / custom / chroma), background (on/off + opacity + color), border + color, text shadow, anchor (left/center/right), and scale — with a **live preview**
- Drag-and-drop HUD editor with center/edge snapping and scroll-to-scale

Every single thing above is a toggle or a slider. Nothing is forced on.

## Controls

- **Right Shift** — open the Lucky's UI menu (rebindable)
- Everything else lives in the menu: toggles, colors, HUD layout editor

## License

MIT — see [LICENSE](LICENSE).
