package com.camera.universal

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener

/**
 * Настройки: кодек, битрейт (ручной ввод), видео-превью (разрешение+FPS), AE Mode.
 * Сохраняет в SharedPreferences при каждом изменении.
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var editPrefs: SharedPreferences.Editor

    private lateinit var spCodec: Spinner
    private lateinit var etBitrate: EditText
    private lateinit var spVideoPreset: Spinner  // 4K30, 2K30, 2K60, 1080p30, 1080p60
    private lateinit var etAeMode: EditText

    // Тогглы
    private lateinit var cb3dNR: Switch
    private lateinit var etIsoLimit: EditText
    private lateinit var etMaxShutter: EditText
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
        spVideoPreset = findViewById(R.id.spVideoPreset)
        etAeMode = findViewById(R.id.etAeMode)
        etIsoLimit = findViewById(R.id.etIsoLimit)
        etMaxShutter = findViewById(R.id.etMaxShutter)

        cb3dNR = findViewById(R.id.cb3dNR)
        cbSuperNight = findViewById(R.id.cbSuperNight)

        // Spinners setup
        spCodec.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, arrayOf("HEVC", "H264"))
        spVideoPreset.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, arrayOf(
            "4K (3840×2160) @ 30fps",
            "2K (2560×1440) @ 30fps",
            "2K (2560×1440) @ 60fps",
            "1080p (1920×1080) @ 30fps",
            "1080p (1920×1080) @ 60fps"
        ))

        // Восстановить сохранённые значения
        restoreSettings()

        // Auto-save on every change
        spCodec.setOnItemSelectedListener(createAutoSaveListener())
        etBitrate.addTextChangedListener { _ -> saveSettings() }
        spVideoPreset.setOnItemSelectedListener(createAutoSaveListener())
        etAeMode.addTextChangedListener { _ -> saveSettings() }
        etIsoLimit.addTextChangedListener { _ -> saveSettings() }
        etMaxShutter.addTextChangedListener { _ -> saveSettings() }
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
        val fpsIdx = prefs.getInt("fps", 0)
        val aeMode = prefs.getInt("aeMode", 30)
        val isoLimit = prefs.getInt("isoLimit", 1600)
        val maxShutter = prefs.getInt("maxShutter", 4000)

        spCodec.setSelection(codecIdx)
        etBitrate.setText(bitrate.toString())
        spVideoPreset.setSelection(fpsIdx)
        etAeMode.setText(aeMode.toString())
        etIsoLimit.setText(isoLimit.toString())
        etMaxShutter.setText(maxShutter.toString())

        cb3dNR.isChecked = prefs.getBoolean("nr3d", true)
        cbSuperNight.isChecked = prefs.getBoolean("superNight", false)
    }

    private fun saveSettings() {
        editPrefs.putInt("codec", spCodec.selectedItemPosition)
            .putInt("bitrate", etBitrate.text?.toString()?.toIntOrNull() ?: 50)
            .putInt("fps", spVideoPreset.selectedItemPosition)
            .putInt("aeMode", etAeMode.text?.toString()?.toIntOrNull() ?: 30)
            .putInt("isoLimit", etIsoLimit.text?.toString()?.toIntOrNull() ?: 1600)
            .putInt("maxShutter", etMaxShutter.text?.toString()?.toIntOrNull() ?: 4000)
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
