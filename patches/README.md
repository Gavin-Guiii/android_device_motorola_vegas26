# Patches for other crDroid repos (branch crdroid-17.0)

These are not applied by the build. Apply them by hand after every `repo sync`:

| Directory | Target repo | Apply |
|---|---|---|
| `vendor_gapps/` | `vendor/gapps` | **only when building with Google apps**: `git -C vendor/gapps apply <patch>` |
| `packages_apps_FMRadio/` | `packages/apps/FMRadio` | `git -C packages/apps/FMRadio apply <patch>` |
| `frameworks_base/` | `frameworks/base` | `git -C frameworks/base apply <patch>` |
| `frameworks_opt_telephony/` | `frameworks/opt/telephony` | `git -C frameworks/opt/telephony apply <patch>` |
| `packages_apps_Settings/` | `packages/apps/Settings` | `git -C packages/apps/Settings apply <patch>` |

Compared with the `lineage-24.0` branch: Lineage's `frameworks_base` patch is
not needed: crDroid already catches the exception (`catch (e: Exception)` in
`DeviceSettingServiceConnection.kt`). The `frameworks_base` patches here are
different, crDroid-only ones. `vendor_gapps` is new.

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
- Problem: FMRadio opens `/dev/fm` itself, but only vendor domains may
  open it. The stock `motorola.hardware.mtk.fm-service`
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
  property that `platform_app` may not read.
- Receive only: the MT6631 has no FM transmitter.

## frameworks_base

**0001-show-live-charging-info-on-lock-screen**
- Problem: the lock screen charging info (current, W, V) shows the charger's
  max capability (`EXTRA_MAX_CHARGING_CURRENT/VOLTAGE`), not the real power.
  A charger that only gives 6 W can show 19 W or 29 W. The Dynamic Bar chip
  only refreshed when the battery level changed, so it showed older values.
- Fix, in `KeyguardIndicationController.java`:
  - current from `BATTERY_PROPERTY_CURRENT_NOW` and battery voltage from
    `EXTRA_VOLTAGE`, W = current × voltage (power into the battery, so 1-2 W
    less than a USB meter shows);
  - read every 5 s, using crDroid's existing poll (lock screen or AOD on,
    plugged, not full), without `config_alternateFastchargeInfoUpdate`;
  - the charging string is published as `powerChargingStringFlow`, and
    `AxDynamicBarChipViewModel.kt` uses it, so the chip and the text match.
  - at the charge limit it is AOSP's "on hold to protect battery" text.

**0002-dont-wait-for-rkpd-during-boot**
- Problem: every boot waits 10 s. Without `ro.boot.vbmeta.digest`, crDroid's
  `initBootHash()` creates an attested key to read the boot hash from the TEE.
  This device only uses RKP keys, and `rkpd` can't be reached that early, so
  `system_server` waits for keystore2's timeout, and then it fails anyway.
- Fix: skip this step if `remote_provisioning.tee.rkp_only` is set. The rest
  is the same as after the timeout.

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
