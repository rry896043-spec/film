package com.example.data.local

import com.example.data.model.MediaItem
import com.example.data.model.MediaType

/**
 * Curated offline-ready catalog with real TMDB IDs so all preserved external streaming
 * servers (vidsrc.me, vidsrc.to, multiembed.mov) and Arabic/English search work immediately
 * even before a TMDB API key is configured.
 */
object CuratedCatalog {

    val allGenres = listOf(
        "أكشن", "دراما", "كوميدي", "رعب", "إثارة", "خيال علمي", "جريمة", "مغامرة", "رومانسي", "تاريخي", "غموض"
    )

    val searchSuggestions = listOf(
        "كيرة والجن",
        "Dune",
        "الفيل الأزرق",
        "Oppenheimer",
        "الحشاشين",
        "Breaking Bad",
        "ولاد رزق",
        "Inception",
        "جعفر العمدة",
        "Interstellar"
    )

    val items: List<MediaItem> = listOf(
        MediaItem(
            id = 693134,
            title = "كثيب: الجزء الثاني",
            originalTitle = "Dune: Part Two",
            overview = "يتحد بول أتريديس مع تشاني والفريمن في رحلة انتقام مصيرية ضد المتآمرين الذين دمروا عائلته، ويواجه خياراً بين حب حياته ومصير الكون المعروف.",
            posterPath = "/1pdfLvkbY9ohJlCjQH2CZjjYVvJ.jpg",
            backdropPath = "/xOMo8BRK7PfcJv9JCnx7s5hj0PX.jpg",
            rating = 8.4,
            releaseDate = "2024-02-27",
            mediaType = MediaType.MOVIE,
            genres = listOf("خيال علمي", "مغامرة", "دراما"),
            country = "الولايات المتحدة",
            durationMinutes = 166,
            director = "Denis Villeneuve",
            categoryTags = setOf("featured", "trending", "popular_movies", "recommended", "recent")
        ),
        MediaItem(
            id = 872585,
            title = "أوبنهايمر",
            originalTitle = "Oppenheimer",
            overview = "قصة العالم الفيزيائي الأمريكي جيه روبرت أوبنهايمر ودوره المحوري في تطوير القنبلة الذرية وما تبع ذلك من صراعات أخلاقية وسياسية غيّرت وجه التاريخ.",
            posterPath = "/8Gxv8gSFCU0XGDykEGv7zR1n2ua.jpg",
            backdropPath = "/fm6KqXpk3M2HVveHwCrBSSBaO0V.jpg",
            rating = 8.1,
            releaseDate = "2023-07-19",
            mediaType = MediaType.MOVIE,
            genres = listOf("دراما", "تاريخي"),
            country = "الولايات المتحدة",
            durationMinutes = 181,
            director = "Christopher Nolan",
            categoryTags = setOf("featured", "trending", "popular_movies", "recommended")
        ),
        MediaItem(
            id = 558449,
            title = "المجالد 2",
            originalTitle = "Gladiator II",
            overview = "بعد سنوات من مشاهدته لمقتل البطل مكسيموس، يُجبر لوشيوس على دخول الكولوسيوم بعد غزو منزله من قِبل أباطرة روما الطغاة لاستعادة مجد الإمبراطورية.",
            posterPath = "/2cxhvwyEwRlysAmRH4iodkvo0z5.jpg",
            backdropPath = "/euYIwmwkmz95mnXvufEmbL6ovhZ.jpg",
            rating = 7.2,
            releaseDate = "2024-11-13",
            mediaType = MediaType.MOVIE,
            genres = listOf("أكشن", "مغامرة", "دراما"),
            country = "المملكة المتحدة",
            durationMinutes = 148,
            director = "Ridley Scott",
            categoryTags = setOf("featured", "trending", "popular_movies", "recent")
        ),
        MediaItem(
            id = 912649,
            title = "فينوم: الرقصة الأخيرة",
            originalTitle = "Venom: The Last Dance",
            overview = "إيدي وفينوم في حالة فرار مطاردين من كلا عالميهما، ما يجبر الثنائي على اتخاذ قرار مدمر يسدل الستار على رقصتهما الأخيرة معاً.",
            posterPath = "/aosm8NMQ3UyoBVpSxyimorCQykC.jpg",
            backdropPath = "/3V4kLQg0kSqPLctI5ziYWabAZYF.jpg",
            rating = 6.8,
            releaseDate = "2024-10-22",
            mediaType = MediaType.MOVIE,
            genres = listOf("أكشن", "خيال علمي", "مغامرة"),
            country = "الولايات المتحدة",
            durationMinutes = 109,
            categoryTags = setOf("trending", "popular_movies", "recent")
        ),
        MediaItem(
            id = 157336,
            title = "بين النجوم",
            originalTitle = "Interstellar",
            overview = "ينطلق فريق من المستكشفين عبر ثقب دودي في الفضاء في محاولة جريئة لضمان بقاء البشرية وإيجاد كوكب جديد يصلح للحياة.",
            posterPath = "/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg",
            backdropPath = "/rAiYTfKGqDCRIIqo664sY9XZIvQ.jpg",
            rating = 8.4,
            releaseDate = "2014-11-05",
            mediaType = MediaType.MOVIE,
            genres = listOf("خيال علمي", "دراما", "مغامرة"),
            country = "الولايات المتحدة",
            durationMinutes = 169,
            director = "Christopher Nolan",
            categoryTags = setOf("trending", "popular_movies", "recommended")
        ),
        MediaItem(
            id = 27205,
            title = "استهلال",
            originalTitle = "Inception",
            overview = "سارق محترف يتسلل إلى أحلام الآخرين لسرقة الأسرار التجارية، يُكلف بمهمة مستحيلة هي زرع فكرة جديدة داخل عقل رجل أعمال.",
            posterPath = "/oYuLEt3zVCKq57qu2F8dT7NIa6f.jpg",
            backdropPath = "/8ZTVqvKDQ8emSGUEMjsS4yHAwrp.jpg",
            rating = 8.4,
            releaseDate = "2010-07-15",
            mediaType = MediaType.MOVIE,
            genres = listOf("أكشن", "خيال علمي", "إثارة"),
            country = "الولايات المتحدة",
            durationMinutes = 148,
            director = "Christopher Nolan",
            categoryTags = setOf("trending", "popular_movies", "recommended")
        ),
        MediaItem(
            id = 155,
            title = "فارس الظلام",
            originalTitle = "The Dark Knight",
            overview = "عندما يظهر الجوكر ليغرق مدينة جوثام في الفوضى، يواجه باتمان أصعب اختبار نفسي وأخلاقي لمحاربة الظلم وحماية المدينة.",
            posterPath = "/qJ2tW6WMUDux911r6m7haRef0WH.jpg",
            backdropPath = "/nMKdUUepR0i5zn0y1T4CsSB5chy.jpg",
            rating = 8.5,
            releaseDate = "2008-07-16",
            mediaType = MediaType.MOVIE,
            genres = listOf("دراما", "أكشن", "جريمة"),
            country = "الولايات المتحدة",
            durationMinutes = 152,
            director = "Christopher Nolan",
            categoryTags = setOf("popular_movies", "recommended")
        ),
        // Arabic & Egyptian Movies
        MediaItem(
            id = 700848,
            title = "كيرة والجن",
            originalTitle = "Kira & El Gin",
            overview = "ملحمة تاريخية مصرية تستعرض نضال المقاومة الشعبية ضد الاحتلال عام 1919 من خلال تحالف غير متوقع بين الطبيب أحمد عبد الحي كيرة وعبد القادر الجن.",
            posterPath = "/uT6sB8tX7pL2k9G6bY6vF0N8Y6j.jpg",
            backdropPath = "/uT6sB8tX7pL2k9G6bY6vF0N8Y6j.jpg",
            rating = 7.9,
            releaseDate = "2022-06-30",
            mediaType = MediaType.MOVIE,
            genres = listOf("تاريخي", "أكشن", "دراما"),
            country = "مصر",
            durationMinutes = 165,
            director = "مروان حامد",
            categoryTags = setOf("featured", "arabic_movies", "egyptian_movies", "trending", "recent")
        ),
        MediaItem(
            id = 289012,
            title = "الفيل الأزرق",
            originalTitle = "The Blue Elephant",
            overview = "يعود الطبيب النفسي يحيى إلى مستشفى العباسية بعد غياب خمس سنوات ليجد نفسه أمام حالة صديقه القديم التي تجرّه إلى عالم من الغموض والأسرار.",
            posterPath = "/gC1gL6Q1r6s8v2W8rX5P1aA1fN2.jpg",
            backdropPath = null,
            rating = 8.0,
            releaseDate = "2014-07-28",
            mediaType = MediaType.MOVIE,
            genres = listOf("رعب", "غموض", "إثارة", "دراما"),
            country = "مصر",
            durationMinutes = 170,
            director = "مروان حامد",
            categoryTags = setOf("arabic_movies", "egyptian_movies", "recommended")
        ),
        MediaItem(
            id = 617639,
            title = "الفيل الأزرق 2",
            originalTitle = "The Blue Elephant 2",
            overview = "بعد زواج يحيى ولبنى، يبدأ تحدٍ جديد حين يُستدعى لمقابلة مريضة جديدة في قسم الحالات الخطرة تهدد حياته وحياة أسرته.",
            posterPath = null,
            backdropPath = null,
            rating = 7.8,
            releaseDate = "2019-07-25",
            mediaType = MediaType.MOVIE,
            genres = listOf("رعب", "غموض", "إثارة", "دراما"),
            country = "مصر",
            durationMinutes = 130,
            director = "مروان حامد",
            categoryTags = setOf("arabic_movies", "egyptian_movies", "recent")
        ),
        MediaItem(
            id = 351044,
            title = "ولاد رزق",
            originalTitle = "Sons of Rizk",
            overview = "أربعة أشقاء يتحدون لتنفيذ عمليات إجرامية معقدة قبل أن تقودهم الخيانة وصراعاتهم الشخصية إلى مواجهة مصيرية.",
            posterPath = null,
            backdropPath = null,
            rating = 7.5,
            releaseDate = "2015-07-16",
            mediaType = MediaType.MOVIE,
            genres = listOf("أكشن", "جريمة", "دراما"),
            country = "مصر",
            durationMinutes = 104,
            director = "طارق العريان",
            categoryTags = setOf("arabic_movies", "egyptian_movies", "popular_movies")
        ),
        MediaItem(
            id = 1179831,
            title = "ولاد رزق 3: القاضية",
            originalTitle = "Sons of Rizk 3",
            overview = "يعود الإخوة رزق بعد سنوات من الانفصال لتنفيذ عملية استثنائية كبرى تغير مصيرهم إلى الأبد وتعيد إشعال المنافسة.",
            posterPath = null,
            backdropPath = null,
            rating = 7.9,
            releaseDate = "2024-06-12",
            mediaType = MediaType.MOVIE,
            genres = listOf("أكشن", "جريمة", "إثارة"),
            country = "مصر",
            durationMinutes = 128,
            director = "طارق العريان",
            categoryTags = setOf("featured", "arabic_movies", "egyptian_movies", "recent", "trending")
        ),
        MediaItem(
            id = 519182,
            title = "أنا الحقير 4",
            originalTitle = "Despicable Me 4",
            overview = "غرو وعائلته يواجهون خصماً جديداً ومغامرة كوميدية مليئة بالمطاردات والمواقف الطريفة مع المينيونز.",
            posterPath = "/wWba3TaojhK7NdycRhoQpsG0FaH.jpg",
            backdropPath = "/lgkPzcOSnTvjeMnuFzozRO5HHw1.jpg",
            rating = 7.1,
            releaseDate = "2024-06-20",
            mediaType = MediaType.MOVIE,
            genres = listOf("كوميدي", "مغامرة"),
            country = "الولايات المتحدة",
            durationMinutes = 94,
            categoryTags = setOf("recent", "popular_movies")
        ),
        // Series (International + Arabic)
        MediaItem(
            id = 1396,
            title = "اختلال ضال",
            originalTitle = "Breaking Bad",
            overview = "مدرس كيمياء في المرحلة الثانوية يكتشف إصابته بالسرطان، فيتحول إلى عالم الجريمة لتأمين مستقبل عائلته المالي في رحلة درامية أسطورية.",
            posterPath = "/ztkUQFLlC19CCMYHW9o1zWhJRNq.jpg",
            backdropPath = "/tsRy63Mu5cu8etL1X7ZLyf7UP1M.jpg",
            rating = 8.9,
            releaseDate = "2008-01-20",
            mediaType = MediaType.TV,
            genres = listOf("دراما", "جريمة", "إثارة"),
            country = "الولايات المتحدة",
            durationMinutes = 47,
            categoryTags = setOf("featured", "trending", "popular_series", "recommended")
        ),
        MediaItem(
            id = 66732,
            title = "أشياء غريبة",
            originalTitle = "Stranger Things",
            overview = "بعد اختفاء فتى صغير في بلدة هادئة، تتكشف سلسلة من التجارب السرية والقوى الخارقة التي تقلب حياة السكان رأساً على عقب.",
            posterPath = "/49WJfeN0moxb9IPfGn8AIqMGskD.jpg",
            backdropPath = "/56v2KjBlU4XaOv9rVYEQypROD7P.jpg",
            rating = 8.6,
            releaseDate = "2016-07-15",
            mediaType = MediaType.TV,
            genres = listOf("خيال علمي", "غموض", "دراما"),
            country = "الولايات المتحدة",
            durationMinutes = 51,
            categoryTags = setOf("trending", "popular_series", "recommended")
        ),
        MediaItem(
            id = 60574,
            title = "بيكي بلايندرز",
            originalTitle = "Peaky Blinders",
            overview = "ملحمة عائلة شيلبي في مدينة برمنغهام بعد الحرب العالمية الأولى وصعود توماس شيلبي في عالم الجريمة والسياسة البريطانية.",
            posterPath = "/vUUqzWa2LnHIVqkaKVlVGkVcZIW.jpg",
            backdropPath = "/wiE9doxiLwq3WCGamDIOb2PqBqc.jpg",
            rating = 8.5,
            releaseDate = "2013-09-12",
            mediaType = MediaType.TV,
            genres = listOf("جريمة", "دراما"),
            country = "المملكة المتحدة",
            durationMinutes = 58,
            categoryTags = setOf("trending", "popular_series", "recommended")
        ),
        MediaItem(
            id = 93405,
            title = "لعبة الحبار",
            originalTitle = "Squid Game",
            overview = "مئات المتسابقين المثقلين بالديون يقبلون دعوة غامضة للمشاركة في ألعاب أطفال مميتة للفوز بجائزة مالية خيالية.",
            posterPath = "/dDlEmu3EZ0Pgg93K2SVNLCjCSvE.jpg",
            backdropPath = "/2meX1nMdScFOoV4370rqHWKmXhY.jpg",
            rating = 7.8,
            releaseDate = "2021-09-17",
            mediaType = MediaType.TV,
            genres = listOf("إثارة", "دراما", "أكشن"),
            country = "كوريا الجنوبية",
            durationMinutes = 54,
            categoryTags = setOf("trending", "popular_series", "recent")
        ),
        MediaItem(
            id = 235484,
            title = "الحشاشين",
            originalTitle = "The Assassins",
            overview = "دراما تاريخية عربية ضخمة تروي قصة حسن الصباح وصعود طائفة الحشاشين في قلعة آلموت وصراعاتها مع القوى الكبرى في القرن الحادي عشر.",
            posterPath = null,
            backdropPath = null,
            rating = 8.4,
            releaseDate = "2024-03-11",
            mediaType = MediaType.TV,
            genres = listOf("تاريخي", "دراما", "إثارة"),
            country = "مصر",
            durationMinutes = 48,
            director = "بيتر ميمي",
            categoryTags = setOf("arabic_series", "popular_series", "recent", "trending")
        ),
        MediaItem(
            id = 219024,
            title = "جعفر العمدة",
            originalTitle = "Gaafar El Omda",
            overview = "رحلة درامية مشوقة لرجل أعمال في حي السيدة زينب يبحث طوال تسعة عشر عاماً عن ابنه المختطف وسط تشابكات عائلية واجتماعية.",
            posterPath = null,
            backdropPath = null,
            rating = 7.7,
            releaseDate = "2023-03-23",
            mediaType = MediaType.TV,
            genres = listOf("دراما", "إثارة"),
            country = "مصر",
            durationMinutes = 45,
            director = "محمد سامي",
            categoryTags = setOf("arabic_series", "popular_series")
        ),
        MediaItem(
            id = 101342,
            title = "الاختيار",
            originalTitle = "The Choice",
            overview = "مسلسل درامي مصري يستعرض بطولات وتضحيات في مواجهة التحديات الأمنية والوطنية في أحداث واقعية مشوقة.",
            posterPath = null,
            backdropPath = null,
            rating = 8.3,
            releaseDate = "2020-04-24",
            mediaType = MediaType.TV,
            genres = listOf("دراما", "أكشن", "تاريخي"),
            country = "مصر",
            durationMinutes = 44,
            categoryTags = setOf("arabic_series", "recommended")
        ),
        // Horror & Comedy Movies (TMDB-native IDs)
        MediaItem(
            id = 447332,
            title = "مكان هادئ",
            originalTitle = "A Quiet Place",
            overview = "عائلة تضطر للعيش في صمت مطبق للاختباء من مخلوقات غريبة تصطاد عبر الصوت وحده.",
            posterPath = "/nAU74GmpUk7t5iklEp3bufwDq4n.jpg",
            backdropPath = "/roYyPiQDQKmIKUEhO912693tSja.jpg",
            rating = 7.4,
            releaseDate = "2018-04-03",
            mediaType = MediaType.MOVIE,
            genres = listOf("رعب", "إثارة", "دراما"),
            country = "الولايات المتحدة",
            durationMinutes = 90,
            categoryTags = setOf("popular_movies", "recommended")
        ),
        MediaItem(
            id = 138843,
            title = "الشعوذة",
            originalTitle = "The Conjuring",
            overview = "محققان في الظواهر الخارقة يسعيان لإنقاذ عائلة تتعرض لحضور مظلم ومخيف داخل منزل ريفي معزول.",
            posterPath = "/wVYREutTvI2tmxr6ujrHT704wGF.jpg",
            backdropPath = "/vP8e3t497k1o2c0A6D42d7hV2aQ.jpg",
            rating = 7.5,
            releaseDate = "2013-07-18",
            mediaType = MediaType.MOVIE,
            genres = listOf("رعب", "غموض", "إثارة"),
            country = "الولايات المتحدة",
            durationMinutes = 112,
            categoryTags = setOf("popular_movies", "recommended")
        ),
        MediaItem(
            id = 419430,
            title = "اخرج",
            originalTitle = "Get Out",
            overview = "زيارة شاب لعائلة صديقته في الريف تتحول تدريجياً إلى كابوس نفسي مرعب مليء بالأسرار المظلمة.",
            posterPath = "/tFXcEccSQMf3lfhfXKSU9iRBpa3.jpg",
            backdropPath = "/bBQHALHRAaaORlpnN7f3rJ5o6N3.jpg",
            rating = 7.6,
            releaseDate = "2017-02-24",
            mediaType = MediaType.MOVIE,
            genres = listOf("رعب", "غموض", "إثارة"),
            country = "الولايات المتحدة",
            durationMinutes = 104,
            categoryTags = setOf("popular_movies", "recommended")
        ),
        MediaItem(
            id = 18785,
            title = "صداع الكحول",
            originalTitle = "The Hangover",
            overview = "ثلاثة أصدقاء يستيقظون في لاس فيغاس دون أي ذكرى لليلة السابقة وعليهم العثور على العريس المفقود قبل الزفاف.",
            posterPath = "/uluhlXubGu1VxU63X9VHCLWDAYP.jpg",
            backdropPath = "/9g5t6J2L8b2cH6i6j9C9W6z8G5J.jpg",
            rating = 7.3,
            releaseDate = "2009-06-05",
            mediaType = MediaType.MOVIE,
            genres = listOf("كوميدي"),
            country = "الولايات المتحدة",
            durationMinutes = 100,
            categoryTags = setOf("popular_movies")
        ),
        MediaItem(
            id = 533535,
            title = "ديدبول وولفرين",
            originalTitle = "Deadpool & Wolverine",
            overview = "ينطلق ديدبول في مغامرة أكشن كوميدية صاخبة برفقة ولفرين لإنقاذ عالمه من تهديد وجودي غير متوقع.",
            posterPath = "/8cdWjvZQUExUUTzyp4t6EDMubfO.jpg",
            backdropPath = "/yDHYTfA3R0jFYba16jBB1ef8oIt.jpg",
            rating = 7.7,
            releaseDate = "2024-07-24",
            mediaType = MediaType.MOVIE,
            genres = listOf("أكشن", "كوميدي", "خيال علمي"),
            country = "الولايات المتحدة",
            durationMinutes = 128,
            categoryTags = setOf("trending", "popular_movies", "recent")
        ),
        // Horror & Comedy Series (TMDB-native IDs)
        MediaItem(
            id = 1402,
            title = "الموتى السائرون",
            originalTitle = "The Walking Dead",
            overview = "مجموعة من الناجين بقيادة ضابط شرطة تقاتل للبقاء على قيد الحياة في عالم اجتاحته جحافل الموتى الأحياء.",
            posterPath = "/n7PVu0hB2A2aX3J5c1M7k1X4o9F.jpg",
            backdropPath = "/wXXaPMGrv96IKH8R1T2u4q0p7S9.jpg",
            rating = 8.1,
            releaseDate = "2010-10-31",
            mediaType = MediaType.TV,
            genres = listOf("رعب", "دراما", "أكشن"),
            country = "الولايات المتحدة",
            durationMinutes = 44,
            categoryTags = setOf("popular_series", "trending")
        ),
        MediaItem(
            id = 72844,
            title = "مطاردة منزل هيل",
            originalTitle = "The Haunting of Hill House",
            overview = "أشقاء يجتمعون مجدداً بعد مأساة عائلية لمواجهة أشباح الماضي والذكريات المروعة من منزل طفولتهم.",
            posterPath = "/38PkhB1p9Q4y9sF6z0L4fJ2mK6H.jpg",
            backdropPath = "/8C7M2eN4k9r1vL6y0P8jQ5wR2T4.jpg",
            rating = 8.1,
            releaseDate = "2018-10-12",
            mediaType = MediaType.TV,
            genres = listOf("رعب", "دراما", "غموض"),
            country = "الولايات المتحدة",
            durationMinutes = 57,
            categoryTags = setOf("popular_series", "recommended")
        ),
        MediaItem(
            id = 119051,
            title = "وينزداي",
            originalTitle = "Wednesday",
            overview = "تحاول وينزداي آدامز إتقان قدراتها الغامضة وحل سلسلة جرائم غريبة في أكاديمية نيفرمور بأسلوب كوميدي مظلم.",
            posterPath = "/9PFonBhy4cQy7Jz20NpMygczOkv.jpg",
            backdropPath = "/iHSwvRVsRyxpX7FE7GbviaDvgGZ.jpg",
            rating = 8.4,
            releaseDate = "2022-11-23",
            mediaType = MediaType.TV,
            genres = listOf("كوميدي", "رعب", "غموض"),
            country = "الولايات المتحدة",
            durationMinutes = 50,
            categoryTags = setOf("popular_series", "trending", "recommended")
        ),
        MediaItem(
            id = 1668,
            title = "فريندز",
            originalTitle = "Friends",
            overview = "ستة أصدقاء في نيويورك يعيشون مواقف كوميدية وحياتية لا تُنسى عبر عشر سنوات من الصداقة والضحك.",
            posterPath = "/2koX1xLkpTQM4IZebYvKysFW1Nh.jpg",
            backdropPath = "/l0qVZIpXtIo7km9u5Yqh0nKPOr5.jpg",
            rating = 8.4,
            releaseDate = "1994-09-22",
            mediaType = MediaType.TV,
            genres = listOf("كوميدي", "دراما"),
            country = "الولايات المتحدة",
            durationMinutes = 22,
            categoryTags = setOf("popular_series", "recommended")
        ),
        MediaItem(
            id = 2316,
            title = "المكتب",
            originalTitle = "The Office",
            overview = "كوميديا ساخرة ترصد اليوميات الطريفة لموظفي شركة ورق تقليدية يديرها مدير غريب الأطوار.",
            posterPath = "/7DJKHzAi83BmQrWLrYYOqcoKfhR.jpg",
            backdropPath = "/vNpuAxGTl9HsUbHqam3E9CzqCvX.jpg",
            rating = 8.6,
            releaseDate = "2005-03-24",
            mediaType = MediaType.TV,
            genres = listOf("كوميدي"),
            country = "الولايات المتحدة",
            durationMinutes = 22,
            categoryTags = setOf("popular_series")
        )
    )

    val featuredActors: List<com.example.data.model.CastMember> = listOf(
        com.example.data.model.CastMember(10001, "كريم عبد العزيز", "أحمد كيرة / يحيى", null, 98.5),
        com.example.data.model.CastMember(10002, "أحمد عز", "عبد القادر الجن / رضا", null, 96.2),
        com.example.data.model.CastMember(1190668, "Timothée Chalamet", "Paul Atreides", "/BE2sdjpgsa2rNTFa66f7upkaOP.jpg", 94.0),
        com.example.data.model.CastMember(2037, "Cillian Murphy", "J. Robert Oppenheimer / Thomas Shelby", "/dm6V24NjjvjMiCtbMkc8Y2WPm2e.jpg", 93.4),
        com.example.data.model.CastMember(17419, "Bryan Cranston", "Walter White", "/aGSvB6uU4M9mP1c0L6h9Y1e8f8K.jpg", 91.2),
        com.example.data.model.CastMember(6193, "Leonardo DiCaprio", "Dom Cobb", "/wo2hJpn04vbtmh0B9utCFdsQhxM.jpg", 95.1),
        com.example.data.model.CastMember(3894, "Christian Bale", "Bruce Wayne / Batman", "/qCpZn2e3dimwbryLnqxZuI88PTi.jpg", 92.0),
        com.example.data.model.CastMember(10003, "كريم محمود عبد العزيز", "حسن الصباح", null, 90.4),
        com.example.data.model.CastMember(10004, "محمد رمضان", "جعفر العمدة", null, 94.8),
        com.example.data.model.CastMember(10297, "Matthew McConaughey", "Cooper", "/e9ZHRY5ShaftL2o2bG4A0hK6nT8.jpg", 89.7),
        com.example.data.model.CastMember(505710, "Zendaya", "Chani", "/3WdOloKpoaGav9uF9mH9zF1s7kR.jpg", 92.6)
    )

    private val mediaToActorIds: Map<Int, List<Int>> = mapOf(
        693134 to listOf(1190668, 505710),
        872585 to listOf(2037),
        558449 to listOf(1190668),
        157336 to listOf(10297),
        27205 to listOf(6193, 2037),
        155 to listOf(3894, 2037),
        700848 to listOf(10001, 10002),
        289012 to listOf(10001),
        617639 to listOf(10001),
        351044 to listOf(10002),
        1179831 to listOf(10002),
        1396 to listOf(17419),
        60574 to listOf(2037),
        235484 to listOf(10003, 10001),
        219024 to listOf(10004),
        101342 to listOf(10001, 10002)
    )

    private val actorBios: Map<Int, String> = mapOf(
        10001 to "نجم مصري بارز قدم العديد من أنجح الأفلام والمسلسلات العربية منها كيرة والجن والفيل الأزرق والاختيار.",
        10002 to "ممثل مصري متميز اشتهر بأدوار الأكشن والدراما في سلسلة ولاد رزق وفيلم كيرة والجن.",
        1190668 to "ممثل أمريكي-فرنسي اشتهر ببطولة فيلم Dune: Part Two وأعمال درامية عالمية حصدت إشادة النقاد.",
        2037 to "ممثل أيرلندي حائز على الأوسكار عن دوره في Oppenheimer وبطل مسلسل Peaky Blinders.",
        17419 to "ممثل أمريكي شهير بدوره الأيقوني والتر وايت في مسلسل Breaking Bad.",
        6193 to "نجم هوليوود حائز على الأوسكار وبطل فيلم Inception ومجموعة من أعظم أفلام السينما.",
        3894 to "ممثل بريطاني حائز على الأوسكار اشتهر بدور باتمان في ثلاثية The Dark Knight.",
        10003 to "ممثل مصري متميز قدم أدواراً درامية وكوميدية وتاريخية ناجحة في السينما والتلفزيون.",
        10004 to "ممثل ومغني مصري حقق نجاحات جماهيرية ضخمة أبرزها مسلسل جعفر العمدة.",
        10297 to "ممثل أمريكي حائز على الأوسكار وبطل فيلم الخيال العلمي Interstellar.",
        505710 to "ممثلة ومغنية أمريكية بارزة شاركت في بطولة Dune: Part Two."
    )

    fun castForMedia(mediaId: Int): List<com.example.data.model.CastMember> {
        val ids = mediaToActorIds[mediaId]
        return if (!ids.isNullOrEmpty()) {
            ids.mapNotNull { aid -> featuredActors.firstOrNull { it.id == aid } }
        } else {
            featuredActors.take(4)
        }
    }

    fun bioForActor(actorId: Int): String {
        return actorBios[actorId] ?: "فنان متميز شارك في مجموعة من أبرز الأعمال السينمائية والتلفزيونية على منصة NEGM MOVIES VIP."
    }

    fun creditsForActor(actorId: Int): List<MediaItem> {
        val matchedMediaIds = mediaToActorIds.filterValues { actorId in it }.keys
        return items.filter { it.id in matchedMediaIds }.ifEmpty { items.take(4) }
    }
}
