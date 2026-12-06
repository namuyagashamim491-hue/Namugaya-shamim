package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

data class PlaybackState(
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val positionSeconds: Int = 0,
    val durationSeconds: Int = 36,
    val isShuffleEnabled: Boolean = false,
    val isRepeatEnabled: Boolean = false,
    val amplitudeBars: List<Float> = List(16) { 0.14f }
)

class WonderAudioEngine(
    private val onTrackFinished: () -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private var audioJob: Job? = null
    private var audioTrack: AudioTrack? = null

    @Volatile
    private var currentSamplePosition: Long = 0L

    private val sampleRate = 22050

    fun playTrack(track: Track) {
        stopAudioLoop()
        currentSamplePosition = 0L
        _playbackState.value = _playbackState.value.copy(
            currentTrack = track,
            isPlaying = true,
            positionSeconds = 0,
            durationSeconds = track.previewDurationSeconds
        )
        startAudioLoop(track)
    }

    fun togglePlayPause() {
        val state = _playbackState.value
        val track = state.currentTrack ?: return
        if (state.isPlaying) {
            stopAudioLoop()
            _playbackState.value = state.copy(
                isPlaying = false,
                amplitudeBars = List(16) { 0.12f }
            )
        } else {
            _playbackState.value = state.copy(isPlaying = true)
            startAudioLoop(track)
        }
    }

    fun seekTo(seconds: Int) {
        val state = _playbackState.value
        val clamped = seconds.coerceIn(0, state.durationSeconds)
        currentSamplePosition = clamped.toLong() * sampleRate
        _playbackState.value = state.copy(positionSeconds = clamped)
    }

    fun setShuffle(enabled: Boolean) {
        _playbackState.value = _playbackState.value.copy(isShuffleEnabled = enabled)
    }

    fun setRepeat(enabled: Boolean) {
        _playbackState.value = _playbackState.value.copy(isRepeatEnabled = enabled)
    }

    fun stop() {
        stopAudioLoop()
        currentSamplePosition = 0L
        _playbackState.value = _playbackState.value.copy(
            isPlaying = false,
            positionSeconds = 0,
            amplitudeBars = List(16) { 0.12f }
        )
    }

    fun release() {
        stopAudioLoop()
        scope.cancel()
    }

    private fun stopAudioLoop() {
        audioJob?.cancel()
        audioJob = null
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        } catch (_: Throwable) {
        }
        audioTrack = null
    }

    private fun startAudioLoop(track: Track) {
        audioJob = scope.launch {
            val minBuffer = try {
                AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(2048)
            } catch (_: Throwable) {
                2048
            }

            val createdTrack = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuffer * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                    .also { it.play() }
            } catch (_: Throwable) {
                null
            }
            audioTrack = createdTrack

            val chunkSamples = 1102 // ~50ms chunks for responsive visualization & position
            val buffer = ShortArray(chunkSamples)
            val totalSamples = track.previewDurationSeconds.toLong() * sampleRate
            val profile = track.musicalProfile
            val stepDurationSec = 60.0 / track.bpm / 2.0 // Eighth-note groove
            val rng = Random(track.id.hashCode())

            while (isActive && _playbackState.value.isPlaying) {
                if (currentSamplePosition >= totalSamples) {
                    if (_playbackState.value.isRepeatEnabled) {
                        currentSamplePosition = 0L
                    } else {
                        _playbackState.value = _playbackState.value.copy(
                            isPlaying = false,
                            positionSeconds = track.previewDurationSeconds,
                            amplitudeBars = List(16) { 0.12f }
                        )
                        onTrackFinished()
                        break
                    }
                }

                var energySum = 0.0
                for (i in 0 until chunkSamples) {
                    val sampleIdx = currentSamplePosition + i
                    val t = sampleIdx.toDouble() / sampleRate
                    val stepFloat = t / stepDurationSec
                    val stepIndex = stepFloat.toInt()
                    val stepPhase = stepFloat - stepIndex

                    val patternVal = profile.patternSteps[stepIndex % profile.patternSteps.size]
                    val semitone = profile.scaleSemitones[patternVal % profile.scaleSemitones.size]
                    val noteFreq = profile.rootFreqHz * 2.0.pow(semitone / 12.0)

                    // Warm Kalimba / Adungu pluck envelope
                    val pluckEnv = exp(-stepPhase * 5.2)
                    val melody = (sin(2.0 * PI * noteFreq * t) +
                        profile.shimmerAmount * 0.45 * sin(2.0 * PI * (noteFreq * 2.0) * t) +
                        0.15 * sin(2.0 * PI * (noteFreq * 3.0) * t)) * pluckEnv * 0.48

                    // Afro-beat log drum / kick on downbeats (steps 0, 3, 6)
                    val groovePos = stepIndex % 8
                    val hasKick = groovePos == 0 || groovePos == 3 || groovePos == 6
                    val kickEnv = if (hasKick) exp(-stepPhase * 11.0) else 0.0
                    val kickFreq = 58.0 + 75.0 * exp(-stepPhase * 18.0)
                    val kick = sin(2.0 * PI * kickFreq * stepPhase * stepDurationSec) * kickEnv * profile.bassWeight

                    // Warm bass pad supporting the root progression
                    val barShift = if ((stepIndex / 16) % 2 == 1) -5 else 0
                    val bassFreq = (profile.rootFreqHz / 2.0) * 2.0.pow(barShift / 12.0)
                    val bass = sin(2.0 * PI * bassFreq * t) * 0.22 * (0.65 + 0.35 * sin(PI * stepPhase))

                    // Soft shaker texture on offbeats
                    val shaker = if (stepIndex % 2 == 1) {
                        (rng.nextDouble() * 2.0 - 1.0) * exp(-stepPhase * 16.0) * 0.06
                    } else 0.0

                    val mixed = (melody + kick + bass + shaker).coerceIn(-0.95, 0.95)
                    energySum += mixed * mixed
                    buffer[i] = (mixed * Short.MAX_VALUE * 0.78).toInt().toShort()
                }

                currentSamplePosition += chunkSamples
                val rms = kotlin.math.sqrt(energySum / chunkSamples).toFloat().coerceIn(0f, 1f)
                val posSec = (currentSamplePosition / sampleRate).toInt().coerceIn(0, track.previewDurationSeconds)

                val bars = List(16) { idx ->
                    val waveOffset = sin((currentSamplePosition.toDouble() / 1800.0) + idx * 0.55).toFloat()
                    (0.16f + rms * 1.35f * (0.6f + 0.4f * waveOffset)).coerceIn(0.12f, 1f)
                }

                _playbackState.value = _playbackState.value.copy(
                    positionSeconds = posSec,
                    amplitudeBars = bars
                )

                if (createdTrack != null) {
                    try {
                        createdTrack.write(buffer, 0, chunkSamples)
                    } catch (_: Throwable) {
                        delay(50)
                    }
                } else {
                    delay(50)
                }
            }
        }
    }
}
