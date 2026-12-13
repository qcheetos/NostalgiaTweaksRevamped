# animation.player — Test Results

Build: `NostalgicTweaks-fabric-3.0.0-indev.1+26.3.jar`
World: `run/saves/TweakFlat` (superflat, quickPlay singleplayer)
Method: temporary numeric probes inside each ported mixin, plus a scripted self test that drives walk, backward walk, jump, crouch, spectator flight crouch, damage and death. Each run used only one tweak enabled (the other seven off), with a separate all-off baseline. Probes and harness were removed before the final build.

## Group ON vs OFF

| Tweak | ON | OFF |
|---|---|---|
| `oldClassicWalkBobbing` | `translateY -0.0863` applied while walking | guard blocks the translate |
| `oldClassicWalkArms` | `rx=1.8949 rz=1.3591` at walk speed 0.955 | `rx=-0.1849 rz=0` |
| `oldBackwardWalking` | `result=0`, `yBodyRot=-50` | `result=180`, `yBodyRot=0` |
| `oldVerticalBobbing` | camera pitch `-0.111` / `-0.176` applied in `bobView` | no pitch rotation |
| `oldCreativeCrouch` | flying + shift → pose `CROUCHING`, eye `1.62`, client and server overrides fired | pose `STANDING`, `crouching=false` |
| `oldSneaking` | camera and entity eye height `1.41` | `1.27` |
| `oldRandomDamage` | `hurtDir 0 -> 180` override active during hurt | no override |
| `preventDeathTopple` | `deathTime 1.02 -> 0.0` | `deathTime 1.22` kept |

## Per-flag isolation

Each row is a separate launch with only that flag enabled.

| Flag enabled | Metric changed | Baseline (all player flags off) |
|---|---|---|
| `oldClassicWalkBobbing` | `bob tweak=true translateY=-0.2497` applied | `tweak=false`, no offset |
| `oldClassicWalkArms` | `rx=0.6704 rz=1.5468 lz=-0.2830` at speed 0.871 | `rz=0 lz=0` |
| `oldBackwardWalking` | `result=0`, `yBodyRot=-50` | `result=180`, `yBodyRot=0` (see note) |
| `oldVerticalBobbing` | `pitch=-0.0799 prev=0.0 cur=-0.7985` applied | no rotation |
| `oldCreativeCrouch` | flying + shift → `CROUCHING`, `eye=1.62` | `STANDING`, `crouching=false` |
| `oldSneaking` | crouch `eye=1.41`, `avatar resultEye=1.41` | `eye=1.27`, `resultEye=1.27` |
| `oldRandomDamage` | override active, `hurtDir=0.0 random=0.0` | no override |
| `preventDeathTopple` | `deathTime=1.0200 result=0.0` | `result=1.2200` |

No cross-talk: in every isolated run only the metric of the enabled flag moved; the others stayed at baseline.

## Notes

- The isolation baseline inherited `oldMobHeadBodyTurn` from the local config, and that tweak also zeroes the `180.0F` backward rotation. The clean all-off run measured `result=180`, `yBodyRot=0`.
- Input was scripted through a temporary `KeyboardInput.tick` injector, because `ClientInput` reads the real key mappings and ignores writes to `keyPresses`.
- The third-person camera was forced so the player model renders, and spectator mode was used for persistent creative flight during the flying-crouch check.
- The death screen blocks the harness, so a dead saved player is respawned once through the vanilla respawn packet before the script continues.
- Harness files, probes, the keyboard injector and the post tick hook were removed; `git grep` for `PlayerProbe`, `PlayerSelfTest` and `KeyboardInputMixin` returns nothing.

## Harness phases

| Ticks | Phase |
|---|---|
| 4–44 | walk forward with sprint |
| 46–86 | walk backward |
| 88–148 | repeated jump pulses |
| 152–186 | ground crouch |
| 186–214 | spectator flight crouch |
| 214–240 | survival damage |
| 244+ | death and topple check |
