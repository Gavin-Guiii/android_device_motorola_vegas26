#!/usr/bin/env -S PYTHONPATH=../../../tools/extract-utils python3
#
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

import os
from os import path
from typing import Dict, List, Tuple

from extract_utils.bp_builder import FileBpBuilder
from extract_utils.bp_encoder import BpJSONEncoder
from extract_utils.fixups_blob import (
    blob_fixup,
    blob_fixups_user_type,
)
from extract_utils.fixups_lib import (
    lib_fixups,
    lib_fixups_user_type,
)
from extract_utils.main import (
    ExtractUtils,
    ExtractUtilsModule,
)
from extract_utils.makefiles import write_packages_inclusion
from extract_utils.utils import remove_dir_contents


def lib_fixup_vendor_suffix(lib: str, partition: str, *args, **kwargs):
    return f'{lib}_{partition}' if partition == 'vendor' else None


lib_fixups: lib_fixups_user_type = {
    **lib_fixups,
    # Also in system_ext, or AOSP has another module of that name
    (
        'libOpenCL',
        'libarmnn',
        'libbt-vendor',
        'libformatter',
        'motorola.hardware.mtk.fm-V1-ndk',
        'se_extn_client',
        'vendor.mediatek.hardware.videotelephony@1.0',
    ): lib_fixup_vendor_suffix,
}  # fmt: skip

# Libraries whose C++ classes changed since Android 13. The blobs create such
# objects themselves with the old size, so they need the old libraries.
OLD_LIBS: Dict[str, Tuple[str, List[str]]] = {
    # Android 17 has bigger structs in system/audio.h (codec_provenance,
    # speaker_layout_channel_mask): the audio HAL crashed with Bluetooth audio
    'android.hardware.audio.common@7.0-util.so': (
        'android.hardware.audio.common@7.0-util-v33.so',
        [
            'vendor/lib64/android.hardware.audio@7.0-util-v33.so',
            'vendor/lib64/hw/android.hardware.audio@7.0-impl-mediatek.so',
            'vendor/lib64/hw/audio.primary.mediatek.so',
            'vendor/lib64/libaudioprimarydevicehalifclient.so',
        ],
    ),
    'android.hardware.audio.common@7.1-util.so': (
        'android.hardware.audio.common@7.1-util-v33.so',
        [
            'vendor/lib64/android.hardware.audio@7.1-util-v33.so',
            'vendor/lib64/hw/android.hardware.audio@7.1-impl-mediatek.so',
            'vendor/lib64/hw/audio.primary.mediatek.so',
            'vendor/lib64/libaudioprimarydevicehalifclient.so',
        ],
    ),
    'android.hardware.audio@7.0-util.so': (
        'android.hardware.audio@7.0-util-v33.so',
        [
            'vendor/lib64/hw/android.hardware.audio@7.0-impl-mediatek.so',
        ],
    ),
    'android.hardware.audio@7.1-util.so': (
        'android.hardware.audio@7.1-util-v33.so',
        [
            'vendor/lib64/hw/android.hardware.audio@7.1-impl-mediatek.so',
        ],
    ),
    'android.hardware.graphics.composer@2.1-resources.so': (
        'android.hardware.graphics.composer@2.1-resources-v33.so',
        [
            'vendor/bin/hw/android.hardware.graphics.composer@3.1-service',
            'vendor/lib64/android.hardware.graphics.composer@2.2-resources-v33.so',
        ],
    ),
    'android.hardware.graphics.composer@2.2-resources.so': (
        'android.hardware.graphics.composer@2.2-resources-v33.so',
        [
            'vendor/bin/hw/android.hardware.graphics.composer@3.1-service',
        ],
    ),
    'android.hardware.sensors@2.0-ScopedWakelock.so': (
        'android.hardware.sensors@2.0-ScopedWakelock-v33.so',
        [
            'vendor/bin/hw/android.hardware.sensors-service.multihal-mtk',
            'vendor/lib64/hw/android.hardware.sensors@2.X-subhal-mediatek.so',
            'vendor/lib64/sensors.moto.so',
        ],
    ),
    'audioclient-types-aidl-cpp.so': (
        'audioclient-types-aidl-cpp-v33.so',
        [
            'vendor/lib64/libaudioclient_aidl_conversion-v33.so',
            'vendor/lib64/libaudiofoundation-v33.so',
        ],
    ),
    'libalsautils.so': (
        'libalsautils-v33.so',
        [
            'vendor/lib64/hw/audio.primary.mediatek.so',
        ],
    ),
    'libaudioclient_aidl_conversion.so': (
        'libaudioclient_aidl_conversion-v33.so',
        [
            'vendor/lib64/libaudiofoundation-v33.so',
        ],
    ),
    'libaudiofoundation.so': (
        'libaudiofoundation-v33.so',
        [
            'vendor/bin/hw/android.hardware.audio.service.mediatek',
            'vendor/lib64/hw/android.hardware.audio@6.0-impl-mediatek.so',
            'vendor/lib64/hw/android.hardware.audio@7.0-impl-mediatek.so',
            'vendor/lib64/hw/android.hardware.audio@7.1-impl-mediatek.so',
        ],
    ),
    # The current library takes an ANativeWindow, the face HAL passes a
    # native_handle_t
    'libcamera2ndk_vendor.so': (
        'libcamera2ndk_vendor-v33.so',
        [
            'vendor/bin/hw/android.hardware.biometrics.face-service.face-isv',
        ],
    ),
    'libchrome.so': (
        'libchrome-v33.so',
        [
            'vendor/bin/hw/android.hardware.secure_element_snxxx@1.2-service',
            'vendor/lib64/ese_client.so',
            'vendor/lib64/ese_spi_nxp_snxxx.so',
            'vendor/lib64/jcos_client.so',
            'vendor/lib64/libstfactory-vendor.so',
            'vendor/lib64/ls_nq_client.so',
            'vendor/lib64/se_extn_client.so',
        ],
    ),
    'libcodec2.so': (
        'libcodec2-v33.so',
        [
            'vendor/bin/hw/android.hardware.media.c2@1.2-mediatek-64b',
            'vendor/bin/hw/vendor.dolby.media.c2@1.0-service',
            'vendor/lib64/libcodec2_hidl@1.0-v33.so',
            'vendor/lib64/libcodec2_hidl@1.1-v33.so',
            'vendor/lib64/libcodec2_hidl@1.2-v33.so',
            'vendor/lib64/libcodec2_hidl_plugin-v33.so',
            'vendor/lib64/libcodec2_mtk_c2store.so',
            'vendor/lib64/libcodec2_mtk_vdec.so',
            'vendor/lib64/libcodec2_mtk_venc.so',
            'vendor/lib64/libcodec2_soft_ac4dec.so',
            'vendor/lib64/libcodec2_soft_common-v33.so',
            'vendor/lib64/libcodec2_soft_ddpdec.so',
            'vendor/lib64/libcodec2_store_dolby.so',
            'vendor/lib64/libcodec2_vpp_AIMEMC_plugin.so',
            'vendor/lib64/libcodec2_vpp_AISR_plugin.so',
            'vendor/lib64/libcodec2_vpp_mi_plugin.so',
            'vendor/lib64/libcodec2_vpp_qt_plugin.so',
            'vendor/lib64/libcodec2_vpp_rs_plugin.so',
            'vendor/lib64/libsfplugin_ccodec_utils-v33.so',
        ],
    ),
    'libcodec2_hidl@1.0.so': (
        'libcodec2_hidl@1.0-v33.so',
        [
            'vendor/bin/hw/android.hardware.media.c2@1.2-mediatek-64b',
            'vendor/bin/hw/vendor.dolby.media.c2@1.0-service',
            'vendor/lib64/libcodec2_hidl@1.1-v33.so',
            'vendor/lib64/libcodec2_hidl@1.2-v33.so',
        ],
    ),
    'libcodec2_hidl@1.1.so': (
        'libcodec2_hidl@1.1-v33.so',
        [
            'vendor/bin/hw/android.hardware.media.c2@1.2-mediatek-64b',
            'vendor/bin/hw/vendor.dolby.media.c2@1.0-service',
            'vendor/lib64/libcodec2_hidl@1.2-v33.so',
        ],
    ),
    'libcodec2_hidl@1.2.so': (
        'libcodec2_hidl@1.2-v33.so',
        [
            'vendor/bin/hw/android.hardware.media.c2@1.2-mediatek-64b',
            'vendor/bin/hw/vendor.dolby.media.c2@1.0-service',
        ],
    ),
    'libcodec2_hidl_plugin.so': (
        'libcodec2_hidl_plugin-v33.so',
        [
            'vendor/lib64/libcodec2_hidl@1.0-v33.so',
            'vendor/lib64/libcodec2_hidl@1.1-v33.so',
            'vendor/lib64/libcodec2_hidl@1.2-v33.so',
        ],
    ),
    'libcodec2_soft_common.so': (
        'libcodec2_soft_common-v33.so',
        [
            'vendor/lib64/libcodec2_mtk_c2store.so',
            'vendor/lib64/libcodec2_mtk_vdec.so',
            'vendor/lib64/libcodec2_mtk_venc.so',
            'vendor/lib64/libcodec2_soft_ac4dec.so',
            'vendor/lib64/libcodec2_soft_ddpdec.so',
            'vendor/lib64/libcodec2_vpp_AIMEMC_plugin.so',
            'vendor/lib64/libcodec2_vpp_AISR_plugin.so',
            'vendor/lib64/libcodec2_vpp_mi_plugin.so',
            'vendor/lib64/libcodec2_vpp_qt_plugin.so',
            'vendor/lib64/libcodec2_vpp_rs_plugin.so',
        ],
    ),
    'libcodec2_vndk.so': (
        'libcodec2_vndk-v33.so',
        [
            'vendor/bin/hw/android.hardware.media.c2@1.2-mediatek-64b',
            'vendor/bin/hw/vendor.dolby.media.c2@1.0-service',
            'vendor/lib64/libcodec2_hidl@1.0-v33.so',
            'vendor/lib64/libcodec2_hidl@1.1-v33.so',
            'vendor/lib64/libcodec2_hidl@1.2-v33.so',
            'vendor/lib64/libcodec2_hidl_plugin-v33.so',
            'vendor/lib64/libcodec2_mtk_c2store.so',
            'vendor/lib64/libcodec2_mtk_vdec.so',
            'vendor/lib64/libcodec2_mtk_venc.so',
            'vendor/lib64/libcodec2_soft_ac4dec.so',
            'vendor/lib64/libcodec2_soft_common-v33.so',
            'vendor/lib64/libcodec2_soft_ddpdec.so',
            'vendor/lib64/libcodec2_store_dolby.so',
            'vendor/lib64/libcodec2_vpp_AIMEMC_plugin.so',
            'vendor/lib64/libcodec2_vpp_AISR_plugin.so',
            'vendor/lib64/libcodec2_vpp_mi_plugin.so',
            'vendor/lib64/libcodec2_vpp_qt_plugin.so',
            'vendor/lib64/libcodec2_vpp_rs_plugin.so',
            'vendor/lib64/libsfplugin_ccodec_utils-v33.so',
        ],
    ),
    'libgatekeeper.so': (
        'libgatekeeper-v33.so',
        [
            'vendor/lib64/hw/libMcGatekeeper.so',
            'vendor/lib64/hw/libSoftGatekeeper.so',
        ],
    ),
    'libjsoncpp.so': (
        'libjsoncpp-v33.so',
        [
            'vendor/bin/hw/android.hardware.biometrics.face-service.face-isv',
        ],
    ),
    'libmediautils_vendor.so': (
        'libmediautils_vendor-v33.so',
        [
            'vendor/lib64/hw/android.hardware.audio@7.1-impl-mediatek.so',
        ],
    ),
    'libnbaio_mono.so': (
        'libnbaio_mono-v33.so',
        [
            'vendor/lib64/hw/audio.r_submix.mediatek.so',
        ],
    ),
    'libsfplugin_ccodec_utils.so': (
        'libsfplugin_ccodec_utils-v33.so',
        [
            'vendor/lib64/libcodec2_mtk_c2store.so',
            'vendor/lib64/libcodec2_mtk_vdec.so',
            'vendor/lib64/libcodec2_mtk_venc.so',
            'vendor/lib64/libcodec2_soft_common-v33.so',
            'vendor/lib64/libcodec2_vpp_AIMEMC_plugin.so',
            'vendor/lib64/libcodec2_vpp_AISR_plugin.so',
            'vendor/lib64/libcodec2_vpp_mi_plugin.so',
            'vendor/lib64/libcodec2_vpp_qt_plugin.so',
            'vendor/lib64/libcodec2_vpp_rs_plugin.so',
        ],
    ),
    'libstagefright_bufferpool@2.0.1.so': (
        'libstagefright_bufferpool@2.0.1-v33.so',
        [
            'vendor/lib64/libcodec2_hidl@1.0-v33.so',
            'vendor/lib64/libcodec2_hidl@1.1-v33.so',
            'vendor/lib64/libcodec2_hidl@1.2-v33.so',
            'vendor/lib64/libcodec2_vndk-v33.so',
        ],
    ),
    'libstagefright_bufferqueue_helper.so': (
        'libstagefright_bufferqueue_helper-v33.so',
        [
            'vendor/lib64/libcodec2_hidl@1.0-v33.so',
            'vendor/lib64/libcodec2_hidl@1.1-v33.so',
            'vendor/lib64/libcodec2_hidl@1.2-v33.so',
        ],
    ),
    'libstagefright_foundation.so': (
        'libstagefright_foundation-v33.so',
        [
            'vendor/lib64/hw/sensors.mediatek.V2.0.so',
            'vendor/lib64/libaudioclient_aidl_conversion-v33.so',
            'vendor/lib64/libcamera2ndk_vendor-v33.so',
            'vendor/lib64/libcodec2_mtk_c2store.so',
            'vendor/lib64/libcodec2_mtk_vdec.so',
            'vendor/lib64/libcodec2_mtk_venc.so',
            'vendor/lib64/libcodec2_soft_ac4dec.so',
            'vendor/lib64/libcodec2_soft_common-v33.so',
            'vendor/lib64/libcodec2_soft_ddpdec.so',
            'vendor/lib64/libcodec2_vndk-v33.so',
            'vendor/lib64/libcodec2_vpp_AIMEMC_plugin.so',
            'vendor/lib64/libcodec2_vpp_AISR_plugin.so',
            'vendor/lib64/libcodec2_vpp_mi_plugin.so',
            'vendor/lib64/libcodec2_vpp_qt_plugin.so',
            'vendor/lib64/libcodec2_vpp_rs_plugin.so',
            'vendor/lib64/libdlbdsservice.so',
            'vendor/lib64/libdlbpreg.so',
            'vendor/lib64/libsfplugin_ccodec_utils-v33.so',
            'vendor/lib64/soundfx/libdlbvol.so',
            'vendor/lib64/soundfx/libswdap.so',
            'vendor/lib64/soundfx/libswgamedap.so',
        ],
    ),
    'libtinyxml2.so': (
        'libtinyxml2-v34.so',
        [
            'vendor/lib64/hw/audio.primary.mediatek.so',
            'vendor/lib64/hw/mt6835/vendor.mediatek.hardware.pq_aidl-impl.so',
            'vendor/lib64/lib_power_applist.so',
            'vendor/lib64/libpowerhal.so',
            'vendor/lib64/libpqxmlparser.so',
            'vendor/lib64/librt_extamp_intf.so',
        ],
    ),
    'libui.so': (
        'libui-v34.so',
        [
            'vendor/bin/fpsgo',
            'vendor/bin/gbe',
            'vendor/bin/hw/android.hardware.biometrics.face-service.face-isv',
            'vendor/bin/hw/motorola.hardware.sensorscalibrate-service',
            'vendor/bin/touch_boost',
            'vendor/lib64/lib_power_applist.so',
            'vendor/lib64/libcodec2_hidl@1.0-v33.so',
            'vendor/lib64/libcodec2_hidl@1.1-v33.so',
            'vendor/lib64/libcodec2_hidl@1.2-v33.so',
            'vendor/lib64/libcodec2_mtk_vdec.so',
            'vendor/lib64/libcodec2_mtk_venc.so',
            'vendor/lib64/libcodec2_vndk-v33.so',
            'vendor/lib64/libcodec2_vpp_AIMEMC_plugin.so',
            'vendor/lib64/libcodec2_vpp_AISR_plugin.so',
            'vendor/lib64/libmtkcam_3rdparty.vidhance.so',
            'vendor/lib64/libmtkisp_metadata.so',
            'vendor/lib64/libnpagent.so',
            'vendor/lib64/libnpagent_server.so',
            'vendor/lib64/libperfctl_vendor.so',
            'vendor/lib64/libpowerhal.so',
            'vendor/lib64/mt6835/libcam.hal3a.v3.platform.so',
            'vendor/lib64/mt6835/libcam.hal3a.v3.so',
            'vendor/lib64/mt6835/libcam.halisp.common.so',
            'vendor/lib64/mt6835/libcam.halisp.so',
            'vendor/lib64/mt6835/libcam.isptuning.so',
            'vendor/lib64/mt6835/libeffecthal.base.so',
            'vendor/lib64/mt6835/libmtkcam_grallocutils.so',
        ],
    ),
}

blob_fixups: blob_fixups_user_type = {
    # android::base::Trim, Basename and WriteStringToFd changed
    (
        'vendor/bin/hw/android.hardware.neuralnetworks-shim-service-mtk',
        'vendor/bin/hw/android.hardware.neuralnetworks-shim-service-mtk-lazy',
        'vendor/bin/hw/android.hardware.usb-aidl-service.mediatekv1.0',
        'vendor/bin/hw/com.motorola.hardware.display.touch-service',
        'vendor/bin/hw/motorola.hardware.health.storage@1.0-service',
        'vendor/lib64/android.hardware.power-service-mediatek.so',
        'vendor/lib64/ese_spi_nxp_snxxx.so',
        'vendor/lib64/hw/android.hardware.boot@1.0-impl-1.2-mtkimpl.so',
        'vendor/lib64/libmotohid.so',
        'vendor/lib64/libnvram.so',
        'vendor/lib64/libstfactory-vendor.so',
        'vendor/lib64/nfc_nci.nqx.default.hw.so',
        'vendor/lib64/sensors.moto.so',
    ): blob_fixup()
        .add_needed('libbase_shim.so'),
    # WriteStringToFd changed
    (
        'vendor/bin/hw/android.hardware.sensors-service.multihal-mtk',
        'vendor/lib64/libcodec2_hidl@1.0-v33.so',
        'vendor/lib64/libcodec2_hidl@1.1-v33.so',
        'vendor/lib64/libcodec2_hidl@1.2-v33.so',
    ): blob_fixup()
        .add_needed('libbase_shim.so'),
    'vendor/etc/init/android.hardware.sensors-service-multihal-mtk.rc': blob_fixup()
        .regex_replace('sensors-service.multihal', 'sensors-service.multihal-mtk'),
    # IRemotelyProvisionedComponent moved to its own library
    'vendor/bin/hw/android.hardware.security.keymint@2.0-service.trustonic': blob_fixup()
        .add_needed('android.hardware.security.rkp-V3-ndk.so'),
    # Same version as libui and libgralloctypes, newer versions are compatible
    (
        'vendor/lib64/libcodec2_vpp_AIMEMC_plugin.so',
        'vendor/lib64/libcodec2_vpp_AISR_plugin.so',
    ): blob_fixup()
        .replace_needed(
            'android.hardware.graphics.allocator-V1-ndk.so',
            'android.hardware.graphics.allocator-V2-ndk.so',
        )
        .replace_needed(
            'android.hardware.graphics.common-V3-ndk.so',
            'android.hardware.graphics.common-V7-ndk.so',
        ),
    'vendor/lib64/vendor.mediatek.hardware.pq_aidl-V1-ndk.so': blob_fixup()
        .replace_needed(
            'android.hardware.graphics.common-V3-ndk.so',
            'android.hardware.graphics.common-V7-ndk.so',
        ),
    # libmtkutils is MediaTek's old copy of libutils with the same symbols. Load
    # libutils first, or libbinder crashes in the old String16.
    'vendor/bin/hw/mtkfusionrild': blob_fixup()
        .add_needed('libutils.so'),
    # Uses liblog without linking to it
    'vendor/lib64/mt6835/lib3a.ae.stat.so': blob_fixup()
        .add_needed('liblog.so'),
    # libnativewindow has no such symbol version
    'vendor/lib64/mt6835/libneuralnetworks_sl_driver_mtk_prebuilt.so': blob_fixup()
        .clear_symbol_version('AHardwareBuffer_allocate')
        .clear_symbol_version('AHardwareBuffer_createFromHandle')
        .clear_symbol_version('AHardwareBuffer_describe')
        .clear_symbol_version('AHardwareBuffer_getNativeHandle')
        .clear_symbol_version('AHardwareBuffer_lock')
        .clear_symbol_version('AHardwareBuffer_release')
        .clear_symbol_version('AHardwareBuffer_unlock'),
    # SetTaskProfiles changed
    (
        'vendor/lib64/hw/hwcomposer.mtk_common.so',
        'vendor/lib64/mt6835/libcam.hal3a.v3.so',
    ): blob_fixup()
        .add_needed('libprocessgroup_shim.so'),
    'vendor/lib64/mt6835/libcam.utils.sensorprovider.so': blob_fixup()
        .add_needed('android.hardware.sensors@1.0-convert-shared.so'),
    # CBS_init and sk_dup were removed
    (
        'vendor/bin/hw/hostapd',
        'vendor/bin/hw/wpa_supplicant_mtk',
    ): blob_fixup()
        .replace_needed('libcrypto.so', 'libcrypto-v33.so')
        .replace_needed('libssl.so', 'libssl-v33.so'),
    # Exchanges libcrypto objects with wpa_supplicant
    'vendor/lib64/libkeystore-engine-wifi-hidl-v33.so': blob_fixup()
        .replace_needed('libcrypto.so', 'libcrypto-v33.so')
        .replace_needed('libssl.so', 'libssl-v33.so'),
    'vendor/bin/hw/wpa_supplicant_mtk': blob_fixup()
        .replace_needed(
            'libkeystore-engine-wifi-hidl.so',
            'libkeystore-engine-wifi-hidl-v33.so',
        ),
    # Renamed, AOSP has libraries with the same names
    (
        'vendor/lib64/libpcap-v33.so',
        'vendor/lib64/libtflite-v33.so',
        'vendor/lib64/libwifi-hal-mtk.so',
        'vendor/lib64/mt6835/libmnl-mtk.so',
    ): blob_fixup()
        .fix_soname(),
    'vendor/bin/hw/android.hardware.wifi@1.0-service-lazy': blob_fixup()
        .replace_needed('libwifi-hal.so', 'libwifi-hal-mtk.so'),
    # Bluetooth audio uses the AOSP HAL. This one is loaded by name, if it exists
    'vendor/bin/hw/android.hardware.audio.service.mediatek': blob_fixup()
        .remove_needed('vendor.mediatek.hardware.bluetooth.audio-impl.so'),
    # Without a value the feature counts as off, and MediaPlayer finds no decoder
    # for portrait videos higher than 1440 (screen recordings: black preview)
    'vendor/etc/media_codecs_c2.xml': blob_fixup()
        .regex_replace(
            '<Feature name="can-swap-width-height"/>',
            '<Feature name="can-swap-width-height" required="true"/>',
        ),
    # Game mode: waits for the MediaTek Bluetooth audio HAL, which is not used
    'vendor/etc/powerscntbl.xml': blob_fixup()
        .regex_replace(r'.*"PERF_RES_NET_BT_AUDIO_LOW_LATENCY".*\n', ''),
    'vendor/bin/mnld': blob_fixup()
        .replace_needed('libmnl.so', 'libmnl-mtk.so'),
    'vendor/etc/init/android.hardware.wifi.supplicant-service.rc': blob_fixup()
        .regex_replace('bin/hw/wpa_supplicant ', 'bin/hw/wpa_supplicant_mtk '),
    # It has no SELinux label in the stock firmware either, so it never starts
    'vendor/etc/init/hw/init.mmi.overlay.rc': blob_fixup()
        .regex_replace(r'service vendor\.mot_vsync_psd .*\n(    .*\n)+\n', ''),
    (
        'vendor/lib64/libmtk-ril.so',
        'vendor/lib64/libmtkmipc-ril.so',
    ): blob_fixup()
        .replace_needed('libtflite.so', 'libtflite-v33.so'),
    'vendor/lib64/libpkm.so': blob_fixup()
        .replace_needed('libpcap.so', 'libpcap-v33.so'),
}  # fmt: skip


for old_lib, (new_lib, users) in OLD_LIBS.items():
    for user in users:
        # A tuple key, so flatten_fixups merges it with the fixups above
        key = (user,)
        blob_fixups.setdefault(key, blob_fixup()).replace_needed(old_lib, new_lib)


class Vegas26Module(ExtractUtilsModule):
    # Extracting empties the vendor repo first. Keep the files that aren't
    # generated.
    def cleanup(self, skip_firmware: bool = False):
        remove_dir_contents(self.vendor_path, {'README.md', 'extra'})

        for proprietary_file in self.proprietary_files:
            os.makedirs(
                self.proprietary_file_vendor_path(proprietary_file),
                exist_ok=True,
            )


module = Vegas26Module(
    'vegas26',
    'motorola',
    blob_fixups=blob_fixups,
    lib_fixups=lib_fixups,
)


# extract-utils has no rule for APKs in vendor/overlay (EXTRACT_ONLY in
# proprietary-files.txt), and the build doesn't allow APKs in
# PRODUCT_COPY_FILES. Install them with prebuilt_overlay.
def write_vendor_overlays(ctx, packages_ctx):
    encoder = BpJSONEncoder(legacy=ctx.legacy)
    prefix = 'vendor/overlay/'
    package_names = []

    for file in blobs.file_list.all_files:
        if not file.dst.startswith(prefix):
            continue

        name = f'{file.root}_vendor_overlay'
        sub_dir = path.dirname(file.dst[len(prefix) :])
        builder = FileBpBuilder(
            file,
            len(prefix),
            packages_ctx.vendor_prop_rel_sub_path,
            encoder,
        ).set_owner(packages_ctx.vendor)
        (
            builder.set_rule_name('prebuilt_overlay')
            .name(name)
            .owner()
            .src()
            .set('filename', file.basename)
            .set('relative_install_path', sub_dir or None, optional=True)
            .specific()
            .write(ctx.bp_out)
        )
        package_names.append(name)

    write_packages_inclusion(package_names, ctx.product_mk_out)


blobs = module.proprietary_files[0]
blobs.add_post_makefile_generation_fn(write_vendor_overlays)

if __name__ == '__main__':
    utils = ExtractUtils.device(module)
    utils.run()
