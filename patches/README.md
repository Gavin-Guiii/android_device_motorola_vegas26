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
