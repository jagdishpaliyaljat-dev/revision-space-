package com.example.services
import com.example.ui.*


import com.example.data.AnalyticsMetrics
import com.example.data.DashboardMetrics
import com.example.data.Revision
import com.example.data.Chapter
import com.example.data.Subject
import com.example.data.StudyLog
import com.example.data.TopicWithSubjectAndChapter
import com.example.data.UserProfile
import com.example.data.effectiveExamIds
import java.util.Calendar

class AnalyticsService {

    fun calculateDashboardMetrics(
        allTopics: List<TopicWithSubjectAndChapter>,
        activeId: String,
        logs: List<StudyLog>,
        revisions: List<Revision>
    ): DashboardMetrics {
        val topics = if (activeId.isEmpty() || activeId == "all") {
            allTopics
        } else {
            allTopics.filter { it.examIds.contains(activeId) }
        }
        val todayStr = currentDayString()
        val todayLog = logs.find { it.dateString == todayStr }
        val todayStudyTimeMs = (todayLog?.studyTimeMs ?: 0L) + (todayLog?.revisionTimeMs ?: 0L)
        
        val startOfTodayMs = getStartOfDayMs()
        val endOfTodayMs = startOfTodayMs + 86400000L - 1
        
        val activeTopicIds = topics.map { it.topicId }.toSet()
        val filteredRevisions = revisions
            .filter { activeId.isEmpty() || activeId == "all" || it.topicId in activeTopicIds }
            .sortedWith(
                compareBy<Revision> { it.status == "Completed" || it.status == "Complete" }
                    .thenByDescending { it.lastRevisionDateMs }
                    .thenBy { if (it.nextRevisionDateMs > 0L) it.nextRevisionDateMs else Long.MAX_VALUE }
            )
            .distinctBy { it.topicId.ifEmpty { it.id } }
            .map { rev ->
            if (rev.status == "Completed" || rev.status == "Complete") {
                rev
            } else {
                val nextRevStart = getStartOfDayMs(rev.nextRevisionDateMs)
                val calculatedStatus = when {
                    rev.nextRevisionDateMs <= 0L -> "Pending"
                    nextRevStart < startOfTodayMs -> "Overdue"
                    nextRevStart == startOfTodayMs -> "Today"
                    else -> "Upcoming"
                }
                rev.copy(status = calculatedStatus)
            }
        }
        
        val revMap = filteredRevisions.associateBy { it.topicId }
        val enrichedTopics = topics.map { topic ->
            val rev = revMap[topic.topicId]
            if (rev != null) {
                val effectiveNextDate = if (rev.nextRevisionDateMs > 0L) {
                    rev.nextRevisionDateMs
                } else if ((topic.nextRevisionDate ?: 0L) > 0L) {
                    topic.nextRevisionDate ?: 0L
                } else {
                    topic.nextRevisionDateMs
                }
                val isRevCompleted = rev.status == "Completed" || rev.status == "Complete"
                val isCompleted = isRevCompleted || ((topic.status == "Completed" || topic.status == "Complete") && effectiveNextDate <= 0L)
                val calculatedStatus = if (isCompleted) {
                    "Completed"
                } else if (effectiveNextDate <= 0L) {
                    "Pending"
                } else {
                    val nextRevStart = getStartOfDayMs(effectiveNextDate)
                    when {
                        nextRevStart < startOfTodayMs -> "Overdue"
                        nextRevStart == startOfTodayMs -> "Today"
                        else -> "Upcoming"
                    }
                }
                topic.copy(
                    revisionCount = if (rev.revisionCount > 0) rev.revisionCount else topic.revisionCount,
                    lastRevisionDateMs = if (rev.lastRevisionDateMs > 0L) rev.lastRevisionDateMs else topic.lastRevisionDateMs,
                    nextRevisionDateMs = effectiveNextDate,
                    status = calculatedStatus
                )
            } else {
                val effectiveNextDate = if ((topic.nextRevisionDate ?: 0L) > 0L) {
                    topic.nextRevisionDate ?: 0L
                } else {
                    topic.nextRevisionDateMs
                }
                val isCompleted = (topic.status == "Completed" || topic.status == "Complete") && effectiveNextDate <= 0L
                val calculatedStatus = if (isCompleted) {
                    "Completed"
                } else if (effectiveNextDate <= 0L) {
                    "Pending"
                } else {
                    val nextRevStart = getStartOfDayMs(effectiveNextDate)
                    when {
                        nextRevStart < startOfTodayMs -> "Overdue"
                        nextRevStart == startOfTodayMs -> "Today"
                        else -> "Upcoming"
                    }
                }
                topic.copy(
                    nextRevisionDateMs = effectiveNextDate,
                    status = calculatedStatus
                )
            }
        }

        val coveredTopicIds = enrichedTopics.map { it.topicId }.toSet()
        val orphanTopics = filteredRevisions.filter {
            it.topicId.isNotEmpty() && it.topicId !in coveredTopicIds && it.status != "Completed" && it.status != "Complete"
        }.map { rev ->
            TopicWithSubjectAndChapter(
                topicId = rev.topicId,
                topicName = rev.topicName.ifEmpty { "Revision Item" },
                chapterId = rev.chapterId,
                chapterName = rev.chapterName.ifEmpty { "General" },
                subjectId = rev.subjectId,
                subjectName = rev.subjectName.ifEmpty { "General Subject" },
                nextRevisionDateMs = rev.nextRevisionDateMs,
                status = rev.status,
                revisionStatus = rev.status,
                revisionCount = rev.revisionCount,
                lastRevisionDateMs = rev.lastRevisionDateMs,
                estimatedRevisionTimeMins = rev.duration.coerceAtLeast(15)
            )
        }
        val allEnrichedTopics = enrichedTopics + orphanTopics

        val todayDueTopics = allEnrichedTopics.filter { it.status == "Today" }
            .sortedWith(compareBy<TopicWithSubjectAndChapter> { it.nextRevisionDateMs }.thenBy { it.topicName })
        val overdueTopics = allEnrichedTopics.filter { it.status == "Overdue" }
            .sortedWith(compareBy<TopicWithSubjectAndChapter> { it.nextRevisionDateMs }.thenBy { it.topicName })
        val upcomingTopics = allEnrichedTopics.filter { it.status == "Upcoming" }
            .sortedWith(compareBy<TopicWithSubjectAndChapter> { it.nextRevisionDateMs }.thenBy { it.topicName })
        val pendingOnlyTopics = allEnrichedTopics.filter { it.status == "Pending" }
            .sortedWith(compareBy<TopicWithSubjectAndChapter> { it.topicName })
        val completedTopics = allEnrichedTopics.filter { it.status == "Completed" || it.status == "Complete" }
        val weakTopics = allEnrichedTopics.filter { it.masteryScore in 1..40 || (it.revisionCount > 0 && it.masteryScore <= 40) }
        val todayRevisedCount = allEnrichedTopics.count { it.lastRevisionDateMs in startOfTodayMs..endOfTodayMs }

        val existingTopicIdsInRevisions = filteredRevisions.map { it.topicId }.toSet()
        val synthesizedRevisions = allEnrichedTopics.filter { 
            it.topicId !in existingTopicIdsInRevisions && 
            (it.status == "Today" || it.status == "Overdue" || it.status == "Upcoming") 
        }.map { topic ->
            Revision(
                id = "topic_rev_${topic.topicId}",
                userId = "offline_user",
                subjectId = topic.subjectId,
                chapterId = topic.chapterId,
                topicId = topic.topicId,
                subjectName = topic.subjectName,
                chapterName = topic.chapterName,
                topicName = topic.topicName,
                revisionCount = topic.revisionCount,
                lastRevisionDateMs = topic.lastRevisionDateMs,
                nextRevisionDateMs = topic.nextRevisionDateMs,
                status = topic.status,
                duration = topic.estimatedRevisionTimeMins.coerceAtLeast(15)
            )
        }
        val combinedRevisions = filteredRevisions.filter { it.status != "Pending" } + synthesizedRevisions

        return DashboardMetrics(
            todayDue = todayDueTopics,
            pendingRevisions = overdueTopics,
            upcomingRevisions = upcomingTopics,
            completedTotal = completedTopics,
            studyTimeTodayStr = formatTime(todayStudyTimeMs),
            weakTopics = weakTopics,
            todayRevisedCount = todayRevisedCount,
            allRevisions = combinedRevisions,
            pendingTopics = pendingOnlyTopics
        )
    }

    fun calculateAnalyticsMetrics(
        allTopics: List<TopicWithSubjectAndChapter>,
        activeId: String,
        logs: List<StudyLog>,
        profile: UserProfile?,
        timeFilter: String,
        revisions: List<Revision>,
        tests: List<com.example.data.SubjectTest> = emptyList(),
        allChapters: List<Chapter> = emptyList(),
        allSubjects: List<Subject> = emptyList(),
        recentHistory: List<com.example.data.RevisionHistoryRecord> = emptyList()
    ): AnalyticsMetrics {
        val isAllExams = activeId.isEmpty() || activeId == "all"
        val topics = if (isAllExams) {
            allTopics
        } else {
            allTopics.filter { it.examIds.contains(activeId) }
        }

        val activeTopicIds = topics.map { it.topicId }.toSet()
        val startOfTodayMs = getStartOfDayMs()
        val endOfTodayMs = startOfTodayMs + 86400000L - 1

        val baseSubjects = if (allSubjects.isNotEmpty()) {
            allSubjects
        } else {
            topics.map {
                com.example.data.Subject(
                    id = it.subjectId,
                    name = it.subjectName,
                    examId = it.examIds.firstOrNull() ?: "",
                    examIds = it.examIds
                )
            }.distinctBy { it.id }
        }

        val filteredSubjects = if (isAllExams) {
            baseSubjects.filter { !it.isArchived }
        } else {
            baseSubjects.filter { subject ->
                !subject.isArchived && (
                    activeId in subject.effectiveExamIds() ||
                        topics.any { it.subjectId == subject.id }
                    )
            }
        }
        val filteredSubjectIds = filteredSubjects.map { it.id }.toSet()
        val filteredChapterIds = allChapters
            .filter { !it.isArchived && it.subjectId in filteredSubjectIds }
            .map { it.id }
            .toSet()

        // Scope revisions to active exam without dropping chapter-only revisions or completed history rows.
        val scopedRevisions = revisions.filter { rev ->
            if (isAllExams) {
                true
            } else if (rev.topicId.isNotEmpty()) {
                rev.topicId in activeTopicIds
            } else {
                rev.chapterId in filteredChapterIds || rev.subjectId in filteredSubjectIds
            }
        }

        val completedRevisionRows = scopedRevisions.filter {
            it.status == "Completed" || it.status == "Complete"
        }

        // Deduplicate ONLY active (non-completed) scheduled revisions per topic so completed history is preserved.
        val activeRevisionsByTopic = scopedRevisions
            .filter { it.status != "Completed" && it.status != "Complete" }
            .sortedWith(
                compareBy<Revision> { if (it.nextRevisionDateMs > 0L) it.nextRevisionDateMs else Long.MAX_VALUE }
                    .thenByDescending { it.lastRevisionDateMs }
            )
            .distinctBy { it.topicId.ifEmpty { it.id } }
            .map { rev ->
                val nextRevStart = getStartOfDayMs(rev.nextRevisionDateMs)
                val calculatedStatus = when {
                    rev.nextRevisionDateMs <= 0L -> "Pending"
                    nextRevStart < startOfTodayMs -> "Overdue"
                    nextRevStart == startOfTodayMs -> "Today"
                    else -> "Upcoming"
                }
                rev.copy(status = calculatedStatus)
            }

        val filteredLogs = logs.filter { isDateStringInFilter(it.dateString, timeFilter, endOfTodayMs) }

        val filteredHistory = recentHistory
            .filter { record ->
                val matchesExam = isAllExams || record.topicId in activeTopicIds
                val matchesPeriod = isTimestampInFilter(record.completedDateMs, timeFilter, endOfTodayMs)
                matchesExam && matchesPeriod
            }
            .sortedByDescending { it.completedDateMs }

        val loggedStudyTimeMs = filteredLogs.sumOf { it.studyTimeMs + it.revisionTimeMs }
        val totalStudyTimeMs = if (loggedStudyTimeMs > 0L) {
            loggedStudyTimeMs
        } else {
            filteredHistory.sumOf { it.durationMs }
        }

        val loggedSessions = filteredLogs.sumOf { maxOf(it.focusSessions, it.sessionCount) }
        val focusSessions = if (loggedSessions > 0) loggedSessions else filteredHistory.size

        val deepFocusThresholdMs = 25L * 60_000L
        val loggedDeepFocusMs = filteredLogs.sumOf { it.deepFocusTimeMs }
        val singleLogDeepFocusMs = filteredLogs
            .filter {
                it.deepFocusTimeMs == 0L &&
                    maxOf(it.focusSessions, it.sessionCount) == 1 &&
                    (it.studyTimeMs + it.revisionTimeMs) >= deepFocusThresholdMs
            }
            .sumOf { it.studyTimeMs + it.revisionTimeMs }
        val historyDeepFocusMs = filteredHistory
            .filter { it.durationMs >= deepFocusThresholdMs }
            .sumOf { it.durationMs }
        val deepFocusTimeMs = maxOf(loggedDeepFocusMs + singleLogDeepFocusMs, historyDeepFocusMs)

        val avgSessionMs = when {
            focusSessions > 0 && totalStudyTimeMs > 0L -> totalStudyTimeMs / focusSessions
            filteredHistory.isNotEmpty() -> filteredHistory.sumOf { it.durationMs } / filteredHistory.size
            else -> 0L
        }

        val loggedLongestMs = filteredLogs.maxOfOrNull { it.longestSessionMs } ?: 0L
        val singleSessionLogMaxMs = filteredLogs
            .filter { maxOf(it.focusSessions, it.sessionCount) == 1 }
            .maxOfOrNull { it.studyTimeMs + it.revisionTimeMs } ?: 0L
        val historyLongestMs = filteredHistory.maxOfOrNull { it.durationMs } ?: 0L
        val longestSessionMs = maxOf(loggedLongestMs, singleSessionLogMaxMs, historyLongestMs)

        val distractionCount = filteredLogs.sumOf { it.totalDistractions }
        val coinsEarned = profile?.totalCoins ?: 0

        // Revision Strength & Retention Rate: keep completed revisions even after a next revision is scheduled.
        val completedTopicKeys = (
            completedRevisionRows.map { it.topicId.ifEmpty { it.id } } +
                filteredHistory.filter { it.revisionNumber > 0 && it.topicId.isNotEmpty() }.map { it.topicId } +
                topics.filter { it.totalRevisions > 0 || it.completedRevisions > 0 || it.status == "Completed" }.map { it.topicId }
            ).toSet()
        val overdueTopicKeys = activeRevisionsByTopic
            .filter { it.status == "Overdue" }
            .map { it.topicId.ifEmpty { it.id } }
            .toSet()
        val allTrackedTopicKeys = (activeRevisionsByTopic.map { it.topicId.ifEmpty { it.id } } + completedTopicKeys).toSet()
        val effectiveCompletedCount = (completedTopicKeys - overdueTopicKeys).size
        val revisionStrength = if (allTrackedTopicKeys.isNotEmpty()) {
            ((effectiveCompletedCount * 100) / allTrackedTopicKeys.size).coerceIn(0, 100)
        } else {
            0
        }
        val productivityScore = revisionStrength
        val retentionRate = revisionStrength

        val totalTopicsCount = topics.size
        val completedTopicsCount = topics.count { it.status == "Completed" || it.status == "Complete" }

        val subjectProgressList = filteredSubjects.map { subject ->
            val subjectChapters = allChapters.filter { it.subjectId == subject.id && !it.isArchived }
            val subjectTopics = topics.filter { it.subjectId == subject.id }
            val subjectTopicIds = subjectTopics.map { it.topicId }.toSet()
            val completedTopics = subjectTopics.count { it.status == "Completed" || it.status == "Complete" }
            val totalTopics = if (subject.totalTopicsExpected > 0) {
                subject.totalTopicsExpected
            } else {
                maxOf(subjectTopics.size, subjectChapters.size)
            }
            val progressPercent = if (subjectChapters.isNotEmpty() && subjectTopics.isEmpty()) {
                val chapProgressList = subjectChapters.map { chapter ->
                    val chapRevs = completedRevisionRows.count { it.chapterId == chapter.id }
                    minOf(chapRevs * 10, 100)
                }
                chapProgressList.average().toInt().coerceIn(0, 100)
            } else if (totalTopics > 0) {
                ((completedTopics.toFloat() / totalTopics) * 100f).toInt().coerceIn(0, 100)
            } else {
                0
            }
            val rawTopicTimeMs = subjectTopics.sumOf { it.studyTimeMs + it.revisionTimeMs }
            val rawChapterTimeMs = subjectChapters.sumOf { it.totalStudyTimeMs + it.totalRevisionTimeMs }
            val subTimeMs = rawTopicTimeMs + rawChapterTimeMs
            val subReadiness = if (subjectTopics.isNotEmpty()) subjectTopics.sumOf { it.masteryScore } / subjectTopics.size else 0

            com.example.data.SubjectProgress(
                id = subject.id,
                name = subject.name,
                progress = progressPercent / 100f,
                percentage = "$progressPercent%",
                icon = subject.icon.ifEmpty { "book" },
                colorCode = subject.colorHex.ifEmpty { "#0061A4" },
                totalTopics = totalTopics,
                completedTopics = completedTopics,
                pendingTopics = maxOf(0, totalTopics - completedTopics),
                studyTimeMins = (subTimeMs / 60000).toInt(),
                revisionDueTopics = activeRevisionsByTopic.count { rev ->
                    val belongsToSubject = rev.subjectId == subject.id ||
                        (rev.subjectId.isEmpty() && rev.topicId in subjectTopicIds) ||
                        (rev.subjectId.isEmpty() && rev.chapterId in subjectChapters.map { ch -> ch.id })
                    belongsToSubject && (rev.status == "Overdue" || rev.status == "Today")
                },
                completionPercentage = progressPercent,
                examReadinessMeter = subReadiness
            )
        }

        val overallCompletionPercentage = if (allChapters.isNotEmpty() && allSubjects.isNotEmpty() && topics.isEmpty()) {
            if (subjectProgressList.isNotEmpty()) {
                val rawAvg = subjectProgressList.map { it.completionPercentage }.average().toInt()
                val scopedActiveChapters = allChapters.filter { !it.isArchived && it.subjectId in filteredSubjectIds }
                val allChaptersReachedTen = scopedActiveChapters.isNotEmpty() && scopedActiveChapters.all { chapter ->
                    val completedRevisions = completedRevisionRows.count { it.chapterId == chapter.id }
                    completedRevisions >= 10
                }
                if (allChaptersReachedTen) {
                    rawAvg.coerceIn(0, 100)
                } else {
                    minOf(rawAvg, 99).coerceIn(0, 100)
                }
            } else {
                0
            }
        } else if (subjectProgressList.any { it.totalTopics > 0 }) {
            subjectProgressList.filter { it.totalTopics > 0 }
                .map { it.completionPercentage }
                .average()
                .toInt()
                .coerceIn(0, 100)
        } else {
            if (totalTopicsCount > 0) (completedTopicsCount * 100) / totalTopicsCount else 0
        }

        // Scope test scores by active exam and time filter
        val filteredTests = tests.filter { test ->
            val matchesExam = isAllExams || (test.subjectId.isNotEmpty() && test.subjectId in filteredSubjectIds) ||
                (test.subjectId.isEmpty() && isAllExams)
            val matchesPeriod = isTimestampInFilter(test.dateMs, timeFilter, endOfTodayMs)
            matchesExam && matchesPeriod && test.totalMarks > 0f
        }
        val averageScore = if (filteredTests.isNotEmpty()) {
            val totalScore = filteredTests.sumOf { (it.marksObtained / it.totalMarks * 100).toDouble() }
            (totalScore / filteredTests.size).toInt().coerceIn(0, 100)
        } else {
            0
        }

        // Calculate Study Consistency (unique active days bounded by elapsed days in period)
        val activeDays = filteredLogs
            .filter { (it.studyTimeMs + it.revisionTimeMs) > 0L }
            .map { it.dateString.trim() }
            .distinct()
            .size
        val totalDaysPeriod = when {
            timeFilter == "Today" -> 1
            timeFilter == "Week" || timeFilter == "This Week" -> {
                val startOfWeek = getStartOfWeekMs()
                maxOf(1, ((startOfTodayMs - startOfWeek) / 86400000L).toInt() + 1).coerceAtMost(7)
            }
            timeFilter == "Month" || timeFilter == "This Month" -> {
                val startOfMonth = getStartOfMonthMs()
                maxOf(1, ((startOfTodayMs - startOfMonth) / 86400000L).toInt() + 1)
            }
            timeFilter == "Yearly" || timeFilter == "This Year" -> {
                val startOfYear = getStartOfYearMs()
                maxOf(1, ((startOfTodayMs - startOfYear) / 86400000L).toInt() + 1)
            }
            timeFilter.startsWith("Custom:") -> {
                try {
                    val dates = timeFilter.removePrefix("Custom:").split("|")
                    if (dates.size == 2) {
                        val startMs = parseDateStringToMs(dates[0])
                        val endMs = parseDateStringToMs(dates[1])
                        val days = ((endMs - startMs) / 86400000L).toInt() + 1
                        maxOf(1, days)
                    } else 7
                } catch (e: Exception) { 7 }
            }
            else -> {
                val earliestLogMs = logs
                    .filter { (it.studyTimeMs + it.revisionTimeMs) > 0L }
                    .mapNotNull { parseDateStringToMs(it.dateString).takeIf { ms -> ms > 0L } }
                    .minOrNull()
                if (earliestLogMs != null && earliestLogMs <= startOfTodayMs) {
                    maxOf(1, ((startOfTodayMs - earliestLogMs) / 86400000L).toInt() + 1)
                } else {
                    maxOf(1, activeDays)
                }
            }
        }
        val studyConsistency = if (totalDaysPeriod > 0) {
            ((activeDays * 100) / totalDaysPeriod).coerceIn(0, 100)
        } else 0

        // Weighted Exam Readiness:
        // Syllabus Completion = 40%, Revision Strength = 30%, Average Test Score = 20%, Study Consistency = 10%
        val hasReadinessSignal = totalTopicsCount > 0 ||
            subjectProgressList.isNotEmpty() ||
            filteredTests.isNotEmpty() ||
            activeDays > 0
        val readinessPercentage = if (hasReadinessSignal) {
            val weighted = (overallCompletionPercentage * 0.40) +
                (revisionStrength * 0.30) +
                (averageScore * 0.20) +
                (studyConsistency * 0.10)
            weighted.toInt().coerceIn(0, 100)
        } else {
            0
        }

        val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val weeklyActivity = if (timeFilter.startsWith("Custom:")) {
            try {
                val dates = timeFilter.removePrefix("Custom:").split("|")
                if (dates.size == 2) {
                    val startMs = parseDateStringToMs(dates[0])
                    val endMs = parseDateStringToMs(dates[1])
                    val daysCount = ((endMs - startMs) / 86400000L).toInt() + 1

                    if (daysCount in 1..14) {
                        (0 until daysCount).map { idx ->
                            val cal = Calendar.getInstance().apply {
                                timeInMillis = startMs
                                add(Calendar.DAY_OF_YEAR, idx)
                            }
                            val dayStartMs = getStartOfDayMs(cal.timeInMillis)
                            val dayEndMs = dayStartMs + 86400000L - 1
                            val dayName = if (daysCount <= 7) {
                                when (cal.get(Calendar.DAY_OF_WEEK)) {
                                    Calendar.MONDAY -> "Mon"
                                    Calendar.TUESDAY -> "Tue"
                                    Calendar.WEDNESDAY -> "Wed"
                                    Calendar.THURSDAY -> "Thu"
                                    Calendar.FRIDAY -> "Fri"
                                    Calendar.SATURDAY -> "Sat"
                                    Calendar.SUNDAY -> "Sun"
                                    else -> ""
                                }
                            } else {
                                "${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH) + 1}"
                            }

                            val dayLogs = logs.filter {
                                val logMs = parseDateStringToMs(it.dateString)
                                logMs in dayStartMs..dayEndMs
                            }
                            val hours = dayLogs.sumOf { it.studyTimeMs + it.revisionTimeMs } / 3600000f
                            val sessions = dayLogs.sumOf { maxOf(it.focusSessions, it.sessionCount) }
                            com.example.data.DayActivity(dayName, hours, sessions)
                        }
                    } else {
                        val step = maxOf(1, daysCount / 7)
                        (0 until 7).map { idx ->
                            val chunkStartCal = Calendar.getInstance().apply {
                                timeInMillis = startMs
                                add(Calendar.DAY_OF_YEAR, idx * step)
                            }
                            val chunkStartMs = getStartOfDayMs(chunkStartCal.timeInMillis)
                            val chunkEndMs = if (idx == 6) {
                                endMs + 86400000L - 1
                            } else {
                                val endCal = Calendar.getInstance().apply {
                                    timeInMillis = chunkStartMs
                                    add(Calendar.DAY_OF_YEAR, step)
                                }
                                endCal.timeInMillis - 1
                            }
                            val label = "${chunkStartCal.get(Calendar.DAY_OF_MONTH)}/${chunkStartCal.get(Calendar.MONTH) + 1}"

                            val dayLogs = logs.filter {
                                val logMs = parseDateStringToMs(it.dateString)
                                logMs in chunkStartMs..chunkEndMs
                            }
                            val hours = dayLogs.sumOf { it.studyTimeMs + it.revisionTimeMs } / 3600000f
                            val sessions = dayLogs.sumOf { maxOf(it.focusSessions, it.sessionCount) }
                            com.example.data.DayActivity(label, hours, sessions)
                        }
                    }
                } else {
                    buildCurrentWeekActivity(logs, daysOfWeek)
                }
            } catch (e: Exception) {
                buildCurrentWeekActivity(logs, daysOfWeek)
            }
        } else {
            buildCurrentWeekActivity(logs, daysOfWeek)
        }

        val dailyHours = weeklyActivity.map { it.hours }
        val maxDailyHours = maxOf(8f, dailyHours.maxOrNull() ?: 8f)

        val subjectPerformance = subjectProgressList.map {
            com.example.data.SubjectPerformance(
                name = it.name,
                percentage = it.examReadinessMeter,
                colorCode = it.colorCode,
                icon = "school"
            )
        }

        val totalTimeMins = subjectProgressList.sumOf { it.studyTimeMins }
        val studyTimeBreakdown = subjectProgressList.map {
            val share = if (totalTimeMins > 0) (it.studyTimeMins * 100) / totalTimeMins else 0
            val hrs = it.studyTimeMins / 60
            val mins = it.studyTimeMins % 60
            val timeStr = if (hrs > 0) "${hrs}h ${mins}m" else "${mins}m"
            com.example.data.SubjectBreakdown(
                name = it.name,
                percentage = share,
                colorCode = it.colorCode,
                timeStr = timeStr
            )
        }

        val expectedScoreRange = if (averageScore > 0) {
            "${maxOf(0, averageScore - 5)} - ${minOf(100, averageScore + 5)}%"
        } else {
            "0 - 0%"
        }

        val completedRevsInPeriod = completedRevisionRows.count { rev ->
            isTimestampInFilter(rev.lastRevisionDateMs, timeFilter, endOfTodayMs)
        }
        val historyRevsInPeriod = filteredHistory.count { it.revisionNumber > 0 }
        val topicTotalRevsAllTime = if (isAllTimeFilter(timeFilter)) {
            topics.sumOf { maxOf(it.totalRevisions, it.completedRevisions) }
        } else 0
        val revisionsCompletedCount = maxOf(completedRevsInPeriod, historyRevsInPeriod, topicTotalRevsAllTime)

        val (computedCurrentStreak, computedBestStreak) = computeStreaksFromLogs(logs)
        val hasPositiveStudyLogs = logs.any { (it.studyTimeMs + it.revisionTimeMs) > 0L }
        val effectiveCurrentStreak = if (hasPositiveStudyLogs) computedCurrentStreak else (profile?.currentStreak ?: 0)
        val effectiveBestStreak = maxOf(computedBestStreak, profile?.longestStreak ?: 0, effectiveCurrentStreak)

        return AnalyticsMetrics(
            totalStudyTimeStr = formatTime(totalStudyTimeMs),
            productivityScore = productivityScore,
            focusSessions = focusSessions,
            coinsEarned = coinsEarned,
            totalRevisions = revisionsCompletedCount,
            completedTopics = completedTopicsCount,
            pendingTopics = maxOf(0, totalTopicsCount - completedTopicsCount),
            overallCompletionPercentage = overallCompletionPercentage,
            overallProgressPercentage = overallCompletionPercentage,
            averageScore = averageScore,
            readinessPercentage = readinessPercentage,
            examReadiness = readinessPercentage,
            subjectProgress = subjectProgressList,
            weeklyActivity = weeklyActivity,
            dailyHours = dailyHours,
            maxDailyHours = maxDailyHours,
            subjectPerformance = subjectPerformance,
            studyTimeBreakdown = studyTimeBreakdown,
            deepFocusTimeStr = formatTime(deepFocusTimeMs),
            averageSessionStr = formatAvgSession(avgSessionMs),
            longestSessionStr = formatTime(longestSessionMs),
            distractionCount = distractionCount,
            currentStreak = effectiveCurrentStreak,
            bestStreak = effectiveBestStreak,
            daysCompleted = activeDays,
            dayStreak = effectiveCurrentStreak,
            targetExamName = "No exam set",
            expectedScoreRange = expectedScoreRange,
            retentionRate = retentionRate,
            recentSessions = filteredHistory
        )
    }

    private fun buildCurrentWeekActivity(
        logs: List<StudyLog>,
        daysOfWeek: List<String>
    ): List<com.example.data.DayActivity> {
        val weekStartMs = getStartOfWeekMs()
        return daysOfWeek.mapIndexed { idx, day ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = weekStartMs
                add(Calendar.DAY_OF_YEAR, idx)
            }
            val dayStartMs = getStartOfDayMs(cal.timeInMillis)
            val dayEndMs = dayStartMs + 86400000L - 1
            val dayLogs = logs.filter {
                val logMs = parseDateStringToMs(it.dateString)
                logMs in dayStartMs..dayEndMs
            }
            val hours = dayLogs.sumOf { it.studyTimeMs + it.revisionTimeMs } / 3600000f
            val sessions = dayLogs.sumOf { maxOf(it.focusSessions, it.sessionCount) }
            com.example.data.DayActivity(day, hours, sessions)
        }
    }

    private fun isAllTimeFilter(timeFilter: String): Boolean =
        timeFilter == "Overall" || timeFilter == "All" || timeFilter == "All Time" ||
            (timeFilter != "Today" &&
                timeFilter != "Week" && timeFilter != "This Week" &&
                timeFilter != "Month" && timeFilter != "This Month" &&
                timeFilter != "Yearly" && timeFilter != "This Year" &&
                !timeFilter.startsWith("Custom:"))

    private fun isDateStringInFilter(dateStr: String, timeFilter: String, endOfTodayMs: Long): Boolean {
        if (isAllTimeFilter(timeFilter)) return true
        if (timeFilter == "Today") {
            return dateStr.trim() == currentDayString()
        }
        val logMs = parseDateStringToMs(dateStr)
        if (logMs <= 0L) return false
        return isTimestampInFilter(logMs, timeFilter, endOfTodayMs)
    }

    private fun isTimestampInFilter(timeMs: Long, timeFilter: String, endOfTodayMs: Long): Boolean {
        if (isAllTimeFilter(timeFilter)) return true
        if (timeMs <= 0L) return false
        return when {
            timeFilter == "Today" -> timeMs in getStartOfDayMs()..endOfTodayMs
            timeFilter == "Week" || timeFilter == "This Week" -> timeMs in getStartOfWeekMs()..endOfTodayMs
            timeFilter == "Month" || timeFilter == "This Month" -> timeMs in getStartOfMonthMs()..endOfTodayMs
            timeFilter == "Yearly" || timeFilter == "This Year" -> timeMs in getStartOfYearMs()..endOfTodayMs
            timeFilter.startsWith("Custom:") -> {
                try {
                    val dates = timeFilter.removePrefix("Custom:").split("|")
                    if (dates.size == 2) {
                        val startMs = parseDateStringToMs(dates[0])
                        val endMs = parseDateStringToMs(dates[1]) + 86400000L - 1
                        timeMs in startMs..endMs
                    } else true
                } catch (e: Exception) { true }
            }
            else -> true
        }
    }

    private fun getStartOfDayMs(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getStartOfDayMs(timeMs: Long): Long {
        if (timeMs <= 0L) return 0L
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timeMs
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getStartOfWeekMs(): Long {
        val calendar = Calendar.getInstance()
        calendar.firstDayOfWeek = Calendar.MONDAY
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val now = System.currentTimeMillis()
        if (calendar.timeInMillis > now) {
            calendar.add(Calendar.DAY_OF_YEAR, -7)
        }
        return calendar.timeInMillis
    }

    private fun getStartOfMonthMs(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getStartOfYearMs(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_YEAR, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun currentDayString(): String {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
    }

    private fun formatTime(ms: Long): String {
        val totalMinutes = ms / 60000
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return "${hours}h ${minutes}m"
    }

    private fun formatAvgSession(ms: Long): String {
        val totalMinutes = (ms / 60000).toInt()
        if (totalMinutes <= 0) return "0 min"
        return if (totalMinutes < 60) {
            "$totalMinutes min"
        } else {
            val hours = totalMinutes / 60
            val minutes = totalMinutes % 60
            "${hours}h ${minutes}m"
        }
    }

    private fun parseDateStringToMs(dateStr: String): Long {
        return parseDateStringToMsStatic(dateStr)
    }

    companion object {
        private fun parseDateStringToMsStatic(dateStr: String): Long {
            try {
                val parts = dateStr.trim().split("-")
                if (parts.size == 3) {
                    val calendar = Calendar.getInstance()
                    calendar.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt(), 0, 0, 0)
                    calendar.set(Calendar.MILLISECOND, 0)
                    return calendar.timeInMillis
                }
            } catch (e: Exception) {}
            return 0L
        }

        private fun formatCalendarDay(calendar: Calendar): String {
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH) + 1
            val day = calendar.get(Calendar.DAY_OF_MONTH)
            return "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
        }

        /**
         * Computes (currentStreak, bestStreak) from real StudyLog entries using calendar-day stepping
         * so daylight-saving transitions never break consecutive streaks.
         */
        fun computeStreaksFromLogs(
            logs: List<StudyLog>,
            todayMs: Long = System.currentTimeMillis()
        ): Pair<Int, Int> {
            val activeDateSet = logs
                .filter { (it.studyTimeMs + it.revisionTimeMs) > 0L }
                .mapNotNull { log ->
                    val ms = parseDateStringToMsStatic(log.dateString)
                    if (ms > 0L) {
                        val cal = Calendar.getInstance().apply { timeInMillis = ms }
                        formatCalendarDay(cal)
                    } else null
                }
                .toSortedSet()

            if (activeDateSet.isEmpty()) return 0 to 0

            // Best streak across all active dates
            var bestStreak = 0
            var runningStreak = 0
            var previousDay: Calendar? = null
            for (dateStr in activeDateSet) {
                val ms = parseDateStringToMsStatic(dateStr)
                val curr = Calendar.getInstance().apply { timeInMillis = ms }
                val isNextDay = previousDay?.let { prev ->
                    val expected = prev.clone() as Calendar
                    expected.add(Calendar.DAY_OF_YEAR, 1)
                    expected.get(Calendar.YEAR) == curr.get(Calendar.YEAR) &&
                        expected.get(Calendar.DAY_OF_YEAR) == curr.get(Calendar.DAY_OF_YEAR)
                } ?: false
                runningStreak = if (isNextDay) runningStreak + 1 else 1
                if (runningStreak > bestStreak) bestStreak = runningStreak
                previousDay = curr
            }

            // Current streak ending at today (or yesterday if today hasn't been studied yet)
            val cursor = Calendar.getInstance().apply {
                timeInMillis = todayMs
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (formatCalendarDay(cursor) !in activeDateSet) {
                cursor.add(Calendar.DAY_OF_YEAR, -1)
                if (formatCalendarDay(cursor) !in activeDateSet) {
                    return 0 to bestStreak
                }
            }

            var currentStreak = 0
            while (formatCalendarDay(cursor) in activeDateSet) {
                currentStreak++
                cursor.add(Calendar.DAY_OF_YEAR, -1)
            }

            return currentStreak to maxOf(bestStreak, currentStreak)
        }
    }
}
