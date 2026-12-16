#
# SPDX-FileCopyrightText: 2026 Gavin-Guiii
# SPDX-License-Identifier: Apache-2.0
#

# 64-bit only, as on stock
$(call inherit-product, $(SRC_TARGET_DIR)/product/core_64_bit_only.mk)

$(call inherit-product, $(SRC_TARGET_DIR)/product/full_base_telephony.mk)

$(call inherit-product, device/motorola/vegas26/device.mk)

$(call inherit-product, vendor/lineage/config/common_full_phone.mk)

# Product identity, from the stock build.prop
PRODUCT_NAME := lineage_vegas26
PRODUCT_DEVICE := vegas26
PRODUCT_BRAND := motorola
PRODUCT_MANUFACTURER := motorola
PRODUCT_MODEL := moto g power - 2026
