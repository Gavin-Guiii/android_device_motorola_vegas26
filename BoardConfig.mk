#
# SPDX-FileCopyrightText: 2026 Gavin-Guiii
# SPDX-License-Identifier: Apache-2.0
#

DEVICE_PATH := device/motorola/vegas26

# Architecture: MT6835 (Dimensity 6300), 6x Cortex-A55 + 2x Cortex-A76.
# All cores have DotProd. 64-bit only, so no TARGET_2ND_ARCH.
TARGET_ARCH := arm64
TARGET_ARCH_VARIANT := armv8-2a-dotprod
TARGET_CPU_ABI := arm64-v8a
# Same tuning as stock ART (dalvik.vm.isa.arm64.variant=cortex-a55)
TARGET_CPU_VARIANT := cortex-a55

# The stock vendor is frozen at Android 13 (vendor API 33)
BOARD_SHIPPING_API_LEVEL := 33

# Dynamic partitions, values from the stock super.img metadata
BOARD_SUPER_PARTITION_SIZE := 11475615744
BOARD_SUPER_PARTITION_GROUPS := main
# super size minus 2 MiB of metadata, as on stock
BOARD_MAIN_SIZE := 11473518592
BOARD_MAIN_PARTITION_LIST := \
    system \
    system_ext \
    product \
    vendor \
    vendor_dlkm \
    system_dlkm

# Creates the /metadata mount point in system. Without it, first-stage init
# can't move /metadata into the new root and the kernel panics.
BOARD_USES_METADATA_PARTITION := true

# Partitions. There is no odm partition: odm is a directory in vendor.
TARGET_COPY_OUT_SYSTEM_EXT := system_ext
TARGET_COPY_OUT_PRODUCT := product
TARGET_COPY_OUT_VENDOR := vendor
TARGET_COPY_OUT_VENDOR_DLKM := vendor_dlkm
TARGET_COPY_OUT_SYSTEM_DLKM := system_dlkm
TARGET_COPY_OUT_ODM := vendor/odm

# EROFS, as on stock. system_dlkm is empty (also on stock), but Lineage's
# kernel.mk expects it to be built.
BOARD_SYSTEMIMAGE_FILE_SYSTEM_TYPE := erofs
BOARD_SYSTEM_EXTIMAGE_FILE_SYSTEM_TYPE := erofs
BOARD_PRODUCTIMAGE_FILE_SYSTEM_TYPE := erofs
BOARD_VENDORIMAGE_FILE_SYSTEM_TYPE := erofs
BOARD_VENDOR_DLKMIMAGE_FILE_SYSTEM_TYPE := erofs
BOARD_SYSTEM_DLKMIMAGE_FILE_SYSTEM_TYPE := erofs

# The vendor blobs are copied as they are, not built as Soong modules (see
# extract-files.py)
BUILD_BROKEN_ELF_PREBUILT_PRODUCT_COPY_FILES := true
# About 240 of them have the same path as an AOSP module (HAL interfaces,
# default HALs, ...). The rules of PRODUCT_COPY_FILES come last and win, so the
# stock file is used. TODO: use the AOSP module where possible and drop this.
BUILD_BROKEN_DUP_RULES := true
BUILD_BROKEN_VINTF_PRODUCT_COPY_FILES := true

# Patch level of the stock vendor. Don't change it: KeyMint binds the keys to
# it, and with another value /data may no longer decrypt, also after going back
# to the stock vendor.
VENDOR_SECURITY_PATCH := 2026-08-01

# Stock vendor users and groups
TARGET_FS_CONFIG_GEN := $(DEVICE_PATH)/config.fs

# Stock vendor properties
TARGET_VENDOR_PROP := $(DEVICE_PATH)/vendor.prop

# Boot images, header v4, values from the stock images:
#   boot         kernel only (see bootimg.mk)
#   init_boot    generic ramdisk
#   vendor_boot  DTB, cmdline, modules, first-stage fstab, recovery
BOARD_BOOT_HEADER_VERSION := 4
BOARD_BOOTIMAGE_PARTITION_SIZE := 67108864
BOARD_CUSTOM_BOOTIMG := true
BOARD_CUSTOM_BOOTIMG_MK := $(DEVICE_PATH)/bootimg.mk

BOARD_INIT_BOOT_HEADER_VERSION := 4
# The make rule for init_boot only reads BOARD_MKBOOTIMG_INIT_ARGS
BOARD_MKBOOTIMG_INIT_ARGS += --header_version $(BOARD_INIT_BOOT_HEADER_VERSION)
BOARD_INIT_BOOT_IMAGE_PARTITION_SIZE := 8388608
BOARD_RAMDISK_USE_LZ4 := true

# Addresses and cmdline as on stock
BOARD_VENDOR_BOOTIMAGE_PARTITION_SIZE := 67108864
BOARD_KERNEL_BASE := 0x00000000
BOARD_KERNEL_PAGESIZE := 4096
BOARD_KERNEL_CMDLINE := bootopt=64S3,32N2,64N2 mem.enable_mglru=1 loglevel=4 initcall_debug=0
BOARD_MKBOOTIMG_ARGS := \
    --header_version $(BOARD_BOOT_HEADER_VERSION) \
    --kernel_offset 0x40000000 \
    --ramdisk_offset 0x66f00000 \
    --tags_offset 0x47c80000 \
    --dtb_offset 0x47c80000

# Recovery lives in the vendor_boot ramdisk
BOARD_MOVE_RECOVERY_RESOURCES_TO_VENDOR_BOOT := true
TARGET_RECOVERY_FSTAB := $(DEVICE_PATH)/fstab.mt6835
# /data and /metadata are f2fs
TARGET_USERIMAGES_USE_F2FS := true
# Keep text below the camera cutout, as on stock
TARGET_RECOVERY_UI_MARGIN_HEIGHT := 165
# Selects the larger recovery font
TARGET_SCREEN_DENSITY := 390

# Kernel: Motorola MMI-W1WEOS36.48-22-3-3-4-7 source with Google's
# android13-5.15 GKI releases merged in
TARGET_BOARD_PLATFORM := mt6835
# ro.product.board, as on stock
TARGET_BOOTLOADER_BOARD_NAME := vegas
BOARD_KERNEL_IMAGE_NAME := Image.gz
TARGET_KERNEL_SOURCE := kernel/motorola/vegas26
TARGET_KERNEL_CONFIG := \
    gki_defconfig \
    mgk_64_k515.config \
    ext_config/moto-mgk_64_k515.config \
    ext_config/moto-mgk_64_k515-vegas.config \
    lineage.config
TARGET_KERNEL_CONFIG_EXT := $(TARGET_KERNEL_SOURCE)/kernel/configs/entry_level.config

# Built in order, dependencies first. ":kbuild" skips the module's own Makefile.
TARGET_KERNEL_EXT_MODULE_ROOT := $(TARGET_KERNEL_SOURCE)-modules
TARGET_KERNEL_EXT_MODULES := \
    connectivity/common \
    connectivity/connfem \
    connectivity/gps/gps_stp \
    connectivity/gps/gps_pwr \
    connectivity/fmradio \
    connectivity/wlan/adaptor \
    connectivity/wlan/core/gen4m:kbuild \
    connectivity/bt/mt66xx/wmt:kbuild \
    gpu \
    motorola/drivers/sensors:kbuild \
    motorola/drivers/backlight/aw99703:kbuild \
    motorola/drivers/backlight/ktd3136:kbuild \
    motorola/drivers/regulator/ocp2138:kbuild \
    motorola/drivers/usb/typec/aw35615:kbuild \
    motorola/drivers/usb/typec/aw35615fcr:kbuild \
    motorola/drivers/power/sc8989x_charger:kbuild \
    motorola/drivers/power/sgm415xx_mmi:kbuild \
    motorola/drivers/power/nu2115a_mmi:kbuild \
    motorola/drivers/power/sc8541_mmi:kbuild \
    motorola/drivers/power/bq25980_mmi:kbuild \
    motorola/drivers/usb/typec/sc2150:kbuild \
    motorola/drivers/usb/typec/cps8851:kbuild \
    motorola/drivers/misc/hall \
    motorola/drivers/power/cps4038_mmi \
    motorola/drivers/power/mmi_pephv:kbuild \
    motorola/drivers/mmi_info:kbuild \
    motorola/drivers/misc/utag:kbuild \
    motorola/drivers/moto_binder:kbuild \
    motorola/drivers/misc/mmi_stow:kbuild \
    motorola/drivers/nfc/nxpI2C:kbuild \
    motorola/drivers/power/qpnp_adaptive_charge:kbuild \
    motorola/drivers/misc/awinic/aw862x_haptic_nv_v1:kbuild \
    motorola/drivers/moto_mmap_fault:kbuild \
    motorola/drivers/moto_sched:kbuild \
    motorola/drivers/moto_swap:kbuild \
    motorola/drivers/input/misc/fpc_fps_mmi:kbuild \
    motorola/drivers/input/misc/goodix_fps_mmi:kbuild \
    motorola/drivers/moto_f_usbnet:kbuild \
    motorola/drivers/misc/sx937x \
    motorola/drivers/input/touchscreen/ilitek_v3_mmi \
    motorola/drivers/input/touchscreen/focaltech_0flash_mmi_v3:kbuild \
    motorola/drivers/input/touchscreen/nova_0flash_mmi_v3 \
    ../../../device/motorola/vegas26/fpsgo

# DTB in vendor_boot. -@ keeps the symbols the bootloader needs to apply dtbo.
BOARD_INCLUDE_DTB_IN_BOOTIMG := true
BOARD_DTB_CFG := $(DEVICE_PATH)/dtb.cfg
TARGET_KERNEL_DTB := mediatek/mt6835.dtb

# Module build flags, verified against the stock modules
TARGET_KERNEL_ADDITIONAL_FLAGS := \
    DTC_FLAGS_mt6835=-@ \
    TARGET_BUILD_VARIANT=user \
    CONFIG_MTK_COMBO_WIFI_HIF=axi \
    MTK_COMBO_CHIP=SOC2_1X1 \
    WLAN_CHIP_ID=6835 \
    MTK_ANDROID_WMT=y \
    MTK_ANDROID_EMI=y \
    WIFI_IP_SET=1 \
    CONNAC_VER=1_0 \
    MTK_WLAN_SERVICE=yes \
    BT_PLATFORM=connac1x \
    BT_ENABLE_LOW_POWER_DEBUG=y \
    CONFIG_MOTO_MUTEX_INHERIT=y \
    CONFIG_MOTO_RWSEM_INHERIT=y \
    CONFIG_HYBRIDSWAP=y \
    CONFIG_HYBRIDSWAP_CORE=y \
    CONFIG_HYBRIDSWAP_SWAPD=y \
    CONFIG_HYBRIDSWAP_ZRAM=y \
    CONFIG_INPUT_MISC_FPC1020_SAVE_TO_CLASS_DEVICE=y \
    CONFIG_SX937X_USB_CAL=y \
    CONFIG_SX937X_MTK_KERNEL5XX_CHARGER_TYPE=y \
    CONFIG_SX937X_POWER_SUPPLY_ONLINE=y \
    CONFIG_BOARD_USES_DOUBLE_TAP_CTRL=y \
    CONFIG_INPUT_HIGH_RESOLUTION_4=y \
    CONFIG_INPUT_ILI_ENABLE_DOUBLE_TAP=y \
    CONFIG_INPUT_ILI_SET_TOUCH_STATE=y \
    CONFIG_ILI_DEBUG_INFO=y \
    CONFIG_ENABLE_TP_TM_ILI_LOG_CAPTURE=y \
    CONFIG_ILITEK_MTK_CHECK_PANEL=y \
    CONFIG_ILITEK_FW_MULTI_CHIP=y \
    CONFIG_ILI_TOUCH_LAST_TIME=y \
    CONFIG_ILITEK_RESUME_BY_DDI=y \
    CONFIG_ILITEK_CHARGER=y \
    CONFIG_ILI_TOUCH_COMPATIBILITY=y \
    CONFIG_INPUT_FOCALTECH_IC_NAME=ft8725 \
    CONFIG_INPUT_FOCALTECH_0FLASH_MMI_ENABLE_DOUBLE_TAP=y \
    CONFIG_INPUT_FOCALTECH_DEBUG_EN=y \
    CONFIG_FTS_MTK_CHECK_PANEL=y \
    CONFIG_MTK_PANEL_NOTIFICATIONS=y \
    CONFIG_FOCALTECH_CS_SETUP=y \
    CONFIG_FTS_CHECK_DEVICE_BOOTMODE_SUPPORT=y \
    CONFIG_FTS_LAST_TIME=y \
    CONFIG_FTS_IRQ_DIS_FOR_RESET=y \
    CONFIG_INPUT_NOVA_0FLASH_MMI_ENABLE_DOUBLE_TAP=y \
    CONFIG_NOVATEK_CS_SETUP=y \
    CONFIG_NOVA_MTK_CHECK_PANEL=y \
    CONFIG_NOVA_CHECK_DEVICE_BOOTMODE=y \
    CONFIG_NOVA_LOG_CAPTURE=y \
    CONFIG_NOVA_TOUCH_LAST_TIME=y \
    CONFIG_NVT_LCM_ESD_NOTIFIER=y

# Module load lists, in stock order
BOARD_VENDOR_KERNEL_MODULES_LOAD := $(strip $(shell cat $(DEVICE_PATH)/vendor_dlkm.modules.load))

BOARD_VENDOR_RAMDISK_KERNEL_MODULES_LOAD := $(strip $(shell cat $(DEVICE_PATH)/vendor_boot.modules.load))
BOARD_VENDOR_RAMDISK_RECOVERY_KERNEL_MODULES_LOAD := $(strip $(shell cat $(DEVICE_PATH)/vendor_boot.modules.load.recovery))
BOOT_KERNEL_MODULES := $(sort $(BOARD_VENDOR_RAMDISK_KERNEL_MODULES_LOAD) $(BOARD_VENDOR_RAMDISK_RECOVERY_KERNEL_MODULES_LOAD))

# A/B OTA. dtbo, vbmeta and firmware are not touched.
AB_OTA_UPDATER := true
AB_OTA_PARTITIONS := \
    boot \
    init_boot \
    vendor_boot \
    system \
    system_ext \
    product \
    vendor \
    vendor_dlkm \
    system_dlkm

# AVB is off. Flash the stock vbmeta with verification disabled:
#   fastboot --disable-verity --disable-verification flash vbmeta vbmeta.img

# SELinux: the vendor partition has the stock policy (vendor/etc/selinux, copied
# by the vendor repo). sepolicy/vendor only reaches recovery, and
# sepolicy/stock_vendor labels the files in vendor.img.
SYSTEM_EXT_PRIVATE_SEPOLICY_DIRS += $(DEVICE_PATH)/sepolicy/private
BOARD_VENDOR_SEPOLICY_DIRS += \
    $(DEVICE_PATH)/sepolicy/vendor \
    $(DEVICE_PATH)/sepolicy/stock_vendor
