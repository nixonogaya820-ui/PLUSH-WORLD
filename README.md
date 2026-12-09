# PLUSH WORLD

**Your Device. Your Style. Your Language.**

PLUSH WORLD is a cross-device plush-theme project focused on visible soft 3D fur textures across supported UI surfaces.

## Current status
- Cloudflare preview: https://plush-world.nixonogaya820.workers.dev
- Five palettes: Pink Bunny, Baby Blue Plush, Purple Cloud, White Teddy, Rainbow Cotton
- Web preview demonstrates plush-style chat bubbles, keyboard keys, controls and icons.
- Android launcher, custom keyboard (IME), wallpapers and Windows companion are planned/in progress.

## Platform limitation
A normal Android app cannot force every third-party app (such as Facebook or WhatsApp) to render custom fur textures. PLUSH WORLD can provide its own launcher, keyboard, wallpapers and widgets, and use manufacturer-supported theme APIs where available. Windows can customize supported desktop elements but cannot physically change a hardware keyboard.

## Project structure
- `prototype/` — browser preview
- `android/` — Android implementation
- `desktop/` — Windows companion
- `theme-engine/` — shared theme tokens and palettes

## Owner
Maintained by the PLUSH WORLD creator.
