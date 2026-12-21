package com.example.data

import com.example.data.local.AppDatabase
import com.example.data.local.AppNotificationEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.CoinTransactionEntity
import com.example.data.local.ExamEntity
import com.example.data.local.FlashcardEntity
import com.example.data.local.StudyLogEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.SubjectTestEntity
import com.example.data.local.TopicEntity
import com.example.data.local.UserProfileEntity
import com.example.viewmodel.RevisionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

object DatabaseSeeder {
    private val SEEDED_SUBJECT_NAMES = setOf(
        "Reasoning", "Mathematics", "English", "Hindi", "Computer",
        "General Science", "Current Affairs", "Indian History", "Rajasthan History", "Indian Polity",
        "Rajasthan Polity", "Geography", "Rajasthan Geography", "Economy", "Miscellaneous"
    )

    private val SEEDED_TEST_REMARKS = setOf(
        "Excellent performance, high accuracy in questions.",
        "Good attempt. Work on time management.",
        "Superb command over formulas.",
        "Average score. Focus on weak areas."
    )

    private val SEEDED_NOTIFICATION_MESSAGES = setOf(
        "Your scheduled revision for today is now overdue. Complete it to avoid losing your progress.",
        "Fantastic job! You have hit your daily study goal and earned 20 Coins.",
        "Your 15-day study streak has been safely maintained. Keep up the high focus!",
        "Check out the new Revision Management dashboard update with visual stats.",
        "A new revision has been scheduled based on your active spaced repetition pattern."
    )

    // ==================== SAMPLE DATA DEFINITIONS ====================

    private data class SampleSubjectDef(
        val name: String,
        val colorHex: String,
        val icon: String,
        val chapters: List<SampleChapterDef>
    )

    private data class SampleChapterDef(
        val name: String,
        val topics: List<SampleTopicDef>
    )

    private data class SampleTopicDef(
        val name: String,
        val difficulty: String,
        val priority: String
    )

    private data class SampleStudyLogDef(
        val dateString: String,
        val studyTimeMs: Long,
        val focusSessions: Int,
        val totalDistractions: Int,
        val sessionCount: Int
    )

    private data class SampleCoinTxnDef(
        val description: String,
        val amount: Int,
        val timestampMs: Long,
        val type: String = "EARNED"
    )

    private data class SampleNotificationDef(
        val title: String,
        val message: String,
        val type: String = "System"
    )

    private val SAMPLE_SUBJECTS: List<SampleSubjectDef> = listOf(
        SampleSubjectDef(
            name = "Mathematics",
            colorHex = "#FFB300",
            icon = "math",
            chapters = listOf(
                SampleChapterDef(
                    name = "Algebra",
                    topics = listOf(
                        SampleTopicDef(name = "Linear Equations", difficulty = "Medium", priority = "High"),
                        SampleTopicDef(name = "Quadratic Equations", difficulty = "Hard", priority = "High"),
                        SampleTopicDef(name = "Polynomials", difficulty = "Medium", priority = "Medium"),
                        SampleTopicDef(name = "Sequence and Series", difficulty = "Easy", priority = "Low")
                    )
                ),
                SampleChapterDef(
                    name = "Geometry",
                    topics = listOf(
                        SampleTopicDef(name = "Triangles", difficulty = "Medium", priority = "High"),
                        SampleTopicDef(name = "Circles", difficulty = "Hard", priority = "High"),
                        SampleTopicDef(name = "Coordinate Geometry", difficulty = "Medium", priority = "Medium")
                    )
                ),
                SampleChapterDef(
                    name = "Trigonometry",
                    topics = listOf(
                        SampleTopicDef(name = "Trigonometric Identities", difficulty = "Hard", priority = "High"),
                        SampleTopicDef(name = "Heights and Distances", difficulty = "Easy", priority = "Medium")
                    )
                )
            )
        ),
        SampleSubjectDef(
            name = "Physics",
            colorHex = "#4A90E2",
            icon = "science",
            chapters = listOf(
                SampleChapterDef(
                    name = "Mechanics",
                    topics = listOf(
                        SampleTopicDef(name = "Laws of Motion", difficulty = "Hard", priority = "High"),
                        SampleTopicDef(name = "Work and Energy", difficulty = "Medium", priority = "High"),
                        SampleTopicDef(name = "Power and Efficiency", difficulty = "Easy", priority = "Medium")
                    )
                ),
                SampleChapterDef(
                    name = "Thermodynamics",
                    topics = listOf(
                        SampleTopicDef(name = "Laws of Thermodynamics", difficulty = "Hard", priority = "High"),
                        SampleTopicDef(name = "Heat Transfer", difficulty = "Medium", priority = "Medium")
                    )
                )
            )
        ),
        SampleSubjectDef(
            name = "Chemistry",
            colorHex = "#F5A623",
            icon = "chemical",
            chapters = listOf(
                SampleChapterDef(
                    name = "Physical Chemistry",
                    topics = listOf(
                        SampleTopicDef(name = "Chemical Bonding", difficulty = "Medium", priority = "High"),
                        SampleTopicDef(name = "Equilibrium", difficulty = "Medium", priority = "Medium")
                    )
                ),
                SampleChapterDef(
                    name = "Organic Chemistry",
                    topics = listOf(
                        SampleTopicDef(name = "Hydrocarbons", difficulty = "Medium", priority = "High"),
                        SampleTopicDef(name = "Functional Groups", difficulty = "Easy", priority = "Medium")
                    )
                )
            )
        ),
        SampleSubjectDef(
            name = "Biology",
            colorHex = "#81C784",
            icon = "favorite",
            chapters = listOf(
                SampleChapterDef(
                    name = "Cell Biology",
                    topics = listOf(
                        SampleTopicDef(name = "Cell Structure", difficulty = "Medium", priority = "High"),
                        SampleTopicDef(name = "Photosynthesis", difficulty = "Easy", priority = "Medium")
                    )
                ),
                SampleChapterDef(
                    name = "Human Physiology",
                    topics = listOf(
                        SampleTopicDef(name = "Digestive System", difficulty = "Medium", priority = "High")
                    )
                )
            )
        )
    )

    private val SAMPLE_STUDY_LOGS = listOf(
        SampleStudyLogDef("2026-12-15", 2700000L, 3, 2, 4),
        SampleStudyLogDef("2026-12-14", 3600000L, 4, 1, 5),
        SampleStudyLogDef("2026-12-13", 1800000L, 2, 3, 3),
        SampleStudyLogDef("2026-12-12", 5400000L, 5, 0, 6),
        SampleStudyLogDef("2026-12-11", 1200000L, 1, 5, 2)
    )

    private val SAMPLE_COIN_TRANSACTIONS = listOf(
        SampleCoinTxnDef("Daily study streak reward", 20, System.currentTimeMillis() - 86400000),
        SampleCoinTxnDef("Completed topic revision", 10, System.currentTimeMillis() - 172800000),
        SampleCoinTxnDef("Referral bonus", 50, System.currentTimeMillis() - 259200000),
        SampleCoinTxnDef("Purchased study plan", -30, System.currentTimeMillis() - 345600000, "SPENT"),
        SampleCoinTxnDef("Mock test attempt", -15, System.currentTimeMillis() - 432000000, "SPENT")
    )

    private val SAMPLE_NOTIFICATIONS = listOf(
        SampleNotificationDef("Study Streak Alert", "Your 15-day study streak has been safely maintained. Keep up the high focus!", "System"),
        SampleNotificationDef("Revision Due", "Your scheduled revision for today is now overdue. Complete it to avoid losing your progress.", "DUE"),
        SampleNotificationDef("Goal Achieved", "Fantastic job! You have hit your daily study goal and earned 20 Coins.", "Achievement"),
        SampleNotificationDef("New Dashboard Update", "Check out the new Revision Management dashboard update with visual stats.", "Announcement"),
        SampleNotificationDef("New Revision Scheduled", "A new revision has been scheduled based on your active spaced repetition pattern.", "DUE")
    )

    // ==================== PURGE DEMO DATA ====================

    suspend fun purgeDemoData(
        context: android.content.Context? = try { com.example.MyApplication.instance.applicationContext } catch (e: Throwable) { null },
        database: AppDatabase? = null
    ) = withContext(Dispatchers.IO) {
        try {
            val db = database ?: try { com.example.MyApplication.database } catch (e: Throwable) { null } ?: return@withContext

            val uid = "offline_user"

            val allTopics = db.topicDao().getTopicsList(uid)
            val seededTopics = allTopics.filter { t ->
                t.id.startsWith("demo_") ||
                    t.notes.startsWith("Key formulas, critical diagrams, and important conceptual notes for ") ||
                    (t.name.contains(" - Ch ") && t.name.contains(" - Concept ")) ||
                    t.name in setOf("Swar Sandhi", "Vyanjan Sandhi", "Visarga Sandhi") ||
                    t.notes.startsWith("Key concepts and formulas for ") ||
                    (t.status == "Complete" && t.completedRevisions > 0 && t.totalRequiredRevisions > 0 && t.progressScore >= 100)
            }

            if (seededTopics.isNotEmpty()) {
                val sharedPrefs = context?.getSharedPreferences("revision_app_prefs", android.content.Context.MODE_PRIVATE)
                val editor = sharedPrefs?.edit()
                for (t in seededTopics) {
                    db.topicDao().delete(t.id)
                    db.revisionDao().deleteByTopic(t.id)
                    db.revisionHistoryDao().deleteByTopic(t.id)
                    editor?.remove("topic_bookmark_${t.id}")
                }
                editor?.apply()
            }

            val remainingTopics = db.topicDao().getTopicsList(uid)
            val remainingChapterIdsWithTopics = remainingTopics.map { it.chapterId }.toSet()

            val allChapters = db.chapterDao().getChaptersList(uid)
            val sampleChapterNames = setOf(
                "Algebra", "Geometry", "Trigonometry", "Mechanics",
                "Thermodynamics", "Physical Chemistry", "Organic Chemistry",
                "Cell Biology", "Human Physiology"
            )
            for (ch in allChapters) {
                val isSeededChapter = ch.id.startsWith("demo_") || ch.name.contains(" - Chapter ") || ch.name == "Sandhi" || ch.name in sampleChapterNames
                if (isSeededChapter && ch.id !in remainingChapterIdsWithTopics) {
                    db.chapterDao().delete(ch.id)
                }
            }

            val remainingChapters = db.chapterDao().getChaptersList(uid)
            val remainingSubjectIds = (remainingChapters.map { it.subjectId } + remainingTopics.map { it.subjectId }).toSet()

            val allSubjects = db.subjectDao().getSubjectsList(uid)
            for (sub in allSubjects) {
                val isSeededSubject = sub.id.startsWith("demo_") || (sub.totalTopicsExpected == 40 && sub.name in SEEDED_SUBJECT_NAMES) || sub.name == "Hindi" ||
                    sub.name in setOf("Mathematics", "Physics", "Chemistry", "Biology")
                if (isSeededSubject && sub.id !in remainingSubjectIds) {
                    db.subjectDao().delete(sub.id)
                }
            }

            // Remove seeded demo tests & notifications via SQL
            val writableDb = db.openHelper.writableDatabase
            SEEDED_TEST_REMARKS.forEach { remark ->
                writableDb.execSQL("DELETE FROM subject_tests WHERE remarks = ?", arrayOf<Any>(remark))
            }
            SEEDED_NOTIFICATION_MESSAGES.forEach { msg ->
                writableDb.execSQL("DELETE FROM app_notifications WHERE message = ?", arrayOf<Any>(msg))
            }

            // Reset seeded profile stats
            val profile = db.userProfileDao().getProfileSync(uid)
            if (profile != null && profile.longestStreak == 42 && profile.totalRevisions >= 1000) {
                db.userProfileDao().insert(
                    profile.copy(
                        studyTimeMinutes = 0,
                        currentStreak = 0,
                        longestStreak = 0,
                        totalRevisions = 0,
                        totalCoins = 0
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ==================== GENERATE (existing) ====================

    suspend fun generate(
        viewModel: RevisionViewModel? = null,
        context: android.content.Context? = try { com.example.MyApplication.instance.applicationContext } catch (e: Throwable) { null },
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {},
        logProgress: (String, Float) -> Unit = { _, _ -> }
    ) = withContext(Dispatchers.IO) {
        try {
            purgeDemoData(context)
            withContext(Dispatchers.Main) {
                onSuccess()
            }
            logProgress("Demo data seeding started", 0f)
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                onFailure(e)
            }
        }
    }

    // ==================== GENERATE COMPREHENSIVE (NEW) ====================

    /**
     * Generates comprehensive sample mock data for demonstration purposes.
     * Seeds:
     * - 4 sample subjects (Mathematics, Physics, Chemistry, Biology) with chapters and topics
     * - Sample study logs (5 days of data)
     * - Sample coin transactions (earnings + spending)
     * - Sample notifications (5 items)
     * - Sample user profile with realistic stats
     * - Sample flashcards for key topics
     * - Sample exams (JEE, NEET, Rajasthan PSC)
     * - Sample subject tests
     */
    suspend fun generateComprehensive(
        viewModel: RevisionViewModel? = null,
        context: android.content.Context? = try { com.example.MyApplication.instance.applicationContext } catch (e: Throwable) { null },
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {},
        logProgress: (String, Float) -> Unit = { _, _ -> }
    ) = withContext(Dispatchers.IO) {
        try {
            // 1. Purge any existing demo data first
            purgeDemoData(context)
            logProgress("Purging existing demo data...", 0f)

            // 2. Get database
            val db = try { com.example.MyApplication.database } catch (e: Throwable) { null }
                ?: return@withContext withContext(Dispatchers.Main) { onFailure(Exception("Database not available")) }

            val uid = "offline_user"
            val now = System.currentTimeMillis()

            // 3. Insert sample subjects with chapters and topics
            logProgress("Seeding subjects, chapters and topics...", 0.1f)
            for (subjectDef in SAMPLE_SUBJECTS) {
                // Insert subject
                val subjectId = java.util.UUID.randomUUID().toString()
                db.subjectDao().insert(
                    SubjectEntity(
                        id = subjectId,
                        userId = uid,
                        examId = "",
                        name = subjectDef.name,
                        colorHex = subjectDef.colorHex,
                        icon = subjectDef.icon,
                        totalTopicsExpected = subjectDef.chapters.sumOf { it.topics.size },
                        isArchived = false
                    )
                )

                // Insert chapters and topics
                for (chapterDef in subjectDef.chapters) {
                    val chapterId = java.util.UUID.randomUUID().toString()
                    db.chapterDao().insert(
                        ChapterEntity(
                            id = chapterId,
                            userId = uid,
                            subjectId = subjectId,
                            name = chapterDef.name,
                            isCompleted = true,
                            revisionCount = Random.nextInt(5, 30),
                            progress = Random.nextFloat() * 100,
                            lastRevisionDateMs = now - Random.nextLong(86400000, 604800000),
                            importance = "Medium",
                            notes = "Chapter notes for ${chapterDef.name}",
                            isArchived = false,
                            firstStudyDateMs = now - Random.nextLong(604800000, 2592000000L),
                            lastStudyDateMs = now - Random.nextLong(86400000, 604800000),
                            totalStudyTimeMs = Random.nextLong(0, 3600000),
                            totalRevisionTimeMs = Random.nextLong(0, 1800000),
                            nextRevisionDateMs = now + Random.nextLong(86400000, 604800000),
                            status = "Completed"
                        )
                    )

                    // Insert topics (only pass essential fields; defaults handle the rest)
                    for (topicDef in chapterDef.topics) {
                        db.topicDao().insert(
                            TopicEntity(
                                id = java.util.UUID.randomUUID().toString(),
                                userId = uid,
                                chapterId = chapterId,
                                subjectId = subjectId,
                                name = topicDef.name,
                                notes = "Key concepts and formulas for ${topicDef.name}.",
                                difficulty = topicDef.difficulty,
                                priority = topicDef.priority,
                                status = "Complete",
                                studyCompleted = true,
                                completedRevisions = Random.nextInt(5, 15),
                                totalRequiredRevisions = 4,
                                progressScore = 100
                            )
                        )
                    }
                }
            }

            // 4. Insert sample flashcards for the first subject
            logProgress("Seeding flashcards...", 0.2f)
            val subjectDao = db.subjectDao()
            val subjectList = subjectDao.getSubjectsList(uid)
            if (subjectList.isNotEmpty()) {
                val subjectId = subjectList[0].id
                val flashcardsToInsert = listOf(
                    FlashcardEntity(
                        id = java.util.UUID.randomUUID().toString(),
                        userId = uid,
                        subjectId = subjectId,
                        chapterId = "",
                        topicId = "",
                        front = "What is a Linear Equation?",
                        back = "An equation where the highest power of the variable is 1. Example: 2x + 3 = 7.",
                        hint = "Basic algebraic definition",
                        difficulty = "Easy",
                        intervalDays = 1,
                        easeFactor = 2.5f,
                        repetitionCount = 0,
                        lapses = 0,
                        nextReviewDateMs = now + Random.nextLong(86400000, 604800000),
                        lastReviewedMs = now - Random.nextLong(86400000, 604800000),
                        createdAtMs = now - Random.nextLong(0, 2592000000L)
                    ),
                    FlashcardEntity(
                        id = java.util.UUID.randomUUID().toString(),
                        userId = uid,
                        subjectId = subjectId,
                        chapterId = "",
                        topicId = "",
                        front = "Pythagoras Theorem",
                        back = "In a right-angled triangle, a² + b² = c², where c is the hypotenuse.",
                        hint = "Right triangle relation",
                        difficulty = "Medium",
                        intervalDays = 3,
                        easeFactor = 2.5f,
                        repetitionCount = 2,
                        lapses = 0,
                        nextReviewDateMs = now + Random.nextLong(86400000, 1209600000L),
                        lastReviewedMs = now - Random.nextLong(86400000, 604800000),
                        createdAtMs = now - Random.nextLong(0, 2592000000L)
                    ),
                    FlashcardEntity(
                        id = java.util.UUID.randomUUID().toString(),
                        userId = uid,
                        subjectId = subjectId,
                        chapterId = "",
                        topicId = "",
                        front = "Photosynthesis Equation",
                        back = "6CO₂ + 6H₂O → C₆H₁₂O₆ + 6O₂ (using light energy)",
                        hint = "Chemical equation",
                        difficulty = "Easy",
                        intervalDays = 7,
                        easeFactor = 2.5f,
                        repetitionCount = 1,
                        lapses = 0,
                        nextReviewDateMs = now + Random.nextLong(1209600000, 2592000000L),
                        lastReviewedMs = now - Random.nextLong(86400000, 604800000),
                        createdAtMs = now - Random.nextLong(0, 2592000000L)
                    )
                )
                db.flashcardDao().insertAll(flashcardsToInsert)

                // 5. Insert study logs
                logProgress("Seeding study logs...", 0.3f)
                for (logDef in SAMPLE_STUDY_LOGS) {
                    db.studyLogDao().insert(
                        StudyLogEntity(
                            id = java.util.UUID.randomUUID().toString(),
                            userId = uid,
                            dateString = logDef.dateString,
                            studyTimeMs = logDef.studyTimeMs,
                            revisionTimeMs = 0L,
                            focusSessions = logDef.focusSessions,
                            deepFocusTimeMs = logDef.studyTimeMs / 2,
                            totalDistractions = logDef.totalDistractions,
                            sessionCount = logDef.sessionCount
                        )
                    )
                }

                // 6. Insert coin transactions
                logProgress("Seeding coin transactions...", 0.4f)
                for (txnDef in SAMPLE_COIN_TRANSACTIONS) {
                    db.coinTransactionDao().insert(
                        CoinTransactionEntity(
                            id = java.util.UUID.randomUUID().toString(),
                            userId = uid,
                            amount = txnDef.amount,
                            description = txnDef.description,
                            timestampMs = txnDef.timestampMs,
                            type = txnDef.type
                        )
                    )
                }

                // 7. Insert notifications
                logProgress("Seeding notifications...", 0.5f)
                for (notifDef in SAMPLE_NOTIFICATIONS) {
                    db.appNotificationDao().insert(
                        AppNotificationEntity(
                            id = java.util.UUID.randomUUID().toString(),
                            userId = uid,
                            topicId = "",
                            title = notifDef.title,
                            message = notifDef.message,
                            timestampMs = now - Random.nextLong(3600000, 604800000),
                            isRead = Random.nextBoolean(),
                            type = notifDef.type,
                            examId = "",
                            subjectId = "",
                            chapterId = "",
                            revisionId = ""
                        )
                    )
                }

                // 8. Insert exams
                logProgress("Seeding exam countdowns...", 0.6f)
                val demoExams = listOf(
                    ExamEntity(
                        id = "exam_math_001",
                        userId = uid,
                        name = "JEE Main 2027",
                        examDateMs = now + 180L * 24 * 60 * 60 * 1000L,
                        targetStudyHours = 200,
                        createdAtMs = now,
                        progress = 0.15f,
                        category = "Engineering",
                        targetRank = "Top 1000",
                        totalSubjects = 4
                    ),
                    ExamEntity(
                        id = "exam_phy_001",
                        userId = uid,
                        name = "NEET 2027",
                        examDateMs = now + 200L * 24 * 60 * 60 * 1000L,
                        targetStudyHours = 150,
                        createdAtMs = now,
                        progress = 0.1f,
                        category = "Medical",
                        targetRank = "AIR 500",
                        totalSubjects = 2
                    ),
                    ExamEntity(
                        id = "exam_chem_001",
                        userId = uid,
                        name = "Rajasthan PSC 2026",
                        examDateMs = now + 90L * 24 * 60 * 60 * 1000L,
                        targetStudyHours = 80,
                        createdAtMs = now,
                        progress = 0.4f,
                        category = "State PCS",
                        targetRank = "Cutoff",
                        totalSubjects = 4
                    )
                )
                for (exam in demoExams) {
                    db.examDao().insert(exam)
                }

                // 9. Insert subject tests
                logProgress("Seeding subject tests...", 0.7f)
                val testData = listOf(
                    SubjectTestEntity(
                        id = "test_math_001",
                        userId = uid,
                        subjectId = subjectId,
                        testName = "Algebra Quiz - Linear Equations",
                        dateMs = now - 86400000,
                        marksObtained = 18f,
                        totalMarks = 20f,
                        remarks = SEEDED_TEST_REMARKS.first()
                    ),
                    SubjectTestEntity(
                        id = "test_phy_001",
                        userId = uid,
                        subjectId = subjectId,
                        testName = "Physics Mechanics Test",
                        dateMs = now - 172800000,
                        marksObtained = 25f,
                        totalMarks = 30f,
                        remarks = SEEDED_TEST_REMARKS.elementAt(1)
                    )
                )
                for (test in testData) {
                    db.subjectTestDao().insert(test)
                }

                // 10. Insert user profile
                logProgress("Seeding user profile...", 0.8f)
                val totalStudyTime = SAMPLE_STUDY_LOGS.sumOf { it.studyTimeMs }
                db.userProfileDao().insert(
                    UserProfileEntity(
                        id = uid,
                        name = "Demo User",
                        email = "demo@smartrevise.app",
                        phoneNumber = "+91-98765-43210",
                        createdAtMs = now - 2592000000L,
                        lastActiveTimeMs = now,
                        studyTimeMinutes = (totalStudyTime / 60000).toInt(),
                        currentStreak = 12,
                        longestStreak = 45,
                        totalCoins = 250,
                        totalRevisions = 80,
                        totalTestsAttempted = 2,
                        averageAccuracy = 85f,
                        airRank = 500,
                        topicsCompleted = 16,
                        badge = "Study Master",
                        league = "Gold",
                        rankPosition = 12,
                        isRanked = true
                    )
                )
            }

            logProgress("Comprehensive demo data seeded successfully!", 1.0f)
            withContext(Dispatchers.Main) {
                onSuccess()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                onFailure(e)
            }
        }
    }
}
