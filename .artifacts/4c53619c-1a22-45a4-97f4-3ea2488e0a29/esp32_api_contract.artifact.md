# ESP32 Water Tank Controller — REST API & Firmware Contract

This document outlines the exact JSON request and response payloads, HTTP endpoints, and physical unit specifications for integrating the Android app (`com.smarttank.monitor`) with the ESP32 Wokwi firmware (`sketch.ino`).

---

## 1. Hardware Pinout & Architecture Overview
- **Ultrasonic Sensor (HC-SR04):** `TRIG = GPIO 5`, `ECHO = GPIO 18`
- **Relay Actuation (Water Pump):** `RELAY = GPIO 19` (Active-Low: `LOW` = Pump ON, `HIGH` = Pump OFF)
- **Local Persistence:** ESP32 EEPROM / NVS stores tank calibration baseline (`empty_distance_cm`, `full_distance_cm`), capacity, and hysteresis thresholds (`pump_start_percent`, `pump_stop_percent`).
- **Failsafe Autocutoff:** The ESP32 evaluates hysteresis and safety limits locally in real time. Even if Wi-Fi drops, the ESP32 automatically shuts off the pump when reaching `pump_stop_percent` (e.g., 95% / overflow protection).

---

## 2. REST API Endpoints & Payloads

### A. GET `/api/status`
Returns real-time telemetry from the HC-SR04 sensor, pump status, and operating mode.

**Response (`200 OK`):**
```json
{
  "distance_cm": 50.0,
  "water_level_cm": 150.0,
  "percentage": 75,
  "volume_litres": 750.0,
  "pump_state": "OFF",
  "pump_mode": "AUTOMATIC",
  "sensor_valid": true,
  "device_uptime_sec": 3600,
  "status_message": "System Normal - Hysteresis Active"
}
```

---

### B. GET `/api/settings`
Returns current tank configuration, calibration dimensions, and hysteresis thresholds stored on the ESP32.

**Response (`200 OK`):**
```json
{
  "tank_name": "Main Tank",
  "capacity_litres": 1000.0,
  "empty_distance_cm": 200.0,
  "full_distance_cm": 20.0,
  "pump_start_percent": 30,
  "pump_stop_percent": 95
}
```

---

### C. POST `/api/settings`
Updates tank configuration, dimensions, and pump hysteresis thresholds on the ESP32.

**Request Body (`application/json`):**
```json
{
  "tank_name": "Main Tank",
  "capacity_litres": 1000.0,
  "empty_distance_cm": 200.0,
  "full_distance_cm": 20.0,
  "pump_start_percent": 30,
  "pump_stop_percent": 95
}
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "message": "Settings updated and saved to NVS successfully."
}
```

---

### D. POST `/api/pump`
Triggers manual start or stop of the water pump.

**Request Body (`application/json`):**
```json
{
  "action": "START",
  "request_id": "1672531200000"
}
```
*(Valid `action` values: `"START"`, `"STOP"`)*

**Response (`200 OK`):**
```json
{
  "success": true,
  "message": "Pump started successfully in manual override mode."
}
```

---

### E. POST `/api/mode`
Switches the pump operating mode between `AUTOMATIC` (hysteresis evaluation) and `MANUAL` (user control).

**Request Body (`application/json`):**
```json
{
  "mode": "MANUAL"
}
```
*(Valid `mode` values: `"AUTOMATIC"`, `"MANUAL"`)*

**Response (`200 OK`):**
```json
{
  "success": true,
  "message": "Operating mode switched to MANUAL."
}
```

---

### F. POST `/api/calibrate`
Triggers a multi-sample empty-tank calibration routine on the HC-SR04 sensor.

**Request Body:** None (or empty body `{}`)

**Response (`200 OK`):**
```json
{
  "success": true,
  "message": "Empty tank HC-SR04 calibration completed.",
  "calibrated_distance_cm": 205.5
}
```
