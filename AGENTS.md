# Agent Instructions — Mandatory Read

This file is mandatory reading for any agent working in this repository. It applies to every change that ports,
fixes, or reimplements a Nostalgic Tweaks feature.

## Canonical source: Nostalgic Tweaks 2.x

The pristine 2.x source tree is the reference implementation for **every** tweak port:

```
C:\Users\sneezy\Music\Nostalgic-Tweaks-2.0.0-beta.910-rc.2\common\src\main\java\mod\adrenix\nostalgic
```

Rules:

1. **Read the 2.x implementation before writing any port code.** Locate the tweak's config field, its mixin(s), any
   helper classes, and its lang entries. Do not reconstruct behavior from memory, from the port's own code, or from
   assumptions.
2. **Never modify the 2.x source tree.** It is read-only reference material.
3. Port the 2.x logic as-is: same conditions, same math, same injection points, same order of operations. API renames
   are the only acceptable divergence.
4. Every ported file must keep the 2.x package layout under `src/main/java/mod/adrenix/nostalgic/mixin/tweak/…` so the
   mapping back to 2.x stays obvious.
5. Config JSON ids must match 2.x exactly (e.g. `animation.preventArmSway`, `eyeCandy.old2dItems`). Do not rename,
   merge, or drop tweak fields.

## Locating a port

For a tweak named by the user:

1. Find the `TweakFlag`/`TweakEnum`/`TweakNumber`/listing declaration in the 2.x `tweak/config/*.java`.
2. Read its container to get the JSON id path (`gui.nostalgic_tweaks.config.<id>` keys in
   `src/main/resources/assets/nostalgic_tweaks/lang/en_us.json`).
3. Find the corresponding mixin package in the 2.x `mixin/tweak/<category>/<group>/` folder.
4. Read every file in that package plus every helper it calls.
5. Port in the same order: config access → mixin(s) → helper(s) → assets/lang if needed.
6. Register new mixins in `src/main/resources/mixin.nostalgic_tweaks-tweaks.json` only. The four required mixins in the
   access/required configs stay untouched.

## When a 2.x API no longer exists in 26.3

The decompiled 26.3 sources are the API truth:

```
C:\Users\sneezy\AppData\Local\Temp\opencode\mc263-dec
```

1. Search the decompiled tree for the class or method replacement before changing any logic. Example: 2.x
   `ItemInHandRenderer` became `FirstPersonHandsAndItemsRenderer` in 26.3.
2. Keep the 2.x math and conditions; only swap the API surface.
3. If no equivalent exists, do not silently drop the behavior. Either:
   - reproduce it against the closest 26.3 primitive, or
   - leave a `shortcut: <the limit>, <when to upgrade>` comment in the code and record the gap in
     `docs/TWEAK-PORT-CHECKLIST.md`.
4. Never replace a ported behavior with a stub, a no-op, or a "conceptual equivalent" without recording it.

## Verification is part of the port

A tweak is not done when it compiles.

1. Build with `.\gradlew.bat :fabric:build --no-daemon --console=plain`.
2. Test in `run/saves/TweakFlat` (superflat, creative, cheats) with only the tweak under test enabled. Use
   `C:\Users\sneezy\AppData\Local\Temp\opencode\set_test_tweak.py <jsonId>` to isolate it.
3. Prefer numeric proof over eyeballing: temporary logging probes that measure the pose/state before and after the
   mixin, or an A/B comparison with the tweak on and off.
4. Remove temporary probes before committing and rebuild the final jar.
5. Mark the tweak in `docs/TWEAK-PORT-CHECKLIST.md` with `[x]` and note any known limitation.

## Live config rule

`TweakResult` memoizes each tweak value. 2.x invalidated every tweak result at the end of each tick; the port must keep
that hook (`TickEventCallbacks.onPostTick`). Without it, config changes only apply after a game restart. Any new tick
integration must preserve this invalidation.

## Feature list

`docs/TWEAK-LIST.md` is the exhaustive list of tweaks (489 entries, generated from the config fields and lang file).
`docs/TWEAK-PORT-CHECKLIST.md` tracks port status per mixin group. Both are updated when a port lands.

## Repository

All work is committed and pushed to `origin`:

```
https://github.com/qcheetos/NostalgiaTweaksRevamped.git
```

Commits must be authored and committed as `qcheetos <qcheetos@users.noreply.github.com>`. Push to `main` after every
finished change (`git push origin tweak-port-wip:main`). The `upstream` remote is the read-only Nostalgica-Reverie
source and is never pushed to.
