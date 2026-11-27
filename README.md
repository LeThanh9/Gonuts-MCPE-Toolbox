# GoNuts MCPE Toolbox (Bedrock Edition 1.21+)

A high-performance in-game Floating Mod Menu & C++ Native Engine for Minecraft Bedrock on Android, porting GoNuts utility features to mobile.

## Features
- **In-Game Floating Overlay**: Draggable touch-friendly HUD (`classes7.dex`).
- **Flight**: Bypass gravity and free cam movement.
- **KillAura**: Sweep reach 5.0m attack packet automation.
- **Speed**: Movement vector acceleration.
- **NoFall**: Fall distance spoofing.
- **Fullbright / NightVision**: Max ambient brightness override.
- **ESP**: Player and entity tracer.

## How to Patch APK
```bash
python patcher/patch_apk.py Minecraft_1.21.132.apk Minecraft_Gonuts_Patched.apk classes7.dex libgonuts.so
```
Sign with `apksigner`:
```bash
apksigner sign --ks test.keystore Minecraft_Gonuts_Patched.apk
```
