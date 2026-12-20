# Patches for other crDroid repos (branch crdroid-17.0)

These are not applied by the build. Apply them by hand after every `repo sync`:

| Directory | Target repo | Apply |
|---|---|---|
| `device_lineage_sepolicy/` | `device/lineage/sepolicy` | in order: `git -C device/lineage/sepolicy apply <patch>` |
| `packages_modules_Bluetooth/` | `packages/modules/Bluetooth` | `git -C packages/modules/Bluetooth apply <patch>` |
| `build_make/` | `build/make` | `git -C build/make apply <patch>` |
| `vendor_gapps/` | `vendor/gapps` | **only when building with Google apps**: `git -C vendor/gapps apply <patch>` |
| `packages_apps_FMRadio/` | `packages/apps/FMRadio` | `git -C packages/apps/FMRadio apply <patch>` |
| `frameworks_base/` | `frameworks/base` | `git -C frameworks/base apply <patch>` |
| `packages_apps_Settings/` | `packages/apps/Settings` | `git -C packages/apps/Settings apply <patch>` |
| `packages_apps_Launcher3/` | `packages/apps/Launcher3` | `git -C packages/apps/Launcher3 apply <patch>` |

Compared with the `lineage-24.0` branch: the sepolicy patches are the same
changes, rebased on crDroid's file. The `lineage-24.0` `frameworks_base` patch is gone: crDroid already
catches the exception (`catch (e: Exception)` in
`DeviceSettingServiceConnection.kt`). `build_make`, `vendor_gapps` and the
black navigation bar patches (`frameworks_base`, `packages_apps_Settings`,
`packages_apps_Launcher3`) are new.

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

## packages_apps_FMRadio

**0001-use-moto-fm-hal**
- Problem: FMRadio opens `/dev/fm` itself, but on the stock vendor only
  vendor domains may open it. The stock `motorola.hardware.mtk.fm-service`
  owns the device and only `platform_app` and `system_server` may call it.
- Fix: a new `libfmjni` backend, `fmr_hal.cpp`, sends every `FMR_*` call to
  the Moto FM HAL (`motorola.hardware.mtk.fm.IFM/default`). It is selected
  with `$(call soong_config_set,libfmjni,vendor,motorola)` in `device.mk`.
- The app no longer uses `android:sharedUserId="android.uid.system"`, so it
  runs as `platform_app` (allowed to call the HAL) instead of `system_app`.
- Needs the AIDL in `fm/aidl/` of this device tree.
- Units: the JNI uses 100 kHz (power up, tune, scan) and 10 kHz (seek); the
  HAL takes 10 kHz and returns kHz. The HAL appends its results to the out
  arrays, so they are passed empty and the last element is read.
- Built-in antenna: `hasBuiltInFmAntennaSupport()` also reads a new
  resource, `config_builtInFmAntenna` (default false). The device tree sets
  it in `rro_overlays/FMRadioResVegas26`, so FM works without wired
  headphones (weaker signal). The existing property
  `ro.vendor.builtin_fm_antenna_support` can't be used: it is a vendor
  property and the stock vendor sepolicy doesn't let `platform_app` read it.
- Receive only: the MT6631 has no FM transmitter.

## frameworks_base, packages_apps_Settings

**0001-optional-black-navigation-bar** (frameworks/base) and
**0001-black-navigation-bar-switch** (packages/apps/Settings)
- A switch "Black navigation bar" on the three-button navigation settings
  page (under Navbar Style / Invert Layout). It writes the Secure
  setting `navbar_black_background` (0/1, default 0).
- SystemUI watches the setting. When it is on and the nav bar is in
  3-button mode, transparent / semi-transparent bar modes become
  `MODE_OPAQUE_DARK`: black background, and `LightBarController` keeps the
  buttons white (light buttons only on transparent bars). Lights-out stays
  lights-out (opaque). Gesture navigation is not changed.
- On phones the 3-button bar is drawn by Launcher3's taskbar
  (`enable_taskbar_on_phones` is on), and SystemUI's `TaskbarDelegate` sends
  it the bar mode. So both `TaskbarDelegate` (used here) and the old
  `NavigationBar` use the shared `NavBarHelper.blackNavBarMode()`.
- `TaskbarDelegate` only sends the bar mode when it changes, and a restarted
  launcher starts with the default (transparent) mode. So it sends the
  current mode again when the launcher connects (`onConnectionChanged`).
- Applied live, no reboot. Apps still draw behind the bar (edge-to-edge),
  the bottom of the content is covered by the black bar, as with any opaque
  nav bar.
- Test: `adb shell settings put secure navbar_black_background 1` (or 0).

## packages_apps_Launcher3

**0001-hotseat-height-without-qsb**
- crDroid has no QSB below the hotseat. Launcher3 then sizes the hotseat
  bar as icon size + bottom space (the nav bar inset), but the hotseat cell
  is taller than the icon (`getIconSizeWithOverlap()`, icon × 1.125) and is
  laid out from the bottom. So the bottom of the cell sits inside the
  bottom space: with 3-button navigation, about 21 px of it (161 px icons)
  is behind the nav bar. Hidden with a transparent bar, cut off by the
  black nav bar.
- Fix: without a QSB (and not vertical / inline), use the cell height for
  the hotseat bar size, in `HotseatProfile` and in the copy of that
  calculation in `WorkspaceProfile` (workspace bottom padding). The hotseat
  and the workspace move up by the difference. Always on, not tied to the
  switch.
