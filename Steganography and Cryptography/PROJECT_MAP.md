# StegoCrypt — Project Map

## [TECH_STACK]

| Layer | Technology | Version | Status |
|-------|-----------|---------|--------|
| Language | Kotlin | 2.4.0 | ✅ Stable (Jun 2026) |
| UI | Jetpack Compose + Material3 | 1.11.3 / 1.4.0 | ✅ Stable |
| Build | AGP + Gradle | 9.2.1 / 9.6.0 | ✅ Stable |
| Target SDK | Android 16 (API 36) | — | ✅ |
| Min SDK | Android 8.0 (API 26) | — | ✅ 95%+ coverage |
| Cryptography | `javax.crypto` (AES-256-GCM + PBKDF2) | Built-in | ✅ Zero dependencies |
| Steganography | LSB on `android.graphics.Bitmap` | Built-in | ✅ Zero dependencies |
| Image I/O | `ContentResolver` + `BitmapFactory` | Built-in | ✅ Zero dependencies |

**Dependencies (external):** NONE. Everything uses Android SDK built-in APIs.

## [SYSTEM_FLOW]

```
┌─────────────────────────────────────────────────────────────────┐
│ ENCODE                                                          │
│                                                                 │
│  [Pick Image] → Bitmap                                         │
│       ↓                                                         │
│  [Type Message] + [Optional Key]                                │
│       ↓                                                         │
│  key? → CryptoEngine.encrypt(msg, key) → ciphertext             │
│       ↓                                                         │
│  StegoEngine.encode(bitmap, data) → stegoBitmap                 │
│       ↓                                                         │
│  [Save PNG to device]                                          │
│                                                                 │
├─────────────────────────────────────────────────────────────────┤
│ DECODE                                                          │
│                                                                 │
│  [Pick Stego Image] → Bitmap                                   │
│       ↓                                                         │
│  StegoEngine.decode(bitmap) → rawBytes                         │
│       ↓                                                         │
│  key? → CryptoEngine.decrypt(rawBytes, key) → plaintext         │
│       ↓                                                         │
│  [Display Message]                                             │
└─────────────────────────────────────────────────────────────────┘
```

### Data format (byte layout in LSB)

```
┌──────────┬──────────────────────┬──────────┐
│ Header   │ Payload              │ Padding  │
│ 4 bytes  │ N bytes              │ 0-7 bits │
│ (LE Int) │ (ciphertext/plain)   │          │
└──────────┴──────────────────────┴──────────┘
```

### Encrypted envelope (when key is provided)

```
┌──────────┬──────────┬──────────┬──────────────┐
│ Salt     │ IV       │ Tag      │ Ciphertext   │
│ 16 bytes │ 12 bytes │ 16 bytes │ N bytes      │
└──────────┴──────────┴──────────┴──────────────┘
```

## [ARCHITECTURE]

### File responsibility matrix

| File | Responsibility | Lines (est) |
|------|---------------|-------------|
| `MainActivity.kt` | Single Activity, sets ComposeContent | ~20 |
| `ui/MainScreen.kt` | All Compose UI: tabs, forms, previews | ~200 |
| `stego/StegoEngine.kt` | LSB embed/extract on Bitmap pixels | ~100 |
| `crypto/CryptoEngine.kt` | AES-256-GCM encrypt/decrypt + PBKDF2 derivation | ~70 |
| `util/Util.kt` | Logger + byte/bit helpers | ~50 |

### Key design decisions

1. **No ViewModel** — state is simple enough for `remember` + `mutableStateOf`. Adding ViewModel would be over-engineering for a 2-screen app with transient state.
2. **No Hilt/DI** — all engines are stateless `object` singletons. DI adds complexity with zero benefit here.
3. **Synchronous IO on main thread** — Bitmap operations are fast (<100ms for typical images). If latency becomes an issue, `runBlocking` on `Dispatchers.Default` is a trivial addition.
4. **PNG only** — lossless format required for LSB. JPEG's lossy compression destroys the embedded data.

### LSB embedding algorithm

```
for each byte in data:
    for bit in 7..0:
        pixelIndex = bitIndex / 3
        channel = bitIndex % 3  // 0=R, 1=G, 2=B
        pixels[pixelIndex][channel] LSB = bit
        bitIndex++
```

Extraction reverses the process. Header encodes message byte length as little-endian Int.

### Encryption algorithm

```
key = PBKDF2(password, salt=random16, iterations=600000, keyLength=256)
ciphertext = AES-256-GCM(plaintext, iv=random12)
output = salt || iv || ciphertext  // ciphertext includes 16-byte GCM tag
```

## [ORPHANS & PENDING]

| # | Item | Status | Notes |
|---|------|--------|-------|
| — | None yet | — | Initial scaffold |

## [MILESTONES]

| # | Milestone | Verification |
|---|-----------|-------------|
| M1 | Scaffold | `./gradlew assembleDebug` produces APK |
| M2 | Image I/O | Pick image → displayed in Compose |
| M3 | Stego Encode | Message embedded → saved PNG opens correctly |
| M4 | Stego Decode | Extracted message matches original |
| M5 | Crypto | Encrypt "Hello" → decrypt with same key → "Hello" |
| M6 | Round-trip | Encode+Encrypt → save → load → Decrypt+Decode = original |
| M7 | Edge cases | Empty msg, too-large msg, non-PNG, wrong key |
