# Shake v5

An Android app that reads live accelerometer/gyroscope data, displays it on screen,
detects shakes/rapid movement via a threshold, and rotates an image based on sensor input.

## Package
com.alex.shakev5

## Features
- Live X/Y/Z sensor readout
- Switch to toggle between accelerometer and gyroscope
- SeekBar to adjust the shake sensitivity threshold
- Button to start/stop the sensor session
- Log + Toast notification when shake threshold is crossed
- Image rotates based on live sensor data
- Sensor correctly starts/stops based on app lifecycle (onResume/onPause)

## Extra features implemented
1. AlertDialog (Yes/No) to confirm activating/deactivating the sensor
2. UI element (button background color) changes based on live sensor data — turns red when shaking above threshold