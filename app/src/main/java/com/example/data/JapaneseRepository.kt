package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class JapaneseRepository(private val japaneseDao: JapaneseDao) {

    val allQuestions: Flow<List<QuizQuestion>> = japaneseDao.getAllQuestions()
    val allKanji: Flow<List<KanjiItem>> = japaneseDao.getAllKanji()

    fun getQuestionsByCategory(category: String): Flow<List<QuizQuestion>> {
        return japaneseDao.getQuestionsByCategory(category)
    }

    suspend fun insertQuestion(question: QuizQuestion): Long {
        return japaneseDao.insertQuestion(question)
    }

    suspend fun deleteQuestion(question: QuizQuestion) {
        japaneseDao.deleteQuestion(question)
    }

    suspend fun insertKanji(kanjiItem: KanjiItem): Long {
        return japaneseDao.insertKanji(kanjiItem)
    }

    suspend fun updateKanji(kanjiItem: KanjiItem) {
        japaneseDao.updateKanji(kanjiItem)
    }

    suspend fun deleteKanji(kanjiItem: KanjiItem) {
        japaneseDao.deleteKanji(kanjiItem)
    }

    suspend fun ensureSeeded() {
        // Run seed check on questions
        val currentQuestions = allQuestions.first()
        if (currentQuestions.isEmpty()) {
            val defaultQuestions = listOf(
                QuizQuestion(
                    questionText = "What does the word 'Konnichiwa' (こんにちは) mean?",
                    optionA = "Good morning (සුබ උදෑසනක්)",
                    optionB = "Good afternoon / Hello (සුබ දහවලක් / ආයුබෝවන්)",
                    optionC = "Good night (සුබ රාත්‍රියක්)",
                    optionD = "Goodbye (සමුගන්නවා)",
                    correctOption = "B",
                    explanation = "Konnichiwa (こんにちは) is used as a generic greeting during daylight hours, meaning 'Hello' or 'Good afternoon'.",
                    category = "Hiragana & Katakana"
                ),
                QuizQuestion(
                    questionText = "Which Hiragana represents the sound 'tsu'?",
                    optionA = "つ",
                    optionB = "っ",
                    optionC = "す",
                    optionD = "て",
                    correctOption = "A",
                    explanation = "つ is the standard hiragana for 'tsu'. The smaller character っ (sokuon) is used to double consonants.",
                    category = "Hiragana & Katakana"
                ),
                QuizQuestion(
                    questionText = "What is the meaning of the Kanji '水'?",
                    optionA = "Fire (ගින්දර)",
                    optionB = "Tree (ගස)",
                    optionC = "Earth (පොළොව)",
                    optionD = "Water (ජලය)",
                    correctOption = "D",
                    explanation = "水 meaning 'Water' has the Kunyomi reading 'mizu' and Onyomi reading 'sui'.",
                    category = "N5 Kanji"
                ),
                QuizQuestion(
                    questionText = "What does 'Sayounara' (さようなら) mean?",
                    optionA = "Thank you (ස්තූතියි)",
                    optionB = "Good morning (සුබ උදෑසනක්)",
                    optionC = "Goodbye (සමුගන්නවා / ආයුබෝවන්)",
                    optionD = "Welcome (සාදරයෙන් පිළිගනිමු)",
                    correctOption = "C",
                    explanation = "Sayounara means Goodbye, usually used when parting for a longer period of time.",
                    category = "Basic Vocabulary"
                ),
                QuizQuestion(
                    questionText = "What is the pronunciation of the Kanji '日' in the word '日本' (Japan)?",
                    optionA = "Hi (හි)",
                    optionB = "Ni (නි)",
                    optionC = "Bi (බි)",
                    optionD = "Ka (ක)",
                    correctOption = "B",
                    explanation = "日本 is pronounced 'Nihon' or 'Nippon', meaning Japan. Here, '日' corresponds to 'Ni' (Sun / Origin).",
                    category = "N5 Kanji"
                ),
                QuizQuestion(
                    questionText = "Translate 'Sensei' (せんせい) into English/Sinhala.",
                    optionA = "Student (ශිෂ්‍යයා)",
                    optionB = "Friend (මිතුරා)",
                    optionC = "Teacher (ගුරුතුමා / ගුරුතුමිය)",
                    optionD = "Doctor (වෛද්‍යවරයා)",
                    correctOption = "C",
                    explanation = "Sensei (先生) is a title used respectfully to address teachers, instructors, or medical professionals.",
                    category = "Basic Vocabulary"
                ),
                QuizQuestion(
                    questionText = "In Japanese conversation, what does the suffix '-san' (e.g., Tanaka-san) represent?",
                    optionA = "Teacher (ගුරුතුමා)",
                    optionB = "Honorific marker like Mr./Mrs./Ms. (මහතා / මහත්මිය)",
                    optionC = "Close friend (ළඟම මිතුරා)",
                    optionD = "Child (දරුවා)",
                    correctOption = "B",
                    explanation = "-san (さん) is a common polite honorific used after names. It can mean Mr., Mrs., or Ms. to show polite distance.",
                    category = "Basic Grammar"
                ),
                QuizQuestion(
                    questionText = "What is the correct Katakana character for the sound 'ko'?",
                    optionA = "コ",
                    optionB = "ユ",
                    optionC = "ロ",
                    optionD = "エ",
                    correctOption = "A",
                    explanation = "コ represents 'ko' in Katakana. ロ is 'ro', ユ is 'yu', and エ is 'e'.",
                    category = "Hiragana & Katakana"
                ),
                QuizQuestion(
                    questionText = "What is the meaning of the Japanese verb '食べる' (taberu)?",
                    optionA = "To drink (බොනවා)",
                    optionB = "To walk (ඇවිදිනවා)",
                    optionC = "To sleep (නිදාගන්නවා)",
                    optionD = "To eat (කනවා)",
                    correctOption = "D",
                    explanation = "食べる (taberu) is an N5 verb meaning 'to eat'. For example: Ringo o taberu (Apple o taberu - Eat an apple).",
                    category = "N5 Vocabulary"
                ),
                QuizQuestion(
                    questionText = "Which Japanese particle is used to mark the topic of a sentence?",
                    optionA = "を (o)",
                    optionB = "が (ga)",
                    optionC = "は (wa)",
                    optionD = "に (ni)",
                    correctOption = "C",
                    explanation = "The particle は (written as 'ha', pronounced 'wa') is the topic marker, introducing what the sentence is about.",
                    category = "Basic Grammar"
                )
            )
            for (q in defaultQuestions) {
                japaneseDao.insertQuestion(q)
            }
        }

        // Run seed check on Kanji
        val currentKanji = allKanji.first()
        if (currentKanji.isEmpty()) {
            val defaultKanji = listOf(
                KanjiItem(
                    kanji = "山",
                    meaning = "Mountain",
                    sinhalaMeaning = "කන්ද (yama / san)",
                    onyomi = "サン (san)",
                    kunyomi = "やま (yama)",
                    examples = "山 (yama) - mountain\n富士山 (Fujisan) - Mt. Fuji\n火山 (kazan) - volcano",
                    grade = "N5"
                ),
                KanjiItem(
                    kanji = "川",
                    meaning = "River",
                    sinhalaMeaning = "ගඟ (kawa / sen)",
                    onyomi = "セン (sen)",
                    kunyomi = "かわ (kawa)",
                    examples = "川 (kawa) - river\nナイル川 (Nairukawa) - Nile River\n川上 (kawakami) - upstream",
                    grade = "N5"
                ),
                KanjiItem(
                    kanji = "日",
                    meaning = "Sun / Day",
                    sinhalaMeaning = "ඉර / දවස (hi / nichi)",
                    onyomi = "ニチ (nichi), ジツ (jitsu)",
                    kunyomi = "ひ (hi), -び (-bi)",
                    examples = "日本 (Nihon) - Japan\n毎日 (mainichi) - every day\n日曜日 (nichiyoubi) - Sunday",
                    grade = "N5"
                ),
                KanjiItem(
                    kanji = "月",
                    meaning = "Moon / Month",
                    sinhalaMeaning = "හඳ / මාසය (tsuki / getsu)",
                    onyomi = "ゲツ (getsu), ガツ (gatsu)",
                    kunyomi = "つき (tsuki)",
                    examples = "月曜日 (getsubyoubi) - Monday\n一月 (ichigatsu) - January\n今月 (kongetsu) - this month",
                    grade = "N5"
                ),
                KanjiItem(
                    kanji = "水",
                    meaning = "Water",
                    sinhalaMeaning = "ජලය (mizu / sui)",
                    onyomi = "スイ (sui)",
                    kunyomi = "みず (mizu)",
                    examples = "水 (mizu) - water\n水曜日 (suiyoubi) - Wednesday\n水泳 (suiei) - swimming",
                    grade = "N5"
                ),
                KanjiItem(
                    kanji = "火",
                    meaning = "Fire",
                    sinhalaMeaning = "ගින්දර (hi / ka)",
                    onyomi = "カ (ka)",
                    kunyomi = "ひ (hi), び (bi)",
                    examples = "火 (hi) - fire\n火曜日 (kayoubi) - Tuesday\n火山 (kazan) - volcano",
                    grade = "N5"
                ),
                KanjiItem(
                    kanji = "木",
                    meaning = "Tree / Wood",
                    sinhalaMeaning = "ගස / ලී (ki / moku)",
                    onyomi = "モク (moku), ボク (boku)",
                    kunyomi = "き (ki)",
                    examples = "木 (ki) - tree / wood\n木曜日 (mokuyoubi) - Thursday\n大木 (taiboku) - large tree",
                    grade = "N5"
                ),
                KanjiItem(
                    kanji = "金",
                    meaning = "Gold / Money",
                    sinhalaMeaning = "රන් / මුදල් (kane / kin)",
                    onyomi = "キン (kin)",
                    kunyomi = "かね (kane)",
                    examples = "お金 (okane) - money\n金 (kin) - gold\n金曜日 (kinyoubi) - Friday",
                    grade = "N5"
                ),
                KanjiItem(
                    kanji = "土",
                    meaning = "Earth / Soil",
                    sinhalaMeaning = "පස / පොළොව (tsuchi / do)",
                    onyomi = "ド (do), ト (to)",
                    kunyomi = "つち (tsuchi)",
                    examples = "土 (tsuchi) - soil / earth\n土曜日 (doyoubi) - Saturday\n土地 (tochi) - land",
                    grade = "N5"
                ),
                QuizQuestion(
                    questionText = "What does 'Arigatou Gozaimasu' (ありがとうございます) mean?",
                    optionA = "Excuse me (සමාවෙන්න)",
                    optionB = "See you later (පස්සේ හමුවෙමු)",
                    optionC = "Thank you very much (බොහොම ස්තූතියි)",
                    optionD = "How are you? (සුවදුක් කෙසේද?)",
                    correctOption = "C",
                    explanation = "Arigatou Gozaimasu is the formal polite way of saying 'Thank you very much'.",
                    category = "Basic Vocabulary"
                )
            ).filterIsInstance<KanjiItem>() // double check we only retrieve KanjiItem

            // Insert seeded Kanji items
            for (k in defaultKanji) {
                japaneseDao.insertKanji(k)
            }

            // Let's seed that one last question that accidentally got packed in list
            val extraQuestion = QuizQuestion(
                questionText = "What does 'Arigatou Gozaimasu' (ありがとうございます) mean?",
                optionA = "Excuse me (සමාවෙන්න)",
                optionB = "See you later (පස්සේ හමුවෙමු)",
                optionC = "Thank you very much (බොහොම ස්තූතියි)",
                optionD = "How are you? (සුවදුක් කෙසේද?)",
                correctOption = "C",
                explanation = "Arigatou Gozaimasu is the formal polite way of saying 'Thank you very much'.",
                category = "Basic Vocabulary"
            )
            japaneseDao.insertQuestion(extraQuestion)
        }
    }
}
