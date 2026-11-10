# Building Zaater OS

How to reproduce the `zaater-image` for a Raspberry Pi 3B+ from this repository.

The image is built with the Yocto Project. Everything needed is declared here:
the layer lives in [`meta-zaater/`](../meta-zaater), and the exact upstream
revisions used for the reference build are pinned in
[`bitbake-setup/sources-fixed-revisions.json`](../bitbake-setup/sources-fixed-revisions.json).

## Pinned components

| Component | Repository | Series | Revision |
| --- | --- | --- | --- |
| `openembedded-core` | `https://git.openembedded.org/openembedded-core` | `wrynose` | `884a91e689d545238cfabd7926c93663950ca286` |
| `bitbake` | `https://git.openembedded.org/bitbake` | `2.18` | `6e260eb6ab1631607ea414d9ff8ede1155faa5d9` |
| `meta-yocto` | `https://git.yoctoproject.org/meta-yocto` | `wrynose` | `7c25b11156553145fa6b241a2d4f65d94438f804` |
| `meta-raspberrypi` | `https://git.yoctoproject.org/meta-raspberrypi` | `wrynose` | `919588393f41b48cb6c5d832aa35e58a19b6762d` |
| `meta-openembedded` | `https://git.openembedded.org/meta-openembedded` | `wrynose` | `c734c2cb9713dbd6d50697a9f6c25ebdf3ae589e` |
| `meta-tensorflow` | `https://git.yoctoproject.org/meta-tensorflow` | `wrynose` | `8df8899470a940cb20860a838500b22ac71b080d` |
| `meta-zaater` | this repository | — | `main` |

Note that `wrynose` is assembled from separate repositories; there is no
aggregate `poky` branch for this series. Use `openembedded-core` plus
`meta-yocto` rather than a single `poky` clone.

Three layers from `meta-openembedded` are required:

- `meta-oe` — common OpenEmbedded recipes
- `meta-python` — Python recipes (a dependency of `meta-networking`)
- `meta-networking` — provides the `mosquitto` MQTT broker installed by
  `zaater-image`; `meta-zaater` declares it as `networking-layer` in
  `LAYERDEPENDS`

The `meta-tensorflow` layer provides `tensorflow-lite` and is declared as
`meta-tensorflow` in `LAYERDEPENDS`.

## Host requirements

- A 64-bit Linux host (Ubuntu 22.04/24.04 or equivalent)
- ~50 GB of free disk for `tmp/` and `sstate-cache/`
- The packages listed in the Yocto Project Quick Build guide
  (`gawk`, `diffstat`, `chrpath`, `cpio`, `python3`, `python3-pip`,
  `python3-pexpect`, `xz-utils`, `debianutils`, `iputils-ping`,
  `python3-git`, `python3-jinja2`, `python3-subunit`, `zstd`, `liblz4-tool`,
  `file`, `locales`, `libacl1`)
- On Debian/Ubuntu, `/bin/sh` must point at `bash` (use `dpkg-reconfigure dash`)

## Option A: with `bitbake-setup`

The reference build was created with the Yocto `bitbake-setup` utility, which
records the configuration under `config/` in the build tree. The recorded
source set is checked in here:

```bash
bitbake-setup init bitbake-setup/config-upstream.json \
    --source-overrides bitbake-setup/sources-fixed-revisions.json
```

Then add this layer to the resulting build:

```bash
cd <setup-dir>/build
source oe-init-build-env .
bitbake-layers add-layer /path/to/zaater-os/meta-zaater
bitbake-layers add-layer <setup-dir>/layers/meta-openembedded/meta-oe
bitbake-layers add-layer <setup-dir>/layers/meta-openembedded/meta-python
bitbake-layers add-layer <setup-dir>/layers/meta-openembedded/meta-networking
bitbake-layers add-layer <setup-dir>/layers/meta-tensorflow
bitbake zaater-image
```

`meta-openembedded` and `meta-tensorflow` are not part of the pinned
`bitbake-setup` source set yet; clone them next to the other layers as shown
in Option B first.

## Option B: manual, from pinned revisions

```bash
export ZAATER_WS=~/yocto/zaater-os-build
mkdir -p "$ZAATER_WS/layers" && cd "$ZAATER_WS/layers"

git clone -b wrynose https://git.openembedded.org/openembedded-core
git -C openembedded-core checkout 884a91e689d545238cfabd7926c93663950ca286
git -C openembedded-core submodule update --init --recursive

git clone -b wrynose https://git.yoctoproject.org/meta-yocto
git -C meta-yocto checkout 7c25b11156553145fa6b241a2d4f65d94438f804

git clone -b wrynose https://git.yoctoproject.org/meta-raspberrypi
git -C meta-raspberrypi checkout 919588393f41b48cb6c5d832aa35e58a19b6762d

git clone -b wrynose https://git.openembedded.org/meta-openembedded
git -C meta-openembedded checkout c734c2cb9713dbd6d50697a9f6c25ebdf3ae589e

git clone -b wrynose https://git.yoctoproject.org/meta-tensorflow
git -C meta-tensorflow checkout 8df8899470a940cb20860a838500b22ac71b080d

git clone https://github.com/pycine/zaater-os
```

Create the build directory:

```bash
cd "$ZAATER_WS"
source layers/openembedded-core/oe-init-build-env build
```

`conf/bblayers.conf`:

```bitbake
BBLAYERS ?= " \
  ${TOPDIR}/../layers/openembedded-core/meta \
  ${TOPDIR}/../layers/meta-yocto/meta-poky \
  ${TOPDIR}/../layers/meta-yocto/meta-yocto-bsp \
  ${TOPDIR}/../layers/meta-raspberrypi \
  ${TOPDIR}/../layers/meta-openembedded/meta-oe \
  ${TOPDIR}/../layers/meta-openembedded/meta-python \
  ${TOPDIR}/../layers/meta-openembedded/meta-networking \
  ${TOPDIR}/../layers/meta-tensorflow \
  ${TOPDIR}/../layers/zaater-os/meta-zaater \
  "
```

`conf/local.conf` — the project-specific lines:

```bitbake
MACHINE = "raspberrypi3-64"
ENABLE_UART = "1"

# 64-bit userspace on a Pi 3B+; matches the reference build
DISTRO = "poky"

# Wi-Fi support (Pi wireless firmware and kernel modules)
MACHINE_FEATURES += "wifi"

# Required to use the Synaptics/Broadcom BCM43455 firmware
# (meta-raspberrypi's linux-firmware-rpidistro); the build fails on
# license acceptance without it
LICENSE_FLAGS_ACCEPTED:append = " synaptics-killswitch"
```

`conf/local.conf` is per-build and lives outside this repository (the build
directory is git-ignored). Keep project-wide settings here in the docs, or
move them into a distro config, rather than committing the file itself.

The Wi-Fi credentials themselves are not in `local.conf`: the layer's
`wpa-supplicant` append installs `/etc/wpa_supplicant.conf`, and the committed
copy uses `psk=<psk>` as a placeholder you must replace before building.

Build:

```bash
bitbake zaater-image
```

## Output

```
tmp/deploy/images/raspberrypi3-64/zaater-image-raspberrypi3-64.rootfs.wic.bz2
tmp/deploy/images/raspberrypi3-64/zaater-image-raspberrypi3-64.rootfs.wic.bmap
```

## Flashing

With `bmaptool` (fastest, uses the `.bmap`):

```bash
bunzip2 -k zaater-image-raspberrypi3-64.rootfs.wic.bz2
sudo bmaptool copy --bmap zaater-image-raspberrypi3-64.rootfs.wic.bmap \
    zaater-image-raspberrypi3-64.rootfs.wic /dev/sdX
```

Or with `dd`:

```bash
bzcat zaater-image-raspberrypi3-64.rootfs.wic.bz2 | sudo dd of=/dev/sdX bs=4M conv=fsync
```

## Serial console

`ENABLE_UART = "1"` enables the Pi's UART console at 115200 8N1 on GPIO14/15:

```bash
picocom -b 115200 /dev/ttyUSB0
```

Log in as `root` (no password is set on the reference image — change this
before any deployment).

## Cleaning and rebuilding

```bash
bitbake -c cleansstate zaater-image   # drop this image from sstate and tmp
bitbake zaater-image
```

`tmp/`, `sstate-cache/`, `downloads/`, and `*.wic*` are all ignored by git; keep
them out of the repository.
