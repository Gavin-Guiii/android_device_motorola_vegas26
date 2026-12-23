# SELinux policy

- `vendor/`: rules for the vendor partition that `device/mediatek/sepolicy_vndr`
  doesn't have: the Motorola services, scripts, partitions and sysfs files.
  Written from the stock policy (`vendor_sepolicy.cil`), only for programs that
  this tree installs.
- `private/`: our own apps and the MediaTek IMS service, in system_ext.

`sepolicy_vndr` also adds rules to system_ext, so vendor and system_ext have to
come from the same build.
