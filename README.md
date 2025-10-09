# 🚀 android-opencv-opengl-web-rnd

**Real-time Edge Detection Viewer** built using **Android (Kotlin + OpenCV C++ via JNI)** and an integrated **TypeScript-based Web Viewer**.  
Developed as part of an **R&D Intern Technical Assignment**, this project demonstrates on-device computer vision, live camera streaming, and interactive visualization.

---

## 🧠 Overview

This project combines:
- **Android + OpenCV (C++)** — for real-time edge detection using the Canny operator.
- **OpenGL-ready architecture** — for future GPU-based visualization.
- **Web (TypeScript)** — for lightweight web interface to monitor or debug results.

---

## 📱 Android App Features

| Feature | Description |
|----------|-------------|
| 🎥 **Live Camera Feed** | Uses CameraX for real-time camera frames |
| 🧩 **C++ Processing (JNI)** | Processes frames in native C++ with OpenCV |
| ⚙️ **Canny Edge Detection** | Adjustable low/high thresholds via SeekBars |
| 🔀 **Toggle Mode** | Switch between raw and edge-detected view |
| 📦 **Self-contained** | Works offline, no internet dependency |

### 🗂 Android Project Structure
![app working screen shot](https://github.com/user-attachments/assets/4dffc37c-c029-4a3a-9eb6-ac3832c9bd93)
