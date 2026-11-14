FILESEXTRAPATHS:prepend := "${THISDIR}/files:"
SRC_URI += "file://wpa_supplicant.conf"

WIFI_SSID ??= ""
WIFI_PSK ??= ""

do_install:append() {
    install -d ${D}${sysconfdir}
    install -m 0600 ${UNPACKDIR}/wpa_supplicant.conf ${D}${sysconfdir}/wpa_supplicant.conf
    sed -i -e "s|@WIFI_SSID@|${WIFI_SSID}|" -e "s|@WIFI_PSK@|${WIFI_PSK}|" ${D}${sysconfdir}/wpa_supplicant.conf
}
