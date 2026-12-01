# My Universal Camera

> Объединённая камера-приложение для Xiaomi POCO M5S (rosemary / POCO 2207117BPG)

## 📱 Target Device

- **POCO M5S** (MIUI 14 / Android 13)
- Chipset: MediaTek Helio G99
- Sensor: OV64B 4624×3472, Camera HAL Level 3
- Max video: 3840×2160 @ 30fps (33.3ms delay)

## 🎥 Режимы

| # | Кнопка | Разрешение | FPS | Стаб. | Ночной | PixelBinning |
|---|--------|-----------|-----|-------|--------|-------------|
| 1 | 4K EIS | 3840×2160 | 30 | EIS | — | — |
| 2 | 1.5x Zoom | 1920×1080 | 30 | EIS | — | — |
| 3 | 2.0x Zoom | 1920×1080 | 30 | EIS | — | — |
| 4 | 🌙 Night | 3840×2160 | 30 | EIS | GREEN | — |
| 5 | 🌙 Night Zoom | 1920×1080 | 30 | EIS | GREEN | — |
| 6 | 🌙 Night Ultra | 3840×2160 | 15 | EIS | GREEN | 4-in-1 |
| 7 | 🌙 Night Ultra Color | 3840×2160 | 15 | EIS | COLOR | 4-in-1 |

## 🛠 Фичи

- **Вендорные теги MTK/Xiaomi** — прямой доступ к HAL через Camera2 API
- **Фоновая запись** — запись через виджет на рабочем столе, приложение сворачивается
- **Ночной режим** — удлинение выдержки, отключение AE/AWB, цветная коррекция
- **PixelBinning (4-in-1)** — удвоение светочувствительности ночью
- **Виджеты** — быстрый старт записи одним нажатием
- **Настраиваемый bitrate** — 50 / 70 / 100 МБ/с, 3DNR, ISO limit
- **Фонарик** — программное управление TORCH

## 📦 Сборка

```bash
cd MyUniversalCamera
gradlew assembleDebug    # debug APK
gradlew assembleRelease  # release APK
```

APK будет лежать в `app/build/outputs/apk/` с именем `rosemary-camera-V.0.1.1.apk`

## 📂 Структура

```
MyUniversalCamera/
├── app/
│   └── src/main/java/com/camera/universal/
│       ├── MainActivity.kt         # Камера, запись, превью, зум, тач-кнопки
│       ├── ModeConfig.kt           # Константы режимов, crop-прямоугольники
│       ├── Modes/
│       │   ├── Mode4k.kt           # База 4K EIS
│       │   ├── ModeNight.kt        # Ночной зелёный
│       │   ├── ModeNightColor.kt   # Ночной цветной
│       │   ├── ModeNightUltra.kt   # Ultra + 4-in-1
│       │   ├── ModeNightZoom.kt    # Ночной зум
│       │   ├── ModeZoom15.kt       # 1.5x зум
│       │   └── ModeZoom20.kt       # 2.0x зум
│       ├── BackgroundRecordService.kt
│       ├── CameraWidgetProvider.kt
│       └── SettingsActivity.kt
```

## ⚠️ Примечание

Приложение использует **кастомные вендорные теги** Xiaomi/MTK и работает только на MIUI 14 с камерой Camera2 Level 3. На других устройствах режимы могут не работать.

## 📄 Лицензия

Приватный проект для личного использования.
