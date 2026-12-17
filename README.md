# crDroid 17.0 device tree for the Moto G Power 2026 (vegas26)

Moto G Power 2026, XT2617, MediaTek MT6835 (Dimensity 6300), hardware variant
orlando. Based on stock firmware `W1WEOS36.48-22-3-3-4-7`.

This is the `crdroid-17.0` branch: the `lineage-24.0` branch plus crDroid
config (`crdroid/`), crDroid patches (`patches/`) and rounded corners in the
activity animations. For LineageOS, use the `lineage-24.0` branch.

## What is built

| Partition | Source |
|---|---|
| `boot`, `vendor_dlkm`, `system_dlkm` | kernel and modules built from source |
| `init_boot` | generic ramdisk |
| `vendor_boot` | DTB, modules, first-stage fstab, crDroid recovery |
| `system`, `system_ext`, `product` | crDroid 17.0 (based on LineageOS 24.0) |
| `vendor` | stock image (Android 13, VNDK 33) |
| `dtbo`, `vbmeta`, firmware | stock, not touched |

## Build

1. Get the crDroid source:

   ```sh
   mkdir crdroid && cd crdroid
   repo init -u https://github.com/crdroidandroid/android.git -b 17.0 --git-lfs --no-clone-bundle
   ```

2. Add `.repo/local_manifests/vegas26.xml`:

   ```xml
   <?xml version="1.0" encoding="UTF-8"?>
   <manifest>
     <remote name="vegas26" fetch="https://github.com/Gavin-Guiii" revision="lineage-24.0" />

     <project path="device/motorola/vegas26" name="android_device_motorola_vegas26" remote="vegas26" revision="crdroid-17.0" />
     <project path="kernel/motorola/vegas26" name="android_kernel_motorola_vegas26" remote="vegas26" clone-depth="1" />
     <project path="kernel/motorola/vegas26-modules" name="android_kernel_motorola_vegas26-modules" remote="vegas26" />
     <project path="vendor/motorola/vegas26" name="android_vendor_motorola_vegas26" remote="vegas26" />
   </manifest>
   ```

3. Sync: `repo sync -c -j8`

4. Optional: Google apps (Play Store, Android Auto). Not needed for eSIM: the
   eSIM app (EuiccGoogle) comes with the vendor repo and was tested to work
   without Google apps. To include them, add to the local manifest:

   ```xml
   <remote name="mindthegapps" fetch="https://gitlab.com/MindTheGapps" revision="cinnamonbun" />
   <project path="vendor/gapps" name="vendor_gapps" remote="mindthegapps" />
   ```

   then run `repo sync -c vendor/gapps`. They are picked up automatically when
   `vendor/gapps` exists. On crDroid they also need the `vendor_gapps` patch
   (step 6).

5. Generate your own release keys in `vendor/lineage-priv/keys`
   (see the LineageOS wiki, "Generating the keys"). With the default
   test-keys the lock screen PIN doesn't work on this phone.

6. Apply the patches in `patches/` (see `patches/README.md`):

   ```sh
   P=$PWD/device/motorola/vegas26/patches
   git -C device/lineage/sepolicy    apply $P/device_lineage_sepolicy/*.patch
   git -C packages/modules/Bluetooth apply $P/packages_modules_Bluetooth/*.patch
   git -C build/make                 apply $P/build_make/*.patch
   # only with Google apps:
   git -C vendor/gapps               apply $P/vendor_gapps/*.patch
   ```

7. Build:

   ```sh
   source build/envsetup.sh
   source vendor/lineage/vars/aosp_target_release
   lunch lineage_vegas26-$aosp_target_release-user
   m kernel        # alone first: the LTO link needs about 16 GB of RAM
   m otapackage
   ```

   Output: `out/target/product/vegas26/lineage_vegas26-ota.zip` and
   `vendor_boot.img`.

## Install

1. Unlock the bootloader. The phone must run stock `W1WEOS36.48-22-3-3-4-7`.
2. **Both slots need the stock firmware.** If the phone never installed an
   official update, slot B may be empty: flash the partitions of the stock
   firmware package to `_b` as well (`fastboot flash <partition>_b <image>`).
3. Disable verification on both slots with the stock vbmeta:

   ```sh
   fastboot --disable-verity --disable-verification flash vbmeta_a vbmeta.img
   fastboot --disable-verity --disable-verification flash vbmeta_b vbmeta.img
   ```

4. Flash crDroid recovery: `fastboot flash vendor_boot vendor_boot.img`
5. `fastboot reboot recovery`, choose **Apply update > Apply from ADB**,
   then `adb sideload lineage_vegas26-ota.zip`.
6. First install only: **Factory reset > Format data**, then reboot.

Coming from LineageOS (or switching between builds with and without Google
apps): Format data as well.

Updates: sideload the new OTA the same way, or use
**Settings > System > Updater > Local update**.
