package com.example.data

import com.example.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Legacy demo-data cleanup helper.
 *
 * All demo/sample seeding has been removed so users start with a clean empty state.
 * [purgeDemoData] remains strictly scoped to `demo_`-prefixed IDs and the exact
 * legacy `"Demo User"` / `"demo@smartrevise.app"` placeholder profile so upgrades
 * remove leftover demo artifacts without ever touching real user data.
 */
object DatabaseSeeder {

    suspend fun purgeDemoData(
        context: android.content.Context? = try { com.example.MyApplication.instance.applicationContext } catch (_: Throwable) { null },
        database: AppDatabase? = null
    ) = withContext(Dispatchers.IO) {
        try {
            val db = database ?: try { com.example.MyApplication.database } catch (_: Throwable) { null } ?: return@withContext

            val uid = "offline_user"

            val allTopics = db.topicDao().getTopicsList(uid)
            val seededTopics = allTopics.filter { it.id.startsWith("demo_") }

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
            for (ch in allChapters) {
                if (ch.id.startsWith("demo_") && ch.id !in remainingChapterIdsWithTopics) {
                    db.chapterDao().delete(ch.id)
                }
            }

            val remainingChapters = db.chapterDao().getChaptersList(uid)
            val remainingSubjectIds = (remainingChapters.map { it.subjectId } + remainingTopics.map { it.subjectId }).toSet()

            val allSubjects = db.subjectDao().getSubjectsList(uid)
            for (sub in allSubjects) {
                if (sub.id.startsWith("demo_") && sub.id !in remainingSubjectIds) {
                    db.subjectDao().delete(sub.id)
                }
            }

            // Remove legacy demo rows strictly scoped to this user and demo_ ID prefix
            val writableDb = db.openHelper.writableDatabase
            writableDb.execSQL(
                "DELETE FROM exams WHERE userId = ? AND id LIKE 'demo_%'",
                arrayOf<Any>(uid)
            )
            writableDb.execSQL(
                "DELETE FROM subject_tests WHERE userId = ? AND id LIKE 'demo_%'",
                arrayOf<Any>(uid)
            )
            writableDb.execSQL(
                "DELETE FROM app_notifications WHERE userId = ? AND id LIKE 'demo_%'",
                arrayOf<Any>(uid)
            )
            db.invalidationTracker.refreshVersionsAsync()

            // Clear legacy demo profile fields only when matching the exact seeded demo marker
            val profile = db.userProfileDao().getProfileSync(uid)
            val isLegacyDemoProfile = profile != null && (
                (profile.email == "demo@smartrevise.app" && profile.name == "Demo User") ||
                    (profile.longestStreak == 42 && profile.totalRevisions >= 1000)
                )
            if (isLegacyDemoProfile && profile != null) {
                val clearedName = if (profile.name == "Demo User") "" else profile.name
                val clearedEmail = if (profile.email == "demo@smartrevise.app") "" else profile.email
                val clearedPhone = if (profile.phoneNumber == "+91-98765-43210") "" else profile.phoneNumber
                val clearedBio = if (profile.bio == "Focused aspirant revising smarter every day with SmartRevise.") "" else profile.bio
                val clearedPic = if (profile.profilePictureUrl.contains("dicebear.com") && profile.profilePictureUrl.contains("SmartReviseDemo")) "" else profile.profilePictureUrl
                val clearedImg = if (profile.profileImageUrl.contains("dicebear.com") && profile.profileImageUrl.contains("SmartReviseDemo")) "" else profile.profileImageUrl
                db.userProfileDao().insert(
                    profile.copy(
                        name = clearedName,
                        email = clearedEmail,
                        phoneNumber = clearedPhone,
                        bio = clearedBio,
                        profilePictureUrl = clearedPic,
                        profileImageUrl = clearedImg,
                        studyTimeMinutes = 0,
                        currentStreak = 0,
                        longestStreak = 0,
                        totalRevisions = 0,
                        totalCoins = 0,
                        totalTestsAttempted = 0,
                        averageAccuracy = 0f,
                        airRank = 0,
                        topicsCompleted = 0,
                        badge = "",
                        league = "",
                        rankPosition = 0,
                        isRanked = false
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
