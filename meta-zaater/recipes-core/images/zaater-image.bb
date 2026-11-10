SUMMARY = "Tiny zaater image"
LICENSE = "MIT"

IMAGE_INSTALL = "packagegroup-core-boot nano mosquitto tensorflow-lite \
    linux-firmware-rpidistro-bcm43455 kernel-module-brcmfmac \
    kernel-module-brcmfmac-cyw \
    wpa-supplicant iw wireless-regdb-static"

inherit image
