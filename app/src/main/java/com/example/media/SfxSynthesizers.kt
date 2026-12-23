package com.example.media

import com.example.data.SfxCueType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural acoustic synthesizer covering ALL 11 SFX categories (115+ distinct cues)
 * running 100% offline in RAM at 22,050 Hz mono 16-bit PCM.
 */
internal object SfxSynthesizers {

    fun synthesize(type: SfxCueType, sr: Int): ShortArray = when (type) {
        // 1. Transitions & Motion
        SfxCueType.WHOOSH -> filteredSweep(sr, 0.28f, 0.06f, 0.38f, 15000f, 11)
        SfxCueType.SWOOSH -> filteredSweep(sr, 0.34f, 0.14f, 0.05f, 14500f, 12)
        SfxCueType.FAST_WHOOSH -> filteredSweep(sr, 0.16f, 0.10f, 0.58f, 17500f, 13)
        SfxCueType.AIR_SWISH -> filteredSweep(sr, 0.24f, 0.20f, 0.48f, 12000f, 14)
        SfxCueType.WHIP_PAN -> toneSweep(sr, 0.18f, 880.0, 140.0, 16500f, 8.0, noiseMix = 0.45f, seed = 15)
        SfxCueType.SLIDE_IN -> filteredSweep(sr, 0.22f, 0.08f, 0.26f, 13000f, 16)
        SfxCueType.CARD_FLIP -> burstClicks(sr, listOf(0.0f to 1.0f, 0.045f to 0.7f), 620.0, 15000f, 17)
        SfxCueType.PAPER_SLIDE -> filteredSweep(sr, 0.30f, 0.28f, 0.52f, 10500f, 18)
        SfxCueType.SWIPE -> filteredSweep(sr, 0.19f, 0.18f, 0.44f, 13500f, 19)
        SfxCueType.ZOOM_IN -> toneSweep(sr, 0.34f, 180.0, 780.0, 14000f, 3.0, noiseMix = 0.28f, seed = 20)
        SfxCueType.ZOOM_OUT -> toneSweep(sr, 0.34f, 760.0, 165.0, 14000f, 3.2, noiseMix = 0.28f, seed = 21)
        SfxCueType.SPEED_RAMP -> toneSweep(sr, 0.58f, 110.0, 1180.0, 15000f, 0.4, noiseMix = 0.35f, risingEnv = true, seed = 22)
        SfxCueType.GLITCH_TRANSITION -> glitchBurst(sr, 0.28f, 23)
        SfxCueType.POP -> toneSweep(sr, 0.11f, 310.0, 860.0, 18500f, 9.0)
        SfxCueType.BUBBLE_POP -> toneSweep(sr, 0.14f, 240.0, 980.0, 17500f, 8.2)
        SfxCueType.BLIP -> noteSeq(sr, listOf(0.06f to 1046.5), 14500f, 14.0)
        SfxCueType.PLOP -> toneSweep(sr, 0.15f, 480.0, 190.0, 16500f, 9.0)
        SfxCueType.SOFT_POP -> toneSweep(sr, 0.13f, 260.0, 520.0, 12000f, 11.0)

        // 2. Typography & Text
        SfxCueType.TYPEWRITER -> burstClicks(sr, listOf(0.0f to 1.0f, 0.08f to 0.85f, 0.16f to 0.95f), 1900.0, 14500f, 24)
        SfxCueType.KEYBOARD_TYPING -> burstClicks(sr, listOf(0f to 0.9f, 0.06f to 0.8f, 0.11f to 0.95f, 0.18f to 0.75f, 0.24f to 0.9f, 0.31f to 0.85f), 1400.0, 13500f, 25)
        SfxCueType.PEN_WRITING -> filteredSweep(sr, 0.26f, 0.35f, 0.65f, 7000f, 26)
        SfxCueType.PENCIL_SCRIBBLE -> filteredSweep(sr, 0.28f, 0.40f, 0.70f, 7500f, 27)
        SfxCueType.TEXT_POP -> toneSweep(sr, 0.10f, 420.0, 760.0, 14000f, 12.0)
        SfxCueType.MARKER_HIGHLIGHT -> filteredSweep(sr, 0.26f, 0.22f, 0.40f, 9800f, 28)
        SfxCueType.CHALK_WRITING -> filteredSweep(sr, 0.30f, 0.45f, 0.72f, 8200f, 29)
        SfxCueType.STAMP_IMPACT -> impactThud(sr, 0.28f, 165.0, 48.0, 21500f, 0.35f, 30)
        SfxCueType.DIGITAL_GLITCH -> glitchBurst(sr, 0.32f, 31)
        SfxCueType.DATA_TELEMETRY -> noteSeq(sr, listOf(0.05f to 1320.0, 0.05f to 1760.0, 0.05f to 1480.0, 0.06f to 2093.0), 11000f, 12.0)
        SfxCueType.SCIFI_BEEP -> noteSeq(sr, listOf(0.09f to 1568.0, 0.11f to 2093.0), 12000f, 10.0)

        // 3. UI, Social & Payment
        SfxCueType.MOUSE_CLICK -> burstClicks(sr, listOf(0.0f to 1.0f), 2600.0, 16000f, 32)
        SfxCueType.SOFT_TAP -> toneSweep(sr, 0.08f, 340.0, 170.0, 13000f, 18.0)
        SfxCueType.SWITCH_TOGGLE -> burstClicks(sr, listOf(0.0f to 0.9f, 0.055f to 1.0f), 1750.0, 14500f, 33)
        SfxCueType.CAMERA_SHUTTER -> burstClicks(sr, listOf(0.0f to 1.0f, 0.07f to 0.85f), 2200.0, 18500f, 34)
        SfxCueType.NOTIFICATION_DING -> chordBell(sr, 0.45f, listOf(880.0, 1318.5, 1760.0), 14500f, 6.0)
        SfxCueType.BELL_RING -> chordBell(sr, 0.58f, listOf(1046.5, 1568.0, 2093.0), 15000f, 4.8)
        SfxCueType.CHIME -> chordBell(sr, 0.65f, listOf(784.0, 1174.7, 1568.0), 13000f, 4.0)
        SfxCueType.MESSAGE_SENT -> toneSweep(sr, 0.16f, 520.0, 1040.0, 14000f, 10.0)
        SfxCueType.CHAT_TONE -> noteSeq(sr, listOf(0.11f to 784.0, 0.16f to 1046.5), 14500f, 8.5)
        SfxCueType.LIKE_POP -> toneSweep(sr, 0.14f, 460.0, 1140.0, 16000f, 9.5)
        SfxCueType.SUBSCRIBE_BELL -> noteSeq(sr, listOf(0.10f to 987.8, 0.36f to 1480.0), 15500f, 5.8)
        SfxCueType.COIN_CHIME -> noteSeq(sr, listOf(0.085f to 987.77, 0.32f to 1318.51, 0.24f to 1975.5), 15500f, 6.8)
        SfxCueType.AGREE_RIGHT -> noteSeq(sr, listOf(0.13f to 659.25, 0.30f to 987.77), 16500f, 8.0)
        SfxCueType.WRONG_BUZZ -> doubleBuzz(sr, 0.44f, 172.0, 136.0, 18500f)
        SfxCueType.ERROR_BEEP -> doubleBuzz(sr, 0.32f, 440.0, 390.0, 15000f)
        SfxCueType.LEVEL_UP -> noteSeq(sr, listOf(0.09f to 523.25, 0.09f to 659.25, 0.09f to 783.99, 0.26f to 1046.5), 16000f, 6.0)

        // 4. Cinematic & Suspense
        SfxCueType.CINEMATIC_RISER -> toneSweep(sr, 0.85f, 85.0, 620.0, 16000f, 0.3, noiseMix = 0.42f, risingEnv = true, seed = 41)
        SfxCueType.TENSION_BUILD -> dronePad(sr, 0.90f, listOf(73.4, 77.8, 110.0), 12500f, tremoloHz = 5.5, rising = true)
        SfxCueType.REVERSE_CYMBAL -> filteredSweep(sr, 0.72f, 0.16f, 0.56f, 15500f, 42, risingEnv = true)
        SfxCueType.HEARTBEAT -> heartbeat(sr, 0.82f)
        SfxCueType.CINEMATIC_BOOM -> impactThud(sr, 0.78f, 110.0, 34.0, 23000f, 0.18f, 43)
        SfxCueType.BASS_DROP -> toneSweep(sr, 0.68f, 165.0, 32.0, 22500f, 2.2)
        SfxCueType.WARNING_THUD -> impactThud(sr, 0.32f, 195.0, 56.0, 21000f, 0.12f, 44)
        SfxCueType.VINE_BOOM -> impactThud(sr, 0.66f, 128.0, 38.0, 23500f, 0.08f, 45)
        SfxCueType.ANGRY_BOOM -> impactThud(sr, 0.42f, 145.0, 44.0, 22000f, 0.25f, 46)
        SfxCueType.SUSPENSE_DRONE -> dronePad(sr, 0.88f, listOf(65.4, 92.5, 130.8), 11500f, tremoloHz = 2.5)
        SfxCueType.HORROR_STINGER -> chordBell(sr, 0.65f, listOf(311.1, 329.6, 622.3, 880.0), 15000f, 3.8)
        SfxCueType.MYSTERY_WIND -> filteredSweep(sr, 0.82f, 0.04f, 0.14f, 11000f, 47)
        SfxCueType.DRAMATIC_REVEAL -> noteSeq(sr, listOf(0.22f to 146.8, 0.56f to 220.0), 18500f, 3.0)
        SfxCueType.DUN_DUN_DUN -> noteSeq(sr, listOf(0.22f to 164.8, 0.22f to 155.6, 0.55f to 130.8), 19500f, 3.6)

        // 5. Comedy & Cartoon
        SfxCueType.BOING -> vibratoTone(sr, 0.48f, 220.0, 120.0, 14.0, 17500f, 4.0)
        SfxCueType.SLIP_PEEL -> toneSweep(sr, 0.36f, 380.0, 1520.0, 15500f, 2.2)
        SfxCueType.CARTOON_RUN -> noteSeq(sr, listOf(0.06f to 520.0, 0.06f to 680.0, 0.06f to 590.0, 0.06f to 760.0, 0.06f to 660.0, 0.06f to 880.0), 14000f, 7.0)
        SfxCueType.ZIP_OUT -> toneSweep(sr, 0.20f, 320.0, 2200.0, 15000f, 4.0)
        SfxCueType.CRICKET_CHIRP -> insectChirp(sr, 0.65f, 3800.0, 9.0, 10500f)
        SfxCueType.SAD_TROMBONE -> noteSeq(sr, listOf(0.22f to 293.7, 0.22f to 277.2, 0.22f to 261.6, 0.45f to 246.9), 15500f, 2.4)
        SfxCueType.WAH_WAH -> noteSeq(sr, listOf(0.26f to 311.1, 0.42f to 277.2), 15500f, 2.8)
        SfxCueType.LAUGH -> laughTrack(sr, 0.58f, 460.0, 52)
        SfxCueType.RIMSHOT -> rimshot(sr)
        SfxCueType.BONK -> toneSweep(sr, 0.16f, 420.0, 140.0, 20000f, 11.0)
        SfxCueType.PUNCH -> impactThud(sr, 0.22f, 175.0, 52.0, 22000f, 0.50f, 53)
        SfxCueType.SLAP -> filteredSweep(sr, 0.13f, 0.35f, 0.85f, 20000f, 54)
        SfxCueType.GLASS_SHATTER -> shatterNoise(sr, 0.54f, 55)
        SfxCueType.RECORD_SCRATCH -> toneSweep(sr, 0.32f, 920.0, 180.0, 15000f, 3.5, noiseMix = 0.45f, seed = 56)

        // 6. Human Voices & Crowd
        SfxCueType.CROWD_CHEER -> crowdAmbience(sr, 0.85f, 0.16f, 61, rising = true)
        SfxCueType.APPLAUSE -> applause(sr, 0.78f, 62)
        SfxCueType.CROWD_GASP -> filteredSweep(sr, 0.34f, 0.18f, 0.45f, 14000f, 63)
        SfxCueType.CROWD_BOO -> dronePad(sr, 0.70f, listOf(130.0, 142.0, 168.0), 12500f, tremoloHz = 3.0)
        SfxCueType.EVIL_LAUGH -> laughTrack(sr, 0.72f, 230.0, 64)
        SfxCueType.BABY_LAUGH -> laughTrack(sr, 0.52f, 760.0, 65)
        SfxCueType.CRY_SAD -> vibratoTone(sr, 0.65f, 410.0, 22.0, 24.0, 14000f, 2.2, descendTo = 195.0)
        SfxCueType.SIGH -> filteredSweep(sr, 0.55f, 0.14f, 0.04f, 11500f, 66)
        SfxCueType.SCREAM -> vibratoTone(sr, 0.52f, 920.0, 45.0, 26.0, 14500f, 1.8, descendTo = 640.0)
        SfxCueType.COUGH -> burstClicks(sr, listOf(0.0f to 1.0f, 0.14f to 0.7f), 420.0, 15000f, 67)
        SfxCueType.SNORING -> dronePad(sr, 0.78f, listOf(92.0, 184.0), 11500f, tremoloHz = 1.6)
        SfxCueType.FOOTSTEPS -> burstClicks(sr, listOf(0.0f to 0.9f, 0.24f to 0.85f, 0.48f to 0.92f, 0.72f to 0.80f), 260.0, 13000f, 68)

        // 7. Nature & Weather
        SfxCueType.RAIN_FALLING -> filteredSweep(sr, 0.92f, 0.22f, 0.26f, 8800f, 71)
        SfxCueType.THUNDERSTORM -> impactThud(sr, 0.98f, 95.0, 32.0, 20000f, 0.65f, 72)
        SfxCueType.LIGHTNING_CRACK -> filteredSweep(sr, 0.36f, 0.62f, 0.08f, 21000f, 73)
        SfxCueType.WATER_DRIP -> noteSeq(sr, listOf(0.08f to 1180.0, 0.18f to 960.0), 11500f, 12.0)
        SfxCueType.OCEAN_WAVES -> filteredSweep(sr, 1.0f, 0.06f, 0.22f, 9600f, 74)
        SfxCueType.RIVER_FLOW -> filteredSweep(sr, 0.95f, 0.14f, 0.22f, 8200f, 75)
        SfxCueType.WIND_BLOW -> filteredSweep(sr, 0.88f, 0.05f, 0.15f, 9000f, 76)
        SfxCueType.HOWLING_WIND -> vibratoTone(sr, 0.88f, 340.0, 65.0, 1.8, 9500f, 1.0)
        SfxCueType.FIRE_CRACKLE -> crackle(sr, 0.80f, 77)
        SfxCueType.EXPLOSION -> impactThud(sr, 0.76f, 118.0, 28.0, 23000f, 0.72f, 78)
        SfxCueType.VILLAGE_MORNING -> birdTrill(sr, 0.85f, 2400.0, 79, gentle = true)
        SfxCueType.NIGHT_CRICKETS -> insectChirp(sr, 0.78f, 4100.0, 11.0, 8800f)
        SfxCueType.CLOCK_TICK -> burstClicks(sr, listOf(0.0f to 1.0f, 0.32f to 0.78f, 0.64f to 1.0f), 1950.0, 13000f, 80)
        SfxCueType.ALARM_CLOCK -> doubleBuzz(sr, 0.56f, 1080.0, 1080.0, 13500f)

        // 8. Animals & Birds
        SfxCueType.BIRDS_CHIRP -> birdTrill(sr, 0.58f, 2750.0, 81)
        SfxCueType.ROOSTER_CROW -> noteSeq(sr, listOf(0.12f to 660.0, 0.12f to 880.0, 0.28f to 1040.0, 0.18f to 780.0), 13500f, 3.2)
        SfxCueType.CROW_CAW -> doubleBuzz(sr, 0.42f, 540.0, 490.0, 12500f)
        SfxCueType.OWL_HOOT -> noteSeq(sr, listOf(0.24f to 360.0, 0.32f to 320.0), 12500f, 3.6)
        SfxCueType.EAGLE_SCREECH -> toneSweep(sr, 0.48f, 2450.0, 1350.0, 13000f, 2.5, noiseMix = 0.22f, seed = 82)
        SfxCueType.LION_ROAR -> impactThud(sr, 0.80f, 150.0, 72.0, 19000f, 0.58f, 83)
        SfxCueType.TIGER_GROWL -> impactThud(sr, 0.70f, 128.0, 58.0, 18500f, 0.52f, 84)
        SfxCueType.DOG_BARK -> burstClicks(sr, listOf(0.0f to 1.0f, 0.22f to 0.9f), 380.0, 18500f, 85)
        SfxCueType.CAT_MEOW -> vibratoTone(sr, 0.48f, 680.0, 45.0, 6.0, 13500f, 2.8, descendTo = 480.0)
        SfxCueType.COW_MOO -> dronePad(sr, 0.72f, listOf(130.0, 196.0, 260.0), 14500f, tremoloHz = 2.0)
        SfxCueType.HORSE_NEIGH -> vibratoTone(sr, 0.56f, 920.0, 95.0, 14.0, 13500f, 2.4, descendTo = 540.0)
        SfxCueType.WOLF_HOWL -> vibratoTone(sr, 0.84f, 440.0, 20.0, 4.0, 12500f, 1.4, descendTo = 350.0)
        SfxCueType.FROG_CROAK -> doubleBuzz(sr, 0.44f, 185.0, 165.0, 14000f)

        // 9. Vehicles & City
        SfxCueType.CAR_HORN -> chordBell(sr, 0.42f, listOf(415.0, 523.0), 14000f, 2.2)
        SfxCueType.TRAFFIC_JAM -> crowdAmbience(sr, 0.82f, 0.08f, 91, rising = false)
        SfxCueType.ENGINE_START -> toneSweep(sr, 0.62f, 62.0, 145.0, 15500f, 1.8, noiseMix = 0.48f, seed = 92)
        SfxCueType.TIRE_SCREECH -> vibratoTone(sr, 0.48f, 1480.0, 110.0, 18.0, 12500f, 3.0)
        SfxCueType.CAR_CRASH -> impactThud(sr, 0.56f, 155.0, 42.0, 22000f, 0.78f, 93)
        SfxCueType.POLICE_SIREN -> siren(sr, 0.78f, 660.0, 1080.0, 3.2f, 12500f)
        SfxCueType.AMBULANCE_SIREN -> siren(sr, 0.80f, 580.0, 860.0, 1.8f, 12500f)
        SfxCueType.TRAIN_HORN -> chordBell(sr, 0.72f, listOf(293.7, 369.9, 440.0), 14500f, 1.8)
        SfxCueType.AIRPLANE_FLYBY -> filteredSweep(sr, 0.88f, 0.05f, 0.28f, 14500f, 94)
        SfxCueType.HELICOPTER_BLADES -> pulseNoise(sr, 0.82f, 11.5f, 13000f, 95)
        SfxCueType.BOAT_HORN -> chordBell(sr, 0.78f, listOf(146.8, 220.0), 15000f, 1.5)
        SfxCueType.BICYCLE_BELL -> chordBell(sr, 0.48f, listOf(1760.0, 2637.0, 3520.0), 13000f, 6.2)

        // 10. Action & Sports
        SfxCueType.SWORD_CLASH -> chordBell(sr, 0.40f, listOf(1680.0, 2290.0, 3120.0), 15500f, 7.5)
        SfxCueType.GUN_SHOT -> impactThud(sr, 0.22f, 220.0, 45.0, 22500f, 0.85f, 101)
        SfxCueType.LASER_GUN -> toneSweep(sr, 0.22f, 1850.0, 180.0, 15000f, 7.5)
        SfxCueType.ARROW_WHOOSH -> filteredSweep(sr, 0.18f, 0.15f, 0.62f, 15500f, 102)
        SfxCueType.VICTORY -> noteSeq(sr, listOf(0.11f to 523.25, 0.11f to 659.25, 0.11f to 783.99, 0.36f to 1046.5), 16500f, 5.2)
        SfxCueType.REFEREE_WHISTLE -> vibratoTone(sr, 0.48f, 2650.0, 80.0, 34.0, 12500f, 3.0)
        SfxCueType.FOOTBALL_KICK -> impactThud(sr, 0.18f, 180.0, 58.0, 20000f, 0.25f, 103)
        SfxCueType.CRICKET_HIT -> burstClicks(sr, listOf(0.0f to 1.0f), 920.0, 18500f, 104)
        SfxCueType.STADIUM_ROAR -> crowdAmbience(sr, 0.85f, 0.14f, 105, rising = true)
        SfxCueType.BOXING_BELL -> chordBell(sr, 0.62f, listOf(987.8, 1975.5, 2963.0), 15500f, 4.2)

        // 11. Islamic & Political
        SfxCueType.NASHEED_HUM -> dronePad(sr, 0.95f, listOf(220.0, 277.2, 329.6, 440.0), 9200f, tremoloHz = 0.8)
        SfxCueType.WIND_CHIME -> noteSeq(sr, listOf(0.18f to 1046.5, 0.18f to 1318.5, 0.20f to 1568.0, 0.28f to 2093.0), 8800f, 5.0)
        SfxCueType.PAGE_FLIP -> filteredSweep(sr, 0.28f, 0.24f, 0.56f, 9500f, 111)
        SfxCueType.MOSQUE_AMBIENCE -> dronePad(sr, 0.92f, listOf(146.8, 220.0, 293.7), 8200f, tremoloHz = 0.6)
        SfxCueType.SOFT_ECHO_CHIME -> chordBell(sr, 0.85f, listOf(587.3, 880.0, 1174.7), 9500f, 2.8)
        SfxCueType.MEGAPHONE_FEEDBACK -> toneSweep(sr, 0.44f, 1480.0, 1760.0, 12000f, 3.0, noiseMix = 0.24f, seed = 112)
        SfxCueType.RALLY_CHANT -> crowdAmbience(sr, 0.86f, 0.16f, 113, rising = true)
        SfxCueType.DRUM_BEAT -> burstClicks(sr, listOf(0.0f to 1.0f, 0.18f to 0.7f, 0.36f to 1.0f, 0.52f to 0.85f), 110.0, 20000f, 114)
        else -> SfxSynthesizersExtra.synthesize(type, sr)
    }

    private fun filteredSweep(sr: Int, dur: Float, cStart: Float, cEnd: Float, amp: Float, seed: Int, risingEnv: Boolean = false): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        val rng = Random(seed)
        var last = 0f
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val env = if (risingEnv) (p * p) else sin(p * PI).toFloat()
            val noise = rng.nextFloat() * 2f - 1f
            val cut = (cStart + (cEnd - cStart) * p).coerceIn(0.02f, 0.95f)
            last += (noise - last) * cut
            (last * env * amp).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun toneSweep(
        sr: Int, dur: Float, fStart: Double, fEnd: Double, amp: Float, decay: Double,
        noiseMix: Float = 0f, risingEnv: Boolean = false, seed: Int = 7
    ): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        var phase = 0.0
        val rng = Random(seed)
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val freq = (fStart + (fEnd - fStart) * p).coerceAtLeast(24.0)
            phase += 2.0 * PI * freq / sr
            val env = if (risingEnv) p else exp(-p * decay).toFloat()
            val n = (rng.nextFloat() * 2f - 1f) * noiseMix
            val v = sin(phase) * (1f - noiseMix) + n
            (v * env * amp).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun impactThud(sr: Int, dur: Float, fStart: Double, fEnd: Double, amp: Float, grit: Float, seed: Int): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        var phase = 0.0
        val rng = Random(seed)
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val freq = (fStart + (fEnd - fStart) * p).coerceAtLeast(26.0)
            phase += 2.0 * PI * freq / sr
            val env = exp(-p * 6.0).toFloat()
            val noise = (rng.nextFloat() * 2f - 1f) * grit * exp(-p * 11.0).toFloat()
            val v = (sin(phase) * 0.72 + sin(phase * 1.5) * 0.28 + noise).coerceIn(-1.0, 1.0)
            (v * env * amp).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun chordBell(sr: Int, dur: Float, freqs: List<Double>, amp: Float, decay: Double): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        val phases = DoubleArray(freqs.size)
        return ShortArray(len) { i ->
            val t = i.toFloat() / sr
            val env = exp(-t * decay).toFloat()
            var sum = 0.0
            for (k in freqs.indices) {
                phases[k] += 2.0 * PI * freqs[k] / sr
                sum += sin(phases[k]) / freqs.size
            }
            (sum * env * amp).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun noteSeq(sr: Int, notes: List<Pair<Float, Double>>, amp: Float, decay: Double): ShortArray {
        val totalDur = notes.sumOf { it.first.toDouble() }.toFloat().coerceAtLeast(0.08f)
        val len = (sr * totalDur).toInt().coerceAtLeast(1)
        val out = ShortArray(len)
        var cursor = 0
        var phase = 0.0
        for ((d, f) in notes) {
            val nLen = (sr * d).toInt().coerceAtLeast(1)
            for (j in 0 until nLen) {
                val idx = cursor + j
                if (idx >= len) break
                val lt = j.toFloat() / sr
                phase += 2.0 * PI * f / sr
                val env = exp(-lt * decay).toFloat()
                val v = (sin(phase) * 0.78 + sin(phase * 2.0) * 0.22) * env
                out[idx] = (v * amp).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            cursor += nLen
        }
        return out
    }

    private fun doubleBuzz(sr: Int, dur: Float, f1: Double, f2: Double, amp: Float): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        var phase = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val active = p < 0.42f || p > 0.52f
            val freq = if (p < 0.48f) f1 else f2
            phase += 2.0 * PI * freq / sr
            val env = if (active) 0.9f else 0f
            val v = sin(phase) * 0.5 + sin(phase * 2.0) * 0.3 + sin(phase * 3.0) * 0.2
            (v * env * amp).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun burstClicks(sr: Int, hits: List<Pair<Float, Float>>, freq: Double, amp: Float, seed: Int): ShortArray {
        val dur = (hits.maxOfOrNull { it.first } ?: 0f) + 0.14f
        val len = (sr * dur).toInt().coerceAtLeast(1)
        val out = FloatArray(len)
        val rng = Random(seed)
        for ((startSec, gain) in hits) {
            val st = (startSec * sr).toInt()
            val cLen = (sr * 0.09f).toInt()
            var ph = 0.0
            for (j in 0 until cLen) {
                val idx = st + j
                if (idx >= len) break
                val lt = j.toFloat() / cLen
                ph += 2.0 * PI * (freq * (1.0 - lt * 0.4)) / sr
                val env = exp(-lt * 16.0).toFloat() * gain
                val click = (sin(ph) * 0.6 + (rng.nextFloat() * 2f - 1f) * 0.4) * env
                out[idx] += click.toFloat()
            }
        }
        return ShortArray(len) { i ->
            (out[i].coerceIn(-1f, 1f) * amp).toInt().toShort()
        }
    }

    private fun glitchBurst(sr: Int, dur: Float, seed: Int): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        val rng = Random(seed)
        var phase = 0.0
        var freq = 800.0
        return ShortArray(len) { i ->
            if (i % 420 == 0) freq = 220.0 + rng.nextDouble() * 1900.0
            phase += 2.0 * PI * freq / sr
            val env = sin((i.toFloat() / len) * PI).toFloat()
            val v = if (sin(phase) > 0) 0.65 else -0.65
            (v * env * 13000f).toInt().toShort()
        }
    }

    private fun dronePad(sr: Int, dur: Float, freqs: List<Double>, amp: Float, tremoloHz: Double, rising: Boolean = false): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        val phases = DoubleArray(freqs.size)
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            val env = (if (rising) p else sin(p * PI).toFloat()) * (0.72f + 0.28f * sin(2.0 * PI * tremoloHz * t).toFloat())
            var sum = 0.0
            for (k in freqs.indices) {
                phases[k] += 2.0 * PI * freqs[k] / sr
                sum += sin(phases[k]) / freqs.size
            }
            (sum * env * amp).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun heartbeat(sr: Int, dur: Float): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        val out = FloatArray(len)
        listOf(0.05f to 1.0f, 0.24f to 0.72f, 0.56f to 0.92f).forEach { (sec, gain) ->
            val st = (sec * sr).toInt()
            var ph = 0.0
            val bLen = (sr * 0.16f).toInt()
            for (j in 0 until bLen) {
                val idx = st + j
                if (idx >= len) break
                val lt = j.toFloat() / bLen
                ph += 2.0 * PI * (86.0 - lt * 40.0) / sr
                out[idx] += (sin(ph) * exp(-lt * 10.0) * gain).toFloat()
            }
        }
        return ShortArray(len) { (out[it].coerceIn(-1f, 1f) * 21000f).toInt().toShort() }
    }

    private fun vibratoTone(sr: Int, dur: Float, baseF: Double, vibAmp: Double, vibHz: Double, amp: Float, decay: Double, descendTo: Double? = null): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        var phase = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            val center = if (descendTo != null) baseF + (descendTo - baseF) * p else baseF
            val freq = (center + sin(2.0 * PI * vibHz * t) * vibAmp).coerceAtLeast(40.0)
            phase += 2.0 * PI * freq / sr
            val env = sin(p * PI).toFloat() * exp(-p * (decay * 0.35)).toFloat()
            (sin(phase) * env * amp).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun laughTrack(sr: Int, dur: Float, baseF: Double, seed: Int): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        val rng = Random(seed)
        var phase = 0.0
        return ShortArray(len) { i ->
            val t = i.toFloat() / sr
            val burst = (t / 0.11f).toInt()
            val lt = (t % 0.11f) / 0.11f
            val f = baseF + (burst % 3) * 70.0 + sin(lt * PI) * 125.0
            phase += 2.0 * PI * f / sr
            val env = sin(lt * PI).toFloat() * (1f - t / dur * 0.5f).coerceAtLeast(0.2f)
            val v = sin(phase) * 0.72 + (rng.nextFloat() * 2f - 1f) * 0.15
            (v * env * 14500.0).toInt().toShort()
        }
    }

    private fun rimshot(sr: Int): ShortArray {
        val hit1 = burstClicks(sr, listOf(0.0f to 1.0f, 0.14f to 0.9f), 580.0, 17000f, 57)
        val cym = filteredSweep(sr, 0.38f, 0.48f, 0.25f, 11000f, 58)
        val len = maxOf(hit1.size, (sr * 0.62f).toInt())
        return ShortArray(len) { i ->
            val a = if (i < hit1.size) hit1[i].toInt() else 0
            val cIdx = i - (sr * 0.24f).toInt()
            val b = if (cIdx in cym.indices) cym[cIdx].toInt() else 0
            (a + b).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun shatterNoise(sr: Int, dur: Float, seed: Int): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        val rng = Random(seed)
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val env = exp(-p * 5.2).toFloat()
            val sparkle = sin(i * 0.65) * 0.35 + sin(i * 1.15) * 0.25
            val v = (rng.nextFloat() * 2f - 1f) * 0.55 + sparkle
            (v.coerceIn(-1.0, 1.0) * env * 16500.0).toInt().toShort()
        }
    }

    private fun crowdAmbience(sr: Int, dur: Float, cutoff: Float, seed: Int, rising: Boolean): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        val rng = Random(seed)
        var last = 0f
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val env = if (rising) (sin(p * PI).toFloat() * (0.65f + 0.35f * p)) else sin(p * PI).toFloat()
            val mod = 0.7f + 0.3f * sin(p * 14.0).toFloat()
            last += ((rng.nextFloat() * 2f - 1f) - last) * cutoff
            (last * env * mod * 13500f).toInt().toShort()
        }
    }

    private fun applause(sr: Int, dur: Float, seed: Int): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        val rng = Random(seed)
        val out = FloatArray(len)
        repeat(26) {
            val st = rng.nextInt(0, (len * 0.9f).toInt().coerceAtLeast(1))
            val cLen = (sr * 0.035f).toInt()
            for (j in 0 until cLen) {
                val idx = st + j
                if (idx >= len) break
                val env = exp(-(j.toFloat() / cLen) * 14.0).toFloat()
                out[idx] += (rng.nextFloat() * 2f - 1f) * env * 0.42f
            }
        }
        return ShortArray(len) { (out[it].coerceIn(-1f, 1f) * 14500f).toInt().toShort() }
    }

    private fun insectChirp(sr: Int, dur: Float, freq: Double, pulseHz: Double, amp: Float): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        var ph = 0.0
        return ShortArray(len) { i ->
            val t = i.toFloat() / sr
            ph += 2.0 * PI * freq / sr
            val gate = abs(sin(PI * pulseHz * t)).toFloat()
            val env = if (gate > 0.65f) gate else 0.08f
            (sin(ph) * env * amp).toInt().toShort()
        }
    }

    private fun birdTrill(sr: Int, dur: Float, baseF: Double, seed: Int, gentle: Boolean = false): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        val rng = Random(seed)
        var ph = 0.0
        var fShift = 0.0
        return ShortArray(len) { i ->
            val t = i.toFloat() / sr
            if (i % 2400 == 0) fShift = rng.nextDouble(-320.0, 420.0)
            val freq = baseF + fShift + sin(t * 58.0) * 340.0
            ph += 2.0 * PI * freq / sr
            val pulse = abs(sin(t * 11.0)).toFloat()
            val amp = if (gentle) 7800f else 10800f
            (sin(ph) * pulse * amp).toInt().toShort()
        }
    }

    private fun crackle(sr: Int, dur: Float, seed: Int): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        val rng = Random(seed)
        var last = 0f
        return ShortArray(len) {
            val pop = if (rng.nextFloat() < 0.008f) (rng.nextFloat() * 2f - 1f) * 1.4f else 0f
            last += ((rng.nextFloat() * 2f - 1f) * 0.16f - last) * 0.18f
            ((last + pop).coerceIn(-1f, 1f) * 13000f).toInt().toShort()
        }
    }

    private fun siren(sr: Int, dur: Float, fLow: Double, fHigh: Double, hz: Float, amp: Float): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        var ph = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            val mod = (sin(2.0 * PI * hz * t) * 0.5 + 0.5)
            val freq = fLow + (fHigh - fLow) * mod
            ph += 2.0 * PI * freq / sr
            val env = sin(p * PI).toFloat()
            (sin(ph) * env * amp).toInt().toShort()
        }
    }

    private fun pulseNoise(sr: Int, dur: Float, hz: Float, amp: Float, seed: Int): ShortArray {
        val len = (sr * dur).toInt().coerceAtLeast(1)
        val rng = Random(seed)
        var last = 0f
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            val chop = 0.25f + 0.75f * abs(sin(PI * hz * t)).toFloat()
            last += ((rng.nextFloat() * 2f - 1f) - last) * 0.22f
            (last * chop * sin(p * PI).toFloat() * amp).toInt().toShort()
        }
    }
}
