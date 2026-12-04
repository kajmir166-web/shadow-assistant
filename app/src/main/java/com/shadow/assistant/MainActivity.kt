package com.shadow.assistant

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.*
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private val bg = Color.rgb(8, 9, 16)
    private val panel = Color.rgb(20, 22, 34)
    private val purple = Color.rgb(160, 110, 255)
    private val white = Color.rgb(241, 239, 250)
    private val muted = Color.rgb(155, 153, 174)
    private val errorRed = Color.rgb(255, 138, 128)

    private lateinit var chatBox: LinearLayout
    private lateinit var input: EditText
    private lateinit var status: TextView
    private lateinit var languageButton: Button
    private lateinit var characterView: CharacterView
    private lateinit var sendButton: Button

    private var languageMode = "Auto"
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var ttsReady = false
    private var isSpeaking = false
    private var busy = false
    private var currentUtteranceId: String? = null
    private var messageCounter = 0

    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val history = mutableListOf<ChatTurn>()
    private val speakerButtons = mutableListOf<ImageButton>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        tts = TextToSpeech(this, this)
        buildScreen()
        addMessage("SHADOW", "হুম? ছায়ার ভেতর থেকে শুনছি তো... বলো, কী জানতে চাও? 👻", fromUser = false)
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS && tts != null) {
            ttsReady = true
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    runOnUiThread {
                        if (isFinishing || isDestroyed) return@runOnUiThread
                        isSpeaking = true
                        status.text = "● কথা বলছি…"
                        updateSpeakerIcons()
                    }
                }

                override fun onDone(utteranceId: String?) {
                    runOnUiThread {
                        if (isFinishing || isDestroyed) return@runOnUiThread
                        isSpeaking = false
                        currentUtteranceId = null
                        status.text = if (busy) "● ভাবছি…" else "● ছায়া জেগে আছে"
                        updateSpeakerIcons()
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    runOnUiThread {
                        if (isFinishing || isDestroyed) return@runOnUiThread
                        isSpeaking = false
                        currentUtteranceId = null
                        status.text = if (busy) "● ভাবছি…" else "● ছায়া জেগে আছে"
                        updateSpeakerIcons()
                    }
                }
            })
            applyPreferredVoice()
        }
    }

    private fun applyPreferredVoice() {
        val engine = tts ?: return
        val targetLocale = when (languageMode) {
            "বাংলা" -> Locale("bn", "BD")
            "English" -> Locale.US
            else -> Locale.getDefault()
        }
        engine.language = targetLocale
        val voices: Set<Voice>? = engine.voices
        if (!voices.isNullOrEmpty()) {
            val matched = voices.firstOrNull {
                it.locale.language == targetLocale.language && !it.isNetworkConnectionRequired
            } ?: voices.firstOrNull { it.locale.language == targetLocale.language }
            if (matched != null) {
                engine.voice = matched
            }
        }
        engine.setPitch(1.08f)
        engine.setSpeechRate(1.0f)
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(12))
            setBackgroundColor(bg)
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val titleIcon = ImageView(this).apply {
            setImageResource(R.drawable.shadow_face)
        }
        top.addView(titleIcon, LinearLayout.LayoutParams(dp(36), dp(36)))

        val title = TextView(this).apply {
            text = "SHADOW"
            textSize = 24f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(10), 0, 0, 0)
        }
        val settings = Button(this).apply {
            text = "⚙"
            textSize = 20f
            setTextColor(white)
            background = rounded(panel, 18)
            setOnClickListener { showSettings() }
        }
        top.addView(title, LinearLayout.LayoutParams(0, dp(48), 1f))
        top.addView(settings, LinearLayout.LayoutParams(dp(52), dp(46)))
        root.addView(top)

        val orbWrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(6))
        }
        characterView = CharacterView(this)
        orbWrap.addView(
            characterView,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(200))
        )

        status = TextView(this).apply {
            text = "● ছায়া জেগে আছে"
            textSize = 12f
            setTextColor(Color.rgb(176, 145, 255))
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, 0)
        }
        orbWrap.addView(status)
        root.addView(orbWrap)

        val chatScroll = ScrollView(this).apply {
            isFillViewport = false
            background = rounded(panel, 20)
            clipToOutline = true
        }
        chatBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(14), dp(12), dp(14))
        }
        chatScroll.addView(chatBox)
        root.addView(
            chatScroll,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        )

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, 0)
        }
        languageButton = Button(this).apply {
            text = "Auto"
            textSize = 12f
            setTextColor(white)
            background = rounded(panel, 14)
            setOnClickListener { cycleLanguage() }
        }
        input = EditText(this).apply {
            hint = "মেসেজ লেখো… / Type a message"
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 15f
                     setSingleLine(false)
            maxLines = 3
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = rounded(panel, 16)
            isSaveEnabled = true
        }
        val mic = Button(this).apply {
            text = "🎙"
            textSize = 18f
            setTextColor(white)
            background = rounded(panel, 16)
            setOnClickListener { startListening() }
        }
        sendButton = Button(this).apply {
            text = "➤"
            textSize = 20f
            setTextColor(Color.WHITE)
            background = rounded(Color.rgb(105, 66, 175), 16)
            setOnClickListener { sendMessage() }
        }

        controls.addView(languageButton, LinearLayout.LayoutParams(dp(68), dp(52)))
        controls.addView(Space(this), LinearLayout.LayoutParams(dp(6), 1))
        controls.addView(input, LinearLayout.LayoutParams(0, dp(52), 1f))
        controls.addView(Space(this), LinearLayout.LayoutParams(dp(5), 1))
        controls.addView(mic, LinearLayout.LayoutParams(dp(48), dp(52)))
        controls.addView(Space(this), LinearLayout.LayoutParams(dp(5), 1))
        controls.addView(sendButton, LinearLayout.LayoutParams(dp(48), dp(52)))
        root.addView(controls)

        setContentView(root)
    }

    private fun sendMessage() {
        val message = input.text.toString().trim()
        if (message.isEmpty()) return
        if (busy) {
            Toast.makeText(this, "Wait for SHADOW's reply…", Toast.LENGTH_SHORT).show()
            return
        }
        stopSpeaking()
        addMessage("তুমি", message, fromUser = true)
        input.setText("")
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(input.windowToken, 0)

        val prefs = getSharedPreferences("shadow_settings", MODE_PRIVATE)
        val provider = prefs.getString("provider", AiClient.PROVIDER_GROQ) ?: AiClient.PROVIDER_GROQ
        val label = AiClient.providerLabel(provider)
        val key = prefs.getString(provider, "").orEmpty().trim()
        if (key.isEmpty()) {
            addMessage(
                "SHADOW • Error",
                "Missing $label API key. Open ⚙ Settings, paste your $label key and tap Save.",
                fromUser = false,
                isError = true
            )
            return
        }
        val defaultModel = if (provider == AiClient.PROVIDER_OPENROUTER)
            AiClient.DEFAULT_OPENROUTER_MODEL else AiClient.DEFAULT_GROQ_MODEL
        val model = prefs.getString("${provider}_model", "").orEmpty().trim().ifEmpty { defaultModel }

        history.add(ChatTurn("user", message))
        val context = history.takeLast(12).toList()
        val system = buildSystemPrompt()

        setBusy(true)
        executor.execute {
            val result = AiClient.chat(provider, key, model, system, context)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                setBusy(false)
                when (result) {
                    is AiResult.Success -> {
                        history.add(ChatTurn("assistant", result.text))
                        addMessage("SHADOW", result.text, fromUser = false)
                    }
                    is AiResult.Failure -> {
                        if (history.lastOrNull()?.role == "user") history.removeAt(history.lastIndex)
                        addMessage("SHADOW • Error", result.message, fromUser = false, isError = true)
                    }
                }
            }
        }
    }

    private fun buildSystemPrompt(): String {
        val lang = when (languageMode) {
            "বাংলা" -> "Always reply in Bangla (Bengali script)."
            "English" -> "Always reply in English."
            else -> "Reply in the same language the user writes in (Bangla or English)."
        }
        return "You are SHADOW, a friendly, slightly mischievous female spirit assistant living inside " +
            "the user's phone. $lang Keep replies short (1-4 sentences) and conversational. " +
            "Do not use markdown, lists or emoji spam, because your replies are read aloud."
    }

    private fun setBusy(value: Boolean) {
        busy = value
        sendButton.alpha = if (value) 0.5f else 1f
        if (value) status.text = "● ভাবছি…"
        else if (!isSpeaking) status.text = "● ছায়া জেগে আছে"
    }

    private fun addMessage(
        sender: String,
        message: String,
        fromUser: Boolean,
        isError: Boolean = false
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(9), dp(12), dp(9))
            background = rounded(
                when {
                    isError -> Color.rgb(64, 28, 34)
                    fromUser -> Color.rgb(53, 39, 79)
                    else -> Color.rgb(30, 29, 45)
                },
                16
            )
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        if (!fromUser && !isError) {
            val avatar = ImageView(this).apply { setImageResource(R.drawable.shadow_char) }
            header.addView(avatar, LinearLayout.LayoutParams(dp(18), dp(24)))
            header.addView(Space(this), LinearLayout.LayoutParams(dp(6), 1))
        }
        val label = TextView(this).apply {
            text = sender
            textSize = 11f
            setTextColor(
                when {
                    isError -> errorRed
                    fromUser -> Color.rgb(207, 180, 255)
                    else -> purple
                }
            )
            typeface = Typeface.DEFAULT_BOLD
        }
        header.addView(label)

        val body = TextView(this).apply {
            text = message
            textSize = 15f
            setTextColor(if (isError) Color.rgb(255, 205, 200) else white)
            setPadding(0, dp(4), 0, 0)
            setTextIsSelectable(true)
        }
        card.addView(header)
        card.addView(body)

        if (!fromUser && !isError) {
            val id = "msg_${++messageCounter}"
            val speaker = ImageButton(this).apply {
                setImageResource(R.drawable.ic_speaker)
                setColorFilter(muted)
                background = rounded(Color.rgb(44, 40, 66), 18)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(dp(8), dp(8), dp(8), dp(8))
                tag = id
                contentDescription = "Speak this message"
                setOnClickListener { toggleSpeak(id, message) }
            }
            speakerButtons.add(speaker)
            val footer = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.END
                setPadding(0, dp(6), 0, 0)
            }
            footer.addView(speaker, LinearLayout.LayoutParams(dp(36), dp(36)))
            card.addView(footer, LinearLayout.LayoutParams(-1, -2))
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = if (fromUser) Gravity.END else Gravity.START
            setPadding(0, dp(5), 0, dp(5))
            addView(
                card,
                LinearLayout.LayoutParams((resources.displayMetrics.widthPixels * 0.78f).toInt(), -2)
            )
        }
        chatBox.addView(row)
        chatBox.post {
            (chatBox.parent as? ScrollView)?.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun toggleSpeak(utteranceId: String, text: String) {
        if (isSpeaking && currentUtteranceId == utteranceId) {
            stopSpeaking()
            return
        }
        stopSpeaking()
        if (!ttsReady || tts == null) {
            Toast.makeText(this, "TTS is not ready yet", Toast.LENGTH_SHORT).show()
            return
        }
        applyPreferredVoice()
        currentUtteranceId = utteranceId
        isSpeaking = true
        status.text = "● কথা বলছি…"
        updateSpeakerIcons()
        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }

    private fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        isSpeaking = false
        currentUtteranceId = null
        updateSpeakerIcons()
        if (!busy) {
            status.text = "● ছায়া জেগে আছে"
        }
    }

    private fun updateSpeakerIcons() {
        for (btn in speakerButtons) {
            val active = isSpeaking && btn.tag == currentUtteranceId
            btn.setColorFilter(if (active) purple else muted)
        }
    }

    private fun cycleLanguage() {
        languageMode = when (languageMode) {
            "Auto" -> "বাংলা"
            "বাংলা" -> "English"
            else -> "Auto"
        }
        languageButton.text = languageMode
        applyPreferredVoice()
    }

    private fun startListening() {
        stopSpeaking()
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "● এই ডিভাইসে Speech Recognition নেই"
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 41)
            return
        }
        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { status.text = "● শুনছি…" }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { status.text = "● শুনেছি" }
                override fun onError(error: Int) { status.text = "● আবার চেষ্টা করো" }
                override fun onResults(results: Bundle?) {
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull().orEmpty()
                    if (text.isNotBlank()) {
                        input.setText(text)
                        input.setSelection(input.text.length)
                    }
                    status.text = "● ছায়া জেগে আছে"
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val locale = when (languageMode) {
                "বাংলা" -> "bn-BD"
                "English" -> "en-US"
                else -> Locale.getDefault().toLanguageTag()
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, locale)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            }
            speechRecognizer?.startListening(intent)
        } catch (_: Exception) {
            status.text = "● মাইক্রোফোন চালু করা যায়নি"
        }
    }

    private fun showSettings() {
        val prefs = getSharedPreferences("shadow_settings", MODE_PRIVATE)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        fun space() = layout.addView(Space(this), LinearLayout.LayoutParams(1, dp(9)))
        fun field(label: String, key: String, secret: Boolean): EditText {
            val f = EditText(this).apply {
                hint = label
                setSingleLine(true)
                inputType = if (secret) {
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                } else {
                    InputType.TYPE_CLASS_TEXT
                }
                setText(prefs.getString(key, "").orEmpty())
            }
            layout.addView(f)
            space()
            return f
        }

        val providers = arrayOf(AiClient.PROVIDER_GROQ, AiClient.PROVIDER_OPENROUTER)
        val providerLabels = arrayOf(
            AiClient.providerLabel(AiClient.PROVIDER_GROQ),
            AiClient.providerLabel(AiClient.PROVIDER_OPENROUTER)
        )
        var selectedProvider = prefs.getString("provider", AiClient.PROVIDER_GROQ) ?: AiClient.PROVIDER_GROQ
        val providerSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, providerLabels)
            setSelection(providers.indexOf(selectedProvider).coerceAtLeast(0))
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    selectedProvider = providers.getOrElse(position) { AiClient.PROVIDER_GROQ }
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }
        layout.addView(providerSpinner)
        space()

        val groqKeyField = field("Groq API Key", AiClient.PROVIDER_GROQ, secret = true)
        val groqModelField = field(
            "Groq Model (default: ${AiClient.DEFAULT_GROQ_MODEL})",
            "${AiClient.PROVIDER_GROQ}_model",
            secret = false
        )
        val openRouterKeyField = field("OpenRouter API Key", AiClient.PROVIDER_OPENROUTER, secret = true)
        val openRouterModelField = field(
            "OpenRouter Model (default: ${AiClient.DEFAULT_OPENROUTER_MODEL})",
            "${AiClient.PROVIDER_OPENROUTER}_model",
            secret = false
        )

        AlertDialog.Builder(this)
            .setTitle("SHADOW Settings")
            .setView(layout)
            .setPositiveButton("Save") { _, _ ->
                prefs.edit()
                    .putString("provider", selectedProvider)
                    .putString(AiClient.PROVIDER_GROQ, groqKeyField.text.toString().trim())
                    .putString("${AiClient.PROVIDER_GROQ}_model", groqModelField.text.toString().trim())
                    .putString(AiClient.PROVIDER_OPENROUTER, openRouterKeyField.text.toString().trim())
                    .putString("${AiClient.PROVIDER_OPENROUTER}_model", openRouterModelField.text.toString().trim())
                    .apply()
                Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 41 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startListening()
        }
    }

    override fun onDestroy() {
        stopSpeaking()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        try {
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
        executor.shutdownNow()
        super.onDestroy()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radiusDp: Int): GradientDrawable = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
    }
}
