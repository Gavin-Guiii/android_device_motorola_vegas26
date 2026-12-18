# crDroid 17.0 device tree for the Moto G Power 2026 (vegas26)

This is the `crdroid-17.0` branch: the `lineage-24.0` branch plus crDroid
config (`crdroid/`) and crDroid patches (`patches/`).

**Read the [`lineage-24.0` README](https://github.com/Gavin-Guiii/android_device_motorola_vegas26/blob/lineage-24.0/README.md)
first** (warnings, what is built, preparation, install, VoLTE, updates). This
page only covers building crDroid.

> [!WARNING]
> **You can brick your phone.** Read the warnings in the `lineage-24.0`
> README before you flash anything.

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
   m bacon
   ```

   Output in `out/target/product/vegas26/`: the OTA zip
   (`crDroidAndroid-17.0-<date>-vegas26-v<version>.zip`). `vendor_boot.img` is in
   `obj/PACKAGING/target_files_intermediates/lineage_vegas26-target_files/IMAGES/`.
