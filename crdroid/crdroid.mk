# crDroid-only device config (branch crdroid-17.0).
# Included from device.mk.

# No blur: ro.surface_flinger.supports_background_blur is not set (default 0).
# Tested 2026-12-17: the GPU can't keep up, the UI stutters with blur on.

# crDroid face unlock (camera based). Users choose whether to enroll a face.
TARGET_FACE_UNLOCK_SUPPORTED := true

PRODUCT_PACKAGES += \
    SystemUIResVegas26crDroid \
    init.vegas26.crdroid.rc

# Hide the Reality display engine (most modes turn the screen white), see
# SettingsResVegas26crDroid.
PRODUCT_PACKAGES += \
    SettingsResVegas26crDroid

# OTA updates in the Updater: crDroid's server doesn't list vegas26, use the
# ota branch of the device repo (vegas26-crdroid.json). The zips are on
# GitHub Releases.
PRODUCT_PACKAGES += \
    UpdaterResVegas26crDroid
