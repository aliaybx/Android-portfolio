# StegoCrypt — Image Steganography + AES Encryption

![Kotlin](https://img.shields.io/badge/Kotlin-2.4.0-blueviolet?logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-green)
![Android](https://img.shields.io/badge/Android-API%2026%2B-brightgreen?logo=android)
![Cryptography](https://img.shields.io/badge/Crypto-AES--256--GCM-red)
![Steganography](https://img.shields.io/badge/Steganography-LSB-blue)
![Dependencies](https://img.shields.io/badge/Dependencies-Zero-brightgreen)
![Status](https://img.shields.io/badge/Status-Completed-brightgreen)

A secure Android app that **hides secret messages inside images** using LSB (Least Significant Bit) steganography, optionally encrypted with **AES-256-GCM** — all with **zero external dependencies**.

---

## Overview

StegoCrypt combines two powerful security techniques into a single Android application:

1. **Steganography** — Hides a message inside an image by modifying the least significant bits of each pixel. The change is invisible to the human eye.
2. **Cryptography** — Optionally encrypts the message with AES-256-GCM before embedding, using a password-derived key (PBKDF2 with 600,000 iterations).

The result is a PNG image that looks identical to the original but contains a hidden, encrypted message that can only be extracted with the correct password.

---

## Features

- **Hide Messages in Images** — Embed any text message into a PNG image via LSB steganography
- **Extract Hidden Messages** — Decode and read messages from stego-images
- **AES-256-GCM Encryption** — Military-grade encryption with 256-bit keys and authenticated encryption
- **Password-Based Key Derivation** — PBKDF2 with 600,000 iterations for brute-force resistance
- **Zero Dependencies** — Uses only Android SDK built-in APIs (`javax.crypto`, `android.graphics.Bitmap`)
- **Clean Material 3 UI** — Tab-based interface for encode/decode workflows
- **Image Picker** — Select images from device storage via `ContentResolver`
- **Lossless PNG Output** — Ensures embedded data survives saving and loading

---

## Tech Stack

| Technology | Purpose |
|---|---|
| **Kotlin 2.4.0** | Primary language |
| **Jetpack Compose + Material 3** | Declarative UI |
| **`javax.crypto`** | AES-256-GCM encryption + PBKDF2 key derivation |
| **`android.graphics.Bitmap`** | Pixel-level image manipulation |
| **`ContentResolver`** | Image file I/O from device storage |

**External Dependencies:** NONE — everything uses Android SDK built-in APIs.

---

## Architecture

```
app/src/main/java/com/stegocrypt/
├── MainActivity.kt              # Single Activity
├── ui/
│   └── MainScreen.kt            # All Compose UI: tabs, forms, previews
├── stego/
│   └── StegoEngine.kt           # LSB embed/extract on bitmap pixels
├── crypto/
│   └── CryptoEngine.kt          # AES-256-GCM encrypt/decrypt + PBKDF2
└── util/
    └── Util.kt                  # Logger + byte/bit helpers
```

### Steganography Algorithm (LSB)

```
For each byte in the message:
    For each bit (7 → 0):
        pixelIndex = bitIndex / 3
        channel = bitIndex % 3    // 0=Red, 1=Green, 2=Blue
        pixels[pixelIndex][channel] LSB = bit
        bitIndex++
```

### Encryption Algorithm

```
key = PBKDF2(password, salt=random16, iterations=600000, keyLength=256)
ciphertext = AES-256-GCM(plaintext, iv=random12)
output = salt || iv || ciphertext (includes 16-byte GCM tag)
```

### Data Flow

```
ENCODE:
  [Pick Image] → Bitmap
  [Type Message] + [Optional Password]
       ↓
  password? → CryptoEngine.encrypt(message, key) → ciphertext
       ↓
  StegoEngine.encode(bitmap, ciphertext) → stegoBitmap
       ↓
  [Save PNG to device]

DECODE:
  [Pick Stego Image] → Bitmap
       ↓
  StegoEngine.decode(bitmap) → rawBytes
       ↓
  password? → CryptoEngine.decrypt(rawBytes, key) → plaintext
       ↓
  [Display Message]
```

---

## Screenshots

```
screenshots/
├── encode_tab.png                # Encode screen with image picker + message input
├── decode_tab.png                # Decode screen with extracted message
├── image_picker.png              # Device image selection
└── result_success.png            # Success state after encode/decode
```

---

## What I Learned

- **LSB Steganography** — Modifying the least significant bit of each RGB channel to hide data without visible image degradation
- **AES-256-GCM** — Implementing authenticated encryption with Galois/Counter Mode, including IV generation and tag verification
- **PBKDF2 Key Derivation** — Deriving cryptographic keys from passwords with salt and high iteration count for security
- **Bitmap Pixel Manipulation** — Reading/writing individual pixel ARGB values using `android.graphics.Bitmap`
- **Zero-Dependency Development** — Building a security app using only Android SDK APIs, proving that external libraries aren't always necessary
- **Byte-Level Data Structures** — Designing a binary header format (4-byte length prefix + payload + padding) for reliable data extraction
- **ContentResolver API** — Picking images from device storage and saving processed images

---

## Installation

### Prerequisites
- Android Studio Hedgehog or later
- JDK 17+
- Android SDK 36+

### Steps

```bash
# Clone the repository
git clone https://github.com/aliaybx/stegocrypt.git

# Open in Android Studio and sync Gradle

# Build
./gradlew assembleDebug

# Run on emulator/device
./gradlew installDebug
```

---

## Future Improvements

- [ ] **Multiple Image Formats** — Support JPEG (with quality-preserving LSB techniques) and BMP
- [ ] **Batch Processing** — Hide messages across multiple images (splitting)
- [ ] **Text Watermarking** — Hide copyright information with visible watermark overlay
- [ ] **Image-in-Image** — Hide an entire image inside another image
- [ ] **Steganalysis Resistance** — Implement statistical analysis countermeasures
- [ ] **Share Directly** — Share stego-images from the app to messaging platforms
- [ ] **UI Polish** — Animations, progress indicators, drag-and-drop

---

## License

This project is available under the MIT License. See [LICENSE](LICENSE) for details.

---

## Author

**Ali Aybx** — Junior Android/Kotlin Developer  
[GitHub](https://github.com/aliaybx) • [LinkedIn](https://www.linkedin.com/in/ali-ayoub-233632369/)