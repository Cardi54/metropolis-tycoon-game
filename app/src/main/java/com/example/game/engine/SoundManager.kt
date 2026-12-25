package com.example.game.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Pure procedural PCM sound synthesizer with warm layered electric-piano style ambient soundtrack,
 * combo-scaled tap chimes, purchase chords, and celebration fanfares (zero external licensing risk).
 */
class SoundManager {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile var soundEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true

    private var tapStreak = 0
    private var lastTapMs = 0L
    private val activeSfxTracks = AtomicInteger(0)
    private val maxConcurrentSfx = 5
    @Volatile private var currentMusicTrack: AudioTrack? = null

    fun playTap(comboLevel: Int = 1) {
        if (!soundEnabled) return
        val now = System.currentTimeMillis()
        tapStreak = if (now - lastTapMs < 550L) (tapStreak + 1).coerceAtMost(10) else 0
        lastTapMs = now
        val freq = (490.0 + comboLevel * 38.0) * Math.pow(1.055, tapStreak.toDouble())
        playToneAsync(freq, 0.09, 0.22, harmonic = 2.0)
    }

    fun playButton() {
        if (!soundEnabled) return
        playToneAsync(430.0, 0.042, 0.13)
    }

    fun playPurchase() {
        if (!soundEnabled) return
        playNotesAsync(listOf(523.25 to 0.075, 659.25 to 0.08, 783.99 to 0.14), 0.20)
    }

    fun playLevelUp() {
        if (!soundEnabled) return
        playNotesAsync(listOf(440.0 to 0.065, 554.37 to 0.065, 659.25 to 0.075, 880.0 to 0.22), 0.22)
    }

    fun playReward() {
        if (!soundEnabled) return
        playNotesAsync(listOf(587.33 to 0.07, 783.99 to 0.07, 987.77 to 0.08, 1174.66 to 0.22), 0.24)
    }

    fun playDistrictUnlock() {
        if (!soundEnabled) return
        playNotesAsync(
            listOf(392.0 to 0.09, 493.88 to 0.09, 587.33 to 0.09, 783.99 to 0.13, 987.77 to 0.28),
            0.25
        )
    }

    fun playError() {
        if (!soundEnabled) return
        playToneAsync(210.0, 0.08, 0.12)
    }

    fun updateMusicState(enabled: Boolean) {
        musicEnabled = enabled
        if (enabled && musicJob?.isActive != true) {
            startAmbientSoundtrack()
        } else if (!enabled) {
            musicJob?.cancel()
            musicJob = null
        }
    }

    fun release() {
        musicEnabled = false
        musicJob?.cancel()
        musicJob = null
        try {
            currentMusicTrack?.stop()
            currentMusicTrack?.release()
        } catch (_: Throwable) {
        } finally {
            currentMusicTrack = null
        }
    }

    private fun startAmbientSoundtrack() {
        // Warm optimistic metropolis chord progression: Fmaj9 -> G6 -> Em7 -> Am9
        val chords = listOf(
            doubleArrayOf(174.61, 220.00, 261.63, 329.63, 392.00),
            doubleArrayOf(196.00, 246.94, 293.66, 329.63, 392.00),
            doubleArrayOf(164.81, 196.00, 246.94, 293.66, 392.00),
            doubleArrayOf(110.00, 164.81, 196.00, 246.94, 329.63)
        )
        // Soft twinkling skyline arpeggio melody over each chord
        val melodies = listOf(
            doubleArrayOf(523.25, 659.25, 783.99, 659.25),
            doubleArrayOf(587.33, 659.25, 783.99, 587.33),
            doubleArrayOf(493.88, 587.33, 739.99, 587.33),
            doubleArrayOf(523.25, 587.33, 659.25, 493.88)
        )
        musicJob = scope.launch {
            var idx = 0
            while (isActive && musicEnabled) {
                val chord = chords[idx % chords.size]
                val melody = melodies[idx % melodies.size]
                val pcm = synthesizeBar(chord, melody, 2.8, 0.038)
                writePcm(pcm, isMusic = true)
                idx++
                delay(90)
            }
        }
    }

    private fun playToneAsync(freq: Double, durationSec: Double, volume: Double, harmonic: Double = 0.0) {
        if (activeSfxTracks.get() >= maxConcurrentSfx) return
        scope.launch {
            val count = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * (5.2 / durationSec)).coerceIn(0.0, 1.0) * (i.toDouble() / (sampleRate * 0.005)).coerceIn(0.0, 1.0)
                var sample = sin(2.0 * PI * freq * t)
                if (harmonic > 0.0) {
                    sample = sample * 0.70 + sin(2.0 * PI * freq * harmonic * t) * 0.30
                }
                pcm[i] = (sample * env * volume * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            writePcm(pcm)
        }
    }

    private fun playNotesAsync(notes: List<Pair<Double, Double>>, volume: Double) {
        if (activeSfxTracks.get() >= maxConcurrentSfx) return
        scope.launch {
            val totalSamples = notes.sumOf { (sampleRate * it.second).toInt() }
            val pcm = ShortArray(totalSamples)
            var offset = 0
            for ((freq, dur) in notes) {
                val count = (sampleRate * dur).toInt()
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * (3.5 / dur)).coerceIn(0.0, 1.0) * (i.toDouble() / (sampleRate * 0.008)).coerceIn(0.0, 1.0)
                    val s = sin(2.0 * PI * freq * t) * 0.72 + sin(2.0 * PI * freq * 2.0 * t) * 0.28
                    pcm[offset + i] = (s * env * volume * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                offset += count
            }
            writePcm(pcm)
        }
    }

    private fun synthesizeBar(chord: DoubleArray, melody: DoubleArray, durationSec: Double, volume: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(count)
        val noteLen = count / melody.size
        for (i in 0 until count) {
            val progress = i.toDouble() / count
            val padEnv = sin(PI * progress).coerceIn(0.0, 1.0)
            val t = i.toDouble() / sampleRate

            // Warm electric-piano style chord bed + soft octave bass
            var pad = 0.0
            for (f in chord) {
                pad += sin(2.0 * PI * f * t)
            }
            pad = (pad / chord.size) * padEnv * volume * 0.85

            // Delicate plucked city arpeggio note
            val noteIdx = (i / noteLen).coerceAtMost(melody.lastIndex)
            val localPos = (i - noteIdx * noteLen).toDouble() / sampleRate
            val mEnv = exp(-localPos * 3.8).coerceIn(0.0, 1.0) * (localPos / 0.015).coerceIn(0.0, 1.0)
            val mFreq = melody[noteIdx]
            val mel = (sin(2.0 * PI * mFreq * t) * 0.75 + sin(2.0 * PI * mFreq * 2.0 * t) * 0.25) * mEnv * volume * 0.65

            val value = (pad + mel).coerceIn(-1.0, 1.0)
            pcm[i] = (value * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return pcm
    }

    private fun writePcm(pcm: ShortArray, isMusic: Boolean = false) {
        if (!isMusic && activeSfxTracks.incrementAndGet() > maxConcurrentSfx) {
            activeSfxTracks.decrementAndGet()
            return
        }
        var track: AudioTrack? = null
        try {
            val byteLen = pcm.size * 2
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(
                            if (isMusic) AudioAttributes.CONTENT_TYPE_MUSIC
                            else AudioAttributes.CONTENT_TYPE_SONIFICATION
                        )
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteLen.coerceAtLeast(minBuf))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            if (isMusic) currentMusicTrack = track
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = ((pcm.size.toDouble() / sampleRate) * 1000.0).toLong() + 40L
            Thread.sleep(sleepMs)
        } catch (_: Throwable) {
            // Audio unavailable on headless/muted runtime or cancelled — fail silently
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
            if (isMusic && currentMusicTrack === track) {
                currentMusicTrack = null
            }
            if (!isMusic) {
                activeSfxTracks.decrementAndGet()
            }
        }
    }
}
