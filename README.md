# SoundAktam
# PC2PHONE_MIC

**Stream your Windows PC's system audio to an Android phone over a USB connection.**

PC2PHONE_MIC is a lightweight, hobby project that captures Windows playback audio with Python and streams raw PCM audio to an Android receiver app over a TCP connection forwarded through USB using Android Debug Bridge (ADB).

> **Project status:** Prototype. It has not been tested on every Windows version or Android device. Audio routing, latency, and compatibility may vary.

## Features

- Captures Windows system playback audio using WASAPI loopback.
- Streams 48 kHz, 16-bit, stereo PCM audio.
- Uses ADB USB port forwarding instead of Wi-Fi.
- Includes a simple Android receiver app using `AudioTrack`.
- Python sender can be packaged as a Windows executable with PyInstaller.

## Requirements

### Windows PC

- Windows 10 or Windows 11
- Python 3.10 or newer (recommended)
- A working Windows audio output device
- ADB / Android SDK Platform Tools
- USB cable capable of data transfer

### Android phone

- Android 6.0 (API 23) or newer
- USB debugging enabled
- PC2PHONE_MIC Android receiver APK

## Python sender setup

Install the dependencies:

```powershell
py -m pip install sounddevice numpy pyinstaller
```

Run the Python sender from the project folder:

```powershell
py server.py
```

The sender waits for the Android receiver to connect on TCP port `5000`.

## Build a Windows EXE

From the folder containing `server.py`, run:

```powershell
py -m PyInstaller --clean --onefile --console --name PC2PHONE_MIC server.py
```

The executable will be created here:

```text
dist/PC2PHONE_MIC.exe
```

Run it from Command Prompt to see connection messages and errors:

```powershell
dist\PC2PHONE_MIC.exe
```

## USB connection

1. Install [Android SDK Platform Tools](https://developer.android.com/tools/releases/platform-tools).
2. On your Android phone, enable Developer options and USB debugging.
3. Connect the phone to the PC using a data-capable USB cable.
4. Open Command Prompt or PowerShell in the Platform Tools folder.
5. Verify that ADB sees the device:

   ```powershell
   adb devices
   ```

6. Accept the USB debugging prompt on your phone if it appears.
7. Forward the sender's port to the phone:

   ```powershell
   adb reverse tcp:5000 tcp:5000
   ```

8. Start `server.py` or `PC2PHONE_MIC.exe` on the PC.
9. Open the PC2PHONE_MIC app on Android and tap **CONNECT / LISTEN**.

The Android app connects to `127.0.0.1:5000`; `adb reverse` forwards that connection through USB to the PC.

## Audio format

The sender and receiver must use the same format:

- Sample rate: `48000 Hz`
- Channels: `2` (stereo)
- Sample format: signed 16-bit PCM (`int16`)
- TCP port: `5000`

Changing these settings requires updating both the Python sender and Android receiver.

## Troubleshooting

### `adb devices` shows no device

- Check that the USB cable supports data, not just charging.
- Try another USB port or cable.
- Enable USB debugging and accept the authorization prompt.
- Install the appropriate USB driver if Windows requires one.

### The Android app cannot connect

- Start the Python sender first.
- Confirm that `adb devices` lists the phone as `device`, not `unauthorized`.
- Run `adb reverse tcp:5000 tcp:5000` again after reconnecting the phone.
- Check that port `5000` is not being used by another application.

### No audio or audio errors

- Make sure Windows is playing sound through the expected output device.
- Check the Windows audio device and WASAPI loopback support.
- Keep the sender and receiver audio settings identical.
- This prototype currently captures the default Windows playback device.

## Repository contents

```text
PC2PHONE_MIC/
├── server.py
├── README.md
├── .gitignore
└── Android receiver project/
```

The Android receiver project may be maintained in a separate folder or repository.

## GitHub commands

Run these commands in the project folder after creating an empty GitHub repository. Replace `YOUR_USERNAME` with your GitHub username.

```bash
git init
git add .
git commit -m "Initial commit: PC2PHONE_MIC audio streaming prototype"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/PC2PHONE_MIC.git
git push -u origin main
```

For later changes:

```bash
git add .
git commit -m "Describe your changes"
git push
```

## Disclaimer

This project is provided for learning and personal experimentation. Use it only on devices and audio sources you are authorized to access. No guarantee is made regarding audio latency, reliability, or compatibility.

## License

Unless a license file is added to this repository, all rights are reserved by the project author. To make the project open source, add a license such as the MIT License and review its terms before publishing.
