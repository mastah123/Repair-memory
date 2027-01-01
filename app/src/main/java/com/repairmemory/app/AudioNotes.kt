package com.repairmemory.app

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.compose.runtime.*
import java.io.File

/** Records and plays one voice note at a time. */
class AudioNotes(private val context: Context) {
    var recordingStep by mutableStateOf<Long?>(null)
        private set
    var playing by mutableStateOf<String?>(null)
        private set
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var output: File? = null

    @Suppress("DEPRECATION")
    fun record(stepId: Long, file: File): Boolean {
        stopPlaying()
        val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
        return try {
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setOutputFile(file.path)
            r.prepare()
            r.start()
            recorder = r
            output = file
            recordingStep = stepId
            true
        } catch (e: Exception) {
            r.release()
            file.delete()
            false
        }
    }

    /** Returns the step and file of a finished recording, or null if there is none. */
    fun stopRecording(): Pair<Long, String>? {
        val step = recordingStep ?: return null
        val file = output
        val ok = runCatching { recorder?.stop() }.isSuccess
        recorder?.release()
        recorder = null
        recordingStep = null
        if (!ok) file?.delete()
        return if (ok && file != null) step to file.name else null
    }

    fun play(file: File) {
        stopPlaying()
        val p = MediaPlayer()
        runCatching {
            p.setDataSource(file.path)
            p.prepare()
            p.setOnCompletionListener { stopPlaying() }
            p.start()
            player = p
            playing = file.name
        }.onFailure { p.release() }
    }

    fun stopPlaying() {
        player?.release()
        player = null
        playing = null
    }
}
