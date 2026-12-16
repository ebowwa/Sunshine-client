# Android XR

The Android build includes an experimental Android XR full-space entry point,
`SunshineXrActivity`, alongside the normal `SunshineActivity` phone/TV entry.

`SunshineXrActivity` creates a Jetpack XR session, keeps the wearer's real room
(no skybox/environment geometry, passthrough at full opacity), hides the system
main panel, and embeds `SunshineActivity` in an `ActivityPanelEntity`.

## Launch

```bash
adb shell am start -n dev.lizardbyte.app.sunshineclient/dev.lizardbyte.app.sunshineclient.SunshineXrActivity \
  --es sensorHost <telemetry-host> --ei sensorPort 48020
```

Optional extras:

| Extra                                            | Meaning                                                        |
| ---                                              | ---                                                            |
| `--ez hands true`                                | Hand-joint telemetry (needs `HAND_TRACKING`).                  |
| `--ez headPose true`                             | 6DoF head-pose telemetry (default true).                       |
| `--ez depth true`                                | Jetpack XR depth telemetry (needs `SCENE_UNDERSTANDING_FINE`). |
| `--ei depthMaxWidth 320`                         | Depth map maximum width.                                       |
| `--ei depthFps 10`                               | Depth send rate per eye.                                       |
| `--ez depthCamera true`                          | Run camera2 `DEPTH16` alongside XR depth (needs `CAMERA`).     |
| `--ei panelWidth 1920` / `--ei panelHeight 1080` | Embedded panel size.                                           |
| `--ef panelDistance -1.6` / `--ef panelY -0.15`  | Embedded panel pose.                                           |

Pre-grant the XR permissions before first launch:

```bash
adb shell pm grant dev.lizardbyte.app.sunshineclient android.permission.HAND_TRACKING
adb shell pm grant dev.lizardbyte.app.sunshineclient android.permission.SCENE_UNDERSTANDING_FINE
adb shell pm grant dev.lizardbyte.app.sunshineclient android.permission.CAMERA
```

The receiver path starts when `sensorHost` is supplied. It sends the AXR1
telemetry channel (IMU, display, head pose, hands, per-eye/camera2 depth) and
timestamped type-11 input events. Standard controller input continues to use
the SDL/Moonlight input path; the XR input channel is mirrored for host
consumers. `XrInputCodec` is a pure-Java encoder and `XrSensorStream` owns the
UDP sender.

The host-side receiver (`xr_telemetry` plus `xr_input`) is in the Sunshine host
tree and exposes `GET /api/xr/telemetry` and `GET /api/xr/input`.
