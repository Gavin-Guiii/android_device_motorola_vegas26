# Patches for other crDroid repos (branch crdroid-17.0)

These are not applied by the build. Apply them by hand after every `repo sync`:

| Directory | Target repo | Apply |
|---|---|---|
| `vendor_gapps/` | `vendor/gapps` | **only when building with Google apps**: `git -C vendor/gapps apply <patch>` |
| `frameworks_av/` | `frameworks/av` | `git -C frameworks/av apply <patch>` |
| `frameworks_base/` | `frameworks/base` | `git -C frameworks/base apply <patch>` |
| `packages_apps_FMRadio/` | `packages/apps/FMRadio` | `git -C packages/apps/FMRadio apply <patch>` |
| `frameworks_opt_telephony/` | `frameworks/opt/telephony` | `git -C frameworks/opt/telephony apply <patch>` |
| `packages_apps_Settings/` | `packages/apps/Settings` | `git -C packages/apps/Settings apply <patch>` |

Compared with the `lineage-24.0` branch: `frameworks_base/0001` is not needed:
crDroid already catches the exception (`catch (e: Exception)` in
`DeviceSettingServiceConnection.kt`). `vendor_gapps` is new.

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

## frameworks_base

**0002-always-use-nonlinear-color-matrices**
- Problem: with the Natural colors, Extra dim is much darker than with the
  Saturated ones, and crDroid's Reality display engine tints the screen about
  twice as much.
- Cause: with Natural, Android calculates these color matrices for linear light.
  This display always applies them to gamma encoded values.
- Fix: always calculate them for gamma encoded values. Night Light uses the same
  values for both. Display white balance needs linear light, but this phone
  doesn't have it.

## frameworks_av

**0001-tell-dolby-about-output-changes**
- Problem: with the Dynamic Dolby profile, the volume of music goes up and down
  on the speaker and wired headphones.
- Cause: the Dolby effect needs the media volume, and only listens to the one of
  the output it was created on. When Android moves it to another output (e.g.
  from Bluetooth to the speaker), it keeps working with the old volume.
- Fix: tell the effect about its new output, with a parameter that it already
  supports. The stock audioserver does the same.

## packages_apps_FMRadio

**0001-match-driver-structs**
- Problem: two structs in `jni/fmr/fm.h` differ from the kernel driver's. The
  driver has a `deemphasis` byte before `freq`, so it had to guess which
  layout it got. The RDS group counters are `unsigned long` (8 bytes on
  64-bit) but 4 bytes in the driver: every RDS read had the wrong size and was
  dropped.
- Fix: use the driver's layout. `deemphasis` stays 0 (50 us).
- The app reads the chip config from `ro.fm.*`, see `system.prop`. The values
  come from Motorola's FM HAL.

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
