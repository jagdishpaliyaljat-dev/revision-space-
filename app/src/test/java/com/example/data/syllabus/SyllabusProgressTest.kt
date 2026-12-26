package com.example.data.syllabus

import com.example.data.TopicWithSubjectAndChapter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SyllabusProgressTest {

    @Test
    fun stageOfRecognizesThreeStagesAndScheduledRevisionsAsStudied() {
        val pending = TopicWithSubjectAndChapter(topicId = "t1", status = "Pending")
        val studiedOnly = TopicWithSubjectAndChapter(topicId = "t2", status = "Complete", studyCompleted = true)
        val upcomingRev = TopicWithSubjectAndChapter(topicId = "t3", status = "Upcoming", studyCompleted = true, nextRevisionDateMs = 1_000L)
        val todayRev = TopicWithSubjectAndChapter(topicId = "t4", status = "Today", totalRevisions = 1)
        val overdueRev = TopicWithSubjectAndChapter(topicId = "t5", status = "Overdue", revisionCount = 1)
        val masteredStatus = TopicWithSubjectAndChapter(topicId = "t6", status = "Completed", studyCompleted = true)
        val masteredScore = TopicWithSubjectAndChapter(topicId = "t7", status = "Upcoming", masteryScore = 100)

        assertEquals(SyllabusStage.NOT_STARTED, SyllabusProgress.stageOf(pending))
        assertEquals(SyllabusStage.STUDIED, SyllabusProgress.stageOf(studiedOnly))
        assertEquals(SyllabusStage.STUDIED, SyllabusProgress.stageOf(upcomingRev))
        assertEquals(SyllabusStage.STUDIED, SyllabusProgress.stageOf(todayRev))
        assertEquals(SyllabusStage.STUDIED, SyllabusProgress.stageOf(overdueRev))
        assertEquals(SyllabusStage.MASTERED, SyllabusProgress.stageOf(masteredStatus))
        assertEquals(SyllabusStage.MASTERED, SyllabusProgress.stageOf(masteredScore))
    }

    @Test
    fun stageCyclesCleanlyThroughAllThreeStages() {
        assertEquals(SyllabusStage.STUDIED, SyllabusStage.NOT_STARTED.next())
        assertEquals(SyllabusStage.MASTERED, SyllabusStage.STUDIED.next())
        assertEquals(SyllabusStage.NOT_STARTED, SyllabusStage.MASTERED.next())
    }

    @Test
    fun computeOverallNeverDoubleCountsCommonTopics() {
        val validExams = setOf("ssc", "rrb", "pcs")
        val topics = listOf(
            TopicWithSubjectAndChapter(topicId = "t1", topicName = "Polity", examIds = listOf("ssc", "rrb", "pcs"), status = "Completed"),
            TopicWithSubjectAndChapter(topicId = "t2", topicName = "Quant", examIds = listOf("ssc", "rrb"), status = "Upcoming", studyCompleted = true),
            TopicWithSubjectAndChapter(topicId = "t3", topicName = "State GK", examIds = listOf("pcs"), status = "Pending"),
            TopicWithSubjectAndChapter(topicId = "t4", topicName = "Orphan", examIds = listOf("deleted_exam"), status = "Pending")
        )

        val summary = SyllabusProgress.computeOverall(topics, validExams)

        assertEquals(4, summary.uniqueTopics)
        assertEquals(2, summary.studiedTopics) // t1 (mastered) + t2 (studied)
        assertEquals(1, summary.masteredTopics) // t1
        assertEquals(2, summary.notStartedTopics) // t3 + t4
        assertEquals(2, summary.commonTopicsCount) // t1 (3 exams) + t2 (2 exams)
        assertEquals(1, summary.unassignedTopicsCount) // t4 only has deleted_exam
        assertEquals(50, summary.studiedPercent)
        assertEquals(25, summary.masteredPercent)
    }

    @Test
    fun commonTopicsSortedByHighestExamOverlapFirst() {
        val validExams = setOf("ssc", "rrb", "pcs")
        val topics = listOf(
            TopicWithSubjectAndChapter(topicId = "two", examIds = listOf("ssc", "rrb")),
            TopicWithSubjectAndChapter(topicId = "one", examIds = listOf("ssc")),
            TopicWithSubjectAndChapter(topicId = "three", examIds = listOf("ssc", "rrb", "pcs"))
        )

        val common = SyllabusProgress.commonTopics(topics, validExams)
        assertEquals(listOf("three", "two"), common.map { it.topicId })
    }

    @Test
    fun computeForExamCountsMasteredInsideStudied() {
        val topics = listOf(
            TopicWithSubjectAndChapter(topicId = "t1", examIds = listOf("ssc"), status = "Completed"),
            TopicWithSubjectAndChapter(topicId = "t2", examIds = listOf("ssc"), status = "Today", studyCompleted = true),
            TopicWithSubjectAndChapter(topicId = "t3", examIds = listOf("ssc"), status = "Pending"),
            TopicWithSubjectAndChapter(topicId = "t4", examIds = listOf("rrb"), status = "Completed")
        )

        val coverage = SyllabusProgress.computeForExam("ssc", topics)
        assertEquals(3, coverage.totalTopics)
        assertEquals(2, coverage.studiedTopics)
        assertEquals(1, coverage.masteredTopics)
        assertEquals(1, coverage.notStartedTopics)
        assertEquals(66, coverage.studiedPercent)
        assertEquals(33, coverage.masteredPercent)
        assertTrue(coverage.studiedRatio > coverage.masteredRatio)
    }
}
