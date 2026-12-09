package com.example.data.model

enum class SubjectId(
    val displayName: String,
    val shortName: String,
    val boardTag: String,
    val theoryMarks: Int,
    val internalMarks: Int
) {
    MATHEMATICS("Mathematics", "Maths", "Core • 81-E", 80, 20),
    SCIENCE("Science", "Science", "Core • 83-E", 80, 20),
    SOCIAL_SCIENCE("Social Science", "Social", "Core • 85-E", 80, 20),
    ENGLISH("English", "English", "2nd Lang • 31-E", 80, 20),
    KANNADA("Kannada", "ಕನ್ನಡ", "1st Lang • 01-K", 100, 25),
    HINDI("Hindi", "हिन्दी", "3rd Lang • 61-H", 80, 20)
}

enum class DifficultyLevel(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    DIFFICULT("Difficult")
}

data class DefinitionItem(
    val term: String,
    val definition: String
)

data class SubjectiveQuestion(
    val id: String,
    val subjectId: SubjectId,
    val chapterId: String,
    val marks: Int, // 1, 2, 3, or 4
    val question: String,
    val answer: String,
    val conceptTag: String
)

data class LbaQuestionItem(
    val id: String,
    val difficulty: DifficultyLevel,
    val competencyTag: String,
    val question: String,
    val answer: String
)

data class LbaMaterial(
    val title: String,
    val learningOutcomes: List<String>,
    val questions: List<LbaQuestionItem>,
    val formativeActivity: String,
    val officialDsertUrl: String = com.example.util.ExternalIntents.DSERT_LBA_URL
)

data class ChapterContent(
    val id: String,
    val subjectId: SubjectId,
    val chapterNumber: Int,
    val unitGroup: String,
    val title: String,
    val overview: String,
    val detailedExplanation: String,
    val definitions: List<DefinitionItem>,
    val formulasOrGrammar: List<String>,
    val revisionNotes: List<String>,
    val importantQuestions: List<SubjectiveQuestion>,
    val practiceExercises: List<String>,
    val textbookEdition: String = "KTBS Karnataka SSLC 2026–27",
    val lbaMaterial: LbaMaterial? = null
)

data class McqQuestion(
    val id: String,
    val subjectId: SubjectId,
    val chapterId: String,
    val topic: String,
    val difficulty: DifficultyLevel,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val pyqYear: Int? = null
)

data class PyqQuestionItem(
    val id: String,
    val year: Int,
    val examSession: String,
    val subjectId: SubjectId,
    val chapterId: String,
    val marks: Int,
    val question: String,
    val answerKey: String,
    val stepByStepSolution: String
)

data class PyqPaperMeta(
    val id: String,
    val year: Int,
    val examSession: String,
    val subjectId: SubjectId,
    val title: String,
    val maxMarks: Int,
    val durationMinutes: Int,
    val officialPortalUrl: String,
    val sourceAttribution: String,
    val items: List<PyqQuestionItem>
)

data class DescriptiveModelItem(
    val marks: Int,
    val sectionTitle: String,
    val question: String,
    val modelAnswerPoints: String
)

data class ModelExamPaper(
    val id: String,
    val subjectId: SubjectId,
    val setNumber: Int = 1,
    val title: String,
    val blueprintSummary: String,
    val durationMinutes: Int,
    val objectiveMcqIds: List<String>,
    val marksPerMcq: Int = 2,
    val officialPortalUrl: String = com.example.util.ExternalIntents.KSEAB_OFFICIAL_URL,
    val descriptiveReviewItems: List<DescriptiveModelItem>
)

enum class DiagramType {
    CONCAVE_MIRROR_RAY,
    OHMS_LAW_CIRCUIT,
    TRIG_RIGHT_TRIANGLE,
    HUMAN_HEART_FLOW,
    CIRCLE_TANGENT_THEOREM,
    PH_SCALE_BAR
}

data class DiagramStudyGuide(
    val id: String,
    val subjectId: SubjectId,
    val title: String,
    val summary: String,
    val labels: List<String>,
    val diagramType: DiagramType
)
