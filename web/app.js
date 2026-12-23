(() => {
  "use strict";

  const TMDB_IMG = "https://image.tmdb.org/t/p/w500";
  const TMDB_BACKDROP = "https://image.tmdb.org/t/p/w1280";
  const DEFAULT_TMDB_KEY = "108786103b4b14c7a0880d768bc9f865";
  const THEME_LABELS = { ruby: "أحمر ياقوتي", gold: "ذهبي منتصف الليل", emerald: "أخضر زمردي" };

  const DEFAULT_INTENTS = {
    types: {
      movie: ["فيلم", "فلم", "افلام", "أفلام", "movie", "movies", "film"],
      tv: ["مسلسل", "مسلسلات", "series", "show", "tv"]
    },
    regions: [
      { key: "eg", label: "مصري", country: "EG", lang: "ar", keywords: ["مصري", "مصريه", "مصرى", "مصرية", "مصر", "egyptian", "egypt"] },
      { key: "ar", label: "عربي", country: "", lang: "ar", keywords: ["عربي", "عربيه", "عربى", "عربية", "arabic", "arab"] },
      { key: "kr", label: "كوري", country: "KR", lang: "ko", keywords: ["كوري", "كوريه", "korean", "korea", "kdrama"] },
      { key: "tr", label: "تركي", country: "TR", lang: "tr", keywords: ["تركي", "تركيه", "turkish", "turkey"] },
      { key: "in", label: "هندي", country: "IN", lang: "hi", keywords: ["هندي", "هنديه", "indian", "bollywood", "hindi"] },
      { key: "jp", label: "ياباني/أنمي", country: "JP", lang: "ja", keywords: ["ياباني", "انمي", "أنمي", "anime", "japanese"] },
      { key: "us", label: "أجنبي/هوليوود", country: "US", lang: "en", keywords: ["اجنبي", "أجنبي", "امريكي", "أمريكي", "هوليوود", "hollywood", "english", "american"] }
    ],
    genres: [
      { id: 28, tvId: 10759, label: "أكشن", keywords: ["اكشن", "أكشن", "حركه", "قتال", "action"] },
      { id: 35, tvId: 35, label: "كوميدي", keywords: ["كوميدي", "كوميديا", "ضحك", "comedy", "funny"] },
      { id: 27, tvId: 9648, label: "رعب", keywords: ["رعب", "مرعب", "مخيف", "اشباح", "horror", "scary"] },
      { id: 18, tvId: 18, label: "دراما", keywords: ["دراما", "اجتماعي", "حزين", "drama"] },
      { id: 878, tvId: 10765, label: "خيال علمي", keywords: ["خيال", "فضاء", "مستقبل", "sci-fi", "scifi"] },
      { id: 10749, tvId: 10749, label: "رومانسي", keywords: ["رومانسي", "رومانسيه", "حب", "romance", "romantic"] },
      { id: 53, tvId: 9648, label: "إثارة", keywords: ["اثاره", "إثارة", "تشويق", "غموض", "thriller", "mystery"] },
      { id: 80, tvId: 80, label: "جريمة", keywords: ["جريمه", "جريمة", "مافيا", "عصابات", "crime"] },
      { id: 36, tvId: 18, label: "تاريخي", keywords: ["تاريخي", "تاريخ", "حرب", "history", "war"] },
      { id: 16, tvId: 16, label: "أنميشن", keywords: ["انميشن", "كرتون", "اطفال", "animation", "cartoon"] }
    ]
  };
  let smartIntents = DEFAULT_INTENTS;
  fetch("./search-intents.json")
    .then((r) => (r.ok ? r.json() : null))
    .then((data) => { if (data && Array.isArray(data.genres)) smartIntents = { ...DEFAULT_INTENTS, ...data }; })
    .catch(() => {});

  const CURATED = [
    { id: 693134, title: "كثيب: الجزء الثاني", originalTitle: "Dune: Part Two", overview: "يتحد بول أتريديس مع تشاني والفريمن في رحلة انتقام مصيرية ضد المتآمرين.", poster: "/1pdfLvkbY9ohJlCjQH2CZjjYVvJ.jpg", backdrop: "/xOMo8BRK7PfcJv9JCnx7s5hj0PX.jpg", rating: 8.4, date: "2024-02-27", type: "movie", genres: ["خيال علمي", "مغامرة"], tags: ["featured", "top10", "popular", "recommended"] },
    { id: 872585, title: "أوبنهايمر", originalTitle: "Oppenheimer", overview: "قصة العالم الفيزيائي الأمريكي روبرت أوبنهايمر ودوره في تطوير القنبلة الذرية.", poster: "/8Gxv8gSFCU0XGDykEGv7zR1n2ua.jpg", backdrop: "/fm6KqXpk3M2HVveHwCrBSSBaO0V.jpg", rating: 8.1, date: "2023-07-19", type: "movie", genres: ["دراما", "تاريخي"], tags: ["featured", "top10", "popular", "recommended"] },
    { id: 558449, title: "المجالد 2", originalTitle: "Gladiator II", overview: "يُجبر لوشيوس على دخول الكولوسيوم لاستعادة مجد روما.", poster: "/2cxhvwyEwRlysAmRH4iodkvo0z5.jpg", backdrop: "/euYIwmwkmz95mnXvufEmbL6ovhZ.jpg", rating: 7.2, date: "2024-11-13", type: "movie", genres: ["أكشن", "دراما"], tags: ["featured", "top10", "popular"] },
    { id: 157336, title: "بين النجوم", originalTitle: "Interstellar", overview: "فريق مستكشفين ينطلق عبر ثقب دودي لضمان بقاء البشرية.", poster: "/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg", backdrop: "/rAiYTfKGqDCRIIqo664sY9XZIvQ.jpg", rating: 8.4, date: "2014-11-05", type: "movie", genres: ["خيال علمي", "دراما"], tags: ["top10", "popular", "recommended"] },
    { id: 27205, title: "استهلال", originalTitle: "Inception", overview: "مهمة مستحيلة لزرع فكرة جديدة داخل عقل رجل أعمال عبر الأحلام.", poster: "/oYuLEt3zVCKq57qu2F8dT7NIa6f.jpg", backdrop: "/8ZTVqvKDQ8emSGUEMjsS4yHAwrp.jpg", rating: 8.4, date: "2010-07-15", type: "movie", genres: ["أكشن", "خيال علمي"], tags: ["top10", "recommended"] },
    { id: 155, title: "فارس الظلام", originalTitle: "The Dark Knight", overview: "مواجهة باتمان الأسطورية مع الجوكر في شوارع جوثام.", poster: "/qJ2tW6WMUDux911r6m7haRef0WH.jpg", backdrop: "/nMKdUUepR0i5zn0y1T4CsSB5chy.jpg", rating: 8.5, date: "2008-07-16", type: "movie", genres: ["أكشن", "جريمة"], tags: ["popular", "recommended"] },
    { id: 700848, title: "كيرة والجن", originalTitle: "Kira & El Gin", overview: "ملحمة تاريخية مصرية تستعرض المقاومة الشعبية عام 1919.", poster: "", backdrop: "", rating: 7.9, date: "2022-06-30", type: "movie", genres: ["تاريخي", "أكشن"], tags: ["featured", "arabic_movies", "egyptian", "top10"] },
    { id: 289012, title: "الفيل الأزرق", originalTitle: "The Blue Elephant", overview: "يعود الطبيب النفسي يحيى إلى مستشفى العباسية ليواجه أسراراً غامضة.", poster: "", backdrop: "", rating: 8.0, date: "2014-07-28", type: "movie", genres: ["رعب", "غموض", "إثارة"], tags: ["arabic_movies", "egyptian", "recommended"] },
    { id: 1179831, title: "ولاد رزق 3: القاضية", originalTitle: "Sons of Rizk 3", overview: "عودة الإخوة رزق لتنفيذ عملية كبرى تغير مصيرهم إلى الأبد.", poster: "", backdrop: "", rating: 7.9, date: "2024-06-12", type: "movie", genres: ["أكشن", "جريمة"], tags: ["featured", "arabic_movies", "egyptian", "top10"] },
    { id: 447332, title: "مكان هادئ", originalTitle: "A Quiet Place", overview: "عائلة تضطر للعيش في صمت مطبق للاختباء من مخلوقات تصطاد عبر الصوت.", poster: "/nAU74GmpUk7t5iklEp3bufwDq4n.jpg", backdrop: "/roYyPiQDQKmIKUEhO912693tSja.jpg", rating: 7.4, date: "2018-04-03", type: "movie", genres: ["رعب", "إثارة", "دراما"], tags: ["popular", "recommended"] },
    { id: 138843, title: "الشعوذة", originalTitle: "The Conjuring", overview: "محققان في الظواهر الخارقة يسعيان لإنقاذ عائلة من حضور مظلم في منزل معزول.", poster: "/wVYREutTvI2tmxr6ujrHT704wGF.jpg", backdrop: "", rating: 7.5, date: "2013-07-18", type: "movie", genres: ["رعب", "غموض", "إثارة"], tags: ["popular", "recommended"] },
    { id: 419430, title: "اخرج", originalTitle: "Get Out", overview: "زيارة شاب لعائلة صديقته تتحول تدريجياً إلى كابوس نفسي مرعب.", poster: "/tFXcEccSQMf3lfhfXKSU9iRBpa3.jpg", backdrop: "", rating: 7.6, date: "2017-02-24", type: "movie", genres: ["رعب", "غموض", "إثارة"], tags: ["popular", "recommended"] },
    { id: 18785, title: "صداع الكحول", originalTitle: "The Hangover", overview: "ثلاثة أصدقاء يستيقظون في لاس فيغاس دون ذكرى لليلة السابقة بحثاً عن العريس المفقود.", poster: "/uluhlXubGu1VxU63X9VHCLWDAYP.jpg", backdrop: "", rating: 7.3, date: "2009-06-05", type: "movie", genres: ["كوميدي"], tags: ["popular"] },
    { id: 533535, title: "ديدبول وولفرين", originalTitle: "Deadpool & Wolverine", overview: "مغامرة أكشن كوميدية صاخبة برفقة ولفرين لإنقاذ العالم.", poster: "/8cdWjvZQUExUUTzyp4t6EDMubfO.jpg", backdrop: "/yDHYTfA3R0jFYba16jBB1ef8oIt.jpg", rating: 7.7, date: "2024-07-24", type: "movie", genres: ["أكشن", "كوميدي", "خيال علمي"], tags: ["top10", "popular"] },
    { id: 519182, title: "أنا الحقير 4", originalTitle: "Despicable Me 4", overview: "غرو وعائلته يواجهون خصماً جديداً في مغامرة كوميدية مليئة بالمواقف الطريفة.", poster: "/wWba3TaojhK7NdycRhoQpsG0FaH.jpg", backdrop: "/lgkPzcOSnTvjeMnuFzozRO5HHw1.jpg", rating: 7.1, date: "2024-06-20", type: "movie", genres: ["كوميدي", "مغامرة"], tags: ["popular"] },
    { id: 1396, title: "اختلال ضال", originalTitle: "Breaking Bad", overview: "تحول مدرس كيمياء إلى إمبراطورية غامضة لتأمين مستقبل عائلته.", poster: "/ztkUQFLlC19CCMYHW9o1zWhJRNq.jpg", backdrop: "/tsRy63Mu5cu8etL1X7ZLyf7UP1M.jpg", rating: 8.9, date: "2008-01-20", type: "tv", genres: ["دراما", "جريمة"], tags: ["featured", "top10", "popular_tv", "recommended"] },
    { id: 66732, title: "أشياء غريبة", originalTitle: "Stranger Things", overview: "اختفاء فتى يكشف عن تجارب سرية وقوى خارقة في بلدة هادئة.", poster: "/49WJfeN0moxb9IPfGn8AIqMGskD.jpg", backdrop: "/56v2KjBlU4XaOv9rVYEQypROD7P.jpg", rating: 8.6, date: "2016-07-15", type: "tv", genres: ["خيال علمي", "غموض"], tags: ["top10", "popular_tv"] },
    { id: 60574, title: "بيكي بلايندرز", originalTitle: "Peaky Blinders", overview: "صعود عائلة شيلبي في برمنغهام بعد الحرب العالمية الأولى.", poster: "/vUUqzWa2LnHIVqkaKVlVGkVcZIW.jpg", backdrop: "/wiE9doxiLwq3WCGamDIOb2PqBqc.jpg", rating: 8.5, date: "2013-09-12", type: "tv", genres: ["جريمة", "دراما"], tags: ["popular_tv", "recommended"] },
    { id: 235484, title: "الحشاشين", originalTitle: "The Assassins", overview: "دراما تاريخية عربية عن قصة حسن الصباح وصعود طائفة الحشاشين.", poster: "", backdrop: "", rating: 8.4, date: "2024-03-11", type: "tv", genres: ["تاريخي", "دراما"], tags: ["arabic_series", "popular_tv", "top10"] },
    { id: 219024, title: "جعفر العمدة", originalTitle: "Gaafar El Omda", overview: "رحلة بحث درامية مشوقة تمتد تسعة عشر عاماً في حي السيدة زينب.", poster: "", backdrop: "", rating: 7.7, date: "2023-03-23", type: "tv", genres: ["دراما", "إثارة"], tags: ["arabic_series", "popular_tv"] },
    { id: 1402, title: "الموتى السائرون", originalTitle: "The Walking Dead", overview: "مجموعة من الناجين تقاتل للبقاء في عالم اجتاحته جحافل الموتى الأحياء.", poster: "", backdrop: "", rating: 8.1, date: "2010-10-31", type: "tv", genres: ["رعب", "دراما", "أكشن"], tags: ["popular_tv"] },
    { id: 72844, title: "مطاردة منزل هيل", originalTitle: "The Haunting of Hill House", overview: "أشقاء يجتمعون مجدداً لمواجهة أشباح الماضي من منزل طفولتهم.", poster: "", backdrop: "", rating: 8.1, date: "2018-10-12", type: "tv", genres: ["رعب", "دراما", "غموض"], tags: ["popular_tv", "recommended"] },
    { id: 119051, title: "وينزداي", originalTitle: "Wednesday", overview: "وينزداي آدامز تحل جرائم غريبة في أكاديمية نيفرمور بأسلوب كوميدي مظلم.", poster: "/9PFonBhy4cQy7Jz20NpMygczOkv.jpg", backdrop: "/iHSwvRVsRyxpX7FE7GbviaDvgGZ.jpg", rating: 8.4, date: "2022-11-23", type: "tv", genres: ["كوميدي", "رعب", "غموض"], tags: ["popular_tv", "top10", "recommended"] },
    { id: 1668, title: "فريندز", originalTitle: "Friends", overview: "ستة أصدقاء في نيويورك يعيشون مواقف كوميدية لا تُنسى.", poster: "/2koX1xLkpTQM4IZebYvKysFW1Nh.jpg", backdrop: "/l0qVZIpXtIo7km9u5Yqh0nKPOr5.jpg", rating: 8.4, date: "1994-09-22", type: "tv", genres: ["كوميدي", "دراما"], tags: ["popular_tv", "recommended"] },
    { id: 2316, title: "المكتب", originalTitle: "The Office", overview: "كوميديا ساخرة ترصد اليوميات الطريفة لموظفي شركة ورق.", poster: "/7DJKHzAi83BmQrWLrYYOqcoKfhR.jpg", backdrop: "/vNpuAxGTl9HsUbHqam3E9CzqCvX.jpg", rating: 8.6, date: "2005-03-24", type: "tv", genres: ["كوميدي"], tags: ["popular_tv"] },
    // Additional Verified Arabic & Egyptian Cinema/Series (Real TMDB IDs)
    { id: 471513, title: "الخلية", originalTitle: "El-Khaleya", overview: "ضابط عمليات خاصة يخوض مطاردات مثيرة لتفكيك خلية إرهابية خطيرة.", poster: "", backdrop: "", rating: 7.7, date: "2017-08-31", type: "movie", genres: ["أكشن", "إثارة", "جريمة"], tags: ["arabic_movies", "egyptian", "popular", "recommended"] },
    { id: 515224, title: "تراب الماس", originalTitle: "Diamond Dust", overview: "طه الصيدلي يكتشف مذكرات والده الغامضة بعد مقتله وينجرف إلى عالم الجريمة.", poster: "", backdrop: "", rating: 7.9, date: "2018-08-16", type: "movie", genres: ["جريمة", "غموض", "دراما"], tags: ["arabic_movies", "egyptian", "recommended"] },
    { id: 103364, title: "إبراهيم الأبيض", originalTitle: "Ibrahim Labyad", overview: "ملحمة شعبية مصرية عن صراع دموي انتقاماً لمقتل الوالد.", poster: "", backdrop: "", rating: 7.8, date: "2009-05-20", type: "movie", genres: ["أكشن", "جريمة", "دراما"], tags: ["arabic_movies", "egyptian", "popular"] },
    { id: 44085, title: "عمارة يعقوبيان", originalTitle: "The Yacoubian Building", overview: "دراما مصرية شهيرة ترصد حكايات متشابكة لسكان عمارة تاريخية وسط القاهرة.", poster: "", backdrop: "", rating: 7.6, date: "2006-06-21", type: "movie", genres: ["دراما", "تاريخي"], tags: ["arabic_movies", "egyptian"] },
    { id: 84250, title: "عسل أسود", originalTitle: "Asal Eswed", overview: "مصري يعود إلى وطنه بعد عشرين عاماً في أمريكا ليواجه مواقف كوميدية ساخرة.", poster: "", backdrop: "", rating: 8.1, date: "2010-05-26", type: "movie", genres: ["كوميدي", "دراما"], tags: ["arabic_movies", "egyptian", "recommended"] },
    { id: 395815, title: "هيبتا: المحاضرة الأخيرة", originalTitle: "Hepta: The Last Lecture", overview: "محاضرة عن مراحل الحب السبع من خلال أربع قصص رومانسية متشابكة.", poster: "", backdrop: "", rating: 7.5, date: "2016-04-20", type: "movie", genres: ["رومانسي", "دراما"], tags: ["arabic_movies", "egyptian"] },
    { id: 106590, title: "ما وراء الطبيعة", originalTitle: "Paranormal", overview: "دكتور رفعت إسماعيل يواجه سلسلة من الأساطير والأحداث الخارقة للطبيعة في مصر الستينيات.", poster: "", backdrop: "", rating: 8.0, date: "2020-11-05", type: "tv", genres: ["رعب", "غموض", "دراما"], tags: ["arabic_series", "popular_tv", "recommended", "top10"] },
    { id: 52698, title: "الكبير أوي", originalTitle: "El-Kabeer Awy", overview: "مغامرات كوميدية صاخبة لعمدة المزاريطة وأشقائه التوأم.", poster: "", backdrop: "", rating: 8.2, date: "2010-08-11", type: "tv", genres: ["كوميدي"], tags: ["arabic_series", "popular_tv", "recommended"] },
    { id: 90674, title: "رأفت الهجان", originalTitle: "Raafat Al Haggan", overview: "مسلسل جاسوسية ودراما مصري كلاسيكي مستوحى من ملفات المخابرات المصرية.", poster: "", backdrop: "", rating: 8.7, date: "1988-04-17", type: "tv", genres: ["دراما", "تاريخي", "إثارة"], tags: ["arabic_series", "popular_tv", "recommended"] },
    { id: 475557, title: "الجوكر", originalTitle: "Joker", overview: "تحوّل نفسي صادم لممثل كوميدي يعاني الوحدة في مدينة جوثام المظلمة.", poster: "/udDclJoHjfjb8Ekgsd4FDteOkCU.jpg", backdrop: "/n6bUvigpRFqSwmPp1m2YADdbRBc.jpg", rating: 8.2, date: "2019-10-01", type: "movie", genres: ["جريمة", "إثارة", "دراما"], tags: ["top10", "popular", "recommended"] },
    { id: 299534, title: "المنتقمون: نهاية اللعبة", originalTitle: "Avengers: Endgame", overview: "مهمة أخيرة مستحيلة لعكس كارثة ثانوس وإنقاذ الكون.", poster: "/or06FN3Dka5tukK1e9sl16pB3iy.jpg", backdrop: "/7RyHsO4yDXtBv1zUU3mTpHeQ0d5.jpg", rating: 8.3, date: "2019-04-24", type: "movie", genres: ["أكشن", "مغامرة", "خيال علمي"], tags: ["top10", "popular", "recommended"] }
  ];

  const ACTORS = [
    { id: 10001, name: "كريم عبد العزيز", role: "أحمد كيرة / يحيى", photo: "", bio: "نجم مصري بارز قدم العديد من أنجح الأفلام والمسلسلات العربية منها كيرة والجن والفيل الأزرق والحشاشين والاختيار." },
    { id: 10002, name: "أحمد عز", role: "عبد القادر الجن / رضا", photo: "", bio: "ممثل مصري متميز اشتهر بأدوار الأكشن والدراما في سلسلة ولاد رزق وفيلم كيرة والجن." },
    { id: 1190668, name: "Timothée Chalamet", role: "Paul Atreides", photo: "/BE2sdjpgsa2rNTFa66f7upkaOP.jpg", bio: "ممثل أمريكي-فرنسي اشتهر ببطولة فيلم Dune: Part Two وأعمال درامية عالمية حصدت إشادة النقاد." },
    { id: 2037, name: "Cillian Murphy", role: "Oppenheimer / Thomas Shelby", photo: "/dm6V24NjjvjMiCtbMkc8Y2WPm2e.jpg", bio: "ممثل أيرلندي حائز على الأوسكار عن دوره في Oppenheimer وبطل مسلسل Peaky Blinders." },
    { id: 17419, name: "Bryan Cranston", role: "Walter White", photo: "/aGSvB6uU4M9mP1c0L6h9Y1e8f8K.jpg", bio: "ممثل أمريكي شهير بدوره الأيقوني والتر وايت في مسلسل Breaking Bad." },
    { id: 6193, name: "Leonardo DiCaprio", role: "Dom Cobb", photo: "/wo2hJpn04vbtmh0B9utCFdsQhxM.jpg", bio: "نجم هوليوود حائز على الأوسكار وبطل فيلم Inception ومجموعة من أعظم أفلام السينما." },
    { id: 3894, name: "Christian Bale", role: "Bruce Wayne / Batman", photo: "/qCpZn2e3dimwbryLnqxZuI88PTi.jpg", bio: "ممثل بريطاني حائز على الأوسكار اشتهر بدور باتمان في ثلاثية The Dark Knight." },
    { id: 10003, name: "كريم محمود عبد العزيز", role: "ممثل", photo: "", bio: "ممثل مصري متميز قدم أدواراً درامية وكوميدية وتاريخية ناجحة في السينما والتلفزيون." },
    { id: 10004, name: "محمد رمضان", role: "جعفر العمدة", photo: "", bio: "ممثل ومغني مصري حقق نجاحات جماهيرية ضخمة أبرزها مسلسل جعفر العمدة." },
    { id: 10297, name: "Matthew McConaughey", role: "Cooper", photo: "/e9ZHRY5ShaftL2o2bG4A0hK6nT8.jpg", bio: "ممثل أمريكي حائز على الأوسكار وبطل فيلم الخيال العلمي Interstellar." },
    { id: 505710, name: "Zendaya", role: "Chani", photo: "/3WdOloKpoaGav9uF9mH9zF1s7kR.jpg", bio: "ممثلة ومغنية أمريكية بارزة شاركت في بطولة Dune: Part Two." }
  ];

  const MEDIA_ACTORS = {
    693134: [1190668, 505710],
    872585: [2037],
    558449: [1190668],
    157336: [10297],
    27205: [6193, 2037],
    155: [3894, 2037],
    700848: [10001, 10002],
    289012: [10001],
    1179831: [10002],
    1396: [17419],
    60574: [2037],
    235484: [10001, 10003],
    219024: [10004]
  };

  const PLAYBACK_QUALITIES = ["تلقائي", "1080p", "720p", "480p", "4K"];
  const PLAYBACK_SPEEDS = ["0.5x", "0.75x", "1x", "1.25x", "1.5x", "2x"];
  const PLAYBACK_AUDIOS = ["مترجم عربي", "مدبلج عربي", "إنجليزي", "الأصلي"];

  const state = {
    catalog: [...CURATED],
    heroIndex: 0,
    heroLayer: "A",
    heroTimer: null,
    activeItem: null,
    activeServer: "vidsrc",
    season: 1,
    episode: 1,
    searchType: "all",
    activeRoute: "home",
    gridGenre: "الكل",
    gridYear: "الكل",
    gridQuery: "",
    gridMinRating: 0,
    gridSort: "rating",
    selectedStars: 5,
    tmdbKey: localStorage.getItem("negm_tmdb_key") || "",
    siteBaseUrl: localStorage.getItem("negm_site_url") || "",
    themeAccent: localStorage.getItem("negm_theme_accent") || "ruby",
    sandboxEnabled: localStorage.getItem("negm_sandbox_enabled") !== "false",
    followingPublisher: localStorage.getItem("negm_following_publisher") === "true",
    watchlist: readJson("negm_watchlist", []),
    continueList: readJson("negm_continue", []),
    watchStats: readJson("negm_watch_stats", { movieViews: 0, seriesViews: 0, movieMinutes: 0, seriesMinutes: 0, genres: {} }),
    notifications: readJson("negm_notifications", []),
    playbackOptions: readJson("negm_playback_options", { quality: "1080p", speed: "1x", audio: "مترجم عربي" }),
    hasRated: localStorage.getItem("negm_has_rated") === "true",
    hasPromptedNotif: localStorage.getItem("negm_notif_prompted") === "true"
  };

  const activeTmdbKey = () => (state.tmdbKey || "").trim() || DEFAULT_TMDB_KEY;

  function applyTheme(accentId) {
    const valid = THEME_LABELS[accentId] ? accentId : "ruby";
    state.themeAccent = valid;
    localStorage.setItem("negm_theme_accent", valid);
    document.documentElement.dataset.theme = valid;
    const lbl = document.getElementById("activeThemeLabel");
    if (lbl) lbl.textContent = THEME_LABELS[valid];
    document.querySelectorAll("#themeSwatches .theme-swatch").forEach((el) => {
      el.classList.toggle("active", el.dataset.theme === valid);
    });
  }

  function applySandboxState(enabled) {
    state.sandboxEnabled = Boolean(enabled);
    localStorage.setItem("negm_sandbox_enabled", state.sandboxEnabled ? "true" : "false");
    const toggle = document.getElementById("sandboxToggle");
    if (toggle) toggle.checked = state.sandboxEnabled;
    const pill = document.getElementById("sandboxStatusPill");
    if (pill) {
      pill.textContent = state.sandboxEnabled ? "مفعّل" : "متوقف";
      pill.className = `sandbox-status-pill ${state.sandboxEnabled ? "is-on" : "is-off"}`;
    }
    const shield = document.getElementById("playerShieldBadge");
    const shieldTxt = document.getElementById("playerShieldText");
    if (shield) shield.className = `player-shield-badge ${state.sandboxEnabled ? "is-on" : "is-off"}`;
    if (shieldTxt) {
      shieldTxt.textContent = state.sandboxEnabled
        ? "Sandbox مفعّل (وضع Brave) • حظر الإعلانات والنوافذ المنبثقة"
        : "Sandbox متوقف • سيظهر تحذير قبل فتح أي رابط خارجي";
    }
    const frame = document.getElementById("playerIframe");
    if (frame) {
      if (state.sandboxEnabled) {
        frame.setAttribute("sandbox", "allow-scripts allow-same-origin allow-forms allow-presentation allow-fullscreen");
      } else {
        frame.removeAttribute("sandbox");
      }
    }
  }

  function confirmOrOpenExternal(url) {
    if (!url) return;
    if (state.sandboxEnabled) {
      showToast("🛡️ تم حظر تحويل خارجي بواسطة وضع Sandbox");
      return;
    }
    let host = url;
    try { host = new URL(url).host || url; } catch {}
    const hostEl = document.getElementById("externalWarnHost");
    if (hostEl) hostEl.textContent = host;
    const overlay = document.getElementById("externalWarnOverlay");
    if (overlay) {
      overlay.dataset.pendingUrl = url;
      overlay.hidden = false;
    }
  }

  function applyPublisherFollowUi() {
    const btn = document.getElementById("publisherFollowBtn");
    if (!btn) return;
    btn.classList.toggle("is-following", state.followingPublisher);
    btn.textContent = state.followingPublisher ? "متابَع ✓" : "متابعة";
    const cnt = document.getElementById("publisherWorksCount");
    if (cnt) cnt.textContent = `${state.catalog.length}+`;
  }

  function parseSmartIntent(rawQuery) {
    const norm = normalizeAr(rawQuery);
    if (!norm) return null;
    const tokens = norm.split(" ").filter(Boolean);
    let mediaType = null;
    const typeLists = smartIntents.types || DEFAULT_INTENTS.types;
    if (tokens.some((t) => (typeLists.movie || []).map(normalizeAr).includes(t))) mediaType = "movie";
    if (tokens.some((t) => (typeLists.tv || []).map(normalizeAr).includes(t))) mediaType = "tv";

    let region = null;
    for (const r of (smartIntents.regions || DEFAULT_INTENTS.regions)) {
      if ((r.keywords || []).some((kw) => norm.includes(normalizeAr(kw)))) {
        region = r;
        break;
      }
    }
    const matchedGenres = [];
    for (const g of (smartIntents.genres || DEFAULT_INTENTS.genres)) {
      if ((g.keywords || []).some((kw) => norm.includes(normalizeAr(kw)))) {
        matchedGenres.push(g);
      }
    }
    const yearMatch = norm.match(/\b(19|20)\d{2}\b/);
    const year = yearMatch ? yearMatch[0] : "";
    const isBestSort = ["افضل", "أفضل", "احسن", "أحسن", "توب", "top", "best", "رائج", "مشهور", "اعلي"].some((w) => norm.includes(normalizeAr(w)));
    const isSmart = Boolean(region || matchedGenres.length || year || isBestSort);
    if (!isSmart) return null;
    const parts = [];
    if (mediaType === "movie") parts.push("أفلام");
    else if (mediaType === "tv") parts.push("مسلسلات");
    else parts.push("أعمال");
    if (matchedGenres.length) parts.push(matchedGenres.map((g) => g.label).join(" • "));
    if (region) parts.push(region.label);
    if (year) parts.push(year);
    if (isBestSort) parts.push("الأعلى تقييماً");
    return { mediaType, region, matchedGenres, year, isBestSort, label: parts.join(" — ") };
  }

  function readJson(key, fallback) {
    try { return JSON.parse(localStorage.getItem(key) || "null") ?? fallback; } catch { return fallback; }
  }
  function saveJson(key, val) {
    localStorage.setItem(key, JSON.stringify(val));
  }

  function normalizeAr(str) {
    return String(str || "")
      .toLowerCase()
      .replace(/[\u064B-\u065F\u0670\u0640]/g, "")
      .replace(/[أإآٱ]/g, "ا")
      .replace(/ة/g, "ه")
      .replace(/ى/g, "ي")
      .replace(/ؤ/g, "و")
      .replace(/ئ/g, "ي")
      .replace(/[^a-z0-9\u0600-\u06FF\s]/g, " ")
      .replace(/\s+/g, " ")
      .trim();
  }

  function stripAl(token) {
    return token.startsWith("ال") && token.length >= 4 ? token.slice(2) : token;
  }

  function extractCoreQuery(q) {
    const noise = new Set([
      "فيلم", "فلم", "مسلسل", "مشاهده", "شاهد", "اونلاين", "مترجم", "مدبلج",
      "تحميل", "كامل", "حلقات", "موسم", "عايز", "ابحث", "هات", "شوف", "عن", "من", "في",
      "علي", "على", "موقع", "تطبيق", "نيجم", "نجم", "موفيز",
      "movie", "movies", "film", "series", "show", "watch", "online", "on", "the", "negm"
    ]);
    const parts = normalizeAr(q).split(" ").filter((w) => w && !noise.has(w));
    return parts.length ? parts.join(" ") : normalizeAr(q);
  }

  function matchesSearch(item, coreQuery) {
    if (!coreQuery) return true;
    const hay = normalizeAr(`${item.title} ${item.originalTitle} ${item.overview || ""} ${makeSlug(item).replace(/-/g, " ")} ${(item.genres || []).join(" ")} ${(item.date || "").slice(0, 4)}`);
    if (hay.includes(coreQuery)) return true;
    const hayStemmed = hay.split(" ").filter(Boolean).map(stripAl).join(" ");
    const tokens = coreQuery.split(" ").filter((t) => t.length >= 2);
    if (!tokens.length) return hay.includes(coreQuery);
    return tokens.every((tok) => {
      const stem = stripAl(tok);
      return hay.includes(tok) || (stem.length >= 2 && (hay.includes(stem) || hayStemmed.includes(stem)));
    });
  }

  function makeSlug(item) {
    const base = (item.originalTitle || item.title)
      .toLowerCase()
      .replace(/[^a-z0-9\u0600-\u06FF\s-]/g, "")
      .trim()
      .replace(/\s+/g, "-")
      .replace(/-+/g, "-");
    return base ? `${item.id}-${base}` : String(item.id);
  }

  function buildShareUrl(item) {
    const base = (state.siteBaseUrl || window.location.origin + window.location.pathname).replace(/\/$/, "");
    return `${base}#/${item.type}/${makeSlug(item)}`;
  }

  // 6 verified free TMDB-native streaming servers (preserving original 3 exact URLs)
  function buildEmbedUrl(item, server, s, e) {
    const id = item.id;
    const isTv = item.type === "tv";
    if (server === "vidsrc") {
      return isTv ? `https://vidsrc.me/embed/tv?tmdb=${id}&season=${s}&episode=${e}` : `https://vidsrc.me/embed/movie?tmdb=${id}`;
    }
    if (server === "vidsrc_me") {
      return isTv ? `https://vidsrc.to/embed/tv/${id}/${s}/${e}` : `https://vidsrc.to/embed/movie/${id}`;
    }
    if (server === "vidlink") {
      return isTv ? `https://vidlink.pro/tv/${id}/${s}/${e}` : `https://vidlink.pro/movie/${id}`;
    }
    if (server === "autoembed") {
      return isTv ? `https://autoembed.co/tv/tmdb/${id}/${s}/${e}` : `https://autoembed.co/movie/tmdb/${id}`;
    }
    if (server === "twoembed") {
      return isTv ? `https://www.2embed.cc/embedtv/${id}&s=${s}&e=${e}` : `https://www.2embed.cc/embed/${id}`;
    }
    return isTv ? `https://multiembed.mov/?video_id=${id}&tmdb=1&s=${s}&e=${e}` : `https://multiembed.mov/?video_id=${id}&tmdb=1`;
  }

  function resolveImg(path, isBackdrop) {
    if (!path) return "";
    return path.startsWith("http") ? path : (isBackdrop ? TMDB_BACKDROP : TMDB_IMG) + path;
  }

  function showToast(msg) {
    const el = document.getElementById("toast");
    el.textContent = msg;
    el.hidden = false;
    clearTimeout(showToast._t);
    showToast._t = setTimeout(() => { el.hidden = true; }, 2800);
  }

  function escapeHtml(s) {
    return String(s || "").replace(/[&<>"']/g, (m) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[m]));
  }

  function createCard(item) {
    const el = document.createElement("article");
    el.className = "card";
    const img = resolveImg(item.poster, false);
    const posterHtml = img
      ? `<img src="${img}" alt="${escapeHtml(item.title)}" loading="lazy" onerror="this.style.display='none';this.nextElementSibling.style.display='flex'"><div class="card-fallback" style="display:none"><img src="assets/vn-logo.png" alt=""><span>${escapeHtml(item.title)}</span></div>`
      : `<div class="card-fallback"><img src="assets/vn-logo.png" alt=""><span>${escapeHtml(item.title)}</span></div>`;
    el.innerHTML = `
      <div class="card-poster">
        ${posterHtml}
        <span class="card-badge ${item.type === "tv" ? "tv" : ""}">${item.type === "tv" ? "مسلسل" : "فيلم"}</span>
        <span class="card-rating">★ ${Number(item.rating || 0).toFixed(1)}</span>
        <span class="card-watch-pill">▶ مشاهده</span>
      </div>
      <div class="card-title">${escapeHtml(item.title)}</div>`;
    el.onclick = () => openDetails(item);
    return el;
  }

  function renderRow(id, items) {
    const el = document.getElementById(id);
    if (!el) return;
    el.innerHTML = "";
    items.forEach((item) => el.appendChild(createCard(item)));
  }

  function renderHome() {
    const featured = state.catalog.filter((i) => i.tags?.includes("featured")).slice(0, 6);
    renderHero(featured);
    const stories = document.getElementById("storiesStrip");
    stories.innerHTML = "";
    state.catalog.slice(0, 10).forEach((item) => {
      const img = resolveImg(item.poster, false) || "assets/vn-logo.png";
      const s = document.createElement("div");
      s.className = "story-item";
      s.innerHTML = `<div class="story-ring"><img src="${img}" alt="${escapeHtml(item.title)}" loading="lazy" onerror="this.src='assets/vn-logo.png'"></div><div class="story-name">${escapeHtml(item.title)}</div>`;
      s.onclick = () => openDetails(item);
      stories.appendChild(s);
    });

    const top10 = document.getElementById("top10Row");
    top10.innerHTML = "";
    state.catalog.slice(0, 10).forEach((item, idx) => {
      const wrap = document.createElement("div");
      wrap.className = "top10-card";
      wrap.innerHTML = `<span class="top10-num">${idx + 1}</span>`;
      wrap.appendChild(createCard(item));
      wrap.onclick = () => openDetails(item);
      top10.appendChild(wrap);
    });

    renderRow("arabicMoviesRow", state.catalog.filter((i) => i.tags?.includes("arabic_movies")));
    renderRow("egyptianMoviesRow", state.catalog.filter((i) => i.tags?.includes("egyptian")));
    renderRow("arabicSeriesRow", state.catalog.filter((i) => i.tags?.includes("arabic_series")));
    renderRow("popularMoviesRow", state.catalog.filter((i) => i.type === "movie"));
    renderRow("popularSeriesRow", state.catalog.filter((i) => i.type === "tv"));
    renderRow("recommendedRow", [...state.catalog].sort((a, b) => (b.rating || 0) - (a.rating || 0)));
    renderActorsRow("actorsHomeRow", ACTORS);

    const cwSec = document.getElementById("continueSection");
    cwSec.hidden = state.continueList.length === 0;
    renderRow("continueRow", state.continueList);

    const wlSec = document.getElementById("watchlistHomeSection");
    wlSec.hidden = state.watchlist.length === 0;
    renderRow("watchlistHomeRow", state.watchlist);
  }

  function createActorCard(actor) {
    const el = document.createElement("article");
    el.className = "actor-card";
    const img = resolveImg(actor.photo, false);
    const initial = escapeHtml((actor.name || "ن").slice(0, 1));
    const avatarHtml = img
      ? `<img src="${img}" alt="${escapeHtml(actor.name)}" loading="lazy" onerror="this.style.display='none';this.nextElementSibling.style.display='grid'"><div class="actor-initial" style="display:none">${initial}</div>`
      : `<div class="actor-initial">${initial}</div>`;
    el.innerHTML = `
      <div class="actor-avatar">${avatarHtml}</div>
      <div class="actor-name">${escapeHtml(actor.name)}</div>
      <div class="actor-role">${escapeHtml(actor.role || "فنان")}</div>`;
    el.onclick = () => openActorModal(actor);
    return el;
  }

  function renderActorsRow(containerId, actors) {
    const el = document.getElementById(containerId);
    if (!el) return;
    el.innerHTML = "";
    actors.forEach((a) => el.appendChild(createActorCard(a)));
  }

  function castForMedia(mediaId) {
    const ids = MEDIA_ACTORS[mediaId];
    if (ids && ids.length) {
      return ids.map((id) => ACTORS.find((a) => a.id === id)).filter(Boolean);
    }
    return ACTORS.slice(0, 4);
  }

  function creditsForActor(actorId) {
    const matchedIds = Object.keys(MEDIA_ACTORS)
      .filter((mid) => MEDIA_ACTORS[mid].includes(actorId))
      .map(Number);
    const found = state.catalog.filter((item) => matchedIds.includes(item.id));
    return found.length ? found : state.catalog.slice(0, 4);
  }

  function renderPlaybackSummary() {
    const el = document.getElementById("playbackSummary");
    if (!el) return;
    const o = state.playbackOptions;
    el.textContent = `إعدادات العرض: ${o.quality} • ${o.speed} • ${o.audio}`;
  }

  function renderPlaybackMenu() {
    const bindChips = (containerId, options, key) => {
      const box = document.getElementById(containerId);
      if (!box) return;
      box.innerHTML = "";
      options.forEach((val) => {
        const b = document.createElement("button");
        b.className = `chip ${state.playbackOptions[key] === val ? "active" : ""}`;
        b.textContent = val;
        b.onclick = (ev) => {
          ev.stopPropagation();
          state.playbackOptions[key] = val;
          saveJson("negm_playback_options", state.playbackOptions);
          renderPlaybackMenu();
          renderPlaybackSummary();
          showToast(`تم التحديث: ${val}`);
        };
        box.appendChild(b);
      });
    };
    bindChips("qualityChips", PLAYBACK_QUALITIES, "quality");
    bindChips("speedChips", PLAYBACK_SPEEDS, "speed");
    bindChips("audioChips", PLAYBACK_AUDIOS, "audio");
    renderPlaybackSummary();
  }

  async function openActorModal(actor) {
    const avatarEl = document.getElementById("actorModalAvatar");
    const img = resolveImg(actor.photo, false);
    const initial = escapeHtml((actor.name || "ن").slice(0, 1));
    avatarEl.innerHTML = img
      ? `<img src="${img}" alt="${escapeHtml(actor.name)}" onerror="this.remove();document.getElementById('actorModalAvatar').textContent='${initial}'">`
      : initial;

    document.getElementById("actorModalName").textContent = actor.name;
    document.getElementById("actorModalRole").textContent = actor.role || "أفلام ومسلسلات الفنان";
    document.getElementById("actorModalBio").textContent =
      actor.bio || "فنان متميز شارك في مجموعة من أبرز الأعمال السينمائية والتلفزيونية على منصة NEGM MOVIES VIP.";

    const renderWorks = (works) => {
      document.getElementById("actorWorksTitle").textContent = `أبرز الأعمال (${works.length})`;
      const grid = document.getElementById("actorWorksGrid");
      grid.innerHTML = "";
      works.forEach((work) => {
        const card = createCard(work);
        card.onclick = () => {
          document.getElementById("actorOverlay").hidden = true;
          openDetails(work);
        };
        grid.appendChild(card);
      });
    };

    renderWorks(creditsForActor(actor.id));
    document.getElementById("actorOverlay").hidden = false;

    const tKey = activeTmdbKey();
    if (tKey && !(actor.id >= 10000 && actor.id < 11000)) {
      try {
        const [pRes, cRes] = await Promise.all([
          fetch(`https://api.themoviedb.org/3/person/${actor.id}?api_key=${encodeURIComponent(tKey)}&language=ar-SA`),
          fetch(`https://api.themoviedb.org/3/person/${actor.id}/combined_credits?api_key=${encodeURIComponent(tKey)}&language=ar-SA`)
        ]);
        if (pRes.ok) {
          const p = await pRes.json();
          if (p.biography) document.getElementById("actorModalBio").textContent = p.biography;
        }
        if (cRes.ok) {
          const c = await cRes.json();
          const works = (c.cast || [])
            .filter((r) => r.media_type === "movie" || r.media_type === "tv")
            .sort((a, b) => (b.popularity || 0) - (a.popularity || 0))
            .slice(0, 12)
            .map((r) => ({
              id: r.id,
              title: r.title || r.name,
              originalTitle: r.original_title || r.original_name || r.title || r.name,
              overview: r.overview || "",
              poster: r.poster_path || "",
              backdrop: r.backdrop_path || "",
              rating: r.vote_average || 0,
              date: r.release_date || r.first_air_date || "",
              type: r.media_type,
              genres: []
            }));
          if (works.length) renderWorks(works);
        }
      } catch {}
    }
  }

  function renderHero(items) {
    if (!items.length) return;
    const setSlide = (idx) => {
      state.heroIndex = idx;
      const item = items[idx];
      const bg = resolveImg(item.backdrop || item.poster, true) || "assets/hero-backdrop.jpg";

      const layerA = document.getElementById("heroBackdropA");
      const layerB = document.getElementById("heroBackdropB");
      const nextLayer = state.heroLayer === "A" ? layerB : layerA;
      const prevLayer = state.heroLayer === "A" ? layerA : layerB;
      state.heroLayer = state.heroLayer === "A" ? "B" : "A";
      nextLayer.style.backgroundImage = `url("${bg}")`;
      nextLayer.classList.add("is-active");
      prevLayer.classList.remove("is-active");

      const content = document.getElementById("heroContent");
      if (content) {
        content.classList.remove("fade-in");
        void content.offsetWidth;
        content.classList.add("fade-in");
      }

      document.getElementById("heroBadge").textContent = `حصري • ★ ${Number(item.rating || 0).toFixed(1)}`;
      document.getElementById("heroTitle").textContent = item.title;
      document.getElementById("heroMeta").textContent = `${(item.date || "").slice(0, 4)} • ${item.type === "tv" ? "مسلسل" : "فيلم"} • ${(item.genres || []).join(" / ")}`;
      document.getElementById("heroOverview").textContent = item.overview || "";
      document.getElementById("heroPlayBtn").onclick = () => openDetails(item);
      document.getElementById("heroDetailsBtn").onclick = () => openDetails(item);
      document.getElementById("heroListBtn").textContent = isInWatchlist(item) ? "✓ في قائمتي" : "+ قائمتي";
      document.getElementById("heroListBtn").onclick = () => {
        toggleWatchlist(item);
        document.getElementById("heroListBtn").textContent = isInWatchlist(item) ? "✓ في قائمتي" : "+ قائمتي";
      };

      const dots = document.getElementById("heroDots");
      dots.innerHTML = "";
      items.forEach((_, i) => {
        const d = document.createElement("div");
        d.className = `hero-dot ${i === idx ? "active" : ""}`;
        d.onclick = () => { clearInterval(state.heroTimer); setSlide(i); startHero(items); };
        dots.appendChild(d);
      });
    };
    setSlide(0);
    startHero(items);
    function startHero(list) {
      clearInterval(state.heroTimer);
      state.heroTimer = setInterval(() => setSlide((state.heroIndex + 1) % list.length), 5200);
    }
  }

  function isInWatchlist(item) {
    return state.watchlist.some((w) => w.id === item.id && w.type === item.type);
  }

  function toggleWatchlist(item) {
    if (isInWatchlist(item)) {
      state.watchlist = state.watchlist.filter((w) => !(w.id === item.id && w.type === item.type));
      showToast("تمت الإزالة من قائمتي");
    } else {
      state.watchlist.unshift(item);
      showToast("تمت الإضافة إلى قائمتي");
    }
    saveJson("negm_watchlist", state.watchlist);
    renderHome();
  }

  function openDetails(item) {
    state.activeItem = item;
    state.season = 1;
    state.episode = 1;
    state.activeServer = "vidsrc";

    const bg = resolveImg(item.backdrop || item.poster, true) || "assets/hero-backdrop.jpg";
    document.getElementById("detailsBackdrop").style.backgroundImage = `url("${bg}")`;
    const posterEl = document.getElementById("detailsPoster");
    posterEl.src = resolveImg(item.poster, false) || "assets/vn-logo.png";
    document.getElementById("detailsTitle").textContent = item.title;
    document.getElementById("detailsOriginal").textContent = item.originalTitle !== item.title ? item.originalTitle : "";
    document.getElementById("detailsMeta").textContent = `${(item.date || "").slice(0, 4)} • ${item.type === "tv" ? "مسلسل" : "فيلم"} • ★ ${Number(item.rating || 0).toFixed(1)}`;
    document.getElementById("detailsSlug").textContent = `/${item.type}/${makeSlug(item)}`;
    document.getElementById("detailsOverview").textContent = item.overview || "";
    document.getElementById("detailsListBtn").textContent = isInWatchlist(item) ? "✓ في قائمتي" : "+ قائمتي";

    // Render playback options menu & cast immediately
    renderPlaybackMenu();
    document.getElementById("playbackMenu").hidden = true;
    document.getElementById("detailsMoreBtn").setAttribute("aria-expanded", "false");
    renderActorsRow("detailsCastRow", castForMedia(item.id));

    applyPublisherFollowUi();
    applySandboxState(state.sandboxEnabled);

    const trailersSec = document.getElementById("detailsTrailersSection");
    const trailersRow = document.getElementById("detailsTrailersRow");
    if (trailersSec) trailersSec.hidden = true;
    if (trailersRow) trailersRow.innerHTML = "";

    const tKey = activeTmdbKey();
    if (tKey) {
      fetch(`https://api.themoviedb.org/3/${item.type}/${item.id}/credits?api_key=${encodeURIComponent(tKey)}&language=ar-SA`)
        .then((r) => (r.ok ? r.json() : null))
        .then((data) => {
          const remoteCast = (data?.cast || []).slice(0, 12).map((c) => ({
            id: c.id,
            name: c.name || c.original_name || "",
            role: c.character || "ممثل",
            photo: c.profile_path || "",
            bio: ""
          }));
          if (remoteCast.length && state.activeItem?.id === item.id) {
            renderActorsRow("detailsCastRow", remoteCast);
          }
        })
        .catch(() => {});

      const loadVideosLang = (lang) =>
        fetch(`https://api.themoviedb.org/3/${item.type}/${item.id}/videos?api_key=${encodeURIComponent(tKey)}&language=${lang}`)
          .then((r) => (r.ok ? r.json() : null))
          .then((d) => (d?.results || []).filter((v) => v.site === "YouTube" && v.key))
          .catch(() => []);

      Promise.all([loadVideosLang("ar-SA"), loadVideosLang("en-US")]).then(([arVids, enVids]) => {
        if (state.activeItem?.id !== item.id) return;
        const merged = [];
        const seenKeys = new Set();
        [...arVids, ...enVids].forEach((v) => {
          if (!seenKeys.has(v.key)) { seenKeys.add(v.key); merged.push(v); }
        });
        const top = merged.slice(0, 8);
        if (top.length && trailersSec && trailersRow) {
          trailersRow.innerHTML = "";
          top.forEach((v) => {
            const label = v.type === "Trailer" ? "إعلان رسمي" : v.type === "Teaser" ? "تشويق" : "لقطة";
            const card = document.createElement("article");
            card.className = "trailer-card";
            card.innerHTML = `
              <div class="trailer-thumb">
                <img src="https://img.youtube.com/vi/${escapeHtml(v.key)}/hqdefault.jpg" alt="${escapeHtml(v.name)}" loading="lazy" />
                <span class="trailer-tag">${label}</span>
                <span class="trailer-play">▶</span>
              </div>
              <div class="trailer-name">${escapeHtml(v.name || label)}</div>`;
            card.onclick = () => openTrailerModal(v);
            trailersRow.appendChild(card);
          });
          trailersSec.hidden = false;
        }
      });
    }

    // Update page title & slug hash for SEO / shareable links
    document.title = `${item.title} | NEGM MOVIES VIP`;
    window.location.hash = `/${item.type}/${makeSlug(item)}`;

    // Record continue watching & viewing statistics
    state.continueList = [item, ...state.continueList.filter((c) => c.id !== item.id)].slice(0, 12);
    saveJson("negm_continue", state.continueList);
    recordWatchStat(item);

    // Server buttons
    document.querySelectorAll("#serverRow .chip").forEach((b) => {
      b.classList.toggle("active", b.dataset.server === state.activeServer);
      b.onclick = () => {
        state.activeServer = b.dataset.server;
        document.querySelectorAll("#serverRow .chip").forEach((x) => x.classList.toggle("active", x === b));
        document.getElementById("playerIframe").src = buildEmbedUrl(item, state.activeServer, state.season, state.episode);
      };
    });

    // Episodes for TV
    const epBox = document.getElementById("episodesBox");
    if (item.type === "tv") {
      epBox.hidden = false;
      const seasonsEl = document.getElementById("seasonsChips");
      const epsEl = document.getElementById("episodesGrid");
      seasonsEl.innerHTML = "";
      [1, 2, 3].forEach((sn) => {
        const b = document.createElement("button");
        b.className = `chip ${sn === state.season ? "active" : ""}`;
        b.textContent = `الموسم ${sn}`;
        b.onclick = () => {
          state.season = sn;
          state.episode = 1;
          seasonsEl.querySelectorAll(".chip").forEach((x) => x.classList.toggle("active", x === b));
          document.getElementById("playerIframe").src = buildEmbedUrl(item, state.activeServer, state.season, state.episode);
        };
        seasonsEl.appendChild(b);
      });
      epsEl.innerHTML = "";
      for (let ep = 1; ep <= 10; ep++) {
        const b = document.createElement("button");
        b.className = `chip ${ep === state.episode ? "active" : ""}`;
        b.textContent = `الحلقة ${ep}`;
        b.onclick = () => {
          state.episode = ep;
          epsEl.querySelectorAll(".chip").forEach((x) => x.classList.toggle("active", x === b));
          document.getElementById("playerIframe").src = buildEmbedUrl(item, state.activeServer, state.season, state.episode);
          recordWatchStat(item);
        };
        epsEl.appendChild(b);
      }
    } else {
      epBox.hidden = true;
    }

    document.getElementById("playerIframe").src = buildEmbedUrl(item, state.activeServer, state.season, state.episode);
    document.getElementById("detailsOverlay").hidden = false;
  }

  function openTrailerModal(video) {
    if (!video?.key) return;
    document.getElementById("trailerModalTitle").textContent = video.name || "الإعلان الرسمي";
    document.getElementById("trailerIframe").src = `https://www.youtube.com/embed/${encodeURIComponent(video.key)}?autoplay=1&rel=0`;
    document.getElementById("trailerYoutubeLink").href = `https://www.youtube.com/watch?v=${encodeURIComponent(video.key)}`;
    document.getElementById("trailerOverlay").hidden = false;
  }

  function closeTrailerModal() {
    document.getElementById("trailerOverlay").hidden = true;
    document.getElementById("trailerIframe").src = "";
  }

  function closeDetails(triggerRating) {
    closeTrailerModal();
    document.getElementById("detailsOverlay").hidden = true;
    document.getElementById("playerIframe").src = "";
    document.title = "NEGM MOVIES VIP — شركة النجم للأفلام";
    if (triggerRating && !state.hasRated) {
      openRatingPrompt();
    }
    renderHome();
  }

  function openRatingPrompt() {
    const row = document.getElementById("starsRow");
    row.innerHTML = "";
    for (let i = 1; i <= 5; i++) {
      const b = document.createElement("button");
      b.className = `star-btn ${i <= state.selectedStars ? "active" : ""}`;
      b.textContent = "★";
      b.onclick = () => {
        state.selectedStars = i;
        row.querySelectorAll(".star-btn").forEach((s, idx) => s.classList.toggle("active", idx < i));
      };
      row.appendChild(b);
    }
    document.getElementById("ratingOverlay").hidden = false;
  }

  function switchRoute(route) {
    document.querySelectorAll(".view").forEach((v) => v.classList.remove("active"));
    document.querySelectorAll("[data-route]").forEach((b) => b.classList.toggle("active", b.dataset.route === route));

    if (route === "home") {
      document.getElementById("view-home").classList.add("active");
    } else if (route === "movies" || route === "series" || route === "watchlist") {
      document.getElementById("view-grid").classList.add("active");
      if (state.activeRoute !== route) {
        state.gridGenre = "الكل";
        state.gridYear = "الكل";
        state.gridQuery = "";
        state.gridMinRating = 0;
        state.gridSort = "rating";
        const si = document.getElementById("gridSearchInput");
        if (si) si.value = "";
      }
      state.activeRoute = route;
      renderGridView(route);
    } else if (route === "notifications") {
      state.activeRoute = route;
      document.getElementById("view-notifications").classList.add("active");
      renderNotifications();
    } else if (route === "settings") {
      state.activeRoute = route;
      document.getElementById("view-settings").classList.add("active");
      renderViewingStats();
    } else {
      state.activeRoute = route;
    }
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  const PRIMARY_GENRES = ["أكشن", "دراما", "كوميدي", "رعب"];
  function renderGridView(route) {
    const heading = route === "movies" ? "جميع الأفلام" : route === "series" ? "جميع المسلسلات" : "قائمتي المفضلة";
    document.getElementById("gridHeading").textContent = heading;
    const baseItems = route === "movies" ? state.catalog.filter((i) => i.type === "movie")
      : route === "series" ? state.catalog.filter((i) => i.type === "tv")
      : state.watchlist;

    const counts = {};
    const yearCounts = {};
    baseItems.forEach((it) => {
      (it.genres || []).forEach((g) => { counts[g] = (counts[g] || 0) + 1; });
      const y = String(it.date || "").slice(0, 4);
      if (/^\d{4}$/.test(y)) yearCounts[y] = (yearCounts[y] || 0) + 1;
    });
    const extraGenres = Object.keys(counts).filter((g) => !PRIMARY_GENRES.includes(g));
    const orderedGenres = ["الكل", ...PRIMARY_GENRES, ...extraGenres];
    const sortedYears = Object.keys(yearCounts).sort((a, b) => b.localeCompare(a));

    const searchInput = document.getElementById("gridSearchInput");
    const searchClear = document.getElementById("gridSearchClear");
    if (searchInput && !searchInput.dataset.bound) {
      searchInput.dataset.bound = "1";
      searchInput.addEventListener("input", (ev) => {
        state.gridQuery = ev.target.value;
        renderGridView(state.activeRoute);
      });
    }
    if (searchClear && !searchClear.dataset.bound) {
      searchClear.dataset.bound = "1";
      searchClear.addEventListener("click", () => {
        state.gridQuery = "";
        if (searchInput) searchInput.value = "";
        renderGridView(state.activeRoute);
        searchInput?.focus();
      });
    }
    if (searchClear) searchClear.hidden = !state.gridQuery.trim();

    const genreIcons = { "الكل": "⊞", "أكشن": "🔥", "دراما": "🎬", "كوميدي": "😄", "رعب": "👻" };
    const genresRow = document.getElementById("gridGenres");
    if (genresRow) {
      genresRow.innerHTML = "";
      orderedGenres.forEach((g) => {
        const count = g === "الكل" ? baseItems.length : (counts[g] || 0);
        const btn = document.createElement("button");
        btn.type = "button";
        btn.role = "tab";
        btn.setAttribute("aria-selected", String(state.gridGenre === g));
        btn.className = `chip ${state.gridGenre === g ? "active" : ""}`;
        const icon = genreIcons[g] ? `<span>${genreIcons[g]}</span>` : "";
        btn.innerHTML = `${icon}<span>${escapeHtml(g)}</span><span class="chip-count">(${count})</span>`;
        btn.onclick = () => {
          state.gridGenre = state.gridGenre === g && g !== "الكل" ? "الكل" : g;
          renderGridView(route);
        };
        genresRow.appendChild(btn);
      });
    }

    const yearsRow = document.getElementById("gridYears");
    if (yearsRow) {
      yearsRow.innerHTML = "";
      if (sortedYears.length) {
        const lbl = document.createElement("span");
        lbl.className = "sort-label";
        lbl.textContent = "سنة الإنتاج:";
        yearsRow.appendChild(lbl);

        ["الكل", ...sortedYears].forEach((yr) => {
          const btn = document.createElement("button");
          btn.type = "button";
          const isActive = state.gridYear === yr;
          const cnt = yr === "الكل" ? baseItems.length : yearCounts[yr];
          btn.className = `chip ${isActive ? "active" : ""}`;
          btn.innerHTML = `<span>${yr === "الكل" ? "كل السنوات" : escapeHtml(yr)}</span><span class="chip-count">(${cnt})</span>`;
          btn.onclick = () => {
            state.gridYear = isActive && yr !== "الكل" ? "الكل" : yr;
            renderGridView(route);
          };
          yearsRow.appendChild(btn);
        });
      }
    }

    document.querySelectorAll("#gridSortRow .sort-chip[data-sort]").forEach((btn) => {
      btn.classList.toggle("active", btn.dataset.sort === state.gridSort);
      btn.onclick = () => {
        state.gridSort = btn.dataset.sort;
        renderGridView(route);
      };
    });

    document.querySelectorAll("#gridSortRow .rating-chip[data-rating]").forEach((btn) => {
      const threshold = Number(btn.dataset.rating || 0);
      btn.classList.toggle("active", state.gridMinRating === threshold);
      btn.onclick = () => {
        state.gridMinRating = state.gridMinRating === threshold ? 0 : threshold;
        renderGridView(route);
      };
    });

    const resetAllFilters = () => {
      state.gridGenre = "الكل";
      state.gridYear = "الكل";
      state.gridQuery = "";
      state.gridMinRating = 0;
      if (searchInput) searchInput.value = "";
      renderGridView(route);
    };

    const hasActiveFilters = state.gridGenre !== "الكل" || state.gridYear !== "الكل" || state.gridQuery.trim() !== "" || state.gridMinRating > 0;
    const resetBtn = document.getElementById("gridResetFiltersBtn");
    if (resetBtn) {
      resetBtn.hidden = !hasActiveFilters;
      resetBtn.onclick = resetAllFilters;
    }

    const coreGrid = extractCoreQuery(state.gridQuery);
    let items = baseItems.filter((it) => {
      const matchGenre = state.gridGenre === "الكل" || (it.genres || []).includes(state.gridGenre);
      const itemYear = String(it.date || "").slice(0, 4);
      const matchYear = state.gridYear === "الكل" || itemYear === state.gridYear;
      const matchRating = Number(it.rating || 0) >= state.gridMinRating;
      const matchQuery = matchesSearch(it, coreGrid);
      return matchGenre && matchYear && matchRating && matchQuery;
    });

    if (state.gridSort === "rating") items.sort((a, b) => (b.rating || 0) - (a.rating || 0));
    else if (state.gridSort === "newest") items.sort((a, b) => String(b.date || "").localeCompare(String(a.date || "")));
    else if (state.gridSort === "title") items.sort((a, b) => String(a.title || "").localeCompare(String(b.title || ""), "ar"));

    const countEl = document.getElementById("gridCount");
    if (countEl) countEl.textContent = `${items.length} عمل`;

    const container = document.getElementById("gridContainer");
    container.classList.remove("is-updating");
    void container.offsetWidth;
    container.classList.add("is-updating");

    if (!items.length) {
      container.innerHTML = `
        <div class="empty-grid-state">
          <p class="muted" style="margin-bottom:10px">لا توجد أعمال مطابقة لخيارات البحث والسنة والتصنيف الحالية.</p>
          <button type="button" class="btn btn-primary" id="resetGenreFilterBtn">مسح الفلاتر وعرض الكل</button>
        </div>`;
      document.getElementById("resetGenreFilterBtn")?.addEventListener("click", resetAllFilters);
      return;
    }

    container.innerHTML = "";
    items.forEach((it) => container.appendChild(createCard(it)));
  }

  function renderNotifications() {
    const el = document.getElementById("notifInbox");
    if (!state.notifications.length) {
      el.innerHTML = `<div class="notif-card"><p class="muted">لا توجد إشعارات جديدة حالياً.</p></div>`;
      return;
    }
    el.innerHTML = state.notifications.map((n) => `
      <div class="notif-card">
        <strong style="color:#ffc400">${escapeHtml(n.title)}</strong>
        <p class="muted">${escapeHtml(n.body)}</p>
      </div>`).join("");
  }

  async function performSearch(query) {
    const tKey = activeTmdbKey();
    const apiHint = document.getElementById("searchApiHint");
    if (apiHint) apiHint.hidden = Boolean(tKey);
    const smartBanner = document.getElementById("smartSearchBanner");
    const smart = parseSmartIntent(query);

    if (smartBanner) {
      if (smart) {
        smartBanner.textContent = `🤖 بحث ذكي مصري: ${smart.label}`;
        smartBanner.hidden = false;
      } else {
        smartBanner.hidden = true;
      }
    }

    const effectiveType = state.searchType !== "all" ? state.searchType : (smart?.mediaType || "all");
    let results = [];

    if (smart) {
      results = state.catalog.filter((item) => {
        if (effectiveType !== "all" && item.type !== effectiveType) return false;
        if (smart.year && !String(item.date || "").startsWith(smart.year)) return false;
        if (smart.region?.key === "eg" && !(item.tags?.includes("egyptian") || item.tags?.includes("arabic_series") || /مصري|قاهرة|العباسية/.test(item.overview || ""))) return false;
        if (smart.region?.key === "ar" && !(item.tags?.includes("arabic_movies") || item.tags?.includes("arabic_series") || item.tags?.includes("egyptian"))) return false;
        if (smart.matchedGenres.length) {
          const itemGenres = (item.genres || []).map(normalizeAr);
          const wanted = smart.matchedGenres.map((g) => normalizeAr(g.label));
          if (!wanted.some((w) => itemGenres.some((ig) => ig.includes(w) || w.includes(ig)))) return false;
        }
        return true;
      });
      if (smart.isBestSort) results.sort((a, b) => (b.rating || 0) - (a.rating || 0));

      if (tKey) {
        const discoverTypes = effectiveType === "all" ? ["movie", "tv"] : [effectiveType];
        const fetched = await Promise.all(discoverTypes.map(async (tp) => {
          const params = new URLSearchParams({
            api_key: tKey,
            language: "ar-SA",
            sort_by: smart.isBestSort ? "vote_average.desc" : "popularity.desc",
            "vote_count.gte": smart.region?.country === "EG" ? "15" : "50"
          });
          if (smart.region?.lang) params.set("with_original_language", smart.region.lang);
          if (smart.region?.country) params.set("with_origin_country", smart.region.country);
          if (smart.matchedGenres.length) {
            const gIds = smart.matchedGenres.map((g) => (tp === "tv" ? g.tvId || g.id : g.id)).filter(Boolean);
            if (gIds.length) params.set("with_genres", gIds.join(","));
          }
          if (smart.year) params.set(tp === "tv" ? "first_air_date_year" : "primary_release_year", smart.year);
          try {
            const res = await fetch(`https://api.themoviedb.org/3/discover/${tp}?${params.toString()}`);
            if (!res.ok) return [];
            const data = await res.json();
            return (data.results || []).slice(0, 14).map((r) => ({
              id: r.id,
              title: r.title || r.name,
              originalTitle: r.original_title || r.original_name || r.title || r.name,
              overview: r.overview || "",
              poster: r.poster_path || "",
              backdrop: r.backdrop_path || "",
              rating: r.vote_average || 0,
              date: r.release_date || r.first_air_date || "",
              type: tp,
              genres: smart.matchedGenres.map((g) => g.label)
            }));
          } catch { return []; }
        }));
        const seen = new Set(results.map((x) => `${x.type}-${x.id}`));
        fetched.flat().forEach((r) => {
          if (!seen.has(`${r.type}-${r.id}`)) { seen.add(`${r.type}-${r.id}`); results.push(r); }
        });
      }
    } else {
      const core = extractCoreQuery(query);
      results = state.catalog.filter((item) => {
        if (effectiveType !== "all" && item.type !== effectiveType) return false;
        return matchesSearch(item, core);
      });

      if (tKey && core) {
        try {
          const res = await fetch(`https://api.themoviedb.org/3/search/multi?api_key=${encodeURIComponent(tKey)}&language=ar-SA&query=${encodeURIComponent(core)}`);
          if (res.ok) {
            const data = await res.json();
            const remote = (data.results || [])
              .filter((r) => r.media_type === "movie" || r.media_type === "tv")
              .map((r) => ({
                id: r.id,
                title: r.title || r.name,
                originalTitle: r.original_title || r.original_name || r.title || r.name,
                overview: r.overview || "",
                poster: r.poster_path || "",
                backdrop: r.backdrop_path || "",
                rating: r.vote_average || 0,
                date: r.release_date || r.first_air_date || "",
                type: r.media_type,
                genres: []
              }));
            const seen = new Set(results.map((x) => `${x.type}-${x.id}`));
            remote.forEach((r) => {
              if (!seen.has(`${r.type}-${r.id}`) && (effectiveType === "all" || r.type === effectiveType)) {
                results.push(r);
              }
            });
          }
        } catch {}
      }
    }

    const box = document.getElementById("searchResults");
    box.innerHTML = results.length ? "" : `<p class="muted">لا توجد نتائج مطابقة لبحثك.</p>`;
    results.forEach((it) => {
      const card = createCard(it);
      card.onclick = () => {
        document.getElementById("searchOverlay").hidden = true;
        openDetails(it);
      };
      box.appendChild(card);
    });
  }

  async function hydrateFromTmdbIfConfigured() {
    const tKey = activeTmdbKey();
    if (!tKey) return;
    try {
      const [mRes, tRes] = await Promise.all([
        fetch(`https://api.themoviedb.org/3/trending/movie/week?api_key=${encodeURIComponent(tKey)}&language=ar-SA`),
        fetch(`https://api.themoviedb.org/3/trending/tv/week?api_key=${encodeURIComponent(tKey)}&language=ar-SA`)
      ]);
      const mData = mRes.ok ? await mRes.json() : { results: [] };
      const tData = tRes.ok ? await tRes.json() : { results: [] };
      const mapped = [
        ...(mData.results || []).slice(0, 12).map((r) => ({ id: r.id, title: r.title, originalTitle: r.original_title || r.title, overview: r.overview || "", poster: r.poster_path, backdrop: r.backdrop_path, rating: r.vote_average || 0, date: r.release_date || "", type: "movie", genres: [], tags: ["featured", "top10", "popular"] })),
        ...(tData.results || []).slice(0, 10).map((r) => ({ id: r.id, title: r.name, originalTitle: r.original_name || r.name, overview: r.overview || "", poster: r.poster_path, backdrop: r.backdrop_path, rating: r.vote_average || 0, date: r.first_air_date || "", type: "tv", genres: [], tags: ["top10", "popular_tv"] }))
      ];
      if (mapped.length) {
        const seen = new Set(mapped.map((x) => `${x.type}-${x.id}`));
        state.catalog = [...mapped, ...CURATED.filter((c) => !seen.has(`${c.type}-${c.id}`))];
        renderHome();
        applyPublisherFollowUi();
      }
    } catch {}
  }

  function handleHashRoute() {
    const m = window.location.hash.match(/^#\/(movie|tv)\/(\d+)/);
    if (!m) return;
    const type = m[1];
    const id = Number(m[2]);
    const match = state.catalog.find((x) => x.id === id && x.type === type) || state.catalog.find((x) => x.id === id);
    if (match) openDetails(match);
  }

  // Wire UI Events & Side Drawer
  const sideDrawer = document.getElementById("sideDrawer");
  const drawerBackdrop = document.getElementById("drawerBackdrop");
  const setDrawerOpen = (open) => {
    if (sideDrawer) sideDrawer.hidden = !open;
    if (drawerBackdrop) drawerBackdrop.hidden = !open;
  };
  document.getElementById("openDrawerBtn")?.addEventListener("click", () => setDrawerOpen(true));
  document.getElementById("closeDrawerBtn")?.addEventListener("click", () => setDrawerOpen(false));
  drawerBackdrop?.addEventListener("click", () => setDrawerOpen(false));

  document.getElementById("brandHomeBtn").onclick = () => switchRoute("home");
  document.querySelectorAll("[data-route]").forEach((btn) => {
    btn.onclick = () => {
      setDrawerOpen(false);
      switchRoute(btn.dataset.route);
    };
  });
  document.getElementById("openNotifBtn").onclick = () => switchRoute("notifications");
  document.getElementById("openSettingsBtn").onclick = () => switchRoute("settings");
  const openSearch = () => {
    setDrawerOpen(false);
    document.getElementById("searchOverlay").hidden = false;
    document.getElementById("searchInput").focus();
    performSearch("");
  };
  document.getElementById("openSearchBtn").onclick = openSearch;
  document.getElementById("drawerSearchBtn")?.addEventListener("click", openSearch);
  document.getElementById("publisherFollowBtn")?.addEventListener("click", () => {
    state.followingPublisher = !state.followingPublisher;
    localStorage.setItem("negm_following_publisher", state.followingPublisher ? "true" : "false");
    applyPublisherFollowUi();
    showToast(state.followingPublisher ? "تمت متابعة شركة نجم فيلم ✓" : "تم إلغاء المتابعة");
  });
  document.querySelectorAll("#themeSwatches .theme-swatch").forEach((btn) => {
    btn.addEventListener("click", () => {
      applyTheme(btn.dataset.theme);
      showToast(`تم تفعيل مظهر ${THEME_LABELS[state.themeAccent]}`);
    });
  });
  document.getElementById("sandboxToggle")?.addEventListener("change", (ev) => {
    applySandboxState(ev.target.checked);
    showToast(ev.target.checked ? "تم تفعيل Sandbox — حظر صامت على طريقة Brave" : "تم إيقاف Sandbox — تحذير قبل فتح الروابط الخارجية");
  });
  document.getElementById("closeTrailerBtn")?.addEventListener("click", closeTrailerModal);
  document.getElementById("trailerOverlay")?.addEventListener("click", (ev) => {
    if (ev.target.id === "trailerOverlay") closeTrailerModal();
  });
  document.getElementById("externalWarnNoBtn")?.addEventListener("click", () => {
    const ov = document.getElementById("externalWarnOverlay");
    if (ov) { ov.hidden = true; ov.dataset.pendingUrl = ""; }
  });
  document.getElementById("externalWarnYesBtn")?.addEventListener("click", () => {
    const ov = document.getElementById("externalWarnOverlay");
    const target = ov?.dataset.pendingUrl || "";
    if (ov) { ov.hidden = true; ov.dataset.pendingUrl = ""; }
    if (target) window.open(target, "_blank", "noopener,noreferrer");
  });
  document.getElementById("closeSearchBtn").onclick = () => { document.getElementById("searchOverlay").hidden = true; };
  document.getElementById("searchGoSettingsBtn")?.addEventListener("click", () => {
    document.getElementById("searchOverlay").hidden = true;
    switchRoute("settings");
    document.getElementById("tmdbKeyInput")?.focus();
  });
  document.getElementById("searchInput").oninput = (e) => performSearch(e.target.value);
  document.querySelectorAll("#searchOverlay [data-type]").forEach((b) => {
    b.onclick = () => {
      state.searchType = b.dataset.type;
      document.querySelectorAll("#searchOverlay [data-type]").forEach((x) => x.classList.toggle("active", x === b));
      performSearch(document.getElementById("searchInput").value);
    };
  });

  document.getElementById("closeDetailsBtn").onclick = () => closeDetails(true);
  document.getElementById("finishWatchingBtn").onclick = () => closeDetails(true);
  document.getElementById("detailsPlayBtn").onclick = () => {
    const player = document.getElementById("playerSection");
    if (player) player.scrollIntoView({ behavior: "smooth", block: "center" });
    showToast("جاري تشغيل العمل...");
  };
  document.getElementById("playerPipBtn")?.addEventListener("click", async () => {
    const activeUrl = document.getElementById("playerIframe")?.src || "";
    if (!activeUrl) {
      showToast("اختر عملاً للتشغيل أولاً");
      return;
    }
    if ("documentPictureInPicture" in window) {
      try {
        const pipWin = await window.documentPictureInPicture.requestWindow({ width: 480, height: 270 });
        pipWin.document.body.style.margin = "0";
        pipWin.document.body.style.background = "#000";
        const frame = pipWin.document.createElement("iframe");
        frame.src = activeUrl;
        frame.style.width = "100vw";
        frame.style.height = "100vh";
        frame.style.border = "0";
        frame.allow = "accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen";
        frame.allowFullscreen = true;
        pipWin.document.body.appendChild(frame);
        showToast("تم فتح وضع صورة داخل صورة");
        return;
      } catch (err) {
        // Fallback below when user gesture/browser denies Document PiP
      }
    }
    showToast("وضع PiP المباشر محجوب داخل iframe — استخدم زر فتح في تبويب جديد");
  });
  document.getElementById("playerCastBtn")?.addEventListener("click", () => {
    const activeUrl = document.getElementById("playerIframe")?.src || "";
    if (!activeUrl) {
      showToast("اختر عملاً للتشغيل أولاً");
      return;
    }
    showToast("للبث على التلفاز: افتح قائمة المتصفح (⋮) واختر Cast / بث، أو افتح المشغل في تبويب جديد");
  });
  document.getElementById("playerOpenTabBtn")?.addEventListener("click", () => {
    const activeUrl = document.getElementById("playerIframe")?.src || "";
    if (!activeUrl) {
      showToast("اختر عملاً للتشغيل أولاً");
      return;
    }
    if (!state.sandboxEnabled) {
      confirmOrOpenExternal(activeUrl);
      return;
    }
    window.open(activeUrl, "_blank", "noopener,noreferrer");
  });
  document.getElementById("detailsMoreBtn").onclick = (ev) => {
    ev.stopPropagation();
    const menu = document.getElementById("playbackMenu");
    const open = menu.hidden;
    menu.hidden = !open;
    ev.currentTarget.setAttribute("aria-expanded", String(open));
  };
  document.getElementById("menuDownloadBtn").onclick = () => {
    document.getElementById("playbackMenu").hidden = true;
    document.getElementById("detailsMoreBtn")?.setAttribute("aria-expanded", "false");
    if (!state.activeItem) return;
    const direct = window.prompt(
      "السيرفرات الخارجية (vidsrc / multiembed) لا تتيح رابط MP4 مباشر تلقائياً.\nلتحميل الفيلم على جهازك، الصق رابط فيديو مباشر (https://...mp4):",
      state.activeItem.directVideoUrl || ""
    );
    if (!direct) return;
    const clean = direct.trim();
    if (!/^https?:\/\//i.test(clean)) {
      showToast("يرجى إدخال رابط يبدأ بـ https://");
      return;
    }
    const a = document.createElement("a");
    a.href = clean;
    a.download = `${state.activeItem.id}.mp4`;
    a.target = "_blank";
    a.rel = "noopener";
    document.body.appendChild(a);
    a.click();
    a.remove();
    showToast("تم بدء تحميل الرابط المباشر");
  };
  document.addEventListener("click", (ev) => {
    const menu = document.getElementById("playbackMenu");
    const btn = document.getElementById("detailsMoreBtn");
    if (menu && !menu.hidden && !menu.contains(ev.target) && ev.target !== btn) {
      menu.hidden = true;
      btn?.setAttribute("aria-expanded", "false");
    }
  });
  document.getElementById("closeActorBtn").onclick = () => {
    document.getElementById("actorOverlay").hidden = true;
  };
  document.getElementById("actorOverlay").onclick = (ev) => {
    if (ev.target.id === "actorOverlay") ev.currentTarget.hidden = true;
  };
  document.getElementById("detailsListBtn").onclick = () => {
    if (!state.activeItem) return;
    toggleWatchlist(state.activeItem);
    document.getElementById("detailsListBtn").textContent = isInWatchlist(state.activeItem) ? "✓ في قائمتي" : "+ قائمتي";
  };
  document.getElementById("detailsShareBtn").onclick = () => {
    if (!state.activeItem) return;
    const url = buildShareUrl(state.activeItem);
    navigator.clipboard?.writeText(url).then(() => showToast("تم نسخ رابط العمل المباشر"));
  };

  document.getElementById("tmdbKeyInput").value = state.tmdbKey;
  document.getElementById("siteBaseUrlInput").value = state.siteBaseUrl;
  document.getElementById("saveSettingsBtn").onclick = () => {
    state.tmdbKey = document.getElementById("tmdbKeyInput").value.trim();
    state.siteBaseUrl = document.getElementById("siteBaseUrlInput").value.trim();
    localStorage.setItem("negm_tmdb_key", state.tmdbKey);
    localStorage.setItem("negm_site_url", state.siteBaseUrl);
    showToast("تم حفظ الإعدادات");
    hydrateFromTmdbIfConfigured();
  };
  function recordWatchStat(item) {
    if (!item) return;
    if (!state.watchStats) {
      state.watchStats = { movieViews: 0, seriesViews: 0, movieMinutes: 0, seriesMinutes: 0, genres: {} };
    }
    if (item.type === "tv") {
      state.watchStats.seriesViews += 1;
      state.watchStats.seriesMinutes += 45;
    } else {
      state.watchStats.movieViews += 1;
      state.watchStats.movieMinutes += 110;
    }
    (item.genres || []).forEach((g) => {
      state.watchStats.genres[g] = (state.watchStats.genres[g] || 0) + 1;
    });
    saveJson("negm_watch_stats", state.watchStats);
  }

  function renderViewingStats() {
    const s = state.watchStats || { movieViews: 0, seriesViews: 0, movieMinutes: 0, seriesMinutes: 0, genres: {} };
    let movieViews = Number(s.movieViews || 0);
    let seriesViews = Number(s.seriesViews || 0);
    let totalMinutes = Number(s.movieMinutes || 0) + Number(s.seriesMinutes || 0);
    let genres = s.genres || {};

    if (movieViews + seriesViews === 0 && state.continueList.length) {
      state.continueList.forEach((it) => {
        if (it.type === "tv") { seriesViews += 1; totalMinutes += 45; }
        else { movieViews += 1; totalMinutes += 110; }
        (it.genres || []).forEach((g) => { genres[g] = (genres[g] || 0) + 1; });
      });
    }

    const totalViews = movieViews + seriesViews;
    const h = Math.floor(totalMinutes / 60);
    const m = totalMinutes % 60;
    const hoursLabel = totalMinutes === 0 ? "0 د" : m === 0 ? `${h} س` : h === 0 ? `${m} د` : `${h} س ${m} د`;
    const topGenre = Object.entries(genres).sort((a, b) => b[1] - a[1])[0]?.[0] || "—";

    const setText = (id, val) => { const el = document.getElementById(id); if (el) el.textContent = val; };
    setText("statsTotalHours", hoursLabel);
    setText("statsTotalViews", String(totalViews));
    setText("statsMovieCount", String(movieViews));
    setText("statsSeriesCount", String(seriesViews));
    setText("statsWatchlistCount", String(state.watchlist.length));
    setText("statsTopGenre", `التصنيف: ${topGenre}`);

    const ratioWrap = document.getElementById("statsRatioWrap");
    if (ratioWrap) {
      ratioWrap.hidden = totalViews === 0;
      if (totalViews > 0) {
        const moviePct = Math.round((movieViews / totalViews) * 100);
        setText("statsMoviePct", `الأفلام ${moviePct}%`);
        setText("statsSeriesPct", `المسلسلات ${100 - moviePct}%`);
        const fill = document.getElementById("statsRatioFill");
        if (fill) fill.style.width = `${moviePct}%`;
      }
    }
    setText(
      "statsHint",
      totalViews === 0
        ? "ابدأ مشاهدة الأفلام والمسلسلات ليتم حساب إجمالي ساعاتك وإحصائياتك تلقائياً."
        : `التصنيف الأكثر مشاهدة: ${topGenre} • يُحسب التقدير بناءً على متوسط مدة الفيلم أو الحلقة.`
    );
  }

  document.getElementById("clearHistoryBtn").onclick = () => {
    state.continueList = [];
    state.watchStats = { movieViews: 0, seriesViews: 0, movieMinutes: 0, seriesMinutes: 0, genres: {} };
    saveJson("negm_continue", []);
    saveJson("negm_watch_stats", state.watchStats);
    renderHome();
    renderViewingStats();
    showToast("تم مسح سجل المشاهدة وإعادة ضبط الإحصائيات");
  };

  // JSON Backup Export & Import (cross-compatible with Android backup JSON)
  document.getElementById("exportBackupBtn")?.addEventListener("click", () => {
    const payload = {
      app: "NEGM_MOVIES_VIP",
      version: 1,
      exportedAt: Date.now(),
      watchlist: state.watchlist,
      watchHistory: state.continueList,
      continueWatching: state.continueList,
      watchStats: state.watchStats
    };
    const blob = new Blob([JSON.stringify(payload, null, 2)], { type: "application/json;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const stamp = new Date().toISOString().slice(0, 10);
    const a = document.createElement("a");
    a.href = url;
    a.download = `negm-movies-backup-${stamp}.json`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
    showToast("تم تصدير النسخة الاحتياطية بنجاح (JSON)");
  });

  const normalizeImportedItem = (raw) => {
    const m = raw && raw.media ? raw.media : raw;
    if (!m || !m.id) return null;
    return {
      id: Number(m.id),
      title: m.title || m.originalTitle || `#${m.id}`,
      originalTitle: m.originalTitle || m.title || "",
      overview: m.overview || "",
      poster: m.poster || m.posterPath || "",
      backdrop: m.backdrop || m.backdropPath || "",
      rating: Number(m.rating || 0),
      date: m.date || m.releaseDate || "",
      type: (m.type || m.mediaType) === "tv" ? "tv" : "movie",
      genres: Array.isArray(m.genres) ? m.genres : []
    };
  };

  const mergeByKey = (incoming, existing) => {
    const out = [];
    const seen = new Set();
    [...incoming, ...existing].forEach((it) => {
      if (!it || !it.id) return;
      const k = `${it.type}-${it.id}`;
      if (!seen.has(k)) { seen.add(k); out.push(it); }
    });
    return out;
  };

  document.getElementById("importBackupBtn")?.addEventListener("click", () => {
    document.getElementById("importBackupInput")?.click();
  });

  document.getElementById("importBackupInput")?.addEventListener("change", async (ev) => {
    const file = ev.target.files?.[0];
    ev.target.value = "";
    if (!file) return;
    try {
      const text = await file.text();
      const data = JSON.parse(text);
      const inWatchlist = Array.isArray(data.watchlist) ? data.watchlist.map(normalizeImportedItem).filter(Boolean) : [];
      const rawHistory = Array.isArray(data.watchHistory) ? data.watchHistory : [];
      const rawContinue = Array.isArray(data.continueWatching) ? data.continueWatching : [];
      const inContinue = [...rawContinue, ...rawHistory].map(normalizeImportedItem).filter(Boolean);

      if (!inWatchlist.length && !inContinue.length && !data.watchStats) {
        showToast("الملف لا يحتوي على بيانات صالحة للاسترجاع");
        return;
      }

      if (inWatchlist.length) {
        state.watchlist = mergeByKey(inWatchlist, state.watchlist);
        saveJson("negm_watchlist", state.watchlist);
      }
      if (inContinue.length) {
        state.continueList = mergeByKey(inContinue, state.continueList).slice(0, 40);
        saveJson("negm_continue", state.continueList);
      }
      if (data.watchStats && typeof data.watchStats === "object") {
        state.watchStats = {
          movieViews: Math.max(Number(state.watchStats?.movieViews || 0), Number(data.watchStats.movieViews || 0)),
          seriesViews: Math.max(Number(state.watchStats?.seriesViews || 0), Number(data.watchStats.seriesViews || 0)),
          movieMinutes: Math.max(Number(state.watchStats?.movieMinutes || 0), Number(data.watchStats.movieMinutes || 0)),
          seriesMinutes: Math.max(Number(state.watchStats?.seriesMinutes || 0), Number(data.watchStats.seriesMinutes || 0)),
          genres: { ...(state.watchStats?.genres || {}), ...(data.watchStats.genres || {}) }
        };
        saveJson("negm_watch_stats", state.watchStats);
      }

      renderHome();
      renderViewingStats();
      showToast(`تم الاسترجاع: ${inWatchlist.length} مفضلة • ${inContinue.length} سجل`);
    } catch {
      showToast("تعذّر قراءة ملف JSON — تأكد من صحة الملف");
    }
  });

  document.getElementById("requestWebNotifBtn").onclick = async () => {
    if ("Notification" in window) {
      const res = await Notification.requestPermission();
      showToast(res === "granted" ? "تم تفعيل الإشعارات بنجاح" : "تم حفظ اختيارك");
    }
  };

  document.getElementById("acceptNotifPromptBtn").onclick = async () => {
    localStorage.setItem("negm_notif_prompted", "true");
    document.getElementById("notifPromptOverlay").hidden = true;
    if ("Notification" in window) await Notification.requestPermission();
  };
  document.getElementById("dismissNotifPromptBtn").onclick = () => {
    localStorage.setItem("negm_notif_prompted", "true");
    document.getElementById("notifPromptOverlay").hidden = true;
  };

  document.getElementById("submitRatingBtn").onclick = () => {
    localStorage.setItem("negm_has_rated", "true");
    localStorage.setItem("negm_rating_stars", String(state.selectedStars));
    localStorage.setItem("negm_rating_feedback", document.getElementById("ratingFeedback").value.trim());
    state.hasRated = true;
    document.getElementById("ratingOverlay").hidden = true;
    showToast("شكراً لتقييمك! لن تظهر هذه الرسالة مجدداً.");
  };
  document.getElementById("skipRatingBtn").onclick = () => {
    localStorage.setItem("negm_has_rated", "true");
    state.hasRated = true;
    document.getElementById("ratingOverlay").hidden = true;
  };

  // Egyptian smart search suggestions
  const sugBox = document.getElementById("searchSuggestions");
  ["فيلم عربي مصري", "فيلم اكشن", "مسلسل رعب", "كوميدي مصري", "أفضل أفلام 2024", "مسلسل كوري", "كيرة والجن", "Dune", "الفيل الأزرق", "الحشاشين", "Breaking Bad"].forEach((s) => {
    const b = document.createElement("button");
    b.className = "chip";
    b.textContent = s;
    b.onclick = () => {
      document.getElementById("searchInput").value = s;
      performSearch(s);
    };
    sugBox.appendChild(b);
  });

  if ("serviceWorker" in navigator) {
    navigator.serviceWorker.register("./sw.js").catch(() => {});
  }

  function initVipParticles() {
    const canvas = document.getElementById("vipParticlesCanvas");
    if (!canvas || !canvas.getContext) return;
    if (window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;

    const ctx = canvas.getContext("2d");
    const colors = [
      "rgba(255, 196, 0, ",   // Cinema Gold
      "rgba(255, 65, 45, ",   // VIP Crimson
      "rgba(255, 224, 150, "  // Champagne Spark
    ];
    let width = 0;
    let height = 0;
    let rafId = null;
    let particles = [];

    const createParticle = (startRandomY) => ({
      x: Math.random() * width,
      y: startRandomY ? Math.random() * height : height + Math.random() * 60,
      radius: 0.9 + Math.random() * 2.4,
      speedY: 0.14 + Math.random() * 0.34,
      driftX: (Math.random() - 0.5) * 0.22,
      swayPhase: Math.random() * Math.PI * 2,
      swaySpeed: 0.004 + Math.random() * 0.008,
      baseAlpha: 0.18 + Math.random() * 0.42,
      twinklePhase: Math.random() * Math.PI * 2,
      twinkleSpeed: 0.015 + Math.random() * 0.025,
      color: colors[Math.floor(Math.random() * colors.length)]
    });

    const resize = () => {
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      width = window.innerWidth;
      height = window.innerHeight;
      canvas.width = Math.floor(width * dpr);
      canvas.height = Math.floor(height * dpr);
      canvas.style.width = `${width}px`;
      canvas.style.height = `${height}px`;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      const targetCount = Math.min(44, Math.max(18, Math.floor(width / 32)));
      particles = Array.from({ length: targetCount }, () => createParticle(true));
    };

    const draw = () => {
      ctx.clearRect(0, 0, width, height);
      for (let i = 0; i < particles.length; i++) {
        const p = particles[i];
        p.swayPhase += p.swaySpeed;
        p.twinklePhase += p.twinkleSpeed;
        p.y -= p.speedY;
        p.x += p.driftX + Math.sin(p.swayPhase) * 0.18;

        if (p.y < -20 || p.x < -20 || p.x > width + 20) {
          particles[i] = createParticle(false);
          continue;
        }

        const alpha = Math.max(0.05, p.baseAlpha * (0.65 + 0.35 * Math.sin(p.twinklePhase)));
        const grad = ctx.createRadialGradient(p.x, p.y, 0, p.x, p.y, p.radius * 3.4);
        grad.addColorStop(0, `${p.color}${alpha.toFixed(3)})`);
        grad.addColorStop(1, `${p.color}0)`);
        ctx.fillStyle = grad;
        ctx.beginPath();
        ctx.arc(p.x, p.y, p.radius * 3.4, 0, Math.PI * 2);
        ctx.fill();
      }
      rafId = window.requestAnimationFrame(draw);
    };

    const start = () => {
      if (rafId == null && !document.hidden) rafId = window.requestAnimationFrame(draw);
    };
    const stop = () => {
      if (rafId != null) {
        window.cancelAnimationFrame(rafId);
        rafId = null;
      }
    };

    resize();
    window.addEventListener("resize", resize, { passive: true });
    document.addEventListener("visibilitychange", () => (document.hidden ? stop() : start()));
    start();
  }

  function initCinemaIntro() {
    const intro = document.getElementById("cinemaIntro");
    if (!intro) return;
    const reduced = window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    if (reduced || sessionStorage.getItem("negm_intro_seen") === "1") return;

    sessionStorage.setItem("negm_intro_seen", "1");
    intro.hidden = false;
    let dismissed = false;
    const dismiss = () => {
      if (dismissed) return;
      dismissed = true;
      intro.classList.add("is-leaving");
      setTimeout(() => { intro.hidden = true; }, 520);
    };
    intro.addEventListener("click", dismiss);
    document.getElementById("introSkipBtn")?.addEventListener("click", (ev) => {
      ev.stopPropagation();
      dismiss();
    });
    setTimeout(dismiss, 2450);
  }

  applyTheme(state.themeAccent);
  applySandboxState(state.sandboxEnabled);
  applyPublisherFollowUi();
  initCinemaIntro();
  initVipParticles();
  renderHome();
  handleHashRoute();
  hydrateFromTmdbIfConfigured();
  if (!state.hasPromptedNotif) {
    setTimeout(() => { document.getElementById("notifPromptOverlay").hidden = false; }, 2900);
  }
})();
