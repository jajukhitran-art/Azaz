package com.example.data.catalog

import com.example.R
import com.example.data.model.CastMember
import com.example.data.model.Episode
import com.example.data.model.KDrama
import com.example.data.model.StreamingPlatform

object KDramaCatalog {

    private val netflix = StreamingPlatform(
        name = "Netflix",
        regionNote = "Global • Hindi & EN Sub",
        officialUrl = "https://www.netflix.com/browse/genre/2638104",
        badgeColorHex = 0xFFE50914
    )
    private val viki = StreamingPlatform(
        name = "Rakuten Viki",
        regionNote = "Global • Community Subtitles",
        officialUrl = "https://www.viki.com/explore?country=korea",
        badgeColorHex = 0xFF1C9BEF
    )
    private val disneyPlus = StreamingPlatform(
        name = "Disney+",
        regionNote = "Asia & Select Regions",
        officialUrl = "https://www.disneyplus.com",
        badgeColorHex = 0xFF3B66F5
    )
    private val primeVideo = StreamingPlatform(
        name = "Prime Video",
        regionNote = "India & Global",
        officialUrl = "https://www.primevideo.com",
        badgeColorHex = 0xFF00A8E1
    )
    private val tving = StreamingPlatform(
        name = "TVING",
        regionNote = "Korea Original Broadcast",
        officialUrl = "https://www.tving.com",
        badgeColorHex = 0xFFFF2F6E
    )
    private val kocowa = StreamingPlatform(
        name = "KOCOWA+",
        regionNote = "Americas & Europe",
        officialUrl = "https://www.kocowa.com",
        badgeColorHex = 0xFF8C52FF
    )

    val allGenres = listOf(
        "All", "Romance", "Thriller", "Historical", "Fantasy", "Comedy", "Medical", "Mystery", "Action"
    )

    val allPlatforms = listOf("All", "Netflix", "Rakuten Viki", "Disney+", "Prime Video", "TVING")

    val allLanguages = listOf("All", "Hindi Dubbed", "Hindi Sub", "English Dubbed", "Korean")

    val dramas: List<KDrama> = listOf(
        KDrama(
            id = "when-life-gives-you-tangerines",
            title = "When Life Gives You Tangerines",
            koreanTitle = "폭싹 속았수다",
            releaseDate = "Mar 7, 2025",
            releaseYear = 2025,
            sortOrder = 100,
            rating = 9.3,
            totalEpisodes = 16,
            airingStatus = "Airing",
            nextEpisodeLabel = "Episode 13 • Spring Promises",
            nextEpisodeAirDay = "Fri, 9:00 PM IST",
            genres = listOf("Romance", "Slice of Life", "Historical"),
            synopsis = "Across four breathtaking seasons on Jeju Island, spirited rebel Ae-sun and steadfast admirer Gwan-sik weather poverty, family trials, and the sweeping tide of Korean history. A tender, luminous love letter to mothers, daughters, and enduring devotion.",
            cast = listOf(
                CastMember("IU (Lee Ji-eun)", "Oh Ae-sun", "IU"),
                CastMember("Park Bo-gum", "Yang Gwan-sik", "PB"),
                CastMember("Moon So-ri", "Older Ae-sun", "MS"),
                CastMember("Park Hae-joon", "Older Gwan-sik", "PH")
            ),
            platforms = listOf(netflix, tving),
            episodes = listOf(
                Episode(1, "Spring in a Blink", "Mar 7, 2025", 62, "On windswept Jeju Island, young Ae-sun dreams of Seoul poetry while Gwan-sik quietly defends her every step."),
                Episode(2, "Sassy First Love", "Mar 7, 2025", 60, "A daring midnight boat ride puts their fragile secret and family expectations to the test."),
                Episode(3, "Yesterday Was Your Spring", "Mar 14, 2025", 64, "Seasons shift as promises made under tangerine blossoms collide with hard realities."),
                Episode(4, "The Blazing Summer", "Mar 14, 2025", 61, "Gwan-sik refuses to stay silent when unfairness threatens the life they are building together."),
                Episode(5, "A Full Ship of Midsummer Night", "Mar 21, 2025", 65, "The harbor holds its breath as a sudden storm tests love and resilience.", isNew = true),
                Episode(6, "Living Only in Dreams", "Mar 28, 2025", 58, "Letters across time remind Ae-sun of who she swore she would become.", isNew = true)
            ),
            posterResId = R.drawable.img_poster_romance_rain_1798236302108,
            posterTintHex = 0xFFFF5C9D,
            audioLanguages = listOf("Hindi Dubbed", "Korean", "English Dubbed", "Hindi Sub", "English Sub"),
            isFeatured = true,
            isNewRelease = true
        ),
        KDrama(
            id = "dear-hongrang",
            title = "Dear Hongrang",
            koreanTitle = "탄금",
            releaseDate = "May 16, 2025",
            releaseYear = 2025,
            sortOrder = 99,
            rating = 8.9,
            totalEpisodes = 11,
            airingStatus = "Upcoming",
            nextEpisodeLabel = "Premiere Ep 1 • The Return",
            nextEpisodeAirDay = "Sat, 8:30 PM IST",
            genres = listOf("Historical", "Mystery", "Romance"),
            synopsis = "When the heir of a powerful Joseon merchant guild returns after vanishing twelve years ago with no memory of his past, his fierce stepsister Jae-yi is the only one who doubts his identity—yet she cannot resist the magnetic bond growing between them.",
            cast = listOf(
                CastMember("Lee Jae-wook", "Hong-rang", "LJ"),
                CastMember("Jo Bo-ah", "Jae-yi", "JB"),
                CastMember("Jung Ga-ram", "Mu-jin", "JG"),
                CastMember("Uhm Ji-won", "Min Yeon-ui", "UJ")
            ),
            platforms = listOf(netflix),
            episodes = listOf(
                Episode(1, "The Return Beneath Lanterns", "May 16, 2025", 66, "A stranger bearing the guild seal walks through the mist after twelve vanished winters.", isNew = true),
                Episode(2, "Two Shadows, One Name", "May 16, 2025", 63, "Jae-yi uncovers a hidden ledger while Hong-rang confronts ruthless palace rivals."),
                Episode(3, "Ink & Blood", "May 23, 2025", 61, "A moonlight ambush forces the pair to flee through the ancient bamboo valley."),
                Episode(4, "Moonlit Confession", "May 23, 2025", 64, "Suspicions blur into quiet devotion inside the abandoned pavilion.")
            ),
            posterResId = R.drawable.img_poster_palace_moon_1798236303684,
            posterTintHex = 0xFFCBB2FE,
            audioLanguages = listOf("Hindi Dubbed", "Korean", "English Dubbed", "Hindi Sub", "English Sub"),
            isFeatured = true,
            isNewRelease = true
        ),
        KDrama(
            id = "when-the-phone-rings",
            title = "When the Phone Rings",
            koreanTitle = "지금 거신 전화는",
            releaseDate = "Nov 22, 2024",
            releaseYear = 2024,
            sortOrder = 95,
            rating = 8.8,
            totalEpisodes = 12,
            airingStatus = "Completed",
            nextEpisodeLabel = null,
            nextEpisodeAirDay = null,
            genres = listOf("Thriller", "Romance", "Mystery"),
            synopsis = "A picture-perfect presidential spokesperson and his mute sign-language interpreter wife have lived in icy silence for three years—until a chilling ransom call at midnight shatters their arranged marriage and exposes decades of fierce hidden love.",
            cast = listOf(
                CastMember("Yoo Yeon-seok", "Baek Sa-eon", "YY"),
                CastMember("Chae Soo-bin", "Hong Hee-joo", "CS"),
                CastMember("Heo Nam-jun", "Ji Sang-woo", "HN"),
                CastMember("Jang Gyu-ri", "Na Yu-ri", "JG")
            ),
            platforms = listOf(netflix, viki),
            episodes = listOf(
                Episode(1, "406 Calling", "Nov 22, 2024", 68, "One threatening ring forces Sa-eon to confront what he truly feels for his silent wife."),
                Episode(2, "Behind the Glass Wall", "Nov 23, 2024", 65, "Hee-joo uses a voice modulator to negotiate directly with her husband."),
                Episode(3, "Smoke and Echoes", "Nov 29, 2024", 64, "A rooftop confrontation reveals the kidnapper knows their deepest secret."),
                Episode(4, "Say My Name", "Nov 30, 2024", 67, "Under city rain, their carefully guarded distance finally breaks."),
                Episode(5, "Two Voices in the Dark", "Dec 6, 2024", 69, "Sa-eon quietly begins learning sign language to reach her heart.")
            ),
            posterResId = R.drawable.img_poster_thriller_neon_1798236303424,
            posterTintHex = 0xFFFF5C9D,
            audioLanguages = listOf("Hindi Dubbed", "Korean", "Hindi Sub", "English Sub"),
            isFeatured = true,
            isNewRelease = true
        ),
        KDrama(
            id = "resident-playbook",
            title = "Resident Playbook",
            koreanTitle = "언젠가는 슬기로울 전공의생활",
            releaseDate = "Apr 12, 2025",
            releaseYear = 2025,
            sortOrder = 98,
            rating = 8.7,
            totalEpisodes = 12,
            airingStatus = "Airing",
            nextEpisodeLabel = "Episode 9 • Midnight Rounds",
            nextEpisodeAirDay = "Sat, 7:30 PM IST",
            genres = listOf("Medical", "Comedy", "Romance"),
            synopsis = "First-year OB-GYN residents at Jongno Yulje Medical Center juggle exhausting night shifts, nervous deliveries, coffee-fueled friendships, and unexpected hallway crushes while learning how to hold life's most fragile beginnings.",
            cast = listOf(
                CastMember("Go Youn-jung", "Oh Yi-young", "GY"),
                CastMember("Shin Si-ah", "Pyo Nam-kyung", "SS"),
                CastMember("Kang You-seok", "Um Jae-il", "KY"),
                CastMember("Jung Joon-won", "Goo Do-won", "JJ")
            ),
            platforms = listOf(netflix, tving),
            episodes = listOf(
                Episode(1, "First Breath, First Panic", "Apr 12, 2025", 72, "Four exhausted interns survive their chaotic very first delivery ward shift."),
                Episode(2, "Pager Never Sleeps", "Apr 13, 2025", 70, "A mentor's stern advice saves Yi-young from quitting at 3 AM."),
                Episode(3, "Coffee on the Rooftop", "Apr 19, 2025", 69, "Shared takeout noodles turn reluctant rivals into real allies.", isNew = true),
                Episode(4, "Heartbeat Steady", "Apr 20, 2025", 71, "A complicated emergency bonds the entire night team forever.", isNew = true)
            ),
            posterResId = R.drawable.img_hero_seoul_night_1798236301484,
            posterTintHex = 0xFFFF85B5,
            audioLanguages = listOf("Hindi Dubbed", "Korean", "Hindi Sub", "English Sub"),
            isNewRelease = true
        ),
        KDrama(
            id = "love-scout",
            title = "Love Scout",
            koreanTitle = "나의 완벽한 비서",
            releaseDate = "Jan 3, 2025",
            releaseYear = 2025,
            sortOrder = 96,
            rating = 8.6,
            totalEpisodes = 12,
            airingStatus = "Completed",
            nextEpisodeLabel = null,
            nextEpisodeAirDay = null,
            genres = listOf("Romance", "Comedy"),
            synopsis = "A fiercely driven CEO who only knows how to win at work meets her exact opposite: a warm, remarkably attentive single-dad secretary who quietly transforms her chaotic life into something gentle and unforgettable.",
            cast = listOf(
                CastMember("Han Ji-min", "Kang Ji-yoon", "HJ"),
                CastMember("Lee Jun-hyuk", "Yu Eun-ho", "LJ"),
                CastMember("Kim Do-hoon", "Woo Jeong-hoon", "KD"),
                CastMember("Kim Yoon-hye", "Jung Su-hyun", "KY")
            ),
            platforms = listOf(viki, netflix, kocowa),
            episodes = listOf(
                Episode(1, "Zero Margin for Error", "Jan 3, 2025", 64, "Ji-yoon fires her tenth assistant just before Eun-ho walks into the boardroom."),
                Episode(2, "Warm Vanilla Latte", "Jan 4, 2025", 62, "Sticky notes and quiet kindness chip away at Ji-yoon's icy armor."),
                Episode(3, "Overtime Umbrella", "Jan 10, 2025", 65, "An unexpected rainy evening reveals a softer side of the top CEO."),
                Episode(4, "Lines We Cross", "Jan 11, 2025", 63, "Office rumors spark honesty neither of them saw coming.")
            ),
            posterResId = R.drawable.img_poster_romance_rain_1798236302108,
            posterTintHex = 0xFFFFB5A7,
            isNewRelease = true
        ),
        KDrama(
            id = "weak-hero-class-2",
            title = "Weak Hero Class 2",
            koreanTitle = "약한영웅 Class 2",
            releaseDate = "Apr 25, 2025",
            releaseYear = 2025,
            sortOrder = 97,
            rating = 9.0,
            totalEpisodes = 8,
            airingStatus = "Airing",
            nextEpisodeLabel = "Episode 6 • Shattered Alliance",
            nextEpisodeAirDay = "Sun, 1:30 PM IST",
            genres = listOf("Action", "Thriller"),
            synopsis = "Carrying the scars of losing his closest friend, brilliant tactician Yeon Si-eun transfers to Eunjang High where a formidable syndicate rules the hallways—and finds new brothers worth fighting for.",
            cast = listOf(
                CastMember("Park Ji-hoon", "Yeon Si-eun", "PJ"),
                CastMember("Ryeoun", "Park Hu-min", "RY"),
                CastMember("Choi Min-young", "Seo Jun-tae", "CM"),
                CastMember("Lee Jun-young", "Geum Seong-je", "LJ")
            ),
            platforms = listOf(netflix),
            episodes = listOf(
                Episode(1, "New Desk, Old Ghosts", "Apr 25, 2025", 52, "Si-eun keeps his head down until the corridor bullies cross the line."),
                Episode(2, "The Rooftop Deal", "Apr 25, 2025", 50, "A ruthless gang leader offers Eunjang High an ultimatum."),
                Episode(3, "No Retreat", "May 2, 2025", 54, "Physics and sheer grit level an impossible three-on-one fight.", isNew = true)
            ),
            posterResId = R.drawable.img_poster_thriller_neon_1798236303424,
            posterTintHex = 0xFF6CE5B1,
            audioLanguages = listOf("Hindi Dubbed", "Korean", "English Dubbed", "Hindi Sub", "English Sub"),
            isNewRelease = true
        ),
        KDrama(
            id = "my-dearest-nemesis",
            title = "My Dearest Nemesis",
            koreanTitle = "그놈은 흑염룡",
            releaseDate = "Feb 17, 2025",
            releaseYear = 2025,
            sortOrder = 94,
            rating = 8.4,
            totalEpisodes = 12,
            airingStatus = "Completed",
            nextEpisodeLabel = null,
            nextEpisodeAirDay = null,
            genres = listOf("Comedy", "Romance"),
            synopsis = "Sixteen years after their cringiest online gaming breakup as teenagers, Baek Su-jeong discovers that her infuriatingly handsome new department director is none other than 'Black Salt Dragon' himself.",
            cast = listOf(
                CastMember("Mun Ka-young", "Baek Su-jeong", "MK"),
                CastMember("Choi Hyun-wook", "Ban Ju-yeon", "CH"),
                CastMember("Im Se-mi", "Seo Ha-jin", "IS"),
                CastMember("Kwak Si-yang", "Kim Shin-won", "KS")
            ),
            platforms = listOf(viki, primeVideo),
            episodes = listOf(
                Episode(1, "Strawberry vs. Dragon", "Feb 17, 2025", 61, "A chaotic past gaming meet-up resurfaces in a sleek Yongseong office."),
                Episode(2, "Double Life at Midnight", "Feb 18, 2025", 60, "Su-jeong stumbles onto Ju-yeon's secret collectible hideout."),
                Episode(3, "Truce Over Ramen", "Feb 24, 2025", 62, "Forced collaboration turns bickering into undeniable butterflies.")
            ),
            posterResId = R.drawable.img_hero_seoul_night_1798236301484,
            posterTintHex = 0xFFFF5C9D,
            isNewRelease = true
        ),
        KDrama(
            id = "light-shop",
            title = "Light Shop",
            koreanTitle = "조명가게",
            releaseDate = "Dec 4, 2024",
            releaseYear = 2024,
            sortOrder = 92,
            rating = 8.8,
            totalEpisodes = 8,
            airingStatus = "Completed",
            nextEpisodeLabel = null,
            nextEpisodeAirDay = null,
            genres = listOf("Mystery", "Fantasy", "Thriller"),
            synopsis = "At the end of a shadowy dark alley glows a quiet lamp store. Every night, bewildered strangers drift inside looking for light—carrying heartbreaking secrets between life and the afterlife.",
            cast = listOf(
                CastMember("Ju Ji-hoon", "Jung Won-young", "JJ"),
                CastMember("Park Bo-young", "Kwon Young-ji", "PB"),
                CastMember("Kim Seol-hyun", "Lee Ji-young", "KS"),
                CastMember("Um Tae-goo", "Kim Hyun-min", "UT")
            ),
            platforms = listOf(disneyPlus),
            episodes = listOf(
                Episode(1, "Shop at Alley's End", "Dec 4, 2024", 49, "The sunglass-wearing shopkeeper knows every wandering customer's true reason for visiting."),
                Episode(2, "The Bus Stop Girl", "Dec 4, 2024", 51, "Every rainy night she waits under the flickering streetlight with a suitcase."),
                Episode(3, "Remember the Warmth", "Dec 11, 2024", 53, "The terrifying corridor melts away into a breathtaking story of devotion.")
            ),
            posterResId = R.drawable.img_poster_palace_moon_1798236303684,
            posterTintHex = 0xFFFFD166,
            audioLanguages = listOf("Hindi Dubbed", "Korean", "Hindi Sub", "English Sub")
        ),
        KDrama(
            id = "trauma-code",
            title = "The Trauma Code",
            koreanTitle = "중증외상센터",
            releaseDate = "Jan 24, 2025",
            releaseYear = 2025,
            sortOrder = 93,
            rating = 9.1,
            totalEpisodes = 8,
            airingStatus = "Completed",
            nextEpisodeLabel = null,
            nextEpisodeAirDay = null,
            genres = listOf("Medical", "Action", "Comedy"),
            synopsis = "Genius combat surgeon Baek Kang-hyuk storms into a failing university hospital to rebuild its trauma center from scratch—breaking every rule to save lives within the golden hour.",
            cast = listOf(
                CastMember("Ju Ji-hoon", "Baek Kang-hyuk", "JJ"),
                CastMember("Choo Young-woo", "Yang Jae-won", "CY"),
                CastMember("Ha Young", "Cheon Jang-mi", "HY"),
                CastMember("Yoon Kyung-ho", "Han Yu-rim", "YK")
            ),
            platforms = listOf(netflix),
            episodes = listOf(
                Episode(1, "Golden Hour Zero", "Jan 24, 2025", 56, "Dr. Baek arrives by motorcycle and performs an impossible emergency save."),
                Episode(2, "Sky Rescue", "Jan 24, 2025", 54, "A mountain cliff rescue forces reluctant fellow Jae-won to leap into action."),
                Episode(3, "Red Alert", "Jan 24, 2025", 58, "Hospital politics clash fiercely against saving critically injured patients.")
            ),
            posterResId = R.drawable.img_poster_thriller_neon_1798236303424,
            posterTintHex = 0xFFFF6B6B,
            audioLanguages = listOf("Hindi Dubbed", "Korean", "English Dubbed", "Hindi Sub", "English Sub")
        ),
        KDrama(
            id = "lovely-runner",
            title = "Lovely Runner",
            koreanTitle = "선재 업고 튀어",
            releaseDate = "Apr 8, 2024",
            releaseYear = 2024,
            sortOrder = 89,
            rating = 9.2,
            totalEpisodes = 16,
            airingStatus = "Completed",
            nextEpisodeLabel = null,
            nextEpisodeAirDay = null,
            genres = listOf("Fantasy", "Romance", "Comedy"),
            synopsis = "Devastated by the sudden passing of her favorite idol Ryu Sun-jae, devoted fan Im Sol magically slips back fifteen years to high school—determined to rewrite fate and save the boy who saved her first.",
            cast = listOf(
                CastMember("Byeon Woo-seok", "Ryu Sun-jae", "BW"),
                CastMember("Kim Hye-yoon", "Im Sol", "KH"),
                CastMember("Song Geon-hee", "Kim Tae-sung", "SG"),
                CastMember("Lee Seung-hyub", "Baek In-hyuk", "LS")
            ),
            platforms = listOf(viki, netflix),
            episodes = listOf(
                Episode(1, "The Watch at Midnight", "Apr 8, 2024", 66, "A snowy bridge encounter leads Im Sol straight back to 2008."),
                Episode(2, "Sudden Shower", "Apr 9, 2024", 65, "The yellow umbrella memory turns out to be completely different than she knew."),
                Episode(3, "First Cherry Blossom", "Apr 15, 2024", 68, "Sun-jae writes a song dedicated only to the girl who always worries for him.")
            ),
            posterResId = R.drawable.img_poster_romance_rain_1798236302108,
            posterTintHex = 0xFFFF85B5,
            audioLanguages = listOf("Hindi Dubbed", "Korean", "Hindi Sub", "English Sub")
        ),
        KDrama(
            id = "queen-of-tears",
            title = "Queen of Tears",
            koreanTitle = "눈물의 여왕",
            releaseDate = "Mar 9, 2024",
            releaseYear = 2024,
            sortOrder = 88,
            rating = 9.0,
            totalEpisodes = 16,
            airingStatus = "Completed",
            nextEpisodeLabel = null,
            nextEpisodeAirDay = null,
            genres = listOf("Romance", "Comedy"),
            synopsis = "The heiress queen of department stores and the small-town pride of Yongdu-ri navigate the miraculous second bloom of a marriage on the brink of collapse.",
            cast = listOf(
                CastMember("Kim Soo-hyun", "Baek Hyun-woo", "KS"),
                CastMember("Kim Ji-won", "Hong Hae-in", "KJ"),
                CastMember("Park Sung-hoon", "Yoon Eun-sung", "PS"),
                CastMember("Kwak Dong-yeon", "Hong Soo-cheol", "KD")
            ),
            platforms = listOf(netflix),
            episodes = listOf(
                Episode(1, "Marriage of the Century", "Mar 9, 2024", 78, "Three years after their fairy-tale wedding, Hyun-woo considers a quiet escape."),
                Episode(2, "Lavender Fields", "Mar 10, 2024", 82, "Shocking news awakens every fierce protective instinct Hyun-woo thought he lost."),
                Episode(3, "Miracle in Germany", "Mar 16, 2024", 84, "Revisiting their honeymoon town sparks an unforgettable confession.")
            ),
            posterResId = R.drawable.img_hero_seoul_night_1798236301484,
            posterTintHex = 0xFFFFB5A7,
            audioLanguages = listOf("Hindi Dubbed", "Korean", "English Dubbed", "Hindi Sub", "English Sub")
        ),
        KDrama(
            id = "mr-plankton",
            title = "Mr. Plankton",
            koreanTitle = "Mr. 플랑크톤",
            releaseDate = "Nov 8, 2024",
            releaseYear = 2024,
            sortOrder = 87,
            rating = 8.5,
            totalEpisodes = 10,
            airingStatus = "Completed",
            nextEpisodeLabel = null,
            nextEpisodeAirDay = null,
            genres = listOf("Romance", "Comedy"),
            synopsis = "Drifting through life like a wandering plankton, Hae-jo kidnaps his fiery ex-girlfriend Jae-mi on her wedding day for one reckless, bittersweet final road trip across Korea.",
            cast = listOf(
                CastMember("Woo Do-hwan", "Hae-jo", "WD"),
                CastMember("Lee Yoo-mi", "Jo Jae-mi", "LY"),
                CastMember("Oh Jung-se", "Eo Heung", "OJ"),
                CastMember("Kim Hae-sook", "Beom Ho-ja", "KH")
            ),
            platforms = listOf(netflix),
            episodes = listOf(
                Episode(1, "Runaway Bride", "Nov 8, 2024", 60, "Right before the vows, Hae-jo crashes into Jae-mi's destiny once more."),
                Episode(2, "Coastal Highway", "Nov 8, 2024", 58, "Old wounds surface beneath ocean stars and chaotic chases.")
            ),
            posterResId = R.drawable.img_poster_palace_moon_1798236303684,
            posterTintHex = 0xFFFF5C9D
        )
    )

    fun findById(id: String): KDrama? = dramas.find { it.id == id }
}
