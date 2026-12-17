# Patches for other crDroid repos (branch crdroid-17.0)

These are not applied by the build. Apply them by hand after every `repo sync`:

| Directory | Target repo | Apply |
|---|---|---|
| `device_lineage_sepolicy/` | `device/lineage/sepolicy` | in order: `git -C device/lineage/sepolicy apply <patch>` |
| `packages_modules_Bluetooth/` | `packages/modules/Bluetooth` | `git -C packages/modules/Bluetooth apply <patch>` |
| `build_make/` | `build/make` | `git -C build/make apply <patch>` |
| `vendor_gapps/` | `vendor/gapps` | **only when building with Google apps**: `git -C vendor/gapps apply <patch>` |

Compared with the `lineage-24.0` branch: the sepolicy patches are the same
changes, rebased on crDroid's file. `frameworks_base` is gone: crDroid already
catches the exception (`catch (e: Exception)` in
`DeviceSettingServiceConnection.kt`). `build_make` and `vendor_gapps` are new.

## device_lineage_sepolicy

The Lineage common sepolicy assumes the device builds its own vendor
sepolicy and labels some `vendor.*` properties. The stock Moto vendor labels
the same properties differently. The common sepolicy is included last by
`build/make/core/config.mk`, so the device tree can't override it.

**0001-drop-vendor.camera.aux.packagelist**
- Both Lineage and the stock vendor define `vendor.camera.aux.packagelist`.
  init rejects duplicate prefixes (`Duplicate prefix match detected` →
  `Failed to initialize property area`) and the device reboots.
- Effect: the Moto camera HAL is fine; Lineage's aux camera exposure for
  third-party apps is not available.

**0002-drop-vendor.nfc-file_name-labels**
- Lineage labels `persist.vendor.nfc.config_file_name` / `fw_file_name` as
  `vendor_persist_nfc_prop`, overriding the stock prefix label
  `vendor_mot_nfc_prop`. Moto's `vendor_nxpnfcinfo` can't set them, so the
  NFC HAL (started by that property) never starts.
- Dropping the Lineage labels lets the stock tool pick the right config, as
  on stock.

## packages_modules_Bluetooth

**0001-route-a2dp-sw-session-to-mtk-provider**
- Problem: no media audio over Bluetooth (calls work). The stock
  `audio.bluetooth.default.so` only serves the MTK interface
  `vendor.mediatek.hardware.bluetooth.audio.IBluetoothAudioProviderFactory/default`,
  while the AOSP stack uses `android.hardware.bluetooth.audio`
  (`init_session_type ... is not ready`).
- Fix: an adapter, `mtk_provider_factory.cc`, sends A2DP software encoding
  sessions to the MTK provider and everything else to AOSP.
- Needs the AIDL in `bluetooth/mtk_audio_aidl/` of this device tree.
- Known: occasional `GetPresentationPosition: timeout` during playback, not
  audible. LE Audio and hearing aid sessions are not handled (not enabled on
  stock either).

## build_make

**0001-releasetools-fall-back-for-prebuilt-partitions**
- Problem: `m otapackage` fails at the end (`add_img_to_target_files`,
  `KeyError: 'vendor'` in `_ReadPartitionPropFile`).
- Cause: crDroid's commit d0c224ae92 ("Fix reading build props on devices
  with legacy partition layout") finds partitions by their folder in
  target_files. Our vendor is the prebuilt stock `vendor.img`, so there is
  no `VENDOR/` folder, only `IMAGES/vendor.img`.
- Fix: fall back to the upper-case name, as in LineageOS, which then only
  logs a warning.

## vendor_gapps

**Only needed when building with Google apps** (MindTheGapps `cinnamonbun` in
`vendor/gapps`). Without Google apps, skip it; the eSIM app works without
them.

**0001-drop-modules-that-crdroid-addons-provide**
- Problem: the build stops at three files that both MindTheGapps and crDroid
  install:
  - `product/lib64/libjni_latinimegoogle.so`: crDroid's LatinIME brings its
    own for swipe typing (`packages_conflict` in soong, then
    `already defined` in make).
  - `product/etc/sysconfig/google.xml` and
    `product/etc/security/fsverity/gms_fsverity_cert.der`: crDroid's
    `vendor/addons` copies its own (`overriding commands for target`).
- Fix: remove these three modules from MindTheGapps (from
  `PRODUCT_PACKAGES` and from `Android.bp`; soong makes install rules for
  every module, listed or not). crDroid's copies are used. The certificate is
  identical; `google.xml` differs only in a few power save / location
  allowlist entries.
