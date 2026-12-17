# crDroid-only device config (branch crdroid-17.0).
# Included from device.mk.

# Blur. crDroid 16 turned it on for every device (TARGET_SUPPORTS_BLUR);
# crDroid 17 leaves it to the device. On by default, users can turn it off
# (Accessibility > Color and motion, or the Blur quick settings tile).
PRODUCT_PRODUCT_PROPERTIES += \
    ro.surface_flinger.supports_background_blur=1

# crDroid face unlock (camera based). Users choose whether to enroll a face.
TARGET_FACE_UNLOCK_SUPPORTED := true

PRODUCT_PACKAGES += \
    SystemUIResVegas26crDroid \
    init.vegas26.crdroid.rc
