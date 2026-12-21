#!/usr/bin/env -S PYTHONPATH=../../../tools/extract-utils python3
#
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

import os
from os import path

from extract_utils.bp_builder import FileBpBuilder
from extract_utils.bp_encoder import BpJSONEncoder
from extract_utils.file import FileArgs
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
    # Also in system_ext, for ImsService
    'vendor.mediatek.hardware.videotelephony@1.0': lib_fixup_vendor_suffix,
}  # fmt: skip


class Vegas26Module(ExtractUtilsModule):
    # Extracting empties the vendor repo first. Keep the files that aren't
    # generated.
    def cleanup(self, skip_firmware: bool = False):
        remove_dir_contents(self.vendor_path, {'README.md', 'extra', 'images'})

        for proprietary_file in self.proprietary_files:
            os.makedirs(
                self.proprietary_file_vendor_path(proprietary_file),
                exist_ok=True,
            )


module = Vegas26Module(
    'vegas26',
    'motorola',
    lib_fixups=lib_fixups,
    # Copy libraries and binaries as they are instead of making Soong modules
    # of them: the vendor partition should first match stock. As modules, 225
    # of them clash with AOSP ones, and their dependencies would pull in
    # Android 17 libraries where stock uses the VNDK 33 APEX.
    check_elf=False,
)


# Files that extract-utils can't generate modules for:
#   - APKs in vendor/overlay: no rule for them, and the build doesn't allow
#     APKs in PRODUCT_COPY_FILES
#   - VINTF fragments: some have the same name as an AOSP module
# They are EXTRACT_ONLY in proprietary-files.txt and get a suffixed name here.
PREBUILT_RULES = {
    'vendor/overlay/': 'prebuilt_overlay',
    'vendor/etc/': 'prebuilt_etc_xml',
    'odm/etc/': 'prebuilt_etc_xml',
}


def write_extra_prebuilts(ctx, packages_ctx):
    encoder = BpJSONEncoder(legacy=ctx.legacy)
    package_names = []

    for file in blobs.file_list.all_files:
        if FileArgs.EXTRACT_ONLY not in file.args:
            continue

        for prefix, rule_name in PREBUILT_RULES.items():
            if file.dst.startswith(prefix):
                break
        else:
            continue

        name = f'{file.basename}_{file.partition}_prebuilt'
        sub_dir = path.dirname(file.dst[len(prefix) :])
        builder = FileBpBuilder(
            file,
            len(prefix),
            packages_ctx.vendor_prop_rel_sub_path,
            encoder,
        ).set_owner(packages_ctx.vendor)
        (
            builder.set_rule_name(rule_name)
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
blobs.add_post_makefile_generation_fn(write_extra_prebuilts)

if __name__ == '__main__':
    utils = ExtractUtils.device(module)
    utils.run()
