package com.example.data.repository

import com.example.data.content.EnglishCurriculumData
import com.example.data.content.HindiCurriculumData
import com.example.data.content.KannadaCurriculumData
import com.example.data.content.MathCurriculumData
import com.example.data.content.McqBankData
import com.example.data.content.PyqAndModelPapersData
import com.example.data.content.ScienceCurriculumData
import com.example.data.content.SocialScienceCurriculumData
import com.example.data.model.ChapterContent
import com.example.data.model.DiagramStudyGuide
import com.example.data.model.DifficultyLevel
import com.example.data.model.McqQuestion
import com.example.data.model.ModelExamPaper
import com.example.data.model.PyqPaperMeta
import com.example.data.model.SubjectId
import com.example.data.model.SubjectiveQuestion

class CurriculumRepository {

    val allChapters: List<ChapterContent> =
        MathCurriculumData.chapters +
            ScienceCurriculumData.chapters +
            SocialScienceCurriculumData.chapters +
            EnglishCurriculumData.chapters +
            KannadaCurriculumData.chapters +
            HindiCurriculumData.chapters

    val allMcqs: List<McqQuestion> = McqBankData.allMcqs
    val allPyqPapers: List<PyqPaperMeta> = PyqAndModelPapersData.pyqPapers
    val allModelPapers: List<ModelExamPaper> = PyqAndModelPapersData.modelExamPapers
    val allDiagrams: List<DiagramStudyGuide> = PyqAndModelPapersData.diagramGuides
    val bonusExamTips: List<Pair<String, String>> = PyqAndModelPapersData.bonusExamStrategyTips

    fun chaptersForSubject(subjectId: SubjectId): List<ChapterContent> =
        allChapters.filter { it.subjectId == subjectId }.sortedBy { it.chapterNumber }

    fun chapterById(chapterId: String): ChapterContent? =
        allChapters.find { it.id == chapterId }

    fun pyqPaperById(paperId: String): PyqPaperMeta? =
        allPyqPapers.find { it.id == paperId }

    fun mcqsForFilter(
        subjectId: SubjectId? = null,
        chapterId: String? = null,
        topic: String? = null,
        difficulty: DifficultyLevel? = null
    ): List<McqQuestion> = allMcqs.filter { q ->
        (subjectId == null || q.subjectId == subjectId) &&
            (chapterId == null || q.chapterId == chapterId) &&
            (topic == null || q.topic == topic) &&
            (difficulty == null || q.difficulty == difficulty)
    }

    fun topicsForSubject(subjectId: SubjectId?): List<String> =
        allMcqs
            .filter { subjectId == null || it.subjectId == subjectId }
            .map { it.topic }
            .distinct()
            .sorted()

    fun mcqById(id: String): McqQuestion? = allMcqs.find { it.id == id }

    fun mcqsByIds(ids: List<String>): List<McqQuestion> {
        val lookup = allMcqs.associateBy { it.id }
        return ids.mapNotNull { lookup[it] }
    }

    fun allSubjectiveQuestions(
        subjectId: SubjectId? = null,
        marksFilter: Int? = null
    ): List<SubjectiveQuestion> = allChapters
        .filter { subjectId == null || it.subjectId == subjectId }
        .flatMap { it.importantQuestions }
        .filter { marksFilter == null || it.marks == marksFilter }

    fun modelPaperById(id: String): ModelExamPaper? = allModelPapers.find { it.id == id }

    fun dailyPracticeMcq(dayOfYearSeed: Int): McqQuestion {
        val idx = (dayOfYearSeed.coerceAtLeast(0)) % allMcqs.size
        return allMcqs[idx]
    }
}
