SUMMARY = "Tiny zaater image"
LICENSE = "MIT"

IMAGE_INSTALL = "packagegroup-core-boot nano mosquitto tensorflow-lite init-ifupdown\
    linux-firmware-rpidistro-bcm43455 kernel-module-brcmfmac \
    kernel-module-brcmfmac-cyw \
    wpa-supplicant iw wireless-regdb-static"
IMAGE_FEATURES += "ssh-server-openssh"
IMAGE_INSTALL += "packagegroup-core-buildessential"

inherit core-image
