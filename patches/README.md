# Patches for other LineageOS repos

These are not applied by the build. Apply them by hand after every `repo sync`:

| Directory | Target repo | Apply |
|---|---|---|
| `frameworks_base/` | `frameworks/base` | `git -C frameworks/base apply <patch>` |
| `frameworks_opt_telephony/` | `frameworks/opt/telephony` | `git -C frameworks/opt/telephony apply <patch>` |
| `packages_apps_FMRadio/` | `packages/apps/FMRadio` | `git -C packages/apps/FMRadio apply <patch>` |
| `packages_apps_Settings/` | `packages/apps/Settings` | `git -C packages/apps/Settings apply <patch>` |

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

## packages_apps_Settings

**0001-make-charge-anyway-work**
- Problem: at the charge limit, Settings > Battery shows a "Charge anyway"
  button that does nothing. AOSP leaves its action to the vendor and LineageOS
  doesn't set one.
- Fix: send the broadcast of the "Cancel" button in LineageOS' charging
  control notification. The limit is back after unplugging.

## frameworks_opt_telephony

**0001-use-removable-esim-cards-as-physical-sims**
- Problem: with a removable eSIM card, Settings randomly shows either its
  profiles or the ones of the built-in eSIM. The system asks the eSIM app
  about each eUICC, and a refresh of one eUICC hides the profiles of the
  other. If the card isn't handled as an eSIM and is turned off in Settings,
  it disappears and can't be turned on again.
- Fix: with a built-in eSIM (`non_removable_euicc_slots`, set in
  `FrameworksResVegas26`), a removable eSIM card is used as a physical SIM.
  The eSIM app only gets the built-in one. Use the card's own app to switch
  its profiles.
