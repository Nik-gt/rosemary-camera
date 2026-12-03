package com.camera.universal

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener

/**
 * Настройки: кодек, битрейт (ручной ввод), Сенсор и Контейнер, AE Mode.
 * Сохраняет в SharedPreferences при каждом изменении.
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var editPrefs: SharedPreferences.Editor

    private lateinit var spCodec: Spinner
    private lateinit var etBitrate: EditText
    private lateinit var spSensorRes: Spinner
    private lateinit var etSensorFps: EditText
    private lateinit var spContainerRes: Spinner
    private lateinit var etContainerFps: EditText
    private lateinit var etAeMin: EditText
    private lateinit var etAeMax: EditText

    // ISO и затвор — два поля каждый
    private lateinit var etIsoMin: EditText
    private lateinit var etIsoMax: EditText
    private lateinit var etShutterMax: EditText
    private lateinit var etShutterMin: EditText

    // Тогглы
    private lateinit var cb3dNR: Switch
    private lateinit var cbSuperNight: Switch

    // Для синхронизации FPS сенсора → контейнера
    private var sensorFpsValue = 30

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        prefs = getSharedPreferences("camera_settings", MODE_PRIVATE)
        editPrefs = prefs.edit()

        setTitle("⚙️ Настройки камеры")
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        spCodec = findViewById(R.id.spCodec)
        etBitrate = findViewById(R.id.etBitrate)
        spSensorRes = findViewById(R.id.spSensorRes)
        etSensorFps = findViewById(R.id.etSensorFps)
        spContainerRes = findViewById(R.id.spContainerRes)
        etContainerFps = findViewById(R.id.etContainerFps)
        etAeMin = findViewById(R.id.etAeMin)
        etAeMax = findViewById(R.id.etAeMax)
        etIsoMin = findViewById(R.id.etIsoMin)
        etIsoMax = findViewById(R.id.etIsoMax)
        etShutterMax = findViewById(R.id.etShutterMax)
        etShutterMin = findViewById(R.id.etShutterMin)

        cb3dNR = findViewById(R.id.cb3dNR)
        cbSuperNight = findViewById(R.id.cbSuperNight)

        // Spinners — разрешения сенсора и контейнера
        spCodec.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, arrayOf("HEVC", "H264"))
        spSensorRes.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, arrayOf(
            "4K (3840×2160)",
            "2K (2560×1440)",
            "1080p (1920×1080)"
        ))
        spContainerRes.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, arrayOf(
            "4K (3840×2160)",
            "2K (2560×1440)",
            "1080p (1920×1080)"
        ))

        // Восстановить сохранённые значения
        restoreSettings()

        // Auto-save on every change
        spCodec.setOnItemSelectedListener(createAutoSaveListener())
        etBitrate.addTextChangedListener { _ -> saveSettings() }
        spSensorRes.setOnItemSelectedListener(createAutoSaveListener())
        etSensorFps.addTextChangedListener { _ ->
            sensorFpsValue = etSensorFps.text?.toString()?.toIntOrNull() ?: 30
            // Синхронизация: сенсор-кадры → контейнер-кадры
            etContainerFps.setText(etSensorFps.text.toString())
            // Синхронизация: сенсор-кадры → shutterMin (макс. затвор = 1/кадры)
            etShutterMin.setText(etSensorFps.text.toString())
            // Синхронизация: сенсор-кадры → AE min = AE max = кадры
            etAeMin.setText(etSensorFps.text.toString())
            etAeMax.setText(etSensorFps.text.toString())
            saveSettings()
        }
        spContainerRes.setOnItemSelectedListener(createAutoSaveListener())
        etContainerFps.addTextChangedListener { _ -> saveSettings() }
        etAeMin.addTextChangedListener { _ -> saveSettings() }
        etAeMax.addTextChangedListener { _ -> saveSettings() }
        etIsoMin.addTextChangedListener { _ -> saveSettings() }
        etIsoMax.addTextChangedListener { _ -> saveSettings() }
        etShutterMax.addTextChangedListener { _ -> saveSettings() }
        etShutterMin.addTextChangedListener { _ -> saveSettings() }
        cb3dNR.setOnCheckedChangeListener { _, _ -> saveSettings() }
        cbSuperNight.setOnCheckedChangeListener { _, _ -> saveSettings() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun restoreSettings() {
        val codecIdx = prefs.getInt("codec", 0)
        val bitrate = prefs.getInt("bitrate", 50)
        val sensorResIdx = prefs.getInt("sensorRes", 0)
        sensorFpsValue = prefs.getInt("sensorFps", 30)
        val containerResIdx = prefs.getInt("containerRes", 0)
        val containerFps = prefs.getInt("containerFps", 30)
        val aeMin = prefs.getInt("aeMin", 30)
        val aeMax = prefs.getInt("aeMax", 30)
        val isoMin = prefs.getInt("isoMin", 50)
        val isoMax = prefs.getInt("isoMax", 6400)
        val shutterMax = prefs.getInt("shutterMax", 4000)
        val shutterMin = prefs.getInt("shutterMin", 30)

        spCodec.setSelection(codecIdx)
        etBitrate.setText(bitrate.toString())
        spSensorRes.setSelection(sensorResIdx)
        etSensorFps.setText(sensorFpsValue.toString())
        spContainerRes.setSelection(containerResIdx)
        etContainerFps.setText(containerFps.toString())
        etAeMin.setText(aeMin.toString())
        etAeMax.setText(aeMax.toString())
        etIsoMin.setText(isoMin.toString())
        etIsoMax.setText(isoMax.toString())
        etShutterMax.setText(shutterMax.toString())
        etShutterMin.setText(shutterMin.toString())

        cb3dNR.isChecked = prefs.getBoolean("nr3d", true)
        cbSuperNight.isChecked = prefs.getBoolean("superNight", false)
    }

    private fun saveSettings() {
        editPrefs.putInt("codec", spCodec.selectedItemPosition)
            .putInt("bitrate", etBitrate.text?.toString()?.toIntOrNull() ?: 50)
            .putInt("sensorRes", spSensorRes.selectedItemPosition)
            .putInt("sensorFps", etSensorFps.text?.toString()?.toIntOrNull() ?: 30)
            .putInt("containerRes", spContainerRes.selectedItemPosition)
            .putInt("containerFps", etContainerFps.text?.toString()?.toIntOrNull() ?: 30)
            .putInt("aeMin", etAeMin.text?.toString()?.toIntOrNull() ?: 30)
            .putInt("aeMax", etAeMax.text?.toString()?.toIntOrNull() ?: 30)
            .putInt("isoMin", etIsoMin.text?.toString()?.toIntOrNull() ?: 50)
            .putInt("isoMax", etIsoMax.text?.toString()?.toIntOrNull() ?: 6400)
            .putInt("shutterMax", etShutterMax.text?.toString()?.toIntOrNull() ?: 4000)
            .putInt("shutterMin", etShutterMin.text?.toString()?.toIntOrNull() ?: 30)
            .putBoolean("nr3d", cb3dNR.isChecked)
            .putBoolean("superNight", cbSuperNight.isChecked)
            .apply()
    }

    private fun createAutoSaveListener(): AdapterView.OnItemSelectedListener {
        return object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                saveSettings()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }
}
