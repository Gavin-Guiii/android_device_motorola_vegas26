# Custom boot.img rule (BOARD_CUSTOM_BOOTIMG_MK)
#
# Matches the stock boot.img: no OS version or patch level in the header,
# and an unsigned AVB footer with the stock properties. The default rule
# would change the version KeyMint sees, which affects existing keys.

VEGAS26_BOOT_AVB_PROPS := \
    --prop com.android.build.boot.os_version:13 \
    --prop com.android.build.boot.fingerprint:motorola/vegas_og_hal/vegas:13/W1WEOS36.48-22-3-3-4-7/0cd62:user/release-keys \
    --prop com.android.build.boot.security_patch:2024-05-05

$(INSTALLED_BOOTIMAGE_TARGET): $(MKBOOTIMG) $(AVBTOOL) $(INSTALLED_KERNEL_TARGET)
	$(call pretty,"Target boot image: $@")
	$(MKBOOTIMG) --header_version $(BOARD_BOOT_HEADER_VERSION) --kernel $(INSTALLED_KERNEL_TARGET) --output $@
	$(AVBTOOL) add_hash_footer --image $@ --partition_name boot \
	    --partition_size $(BOARD_BOOTIMAGE_PARTITION_SIZE) --algorithm NONE \
	    --salt `sha256sum $(INSTALLED_KERNEL_TARGET) | cut -d " " -f 1` \
	    $(VEGAS26_BOOT_AVB_PROPS)
