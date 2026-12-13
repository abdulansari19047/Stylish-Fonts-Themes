package com.stylishfonts.themes

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Single source of truth for keyboard typing sounds, shared by the real
 * keyboard (KeyboardService) and the DIY Sounds tab preview
 * (DiyActivity), so tapping a sound option in the app plays exactly the
 * sound that option will make while typing. Before this, the DIY preview
 * always played the standard keypress effect, so every option sounded
 * the same in the app even though typing sounds differed.
 */
object KeyboardSounds {

    private var toneGenerator: ToneGenerator? = null
    private var toneVolume: Int = -1

    /**
     * Plays [sound] (one of DiyPrefs.sounds names) at [volume] 0..100.
     * "None" is silent; "Click" is the system keypress effect; the rest
     * are distinct ToneGenerator tones. Never throws.
     */
    fun play(context: Context, sound: String, volume: Int) {
        try {
            val vol = volume.coerceIn(0, 100)
            if (sound == "None" || vol == 0) return
            if (sound == "Click") {
                val audio = context.getSystemService(Context.AUDIO_SERVICE)
                    as? AudioManager
                if (vol == 50) {
                    audio?.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD)
                } else {
                    audio?.playSoundEffect(
                        AudioManager.FX_KEYPRESS_STANDARD, vol / 100f
                    )
                }
                return
            }
            if (toneGenerator == null || toneVolume != vol) {
                toneGenerator?.release()
                toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, vol)
                toneVolume = vol
            }
            // v8: 35 sounds, each its own tone + length so every
            // option is audibly different in preview and typing.
            val toneAndDuration: Pair<Int, Int> = when (sound) {
                "Pop" -> ToneGenerator.TONE_PROP_BEEP to 70
                "Piano" -> ToneGenerator.TONE_DTMF_5 to 140
                "Water" -> ToneGenerator.TONE_PROP_ACK to 110
                "Bird" -> ToneGenerator.TONE_CDMA_PIP to 90
                "Camera" -> ToneGenerator.TONE_PROP_NACK to 60
                "Guitar" -> ToneGenerator.TONE_DTMF_2 to 160
                "Drum" -> ToneGenerator.TONE_DTMF_0 to 80
                "Bell" -> ToneGenerator.TONE_DTMF_9 to 220
                "Chime" -> ToneGenerator.TONE_DTMF_8 to 200
                "Bubble" -> ToneGenerator.TONE_PROP_PROMPT to 90
                "Whistle" -> ToneGenerator.TONE_DTMF_S to 180
                "Cat" -> ToneGenerator.TONE_DTMF_3 to 150
                "Dog" -> ToneGenerator.TONE_DTMF_1 to 90
                "Duck" -> ToneGenerator.TONE_DTMF_4 to 110
                "Frog" -> ToneGenerator.TONE_DTMF_7 to 120
                "Clock" -> ToneGenerator.TONE_PROP_BEEP2 to 60
                "Coins" -> ToneGenerator.TONE_DTMF_6 to 130
                "Magic" -> ToneGenerator.TONE_CDMA_ALERT_AUTOREDIAL_LITE to 240
                "Sparkle" -> ToneGenerator.TONE_CDMA_HIGH_SLS to 140
                "Laser" -> ToneGenerator.TONE_CDMA_HIGH_SS to 120
                "Robot" -> ToneGenerator.TONE_CDMA_LOW_SLS to 130
                "Retro" -> ToneGenerator.TONE_CDMA_MED_SLS to 110
                "Arcade" -> ToneGenerator.TONE_CDMA_HIGH_SSL to 150
                "Typewriter" -> ToneGenerator.TONE_CDMA_ABBR_ALERT to 70
                "Soft Tap" -> ToneGenerator.TONE_CDMA_LOW_SSL to 80
                "Deep Tap" -> ToneGenerator.TONE_CDMA_LOW_L to 110
                "High Tap" -> ToneGenerator.TONE_CDMA_HIGH_L to 80
                "Marimba" -> ToneGenerator.TONE_DTMF_P to 170
                "Xylophone" -> ToneGenerator.TONE_CDMA_MED_SSL to 160
                "Flute" -> ToneGenerator.TONE_CDMA_MED_L to 200
                "Harp" -> ToneGenerator.TONE_CDMA_MED_SS to 210
                "Trumpet" -> ToneGenerator.TONE_CDMA_ANSWER to 190
                "Violin" -> ToneGenerator.TONE_CDMA_NETWORK_USA_RINGBACK to 260
                else -> ToneGenerator.TONE_PROP_BEEP to 90
            }
            toneGenerator?.startTone(toneAndDuration.first, toneAndDuration.second)
        } catch (e: Exception) {
            // Sound is optional.
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (e: Exception) {
            // Already released.
        }
        toneGenerator = null
        toneVolume = -1
    }
}
