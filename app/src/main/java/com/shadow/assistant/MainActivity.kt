package com.shadow.assistant

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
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
<<<<<<< HEAD
import android.speech.tts.UtteranceProgressListener
=======
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
import android.speech.tts.Voice
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*
import java.util.Locale
<<<<<<< HEAD
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
=======
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private val bg = Color.rgb(8, 9, 16)
    private val panel = Color.rgb(20, 22, 34)
    private val purple = Color.rgb(160, 110, 255)
    private val white = Color.rgb(241, 239, 250)
    private val muted = Color.rgb(155, 153, 174)

    private lateinit var chatBox: LinearLayout
    private lateinit var input: EditText
    private lateinit var status: TextView
    private lateinit var languageButton: Button
    private var languageMode = "Auto"
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var ttsReady = false
    private var isSpeaking = false

<<<<<<< HEAD
    private lateinit var characterView: CharacterView
    private lateinit var sendButton: Button
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val history = mutableListOf<ChatTurn>()
    private val speakerButtons = mutableListOf<ImageButton>()
    private var currentUtteranceId: String? = null
    private var messageCounter = 0
    private var busy = false
    private val errorRed = Color.rgb(255, 138, 128)

=======
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        tts = TextToSpeech(this, this)
        buildScreen()
<<<<<<< HEAD
        addMessage("SHADOW", "হুম? ছায়ার ভেতর থেকে শুনছি তো... বলো, কী জানতে চাও? 👻", fromUser = false)
=======
        addMessage("SHADOW", "হুম? ছায়ার ভেতর থেকে শুনছি তো... বলো, কী জানতে চাও? 👻", false)
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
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
<<<<<<< HEAD
        val titleIcon = ImageView(this).apply {
            setImageResource(R.drawable.shadow_face)
        }
        top.addView(titleIcon, LinearLayout.LayoutParams(dp(36), dp(36)))
=======
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
        val title = TextView(this).apply {
            text = "SHADOW"
            textSize = 24f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
<<<<<<< HEAD
            setPadding(dp(10), 0, 0, 0)
=======
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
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
<<<<<<< HEAD
            setPadding(0, dp(4), 0, dp(6))
        }
        characterView = CharacterView(this)
        orbWrap.addView(characterView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(200)
        ))
=======
            setPadding(0, dp(12), 0, dp(10))
        }
        val orb = TextView(this).apply {
            text = "◉"
            textSize = 62f
            gravity = Gravity.CENTER
            setTextColor(purple)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(42, 24, 75), Color.rgb(12, 12, 25))
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), Color.rgb(104, 70, 170))
            }
        }
        orbWrap.addView(orb, LinearLayout.LayoutParams(dp(112), dp(112)))
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
        status = TextView(this).apply {
            text = "● ছায়া জেগে আছে"
            textSize = 12f
            setTextColor(Color.rgb(176, 145, 255))
            gravity = Gravity.CENTER
<<<<<<< HEAD
            setPadding(0, dp(4), 0, 0)
=======
            setPadding(0, dp(8), 0, 0)
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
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
        root.addView(chatScroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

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
<<<<<<< HEAD
            singleLine = false
=======
            setSingleLine(false)
            
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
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
<<<<<<< HEAD
        sendButton = Button(this).apply {
=======
        val send = Button(this).apply {
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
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
<<<<<<< HEAD
        controls.addView(sendButton, LinearLayout.LayoutParams(dp(48), dp(52)))
=======
        controls.addView(send, LinearLayout.LayoutParams(dp(48), dp(52)))
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
        root.addView(controls)

        setContentView(root)
    }

    private fun sendMessage() {
        val message = input.text.toString().trim()
        if (message.isEmpty()) return
<<<<<<< HEAD
        if (busy) {
            Toast.makeText(this, "Wait for SHADOW's reply…", Toast.LENGTH_SHORT).show()
            return
        }
        stopSpeaking()
        addMessage("তুমি", message, fromUser = true)
=======
        addMessage("তুমি", message, true)
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
        input.setText("")
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(input.windowToken, 0)

<<<<<<< HEAD
        val prefs = getSharedPreferences("shadow_settings", MODE_PRIVATE)
        val provider = prefs.getString("provider", AiClient.PROVIDER_GROQ) ?: AiClient.PROVIDER_GROQ
        val label = AiClient.providerLabel(provider)
        val key = prefs.getString(provider, "").orEmpty().trim()
        if (key.isEmpty()) {
            addMessage(
                "SHADOW • Error",
                "Missing $label API key. Open ⚙ Settings, paste your $label key and tap Save.",
                fromUser = false, isError = true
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
                        // failed turn is not kept in history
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
=======
        val reply = when {
            message.contains("hello", true) || message.contains("hi", true) ->
                "হেই! 👻 অন্ধকারের Wi‑Fi ধরে তোমার ডাক পেয়ে গেলাম। কী খবর?"
            message.contains("নাম") || message.contains("name", true) ->
                "আমার নাম SHADOW—ফোনের ভেতরের ছোট্ট ছায়া। ভয় পেও না, চার্জ খাই না! 😄"
            message.contains("তুমি কে") || message.contains("who are you", true) ->
                "আমি SHADOW! একটু রহস্যময়, একটু দুষ্টু—কিন্তু সাহায্য করতে সবসময় প্রস্তুত।"
            else -> "ওরে বাবা, আবার কী ধরাই দিলে? 👻 তোমার কথা শুনলাম: “$message”। AI সংযোগ পরের ধাপে যোগ হলে আরও বুদ্ধি করে উত্তর দেব!"
        }
        addMessage("SHADOW", reply, false)
    }

    private fun addMessage(sender: String, message: String, fromUser: Boolean) {
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(9), dp(12), dp(9))
            background = rounded(
<<<<<<< HEAD
                when {
                    isError -> Color.rgb(64, 28, 34)
                    fromUser -> Color.rgb(53, 39, 79)
                    else -> Color.rgb(30, 29, 45)
                }, 16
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

        // Speaker button: bottom-end of every normal AI reply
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

=======
                if (fromUser) Color.rgb(53, 39, 79) else Color.rgb(30, 29, 45), 16
            )
        }
        val label = TextView(this).apply {
            text = sender
            textSize = 11f
            setTextColor(if (fromUser) Color.rgb(207, 180, 255) else purple)
            typeface = Typeface.DEFAULT_BOLD
        }
        val body = TextView(this).apply {
            text = message
            textSize = 15f
            setTextColor(white)
            setPadding(0, dp(4), 0, 0)
        }
        card.addView(label)
        card.addView(body)
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = if (fromUser) Gravity.END else Gravity.START
            setPadding(0, dp(5), 0, dp(5))
            addView(card, LinearLayout.LayoutParams(
                (resources.displayMetrics.widthPixels * 0.78f).toInt(), -2
            ))
        }
        chatBox.addView(row)
        chatBox.post {
            (chatBox.parent as? ScrollView)?.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun cycleLanguage() {
        languageMode = when (languageMode) {
            "Auto" -> "বাংলা"
            "বাংলা" -> "English"
            else -> "Auto"
        }
        languageButton.text = languageMode
    }

    private fun startListening() {
<<<<<<< HEAD
        stopSpeaking()
=======
        if (isSpeaking) {
            status.text = "● কথা বলছি… একটু অপেক্ষা করো"
            return
        }
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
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
<<<<<<< HEAD
        fun space() = layout.addView(Space(this), LinearLayout.LayoutParams(1, dp(9)))
        fun field(label: String, key: String, secret: Boolean): EditText {
            val f = EditText(this).apply {
                hint = label
                setSingleLine(true)
                inputType = if (secret) {
                    android.text.InputType.TYPE_CLASS_TEXT or
                        android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                } else {
                    android.text.InputType.TYPE_CLASS_TEXT
                }
=======
        fun keyField(label: String, key: String): EditText {
            val field = EditText(this).apply {
                hint = label
                setSingleLine(true)
                inputType = android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
                setText(prefs.getString(key, ""))
                setTextColor(white)
                setHintTextColor(muted)
                background = rounded(panel, 12)
                setPadding(dp(10), dp(8), dp(10), dp(8))
            }
<<<<<<< HEAD
            layout.addView(f, LinearLayout.LayoutParams(-1, dp(48)))
            space()
            return f
        }

        val providerLabel = TextView(this).apply {
            text = "AI provider"
            setTextColor(muted)
            textSize = 12f
        }
        layout.addView(providerLabel)
        val group = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
        val rbGroq = RadioButton(this).apply {
            text = "Groq"; id = View.generateViewId(); setTextColor(white)
        }
        val rbOr = RadioButton(this).apply {
            text = "OpenRouter"; id = View.generateViewId(); setTextColor(white)
        }
        group.addView(rbGroq)
        group.addView(rbOr)
        if (prefs.getString("provider", AiClient.PROVIDER_GROQ) == AiClient.PROVIDER_OPENROUTER)
            rbOr.isChecked = true else rbGroq.isChecked = true
        layout.addView(group)
        space()

        val groq = field("Groq API Key", "groq", true)
        val groqModel = field("Groq model (default: ${AiClient.DEFAULT_GROQ_MODEL})", "groq_model", false)
        val openRouter = field("OpenRouter API Key", "openrouter", true)
        val orModel = field("OpenRouter model (default: ${AiClient.DEFAULT_OPENROUTER_MODEL})", "openrouter_model", false)
        val gemini = field("Gemini API Key (not used yet)", "gemini", true)
=======
            layout.addView(field, LinearLayout.LayoutParams(-1, dp(48)))
            layout.addView(Space(this), LinearLayout.LayoutParams(1, dp(9)))
            return field
        }
        val gemini = keyField("Gemini API Key", "gemini")
        val groq = keyField("Groq API Key", "groq")
        val openRouter = keyField("OpenRouter API Key", "openrouter")
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886

        val test = Button(this).apply {
            text = "Test Shadow Voice 🔊"
            setTextColor(white)
            background = rounded(Color.rgb(88, 55, 145), 14)
<<<<<<< HEAD
            setOnClickListener {
                speakText("voice_test", "হুম? ছায়ার ভেতর থেকে শুনছি তো! Hello, I am Shadow.")
            }
        }
        layout.addView(test, LinearLayout.LayoutParams(-1, dp(48)))

        val scroll = ScrollView(this).apply { addView(layout) }
        AlertDialog.Builder(this)
            .setTitle("SHADOW Settings")
            .setView(scroll)
            .setPositiveButton("Save") { _, _ ->
                prefs.edit()
                    .putString("provider",
                        if (rbOr.isChecked) AiClient.PROVIDER_OPENROUTER else AiClient.PROVIDER_GROQ)
                    .putString("groq", groq.text.toString().trim())
                    .putString("groq_model", groqModel.text.toString().trim())
                    .putString("openrouter", openRouter.text.toString().trim())
                    .putString("openrouter_model", orModel.text.toString().trim())
                    .putString("gemini", gemini.text.toString().trim())
=======
            setOnClickListener { speak("হুম? ছায়ার ভেতর থেকে শুনছি তো! Hello, I am Shadow.") }
        }
        layout.addView(test, LinearLayout.LayoutParams(-1, dp(48)))
        val dialog = AlertDialog.Builder(this)
            .setTitle("SHADOW Settings")
            .setView(layout)
            .setPositiveButton("Save") { _, _ ->
                prefs.edit()
                    .putString("gemini", gemini.text.toString().trim())
                    .putString("groq", groq.text.toString().trim())
                    .putString("openrouter", openRouter.text.toString().trim())
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
                    .apply()
                Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
<<<<<<< HEAD
            .show()
    }

    // ---- Text-to-speech -------------------------------------------------

    private fun toggleSpeak(id: String, text: String) {
        if (isSpeaking && currentUtteranceId == id) {
            stopSpeaking()
        } else {
            speakText(id, text)
        }
    }

    /** Central place that keeps isSpeaking, the character, status text and speaker icons in sync. */
    private fun updateSpeaking(value: Boolean) {
        isSpeaking = value
        characterView.speaking = value
        if (value) status.text = "● SHADOW কথা বলছে…"
        else if (!busy) status.text = "● ছায়া জেগে আছে"
        for (b in speakerButtons) {
            b.setColorFilter(if (value && b.tag == currentUtteranceId) purple else muted)
        }
    }

    private fun stopSpeaking() {
        currentUtteranceId = null // ignore late callbacks from the utterance we cancel
        tts?.stop()
        updateSpeaking(false)
    }

    private fun speakText(id: String, rawText: String) {
=======
            .create()
        dialog.show()
    }

    private fun speak(text: String) {
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
        if (!ttsReady) {
            Toast.makeText(this, "Voice is still starting…", Toast.LENGTH_SHORT).show()
            return
        }
<<<<<<< HEAD
        val text = rawText
            .replace(Regex("[*_`#]"), "")
            .replace(Regex("[\\p{So}\\p{Cn}\\uFE0F]"), "")
            .trim()
            .take(3900)
        if (text.isEmpty()) return

        stopSpeaking()
        if (!configureVoice(text)) {
            status.text = "● এই ভাষার voice নেই — Settings › Text-to-speech এ voice install করো"
            Toast.makeText(
                this,
                "No TTS voice for this language. Install it in Android Settings › Text-to-speech.",
                Toast.LENGTH_LONG
            ).show()
            return
        }
        currentUtteranceId = id
        updateSpeaking(true)
        val rc = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
        if (rc == TextToSpeech.ERROR) {
            currentUtteranceId = null
            updateSpeaking(false)
            status.text = "● Voice error"
        }
    }

    /** Picks language by script of the text and prefers a female voice when the engine exposes one. */
    private fun configureVoice(text: String): Boolean {
        val engine = tts ?: return false
        val bangla = text.any { it in '\u0980'..'\u09FF' }
        val candidates = if (bangla) {
            listOf(Locale("bn", "BD"), Locale("bn", "IN"), Locale("bn"))
        } else {
            listOf(Locale.US, Locale.UK, Locale.ENGLISH)
        }
        val locale = candidates.firstOrNull {
            engine.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE
        } ?: return false
        engine.setLanguage(locale)

        val female = pickFemaleVoice(engine, locale)
        if (female != null) {
            engine.setVoice(female)
            engine.setPitch(1.05f)
        } else {
            // No gender metadata on this device: raise pitch slightly for a softer, feminine tone.
            engine.setPitch(1.18f)
        }
        engine.setSpeechRate(0.97f)
        return true
    }

    private fun pickFemaleVoice(engine: TextToSpeech, locale: Locale): Voice? {
        val all: Set<Voice> = try {
            engine.voices ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
        return all
            .filter {
                it.locale.language == locale.language &&
                    !it.features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) &&
                    it.name.contains("female", ignoreCase = true)
            }
            .sortedWith(
                compareBy<Voice>(
                    { it.locale.country != locale.country },
                    { it.isNetworkConnectionRequired },
                    { -it.quality }
                )
            )
            .firstOrNull()
    }

    override fun onInit(statusCode: Int) {
        if (statusCode != TextToSpeech.SUCCESS) {
            status.text = "● Voice engine চালু হয়নি"
            return
        }
        ttsReady = true
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                runOnUiThread { if (utteranceId == currentUtteranceId) updateSpeaking(true) }
            }

            override fun onDone(utteranceId: String?) {
                runOnUiThread {
                    if (utteranceId == currentUtteranceId) {
                        currentUtteranceId = null
                        updateSpeaking(false)
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                runOnUiThread {
                    if (utteranceId == currentUtteranceId) {
                        currentUtteranceId = null
                        updateSpeaking(false)
                        status.text = "● Voice error"
                    }
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                onError(utteranceId)
            }

            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                runOnUiThread {
                    if (utteranceId == currentUtteranceId) {
                        currentUtteranceId = null
                        updateSpeaking(false)
                    }
=======
        isSpeaking = true
        status.text = "● SHADOW কথা বলছে…"
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "shadow_voice_test")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode != TextToSpeech.SUCCESS) return
        ttsReady = true
        val bangla = Locale("bn", "BD")
        val result = tts?.setLanguage(bangla)
        tts?.setPitch(1.08f)
        tts?.setSpeechRate(0.96f)

        // Android TTS voices do not expose a reliable gender flag on every device.
        // Prefer a voice whose name identifies it as female, otherwise use the device default.
        val voices: Set<Voice> = tts?.voices ?: emptySet()
        val female = voices.firstOrNull {
            it.name.contains("female", true) &&
                (it.locale.language == "bn" || it.locale.language == "en")
        }
        if (female != null) tts?.voice = female

        tts?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                runOnUiThread { isSpeaking = true }
            }
            override fun onDone(utteranceId: String?) {
                runOnUiThread {
                    isSpeaking = false
                    status.text = "● ছায়া জেগে আছে"
                }
            }
            override fun onError(utteranceId: String?) {
                runOnUiThread {
                    isSpeaking = false
                    status.text = "● Voice error"
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
                }
            }
        })
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 41 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            startListening()
        } else if (requestCode == 41) {
            status.text = "● মাইক্রোফোন permission দরকার"
        }
    }

    override fun onDestroy() {
<<<<<<< HEAD
        executor.shutdownNow()
=======
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
        speechRecognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
