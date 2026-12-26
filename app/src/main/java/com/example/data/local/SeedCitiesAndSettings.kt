package com.example.data.local

data class MuezzinInfo(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val locationAr: String,
    val audioUrl: String
)

object SeedCitiesAndSettings {

    val muezzins = listOf(
        MuezzinInfo(
            "makkah",
            "أذان المسجد الحرام",
            "Al-Masjid Al-Haram Adhan",
            "مكة المكرمة",
            "https://www.islamcan.com/audio/adhan/azan1.mp3"
        ),
        MuezzinInfo(
            "madinah",
            "أذان المسجد النبوي",
            "Al-Masjid An-Nabawi Adhan",
            "المدينة المنورة",
            "https://www.islamcan.com/audio/adhan/azan2.mp3"
        ),
        MuezzinInfo(
            "alafasy",
            "الشيخ مشاري راشد العفاسي",
            "Mishary Rashid Alafasy",
            "الكويت",
            "https://www.islamcan.com/audio/adhan/azan15.mp3"
        ),
        MuezzinInfo(
            "egypt",
            "الأذان المصري الكلاسيكي",
            "Classic Egyptian Adhan",
            "مصر",
            "https://www.islamcan.com/audio/adhan/azan20.mp3"
        ),
        MuezzinInfo(
            "aqsa",
            "أذان المسجد الأقصى",
            "Al-Aqsa Mosque Adhan",
            "القدس الشريف",
            "https://www.islamcan.com/audio/adhan/azan7.mp3"
        )
    )

    val cities: List<CityEntity> = listOf(
        // All 27 Governorates of Egypt (Default Method 5: Egyptian General Authority of Survey)
        CityEntity("cairo_eg", "القاهرة", "Cairo", "مصر", "Egypt", "EG", 30.0444, 31.2357, "Africa/Cairo", 5),
        CityEntity("giza_eg", "الجيزة", "Giza", "مصر", "Egypt", "EG", 30.0131, 31.2089, "Africa/Cairo", 5),
        CityEntity("alex_eg", "الإسكندرية", "Alexandria", "مصر", "Egypt", "EG", 31.2001, 29.9187, "Africa/Cairo", 5),
        CityEntity("qalyubia_eg", "القليوبية - بنها", "Qalyubia (Banha)", "مصر", "Egypt", "EG", 30.4660, 31.1848, "Africa/Cairo", 5),
        CityEntity("dakahlia_eg", "الدقهلية - المنصورة", "Dakahlia (Mansoura)", "مصر", "Egypt", "EG", 31.0409, 31.3785, "Africa/Cairo", 5),
        CityEntity("sharqia_eg", "الشرقية - الزقازيق", "Sharqia (Zagazig)", "مصر", "Egypt", "EG", 30.5877, 31.5020, "Africa/Cairo", 5),
        CityEntity("gharbia_eg", "الغربية - طنطا", "Gharbia (Tanta)", "مصر", "Egypt", "EG", 30.7865, 31.0004, "Africa/Cairo", 5),
        CityEntity("monufia_eg", "المنوفية - شبين الكوم", "Monufia (Shibin El Kom)", "مصر", "Egypt", "EG", 30.5586, 31.0110, "Africa/Cairo", 5),
        CityEntity("beheira_eg", "البحيرة - دمنهور", "Beheira (Damanhour)", "مصر", "Egypt", "EG", 31.0341, 30.4682, "Africa/Cairo", 5),
        CityEntity("kafr_eg", "كفر الشيخ", "Kafr El Sheikh", "مصر", "Egypt", "EG", 31.1107, 30.9388, "Africa/Cairo", 5),
        CityEntity("damietta_eg", "دمياط", "Damietta", "مصر", "Egypt", "EG", 31.4175, 31.8144, "Africa/Cairo", 5),
        CityEntity("port_said_eg", "بورسعيد", "Port Said", "مصر", "Egypt", "EG", 31.2653, 32.3019, "Africa/Cairo", 5),
        CityEntity("ismailia_eg", "الإسماعيلية", "Ismailia", "مصر", "Egypt", "EG", 30.5965, 32.2715, "Africa/Cairo", 5),
        CityEntity("suez_eg", "السويس", "Suez", "مصر", "Egypt", "EG", 29.9668, 32.5498, "Africa/Cairo", 5),
        CityEntity("faiyum_eg", "الفيوم", "Faiyum", "مصر", "Egypt", "EG", 29.3084, 30.8428, "Africa/Cairo", 5),
        CityEntity("beni_suef_eg", "بني سويف", "Beni Suef", "مصر", "Egypt", "EG", 29.0661, 31.0994, "Africa/Cairo", 5),
        CityEntity("minya_eg", "المنيا", "Minya", "مصر", "Egypt", "EG", 28.0871, 30.7618, "Africa/Cairo", 5),
        CityEntity("asyut_eg", "أسيوط", "Asyut", "مصر", "Egypt", "EG", 27.1783, 31.1859, "Africa/Cairo", 5),
        CityEntity("sohag_eg", "سوهاج", "Sohag", "مصر", "Egypt", "EG", 26.5569, 31.6948, "Africa/Cairo", 5),
        CityEntity("qena_eg", "قنا", "Qena", "مصر", "Egypt", "EG", 26.1551, 32.7160, "Africa/Cairo", 5),
        CityEntity("luxor_eg", "الأقصر", "Luxor", "مصر", "Egypt", "EG", 25.6872, 32.6396, "Africa/Cairo", 5),
        CityEntity("aswan_eg", "أسوان", "Aswan", "مصر", "Egypt", "EG", 24.0889, 32.8998, "Africa/Cairo", 5),
        CityEntity("red_sea_eg", "البحر الأحمر - الغردقة", "Red Sea (Hurghada)", "مصر", "Egypt", "EG", 27.2579, 33.8116, "Africa/Cairo", 5),
        CityEntity("new_valley_eg", "الوادي الجديد - الخارجة", "New Valley (Kharga)", "مصر", "Egypt", "EG", 25.4390, 30.5586, "Africa/Cairo", 5),
        CityEntity("matrouh_eg", "مطروح - مرسى مطروح", "Matrouh", "مصر", "Egypt", "EG", 31.3543, 27.2373, "Africa/Cairo", 5),
        CityEntity("north_sinai_eg", "شمال سيناء - العريش", "North Sinai (Arish)", "مصر", "Egypt", "EG", 31.1321, 33.8033, "Africa/Cairo", 5),
        CityEntity("south_sinai_eg", "جنوب سيناء - شرم الشيخ", "South Sinai (Sharm)", "مصر", "Egypt", "EG", 27.9158, 34.3300, "Africa/Cairo", 5),
        // Major Arab & Global Cities
        CityEntity("makkah_sa", "مكة المكرمة", "Makkah", "السعودية", "Saudi Arabia", "SA", 21.3891, 39.8579, "Asia/Riyadh", 4),
        CityEntity("madinah_sa", "المدينة المنورة", "Madinah", "السعودية", "Saudi Arabia", "SA", 24.5247, 39.5692, "Asia/Riyadh", 4),
        CityEntity("riyadh_sa", "الرياض", "Riyadh", "السعودية", "Saudi Arabia", "SA", 24.7136, 46.6753, "Asia/Riyadh", 4),
        CityEntity("jeddah_sa", "جدة", "Jeddah", "السعودية", "Saudi Arabia", "SA", 21.4858, 39.1925, "Asia/Riyadh", 4),
        CityEntity("dubai_ae", "دبي", "Dubai", "الإمارات", "UAE", "AE", 25.2048, 55.2708, "Asia/Dubai", 16),
        CityEntity("abudhabi_ae", "أبو ظبي", "Abu Dhabi", "الإمارات", "UAE", "AE", 24.4539, 54.3773, "Asia/Dubai", 16),
        CityEntity("doha_qa", "الدوحة", "Doha", "قطر", "Qatar", "QA", 25.2854, 51.5310, "Asia/Qatar", 10),
        CityEntity("kuwait_kw", "الكويت", "Kuwait City", "الكويت", "Kuwait", "KW", 29.3759, 47.9774, "Asia/Kuwait", 9),
        CityEntity("amman_jo", "عمّان", "Amman", "الأردن", "Jordan", "JO", 31.9454, 35.9284, "Asia/Amman", 3),
        CityEntity("jerusalem_ps", "القدس", "Jerusalem", "فلسطين", "Palestine", "PS", 31.7683, 35.2137, "Asia/Jerusalem", 3),
        CityEntity("baghdad_iq", "بغداد", "Baghdad", "العراق", "Iraq", "IQ", 33.3152, 44.3661, "Asia/Baghdad", 3),
        CityEntity("beirut_lb", "بيروت", "Beirut", "لبنان", "Lebanon", "LB", 33.8938, 35.5018, "Asia/Beirut", 3),
        CityEntity("damascus_sy", "دمشق", "Damascus", "سوريا", "Syria", "SY", 33.5138, 36.2765, "Asia/Damascus", 3),
        CityEntity("khartoum_sd", "الخرطوم", "Khartoum", "السودان", "Sudan", "SD", 15.5007, 32.5599, "Africa/Khartoum", 5),
        CityEntity("tripoli_ly", "طرابلس", "Tripoli", "ليبيا", "Libya", "LY", 32.8872, 13.1913, "Africa/Tripoli", 5),
        CityEntity("tunis_tn", "تونس", "Tunis", "تونس", "Tunisia", "TN", 36.8065, 10.1815, "Africa/Tunis", 3),
        CityEntity("algiers_dz", "الجزائر", "Algiers", "الجزائر", "Algeria", "DZ", 36.7538, 3.0588, "Africa/Algiers", 3),
        CityEntity("casablanca_ma", "الدار البيضاء", "Casablanca", "المغرب", "Morocco", "MA", 33.5731, -7.5898, "Africa/Casablanca", 3),
        CityEntity("istanbul_tr", "إسطنبول", "Istanbul", "تركيا", "Turkey", "TR", 41.0082, 28.9784, "Europe/Istanbul", 13),
        CityEntity("london_gb", "لندن", "London", "المملكة المتحدة", "UK", "GB", 51.5072, -0.1276, "Europe/London", 3),
        CityEntity("paris_fr", "باريس", "Paris", "فرنسا", "France", "FR", 48.8566, 2.3522, "Europe/Paris", 3),
        CityEntity("berlin_de", "برلين", "Berlin", "ألمانيا", "Germany", "DE", 52.5200, 13.4050, "Europe/Berlin", 3),
        CityEntity("nyc_us", "نيويورك", "New York", "الولايات المتحدة", "USA", "US", 40.7128, -74.0060, "America/New_York", 2),
        CityEntity("toronto_ca", "تورنتو", "Toronto", "كندا", "Canada", "CA", 43.6532, -79.3832, "America/Toronto", 2),
        CityEntity("kuala_my", "كوالالمبور", "Kuala Lumpur", "ماليزيا", "Malaysia", "MY", 3.1390, 101.6869, "Asia/Kuala_Lumpur", 11),
        CityEntity("jakarta_id", "جاكرتا", "Jakarta", "إندونيسيا", "Indonesia", "ID", -6.2088, 106.8456, "Asia/Jakarta", 11),
        CityEntity("karachi_pk", "كراتشي", "Karachi", "باكستان", "Pakistan", "PK", 24.8607, 67.0011, "Asia/Karachi", 1)
    )

    val defaultAdhanSettings: List<AdhanSettingEntity> = listOf(
        AdhanSettingEntity("fajr", "الفجر", "Fajr", mode = "adhan", muezzinId = "makkah", preReminderMinutes = 10, iqamaMinutes = 20, minuteOffset = 0, enabled = true),
        AdhanSettingEntity("sunrise", "الشروق", "Sunrise", mode = "notify", muezzinId = "makkah", preReminderMinutes = 0, iqamaMinutes = 0, minuteOffset = 0, enabled = false),
        AdhanSettingEntity("dhuhr", "الظهر", "Dhuhr", mode = "adhan", muezzinId = "makkah", preReminderMinutes = 10, iqamaMinutes = 15, minuteOffset = 0, enabled = true),
        AdhanSettingEntity("asr", "العصر", "Asr", mode = "adhan", muezzinId = "makkah", preReminderMinutes = 10, iqamaMinutes = 15, minuteOffset = 0, enabled = true),
        AdhanSettingEntity("maghrib", "المغرب", "Maghrib", mode = "adhan", muezzinId = "makkah", preReminderMinutes = 5, iqamaMinutes = 10, minuteOffset = 0, enabled = true),
        AdhanSettingEntity("isha", "العشاء", "Isha", mode = "adhan", muezzinId = "makkah", preReminderMinutes = 10, iqamaMinutes = 15, minuteOffset = 0, enabled = true)
    )

    val reciters: List<ReciterEntity> = listOf(
        ReciterEntity("ar.alafasy", "مشاري راشد العفاسي", "Mishary Alafasy", "مرتل - حفص عن عاصم", "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/"),
        ReciterEntity("ar.abdurrahmaansudais", "عبد الرحمن السديس", "Abdul Rahman Al-Sudais", "مرتل - حفص عن عاصم", "https://cdn.islamic.network/quran/audio-surah/128/ar.abdurrahmaansudais/"),
        ReciterEntity("ar.husary", "محمود خليل الحصري", "Mahmoud Khalil Al-Husary", "مرتل - حفص عن عاصم", "https://cdn.islamic.network/quran/audio-surah/128/ar.husary/"),
        ReciterEntity("ar.mahermuaiqly", "ماهر المعيقلي", "Maher Al-Muaiqly", "مرتل - حفص عن عاصم", "https://cdn.islamic.network/quran/audio-surah/128/ar.mahermuaiqly/"),
        ReciterEntity("ar.minshawi", "محمد صديق المنشاوي", "Mohamed Siddiq El-Minshawi", "مرتل - حفص عن عاصم", "https://cdn.islamic.network/quran/audio-surah/128/ar.minshawi/"),
        ReciterEntity("ar.abdulbasitmurattal", "عبد الباسط عبد الصمد", "Abdul Basit Murattal", "مرتل - حفص عن عاصم", "https://cdn.islamic.network/quran/audio-surah/128/ar.abdulbasitmurattal/")
    )

    val defaultNotificationSettings: List<NotificationSettingEntity> = listOf(
        NotificationSettingEntity("adhan", "أذان الصلاة", "Prayer Adhan", "تنبيه كامل عند دخول وقت كل صلاة", true, 0, 0),
        NotificationSettingEntity("pre_prayer", "قبل الصلاة", "Pre-Prayer Alert", "تذكير قبل دخول وقت الصلاة بـ 5-15 دقيقة", true, 0, 0),
        NotificationSettingEntity("morning_adhkar", "أذكار الصباح", "Morning Adhkar", "تذكير يومي لقراءة أذكار الصباح", true, 6, 30),
        NotificationSettingEntity("evening_adhkar", "أذكار المساء", "Evening Adhkar", "تذكير يومي لقراءة أذكار المساء", true, 16, 30),
        NotificationSettingEntity("sleep_adhkar", "أذكار النوم", "Sleep Adhkar", "تذكير قبل النوم بقراءة الأذكار", false, 22, 0),
        NotificationSettingEntity("quran_daily", "قراءة القرآن", "Daily Quran", "تذكير بورد القرآن اليومي", true, 20, 0),
        NotificationSettingEntity("istighfar", "الاستغفار", "Istighfar", "تذكير لطيف بالاستغفار والذكر", false, 14, 0),
        NotificationSettingEntity("salawat", "الصلاة على النبي", "Salawat", "تذكير بالصلاة على النبي ﷺ خاصة يوم الجمعة", true, 10, 0),
        NotificationSettingEntity("mon_thu_fast", "صيام الاثنين والخميس", "Mon & Thu Fasting", "تذكير مساء الأحد والأربعاء", false, 21, 0),
        NotificationSettingEntity("white_days", "الأيام البيض", "White Days Fasting", "تذكير بأيام ١٣ و١٤ و١٥ من كل شهر هجري", false, 20, 30),
        NotificationSettingEntity("friday_prayer", "صلاة الجمعة وسورة الكهف", "Friday & Al-Kahf", "تذكير بقراءة سورة الكهف يوم الجمعة", true, 9, 0),
        NotificationSettingEntity("qiyam", "قيام الليل", "Qiyam al-Layl", "تذكير في الثلث الأخير من الليل", false, 3, 0),
        NotificationSettingEntity("duha", "صلاة الضحى", "Duha Prayer", "تذكير بأداء صلاة الضحى", false, 9, 30),
        NotificationSettingEntity("islamic_events", "المناسبات الإسلامية", "Islamic Occasions", "تنبيه بقدوم رمضان والأعياد وعرفة وعاشوراء", true, 8, 0),
        NotificationSettingEntity("khatmah", "تذكير الختمة", "Khatmah Reminder", "تذكير بورد ختمة القرآن اليومية", true, 19, 30)
    )

    val hijriEvents: List<HijriEventEntity> = listOf(
        HijriEventEntity("new_year", "رأس السنة الهجرية", "Islamic New Year", 1, 1, "بداية العام الهجري الجديد ١ محرم."),
        HijriEventEntity("ashura", "يوم عاشوراء", "Day of Ashura", 1, 10, "يوم نجّى الله فيه موسى عليه السلام، ويُستحب صيامه مع يوم قبله أو بعده."),
        HijriEventEntity("mawlid", "المولد النبوي الشريف", "Mawlid al-Nabi", 3, 12, "ذكرى مولد النبي محمد ﷺ."),
        HijriEventEntity("ramadan_start", "أول أيام شهر رمضان", "Start of Ramadan", 9, 1, "بداية شهر الصيام والقرآن والرحمة والمغفرة."),
        HijriEventEntity("last_ten", "بداية العشر الأواخر من رمضان", "Last 10 Nights of Ramadan", 9, 21, "أفضل ليالي العام، وفيها الليالي الوترية وليلة القدر."),
        HijriEventEntity("laylat_al_qadr", "ليلة ٢٧ رمضان (وترية)", "27th Night of Ramadan", 9, 27, "إحدى الليالي الوترية المرجوة لليلة القدر."),
        HijriEventEntity("eid_fitr", "عيد الفطر المبارك", "Eid al-Fitr", 10, 1, "يوم فرحة المسلمين بتمام صيام شهر رمضان."),
        HijriEventEntity("dhul_hijjah_10", "أوائل ذي الحجة", "First 10 Days of Dhu al-Hijjah", 12, 1, "أيام مباركات العمل الصالح فيها أحب إلى الله."),
        HijriEventEntity("arafah", "يوم عرفة", "Day of Arafah", 12, 9, "أعظم أيام السنة، وصيامه لغير الحاج يكفر سنتين بإذن الله."),
        HijriEventEntity("eid_adha", "عيد الأضحى المبارك", "Eid al-Adha", 12, 10, "عيد الأضحى وتُشرع فيه الأضحية والتكبير.")
    )
}
