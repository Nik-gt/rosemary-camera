## Context Transfer Document

### 1. SOURCE_OF_TRUTH
Нет внешнего файла. ТЗ — в сообщении пользователя (см. ниже).

### 2. GOAL
Сделать кнопки зумма 1×, 1.5×, 2× **одного размера** в вертикальном и горизонтальном режиме. В горизонтальном режиме — вынести зум-панель под кнопку записи (center_vertical), не трогать вертикальный режим.

### 3. COMPLETED_FILES

**3.1** `C:/Users/Dima/Desktop/Working camera/MyUniversalCamera/app/src/main/res/layout-land/activity_main.xml`
- `llZoomPanel`: `layout_gravity="end|center_vertical"`, `layout_marginEnd="16dp"`, `layout_marginTop="80dp"` — отдельный контейнер, правый край, 80dp под центром (под record)
- `btnRecord`: `layout_gravity="end|center_vertical"`, `layout_marginEnd="16dp"` — без изменений, по центру справа
- `btnSettings`: `paddingStart="20dp"`, `paddingEnd="10dp"` — исправлена обрезка иконки, `backgroundTint="#888888"` сохранён
- `tvFrameTime`: `marginStart="12dp"`, убран top margin

**3.2** `C:/Users/Dima/Desktop/Working camera/MyUniversalCamera/app/src/main/res/layout/activity_main.xml` (портретный режим)
- `llZoomPanel`: кнопки 50×50dp, font size 16sp для 1×/2×, 14sp для 1.5× (разные размеры текста, но одинаковые кнопки)
- Панель статистики/настроек — без изменений

### 4. NEXT_TARGET
Файл: `C:/Users/Dima/Desktop/Working camera/MyUniversalCamera/app/src/main/res/layout-land/activity_main.xml`
Задача: **Проверить визуальный результат** на устройстве.
- Если кнопки зумма в landscape **не** одинаковые по размеру — посмотреть XML `llZoomPanel` и кнопки (btnZoomX, btnZoomX15, btnZoomX2) — убедиться `android:layout_width="wrap_content"` или фиксированные размеры одинаковые
- Если иконка настроек (Settings) всё ещё обрезана — попробовать `paddingStart="25dp"` или заменить `backgroundTint` на `android:background="@drawable/settings_circle_bg"`

### 5. VERIFICATION
```bash
# Сборка (из корня проекта):
cd "C:\Users\Dima\Desktop\Working camera\MyUniversalCamera"
gradlew.bat assembleDebug --no-daemon

# Установка на устройство:
adb -s 192.168.0.106:5555 push app/build/outputs/apk/debug/rosemary-camera-V.0.1.1.apk /data/local/tmp/camera.apk
adb -s 192.168.0.106:5555 shell pm install -r /data/local/tmp/camera.apk

# Запуск:
adb -s 192.168.0.106:5555 shell monkey -p com.camera.universal --pct-syskeys 0 -c android.intent.category.LAUNCHER 1
```