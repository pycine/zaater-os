SUMMARY = "Tiny zaater image"
LICENSE = "MIT"

IMAGE_INSTALL = "packagegroup-core-boot nano mosquitto tensorflow-lite init-ifupdown\
    linux-firmware-rpidistro-bcm43455 kernel-module-brcmfmac \
    kernel-module-brcmfmac-cyw \
    wpa-supplicant iw wireless-regdb-static \
    curl"
IMAGE_FEATURES += "ssh-server-openssh"
IMAGE_INSTALL += "packagegroup-core-buildessential"
IMAGE_INSTALL += "rauc libubootenv-bin"
ROOTFS_POSTPROCESS_COMMAND += "set_lab_version;"

set_lab_version() {
    echo "v1.1.0" > ${IMAGE_ROOTFS}${sysconfdir}/lab-version
}
inherit core-image
