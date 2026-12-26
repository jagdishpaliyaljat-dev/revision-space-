package com.example.data.syllabus

import com.example.data.TopicWithSubjectAndChapter

/**
 * 3-stage syllabus tracker status separating reading/coverage from full mastery.
 */
enum class SyllabusStage(val label: String, val storageStage: String) {
    NOT_STARTED("Not Started", "Not Started"),
    STUDIED("Studied", "Studied"),
    MASTERED("Mastered", "Mastered");

    fun next(): SyllabusStage = when (this) {
        NOT_STARTED -> STUDIED
        STUDIED -> MASTERED
        MASTERED -> NOT_STARTED
    }
}

data class OverallSyllabusSummary(
    val uniqueTopics: Int,
    val studiedTopics: Int,
    val masteredTopics: Int,
    val notStartedTopics: Int,
    val commonTopicsCount: Int,
    val unassignedTopicsCount: Int
) {
    val studiedPercent: Int get() = if (uniqueTopics > 0) (studiedTopics * 100) / uniqueTopics else 0
    val masteredPercent: Int get() = if (uniqueTopics > 0) (masteredTopics * 100) / uniqueTopics else 0
    val studiedRatio: Float get() = if (uniqueTopics > 0) studiedTopics.toFloat() / uniqueTopics else 0f
    val masteredRatio: Float get() = if (uniqueTopics > 0) masteredTopics.toFloat() / uniqueTopics else 0f
}

data class ExamCoverage(
    val examId: String,
    val totalTopics: Int,
    val studiedTopics: Int,
    val masteredTopics: Int,
    val notStartedTopics: Int
) {
    val studiedPercent: Int get() = if (totalTopics > 0) (studiedTopics * 100) / totalTopics else 0
    val masteredPercent: Int get() = if (totalTopics > 0) (masteredTopics * 100) / totalTopics else 0
    val studiedRatio: Float get() = if (totalTopics > 0) studiedTopics.toFloat() / totalTopics else 0f
    val masteredRatio: Float get() = if (totalTopics > 0) masteredTopics.toFloat() / totalTopics else 0f
}

object SyllabusProgress {

    /**
     * Resolves a topic's 3-stage syllabus status accurately without falsely resetting
     * scheduled-revision topics ("Today" / "Upcoming" / "Overdue") back to Not Started.
     */
    fun stageOf(topic: TopicWithSubjectAndChapter): SyllabusStage {
        val statusLower = topic.status.trim().lowercase()
        val revStatusLower = topic.revisionStatus?.trim()?.lowercase().orEmpty()
        val requiredRevs = topic.totalRequiredRevisions.coerceAtLeast(1)
        val isMastered = statusLower == "completed" ||
            revStatusLower == "completed" ||
            topic.masteryScore >= 100 ||
            topic.progressScore >= 100 ||
            (topic.studyCompleted && topic.completedRevisions >= requiredRevs)
        if (isMastered) return SyllabusStage.MASTERED

        val isStudied = topic.studyCompleted ||
            statusLower == "complete" ||
            statusLower == "today" ||
            statusLower == "upcoming" ||
            statusLower == "overdue" ||
            topic.totalRevisions > 0 ||
            topic.revisionCount > 0 ||
            topic.firstStudyDate != null ||
            topic.nextRevisionDateMs > 0L ||
            (topic.nextRevisionDate ?: 0L) > 0L
        return if (isStudied) SyllabusStage.STUDIED else SyllabusStage.NOT_STARTED
    }

    /** Returns examIds on a topic that actually correspond to existing (non-deleted) exams. */
    fun validExamIdsFor(topic: TopicWithSubjectAndChapter, validExamIds: Set<String>): List<String> =
        topic.examIds.filter { it in validExamIds }.distinct()

    /**
     * Computes deduplicated overall coverage across all unique topics.
     * A common topic appearing in 3 exams is counted ONCE.
     */
    fun computeOverall(
        topics: List<TopicWithSubjectAndChapter>,
        validExamIds: Set<String>
    ): OverallSyllabusSummary {
        val unique = topics.distinctBy { it.topicId }
        var studied = 0
        var mastered = 0
        var common = 0
        var unassigned = 0

        unique.forEach { topic ->
            when (stageOf(topic)) {
                SyllabusStage.MASTERED -> {
                    mastered++
                    studied++ // Mastered topics are also studied
                }
                SyllabusStage.STUDIED -> studied++
                SyllabusStage.NOT_STARTED -> Unit
            }
            val matchedExams = validExamIdsFor(topic, validExamIds)
            if (matchedExams.size >= 2) common++
            if (matchedExams.isEmpty()) unassigned++
        }

        return OverallSyllabusSummary(
            uniqueTopics = unique.size,
            studiedTopics = studied,
            masteredTopics = mastered,
            notStartedTopics = (unique.size - studied).coerceAtLeast(0),
            commonTopicsCount = common,
            unassignedTopicsCount = unassigned
        )
    }

    fun computeForExam(
        examId: String,
        topics: List<TopicWithSubjectAndChapter>
    ): ExamCoverage {
        val matched = topics.distinctBy { it.topicId }.filter { examId in it.examIds }
        var studied = 0
        var mastered = 0
        matched.forEach { topic ->
            when (stageOf(topic)) {
                SyllabusStage.MASTERED -> {
                    mastered++
                    studied++
                }
                SyllabusStage.STUDIED -> studied++
                SyllabusStage.NOT_STARTED -> Unit
            }
        }
        return ExamCoverage(
            examId = examId,
            totalTopics = matched.size,
            studiedTopics = studied,
            masteredTopics = mastered,
            notStartedTopics = (matched.size - studied).coerceAtLeast(0)
        )
    }

    /** Returns topics shared across 2+ exams, sorted highest overlap first. */
    fun commonTopics(
        topics: List<TopicWithSubjectAndChapter>,
        validExamIds: Set<String>
    ): List<TopicWithSubjectAndChapter> =
        topics.distinctBy { it.topicId }
            .filter { validExamIdsFor(it, validExamIds).size >= 2 }
            .sortedByDescending { validExamIdsFor(it, validExamIds).size }
}
