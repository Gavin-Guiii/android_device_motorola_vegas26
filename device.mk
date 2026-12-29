#
# SPDX-FileCopyrightText: 2026 Gavin-Guiii
# SPDX-License-Identifier: Apache-2.0
#

# Virtual A/B with compression and userspace snapshots, as on stock.
$(call inherit-product, $(SRC_TARGET_DIR)/product/virtual_ab_ota/android_t_baseline.mk)
# fsck.f2fs, e2fsck and linker64 in vendor_boot, needed before /metadata is mounted
$(call inherit-product, $(SRC_TARGET_DIR)/product/virtual_ab_ota/launch_with_vendor_ramdisk.mk)

# Generic ramdisk (init_boot): first-stage init, snapuserd, toolbox, build.prop.
# Matches the stock init_boot ramdisk; see device/google/cuttlefish/shared/device.mk
$(call inherit-product, $(SRC_TARGET_DIR)/product/generic_ramdisk.mk)

# Dynamic partitions (super)
PRODUCT_USE_DYNAMIC_PARTITIONS := true

# Shipping API level 33, as Motorola builds it (stock overrides it to 36 at
# the end of vendor build.prop). At 34 or lower the build includes the HIDL
# base packages (hwservicemanager, hidl.allocator, ...) that the Android 13
# blobs require.
PRODUCT_SHIPPING_API_LEVEL := 33
PRODUCT_ODM_PROPERTIES += \
    ro.product.first_api_level=36

# Device IDs the TEE knows, as in the stock vendor properties. Without them apps
# ask KeyMint to attest our own names and get CANNOT_ATTEST_IDS.
PRODUCT_BRAND_FOR_ATTESTATION := motorola
PRODUCT_DEVICE_FOR_ATTESTATION := vegas
PRODUCT_MANUFACTURER_FOR_ATTESTATION := motorola
PRODUCT_MODEL_FOR_ATTESTATION := vegas
PRODUCT_NAME_FOR_ATTESTATION := vegas_og_vext

# Properties the build adds to vendor that stock doesn't have. init.mmi.rc sets
# ro.carrier from the bootloader, which fails if it already has a value.
PRODUCT_VENDOR_PROPERTY_BLACKLIST += \
    log.tag.stats_log \
    ro.carrier \
    ro.com.android.dataroaming \
    ro.config.alarm_alert \
    ro.config.notification_sound \
    ro.config.ringtone \
    ro.logd.size.stats \
    ro.virtual_ab.batch_writes \
    ro.virtual_ab.compression.xor.enabled \
    ro.virtual_ab.ublk.enabled

# vendor_boot: first-stage fstab, plus USB setup and HALs for recovery.
# The AOSP boot HAL only touches the slot metadata in misc, not preloader.
PRODUCT_COPY_FILES += \
    $(LOCAL_PATH)/fstab.mt6835:$(TARGET_COPY_OUT_VENDOR_RAMDISK)/first_stage_ramdisk/fstab.mt6835 \
    $(LOCAL_PATH)/recovery/init.recovery.mt6835.rc:$(TARGET_COPY_OUT_RECOVERY)/root/init.recovery.mt6835.rc

# A/B updates. update_engine_sideload installs packages in recovery.
# update_engine installs updates in the system and marks the new slot as
# successful after boot (Android 17 no longer starts update_verifier).
PRODUCT_PACKAGES += \
    update_engine \
    update_engine_sideload

PRODUCT_PACKAGES += \
    android.hardware.boot-service.default_recovery \
    android.hardware.fastboot-service.example_recovery \
    android.hardware.health-service.example_recovery

# Recovery pixel format, as on stock
PRODUCT_VENDOR_PROPERTIES += \
    ro.minui.pixel_format=BGRA_8888

# HALs and vendor libraries built from AOSP, as on stock
PRODUCT_PACKAGES += \
    android.hardware.audio.effect@7.0-impl \
    android.hardware.boot@1.2-service \
    android.hardware.cas@1.2-service-lazy \
    android.hardware.drm-service.clearkey \
    android.hardware.gatekeeper@1.0-impl \
    android.hardware.gatekeeper@1.0-service \
    android.hardware.health-service.example \
    android.hardware.renderscript@1.0-impl \
    android.hardware.soundtrigger@2.3-impl \
    android.hardware.thermal@1.0-impl \
    audio.r_submix.default \
    audio.usb.default \
    libaudiopreprocessing \
    libkeystore-wifi-hidl \
    sensors.dynamic_sensor_hal \
    vndservice \
    vndservicemanager

# Drops vendor modules of the base product that the device must not have, see
# vendor_overrides/Android.bp
PRODUCT_PACKAGES += \
    vegas26_vendor_overrides

# Bluetooth audio (A2DP, hearing aids), instead of the stock MediaTek modules,
# which need a MediaTek interface that the AOSP Bluetooth stack doesn't use
PRODUCT_PACKAGES += \
    android.hardware.bluetooth.audio-impl \
    audio.bluetooth.default

# Used by blobs that mix interface versions, which the build doesn't allow in
# dependencies (DISABLE_DEPS in proprietary-files.txt)
PRODUCT_PACKAGES += \
    android.hardware.audio.common-V1-ndk.vendor \
    android.hardware.radio@1.2.vendor \
    android.hardware.radio.config-V2-ndk.vendor \
    android.hardware.radio.data-V1-ndk.vendor \
    android.hardware.radio.messaging-V1-ndk.vendor \
    android.hardware.radio.modem-V1-ndk.vendor \
    android.hardware.radio.network-V1-ndk.vendor \
    android.hardware.radio.sim-V2-ndk.vendor \
    android.hardware.radio.voice-V1-ndk.vendor

# Features declared by the vendor partition
PRODUCT_PACKAGES += \
    android.hardware.audio.low_latency.prebuilt.xml \
    android.hardware.biometrics.face.prebuilt.xml \
    android.hardware.bluetooth_le.prebuilt.xml \
    android.hardware.hardware_keystore_V2.xml \
    android.hardware.sensor.accelerometer.prebuilt.xml \
    android.hardware.sensor.barometer.prebuilt.xml \
    android.hardware.sensor.compass.prebuilt.xml \
    android.hardware.sensor.gyroscope.prebuilt.xml \
    android.hardware.sensor.hifi_sensors.prebuilt.xml \
    android.hardware.sensor.light.prebuilt.xml \
    android.hardware.sensor.proximity.prebuilt.xml \
    android.hardware.sensor.stepcounter.prebuilt.xml \
    android.hardware.sensor.stepdetector.prebuilt.xml \
    android.hardware.telephony.ims.prebuilt.xml \
    android.hardware.telephony.ims.singlereg.prebuilt.xml \
    android.hardware.usb.accessory.prebuilt.xml \
    android.hardware.wifi.passpoint.prebuilt.xml \
    android.software.device_id_attestation.prebuilt.xml \
    android.software.ipsec_tunnels.prebuilt.xml \
    android.software.verified_boot.prebuilt.xml \
    handheld_core_hardware.prebuilt.xml

# Overlays. Stock keeps these in product. The ones that stock has in vendor
# (brightness curve etc.) are in the vendor repo. DisplayResVegas26 is in vendor.
PRODUCT_PACKAGES += \
    DisplayResVegas26 \
    FrameworksResVegas26 \
    SystemUIResVegas26 \
    SettingsResVegas26 \
    WifiResVegas26 \
    ApertureResVegas26

# IMS (VoLTE / VoWiFi). The stock MTK ImsService is in vendor/motorola/vegas26.
# What it needs to run on LineageOS:
#   - telephony-common-stub: TelephonyMetrics stub (removed in Android 17)
#   - moto-telephony: stub of the Moto telephony library, see ims/Android.bp
#   - mediatek-common: MTK carrier plugin loader stub, on the boot classpath
#   - libhidltransport: needed by libmtk_vt_wrapper
#   - TeleServiceVegas26: points telephony to com.mediatek.ims
#   - init.vegas26.ims.rc: disables video calling (no stock vtservice)
$(call inherit-product, hardware/lineage/compat/frameworks/compat.mk)
PRODUCT_PACKAGES += \
    moto-telephony \
    moto-telephony.xml \
    mediatek-common \
    compat_framework_overrides.xml \
    libhidltransport \
    TeleServiceVegas26 \
    init.vegas26.ims.rc

PRODUCT_BOOT_JARS += \
    system_ext:mediatek-common

# Per-SIM VoLTE / Wi-Fi calling switches in Settings, see carrieroverrides/
PRODUCT_PACKAGES += \
    Vegas26CarrierOverrides

# Charge limit: LineageOS' charging control (Settings > Battery) with the
# Motorola driver, qpnp_adaptive_charge
PRODUCT_PACKAGES += \
    vendor.lineage.health-service.default

# Used as an on/off switch: LineageOS' limit provider crashes system_server in
# the schedule modes, its toggle provider handles all modes. -1 is no limit. Off
# is a limit of 50 %, below every level where LineageOS stops charging, so the
# battery can't drain further if charging is never switched on again.
$(call soong_config_set,lineage_health,charging_control_charging_path,/sys/module/qpnp_adaptive_charge/parameters/upper_limit)
$(call soong_config_set,lineage_health,charging_control_charging_enabled,-1)
$(call soong_config_set,lineage_health,charging_control_charging_disabled,50)
$(call soong_config_set_bool,lineage_health,charging_control_supports_bypass,false)

# ART heap for 8 GB RAM, same values as stock. vendor.prop has those for 2 GB,
# which stock overrides outside vendor.
PRODUCT_PRODUCT_PROPERTIES += \
    dalvik.vm.heapstartsize=16m \
    dalvik.vm.heaptargetutilization=0.5 \
    dalvik.vm.heapminfree=8m \
    dalvik.vm.heapmaxfree=32m

# Multi-gen LRU: page reclaim with less CPU time, off by default in the kernel
PRODUCT_PACKAGES += \
    init.vegas26.mglru.rc

# Tap / double tap to wake. SystemUI doze can't use the Moto gesture sensor,
# so a small service handles it. The rc enables the touch gesture mode.
PRODUCT_PACKAGES += \
    Vegas26Gestures \
    init.vegas26.gestures.rc

# Dolby audio: turns on the effect in the vendor partition, with a settings page
# in Settings > Sound & vibration
PRODUCT_PACKAGES += \
    Vegas26Dolby

# FM radio (receive only). It also works without wired headphones (built-in
# antenna, weaker signal). The chip config is in system.prop.
PRODUCT_PACKAGES += \
    FMRadio

PRODUCT_VENDOR_PROPERTIES += \
    ro.vendor.builtin_fm_antenna_support=1

# USB accessory (AOA) IDs, needed by Android Auto. Stock sets them in system.
PRODUCT_PACKAGES += \
    init.vegas26.usb.rc

# Preferred network 26 (NR/LTE/GSM/WCDMA) for both SIM slots. Stock sets it in
# product; without it the default is 0 (WCDMA preferred). This and the Bluetooth
# and key provisioning properties below are in vendor, so GSIs get them too.
PRODUCT_VENDOR_PROPERTIES += \
    ro.telephony.default_network=26,26

# Bluetooth profiles. Since Android 13 each one is off unless enabled.
# Stock sets them in system. Same list as stock; sap.server is in vendor.prop.
PRODUCT_VENDOR_PROPERTIES += \
    bluetooth.profile.a2dp.source.enabled=true \
    bluetooth.profile.asha.central.enabled=true \
    bluetooth.profile.avrcp.target.enabled=true \
    bluetooth.profile.bas.client.enabled=true \
    bluetooth.profile.gatt.enabled=true \
    bluetooth.profile.hfp.ag.enabled=true \
    bluetooth.profile.hid.host.enabled=true \
    bluetooth.profile.map.server.enabled=true \
    bluetooth.profile.opp.enabled=true \
    bluetooth.profile.pan.nap.enabled=true \
    bluetooth.profile.pan.panu.enabled=true \
    bluetooth.profile.pbap.server.enabled=true

# Remote key provisioning: the TEE has no factory attestation keybox, keys
# come from Google's RKP server (registered at the factory). Stock sets these
# in product; without them keystore2 skips RKP and key attestation fails
# (KeyMint error -38).
PRODUCT_VENDOR_PROPERTIES += \
    remote_provisioning.hostname=remoteprovisioning.googleapis.com \
    remote_provisioning.tee.rkp_only=1

# Proprietary files. vegas26-vendor.mk is generated by extract-files.py,
# extra.mk (eSIM app, Google apps, permissions) is maintained by hand.
$(call inherit-product, vendor/motorola/vegas26/vegas26-vendor.mk)
$(call inherit-product, vendor/motorola/vegas26/extra/extra.mk)

# crDroid-only config, see crdroid/crdroid.mk
$(call inherit-product, device/motorola/vegas26/crdroid/crdroid.mk)
