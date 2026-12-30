# LineageOS 24.0 device tree for the Moto G Power 2026 (vegas26)

Moto G Power 2026, XT2617, MediaTek MT6835 (Dimensity 6300).

Based on stock firmware `W1WEOS36.48-22-3-3-4-7`.

This project was implemented with AI assistance. I have reviewed the code and
run the result on my own phone.

> [!WARNING]
> **You can brick your phone.** As far as I know there is currently no way to
> recover this phone from a hard brick. Be careful with every step, double
> check every command, and only continue if you accept that risk. You are
> responsible for what you do to your device.

## What is built

| Partition | Source |
|---|---|
| `boot`, `vendor_dlkm`, `system_dlkm` | kernel and modules built from source |
| `init_boot` | generic ramdisk |
| `vendor_boot` | DTB, modules, first-stage fstab, Lineage recovery |
| `system`, `system_ext`, `product` | LineageOS |
| `vendor` | built from stock blobs and AOSP, SELinux policy from source |
| `dtbo`, `vbmeta`, firmware | stock, not touched |

## Build

1. Get the LineageOS source:

   ```sh
   mkdir lineage && cd lineage
   repo init -u https://github.com/LineageOS/android.git -b lineage-24.0 --git-lfs
   ```

2. Add `.repo/local_manifests/vegas26.xml`:

   ```xml
   <?xml version="1.0" encoding="UTF-8"?>
   <manifest>
     <remote name="vegas26" fetch="https://github.com/Gavin-Guiii" revision="lineage-24.0" />

     <project path="device/mediatek/sepolicy_vndr" name="LineageOS/android_device_mediatek_sepolicy_vndr" remote="github" revision="lineage-24.0" />
     <project path="device/motorola/vegas26" name="android_device_motorola_vegas26" remote="vegas26" />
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
   `vendor/gapps` exists.

5. Generate your own release keys in `vendor/lineage-priv/keys`
   (see the LineageOS wiki, "Generating the keys"). With the default
   test-keys the lock screen PIN doesn't work on this phone.

6. Apply the patches in `patches/` (see `patches/README.md`):

   ```sh
   P=$PWD/device/motorola/vegas26/patches
   git -C frameworks/av              apply $P/frameworks_av/*.patch
   git -C frameworks/base            apply $P/frameworks_base/*.patch
   git -C packages/apps/FMRadio      apply $P/packages_apps_FMRadio/*.patch
   git -C frameworks/opt/telephony   apply $P/frameworks_opt_telephony/*.patch
   git -C packages/apps/Settings     apply $P/packages_apps_Settings/*.patch
   ```

7. Build:

   ```sh
   source build/envsetup.sh
   source vendor/lineage/vars/aosp_target_release
   lunch lineage_vegas26-$aosp_target_release-user
   m bacon
   ```

   Output in `out/target/product/vegas26/`: the OTA zip
   (`lineage-24.0-<date>-UNOFFICIAL-vegas26.zip`) and `vendor_boot.img`.

## Before flashing

1. **The phone must run stock `W1WEOS36.48-22-3-3-4-7`.**

   Get it here:
   <https://mirrors.lolinet.com/firmware/lenomola/2026/vegas26/official/RETUS/>

   Some `fastboot` versions don't work with Motorola's bootloader; I recommend
   [lmnflash](https://github.com/HikariCalyx/lmnflash) for the complete
   package and for single partitions.

2. **Make sure slot B has the stock firmware too.**

   Flashing the stock 4-7 firmware only writes slot A, so slot B stays empty.

   **If slot B is empty, you will brick your phone. Check your phone and flash
   the 4-7 images to `_b` yourself where needed.**

   On my phone, these 20 `_b` partitions were still empty after flashing the
   stock 4-7 firmware:

   `boot_b`, `connsys_bt_b`, `dpm_b`, `dtbo_b`, `gz_b`, `init_boot_b`, `lk_b`,
   `logo_b`, `mcf_ota_b`, `mcupm_b`, `md1img_b`, `pi_img_b`, `scp_b`,
   `spmfw_b`, `sspm_b`, `tee_b`, `vbmeta_b`, `vbmeta_system_b`, `vcp_b`,
   `vendor_boot_b`

   `super` can be skipped: it has no `_b`, the system images inside it are
   written by the install.

   **Also make sure both slots of `preloader` have the same preloader from 4-7
   as well.**

3. **Unlock the bootloader.**

For reference, my phone: XT2617V, shipped with `W1WEOS36.48-22-3-3-4-2`,
bootloader unlocked with val-unlock. After that I flashed the stock 4-7
firmware, including the stock `lk.img`. It boots normally and the bootloader
stays unlocked.

On 4-7 I also patched `md1img` with
[vegas-freedom](https://github.com/andrewwm/vegas-freedom) using
`--experimental-relocate`; it works with both eSIM and a physical SIM.

This worked for me; it does not mean it will not brick yours.

## Install

1. Check "Before flashing" above.
2. Disable verification on both slots with the stock vbmeta:

   ```sh
   fastboot --disable-verity --disable-verification flash vbmeta_a vbmeta.img
   fastboot --disable-verity --disable-verification flash vbmeta_b vbmeta.img
   ```

3. Flash Lineage recovery: `fastboot flash vendor_boot vendor_boot.img`
4. `fastboot reboot recovery`, choose **Apply update > Apply from ADB**,
   then `adb sideload <ota>.zip`.
5. First install only: **Factory reset > Format data**, then reboot.

Updates: sideload the new OTA the same way, or use
**Settings > System > Updater > Local update**.

## VoLTE and Wi-Fi calling

I tried to fix VoLTE and Wi-Fi calling. They should work, but I haven't
tested them in depth. If the settings have no VoLTE or Wi-Fi calling switch
for your carrier, turn them on in
**Settings > Network & internet > Carrier config overrides**. If it still
doesn't work, please let me know.

## Updates and support

I will most likely not move to newer stock firmware. I will try to keep up
with the system and kernel security updates, but `vendor` stays at the stock
2026-08-01 security patch level.

If you find a bug, please let me know (open an issue).
