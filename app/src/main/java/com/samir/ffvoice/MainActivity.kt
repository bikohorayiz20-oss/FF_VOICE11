package com.samir.ffvoice

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import java.io.File
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private val bg = Color.rgb(7, 11, 39)
    private val panel = Color.rgb(15, 27, 83)
    private val cyan = Color.rgb(26, 213, 239)
    private var tts: TextToSpeech? = null
    private lateinit var status: TextView
    private lateinit var textInput: EditText
    private var selectedAudio: Uri? = null
    private val pickAudio = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) { selectedAudio = uri; contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION); status.text = "Audio selected: ${uri.lastPathSegment ?: "voice file"}" }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        showLogin()
    }

    private fun base(title: String): LinearLayout {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22, 26, 22, 24); setBackgroundColor(bg) }
        root.addView(TextView(this).apply { text = title; textSize = 28f; setTextColor(Color.WHITE); gravity = Gravity.CENTER; setPadding(0, 10, 0, 20) })
        return root
    }
    private fun button(label: String, action: () -> Unit): Button = Button(this).apply { text = label; isAllCaps = false; setTextColor(Color.WHITE); setBackgroundColor(0xff3151b8.toInt()); setOnClickListener { action() } }
    private fun field(hint: String, secret: Boolean = false): EditText = EditText(this).apply { this.hint = hint; setTextColor(Color.WHITE); setHintTextColor(0xff9aa8d6.toInt()); setPadding(18, 12, 18, 12); setBackgroundColor(panel); if (secret) inputType = 0x81 }
    private fun showLogin() {
        val root = base("FF VOICE")
        root.addView(TextView(this).apply { text = "PREMIUM GAMING VOICE TOOL"; setTextColor(cyan); gravity = Gravity.CENTER; textSize = 13f })
        val key = field("Login Key")
        val redeem = field("Redeem Code")
        root.addView(key); root.addView(button("LOGIN KEY") { checkKeyEndpointNotice() }); root.addView(button("REDEEM CODE") { checkKeyEndpointNotice() })
        root.addView(button("Get Free Key") { openKeySite() }); root.addView(button("ফ্রী রিডিম কোড") { openKeySite() })
        root.addView(TextView(this).apply { text = "Key verification is not enabled until the key website provides a verification API. This app will not accept random keys or pretend to validate them."; setTextColor(0xffc0c9e8.toInt()); textSize = 12f; setPadding(4,18,4,18) })
        setContentView(root)
    }
    private fun checkKeyEndpointNotice() { Toast.makeText(this, "এই ওয়েবসাইটে API endpoint/documentation দরকার; শুধু ওয়েব লিংক দিয়ে নিরাপদ key যাচাই সম্ভব নয়।", Toast.LENGTH_LONG).show() }
    private fun openKeySite() { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://ffvoicekey.auraffx.bond/"))) }
    private fun showHome() {
        val root = base("👑 FF VOICE")
        status = TextView(this).apply { text = "Voice library • Native floating panel"; setTextColor(cyan); textSize = 14f; setPadding(0,0,0,12) }
        root.addView(status)
        root.addView(button("＋ Voice Add (Gallery / Audio)") { pickAudio.launch(arrayOf("audio/*")) })
        root.addView(button("▶ Play selected voice") { selectedAudio?.let { startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(it, "audio/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)) } ?: Toast.makeText(this,"আগে Gallery থেকে audio নিন",Toast.LENGTH_SHORT).show() })
        textInput = field("এখানে লিখুন — Text to Voice")
        root.addView(textInput)
        val voices = Spinner(this)
        val voiceNames = (tts?.voices?.map { it.name } ?: listOf("Default voice"))
        voices.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, voiceNames)
        root.addView(voices)
        root.addView(button("🔊 Generate & Save Voice") { makeSpeechFile(voices.selectedItem?.toString()) })
        root.addView(button("Floating Window চালু করো") { enableFloating() })
        root.addView(button("Voice OFF / Stop") { tts?.stop(); stopService(Intent(this, FloatingService::class.java)); status.text = "Voice OFF" })
        root.addView(button("PIN Settings") { pinDialog() })
        root.addView(button("Logout") { showLogin() })
        setContentView(ScrollView(this).apply { addView(root) })
    }
    private fun enableFloating() {
        if (!Settings.canDrawOverlays(this)) { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))); return }
        ContextCompat.startForegroundService(this, Intent(this, FloatingService::class.java))
        status.text = "Floating panel started. Live microphone injection is not provided by Android public APIs."
    }
    private fun pinDialog() {
        val pin = EditText(this).apply { hint = "PIN"; inputType = 0x81 }
        android.app.AlertDialog.Builder(this).setTitle("PIN").setView(pin).setPositiveButton("Continue") { _, _ ->
            // Secure URL changes require a server-side owner/admin policy; no secret PIN is embedded in this client.
            Toast.makeText(this, "URL change is disabled until an authenticated owner endpoint is configured.", Toast.LENGTH_LONG).show()
        }.setNegativeButton("Cancel", null).show()
    }
    private fun makeSpeechFile(voiceName: String?) {
        val text = textInput.text.toString().trim()
        if (text.isEmpty()) { Toast.makeText(this,"লেখা লিখুন",Toast.LENGTH_SHORT).show(); return }
        val out = File(getExternalFilesDir(null), "FFVOICE_${System.currentTimeMillis()}.wav")
        val params = android.os.Bundle()
        if (voiceName != null) tts?.voices?.firstOrNull { it.name == voiceName }?.let { tts?.voice = it }
        val result = tts?.synthesizeToFile(text, params, out, "ffvoice_${System.currentTimeMillis()}")
        if (result == TextToSpeech.SUCCESS) status.text = "Saving voice: ${out.name} (check app files after synthesis)" else status.text = "TTS could not start"
    }
    override fun onInit(statusCode: Int) { if (statusCode == TextToSpeech.SUCCESS) tts?.language = Locale.getDefault() }
    override fun onDestroy() { tts?.shutdown(); super.onDestroy() }
}
