# ЗАДАЧА: Объединение 7 проектов камеры в единый проект «My Universal Camera»

---

## 1. Исходные данные

### Телефоны
- Poco M5S (MIUI 14) — основной целевой телефон. Код названий: `POCO 2207117BPG, rosemary` IP: 192.168.0.106:5555
- Android 13, MediaTek Helio G99, сенсор **OV64B** 4624x3472, Camera HAL Level 3
- Доступно разрешение 3840x2160@30fps с 33.3ms delay. Закрытые вендорные теги Xiaomi/Mediatek.

### Среда разработки
- **Gradle 8.13**
- **JDK 17** (C:/Program Files/.MyApps/Java/jdk-17)
- **Android SDK** (C:/Program Files/.MyApps/Java/Android SDK)
- **Target SDK 34**
- Kotlin 1.9.22, AGP 8.2.2

### Исходные проекты (в `C:/Users/Dima/Desktop/Working camera/Исходный код`)

| № | Папка | Описание | CropRect | Bitrate | setCaptureRate | 3DNR | 4-in-1 | NightVision | Tonemap |
|---|-------|----------|----------|---------|----------------|------|--------|-------------|---------|
| 1 | my-camera | База, 4K EIS | `(0,434,4624,3038)` 4K EIS | 50 MB/s | — | ✅ ON | ❌ | OFF | REC709 |
| 2 | my-camera_night_vision | Ночной зелёный | `(0,434,4624,3038)` 4K EIS | 70 MB/s | — | ❌ OFF | ❌ | ✅ GREEN | NIGHT |
| 3 | my-camera_night_vision_ultra | Ночной зелёный + 15fps extra | `(0,434,4624,3038)` 4K EIS | 70 MB/s | 15.0 | ❌ OFF | ✅ 4-in-1 | ✅ GREEN | NIGHT |
| 4 | my-camera_night_vision_ultra_color | Ночной цвет + 15fps extra | `(0,434,4624,3038)` 4K EIS | 70 MB/s | 15.0 | ❌ OFF | ✅ 4-in-1 | ✅ COLOR | NIGHT |
| 5 | my-camera_4k_crop_zoom | 1080 зум | `(1160,1088,3464,2384)` 1080 | 50 MB/s | — | ✅ ON | ❌ | OFF | REC709 |
| 6 | my-camera_4k_crop_zoom_night | 1080 зум ночной | `(1160,1088,3464,2384)` 1080 | 70 MB/s | — | ❌ OFF | ❌ | ✅ GREEN | NIGHT |
| 7 | my-camera_4k_crop_zoom_night_ultra | 1080 зум ночной ultra | `(1160,1088,3464,2384)` 1080 | 70 MB/s | 15.0 | ❌ OFF | ✅ 4-in-1 | ✅ GREEN | NIGHT |

### Папка Git-cameras2
В ней есть файлы с исследованиями FreeDcam, логи MTK session opcodes, POCO.txt (dump characteristics). Все эти данные — источник вендорных тегов.

### Папка old
Содержит устаревшие/недоделанные проекты (`my-camera_1080p60`, `my-camera_AUTO_EXPO`, `my-camera_LOW`). Кода там мало, они не были объединены. Считаем их историческим контекстом, но не включаем напрямую.

---

## 2. Итоговое приложение

**Название:** `My Universal Camera`  
**Пакет:** `com.camera.universal`  
**ApplicationId:** `com.camera.universal`  
**minSdk 24**, **targetSdk 34**

### Архитектура проекта

```
MyUniversalCamera/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── local.properties
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── java/com/camera/universal/
│       │   ├── CameraApp.kt
│       │   ├── MainActivity.kt
│       │   ├── CameraEngine.kt
│       │   ├── ModeManager.kt
│       │   ├── SettingsActivity.kt
│       │   ├── BackgroundRecordService.kt
│       │   ├── CameraWidgetProvider.kt
│       │   └── preferences/
│       │       └── Pref.kt
│       ├── res/layout/
│       │   ├── activity_main.xml
│       │   ├── activity_settings.xml
│       │   ├── widget_layout_4k.xml
│       │   └── widget_layout_zoom.xml
│       ├── res/xml/
│       │   ├── widget_info_4k.xml
│       │   └── widget_info_zoom.xml
│       └── AndroidManifest.xml
```

### Сокращение кода

Все проекты повторяют ~95% кода. Различаются ТОЛЬКО:
- **cropRect** (4K или 1080)
- **Bitrate** (50 или 70 MB/s)
- **setCaptureRate** (null или 15.0)
- **NightVision mode** (OFF / GREEN / COLOR)
- **3DNR / Ainr / deblocking / sao / mfnr**
- **PixelBinning** (OFF / 4-in-1)
- **Tonemap Curve** (REC709 или NIGHT)

Поэтому в едином проекте **MainActivity.kt** будет один метод `configureVideoRequest(builder, surface, config)`, который параметризуется из **CameraEngine.kt** (настройки из ModeManager).

### Режимы = кнопки в интерфейсе

В приложении будет **8 кнопок-пресетов** (каждая открывает свой режим):

1. **4K EIS** — базовый режим (как my-camera, 4K EIS, REC709)
2. **1.5x Zoom/1080** — crop 1.5x (как 4k_crop_zoom)
3. **2.0x Zoom/1080** — crop 2x (нужен отдельный cropRect, возможно `(2312, 1728, 2064, 1480)`, уточнить экспериментально)
4. **🌙 Night** — зелёный ночной, 4K EIS
5. **🌙 Night Zoom/1080** — зелёный ночной, 1080 зум
6. **🌙 Night Ultra** — зелёный ночной + 4-in-1 + 15fps extra
7. **🌙 Night Ultra Color** — цвет ночной + 4-in-1 + 15fps extra
8. **⚙️ Настройки** — открывает SettingsActivity

### Виджеты = для каждого режима

Каждый режим = отдельный виджет на рабочем столе. Виджет содержит только иконку приложения (у каждого своя). Клик запускает запись в фоновом режиме через `MainActivity` + `EXTRA_QUICK_RECORD` intent.

Виджет НЕ должен иметь названия на экране (надпись убрана, только иконка).

### Настройки

**Сохранение:** SharedPreferences. При открытии приложения — загружаются. При запуске записи — применяются текущие настройки.

**Настройки до записи:**
- Tonemap Curve (12 точек floatArray: R, G, B, по 12 значений)
- Codec: HEVC / H264
- Битрейт видео: 50 / 70 / 100 MB/s
- Битрейт аудио: 128 / 256 Kbps
- Битрейт аудио источник: DEFAULT
- FPS: 30 / 60
- 3DNR: OFF / ON
- 4-in-1 (pixelBinning): OFF / 4-in-1
- Фиксированный ISO: OFF / 3200 / 6400
- AWB: AUTO / OFF
- AE режим: ON / LOCKED

**Настройки во время записи (если возможно):**
- Tonemap curve (если HAL поддерживает изменение в реальном времени)
- 3DNR toggle
- AWB toggle
- AE lock / unlock
- ISO limit (через вендорный тег)
- PixelBinning toggle
- Кнопка переключения crop (1080/4K) во время записи (с стыком в один файл)

**Примечание:** Не все настройки можно менять динамически без пересоздания сессии. Задача — реализовать максимальное количество. Для тех что нельзя — делать предупреждение в интерфейсе.

### Ярлыки (App Shortcuts)

**Убираются** из AndroidManifest.xml (удалить intent-filter launcher + category). Виджеты работают без них.

### Выбор камер

В планах на будущее. Сейчас: только основная камера (id "0").

---

## 3. Задачи по порядку

### Задача 1: Создать шаблон проекта

- build.gradle.kts (Project): AGP 8.2.2, Kotlin 1.9.22
- build.gradle.kts (App): namespace com.camera.universal, compileSdk 34
- AndroidManifest.xml: camera permissions, foreground service, widget receiver
- strings.xml: названия приложений, режимов
- Themes.xml: Dark theme (фон #000000, всё как в FreeDcam)
- Создавать локальный.properties с путями к SDK

### Задача 2: Написать CameraEngine.kt

Это **ключевой файл**. Метод `configureVideoRequest(builder, previewSurface, recorderSurface, config: CameraConfig)` — в него перенести ВСЕ вендорные теги из всех 7 проектов, объединив их.

Данные-класс `CameraConfig` с полями:
```kotlin
data class CameraConfig(
    val cropRect: Rect,
    val bitrate: Int,
    val captureRate: Float?,
    val pixelBinning: Boolean,
    val nightVisionMode: NightVisionConfig,
    val disable3dnr: Boolean,
    val disableAinr: Boolean,
    val deblocking: Boolean,
    val sao: Boolean,
    val mfnr: Boolean,
    val codec: Codec,
    val tonemapMode: TonemapMode,
    val isoLimit: Int?,
    val awbMode: AwbMode
)

enum class NightVisionConfig { OFF, GREEN, COLOR }
enum class TonemapMode { REC709, NIGHT }
enum class Codec { HEVC, H264 }
enum class CropPreset { NORMAL_4K, ZOOM_1080 }
```

Метод должен применять теги **в том же порядке** как в исходниках (влияет на конвейер ISP MediaTek).

### Задача 3: ModeManager.kt (enum/ sealed class режимов)

Перечисление всех 8 режимов с дефолтными config'ами. Кнопки в UI ссылаются на режимы.

### Задача 4: MainActivity.kt (главный файл)

- TextureView + превью + кнопка записи + таймер + метрики fps/pipe
- 8 кнопок режимов (внизу экрана, 2 ряда)
- Переключение режимов во время записи (с переоткрытием сессии — минимизация стыка, но не стык)
- Виджеты через Intent + EXTRA_QUICK_RECORD
- Включение экрана через FLAG_KEEP_SCREEN_ON
- Фиксированная ориентация (portrait)

### Задача 5: BackgroundRecordService.kt

Копировать из my-camera. Foreground service с notification "Фоновая запись". WakeLock. START_STICKY.

### Задача 6: SettingsActivity.kt

Settings экран. PreferenceScreen. Сохранение в SharedPreferences. Загрузка при старте.
- Tonemap editor: 12 точек, 3 канала (R,G,B), слайдеры от 0 до 1.
- Кодик: RadioGroup
- Битрейты: Spinner
- FPS: Spinner
- etc.

### Задача 7: Виджеты

- `CameraWidgetProvider` — 2 версии виджетов (4K-превью и 1080-превью)
- `widget_layout_4k.xml` — иконка приложения + превью TextureView + таймер
- `widget_layout_zoom.xml` — иконка приложения + превью TextureView + таймер
- `widget_info_4k.xml` — размер 1x1 или 2x2
- `widget_info_zoom.xml` — размер 1x1
- Клик = `EXTRA_QUICK_RECORD = true`
- Состояние сохраняется в SharedPreferences: "is_recording"
- Иконки для каждого режима: 8 PNG-файлов (можно временно брать стандартные иконки Android, позже заменить на кастомные)

### Задача 8: Интеграция и сборка

- Объявить все режимы в 8 кнопках
- Привязать `setVendorTag` для каждого режима
- Зафиксировать 30fps (CONTROL_AE_TARGET_FPS_RANGE = Range(30,30))
- Добавить `moveTaskToBack(true)` при старте из виджета
- Проверить компиляцию `gradle assembleDebug`

### Задача 9: Тестирование

- 4K EIS (30fps) — проверить стабильность, метрики frame time
- 1080 Zoom — проверить качество кропа
- Night Green — проверить, что цвета отключены, только Y
- Night Color — проверить, что цвета есть
- Фоновая запись — проверить, что приложение сворачивается и запись идёт
- Виджеты — проверить, что они запускают запись и отображают таймер
- Настройки — проверить, что Tonemap/Bitrate применяются
- Переключение режимов во время записи — проверить стык

### Задача 10: Упаковка и экспорт

- `gradle assembleDebug` — получить .apk
- `gradle assembleRelease` — получить signed APK (нужен keystore)
- Исходники в Git (по решению пользователя)

---

## 4. Вендорные теги (для CameraEngine.kt)

Объединённый список всех тегов из всех проектов (с комментариями):

```kotlin
// MTK NR
builder.set("com.mediatek.nrfeature.3dnrmode", mode)  // 0=OFF, 1=ON
builder.set("xiaomi.ainr.enabled", 1)  // 1=AI NR on, 0=AI NR off
builder.set("com.mediatek.nrfeature.3dnr.enable", false)  // Boolean
builder.set("com.mediatek.nrfeature.tnrmode", 0)
builder.set("com.mediatek.nrfeature.tnrenable", false)
builder.set("com.mediatek.nrfeature.spatialnrmode", 0)
builder.set("com.mediatek.nrfeature.spatialnr.enable", false)
builder.set("xiaomi.pro.video.3dnr.enabled", false)
builder.set("com.xiaomi.camera.supportedfeatures.videoNR", false)
builder.set("com.mediatek.control.capture.nr.enable", false)
builder.set("com.mediatek.control.capture.3dnr.enable", false)

// MTK Stabilization
builder.set("com.mediatek.eisfeature.eismode", 0)
builder.set("com.mediatek.eisfeature.previeweis", 0)
builder.set("com.vidhance.stabilizer.mode", 0)
// builder.set("com.xiaomi.camera.supportedfeatures.videoEis", 1)  // commented

// MTK Encoder
builder.set("com.mediatek.vencfeature.deblocking", 1)  // 1=ON, 0=OFF
builder.set("com.mediatek.vencfeature.sao", 1)
builder.set("com.mediatek.streamingfeature.deblocking", 1)

// MTK Misc
builder.set("xiaomi.remosaic.enabled", 0)
builder.set("com.mediatek.control.capture.remosaicenable", 0)
builder.set("xiaomi.ai.asd.enabled", 0)
builder.set("com.mediatek.mfnrfeature.mfbmode", 0)
builder.set("com.xiaomi.camera.supportedfeatures.videoBeauty", 0)
builder.set("com.xiaomi.camera.supportedfeatures.videofilter", 0)
builder.set("com.xiaomi.camera.supportedfeatures.colorenhancement", 0)
builder.set("com.xiaomi.camera.supportedfeatures.videomimovie", 0)
builder.set("com.xiaomi.camera.supportedfeatures.beautyMakeup", 0)
builder.set("com.mediatek.streamingfeature.cropOuterLinesEnable", 0)
builder.set("com.mediatek.control.capture.ispMetaEnable", 0)
builder.set("com.mediatek.streamingfeature.hdr10", 0)
builder.set("com.mediatek.bgservicefeature.prerelease", 0)

// MTK PixelBinning
builder.set("com.mediatek.ispfeature.pixelBinning", 1)  // 1=4-in-1
builder.set("com.mediatek.ispfeature.binningMode", 1)

// AE / Exposure
builder.set("com.mediatek.3afeature.aeSmoothTransition", 1)
builder.set("com.mediatek.3afeature.aeSmoothEnable", 1)
builder.set("com.mediatek.3afeature.aeConvergeSpeed", 1)
builder.set("xiaomi.pro.video.ae.smooth", 1)
builder.set("xiaomi.pro.video.ae.stable", 1)
builder.set("com.mediatek.3afeature.aeSensorGain", 3424)
builder.set("com.xiaomi.sensorbps.gain", 3.34375000f)
builder.set("com.mediatek.3afeature.adrcGain", 3213312)

// Xiaomi Pro Video
builder.set("xiaomi.pro.video.histogram.stats.enabled", 0)
builder.set("xiaomi.video.recordControl", state)  // 0=PREPARE, 1=START, 2=STOP
//builder.set("xiaomi.pro.video.log.enabled", 1)  // commented

// Xiaomi specific AE
builder.set("com.mediatek.3afeature.aeIsoSpeed", 3000)  // ISO limit
// builder.set("com.xiaomi.sensorbps.gain", 6.0f)  // ultra version
// builder.set("com.mediatek.3afeature.adrcGain", 5000000)  // ultra version
```

### Цветовая матрица (NightVision GREEN)
```kotlin
val nightVisionMatrix = ColorSpaceTransform(intArrayOf(
    0, 1000, 0, 1000, 0, 1000,
    213, 1000, 715, 1000, 72, 1000,
    0, 1000, 0, 1000, 0, 1000
))
```

### Tonemap кривая (Night)
```kotlin
val nightPoints = floatArrayOf(
    0.0f, 0.10f,
    0.02f, 0.45f,
    0.05f, 0.50f,
    0.1f, 0.55f,
    0.2f, 0.65f,
    0.3f, 0.75f,
    0.4f, 0.82f,
    0.5f, 0.85f,
    0.7f, 0.92f,
    0.85f, 0.97f,
    1.0f, 1.0f
)
```

### Tonemap кривая (REC709)
```kotlin
val rec709Points = floatArrayOf(
    0.0f, 0.0f,
    0.02f, 0.15f,
    0.05f, 0.35f,
    0.1f, 0.50f,
    0.2f, 0.65f,
    0.3f, 0.75f,
    0.4f, 0.82f,
    0.5f, 0.85f,
    0.7f, 0.92f,
    0.85f, 0.97f,
    1.0f, 1.0f
)
```

---

## 5. Технические примечания

- `SessionConfiguration` с `0x8004` — ключевая команда для MTK EIS 4K. Не трогать.
- `CONTROL_AE_TARGET_FPS_RANGE = Range(30,30)` — блокирует HAL от ухода в 20fps
- `SCALER_CROP_REGION` — критическая команда для стабильности 4K EIS
- `setCaptureRate(15.0)` — добавляет extra 15fps к видеопотoku (видимо, для ночной записи)
- `VideoEncoder.HEVC` — кодек по умолчанию (MPEG4 container)
- `AudioSource.DEFAULT` — стандартный звук
- `OrientationHint` — вычисляется динамически от `SENSOR_ORIENTATION` и `display.rotation`

---

## 6. Итоговый файл TASK_PLAN.md

Этот файл — полный документ проекта. Все шаги от создания структуры до финального APK задокументированы.

---

*Дата создания плана: 2025-11-24*
*Целевая платформа: Poco M5S, MIUI 14, MediaTek Helio G99, OV64B sensor*
