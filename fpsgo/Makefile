#
# SPDX-FileCopyrightText: 2026 Gavin-Guiii
# SPDX-License-Identifier: Apache-2.0
#

# fpsgo.ko has no public source, so the stock module is used. It is
# "installed" like an external module (copied, not built), so kernel.mk
# puts it in vendor_dlkm and modules.dep with the others.
FPSGO := ../../../../vendor/motorola/vegas26/proprietary/vendor_dlkm/lib/modules/fpsgo.ko

all:

modules_install:
	install -D -m 644 $(FPSGO) $(INSTALL_MOD_PATH)/lib/modules/$(shell cat $(O)/include/config/kernel.release)/extra/fpsgo.ko

.PHONY: all modules_install
