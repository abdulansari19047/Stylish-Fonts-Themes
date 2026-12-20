package com.stylishfonts.themes

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.util.Log
import java.util.Random
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.ThreadFactory
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Single source of truth for keyboard typing sounds, shared by the real
 * keyboard (KeyboardService) and the DIY Sounds tab preview
 * (DiyActivity), so tapping a sound option in the app plays exactly the
 * sound that option will make while typing.
 *
 * v18: every named sound is synthesized as PCM (44.1 kHz mono) instead
 * of ToneGenerator beeps, which all sounded like phone keypad tones.
 * Each of the 33 synthesized sounds in DiyPrefs.sounds is built from
 * the ingredients its name implies — pitch glides (Pop, Bubble, Laser),
 * harmonic/inharmonic partials with exponential decay (Piano, Bell,
 * Marimba), Karplus-Strong plucked strings (Guitar, Harp), FM metallic
 * pings (Chime, Coins, Magic, Sparkle), filtered noise bursts (Camera,
 * Clock, Typewriter, Drum), formant-filtered "voice" contours for the
 * animals (Cat, Dog, Duck, Frog), and gated square waves for the
 * chiptune family (Robot, Retro, Arcade). Generated PCM is cached per
 * sound name, so synthesis runs once per sound per process.
 *
 * Playback uses one short MODE_STATIC AudioTrack per key press, so
 * fast typing overlaps naturally instead of cutting the previous note.
 * A small pool caps simultaneous tracks and releases each track when
 * its end marker fires (with a delayed-release safety net).
 *
 * Threading (typing smoothness): play() itself only validates the
 * request and enqueues it — synthesis, AudioTrack creation, the PCM
 * write and play() all run on a dedicated background audio thread, so
 * a key press never blocks the UI thread, not even the first press of
 * a sound that still has to be synthesized. On the first synthesized
 * sound, a second low-priority thread also pre-computes every other
 * sound into the cache (paced with small sleeps), so by the time the
 * user previews or types with any option its PCM is already ready and
 * playback is just a cached-array write. Synthesis therefore happens
 * at most once per sound per process, always off the UI thread.
 */
object KeyboardSounds {

    private const val SAMPLE_RATE = 44100
    private const val MAX_ACTIVE_TRACKS = 12

    /** Only delivers the end-marker callback (AudioTrack requires a
     *  Looper for it and the audio thread has none); the callback
     *  itself just enqueues the release back to the audio thread. */
    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

    /** All synthesis-on-miss, track build/write/play and track
     *  release run here, never on the caller's (UI) thread. */
    private val audioExecutor = Executors.newSingleThreadScheduledExecutor(
        daemonThreadFactory("KeyboardSounds-audio", Thread.NORM_PRIORITY + 2)
    )

    /** Low-priority cache pre-computation, paced so it never
     *  competes with typing. */
    private val synthExecutor = Executors.newSingleThreadExecutor(
        daemonThreadFactory("KeyboardSounds-synth", Thread.NORM_PRIORITY - 2)
    )

    private val prewarmStarted = AtomicBoolean(false)

    private val pcmCache = ConcurrentHashMap<String, ShortArray>()

    private val poolLock = Any()
    private val activeTracks = ArrayList<AudioTrack>()

    /**
     * Plays [sound] (one of DiyPrefs.sounds names) at [volume] 0..100.
     * "None" is silent; "Click" is the system keypress effect; the rest
     * are synthesized PCM. Unknown names fall back to "Pop". Never throws.
     */
    fun play(context: Context, sound: String, volume: Int) {
        try {
            val vol = volume.coerceIn(0, 100)
            if (sound == "None" || vol == 0) return
            // "Click" is synthesized below too: the system keypress
            // effect is silent when touch sounds are off in Settings.
            // Everything heavier than this enqueue — synthesis on a
            // cache miss, AudioTrack build, PCM write, play — runs on
            // the background audio thread. The UI thread returns here.
            audioExecutor.execute { playSynthesized(sound, vol) }
            prewarmCache()
        } catch (e: Exception) {
            // Sound is optional; never let it break typing.
        }
    }

    /** Runs only on the audio thread. */
    private fun playSynthesized(sound: String, vol: Int) {
        var track: AudioTrack? = null
        try {

            val pcm = cachedPcm(sound)
            val built = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        // USAGE_MEDIA matches the old STREAM_MUSIC
                        // ToneGenerator routing, so the media volume
                        // slider governs typing sounds as before.
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                // Buffer must be at least the device minimum; short
                // sounds (160 ms) are smaller than that on some
                // phones, and build() then throws — previously
                // swallowed, so preview/typing were completely silent.
                .setBufferSizeInBytes(
                    maxOf(
                        pcm.size * 2,
                        AudioTrack.getMinBufferSize(
                            SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO,
                            AudioFormat.ENCODING_PCM_16BIT
                        ).coerceAtLeast(4096)
                    )
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track = built
            if (built.state != AudioTrack.STATE_INITIALIZED) {
                built.release()
                track = null
                return
            }
            if (built.write(pcm, 0, pcm.size) != pcm.size) {
                built.release()
                track = null
                return
            }
            // Slight perceptual taper so low volume settings are
            // genuinely quiet while 100 stays full scale.
            built.setVolume((vol / 100.0).pow(1.25).toFloat())

            val evicted = ArrayList<AudioTrack>()
            synchronized(poolLock) {
                activeTracks.add(built)
                while (activeTracks.size > MAX_ACTIVE_TRACKS) {
                    evicted.add(activeTracks.removeAt(0))
                }
            }
            for (old in evicted) releaseQuietly(old)

            built.setNotificationMarkerPosition(pcm.size)
            built.setPlaybackPositionUpdateListener(
                object : AudioTrack.OnPlaybackPositionUpdateListener {
                    override fun onMarkerReached(t: AudioTrack) {
                        // Hop back to the audio thread so all track
                        // pool access stays on one thread.
                        audioExecutor.execute { releaseTrack(t) }
                    }

                    override fun onPeriodicNotification(t: AudioTrack) {
                        // Not used; only the end marker is set.
                    }
                },
                mainHandler
            )
            built.play()
            // Safety net: release even if the marker never fires.
            val durationMs = pcm.size * 1000L / SAMPLE_RATE
            audioExecutor.schedule(
                { releaseTrack(built) }, durationMs + 400L, TimeUnit.MILLISECONDS
            )
        } catch (e: Exception) {
            // Never silent-fail: log it and fall back to a plain
            // streaming track so the user still hears the sound.
            Log.w("KeyboardSounds", "static playback failed for $sound", e)
            val t = track
            if (t != null) releaseTrack(t)
            playStreamFallback(sound, vol)
        }
    }

    /** Last-resort MODE_STREAM playback (runs on the audio thread). */
    private fun playStreamFallback(sound: String, vol: Int) {
        var track: AudioTrack? = null
        try {
            val pcm = cachedPcm(sound)
            val minBuffer = AudioTrack.getMinBufferSize(
                SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)
            val built = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuffer)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
            track = built
            built.setVolume((vol / 100.0).pow(1.25).toFloat().coerceAtLeast(0.3f))
            built.play()
            built.write(pcm, 0, pcm.size)
            val durationMs = pcm.size * 1000L / SAMPLE_RATE
            audioExecutor.schedule(
                { releaseQuietly(built) }, durationMs + 400L,
                TimeUnit.MILLISECONDS
            )
        } catch (e: Exception) {
            Log.w("KeyboardSounds", "stream fallback failed for $sound", e)
            track?.let { releaseQuietly(it) }
        }
    }

    /** Stops and releases every sounding track. The PCM cache is kept
     *  (about 1 MB for all 35 sounds) so reopening the keyboard does
     *  not re-synthesize. Never throws. */
    fun release() {
        try {
            // Enqueued behind any already-queued plays, so ordering
            // with play() is preserved and the caller never blocks.
            // The executors are process-lifetime daemons and are not
            // shut down, so the keyboard can reopen and play again.
            audioExecutor.execute {
                val toRelease: List<AudioTrack>
                synchronized(poolLock) {
                    toRelease = ArrayList(activeTracks)
                    activeTracks.clear()
                }
                for (t in toRelease) releaseQuietly(t)
            }
        } catch (e: Exception) {
            // Already released.
        }
    }

    /**
     * Once per process, pre-compute every synthesized sound into the
     * cache on the low-priority synth thread, paced with small sleeps
     * so it never competes with typing. The sound that triggered this
     * is already queued on the audio thread and is generated there
     * first if needed; computeIfAbsent deduplicates the overlap.
     */
    private fun prewarmCache() {
        if (!prewarmStarted.compareAndSet(false, true)) return
        synthExecutor.execute {
            for ((name, _) in DiyPrefs.sounds) {
                if (name == "None") continue
                try {
                    cachedPcm(name)
                } catch (e: Exception) {
                    // A failed pre-computation just means that sound
                    // is synthesized on first use instead.
                }
                try {
                    Thread.sleep(10L)
                } catch (e: InterruptedException) {
                    return@execute
                }
            }
        }
    }

    private fun daemonThreadFactory(name: String, priority: Int): ThreadFactory =
        ThreadFactory { runnable ->
            Thread(runnable, name).apply {
                isDaemon = true
                this.priority = priority
            }
        }

    private fun releaseTrack(track: AudioTrack) {
        val wasActive = synchronized(poolLock) { activeTracks.remove(track) }
        if (wasActive) releaseQuietly(track)
    }

    private fun releaseQuietly(track: AudioTrack) {
        try {
            track.stop()
        } catch (e: Exception) {
            // Not playing; release below still applies.
        }
        try {
            track.release()
        } catch (e: Exception) {
            // Already released.
        }
    }

    private fun cachedPcm(sound: String): ShortArray =
        // computeIfAbsent synthesizes at most once per sound even if
        // the audio and synth threads race, and does not hold a
        // global lock while generating, so pre-warming one sound
        // cannot stall playback of another.
        pcmCache.computeIfAbsent(sound) { generate(it) }

    // ------------------------------------------------------------ recipes

    private fun generate(sound: String): ShortArray = when (sound) {

        // Standard key click: short filtered snap + body tick.
        "Click" -> mixOf(90, 0.85) {
            noise(0, 14, amp = 0.8, filter = Filter.HIGH_PASS, cutoffHz = 2800.0, tauMs = 4.0)
            tone(0, 55, 1450.0, 900.0, amp = 0.55, attackMs = 1.0, tauMs = 16.0, releaseMs = 12.0)
        }

        // Balloon pop: fast downward sine chirp + tiny click.
        "Pop" -> mixOf(160, 0.90) {
            tone(0, 120, 620.0, 150.0, amp = 0.9, attackMs = 2.0, tauMs = 28.0, releaseMs = 20.0)
            noise(0, 18, amp = 0.25, filter = Filter.HIGH_PASS, cutoffHz = 2500.0, tauMs = 6.0)
        }

        // Rising bloop (a bubble's pitch climbs as it shrinks), then a
        // second smaller one. Opposite glide direction from Pop/Water.
        "Bubble" -> mixOf(340, 0.60) {
            tone(0, 190, 320.0, 980.0, freqMid = 620.0, amp = 0.8, attackMs = 55.0, releaseMs = 40.0)
            tone(155, 150, 480.0, 1250.0, amp = 0.45, attackMs = 40.0, releaseMs = 35.0)
        }

        // Droplet "plip": descending chirp over a soft splash, twice.
        "Water" -> mixOf(420, 0.88) {
            noise(0, 90, amp = 0.5, filter = Filter.LOW_PASS, cutoffHz = 900.0, attackMs = 5.0, tauMs = 35.0)
            tone(10, 170, 1350.0, 520.0, amp = 0.75, attackMs = 4.0, tauMs = 55.0, releaseMs = 30.0)
            tone(195, 150, 1650.0, 700.0, amp = 0.5, attackMs = 4.0, tauMs = 45.0, releaseMs = 30.0)
        }

        // Piano note (E5): decaying harmonic stack + hammer tick.
        "Piano" -> mixOf(520, 0.90) {
            tone(
                0, 500, 659.25, amp = 0.85, attackMs = 2.0, tauMs = 170.0, releaseMs = 60.0,
                harmonics = doubleArrayOf(1.0, 0.55, 0.28, 0.14, 0.06)
            )
            noise(0, 12, amp = 0.12, filter = Filter.BAND_PASS, cutoffHz = 3000.0, tauMs = 4.0)
        }

        // Two plucked strings (G3 + B3) strummed 35 ms apart.
        "Guitar" -> mixOf(560, 0.90) {
            pluck(0, 540, 196.0, amp = 0.9, damping = 0.986, brightness = 0.45)
            pluck(35, 500, 246.94, amp = 0.55, damping = 0.987, brightness = 0.45)
        }

        // Soft high plucks arpeggiated C-E-G-C, long ring.
        "Harp" -> mixOf(680, 0.85) {
            pluck(0, 500, 523.25, amp = 0.55, damping = 0.994, brightness = 0.25)
            pluck(60, 460, 659.25, amp = 0.55, damping = 0.994, brightness = 0.25)
            pluck(120, 420, 783.99, amp = 0.55, damping = 0.994, brightness = 0.25)
            pluck(180, 460, 1046.5, amp = 0.5, damping = 0.993, brightness = 0.25)
        }

        // Wooden bar: fundamental + the marimba's 3.92x mode, mellow.
        "Marimba" -> mixOf(340, 0.90) {
            tone(
                0, 320, 392.0, amp = 0.9, attackMs = 2.0, tauMs = 85.0, releaseMs = 40.0,
                partials = arrayOf(1.0 to 1.0, 3.92 to 0.35, 9.24 to 0.08)
            )
            noise(0, 15, amp = 0.18, filter = Filter.LOW_PASS, cutoffHz = 1800.0, tauMs = 5.0)
        }

        // Same bar idea an octave-plus higher, brighter and shorter.
        "Xylophone" -> mixOf(260, 0.88) {
            tone(
                0, 240, 1046.5, amp = 0.85, attackMs = 1.0, tauMs = 42.0, releaseMs = 30.0,
                partials = arrayOf(1.0 to 1.0, 3.0 to 0.5, 6.1 to 0.22, 10.5 to 0.06)
            )
            noise(0, 10, amp = 0.15, filter = Filter.HIGH_PASS, cutoffHz = 4000.0, tauMs = 3.0)
        }

        // Near-pure sine, slow breath attack, gentle vibrato, air noise.
        "Flute" -> mixOf(480, 0.58) {
            tone(
                0, 460, 880.0, amp = 0.75, attackMs = 55.0, releaseMs = 90.0,
                harmonics = doubleArrayOf(1.0, 0.18, 0.05),
                vibratoHz = 5.2, vibratoDepth = 0.006
            )
            noise(0, 460, amp = 0.10, filter = Filter.BAND_PASS, cutoffHz = 1400.0, attackMs = 60.0, releaseMs = 90.0)
        }

        // Bowed string: rich harmonics, slow attack, wide vibrato.
        "Violin" -> mixOf(560, 0.72) {
            tone(
                0, 540, 440.0, amp = 0.8, attackMs = 80.0, releaseMs = 110.0,
                harmonics = doubleArrayOf(1.0, 0.65, 0.45, 0.3, 0.18, 0.1),
                vibratoHz = 5.8, vibratoDepth = 0.012
            )
            noise(0, 540, amp = 0.05, filter = Filter.LOW_PASS, cutoffHz = 2500.0, attackMs = 80.0, releaseMs = 110.0)
        }

        // Brass: brightest harmonic stack, firm attack, no vibrato.
        "Trumpet" -> mixOf(440, 0.72) {
            tone(
                0, 420, 466.16, amp = 0.85, attackMs = 28.0, releaseMs = 70.0,
                harmonics = doubleArrayOf(1.0, 0.8, 0.6, 0.42, 0.28, 0.16, 0.08)
            )
            noise(0, 420, amp = 0.04, filter = Filter.BAND_PASS, cutoffHz = 1800.0, attackMs = 30.0, releaseMs = 70.0)
        }

        // Church bell: inharmonic partials, high ones die first,
        // long ring. Base 880 Hz.
        "Bell" -> mixOf(700, 0.88) {
            val partials = arrayOf(
                Triple(0.5, 0.55, 380.0), Triple(1.0, 1.0, 300.0),
                Triple(1.183, 0.6, 220.0), Triple(1.506, 0.45, 170.0),
                Triple(2.0, 0.5, 140.0), Triple(2.662, 0.3, 90.0),
                Triple(3.361, 0.18, 60.0), Triple(4.07, 0.1, 40.0)
            )
            for ((ratio, amp, tau) in partials) {
                tone(0, 680, 880.0 * ratio, amp = 0.5 * amp, attackMs = 2.0, tauMs = tau, releaseMs = 80.0)
            }
        }

        // Wind chime: two high FM glass pings, second one delayed.
        "Chime" -> mixOf(560, 0.85) {
            tone(0, 520, 1567.98, amp = 0.7, attackMs = 2.0, tauMs = 190.0, releaseMs = 60.0, fmRatio = 3.01, fmIndex = 2.2)
            tone(85, 430, 2093.0, amp = 0.45, attackMs = 2.0, tauMs = 150.0, releaseMs = 60.0, fmRatio = 2.99, fmIndex = 1.8)
        }

        // Jingle of four short metallic FM pings at coin pitches.
        "Coins" -> mixOf(420, 0.85) {
            tone(0, 260, 2349.3, amp = 0.6, attackMs = 1.0, tauMs = 90.0, releaseMs = 40.0, fmRatio = 3.53, fmIndex = 1.6)
            tone(70, 240, 3135.96, amp = 0.55, attackMs = 1.0, tauMs = 80.0, releaseMs = 40.0, fmRatio = 3.53, fmIndex = 1.6)
            tone(145, 240, 2637.02, amp = 0.5, attackMs = 1.0, tauMs = 110.0, releaseMs = 40.0, fmRatio = 3.53, fmIndex = 1.6)
            tone(215, 190, 3520.0, amp = 0.35, attackMs = 1.0, tauMs = 70.0, releaseMs = 40.0, fmRatio = 3.53, fmIndex = 1.6)
            noise(0, 30, amp = 0.08, filter = Filter.HIGH_PASS, cutoffHz = 6000.0, tauMs = 8.0)
        }

        // Rising C-major arpeggio with an upward shimmer sweep.
        "Magic" -> mixOf(560, 0.85) {
            val notes = doubleArrayOf(1046.5, 1318.5, 1568.0, 2093.0)
            for (i in notes.indices) {
                tone(i * 55, 380, notes[i], amp = 0.5, attackMs = 3.0, tauMs = 160.0, releaseMs = 60.0, fmRatio = 2.0, fmIndex = 1.2)
            }
            tone(0, 300, 600.0, 2400.0, amp = 0.16, attackMs = 40.0, releaseMs = 80.0)
            noise(0, 320, amp = 0.05, filter = Filter.HIGH_PASS, cutoffHz = 7000.0, attackMs = 80.0, releaseMs = 100.0)
        }

        // Ultra-high tiny pings, no melody — pure glitter.
        "Sparkle" -> mixOf(380, 0.80) {
            val pings = doubleArrayOf(3196.0, 4276.0, 3729.0, 4978.0, 4435.0)
            val starts = intArrayOf(0, 45, 95, 150, 205)
            for (i in pings.indices) {
                tone(starts[i], 150, pings[i], amp = 0.45, attackMs = 1.0, tauMs = 38.0, releaseMs = 30.0, fmRatio = 2.4, fmIndex = 1.0)
            }
            noise(0, 320, amp = 0.06, filter = Filter.HIGH_PASS, cutoffHz = 8000.0, attackMs = 30.0, tauMs = 120.0, releaseMs = 60.0)
        }

        // Classic pew: saw-ish tone diving 1900 -> 180 Hz with wobble.
        "Laser" -> mixOf(300, 0.60) {
            tone(
                0, 260, 1900.0, 180.0, amp = 0.8, attackMs = 3.0, releaseMs = 45.0,
                harmonics = doubleArrayOf(1.0, 0.4, 0.15),
                vibratoHz = 30.0, vibratoDepth = 0.02
            )
        }

        // Stepped square-wave blips with ring-mod buzz.
        "Robot" -> mixOf(360, 0.60) {
            val steps = doubleArrayOf(196.0, 294.0, 220.0, 392.0)
            for (i in steps.indices) {
                tone(
                    i * 70, 75, steps[i], amp = 0.65, wave = Wave.SQUARE,
                    attackMs = 2.0, releaseMs = 12.0, amHz = 28.0, amDepth = 0.35
                )
            }
            noise(0, 300, amp = 0.05, filter = Filter.BAND_PASS, cutoffHz = 1200.0, attackMs = 5.0, releaseMs = 40.0)
        }

        // Chiptune arpeggio: gated square notes climbing C-E-G-C.
        "Retro" -> mixOf(400, 0.70) {
            val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.5)
            for (i in notes.indices) {
                val dur = if (i == notes.lastIndex) 170 else 80
                tone(i * 70, dur, notes[i], amp = 0.55, wave = Wave.SQUARE, attackMs = 1.0, releaseMs = 10.0)
            }
        }

        // Arcade jump: rapid stepped square climb + landing ping.
        "Arcade" -> mixOf(440, 0.72) {
            for (i in 0 until 12) {
                tone(i * 22, 30, 320.0 * 1.12.pow(i), amp = 0.5, wave = Wave.SQUARE, attackMs = 1.0, releaseMs = 6.0)
            }
            tone(275, 150, 1568.0, amp = 0.5, attackMs = 2.0, tauMs = 90.0, releaseMs = 40.0)
        }

        // Two FM chirps sweeping up-down, then a rising third.
        "Bird" -> mixOf(420, 0.60) {
            tone(0, 90, 2400.0, 2600.0, freqMid = 3700.0, amp = 0.65, attackMs = 8.0, releaseMs = 25.0, harmonics = doubleArrayOf(1.0, 0.12))
            tone(120, 90, 2700.0, 2900.0, freqMid = 4100.0, amp = 0.65, attackMs = 8.0, releaseMs = 25.0, harmonics = doubleArrayOf(1.0, 0.12))
            tone(240, 120, 2300.0, 3800.0, freqMid = 3500.0, amp = 0.6, attackMs = 8.0, releaseMs = 30.0, harmonics = doubleArrayOf(1.0, 0.12))
        }

        // Human whistle: breathy sine arc with vibrato, lower and
        // slower than Bird.
        "Whistle" -> mixOf(520, 0.55) {
            tone(
                0, 480, 1500.0, 1650.0, freqMid = 2050.0, amp = 0.7,
                attackMs = 45.0, releaseMs = 80.0,
                harmonics = doubleArrayOf(1.0, 0.06),
                vibratoHz = 6.0, vibratoDepth = 0.008
            )
            noise(0, 480, amp = 0.07, filter = Filter.BAND_PASS, cutoffHz = 1900.0, attackMs = 50.0, releaseMs = 80.0)
        }

        // Meow: pitch arcs up then falls through vowel formants.
        "Cat" -> mixOf(500, 0.70) {
            voice(
                0, 460, 620.0, 920.0, 470.0,
                formants = doubleArrayOf(760.0, 1250.0, 2600.0),
                amp = 0.85, attackMs = 60.0, releaseMs = 90.0
            )
            noise(0, 460, amp = 0.04, filter = Filter.LOW_PASS, cutoffHz = 1200.0, attackMs = 60.0, releaseMs = 90.0)
        }

        // Two short harsh barks: falling formant voice + noise burst.
        "Dog" -> mixOf(440, 0.90) {
            voice(
                0, 150, 420.0, 380.0, 240.0,
                formants = doubleArrayOf(520.0, 1050.0, 1600.0),
                amp = 0.9, attackMs = 8.0, tauMs = 55.0, releaseMs = 30.0
            )
            noise(0, 90, amp = 0.35, filter = Filter.LOW_PASS, cutoffHz = 1100.0, attackMs = 3.0, tauMs = 30.0)
            voice(
                200, 150, 400.0, 360.0, 230.0,
                formants = doubleArrayOf(520.0, 1050.0, 1600.0),
                amp = 0.75, attackMs = 8.0, tauMs = 55.0, releaseMs = 30.0
            )
            noise(200, 90, amp = 0.3, filter = Filter.LOW_PASS, cutoffHz = 1100.0, attackMs = 3.0, tauMs = 30.0)
        }

        // Nasal quacks: flat pitch, high formants, pulsing amplitude.
        "Duck" -> mixOf(460, 0.88) {
            voice(
                0, 190, 300.0, 320.0, 250.0,
                formants = doubleArrayOf(850.0, 1450.0, 2400.0),
                amp = 0.85, attackMs = 10.0, releaseMs = 50.0,
                amHz = 22.0, amDepth = 0.45
            )
            voice(
                225, 175, 290.0, 310.0, 240.0,
                formants = doubleArrayOf(850.0, 1450.0, 2400.0),
                amp = 0.7, attackMs = 10.0, releaseMs = 50.0,
                amHz = 22.0, amDepth = 0.45
            )
        }

        // Croak: very low pulsed voice over a sub sine.
        "Frog" -> mixOf(420, 0.90) {
            voice(
                0, 380, 150.0, 135.0, 95.0,
                formants = doubleArrayOf(420.0, 900.0, 1500.0),
                amp = 0.9, attackMs = 15.0, releaseMs = 70.0,
                amHz = 17.0, amDepth = 0.65
            )
            tone(0, 380, 75.0, amp = 0.3, attackMs = 15.0, releaseMs = 70.0)
        }

        // Shutter: two mechanical clicks with body thocks.
        "Camera" -> mixOf(220, 0.88) {
            noise(0, 16, amp = 0.8, filter = Filter.HIGH_PASS, cutoffHz = 3000.0, tauMs = 5.0)
            tone(0, 60, 190.0, 90.0, amp = 0.5, attackMs = 2.0, tauMs = 22.0, releaseMs = 15.0)
            noise(75, 22, amp = 0.9, filter = Filter.BAND_PASS, cutoffHz = 2600.0, tauMs = 7.0)
            tone(75, 80, 160.0, 80.0, amp = 0.45, attackMs = 2.0, tauMs = 30.0, releaseMs = 20.0)
        }

        // Tick-tock: two dry ticks, second one lower.
        "Clock" -> mixOf(300, 0.80) {
            noise(0, 12, amp = 0.6, filter = Filter.HIGH_PASS, cutoffHz = 3500.0, tauMs = 4.0)
            tone(0, 70, 2100.0, amp = 0.45, attackMs = 1.0, tauMs = 18.0, releaseMs = 15.0)
            noise(130, 12, amp = 0.55, filter = Filter.HIGH_PASS, cutoffHz = 3000.0, tauMs = 4.0)
            tone(130, 70, 1650.0, amp = 0.4, attackMs = 1.0, tauMs = 18.0, releaseMs = 15.0)
        }

        // Key strike: clack + metallic typebar ring + low thump.
        "Typewriter" -> mixOf(260, 0.88) {
            noise(0, 35, amp = 0.75, filter = Filter.BAND_PASS, cutoffHz = 2400.0, attackMs = 1.0, tauMs = 12.0)
            tone(
                0, 150, 1750.0, amp = 0.35, attackMs = 1.0, tauMs = 38.0, releaseMs = 25.0,
                partials = arrayOf(1.0 to 1.0, 2.76 to 0.4, 5.4 to 0.15)
            )
            tone(0, 90, 150.0, 85.0, amp = 0.55, attackMs = 2.0, tauMs = 30.0, releaseMs = 20.0)
            noise(48, 20, amp = 0.25, filter = Filter.HIGH_PASS, cutoffHz = 4000.0, tauMs = 6.0)
        }

        // Kick drum pitch-drop with a snare snap on top.
        "Drum" -> mixOf(340, 0.92) {
            tone(0, 280, 155.0, 44.0, amp = 0.95, attackMs = 2.0, tauMs = 75.0, releaseMs = 40.0)
            noise(0, 110, amp = 0.5, filter = Filter.HIGH_PASS, cutoffHz = 1800.0, attackMs = 1.0, tauMs = 32.0)
            noise(0, 40, amp = 0.3, filter = Filter.LOW_PASS, cutoffHz = 900.0, tauMs = 15.0)
        }

        // The three taps stay deliberately quieter than the rest.
        "Soft Tap" -> mixOf(180, 0.45) {
            tone(0, 140, 310.0, 240.0, amp = 0.6, attackMs = 9.0, tauMs = 45.0, releaseMs = 35.0)
            noise(0, 60, amp = 0.35, filter = Filter.LOW_PASS, cutoffHz = 650.0, attackMs = 8.0, tauMs = 25.0)
        }

        "Deep Tap" -> mixOf(300, 0.75) {
            tone(0, 260, 118.0, 68.0, amp = 0.9, attackMs = 6.0, tauMs = 95.0, releaseMs = 60.0)
            noise(0, 50, amp = 0.15, filter = Filter.LOW_PASS, cutoffHz = 420.0, attackMs = 5.0, tauMs = 20.0)
        }

        "High Tap" -> mixOf(160, 0.55) {
            tone(0, 120, 1250.0, 980.0, amp = 0.65, attackMs = 2.0, tauMs = 32.0, releaseMs = 25.0)
            noise(0, 10, amp = 0.18, filter = Filter.HIGH_PASS, cutoffHz = 4500.0, tauMs = 3.0)
        }

        // Unknown name: same recipe as Pop.
        else -> mixOf(160, 0.90) {
            tone(0, 120, 620.0, 150.0, amp = 0.9, attackMs = 2.0, tauMs = 28.0, releaseMs = 20.0)
            noise(0, 18, amp = 0.25, filter = Filter.HIGH_PASS, cutoffHz = 2500.0, tauMs = 6.0)
        }
    }

    private fun mixOf(durationMs: Int, peak: Double, block: Mix.() -> Unit): ShortArray {
        val mix = Mix(durationMs)
        mix.block()
        return mix.toPcm(peak)
    }

    // ------------------------------------------------------- synthesis kit

    private enum class Wave { SINE, SQUARE, SAW }

    private enum class Filter { LOW_PASS, HIGH_PASS, BAND_PASS }

    /**
     * A float mix buffer with additive synthesis primitives. All times
     * in milliseconds, frequencies in Hz. Envelopes: cosine attack,
     * then either exponential decay (tauMs > 0, percussive) or sustain,
     * then a cosine release fade so nothing clicks at the end.
     * Pitch contours glide exponentially (equal musical intervals),
     * optionally through a mid point at 45% of the duration.
     */
    private class Mix(durationMs: Int) {

        private val buf = FloatArray(durationMs * SAMPLE_RATE / 1000)
        private var noiseSeed = 1234567

        fun tone(
            startMs: Int,
            durMs: Int,
            freqStart: Double,
            freqEnd: Double = freqStart,
            freqMid: Double = 0.0,
            amp: Double = 0.8,
            wave: Wave = Wave.SINE,
            attackMs: Double = 3.0,
            tauMs: Double = 0.0,
            releaseMs: Double = 30.0,
            harmonics: DoubleArray? = null,
            partials: Array<Pair<Double, Double>>? = null,
            fmRatio: Double = 0.0,
            fmIndex: Double = 0.0,
            vibratoHz: Double = 0.0,
            vibratoDepth: Double = 0.0,
            amHz: Double = 0.0,
            amDepth: Double = 0.0
        ) {
            val start = startMs * SAMPLE_RATE / 1000
            val count = durMs * SAMPLE_RATE / 1000
            val lnStart = ln(freqStart)
            val lnEnd = ln(freqEnd)
            val lnMid = if (freqMid > 0.0) ln(freqMid) else 0.0
            var phase = 0.0
            var modPhase = 0.0
            for (n in 0 until count) {
                val idx = start + n
                if (idx >= buf.size) break
                val tSec = n.toDouble() / SAMPLE_RATE
                val frac = if (count > 1) n.toDouble() / (count - 1) else 0.0
                var freq = contourFreq(frac, lnStart, lnMid, lnEnd, freqMid > 0.0)
                if (vibratoHz > 0.0 && vibratoDepth > 0.0) {
                    // Vibrato fades in over the first 120 ms.
                    val ramp = (tSec / 0.12).coerceAtMost(1.0)
                    freq *= 1.0 + vibratoDepth * ramp * sin(2.0 * PI * vibratoHz * tSec)
                }
                phase += 2.0 * PI * freq / SAMPLE_RATE
                val sample = when {
                    partials != null -> {
                        var s = 0.0
                        for ((ratio, pAmp) in partials) s += pAmp * sin(ratio * phase)
                        s
                    }
                    harmonics != null -> {
                        var s = 0.0
                        for (k in harmonics.indices) {
                            s += harmonics[k] * sin((k + 1) * phase)
                        }
                        s
                    }
                    wave == Wave.SQUARE -> {
                        // Band-limited square: odd harmonics, 1/k.
                        var s = 0.0
                        var k = 1
                        while (k <= 9) {
                            s += sin(k * phase) / k
                            k += 2
                        }
                        s * 0.85
                    }
                    wave == Wave.SAW -> {
                        var s = 0.0
                        for (k in 1..10) s += sin(k * phase) / k
                        s * 0.7
                    }
                    fmRatio > 0.0 && fmIndex > 0.0 -> {
                        modPhase += 2.0 * PI * freq * fmRatio / SAMPLE_RATE
                        val indexEnv = if (tauMs > 0.0) {
                            fmIndex * exp(-tSec / (tauMs * 0.8 / 1000.0))
                        } else {
                            fmIndex
                        }
                        sin(phase + indexEnv * sin(modPhase))
                    }
                    else -> sin(phase)
                }
                var env = envelope(tSec, durMs / 1000.0, attackMs, tauMs, releaseMs)
                if (amHz > 0.0 && amDepth > 0.0) {
                    env *= 1.0 - amDepth * (0.5 + 0.5 * cos(2.0 * PI * amHz * tSec))
                }
                buf[idx] += (amp * env * sample).toFloat()
            }
        }

        /**
         * Formant "voice": a harmonic source whose harmonic amplitudes
         * peak at the given formant frequencies, giving vowel/animal
         * character. Pitch follows the start -> mid -> end contour.
         */
        fun voice(
            startMs: Int,
            durMs: Int,
            freqStart: Double,
            freqMid: Double,
            freqEnd: Double,
            formants: DoubleArray,
            amp: Double = 0.85,
            attackMs: Double = 20.0,
            tauMs: Double = 0.0,
            releaseMs: Double = 50.0,
            amHz: Double = 0.0,
            amDepth: Double = 0.0
        ) {
            val start = startMs * SAMPLE_RATE / 1000
            val count = durMs * SAMPLE_RATE / 1000
            val lnStart = ln(freqStart)
            val lnMid = ln(freqMid)
            val lnEnd = ln(freqEnd)
            var phase = 0.0
            for (n in 0 until count) {
                val idx = start + n
                if (idx >= buf.size) break
                val tSec = n.toDouble() / SAMPLE_RATE
                val frac = if (count > 1) n.toDouble() / (count - 1) else 0.0
                val freq = contourFreq(frac, lnStart, lnMid, lnEnd, true)
                phase += 2.0 * PI * freq / SAMPLE_RATE
                var sample = 0.0
                var k = 1
                while (k * freq < 4500.0 && k <= 32) {
                    val harmonicFreq = k * freq
                    var formantGain = 0.22
                    for (formant in formants) {
                        val d = (harmonicFreq - formant) / 340.0
                        formantGain += exp(-d * d)
                    }
                    sample += formantGain / sqrt(k.toDouble()) * sin(k * phase)
                    k++
                }
                var env = envelope(tSec, durMs / 1000.0, attackMs, tauMs, releaseMs)
                if (amHz > 0.0 && amDepth > 0.0) {
                    env *= 1.0 - amDepth * (0.5 + 0.5 * cos(2.0 * PI * amHz * tSec))
                }
                buf[idx] += (amp * 0.45 * env * sample).toFloat()
            }
        }

        /** Filtered white-noise burst (deterministic seed per call). */
        fun noise(
            startMs: Int,
            durMs: Int,
            amp: Double = 0.5,
            filter: Filter = Filter.LOW_PASS,
            cutoffHz: Double = 1000.0,
            attackMs: Double = 2.0,
            tauMs: Double = 0.0,
            releaseMs: Double = 25.0
        ) {
            val start = startMs * SAMPLE_RATE / 1000
            val count = durMs * SAMPLE_RATE / 1000
            val random = Random(noiseSeed.toLong())
            noiseSeed += 7919
            val a = 1.0 - exp(-2.0 * PI * cutoffHz / SAMPLE_RATE)
            val aLow = 1.0 - exp(-2.0 * PI * (cutoffHz / 3.0) / SAMPLE_RATE)
            // Compensate the level a one-pole filter removes so amp
            // stays comparable across cutoffs (capped to avoid hiss
            // explosions at very low cutoffs).
            val gain = when (filter) {
                Filter.LOW_PASS -> sqrt((2.0 - a) / a).coerceAtMost(6.0)
                Filter.BAND_PASS -> sqrt((2.0 - a) / a).coerceAtMost(10.0)
                Filter.HIGH_PASS -> 1.0
            }
            var lp = 0.0
            var lpLow = 0.0
            for (n in 0 until count) {
                val idx = start + n
                if (idx >= buf.size) break
                val tSec = n.toDouble() / SAMPLE_RATE
                val white = random.nextDouble() * 2.0 - 1.0
                lp += a * (white - lp)
                lpLow += aLow * (white - lpLow)
                val filtered = when (filter) {
                    Filter.LOW_PASS -> lp
                    Filter.HIGH_PASS -> white - lp
                    Filter.BAND_PASS -> lp - lpLow
                }
                val env = envelope(tSec, durMs / 1000.0, attackMs, tauMs, releaseMs)
                buf[idx] += (amp * gain * env * filtered).toFloat()
            }
        }

        /**
         * Karplus-Strong plucked string. [damping] is the per-period
         * decay factor (closer to 1 = longer ring); [brightness]
         * controls how much high-frequency content the initial noise
         * burst carries (lower = softer, harp-like).
         */
        fun pluck(
            startMs: Int,
            durMs: Int,
            freq: Double,
            amp: Double = 0.8,
            damping: Double = 0.99,
            brightness: Double = 0.5
        ) {
            val start = startMs * SAMPLE_RATE / 1000
            val count = durMs * SAMPLE_RATE / 1000
            val period = (SAMPLE_RATE / freq).roundToInt().coerceAtLeast(2)
            val ring = DoubleArray(period)
            val random = Random(noiseSeed.toLong())
            noiseSeed += 104729
            var smoothed = 0.0
            for (i in ring.indices) {
                val white = random.nextDouble() * 2.0 - 1.0
                smoothed = brightness * white + (1.0 - brightness) * smoothed
                ring[i] = smoothed
            }
            var idx = 0
            for (n in 0 until count) {
                val outIdx = start + n
                if (outIdx >= buf.size) break
                val current = ring[idx]
                val next = ring[(idx + 1) % period]
                ring[idx] = damping * 0.5 * (current + next)
                // Short fades at both ends so the string never clicks
                // (the delay line starts at full amplitude).
                val remainingMs = (count - n) * 1000.0 / SAMPLE_RATE
                var fade = if (remainingMs < 40.0) {
                    0.5 + 0.5 * cos(PI * (1.0 - remainingMs / 40.0))
                } else {
                    1.0
                }
                val elapsedMs = n * 1000.0 / SAMPLE_RATE
                if (elapsedMs < 3.0) {
                    fade *= 0.5 - 0.5 * cos(PI * elapsedMs / 3.0)
                }
                buf[outIdx] += (amp * fade * current).toFloat()
                idx = (idx + 1) % period
            }
        }

        /**
         * Removes DC with a one-pole blocker (plucked strings and
         * low-passed noise carry an offset; subtracting the mean
         * instead would shift silent regions off zero), normalizes
         * to [peak] of full scale, and quantizes to 16-bit PCM.
         */
        fun toPcm(peak: Double): ShortArray {
            var prevIn = 0.0
            var prevOut = 0.0
            for (i in buf.indices) {
                val input = buf[i].toDouble()
                val output = input - prevIn + 0.998 * prevOut
                prevIn = input
                prevOut = output
                buf[i] = output.toFloat()
            }
            var max = 0.0
            for (v in buf) {
                val d = abs(v.toDouble())
                if (d > max) max = d
            }
            val scale = if (max > 0.0) peak / max else 0.0
            val pcm = ShortArray(buf.size)
            for (i in buf.indices) {
                pcm[i] = (buf[i] * scale * 32767.0)
                    .roundToInt()
                    .coerceIn(-32768, 32767)
                    .toShort()
            }
            return pcm
        }

        private fun contourFreq(
            frac: Double,
            lnStart: Double,
            lnMid: Double,
            lnEnd: Double,
            hasMid: Boolean
        ): Double {
            val lnFreq = when {
                !hasMid -> lnStart + (lnEnd - lnStart) * frac
                frac < 0.45 -> lnStart + (lnMid - lnStart) * (frac / 0.45)
                else -> lnMid + (lnEnd - lnMid) * ((frac - 0.45) / 0.55)
            }
            return exp(lnFreq)
        }

        private fun envelope(
            tSec: Double,
            durSec: Double,
            attackMs: Double,
            tauMs: Double,
            releaseMs: Double
        ): Double {
            var env = 1.0
            val attackSec = attackMs / 1000.0
            if (attackSec > 0.0 && tSec < attackSec) {
                env *= 0.5 - 0.5 * cos(PI * tSec / attackSec)
            }
            if (tauMs > 0.0) {
                val decayT = (tSec - attackSec).coerceAtLeast(0.0)
                env *= exp(-decayT / (tauMs / 1000.0))
            }
            val releaseSec = releaseMs / 1000.0
            if (releaseSec > 0.0) {
                val remaining = durSec - tSec
                if (remaining < releaseSec) {
                    env *= 0.5 + 0.5 * cos(PI * (1.0 - remaining / releaseSec))
                }
            }
            return env
        }
    }
}
