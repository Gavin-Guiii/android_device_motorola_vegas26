# Patches for other LineageOS repos

These are not applied by the build. Apply them by hand after every `repo sync`:

| Directory | Target repo | Apply |
|---|---|---|
| `device_lineage_sepolicy/` | `device/lineage/sepolicy` | in order: `git -C device/lineage/sepolicy apply <patch>` |
| `packages_modules_Bluetooth/` | `packages/modules/Bluetooth` | `git -C packages/modules/Bluetooth apply <patch>` |
| `frameworks_base/` | `frameworks/base` | `git -C frameworks/base apply <patch>` |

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

## frameworks_base

**0001-catch-bt-device-settings-config-exceptions**
- Problem: with Bluetooth headphones connected, opening the volume panel
  breaks SystemUI (panel closes, quick settings and lock screen clock
  disappear, can't unlock). See LineageOS/issues#972.
- Cause: GMS Fast Pair rejects our signature with a `SecurityException`.
  SettingsLib only catches `RemoteException`, so the exception cancels
  SystemUI's application coroutine scope.
- Fix: `DeviceSettingServiceConnection.kt` also catches `RuntimeException`
  and treats it as no config.
