package com.example.data.local

import com.example.data.model.Lullaby
import com.example.data.model.VoiceProfile
import com.example.data.model.VoiceSourceType

object LullabySeedData {
    val defaultVoices = listOf(
        VoiceProfile(
            id = "mock_voice_mother_preset",
            name = "صدای مامان (نمونه)",
            roleLabel = "مادر",
            sourceType = VoiceSourceType.PRESET.storageValue,
            sampleFilePath = null,
            durationMs = 18_000L,
            pitchFactor = 1.04f,
            createdAt = 1_700_000_001_000L,
            isPreset = true,
        ),
        VoiceProfile(
            id = "mock_voice_grandmother_preset",
            name = "صدای مامان‌بزرگ (نمونه)",
            roleLabel = "مادربزرگ",
            sourceType = VoiceSourceType.PRESET.storageValue,
            sampleFilePath = null,
            durationMs = 22_000L,
            pitchFactor = 0.88f,
            createdAt = 1_700_000_000_000L,
            isPreset = true,
        ),
    )

    val defaultLullabies = listOf(
        Lullaby(
            id = "lullaby_gole_pooneh",
            title = "لالا لالا گل پونه",
            subtitle = "لالایی محبوب و آرام ایرانی",
            melodySeed = 0,
            isCustom = false,
            createdAt = 1_700_000_000_000L,
            lyrics = """
لالا لالا گل پونه
بابات رفته گلستونه
گلِ بابونه آورده
که رنگش مثل بارونه

لالا لالا گل پونه
کبوتر تویِ میدونه
خبر آورده از صحرا
بهار اومد به این خونه

لالا لالا عزیزِ من
گلِ خوشبو و ریزِ من
ببند چشم‌های قشنگت رو
بشو آروم و خوب و خوش‌خواب
            """.trimIndent(),
        ),
        Lullaby(
            id = "lullaby_gole_laleh",
            title = "لالا لالا گل لاله",
            subtitle = "نوای کهن برای خواب آرام کودک",
            melodySeed = 1,
            isCustom = false,
            createdAt = 1_700_000_001_000L,
            lyrics = """
لالا لالا گل لاله
پلنگ در کوه می‌ناله
پلنگم در کمین باشه
عزیزم خواب شیرین باشه

لالا لالا گلِ نرگس
نمی‌گیره دلم هرگز
تو که پیشم نشستی باز
با اون لبخند و اون آغوش

لالا لالا بخواب آروم
ستاره اومده آروم
کشیده رویِ بامِ ما
یه چادر از شبِ آسمون
            """.trimIndent(),
        ),
        Lullaby(
            id = "lullaby_gole_zireh",
            title = "لالا لالا گل زیره",
            subtitle = "لالایی شیرین و قدیمی مادربزرگ‌ها",
            melodySeed = 2,
            isCustom = false,
            createdAt = 1_700_000_002_000L,
            lyrics = """
لالا لالا گل زیره
بچه‌م آروم خوابش می‌گیره
اگه دیرتر بخوابی تو
ستاره از شب می‌ره

لالا لالا گلِ بادوم
سحر نزدیکه و آروم
بخواب تا صبحِ فردا باز
ببینیم رویِ خورشید رو

لالا لالا گلِ مریم
تو هستی نازِ این خونه
ببند چشمت رو جونِ من
شب از راه اومده آروم
            """.trimIndent(),
        ),
        Lullaby(
            id = "lullaby_gole_shabboo",
            title = "لالا لالا گل شب‌بو",
            subtitle = "آرامش‌بخش با عطر شب‌های مهتابی",
            melodySeed = 3,
            isCustom = false,
            createdAt = 1_700_000_003_000L,
            lyrics = """
لالا لالا گلِ شب‌بو
بیا ای خوابِ خوش‌آهو
بشو هم‌صحبتِ کودکم
تا صبحِ روشن و خوشرو

لالا لالا گلِ گندم
چراغِ خونه رو روشن کن
مهتاب اومده سرِ ایوون
تا لالایی بخونه آروم
            """.trimIndent(),
        ),
        Lullaby(
            id = "lullaby_gole_pesteh",
            title = "لالا لالا گل پسته",
            subtitle = "لالایی لطیف محلی برای دل‌های کوچک",
            melodySeed = 4,
            isCustom = false,
            createdAt = 1_700_000_004_000L,
            lyrics = """
لالا لالا گلِ پسته
چرا چشمِ تو وا هسته؟
بخواب ای نورِ چشمِ من
که شب‌گرد و هوا خسته

لالا لالا گلِ فندق
تو هستی جانِ این خونه
ببند پلکِ قشنگت رو
لالا لالا گلِ پونه
            """.trimIndent(),
        ),
    )
}
