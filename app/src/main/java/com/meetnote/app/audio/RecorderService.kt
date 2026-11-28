package com.meetnote.app.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import androidx.core.app.NotificationCompat
import com.meetnote.app.MainActivity
import com.meetnote.app.R
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RecorderService : Service() {

    private val binder = LocalBinder()
    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)

    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    private var isPaused = false

    var currentMeetingId: String = ""
        private set

    var chunkManager: ChunkManager? = null
        private set

    var audioCleanupPipeline: AudioCleanupPipeline? = null
        private set

    var vadProcessor: VadProcessor? = null
        private set

    private var audioEncoder: AudioEncoder? = null

    private val _inputLevelFlow = MutableStateFlow(0f)
    val inputLevelFlow: StateFlow<Float> = _inputLevelFlow

    private val _recordingState = MutableStateFlow(State.IDLE)
    val recordingState: StateFlow<State> = _recordingState

    enum class State { IDLE, RECORDING, PAUSED, STOPPED }

    inner class LocalBinder : Binder() {
        fun getService(): RecorderService = this@RecorderService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        listenPhoneState()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startRecording()
            ACTION_PAUSE -> pauseRecording()
            ACTION_RESUME -> resumeRecording()
            ACTION_STOP -> stopRecording()
        }
        return START_STICKY
    }

    fun startRecording(): String {
        if (isRecording) return currentMeetingId

        currentMeetingId = UUID.randomUUID().toString()
        val audioFile = File(filesDir, "audio_$currentMeetingId.m4a")

        chunkManager = ChunkManager(this, currentMeetingId)
        audioCleanupPipeline = AudioCleanupPipeline()
        vadProcessor = VadProcessor(this)
        audioEncoder = AudioEncoder(audioFile).apply { start() }

        val sampleRate = 16000
        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val audioFormat = AudioFormat.ENCODING_PCM_16BIT
        val minBufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
        val bufferSize = (minBufferSize * 2).coerceAtLeast(4096)

        var source = MediaRecorder.AudioSource.VOICE_RECOGNITION
        try {
            audioRecord = AudioRecord(source, sampleRate, channelConfig, audioFormat, bufferSize)
            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                source = MediaRecorder.AudioSource.MIC
                audioRecord = AudioRecord(source, sampleRate, channelConfig, audioFormat, bufferSize)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            source = MediaRecorder.AudioSource.MIC
            audioRecord = AudioRecord(source, sampleRate, channelConfig, audioFormat, bufferSize)
        }

        audioRecord?.startRecording()
        isRecording = true
        isPaused = false
        _recordingState.value = State.RECORDING

        startForeground(NOTIFICATION_ID, createNotification("Recording meeting..."))

        serviceScope.launch {
            val pcmBuffer = ShortArray(1600) // 100ms chunks @ 16kHz
            while (isRecording) {
                if (!isPaused) {
                    val read = audioRecord?.read(pcmBuffer, 0, pcmBuffer.size) ?: 0
                    if (read > 0) {
                        val level = vadProcessor?.calculateRms(pcmBuffer) ?: 0f
                        _inputLevelFlow.value = level

                        // Save clean AAC audio
                        audioEncoder?.encodePcm(pcmBuffer)

                        // Clean audio copy for transcription
                        val cleanCopy = audioCleanupPipeline?.process(pcmBuffer) ?: pcmBuffer
                        chunkManager?.appendAudio(cleanCopy)
                    }
                } else {
                    kotlinx.coroutines.delay(100)
                }
            }
        }

        return currentMeetingId
    }

    fun pauseRecording() {
        if (isRecording && !isPaused) {
            isPaused = true
            _recordingState.value = State.PAUSED
            updateNotification("Recording paused")
        }
    }

    fun resumeRecording() {
        if (isRecording && isPaused) {
            isPaused = false
            _recordingState.value = State.RECORDING
            updateNotification("Recording meeting...")
        }
    }

    fun stopRecording() {
        if (!isRecording) return
        isRecording = false
        isPaused = false
        _recordingState.value = State.STOPPED

        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null

        audioEncoder?.stop()
        chunkManager?.flushRemaining()

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun listenPhoneState() {
        try {
            val telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            telephonyManager?.listen(object : PhoneStateListener() {
                override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                    when (state) {
                        TelephonyManager.CALL_STATE_RINGING, TelephonyManager.CALL_STATE_OFFHOOK -> {
                            pauseRecording()
                        }
                        TelephonyManager.CALL_STATE_IDLE -> {
                            if (isRecording && isPaused) {
                                resumeRecording()
                            }
                        }
                    }
                }
            }, PhoneStateListener.LISTEN_CALL_STATE)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "MeetNote Recording Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun createNotification(content: String): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val pauseIntent = Intent(this, RecorderService::class.java).apply { action = ACTION_PAUSE }
        val pausePendingIntent = PendingIntent.getService(this, 1, pauseIntent, PendingIntent.FLAG_IMMUTABLE)

        val stopIntent = Intent(this, RecorderService::class.java).apply { action = ACTION_STOP }
        val stopPendingIntent = PendingIntent.getService(this, 2, stopIntent, PendingIntent.FLAG_IMMUTABLE)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("MeetNote")
            .setContentText(content)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(pendingIntent)
            .addAction(android.R.drawable.ic_media_pause, "Pause", pausePendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopPendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(content: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID, createNotification(content))
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
        audioCleanupPipeline?.release()
        vadProcessor?.release()
    }

    companion object {
        const val CHANNEL_ID = "meetnote_recording_channel"
        const val NOTIFICATION_ID = 1001

        const val ACTION_START = "com.meetnote.app.ACTION_START"
        const val ACTION_PAUSE = "com.meetnote.app.ACTION_PAUSE"
        const val ACTION_RESUME = "com.meetnote.app.ACTION_RESUME"
        const val ACTION_STOP = "com.meetnote.app.ACTION_STOP"
    }
}
