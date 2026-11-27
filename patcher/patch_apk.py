#!/usr/bin/env python3
"""
GoNuts MCPE APK Patcher
Injects GoNuts Mod Menu (DEX) & Native C++ Engine (libgonuts.so) directly into Minecraft Bedrock APK.
"""
import os
import sys
import zipfile
import shutil
import subprocess

def patch_apk(input_apk, output_apk, dex_file, so_arm, so_arm64):
    print(f"[*] Reading base APK: {input_apk}")
    if not os.path.exists(input_apk):
        print(f"[!] Error: {input_apk} does not exist.")
        sys.exit(1)

    temp_apk = output_apk + ".tmp.zip"
    if os.path.exists(temp_apk):
        os.remove(temp_apk)

    with zipfile.ZipFile(input_apk, 'r') as zin, zipfile.ZipFile(temp_apk, 'w', compression=zipfile.ZIP_DEFLATED) as zout:
        # Copy existing files
        for item in zin.infolist():
            # Exclude existing META-INF signature to allow re-signing
            if item.filename.startswith("META-INF/"):
                continue
            zout.writestr(item, zin.read(item.filename))

        # Inject classes7.dex
        if os.path.exists(dex_file):
            print(f"[+] Injecting Mod Menu DEX as classes7.dex...")
            zout.write(dex_file, "classes7.dex")

        # Inject Native Libraries
        if os.path.exists(so_arm):
            print(f"[+] Injecting libgonuts.so into lib/armeabi-v7a/...")
            zout.write(so_arm, "lib/armeabi-v7a/libgonuts.so")
        if os.path.exists(so_arm64):
            print(f"[+] Injecting libgonuts.so into lib/arm64-v8a/...")
            zout.write(so_arm64, "lib/arm64-v8a/libgonuts.so")

    # Rename temp to output
    if os.path.exists(output_apk):
        os.remove(output_apk)
    os.rename(temp_apk, output_apk)
    print(f"[SUCCESS] Patched APK created: {output_apk}")

if __name__ == "__main__":
    if len(sys.argv) < 3:
        print("Usage: python patch_apk.py <input.apk> <output.apk> [dex_file] [so_arm] [so_arm64]")
        sys.exit(1)

    in_apk = sys.argv[1]
    out_apk = sys.argv[2]
    dex = sys.argv[3] if len(sys.argv) > 3 else "classes7.dex"
    arm = sys.argv[4] if len(sys.argv) > 4 else "libgonuts_arm.so"
    arm64 = sys.argv[5] if len(sys.argv) > 5 else "libgonuts_arm64.so"

    patch_apk(in_apk, out_apk, dex, arm, arm64)
