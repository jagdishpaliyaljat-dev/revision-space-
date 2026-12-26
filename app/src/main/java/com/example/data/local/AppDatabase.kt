package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        SubjectEntity::class,
        ChapterEntity::class,
        TopicEntity::class,
        RevisionEntity::class,
        StudyLogEntity::class,
        UserProfileEntity::class,
        ExamEntity::class,
        RevisionHistoryEntity::class,
        SubjectTestEntity::class,
        QuickTaskEntity::class,
        CoinTransactionEntity::class,
        AppNotificationEntity::class
    ],
    version = 9,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun chapterDao(): ChapterDao
    abstract fun topicDao(): TopicDao
    abstract fun revisionDao(): RevisionDao
    abstract fun studyLogDao(): StudyLogDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun examDao(): ExamDao
    abstract fun revisionHistoryDao(): RevisionHistoryDao
    abstract fun subjectTestDao(): SubjectTestDao
    abstract fun quickTaskDao(): QuickTaskDao
    abstract fun coinTransactionDao(): CoinTransactionDao
    abstract fun appNotificationDao(): AppNotificationDao

    companion object {
        val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE topics ADD COLUMN firstStudyDate INTEGER")
                db.execSQL("ALTER TABLE topics ADD COLUMN firstStudyTime TEXT")
                db.execSQL("ALTER TABLE topics ADD COLUMN firstStudyDuration INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE topics ADD COLUMN totalRevisions INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE topics ADD COLUMN totalRevisionCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE topics ADD COLUMN lastRevisionDate INTEGER")
                db.execSQL("ALTER TABLE topics ADD COLUMN lastRevisionTime TEXT")
                db.execSQL("ALTER TABLE topics ADD COLUMN lastRevisionDuration INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE topics ADD COLUMN nextRevisionDate INTEGER")
                db.execSQL("ALTER TABLE topics ADD COLUMN revisionStatus TEXT NOT NULL DEFAULT 'Pending'")
                db.execSQL("ALTER TABLE topics ADD COLUMN progressPercentage INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE topics ADD COLUMN expectedRevisionTime INTEGER NOT NULL DEFAULT 30")
                db.execSQL("ALTER TABLE topics ADD COLUMN currentRevisionStage INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE topics ADD COLUMN customSpacingPattern TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE topics ADD COLUMN studyCompleted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE topics ADD COLUMN completedRevisions INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE topics ADD COLUMN totalRequiredRevisions INTEGER NOT NULL DEFAULT 4")
                db.execSQL("ALTER TABLE topics ADD COLUMN progressScore INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_4_5 = object : androidx.room.migration.Migration(4, 5) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profiles ADD COLUMN focusSettingsStr TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_5_6 = object : androidx.room.migration.Migration(5, 6) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `flashcards` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `subjectId` TEXT NOT NULL,
                        `chapterId` TEXT NOT NULL,
                        `topicId` TEXT NOT NULL,
                        `front` TEXT NOT NULL,
                        `back` TEXT NOT NULL,
                        `hint` TEXT NOT NULL DEFAULT '',
                        `difficulty` TEXT NOT NULL DEFAULT 'Medium',
                        `intervalDays` INTEGER NOT NULL DEFAULT 1,
                        `easeFactor` REAL NOT NULL DEFAULT 2.5,
                        `repetitionCount` INTEGER NOT NULL DEFAULT 0,
                        `lapses` INTEGER NOT NULL DEFAULT 0,
                        `nextReviewDateMs` INTEGER NOT NULL DEFAULT 0,
                        `lastReviewedMs` INTEGER NOT NULL DEFAULT 0,
                        `createdAtMs` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`id`)
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_flashcards_userId_topicId` ON `flashcards` (`userId`, `topicId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_flashcards_userId_nextReviewDateMs` ON `flashcards` (`userId`, `nextReviewDateMs`)")
            }
        }

        val MIGRATION_6_7 = object : androidx.room.migration.Migration(6, 7) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `flashcards`")
            }
        }

        val MIGRATION_7_8 = object : androidx.room.migration.Migration(7, 8) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `offline_notes`")

                // Recreate chapters without `notes`
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `chapters_new` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `subjectId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `revisionCount` INTEGER NOT NULL,
                        `progress` REAL NOT NULL,
                        `lastRevisionDateMs` INTEGER NOT NULL,
                        `importance` TEXT NOT NULL,
                        `scoreObtained` REAL,
                        `scoreTotal` REAL,
                        `colorHex` TEXT NOT NULL,
                        `icon` TEXT NOT NULL,
                        `isArchived` INTEGER NOT NULL,
                        `firstStudyDateMs` INTEGER,
                        `lastStudyDateMs` INTEGER,
                        `totalStudyTimeMs` INTEGER NOT NULL,
                        `totalRevisionTimeMs` INTEGER NOT NULL,
                        `nextRevisionDateMs` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO `chapters_new` (
                        `id`, `userId`, `subjectId`, `name`, `isCompleted`, `revisionCount`,
                        `progress`, `lastRevisionDateMs`, `importance`, `scoreObtained`, `scoreTotal`,
                        `colorHex`, `icon`, `isArchived`, `firstStudyDateMs`, `lastStudyDateMs`,
                        `totalStudyTimeMs`, `totalRevisionTimeMs`, `nextRevisionDateMs`, `status`
                    )
                    SELECT
                        `id`, `userId`, `subjectId`, `name`, `isCompleted`, `revisionCount`,
                        `progress`, `lastRevisionDateMs`, `importance`, `scoreObtained`, `scoreTotal`,
                        `colorHex`, `icon`, `isArchived`, `firstStudyDateMs`, `lastStudyDateMs`,
                        `totalStudyTimeMs`, `totalRevisionTimeMs`, `nextRevisionDateMs`, `status`
                    FROM `chapters`
                """.trimIndent())
                db.execSQL("DROP TABLE `chapters`")
                db.execSQL("ALTER TABLE `chapters_new` RENAME TO `chapters`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_chapters_userId_subjectId_isArchived` ON `chapters` (`userId`, `subjectId`, `isArchived`)")

                // Recreate topics without `notes`
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `topics_new` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `chapterId` TEXT NOT NULL,
                        `subjectId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `difficulty` TEXT NOT NULL,
                        `priority` TEXT NOT NULL,
                        `estimatedRevisionTimeMins` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `studyTimeMs` INTEGER NOT NULL,
                        `revisionTimeMs` INTEGER NOT NULL,
                        `revisionCount` INTEGER NOT NULL,
                        `lastRevisionDateMs` INTEGER NOT NULL,
                        `nextRevisionDateMs` INTEGER NOT NULL,
                        `masteryScore` INTEGER NOT NULL,
                        `examIds` TEXT NOT NULL,
                        `revisionPattern` TEXT NOT NULL,
                        `startDateMs` INTEGER,
                        `tags` TEXT NOT NULL,
                        `firstStudyDate` INTEGER,
                        `firstStudyTime` TEXT,
                        `firstStudyDuration` INTEGER NOT NULL,
                        `totalRevisions` INTEGER NOT NULL,
                        `totalRevisionCount` INTEGER NOT NULL,
                        `lastRevisionDate` INTEGER,
                        `lastRevisionTime` TEXT,
                        `lastRevisionDuration` INTEGER NOT NULL,
                        `nextRevisionDate` INTEGER,
                        `revisionStatus` TEXT NOT NULL,
                        `progressPercentage` INTEGER NOT NULL,
                        `expectedRevisionTime` INTEGER NOT NULL,
                        `currentRevisionStage` INTEGER NOT NULL,
                        `customSpacingPattern` TEXT NOT NULL,
                        `studyCompleted` INTEGER NOT NULL,
                        `completedRevisions` INTEGER NOT NULL,
                        `totalRequiredRevisions` INTEGER NOT NULL,
                        `progressScore` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO `topics_new` (
                        `id`, `userId`, `chapterId`, `subjectId`, `name`, `difficulty`, `priority`,
                        `estimatedRevisionTimeMins`, `status`, `studyTimeMs`, `revisionTimeMs`,
                        `revisionCount`, `lastRevisionDateMs`, `nextRevisionDateMs`, `masteryScore`,
                        `examIds`, `revisionPattern`, `startDateMs`, `tags`, `firstStudyDate`,
                        `firstStudyTime`, `firstStudyDuration`, `totalRevisions`, `totalRevisionCount`,
                        `lastRevisionDate`, `lastRevisionTime`, `lastRevisionDuration`, `nextRevisionDate`,
                        `revisionStatus`, `progressPercentage`, `expectedRevisionTime`,
                        `currentRevisionStage`, `customSpacingPattern`, `studyCompleted`,
                        `completedRevisions`, `totalRequiredRevisions`, `progressScore`
                    )
                    SELECT
                        `id`, `userId`, `chapterId`, `subjectId`, `name`, `difficulty`, `priority`,
                        `estimatedRevisionTimeMins`, `status`, `studyTimeMs`, `revisionTimeMs`,
                        `revisionCount`, `lastRevisionDateMs`, `nextRevisionDateMs`, `masteryScore`,
                        `examIds`, `revisionPattern`, `startDateMs`, `tags`, `firstStudyDate`,
                        `firstStudyTime`, `firstStudyDuration`, `totalRevisions`, `totalRevisionCount`,
                        `lastRevisionDate`, `lastRevisionTime`, `lastRevisionDuration`, `nextRevisionDate`,
                        `revisionStatus`, `progressPercentage`, `expectedRevisionTime`,
                        `currentRevisionStage`, `customSpacingPattern`, `studyCompleted`,
                        `completedRevisions`, `totalRequiredRevisions`, `progressScore`
                    FROM `topics`
                """.trimIndent())
                db.execSQL("DROP TABLE `topics`")
                db.execSQL("ALTER TABLE `topics_new` RENAME TO `topics`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_topics_userId_chapterId_subjectId` ON `topics` (`userId`, `chapterId`, `subjectId`)")

                // Recreate revisions without `notes`
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `revisions_new` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `subjectId` TEXT NOT NULL,
                        `chapterId` TEXT NOT NULL,
                        `topicId` TEXT NOT NULL,
                        `subjectName` TEXT NOT NULL,
                        `chapterName` TEXT NOT NULL,
                        `topicName` TEXT NOT NULL,
                        `revisionCount` INTEGER NOT NULL,
                        `pattern` TEXT NOT NULL,
                        `lastRevisionDateMs` INTEGER NOT NULL,
                        `nextRevisionDateMs` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `studyDate` TEXT NOT NULL,
                        `studyTime` TEXT NOT NULL,
                        `duration` INTEGER NOT NULL,
                        `priority` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO `revisions_new` (
                        `id`, `userId`, `subjectId`, `chapterId`, `topicId`, `subjectName`,
                        `chapterName`, `topicName`, `revisionCount`, `pattern`, `lastRevisionDateMs`,
                        `nextRevisionDateMs`, `status`, `studyDate`, `studyTime`, `duration`,
                        `priority`, `createdAt`
                    )
                    SELECT
                        `id`, `userId`, `subjectId`, `chapterId`, `topicId`, `subjectName`,
                        `chapterName`, `topicName`, `revisionCount`, `pattern`, `lastRevisionDateMs`,
                        `nextRevisionDateMs`, `status`, `studyDate`, `studyTime`, `duration`,
                        `priority`, `createdAt`
                    FROM `revisions`
                """.trimIndent())
                db.execSQL("DROP TABLE `revisions`")
                db.execSQL("ALTER TABLE `revisions_new` RENAME TO `revisions`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_revisions_userId_topicId` ON `revisions` (`userId`, `topicId`)")

                // Recreate revision_history without `notes`
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `revision_history_new` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `topicId` TEXT NOT NULL,
                        `topicName` TEXT NOT NULL,
                        `completedDateMs` INTEGER NOT NULL,
                        `revisionNumber` INTEGER NOT NULL,
                        `durationMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO `revision_history_new` (
                        `id`, `userId`, `topicId`, `topicName`, `completedDateMs`, `revisionNumber`, `durationMs`
                    )
                    SELECT
                        `id`, `userId`, `topicId`, `topicName`, `completedDateMs`, `revisionNumber`, `durationMs`
                    FROM `revision_history`
                """.trimIndent())
                db.execSQL("DROP TABLE `revision_history`")
                db.execSQL("ALTER TABLE `revision_history_new` RENAME TO `revision_history`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_revision_history_userId_completedDateMs` ON `revision_history` (`userId`, `completedDateMs`)")
            }
        }

        val MIGRATION_8_9 = object : androidx.room.migration.Migration(8, 9) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `subjects` ADD COLUMN `examIds` TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE `subjects` SET `examIds` = `examId` WHERE `examId` != ''")
            }
        }
    }
}

