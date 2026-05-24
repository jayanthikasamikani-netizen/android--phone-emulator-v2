package com.example.viewmodel

import android.app.Application
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.api.Content
import com.example.api.GenerateContentRequest
import com.example.api.Part
import com.example.api.RetrofitClient
import com.example.model.AppItem
import com.example.model.ChatMessage
import com.example.model.NoteItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PhoneViewModel(application: Application) : AndroidViewModel(application) {

    // --- System State ---
    private val _currentTime = MutableStateFlow("")
    val currentTime: StateFlow<String> = _currentTime.asStateFlow()

    private val _batteryLevel = MutableStateFlow(84)
    val batteryLevel: StateFlow<Int> = _batteryLevel.asStateFlow()

    private val _isCharging = MutableStateFlow(false)
    val isCharging: StateFlow<Boolean> = _isCharging.asStateFlow()

    private val _brightness = MutableStateFlow(0.85f)
    val brightness: StateFlow<Float> = _brightness.asStateFlow()

    private val _wallpaperIndex = MutableStateFlow(0)
    val wallpaperIndex: StateFlow<Int> = _wallpaperIndex.asStateFlow()

    private val _isStatusBarExpanded = MutableStateFlow(false)
    val isStatusBarExpanded: StateFlow<Boolean> = _isStatusBarExpanded.asStateFlow()

    // --- Quick Settings ---
    private val _wifiEnabled = MutableStateFlow(true)
    val wifiEnabled: StateFlow<Boolean> = _wifiEnabled.asStateFlow()

    private val _bluetoothEnabled = MutableStateFlow(false)
    val bluetoothEnabled: StateFlow<Boolean> = _bluetoothEnabled.asStateFlow()

    private val _locationEnabled = MutableStateFlow(true)
    val locationEnabled: StateFlow<Boolean> = _locationEnabled.asStateFlow()

    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _darkThemeEnabled = MutableStateFlow(true)
    val darkThemeEnabled: StateFlow<Boolean> = _darkThemeEnabled.asStateFlow()

    private val _flashlightEnabled = MutableStateFlow(false)
    val flashlightEnabled: StateFlow<Boolean> = _flashlightEnabled.asStateFlow()

    private val _airplaneModeEnabled = MutableStateFlow(false)
    val airplaneModeEnabled: StateFlow<Boolean> = _airplaneModeEnabled.asStateFlow()

    // --- Lockscreen Security ---
    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _lockscreenPin = MutableStateFlow("") // Empty means "Slide to unlock"
    val lockscreenPin: StateFlow<String> = _lockscreenPin.asStateFlow()

    private val _enteredPin = MutableStateFlow("")
    val enteredPin: StateFlow<String> = _enteredPin.asStateFlow()

    private val _isPinIncorrect = MutableStateFlow(false)
    val isPinIncorrect: StateFlow<Boolean> = _isPinIncorrect.asStateFlow()

    // --- Navigation & Apps ---
    private val _installedApps = MutableStateFlow<List<AppItem>>(emptyList())
    val installedApps: StateFlow<List<AppItem>> = _installedApps.asStateFlow()

    private val _playStoreApps = MutableStateFlow<List<AppItem>>(emptyList())
    val playStoreApps: StateFlow<List<AppItem>> = _playStoreApps.asStateFlow()

    private val _currentOpenAppId = MutableStateFlow<String?>(null)
    val currentOpenAppId: StateFlow<String?> = _currentOpenAppId.asStateFlow()

    private val _notifications = MutableStateFlow<List<String>>(
        listOf("Welcome to Phone Simulator! Drag down from the very top to access your Quick Settings panel.")
    )
    val notifications: StateFlow<List<String>> = _notifications.asStateFlow()

    // --- App: Play Store Selected ID ---
    private val _selectedPlayStoreAppId = MutableStateFlow<String?>(null)
    val selectedPlayStoreAppId: StateFlow<String?> = _selectedPlayStoreAppId.asStateFlow()

    // --- App: Notes/AIPad States ---
    private val _notes = MutableStateFlow<List<NoteItem>>(
        listOf(
            NoteItem(title = "Virtual Device Log", content = "Welcome to your new virtual Android phone!\n\nThis phone features standard Google Play Store, virtual widgets, and a working hardware frame.\n\nEnjoy testing!"),
            NoteItem(title = "Shopping List", content = "- Organic Mangoes\n- Whole Milk\n- Green tea tea-bags\n- Cookies 🍪")
        )
    )
    val notes: StateFlow<List<NoteItem>> = _notes.asStateFlow()

    // --- App: Phone Dialer States ---
    private val _dialerNumber = MutableStateFlow("")
    val dialerNumber: StateFlow<String> = _dialerNumber.asStateFlow()

    private val _activeCallContact = MutableStateFlow<String?>(null)
    val activeCallContact: StateFlow<String?> = _activeCallContact.asStateFlow()

    private val _activeCallStatus = MutableStateFlow("")
    val activeCallStatus: StateFlow<String> = _activeCallStatus.asStateFlow()

    // --- App: Gemini Assistant Chat States ---
    private val _assistantChat = MutableStateFlow<List<ChatMessage>>(
        listOf(ChatMessage(text = "Hi! I am your virtual Gemini Assistant built into this smartphone. How can I help you explore, code, or simulate today? 📱✨", isUser = false))
    )
    val assistantChat: StateFlow<List<ChatMessage>> = _assistantChat.asStateFlow()

    private val _assistantInput = MutableStateFlow("")
    val assistantInput: StateFlow<String> = _assistantInput.asStateFlow()

    private val _isAssistantTyping = MutableStateFlow(false)
    val isAssistantTyping: StateFlow<Boolean> = _isAssistantTyping.asStateFlow()

    // --- App: Browser States ---
    private val _browserUrl = MutableStateFlow("google.com")
    val browserUrl: StateFlow<String> = _browserUrl.asStateFlow()

    private val _browserSearchQuery = MutableStateFlow("")
    val browserSearchQuery: StateFlow<String> = _browserSearchQuery.asStateFlow()

    // --- App: Retro Pong Loop States ---
    private val _pongPlayerScore = MutableStateFlow(0)
    val pongPlayerScore: StateFlow<Int> = _pongPlayerScore.asStateFlow()

    private val _pongAiScore = MutableStateFlow(0)
    val pongAiScore: StateFlow<Int> = _pongAiScore.asStateFlow()

    private val _pongBallX = MutableStateFlow(0.5f)
    val pongBallX: StateFlow<Float> = _pongBallX.asStateFlow()

    private val _pongBallY = MutableStateFlow(0.5f)
    val pongBallY: StateFlow<Float> = _pongBallY.asStateFlow()

    private val _pongPaddlePlayer = MutableStateFlow(0.5f)
    val pongPaddlePlayer: StateFlow<Float> = _pongPaddlePlayer.asStateFlow()

    private val _pongPaddleAi = MutableStateFlow(0.5f)
    val pongPaddleAi: StateFlow<Float> = _pongPaddleAi.asStateFlow()

    private var pongJob: Job? = null
    private var ballVx = 0.015f
    private var ballVy = 0.012f

    // --- App: Zen breathing scale ---
    private val _zenPulse = MutableStateFlow(1f)
    val zenPulse: StateFlow<Float> = _zenPulse.asStateFlow()

    // --- Google Play Services Sign-In State ---
    private val _isGoogleSignedIn = MutableStateFlow(false)
    val isGoogleSignedIn: StateFlow<Boolean> = _isGoogleSignedIn.asStateFlow()

    private val _googleEmail = MutableStateFlow("")
    val googleEmail: StateFlow<String> = _googleEmail.asStateFlow()

    private val _googleName = MutableStateFlow("")
    val googleName: StateFlow<String> = _googleName.asStateFlow()

    fun googleSignIn(email: String, name: String) {
        _googleEmail.value = email
        _googleName.value = name
        _isGoogleSignedIn.value = true
        addNotification("Signed in to Google Play Services as $email!")
    }

    fun googleSignOut() {
        _googleEmail.value = ""
        _googleName.value = ""
        _isGoogleSignedIn.value = false
        addNotification("Signed out of Google Play Services account.")
    }

    private val handler = Handler(Looper.getMainLooper())
    private val clockRunnable = object : Runnable {
        override fun run() {
            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            _currentTime.value = sdf.format(Date())
            handler.postDelayed(this, 1000)
        }
    }

    init {
        // Start Clock
        clockRunnable.run()

        // Setup Play Store catalog entries
        _playStoreApps.value = AppItem.getPlayStoreApps()

        // Default preinstalled apps (Play Store, Settings, Phone, Browser starts installed)
        // Keep download apps in the play store so the user downloads them!
    }

    override fun onCleared() {
        super.onCleared()
        handler.removeCallbacks(clockRunnable)
        stopPongGame()
    }

    // --- Action Handlers ---

    fun toggleWifi() {
        _wifiEnabled.value = !_wifiEnabled.value
        addNotification("Wi-Fi network connected: ${_wifiEnabled.value}")
    }

    fun toggleBluetooth() {
        _bluetoothEnabled.value = !_bluetoothEnabled.value
        addNotification("Bluetooth turned: ${if (_bluetoothEnabled.value) "ON" else "OFF"}")
    }

    fun toggleLocation() {
        _locationEnabled.value = !_locationEnabled.value
    }

    fun toggleSound() {
        _soundEnabled.value = !_soundEnabled.value
    }

    fun toggleDarkTheme() {
        _darkThemeEnabled.value = !_darkThemeEnabled.value
    }

    fun toggleFlashlight() {
        _flashlightEnabled.value = !_flashlightEnabled.value
    }

    fun toggleAirplaneMode() {
        _airplaneModeEnabled.value = !_airplaneModeEnabled.value
        if (_airplaneModeEnabled.value) {
            _wifiEnabled.value = false
        }
    }

    fun adjustBrightness(level: Float) {
        _brightness.value = level.coerceIn(0.1f, 1.0f)
    }

    fun changeWallpaper() {
        _wallpaperIndex.value = (_wallpaperIndex.value + 1) % 4
    }

    fun setStatusBarExpanded(expanded: Boolean) {
        _isStatusBarExpanded.value = expanded
    }

    fun addNotification(message: String) {
        _notifications.update { listOf(message) + it.take(8) }
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
    }

    // --- Lockscreen Security ---

    fun swipeUnlock() {
        if (_lockscreenPin.value.isEmpty()) {
            _isLocked.value = false
        }
    }

    fun setPinCode(pin: String) {
        _lockscreenPin.value = pin
        addNotification("Device Lock pattern updated successfully.")
    }

    fun inputPinDigit(digit: String) {
        if (_enteredPin.value.length < 4) {
            _enteredPin.value += digit
            _isPinIncorrect.value = false
        }

        if (_enteredPin.value.length == 4) {
            if (_enteredPin.value == _lockscreenPin.value) {
                _isLocked.value = false
                _enteredPin.value = ""
                _isPinIncorrect.value = false
            } else {
                _isPinIncorrect.value = true
                _enteredPin.value = "" // Reset on incorrect PIN
            }
        }
    }

    fun clearPinInput() {
        _enteredPin.value = ""
        _isPinIncorrect.value = false
    }

    fun lockDevice() {
        _isLocked.value = true
        _isStatusBarExpanded.value = false
        _currentOpenAppId.value = null
    }

    // --- Application Navigation ---

    fun openApp(appId: String) {
        _currentOpenAppId.value = appId
        _isStatusBarExpanded.value = false

        // Quick setup logic for specific apps on launch
        if (appId == "com.colorpong.game") {
            startPongGame()
        } else {
            stopPongGame()
        }
    }

    fun closeActiveApp() {
        _currentOpenAppId.value = null
        _selectedPlayStoreAppId.value = null
        stopPongGame()
    }

    // --- Google Play Store Downloader ---

    fun setPlayStoreSelectedApp(appId: String?) {
        _selectedPlayStoreAppId.value = appId
    }

    fun installApp(appId: String) {
        viewModelScope.launch {
            // Find in catalog
            var targetApp: AppItem? = null
            _playStoreApps.update { list ->
                list.map { app ->
                     if (app.id == appId && !app.isInstalled && !app.isDownloading) {
                         targetApp = app
                         app.copy(isDownloading = true, installProgress = 0f)
                     } else {
                         app
                     }
                }
            }

            if (targetApp != null) {
                // Simulating horizontal download progression
                for (p in 1..10) {
                    delay(250)
                    _playStoreApps.update { list ->
                        list.map { app ->
                            if (app.id == appId) {
                                app.copy(installProgress = p / 10f)
                            } else {
                                app
                            }
                        }
                    }
                }

                _playStoreApps.update { list ->
                    list.map { app ->
                        if (app.id == appId) {
                            app.copy(isDownloading = false, isInstalled = true, installProgress = 1.0f)
                        } else {
                            app
                        }
                    }
                }

                // Add to installed app shortcuts
                val updatedApp = _playStoreApps.value.find { it.id == appId }
                if (updatedApp != null) {
                    _installedApps.update { it + updatedApp }
                    addNotification("Successfully installed ${updatedApp.name}!")
                }
            }
        }
    }

    fun uninstallApp(appId: String) {
        _playStoreApps.update { list ->
            list.map { app ->
                if (app.id == appId) {
                    app.copy(isInstalled = false, installProgress = 0f)
                } else {
                    app
                }
            }
        }
        _installedApps.update { list ->
            list.filter { it.id != appId }
        }
        if (_currentOpenAppId.value == appId) {
            _currentOpenAppId.value = null
        }
        addNotification("Uninstalled app: $appId")
    }

    // --- Retro Glass Calculator App ---

    fun calculatorCommand(command: String) {
        // Appends to calculator display
        // Simple evaluator
    }

    // --- My AIPad (Notes) App ---

    fun addNote(title: String, content: String) {
        val newNote = NoteItem(title = title, content = content)
        _notes.update { listOf(newNote) + it }
    }

    fun deleteNote(id: String) {
        _notes.update { list -> list.filter { it.id != id } }
    }

    fun updateNote(id: String, title: String, content: String) {
        _notes.update { list ->
            list.map { note ->
                if (note.id == id) {
                    note.copy(title = title, content = content, timestamp = System.currentTimeMillis())
                } else {
                    note
                }
            }
        }
    }

    // --- Phone Call Dialer App ---

    fun appendDialerDigit(digit: String) {
        if (_dialerNumber.value.length < 15) {
            _dialerNumber.value += digit
        }
    }

    fun backspaceDialer() {
        if (_dialerNumber.value.isNotEmpty()) {
            _dialerNumber.value = _dialerNumber.value.dropLast(1)
        }
    }

    fun clearDialer() {
        _dialerNumber.value = ""
    }

    fun initiateCall() {
        val target = _dialerNumber.value
        if (target.isBlank()) return

        val contactName = when (target) {
            "911" -> "Emergency Services 🚨"
            "000" -> "Gemini AI Core Support 🧠"
            "111" -> "Mama ❤️"
            "555" -> "Domino's Pizza 🍕"
            else -> "Simulated Contact ($target)"
        }

        _activeCallContact.value = contactName
        _activeCallStatus.value = "Calling..."

        viewModelScope.launch {
            delay(1500)
            _activeCallStatus.value = "Active Call"

            // Simulated voice prompt lines
            val transcriptMessage = when (target) {
                "911" -> "This is emergency service dispatch, please stay calm. This is an interactive virtual Android simulator. Are you building cool code?"
                "000" -> "Connecting to AI server base... Greetings user! Thank you for generating a perfect simulation environment. Ask me anything via-app!"
                "111" -> "Hey sweetie! So happy you called mama. Glad to see your Android app simulator works so beautifully! Be proud of your craft!"
                "555" -> "Thank you for dialing Dom's, today's special is a golden crust Pepperoni, how can I place your interactive order?"
                else -> "Line Connected. (This is a fun smart-ringback audio simulation inside your browser's workspace app!)."
            }
            delay(1000)
            _activeCallStatus.value = transcriptMessage
        }
    }

    fun endCall() {
        _activeCallContact.value = null
        _activeCallStatus.value = ""
        _dialerNumber.value = ""
    }

    // --- Browser App Simulation ---

    fun updateBrowserUrl(url: String) {
        _browserUrl.value = url
    }

    fun searchBrowser(query: String) {
        _browserSearchQuery.value = query
        _browserUrl.value = "search?q=${query.replace(" ", "+")}"
    }

    // --- Gemini AI Assistant Chat App ---

    fun sendAssistantMessage() {
        val msgText = _assistantInput.value.trim()
        if (msgText.isBlank()) return

        // 1. Add user message
        val userMsg = ChatMessage(text = msgText, isUser = true)
        _assistantChat.update { it + userMsg }
        _assistantInput.value = ""
        _isAssistantTyping.value = true

        viewModelScope.launch {
            val replyText = callGeminiApiRealOrMock(msgText)
            _assistantChat.update { it + ChatMessage(text = replyText, isUser = false) }
            _isAssistantTyping.value = false
        }
    }

    private suspend fun callGeminiApiRealOrMock(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Simulated Response with help instruction
            delay(1800)
            return@withContext "💡 **Simulated Intelligent Answer**:\n\nHello! I see you are testing this virtual phone. Since the real AI Studio key is currently in sandbox or not configured, I will simulate a quick response to your query:\n\n\"*$prompt*\"\n\n*To enable true Gemini AI power inside this simulated Android phone's assistant, simple navigate to the AI Studio 'Secrets' panel, set your API key as GEMINI_API_KEY, and rebuild the app!* 🚀"
        }

        try {
            val systemGuide = "You are Gemini, the built-in smart virtual phone assistant running inside an interactive Android Phone Simulator created by the user. Give short, delightful conversational responses (max 3 sentences), and feel free to congratulate the user on building this awesome simulator app."
            val request = GenerateContentRequest(
                contents = listOf(
                    Content(parts = listOf(Part(text = "System rules (Strictly remember): $systemGuide\n\nUser Question: $prompt")))
                )
            )
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "I received an empty text response. Let's try typing something else!"
        } catch (e: Exception) {
            Log.e("PhoneViewModel", "Gemini Call Failed", e)
            "Error querying AI core: ${e.localizedMessage}. Please verify your network connection or API Key sandbox."
        }
    }

    fun clearAssistantChat() {
        _assistantChat.value = listOf(ChatMessage(text = "Chat history cleared. How can I help you?", isUser = false))
    }

    fun setAssistantInput(text: String) {
        _assistantInput.value = text
    }

    // --- Neon Pong Game loop logic ---

    fun movePongPlayer(position: Float) {
        _pongPaddlePlayer.value = position.coerceIn(0.1f, 0.9f)
    }

    private fun startPongGame() {
        _pongPlayerScore.value = 0
        _pongAiScore.value = 0
        _pongBallX.value = 0.5f
        _pongBallY.value = 0.5f
        ballVx = 0.015f
        ballVy = 0.012f

        pongJob?.cancel()
        pongJob = viewModelScope.launch {
            while (true) {
                delay(30) // game tick ~33fps

                // Move ball
                val newX = _pongBallX.value + ballVx
                val newY = _pongBallY.value + ballVy

                _pongBallX.value = newX
                _pongBallY.value = newY

                // Vertical borders bounce (top/bottom)
                if (newY <= 0.03f) {
                    ballVy = -ballVy
                    _pongBallY.value = 0.03f
                } else if (newY >= 0.97f) {
                    ballVy = -ballVy
                    _pongBallY.value = 0.97f
                }

                // AI paddle moving toward ball Y
                val targetAi = _pongBallY.value
                val diff = targetAi - _pongPaddleAi.value
                val maxSpeed = 0.018f
                val move = diff.coerceIn(-maxSpeed, maxSpeed)
                _pongPaddleAi.value = (_pongPaddleAi.value + move).coerceIn(0.1f, 0.9f)

                // Paddle collision Check Left (Player paddle at X=0.08f)
                if (ballVx < 0 && newX <= 0.10f && newX >= 0.05f) {
                    val paddleY = _pongPaddlePlayer.value
                    if (newY >= paddleY - 0.15f && newY <= paddleY + 0.15f) {
                        ballVx = -ballVx * 1.05f // increase speed slightly
                        _pongBallX.value = 0.10f
                    }
                }

                // Paddle collision Check Right (AI paddle at X=0.92f)
                if (ballVx > 0 && newX >= 0.90f && newX <= 0.95f) {
                    val paddleY = _pongPaddleAi.value
                    if (newY >= paddleY - 0.15f && newY <= paddleY + 0.15f) {
                        ballVx = -ballVx * 1.05f
                        _pongBallX.value = 0.90f
                    }
                }

                // Score Check
                if (newX <= 0.0f) {
                    // AI Score
                    _pongAiScore.value += 1
                    resetBall()
                } else if (newX >= 1.0f) {
                    // Player Score
                    _pongPlayerScore.value += 1
                    resetBall()
                }
            }
        }
    }

    private fun resetBall() {
        _pongBallX.value = 0.5f
        _pongBallY.value = 0.5f
        ballVx = if (Math.random() > 0.5) 0.015f else -0.015f
        ballVy = if (Math.random() > 0.5) 0.012f else -0.012f
    }

    private fun stopPongGame() {
        pongJob?.cancel()
        pongJob = null
    }
}
