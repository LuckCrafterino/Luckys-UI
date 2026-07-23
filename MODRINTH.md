# Lucky's UI

**Client-side only. Fabric, Minecraft 1.21.11. Requires Fabric API.**

A complete crystal-PvP client toolkit — a 13-module HUD, render optimizations, and a deeply customizable theme system in one mod. **Every single feature is a toggle**, so you run exactly what you want and nothing else.

<!-- IMAGE 1: 01-hud-ingame.png -->
![Lucky's UI in game](https://raw.githubusercontent.com/LuckCrafterino/Luckys-UI/main/gallery/01-hud-ingame.png)

---

## The HUD

13 modules. Drag any of them anywhere, scale them, restyle them, or turn them off.

| Module | Shows |
|---|---|
| **Totem counter** | Totems in inventory + offhand, colored as you run low |
| **Pop counter** | Your totem pops this session, and your target's |
| **Armor HUD** | All 4 pieces with live durability %, red → green |
| **CPS** | Left / right clicks per second |
| **Keystrokes** | WASD, space and mouse buttons in your accent color |
| **Item counters** | Crystals, obsidian, pearls, gapples, egapples, XP |
| **Potion effects** | Compact list with live timers |
| **Coordinates** | XYZ + automatic Nether ↔ Overworld conversion |
| **Direction** | Facing + exact yaw |
| **Speed** | Blocks per second |
| **Ping** | Live latency, color coded |
| **FPS** | Frame rate |
| **Clock** | Real time or session timer |

**Drag-and-drop editor** with center/edge snapping, scroll to scale (50–300%), and `R` to reset whatever's under your cursor.

<!-- IMAGE 2: 02-menu-hud.png -->
![HUD settings](https://raw.githubusercontent.com/LuckCrafterino/Luckys-UI/main/gallery/02-menu-hud.png)

---

## Render options

Cleaner screen during crystal fights.

- **Instant crystal break** — attacked crystals vanish client-side immediately instead of lingering
- **Explosion particles** — Vanilla / Reduced / Off
- **Fire overlay** — Vanilla / Low / Off
- **No hurt camera shake** — steadier aim while taking hits
- **No totem pop flash**
- **Fullbright** (with safe gamma restore)
- **No vignette**

<!-- IMAGE 3: 03-menu-render.png -->
![Render settings](https://raw.githubusercontent.com/LuckCrafterino/Luckys-UI/main/gallery/03-menu-render.png)

---

## Make it yours

Most HUD mods give you a handful of preset colors. This one gives you **every** color.

- **Full HSV + hex picker** — saturation/value box, hue bar, and a hex field you can type or paste any code into
- **6 theme presets** — Lucky Purple, Ocean, Blood, Mint, Sunset, Mono
- **Chroma mode** with adjustable speed, plus wave mode that shifts hue across elements
- **Per-element overrides** — every module gets its own color mode, background + opacity + color, border, text shadow, anchor and scale, with a **live preview** while you edit
- **UI feel** — animations on/off, click sounds on/off, corner radius for both menu and HUD

<!-- IMAGE 4: 04-menu-theme.png -->
![Theme settings](https://raw.githubusercontent.com/LuckCrafterino/Luckys-UI/main/gallery/04-menu-theme.png)

---

## ⚠️ Hotbar Sync — read before enabling

Lucky's UI includes an **optional, OFF-by-default** Hotbar Sync option.

Vanilla only tells the server your selected slot changed on the next tick. Hotbar Sync sends that packet immediately, which reduces ghost totems and makes attribute swapping more reliable.

**This changes vanilla protocol timing and may be detected as a cheat. It is allowed on some communities and disallowed on many servers.** It ships disabled and warns you in chat the first time it activates on a server.

**Check your server's rules before enabling it.** Every other feature in this mod is purely visual or informational and is safe anywhere.

---

## Controls

**Right Shift** opens the menu (rebindable in Options → Controls). Everything else lives in there.

## Requirements

- [Fabric API](https://modrinth.com/mod/fabric-api) — required
- [Mod Menu](https://modrinth.com/mod/modmenu) — optional, adds a Configure button

## No automation

Lucky's UI never presses a button, places a block, swaps an item, or aims for you. It shows information and changes how the game renders. That's the whole mod.

---

*Made by Lucky 💜 · MIT licensed*
