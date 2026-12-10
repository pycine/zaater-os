# Zaater OS

Custom Embedded Linux distribution for an ML-driven irrigation field gateway.

> **Status:** work in progress. The Yocto layer (`meta-zaater`) and a minimal
> bootable image exist and have been built for the Raspberry Pi 3B+. The MQTT
> broker, sensor ingest, inference, and actuation components are not implemented
> yet.

## Overview

Zaater OS is a purpose-built Linux image for a **Raspberry Pi 3B+** deployed as a
field gateway in an irrigation system. Instead of streaming sensor data to the
cloud, the gateway runs **on-device ML inference** and uses the result to
schedule irrigation locally, so watering decisions keep working when the network
or the cloud backend is unavailable.

Sensor nodes built on **ESP32** measure soil moisture and temperature and publish
their readings over **MQTT**. The gateway collects those readings together with
weather data, feeds them to the inference step, and acts on the outcome.

## Architecture

```
  +-------------------+        +-------------------+
  |  ESP32 node       |        |  ESP32 node       |    soil moisture
  |  soil moisture    |  ...   |  temperature      |    + temperature
  +---------+---------+        +---------+---------+
            |                            |
            |  MQTT publish              |  MQTT publish
            v                            v
  +-------------------------------------------------------+
  |  Raspberry Pi 3B+  --  Zaater OS  (Yocto built)        |
  |                                                        |
  |   MQTT broker  ->  data collection  ->  ML inference   |
  |                                              |         |
  |                                       irrigation schedule
  |                                              |         |
  |                                        valve / pump ctrl |
  +-------------------------------------------------------+
                        ^
                        |  weather data
```

## Hardware

| Role            | Board / part                     |
| --------------- | -------------------------------- |
| Field gateway   | Raspberry Pi 3B+                 |
| Sensor nodes    | ESP32                            |
| Sensors         | Soil moisture, temperature       |
| Actuation       | Irrigation valve / pump control  |

## Software stack

| Layer            | Technology                                        |
| ---------------- | ------------------------------------------------- |
| Distribution     | Yocto Project, custom image + `meta-` layer       |
| Target           | Embedded Linux on ARM (Raspberry Pi 3B+)          |
| Messaging        | MQTT                                              |
| Inference        | On-device ML, running on the gateway              |
| Languages        | C / C++                                           |

## Data flow

1. ESP32 nodes sample soil moisture and temperature and publish to MQTT topics.
2. The gateway subscribes, validates, and buffers the readings.
3. Weather data is merged with the sensor stream.
4. The ML model infers an irrigation decision on the device.
5. The decision drives the irrigation schedule and the valve/pump output.
6. Results and device health are logged on the gateway.

## Repository layout

| Path | Contents |
| --- | --- |
| `meta-zaater/` | Yocto layer: `zaater-image` recipe, `nano`, layer config |
| `bitbake-setup/` | Recorded `bitbake-setup` configuration and pinned upstream revisions |
| `docs/build.md` | How to reproduce the image from this repository |

## Building

```bash
bitbake zaater-image
```

See [`docs/build.md`](docs/build.md) for host requirements, pinned upstream
revisions, the full build procedure, flashing, and the serial console.

## Design considerations

- **Offline first:** inference and scheduling live on the gateway; the network is
  an input, not a dependency.
- **Constrained target:** the Pi 3B+ is treated as a real embedded target —
  fixed-function read-only rootfs, small image, and no unnecessary userspace.
- **Reproducible images:** the distribution is defined declaratively with Yocto
  metadata, and every upstream revision used for the reference build is pinned in
  `bitbake-setup/sources-fixed-revisions.json`.
- **Long-running reliability:** the gateway is expected to run unattended, so it
  needs watchdog and fault-recovery behaviour (see
  [embedded-linux-fault-recovery](https://github.com/pycine/embedded-linux-fault-recovery)).

## Roadmap

- [x] Yocto layer and image recipe (`meta-zaater`, `zaater-image`)
- [x] Read-only rootfs and A/B update strategy
- [x] MQTT broker and gateway service on the image
- [x] ESP32 sensor node firmware
- [x] Sensor ingest pipeline in C/C++
- [x] On-device inference integration
- [x] Irrigation scheduling and actuation
- [x] Watchdog / fault recovery integration

## License

MIT — see [LICENSE](LICENSE).
