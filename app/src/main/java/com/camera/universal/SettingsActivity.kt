package com.camera.universal

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener

/**
 * Настройки: кодек, битрейт (ручной ввод), аудио, видео-превью (разрешение+FPS), AE Mode.
 * Сохраняет в SharedPreferences при каждом изменении.
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var editPrefs: SharedPreferences.Editor

    private lateinit var spCodec: Spinner
    private lateinit var etBitrate: EditText
    private lateinit var spAudioBitrate: Spinner
    private lateinit var spVideoPreset: Spinner  // 4K30, 4K60, 2K30, 2K60, 1080p30, 1080p60
    private lateinit var spAeMode: Spinner

    // Тогглы
    private lateinit var cb3dNR: Switch
    private lateinit var spIsoLimit: Spinner
    private lateinit var cbSuperNight: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        prefs = getSharedPreferences("camera_settings", MODE_PRIVATE)
        editPrefs = prefs.edit()

        setTitle("⚙️ Настройки камеры")
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        spCodec = findViewById(R.id.spCodec)
        etBitrate = findViewById(R.id.etBitrate)
        spAudioBitrate = findViewById(R.id.spAudioBitrate)
        spVideoPreset = findViewById(R.id.spVideoPreset)
        spAeMode = findViewById(R.id.spAeMode)
        spIsoLimit = findViewById(R.id.spIsoLimit)

        cb3dNR = findViewById(R.id.cb3dNR)
        cbSuperNight = findViewById(R.id.cbSuperNight)

        // Spinners setup
        spCodec.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, arrayOf("HEVC", "H264"))
        spAudioBitrate.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, arrayOf("128 Kbps", "256 Kbps"))
        spVideoPreset.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, arrayOf(
            "4K (3840×2160) @ 30fps",
            "2K (2560×1440) @ 30fps",
            "2K (2560×1440) @ 60fps",
            "1080p (1920×1080) @ 30fps",
            "1080p (1920×1080) @ 60fps"
        ))
        spAeMode.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, arrayOf(
            "Auto 30-30",
            "Auto 15-30",
            "Auto 1-30"
        ))

        // Предел ISO: камера не поднимает чувствительность выше.
        spIsoLimit.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, arrayOf(
            "Авто (до 1600)",
            "800",
            "400",
            "200"
        ))

        // Супер-ночной режим
        cbSuperNight = findViewById(R.id.cbSuperNight)

        // Restore saved values
        restoreSettings()

        // Auto-save on every change
        spCodec.setOnItemSelectedListener(createAutoSaveListener())
        etBitrate.addTextChangedListener { _ -> saveSettings() }
        spAudioBitrate.setOnItemSelectedListener(createAutoSaveListener())
        spVideoPreset.setOnItemSelectedListener(createAutoSaveListener())
        spAeMode.setOnItemSelectedListener(createAutoSaveListener())
        spIsoLimit.setOnItemSelectedListener(createAutoSaveListener())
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
        val audioIdx = prefs.getInt("audioBitrate", 0)
        val fpsIdx = prefs.getInt("fps", 0)
        val aeIdx = prefs.getInt("aeMode", 0)
        val isoIdx = prefs.getInt("isoLimit", 0)

        spCodec.setSelection(codecIdx)
        etBitrate.setText(bitrate.toString())
        spAudioBitrate.setSelection(audioIdx)
        spVideoPreset.setSelection(fpsIdx)
        spAeMode.setSelection(aeIdx)
        spIsoLimit.setSelection(isoIdx)

        cb3dNR.isChecked = prefs.getBoolean("nr3d", true)
        cbSuperNight.isChecked = prefs.getBoolean("superNight", false)
    }

    private fun saveSettings() {
        editPrefs.putInt("codec", spCodec.selectedItemPosition)
            .putInt("bitrate", etBitrate.text?.toString()?.toIntOrNull() ?: 50)
            .putInt("audioBitrate", spAudioBitrate.selectedItemPosition)
            .putInt("fps", spVideoPreset.selectedItemPosition)
            .putInt("aeMode", spAeMode.selectedItemPosition)
            .putInt("isoLimit", spIsoLimit.selectedItemPosition)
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
