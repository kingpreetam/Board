package com.example.data.content

import com.example.data.model.DescriptiveModelItem
import com.example.data.model.DiagramStudyGuide
import com.example.data.model.DiagramType
import com.example.data.model.ModelExamPaper
import com.example.data.model.PyqPaperMeta
import com.example.data.model.PyqQuestionItem
import com.example.data.model.SubjectId
import com.example.util.ExternalIntents

object PyqAndModelPapersData {

    /**
     * 18 Previous Year Question Papers (2025, 2024, 2023 × all 6 Karnataka SSLC subjects).
     * Every chapterId is strictly verified against the 2026–27 KTBS textbook chapters.
     * Official PDFs link directly to the KSEAB portal (kseab.karnataka.gov.in).
     */
    val pyqPapers: List<PyqPaperMeta> = listOf(
        // -------------------- MATHEMATICS PYQs (3 Years) --------------------
        PyqPaperMeta(
            id = "pyq_math_2025",
            year = 2025,
            examSession = "March / April 2025 Annual Exam",
            subjectId = SubjectId.MATHEMATICS,
            title = "KSEAB SSLC Mathematics — 2025 Annual Paper",
            maxMarks = 80,
            durationMinutes = 195,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2025 Mathematics (81-E) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_m25_1", year = 2025, examSession = "March 2025",
                    subjectId = SubjectId.MATHEMATICS, chapterId = "math_10", marks = 1,
                    question = "Tangents PA and PB from an external point P to a circle with centre O are inclined at 80°. Find ∠POA.",
                    answerKey = "∠POA = 50°",
                    stepByStepSolution = "1. ∠AOB + ∠APB = 180° ⇒ ∠AOB = 180° − 80° = 100°.\n2. ΔPOA ≅ ΔPOB (RHS congruence).\n3. Therefore, ∠POA = ½ × 100° = 50°."
                ),
                PyqQuestionItem(
                    id = "pyq_m25_2", year = 2025, examSession = "March 2025",
                    subjectId = SubjectId.MATHEMATICS, chapterId = "math_04", marks = 2,
                    question = "Find the roots of the quadratic equation x² + 7x + 12 = 0 by factorisation.",
                    answerKey = "x = −3 or x = −4",
                    stepByStepSolution = "1. Split middle term: x² + 3x + 4x + 12 = 0.\n2. x(x + 3) + 4(x + 3) = 0.\n3. (x + 3)(x + 4) = 0 ⇒ x = −3 or x = −4."
                ),
                PyqQuestionItem(
                    id = "pyq_m25_3", year = 2025, examSession = "March 2025",
                    subjectId = SubjectId.MATHEMATICS, chapterId = "math_06", marks = 4,
                    question = "State and prove the Basic Proportionality Theorem (Thales Theorem).",
                    answerKey = "AD/DB = AE/EC when DE ∥ BC in ΔABC.",
                    stepByStepSolution = "1. Statement: A line drawn parallel to one side of a triangle divides the other two sides in the same ratio.\n2. Construction: Join BE, CD; draw EN ⊥ AB and DM ⊥ AC.\n3. ar(ΔADE)/ar(ΔBDE) = AD/DB and ar(ΔADE)/ar(ΔDEC) = AE/EC.\n4. Since ΔBDE and ΔDEC share base DE between parallels DE ∥ BC, their areas are equal ⇒ AD/DB = AE/EC."
                )
            )
        ),
        PyqPaperMeta(
            id = "pyq_math_2024",
            year = 2024,
            examSession = "March / April 2024 Annual Exam",
            subjectId = SubjectId.MATHEMATICS,
            title = "KSEAB SSLC Mathematics — 2024 Annual Paper",
            maxMarks = 80,
            durationMinutes = 195,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2024 Mathematics (81-E) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_m24_1", year = 2024, examSession = "March 2024",
                    subjectId = SubjectId.MATHEMATICS, chapterId = "math_05", marks = 2,
                    question = "Find the 10th term of the Arithmetic Progression 2, 7, 12, ...",
                    answerKey = "a₁₀ = 47",
                    stepByStepSolution = "1. a = 2, d = 7 − 2 = 5, n = 10.\n2. aₙ = a + (n − 1)d.\n3. a₁₀ = 2 + 9(5) = 2 + 45 = 47."
                ),
                PyqQuestionItem(
                    id = "pyq_m24_2", year = 2024, examSession = "March 2024",
                    subjectId = SubjectId.MATHEMATICS, chapterId = "math_03", marks = 4,
                    question = "Solve graphically: 2x + y = 6 and x + y = 4.",
                    answerKey = "x = 2, y = 2",
                    stepByStepSolution = "1. Line 1 (2x + y = 6): (0,6), (2,2), (3,0).\n2. Line 2 (x + y = 4): (0,4), (2,2), (4,0).\n3. Plotting both straight lines shows intersection at P(2, 2) ⇒ x = 2, y = 2."
                )
            )
        ),
        PyqPaperMeta(
            id = "pyq_math_2023",
            year = 2023,
            examSession = "March / April 2023 Annual Exam",
            subjectId = SubjectId.MATHEMATICS,
            title = "KSEAB SSLC Mathematics — 2023 Annual Paper",
            maxMarks = 80,
            durationMinutes = 195,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2023 Mathematics (81-E) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_m23_1", year = 2023, examSession = "March 2023",
                    subjectId = SubjectId.MATHEMATICS, chapterId = "math_01", marks = 2,
                    question = "Prove that √2 is an irrational number.",
                    answerKey = "Proof by contradiction using Fundamental Theorem of Arithmetic.",
                    stepByStepSolution = "1. Assume √2 = a/b (a, b coprime integers, b ≠ 0).\n2. Squaring gives 2b² = a² ⇒ 2 divides a.\n3. Put a = 2c ⇒ 2b² = 4c² ⇒ b² = 2c² ⇒ 2 divides b.\n4. Contradiction: a and b share common factor 2. Hence √2 is irrational."
                ),
                PyqQuestionItem(
                    id = "pyq_m23_2", year = 2023, examSession = "March 2023",
                    subjectId = SubjectId.MATHEMATICS, chapterId = "math_13", marks = 3,
                    question = "Find the Mode of a distribution whose Mean is 24 and Median is 26.",
                    answerKey = "Mode = 30",
                    stepByStepSolution = "Using empirical relation 3 Median = Mode + 2 Mean ⇒ Mode = 3(26) − 2(24) = 78 − 48 = 30."
                )
            )
        ),

        // -------------------- SCIENCE PYQs (3 Years) --------------------
        PyqPaperMeta(
            id = "pyq_sci_2025",
            year = 2025,
            examSession = "March / April 2025 Annual Exam",
            subjectId = SubjectId.SCIENCE,
            title = "KSEAB SSLC Science — 2025 Annual Paper",
            maxMarks = 80,
            durationMinutes = 195,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2025 Science (83-E) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_s25_1", year = 2025, examSession = "March 2025",
                    subjectId = SubjectId.SCIENCE, chapterId = "sci_04", marks = 1,
                    question = "How many covalent bonds are present in one molecule of ethane (C₂H₆)?",
                    answerKey = "7 covalent bonds",
                    stepByStepSolution = "Ethane contains 1 C–C single covalent bond and 6 C–H single covalent bonds: 1 + 6 = 7."
                ),
                PyqQuestionItem(
                    id = "pyq_s25_2", year = 2025, examSession = "March 2025",
                    subjectId = SubjectId.SCIENCE, chapterId = "sci_11", marks = 3,
                    question = "State Ohm's law. Three resistors of 4 Ω, 6 Ω, and 12 Ω are connected in parallel. Find the equivalent resistance.",
                    answerKey = "V = IR; Equivalent resistance Rₚ = 2 Ω",
                    stepByStepSolution = "1. Ohm's law: At constant temperature, V ∝ I (V = IR).\n2. 1/Rₚ = 1/4 + 1/6 + 1/12 = (3 + 2 + 1)/12 = 6/12 = 1/2 ⇒ Rₚ = 2 Ω."
                )
            )
        ),
        PyqPaperMeta(
            id = "pyq_sci_2024",
            year = 2024,
            examSession = "March / April 2024 Annual Exam",
            subjectId = SubjectId.SCIENCE,
            title = "KSEAB SSLC Science — 2024 Annual Paper",
            maxMarks = 80,
            durationMinutes = 195,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2024 Science (83-E) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_s24_1", year = 2024, examSession = "March 2024",
                    subjectId = SubjectId.SCIENCE, chapterId = "sci_08", marks = 3,
                    question = "Write the checkerboard (Punnett square) for Mendel's monohybrid cross between pure tall (TT) and pure dwarf (tt) pea plants and state the F₂ phenotypic ratio.",
                    answerKey = "F₂ Phenotypic Ratio = 3 Tall : 1 Dwarf; Genotypic = 1 TT : 2 Tt : 1 tt",
                    stepByStepSolution = "1. Parents: TT × tt ⇒ F₁ = all Tt (Tall).\n2. Self-pollination Tt × Tt gives F₂: TT, Tt, Tt, tt ⇒ 3 Tall : 1 Dwarf."
                ),
                PyqQuestionItem(
                    id = "pyq_s24_2", year = 2024, examSession = "March 2024",
                    subjectId = SubjectId.SCIENCE, chapterId = "sci_12", marks = 2,
                    question = "State Fleming's Left-Hand Rule.",
                    answerKey = "Thumb = Force/Motion, Forefinger = Magnetic Field, Middle finger = Current.",
                    stepByStepSolution = "Hold thumb, forefinger, and middle finger of the left hand mutually perpendicular. Forefinger along magnetic field, middle finger along current ⇒ thumb shows force/motion direction."
                )
            )
        ),
        PyqPaperMeta(
            id = "pyq_sci_2023",
            year = 2023,
            examSession = "March / April 2023 Annual Exam",
            subjectId = SubjectId.SCIENCE,
            title = "KSEAB SSLC Science — 2023 Annual Paper",
            maxMarks = 80,
            durationMinutes = 195,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2023 Science (83-E) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_s23_1", year = 2023, examSession = "March 2023",
                    subjectId = SubjectId.SCIENCE, chapterId = "sci_02", marks = 2,
                    question = "Write the chemical formula and two industrial uses of Plaster of Paris.",
                    answerKey = "CaSO₄·½H₂O; used for fractured bone casts and decorative ceilings.",
                    stepByStepSolution = "1. Formula: Calcium sulphate hemihydrate (CaSO₄·½H₂O).\n2. Uses: Setting fractured bones in exact alignment, making toys/statues and smooth wall surfaces."
                ),
                PyqQuestionItem(
                    id = "pyq_s23_2", year = 2023, examSession = "March 2023",
                    subjectId = SubjectId.SCIENCE, chapterId = "sci_09", marks = 3,
                    question = "A concave lens has focal length 15 cm. At what distance should an object be placed so that its image is formed at 10 cm from the lens?",
                    answerKey = "u = −30 cm",
                    stepByStepSolution = "1. f = −15 cm, v = −10 cm.\n2. 1/u = 1/v − 1/f = −1/10 + 1/15 = (−3 + 2)/30 = −1/30 ⇒ u = −30 cm."
                )
            )
        ),

        // -------------------- SOCIAL SCIENCE PYQs (3 Years) --------------------
        PyqPaperMeta(
            id = "pyq_soc_2025",
            year = 2025,
            examSession = "March / April 2025 Annual Exam",
            subjectId = SubjectId.SOCIAL_SCIENCE,
            title = "KSEAB SSLC Social Science — 2025 Annual Paper",
            maxMarks = 80,
            durationMinutes = 195,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2025 Social Science (85-E) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_soc25_1", year = 2025, examSession = "March 2025",
                    subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_08", marks = 1,
                    question = "Which Article of the Indian Constitution abolishes the practice of untouchability?",
                    answerKey = "Article 17",
                    stepByStepSolution = "Article 17 strictly abolishes untouchability and makes its practice a punishable offence."
                ),
                PyqQuestionItem(
                    id = "pyq_soc25_2", year = 2025, examSession = "March 2025",
                    subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_04", marks = 3,
                    question = "Explain the contributions of Krishnaraja Wodeyar IV that made Mysore a 'Model State'.",
                    answerKey = "Free primary education, University of Mysore (1916), KRS Dam, Bhadravati Iron Works, Miller Commission.",
                    stepByStepSolution = "1. Abolished primary school fees and promoted girls' education.\n2. Founded University of Mysore (1916) and aided IISc.\n3. Built KRS Dam, Bhadravati Iron & Steel Works, and Mysore Soap Factory."
                )
            )
        ),
        PyqPaperMeta(
            id = "pyq_soc_2024",
            year = 2024,
            examSession = "March / April 2024 Annual Exam",
            subjectId = SubjectId.SOCIAL_SCIENCE,
            title = "KSEAB SSLC Social Science — 2024 Annual Paper",
            maxMarks = 80,
            durationMinutes = 195,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2024 Social Science (85-E) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_soc24_1", year = 2024, examSession = "March 2024",
                    subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_01", marks = 1,
                    question = "Which city was known as the 'Gateway of European Trade'?",
                    answerKey = "Constantinople",
                    stepByStepSolution = "Constantinople was the central trade link between Asia and Europe until Ottoman Turks captured it in 1453."
                ),
                PyqQuestionItem(
                    id = "pyq_soc24_2", year = 2024, examSession = "March 2024",
                    subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_30", marks = 3,
                    question = "Explain the importance of Panchayat Raj institutions in rural development.",
                    answerKey = "Decentralisation, rural infrastructure, women's representation, poverty alleviation.",
                    stepByStepSolution = "1. Builds rural roads, drinking water pipelines, sanitation, and primary schools.\n2. Implements MGNREGA employment and housing schemes.\n3. Empowers women via 50% reservation in Karnataka local bodies."
                )
            )
        ),
        PyqPaperMeta(
            id = "pyq_soc_2023",
            year = 2023,
            examSession = "March / April 2023 Annual Exam",
            subjectId = SubjectId.SOCIAL_SCIENCE,
            title = "KSEAB SSLC Social Science — 2023 Annual Paper",
            maxMarks = 80,
            durationMinutes = 195,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2023 Social Science (85-E) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_soc23_1", year = 2023, examSession = "March 2023",
                    subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_04", marks = 1,
                    question = "Which treaty ended the Third Anglo-Mysore War in 1792?",
                    answerKey = "Treaty of Srirangapatna",
                    stepByStepSolution = "Tipu Sultan signed the Treaty of Srirangapatna with Lord Cornwallis in 1792."
                ),
                PyqQuestionItem(
                    id = "pyq_soc23_2", year = 2023, examSession = "March 2023",
                    subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_12", marks = 2,
                    question = "Mention four methods of soil conservation.",
                    answerKey = "Afforestation, contour ploughing, bunding/check dams, terrace farming.",
                    stepByStepSolution = "1. Contour ploughing across slopes.\n2. Building bunds and check dams.\n3. Afforestation and reforestation.\n4. Controlled grazing and terrace cultivation."
                )
            )
        ),

        // -------------------- ENGLISH PYQs (3 Years) --------------------
        PyqPaperMeta(
            id = "pyq_eng_2025",
            year = 2025,
            examSession = "March / April 2025 Annual Exam",
            subjectId = SubjectId.ENGLISH,
            title = "KSEAB SSLC Second Language English — 2025 Annual Paper",
            maxMarks = 80,
            durationMinutes = 180,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2025 English (31-E) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_e25_1", year = 2025, examSession = "March 2025",
                    subjectId = SubjectId.ENGLISH, chapterId = "eng_05", marks = 3,
                    question = "How did Pandit Ravi Shankar and Ustad Allah Rakha fulfil Anant's last wish in 'The Concert'?",
                    answerKey = "Touched by Smita's backstage plea, both legends visited Aunt Sushila's apartment the next morning and played privately for Anant.",
                    stepByStepSolution = "1. After the Shanmukhananda concert, Smita approached Pandit Ravi Shankar and explained Anant's terminal cancer.\n2. The next morning, Pandit Ravi Shankar and Ustad Allah Rakha arrived at Aunt Sushila's humble apartment and played their finest ragas for Anant."
                ),
                PyqQuestionItem(
                    id = "pyq_e25_2", year = 2025, examSession = "March 2025",
                    subjectId = SubjectId.ENGLISH, chapterId = "eng_10", marks = 4,
                    question = "Quote from memory the first eight lines of 'Quality of Mercy'.",
                    answerKey = "The quality of mercy is not strain'd; It droppeth as the gentle rain from heaven...",
                    stepByStepSolution = "Write exact Shakespearean wording, capitalization, and punctuation from 'The quality of mercy is not strain'd' through 'becomes the throned monarch better than his crown'."
                )
            )
        ),
        PyqPaperMeta(
            id = "pyq_eng_2024",
            year = 2024,
            examSession = "March / April 2024 Annual Exam",
            subjectId = SubjectId.ENGLISH,
            title = "KSEAB SSLC Second Language English — 2024 Annual Paper",
            maxMarks = 80,
            durationMinutes = 180,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2024 English (31-E) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_e24_1", year = 2024, examSession = "March 2024",
                    subjectId = SubjectId.ENGLISH, chapterId = "eng_04", marks = 2,
                    question = "Why did Jawaharlal Nehru describe Dr. B.R. Ambedkar as a 'symbol of revolt'?",
                    answerKey = "He fought relentlessly against oppressive caste discrimination and awakened social conscience.",
                    stepByStepSolution = "Dr. Ambedkar championed the rights of depressed classes, challenged centuries-old social inequities, and built constitutional equality for all citizens."
                ),
                PyqQuestionItem(
                    id = "pyq_e24_2", year = 2024, examSession = "March 2024",
                    subjectId = SubjectId.ENGLISH, chapterId = "eng_13", marks = 4,
                    question = "Explain how the Jazz player transforms while playing his alto saxophone in 'Jazz Poem Two'.",
                    answerKey = "He sheds his weary, impoverished appearance and soars like a free bird preaching the Black Gospel of Jazz.",
                    stepByStepSolution = "1. Initially appears wrinkled, poor, and downcast in worn clothes.\n2. Lifting his saxophone, he becomes a soaring bird flying higher and higher spreading joy through music."
                )
            )
        ),
        PyqPaperMeta(
            id = "pyq_eng_2023",
            year = 2023,
            examSession = "March / April 2023 Annual Exam",
            subjectId = SubjectId.ENGLISH,
            title = "KSEAB SSLC Second Language English — 2023 Annual Paper",
            maxMarks = 80,
            durationMinutes = 180,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2023 English (31-E) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_e23_1", year = 2023, examSession = "March 2023",
                    subjectId = SubjectId.ENGLISH, chapterId = "eng_21", marks = 1,
                    question = "Change into passive voice: 'Ramesh is painting a picture.'",
                    answerKey = "A picture is being painted by Ramesh.",
                    stepByStepSolution = "Present continuous passive structure: Object + is/are + being + V₃ + by + Subject."
                ),
                PyqQuestionItem(
                    id = "pyq_e23_2", year = 2023, examSession = "March 2023",
                    subjectId = SubjectId.ENGLISH, chapterId = "eng_17", marks = 2,
                    question = "Why did the students march silently in 'Narayanpur Incident'?",
                    answerKey = "To avoid giving British police an excuse to lathi-charge and arrest them before delivering their Quit India notice.",
                    stepByStepSolution = "Mohan explained that police wanted violence so they could beat and jail protesters; marching peacefully let students protest firmly while continuing secret cyclostyling."
                )
            )
        ),

        // -------------------- KANNADA PYQs (3 Years) --------------------
        PyqPaperMeta(
            id = "pyq_kan_2025",
            year = 2025,
            examSession = "March / April 2025 Annual Exam",
            subjectId = SubjectId.KANNADA,
            title = "KSEAB SSLC First Language Kannada — 2025 Annual Paper",
            maxMarks = 100,
            durationMinutes = 195,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2025 Siri Kannada (01-K) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_k25_1", year = 2025, examSession = "March 2025",
                    subjectId = SubjectId.KANNADA, chapterId = "kan_18", marks = 1,
                    question = "ಭಾಮಿನಿ ಷಟ್ಪದಿಯ 1, 2, 4 ಮತ್ತು 5ನೇ ಸಾಲುಗಳಲ್ಲಿ ಎಷ್ಟು ಮಾತ್ರೆಗಳಿರುತ್ತವೆ?",
                    answerKey = "14 ಮಾತ್ರೆಗಳು (3 + 4 + 3 + 4)",
                    stepByStepSolution = "ಭಾಮಿನಿ ಷಟ್ಪದಿಯಲ್ಲಿ 3 ಮತ್ತು 4 ಮಾತ್ರೆಗಳ ಗಣಗಳಿರುತ್ತವೆ; 1, 2, 4, 5ನೇ ಪಾದಗಳಲ್ಲಿ ತಲಾ 14 ಮಾತ್ರೆಗಳು ಮತ್ತು 3, 6ನೇ ಪಾದಗಳಲ್ಲಿ 23 ಮಾತ್ರೆಗಳಿರುತ್ತವೆ."
                ),
                PyqQuestionItem(
                    id = "pyq_k25_2", year = 2025, examSession = "March 2025",
                    subjectId = SubjectId.KANNADA, chapterId = "kan_09", marks = 4,
                    question = "'ಸಂಕಲ್ಪಗೀತೆ' ಪದ್ಯದ ಮೊದಲ ಎರಡು ನುಡಿಗಳನ್ನು ತಪ್ಪಿಲ್ಲದೆ ಕಂಠಪಾಠ ಬರೆಯಿರಿ.",
                    answerKey = "ಸುತ್ತಲೂ ಕವಿಯುವ ಕತ್ತಲೆಯೊಳಗೆ ಪ್ರೀತಿಯ ಹಣತೆಯ ಹಚ್ಚೋಣ...",
                    stepByStepSolution = "ರಾಷ್ಟ್ರಕವಿ ಜಿ.ಎಸ್. ಶಿವರುದ್ರಪ್ಪನವರ 'ಸಂಕಲ್ಪಗೀತೆ' ಪದ್ಯದ ಮೊದಲ ಎರಡು ಪ್ಯಾರಾಗಳನ್ನು ಶುದ್ಧ ಅಕ್ಷರ ಮತ್ತು ವಿರಾಮಚಿಹ್ನೆಗಳೊಂದಿಗೆ ಬರೆಯಿರಿ."
                )
            )
        ),
        PyqPaperMeta(
            id = "pyq_kan_2024",
            year = 2024,
            examSession = "March / April 2024 Annual Exam",
            subjectId = SubjectId.KANNADA,
            title = "KSEAB SSLC First Language Kannada — 2024 Annual Paper",
            maxMarks = 100,
            durationMinutes = 195,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2024 Siri Kannada (01-K) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_k24_1", year = 2024, examSession = "March 2024",
                    subjectId = SubjectId.KANNADA, chapterId = "kan_04", marks = 1,
                    question = "ನಾಲ್ವಡಿ ಕೃಷ್ಣರಾಜ ಒಡೆಯರ್ ಅವರಿಗೆ 'ರಾಜರ್ಷಿ' ಎಂದು ಕರೆದವರು ಯಾರು?",
                    answerKey = "ಮಹಾತ್ಮ ಗಾಂಧೀಜಿ",
                    stepByStepSolution = "ಮೈಸೂರು ರಾಜ್ಯದ ಮಾದರಿ ಪ್ರಜಾಹಿತ ಆಡಳಿತವನ್ನು ಮೆಚ್ಚಿ ಮಹಾತ್ಮ ಗಾಂಧೀಜಿ 'ರಾಜರ್ಷಿ' ಎಂದು ಗೌರವಿಸಿದರು."
                ),
                PyqQuestionItem(
                    id = "pyq_k24_2", year = 2024, examSession = "March 2024",
                    subjectId = SubjectId.KANNADA, chapterId = "kan_12", marks = 3,
                    question = "ಶ್ರೀಕೃಷ್ಣನ ರಾಜ್ಯದ ಆಮಿಷಕ್ಕೆ ಕರ್ಣನು ನೀಡಿದ ಸ್ವಾಮಿನಿಷ್ಠೆಯ ಉತ್ತರವೇನು?",
                    answerKey = "ದುರ್ಯೋಧನನ ಋಣ ತೀರಿಸುವುದೇ ನನ್ನ ಧರ್ಮ; ರಾಜ್ಯದ ಆಸೆ ನನಗಿಲ್ಲ.",
                    stepByStepSolution = "ಕಷ್ಟದಲ್ಲಿ ಗೌರವ ನೀಡಿದ ದುರ್ಯೋಧನನಿಗೆ ದ್ರೋಹ ಬಗೆಯಲಾರೆ; ಕುರುಕ್ಷೇತ್ರದಲ್ಲಿ ನನ್ನ ಶಿರವನ್ನೇ ಅರ್ಪಿಸುವೆ ಎಂದು ಕರ್ಣ ಘೋಷಿಸಿದನು."
                )
            )
        ),
        PyqPaperMeta(
            id = "pyq_kan_2023",
            year = 2023,
            examSession = "March / April 2023 Annual Exam",
            subjectId = SubjectId.KANNADA,
            title = "KSEAB SSLC First Language Kannada — 2023 Annual Paper",
            maxMarks = 100,
            durationMinutes = 195,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2023 Siri Kannada (01-K) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_k23_1", year = 2023, examSession = "March 2023",
                    subjectId = SubjectId.KANNADA, chapterId = "kan_18", marks = 1,
                    question = "'ದೇವಾಲಯ' ಪದವನ್ನು ಬಿಡಿಸಿ ಸಂಧಿ ಹೆಸರಿಸಿ.",
                    answerKey = "ದೇವ + ಆಲಯ = ಸವರ್ಣದೀರ್ಘ ಸಂಧಿ",
                    stepByStepSolution = "ಪೂರ್ವಪದದ ಕೊನೆಯ 'ಅ' ಮತ್ತು ಉತ್ತರಪದದ ಮೊದಲ 'ಆ' ಸೇರಿ 'ಆ' ದೀರ್ಘಸ್ವರವಾಗುವುದರಿಂದ ಸವರ್ಣದೀರ್ಘ ಸಂಧಿ."
                ),
                PyqQuestionItem(
                    id = "pyq_k23_2", year = 2023, examSession = "March 2023",
                    subjectId = SubjectId.KANNADA, chapterId = "kan_01", marks = 2,
                    question = "'ಯುದ್ಧ' ಪಾಠದಲ್ಲಿ ಮುದುಕಿಯು ಶತ್ರು ಸೈನಿಕನಿಗೆ ಆಶ್ರಯ ನೀಡಿದ ಕಾರಣವೇನು?",
                    answerKey = "ಅವನೂ ಒಬ್ಬ ತಾಯಿಯ ಮಗನೇ; ಮಾನವೀಯತೆಯು ಯುದ್ಧದ ದ್ವೇಷಕ್ಕಿಂತ ಶ್ರೇಷ್ಠ.",
                    stepByStepSolution = "ದೇಶ-ಶತ್ರುತ್ವಕ್ಕಿಂತ ಗಾಯಗೊಂಡ ಮನುಷ್ಯನ ಜೀವ ಉಳಿಸುವ ಮಾನವೀಯ ಧರ್ಮವೇ ದೊಡ್ಡದೆಂದು ಮುದುಕಿ ಭಾವಿಸಿದಳು."
                )
            )
        ),

        // -------------------- HINDI PYQs (3 Years) --------------------
        PyqPaperMeta(
            id = "pyq_hin_2025",
            year = 2025,
            examSession = "March / April 2025 Annual Exam",
            subjectId = SubjectId.HINDI,
            title = "KSEAB SSLC Third Language Hindi — 2025 Annual Paper",
            maxMarks = 80,
            durationMinutes = 180,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2025 Hindi Vallari (61-H) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_h25_1", year = 2025, examSession = "March 2025",
                    subjectId = SubjectId.HINDI, chapterId = "hin_15", marks = 3,
                    question = "कर्नाटक के किन्हीं तीन प्रमुख ऐतिहासिक और प्राकृतिक स्थलों का वर्णन कीजिए।",
                    answerKey = "जोग जलप्रपात, हम्पी/बेलूर-हलेबीडु और बीजापुर का गोलगुंबज।",
                    stepByStepSolution = "1. शरावती नदी पर स्थित विश्वप्रसिद्ध जोग जलप्रपात।\n2. विजयनगर साम्राज्य की राजधानी हम्पी के स्थापत्य अवशेष।\n3. बीजापुर (विजयपुरा) का प्रसिद्ध गोलगुंबज।"
                ),
                PyqQuestionItem(
                    id = "pyq_h25_2", year = 2025, examSession = "March 2025",
                    subjectId = SubjectId.HINDI, chapterId = "hin_17", marks = 2,
                    question = "कवि सोहनलाल द्विवेदी के अनुसार असफल होने पर हमें क्या करना चाहिए?",
                    answerKey = "असफलता को चुनौती मानकर अपनी कमी सुधारनी चाहिए और संघर्ष जारी रखना चाहिए।",
                    stepByStepSolution = "निराश होने के बजाय असफलता के कारण खोजकर पुनः पूर्ण उत्साह से प्रयास करने वालों की कभी हार नहीं होती।"
                )
            )
        ),
        PyqPaperMeta(
            id = "pyq_hin_2024",
            year = 2024,
            examSession = "March / April 2024 Annual Exam",
            subjectId = SubjectId.HINDI,
            title = "KSEAB SSLC Third Language Hindi — 2024 Annual Paper",
            maxMarks = 80,
            durationMinutes = 180,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2024 Hindi Vallari (61-H) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_h24_1", year = 2024, examSession = "March 2024",
                    subjectId = SubjectId.HINDI, chapterId = "hin_02", marks = 1,
                    question = "'कश्मीरी सेब' कहानी के लेखक कौन हैं?",
                    answerKey = "मुंशी प्रेमचंद",
                    stepByStepSolution = "प्रेमचंद ने इस कहानी में ग्राहकों को खरीदारी के समय जागरूक रहने की शिक्षा दी है।"
                ),
                PyqQuestionItem(
                    id = "pyq_h24_2", year = 2024, examSession = "March 2024",
                    subjectId = SubjectId.HINDI, chapterId = "hin_05", marks = 3,
                    question = "डॉ. ए.पी.जे. अब्दुल कलाम ने बचपन में अपनी पहली कमाई कैसे की?",
                    answerKey = "चचेरे भाई शम्सुद्दीन के साथ चलती ट्रेन से फेंके अखबार के बंडल वितरित कर।",
                    stepByStepSolution = "द्वितीय विश्वयुद्ध के दौरान रामेश्वरम स्टेशन पर ट्रेन का रुकना बंद होने पर कलाम चलती गाड़ी से फेंके अखबार पकड़कर बाँटते थे और पहली कमाई अर्जित की।"
                )
            )
        ),
        PyqPaperMeta(
            id = "pyq_hin_2023",
            year = 2023,
            examSession = "March / April 2023 Annual Exam",
            subjectId = SubjectId.HINDI,
            title = "KSEAB SSLC Third Language Hindi — 2023 Annual Paper",
            maxMarks = 80,
            durationMinutes = 180,
            officialPortalUrl = ExternalIntents.KSEAB_OFFICIAL_URL,
            sourceAttribution = "KSEAB SSLC 2023 Hindi Vallari (61-H) Reference • Official PDF on kseab.karnataka.gov.in",
            items = listOf(
                PyqQuestionItem(
                    id = "pyq_h23_1", year = 2023, examSession = "March 2023",
                    subjectId = SubjectId.HINDI, chapterId = "hin_07", marks = 2,
                    question = "तुलसीदास जी के अनुसार मुखिया के क्या गुण होने चाहिए?",
                    answerKey = "मुखिया को मुख के समान विवेकशील और सबका समान पोषण करने वाला होना चाहिए।",
                    stepByStepSolution = "जिस प्रकार मुख भोजन ग्रहण कर शरीर के सभी अंगों का समान पालन-पोषण करता है, उसी प्रकार मुखिया को बिना भेदभाव सबकी भलाई करनी चाहिए।"
                ),
                PyqQuestionItem(
                    id = "pyq_h23_2", year = 2023, examSession = "March 2023",
                    subjectId = SubjectId.HINDI, chapterId = "hin_21", marks = 2,
                    question = "संधि-विच्छेद कर संधि का नाम लिखिए: हिमालय, स्वागत।",
                    answerKey = "हिम + आलय (दीर्घ संधि), सु + आगत (यण संधि)",
                    stepByStepSolution = "हिम + आलय = अ + आ → आ (दीर्घ स्वर संधि); सु + आगत = उ + आ → वा (यण स्वर संधि)।"
                )
            )
        )
    )

    // Helper slices so each of the 24 model papers has curated, balanced objective questions for its subject
    private fun subjectMcqSlice(subjectId: SubjectId, startOffset: Int, count: Int): List<String> {
        val pool = McqBankData.allMcqs.filter { it.subjectId == subjectId }.map { it.id }
        if (pool.isEmpty()) return emptyList()
        val takeCount = count.coerceAtMost(pool.size)
        return List(takeCount) { i -> pool[(startOffset + i) % pool.size] }.distinct()
    }

    /**
     * 24 Individual Karnataka SSLC 2026–27 Model Question Papers (4 Sets × 6 Subjects).
     * Opening any paper requests exactly ONE Unity interstitial ad before opening the paper.
     */
    val modelExamPapers: List<ModelExamPaper> = listOf(
        // ==================== MATHEMATICS: 4 MODEL PAPERS (1–4) ====================
        ModelExamPaper(
            id = "model_math_01", subjectId = SubjectId.MATHEMATICS, setNumber = 1,
            title = "Mathematics Model Paper — Set 1 (KSEAB 2026–27)",
            blueprintSummary = "Paper 1 of 24 • Real Numbers, Algebra & Geometry Focus • 12 Timed MCQs + 3 Board Rubric Proofs",
            durationMinutes = 25,
            objectiveMcqIds = subjectMcqSlice(SubjectId.MATHEMATICS, 0, 12),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(3, "3-Mark Proof", "Prove that √3 is an irrational number.", "Assume √3 = a/b (coprime); derive 3 divides both a and b; state contradiction."),
                DescriptiveModelItem(4, "4-Mark Theorem", "State and prove Basic Proportionality Theorem (Thales Theorem).", "Write Given, To Prove, Construction of altitudes, area ratio equivalence, and final conclusion."),
                DescriptiveModelItem(4, "4-Mark Graph", "Solve graphically: x + y = 5 and 2x − y = 4.", "Tabulate 3 points per line, mark scale on both axes, identify intersection (3, 2).")
            )
        ),
        ModelExamPaper(
            id = "model_math_02", subjectId = SubjectId.MATHEMATICS, setNumber = 2,
            title = "Mathematics Model Paper — Set 2 (KSEAB 2026–27)",
            blueprintSummary = "Paper 2 of 24 • AP, Quadratic Equations & Circles Focus • 12 Timed MCQs + Board Rubric",
            durationMinutes = 25,
            objectiveMcqIds = subjectMcqSlice(SubjectId.MATHEMATICS, 6, 12),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(3, "3-Mark Theorem", "Prove that lengths of tangents drawn from an external point to a circle are equal.", "Join OP, OA, OB; apply RHS congruence to ΔOAP ≅ ΔOBP ⇒ PA = PB."),
                DescriptiveModelItem(3, "3-Mark AP", "Find the sum of the first 22 terms of the AP: 8, 3, −2, ...", "a = 8, d = −5, n = 22 ⇒ S₂₂ = 11[16 + 21(−5)] = −979."),
                DescriptiveModelItem(4, "4-Mark Quadratic", "Find two consecutive positive integers whose sum of squares is 365.", "x² + (x+1)² = 365 ⇒ x² + x − 182 = 0 ⇒ integers 13 and 14.")
            )
        ),
        ModelExamPaper(
            id = "model_math_03", subjectId = SubjectId.MATHEMATICS, setNumber = 3,
            title = "Mathematics Model Paper — Set 3 (KSEAB 2026–27)",
            blueprintSummary = "Paper 3 of 24 • Trigonometry, Mensuration & Coordinate Focus • 12 Timed MCQs + Board Rubric",
            durationMinutes = 25,
            objectiveMcqIds = subjectMcqSlice(SubjectId.MATHEMATICS, 12, 12),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(3, "3-Mark Trigonometry", "Prove that (1 + tan²A) / (1 + cot²A) = tan²A.", "Convert to sec²A / cosec²A = sin²A / cos²A = tan²A."),
                DescriptiveModelItem(4, "4-Mark Heights & Distances", "From a 7 m building top, elevation to cable tower top is 60° and depression to foot is 45°. Find tower height.", "d = 7 m; upper height = 7√3 m; total height = 7(√3 + 1) m."),
                DescriptiveModelItem(4, "4-Mark Mensuration", "Find TSA of a toy shaped like a cone (r = 3.5 cm) over a hemisphere of same radius (total height 15.5 cm).", "h(cone) = 12 cm, l = 12.5 cm; TSA = πr(l + 2r) = 214.5 cm².")
            )
        ),
        ModelExamPaper(
            id = "model_math_04", subjectId = SubjectId.MATHEMATICS, setNumber = 4,
            title = "Mathematics Model Paper — Set 4 (Full Syllabus Grand Mock)",
            blueprintSummary = "Paper 4 of 24 • Complete 14-Chapter Grand Mock • 12 Timed MCQs + Statistics & Probability Rubric",
            durationMinutes = 30,
            objectiveMcqIds = subjectMcqSlice(SubjectId.MATHEMATICS, 3, 12),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(3, "3-Mark Statistics", "Compute Grouped Mode for modal class 30–40 (f₁=12, f₀=8, f₂=6, h=10).", "Mode = 30 + [(12−8)/(24−8−6)]×10 = 34."),
                DescriptiveModelItem(3, "3-Mark Section Formula", "Find coordinates dividing (−1, 7) and (4, −3) internally in ratio 2 : 3.", "x = 1, y = 3 ⇒ point is (1, 3)."),
                DescriptiveModelItem(2, "2-Mark Probability", "A box has 90 discs numbered 1–90. Find P(perfect square).", "9 squares {1..81} ⇒ P = 9/90 = 1/10.")
            )
        ),

        // ==================== SCIENCE: 4 MODEL PAPERS (5–8) ====================
        ModelExamPaper(
            id = "model_sci_01", subjectId = SubjectId.SCIENCE, setNumber = 1,
            title = "Science Model Paper — Set 1 (Physics, Chem & Bio)",
            blueprintSummary = "Paper 5 of 24 • KSEAB 83-E Blueprint • 12 Timed MCQs + Circuits & Double Circulation Rubric",
            durationMinutes = 25,
            objectiveMcqIds = subjectMcqSlice(SubjectId.SCIENCE, 0, 12),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(3, "Physics Numerical", "Three resistors 2 Ω, 3 Ω, 6 Ω in parallel across 12 V. Find total resistance and current.", "1/Rₚ = 1/2 + 1/3 + 1/6 = 1 ⇒ Rₚ = 1 Ω; I = 12 A."),
                DescriptiveModelItem(4, "Biology Process", "Explain double circulation in humans with neat chamber pathway.", "Right Atrium → Right Ventricle → Lungs → Left Atrium → Left Ventricle → Body.")
            )
        ),
        ModelExamPaper(
            id = "model_sci_02", subjectId = SubjectId.SCIENCE, setNumber = 2,
            title = "Science Model Paper — Set 2 (Chemistry & Optics Focus)",
            blueprintSummary = "Paper 6 of 24 • Reactions, Salts, Metals & Lenses • 12 Timed MCQs + Ray Diagram Rubric",
            durationMinutes = 25,
            objectiveMcqIds = subjectMcqSlice(SubjectId.SCIENCE, 5, 12),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(3, "Chemistry", "Explain the cleansing action of soap with micelles.", "Hydrophobic tail traps oil; hydrophilic head faces water; spherical micelles lift grease away."),
                DescriptiveModelItem(3, "Optics", "Draw ray diagram for concave mirror when object is between C and F.", "Real, inverted, magnified image forms beyond C.")
            )
        ),
        ModelExamPaper(
            id = "model_sci_03", subjectId = SubjectId.SCIENCE, setNumber = 3,
            title = "Science Model Paper — Set 3 (Biology & Heredity Focus)",
            blueprintSummary = "Paper 7 of 24 • Brain, Reproduction, Heredity & Ecology • 12 Timed MCQs + Punnett Rubric",
            durationMinutes = 25,
            objectiveMcqIds = subjectMcqSlice(SubjectId.SCIENCE, 10, 12),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(3, "Heredity", "Explain sex determination in human beings with chromosomal flow chart.", "Mother XX (only X), Father XY (X or Y) ⇒ 50% XX girl, 50% XY boy."),
                DescriptiveModelItem(3, "Control & Coordination", "Explain how adrenaline prepares the body in emergencies.", "Raises heartbeat, diverts blood to skeletal muscles, speeds up breathing.")
            )
        ),
        ModelExamPaper(
            id = "model_sci_04", subjectId = SubjectId.SCIENCE, setNumber = 4,
            title = "Science Model Paper — Set 4 (Full 13-Chapter Grand Mock)",
            blueprintSummary = "Paper 8 of 24 • Full Rationalized Science Mock • 12 Timed MCQs + Eye Defects & Domestic Safety",
            durationMinutes = 30,
            objectiveMcqIds = subjectMcqSlice(SubjectId.SCIENCE, 15, 12),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(3, "Human Eye", "State causes and correction of Myopia with ray sketch.", "Excessive lens curvature / elongated eyeball; image before retina; corrected by concave lens."),
                DescriptiveModelItem(2, "Domestic Electricity", "Explain the safety role of Earth wire and Electric Fuse.", "Earth wire prevents metallic casing shock; Fuse melts in series during overload/short-circuit.")
            )
        ),

        // ==================== SOCIAL SCIENCE: 4 MODEL PAPERS (9–12) ====================
        ModelExamPaper(
            id = "model_soc_01", subjectId = SubjectId.SOCIAL_SCIENCE, setNumber = 1,
            title = "Social Science Model Paper — Set 1 (Part 1 Core)",
            blueprintSummary = "Paper 9 of 24 • History, Polity, Sociology & Geography • 10 Timed MCQs + Map Checklist",
            durationMinutes = 20,
            objectiveMcqIds = subjectMcqSlice(SubjectId.SOCIAL_SCIENCE, 0, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(4, "History 4-Mark", "Explain the achievements of Krishnaraja Wodeyar IV and Mysore Model State.", "Free primary schooling, University of Mysore (1916), KRS Dam, Bhadravati steel works, Miller Committee."),
                DescriptiveModelItem(4, "India Map Work", "Locate 82½°E, Tropic of Cancer, Bhakra Nangal, and New Mangalore Port.", "Verify exact latitude/longitude lines, Sutlej border, and Karnataka West Coast.")
            )
        ),
        ModelExamPaper(
            id = "model_soc_02", subjectId = SubjectId.SOCIAL_SCIENCE, setNumber = 2,
            title = "Social Science Model Paper — Set 2 (Freedom & World Affairs)",
            blueprintSummary = "Paper 10 of 24 • 1857, Freedom Struggle, UN & Foreign Policy • 10 Timed MCQs + Essay Rubric",
            durationMinutes = 20,
            objectiveMcqIds = subjectMcqSlice(SubjectId.SOCIAL_SCIENCE, 5, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(4, "History 4-Mark", "Explain causes for the failure of the First War of Indian Independence (1857).", "Lack of unified leadership, limited spread, outdated weapons, princely non-cooperation."),
                DescriptiveModelItem(3, "Political Science", "State the five principles of Panchsheel and six principal UN organs.", "Mutual respect, non-aggression, non-interference, equality, coexistence; GA, SC, ECOSOC, Trusteeship, ICJ, Secretariat.")
            )
        ),
        ModelExamPaper(
            id = "model_soc_03", subjectId = SubjectId.SOCIAL_SCIENCE, setNumber = 3,
            title = "Social Science Model Paper — Set 3 (Geography & Disasters)",
            blueprintSummary = "Paper 11 of 24 • Soils, Forests, Agriculture, Industries & Disasters • 10 Timed MCQs + Rubric",
            durationMinutes = 20,
            objectiveMcqIds = subjectMcqSlice(SubjectId.SOCIAL_SCIENCE, 10, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(3, "Geography", "Differentiate between Kharif and Rabi crops and explain why Bengaluru is Silicon Valley.", "Kharif Jun–Oct (paddy/cotton) vs Rabi Oct–Mar (wheat/gram); Bengaluru has IT talent, IISc/ISRO, climate."),
                DescriptiveModelItem(3, "Disasters", "State causes and precautions for Western Ghats landslides.", "Heavy rain + deforestation/slope cutting; prevent with afforestation, retaining walls, drainage.")
            )
        ),
        ModelExamPaper(
            id = "model_soc_04", subjectId = SubjectId.SOCIAL_SCIENCE, setNumber = 4,
            title = "Social Science Model Paper — Set 4 (Economics & Business)",
            blueprintSummary = "Paper 12 of 24 • Full 33-Chapter Grand Mock • Banking, Budget, Panchayat Raj & Consumer Rights",
            durationMinutes = 25,
            objectiveMcqIds = subjectMcqSlice(SubjectId.SOCIAL_SCIENCE, 15, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(3, "Economics", "Distinguish Direct Taxes vs Indirect Taxes and explain Fiscal Deficit.", "Income/Corporate tax (direct) vs GST/Customs (indirect); Fiscal deficit measures borrowing need."),
                DescriptiveModelItem(3, "Business Studies", "Explain the three-tier Consumer Disputes Redressal Commissions.", "District (≤₹1 Cr), State (₹1–10 Cr), National (>₹10 Cr) under Consumer Protection Act 2019.")
            )
        ),

        // ==================== ENGLISH: 4 MODEL PAPERS (13–16) ====================
        ModelExamPaper(
            id = "model_eng_01", subjectId = SubjectId.ENGLISH, setNumber = 1,
            title = "English Model Paper — Set 1 (Units 1–4 + Grammar)",
            blueprintSummary = "Paper 13 of 24 • KSEAB 31-E Pattern • 10 Timed MCQs + Quality of Mercy & Letter Rubric",
            durationMinutes = 20,
            objectiveMcqIds = subjectMcqSlice(SubjectId.ENGLISH, 0, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(4, "Quote from Memory", "Write 8 lines of 'Quality of Mercy' without spelling or punctuation errors.", "Verify 'strain'd', 'droppeth', 'twice blest', 'throned monarch'."),
                DescriptiveModelItem(5, "Official Letter", "Write a formal letter to the Municipal Commissioner requesting clean drinking water.", "From, Date, To, Salutation, Subject, concise 2-paragraph body, Yours faithfully.")
            )
        ),
        ModelExamPaper(
            id = "model_eng_02", subjectId = SubjectId.ENGLISH, setNumber = 2,
            title = "English Model Paper — Set 2 (Units 5–8 + Poetry)",
            blueprintSummary = "Paper 14 of 24 • The Concert, Discovery, Colours of Silence & Poems • 10 Timed MCQs + Rubric",
            durationMinutes = 20,
            objectiveMcqIds = subjectMcqSlice(SubjectId.ENGLISH, 5, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(4, "Poem Summary", "Summarize 'Grandma Climbs a Tree' or 'Jazz Poem Two' in your own words.", "Highlight Grandma's 62-year tree passion & treetop house OR Jazz player's musical bird transformation."),
                DescriptiveModelItem(3, "Reference to Context", "Explain: 'We mustn't miss the chance.' (The Concert)", "Speaker: Anant; Listener: Mother/Smita; Context: Reading Pandit Ravi Shankar's concert news despite cancer.")
            )
        ),
        ModelExamPaper(
            id = "model_eng_03", subjectId = SubjectId.ENGLISH, setNumber = 3,
            title = "English Model Paper — Set 3 (Supplementary & Blind Boy)",
            blueprintSummary = "Paper 15 of 24 • Supplementary 1–4 + Memorisation & Essay • 10 Timed MCQs + Rubric",
            durationMinutes = 20,
            objectiveMcqIds = subjectMcqSlice(SubjectId.ENGLISH, 10, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(4, "Quote from Memory", "Write any 2 stanzas of 'The Blind Boy' by Colley Cibber from memory.", "Check exact ABAB rhyme, capitalization, and exclamation marks."),
                DescriptiveModelItem(4, "Supplementary 2×2", "Answer: (a) How did Sub-Inspector Patil help Mohan's family? (b) How did Dicky Dolma prepare for Everest?", "Warned & removed cyclostyling machine before raid; Manali Mountaineering 'A' grade + 4 hr daily practice.")
            )
        ),
        ModelExamPaper(
            id = "model_eng_04", subjectId = SubjectId.ENGLISH, setNumber = 4,
            title = "English Model Paper — Set 4 (Full 31-E Grand Mock)",
            blueprintSummary = "Paper 16 of 24 • Complete Prose, Poetry, Supplementary & Grammar Mock • 10 Timed MCQs + Rubric",
            durationMinutes = 25,
            objectiveMcqIds = subjectMcqSlice(SubjectId.ENGLISH, 14, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(4, "Profile & Story Writing", "Develop a coherent story from outlines and write a short biographical profile.", "Use past tense consistently for stories; clear title and moral at end."),
                DescriptiveModelItem(4, "Essay (150 words)", "Write an essay on 'Environmental Conservation' or 'Mobile Phones — Boon or Bane'.", "Structure: Introduction → 2 Body paragraphs → Balanced Conclusion.")
            )
        ),

        // ==================== KANNADA: 4 MODEL PAPERS (17–20) ====================
        ModelExamPaper(
            id = "model_kan_01", subjectId = SubjectId.KANNADA, setNumber = 1,
            title = "Kannada Model Paper — Set 1 (ಸಿರಿ ಕನ್ನಡ 01-K)",
            blueprintSummary = "Paper 17 of 24 • ಗದ್ಯ 1–4, ಪದ್ಯ 1–4 & ಸಂಧಿ • 10 Timed MCQs + ಕಂಠಪಾಠ & ಗಾದೆ Rubric",
            durationMinutes = 20,
            objectiveMcqIds = subjectMcqSlice(SubjectId.KANNADA, 0, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(4, "ಕಂಠಪಾಠ ಪದ್ಯ", "'ಸಂಕಲ್ಪಗೀತೆ' ಪದ್ಯದ ಮೊದಲ 8 ಸಾಲುಗಳನ್ನು ತಪ್ಪಿಲ್ಲದೆ ಬರೆಯಿರಿ.", "ಸ್ಪಷ್ಟ ಅಕ್ಷರ, ಪದವಿಭಾಗ ಮತ್ತು ವಿರಾಮಚಿಹ್ನೆ ಪರಿಶೀಲಿಸಿ."),
                DescriptiveModelItem(4, "ಗಾದೆ ವಿಸ್ತರಣೆ", "'ಕೈ ಕೆಸರಾದರೆ ಬಾಯಿ ಮೊಸರು' ಗಾದೆಯನ್ನು ವಿಸ್ತರಿಸಿ ಬರೆಯಿರಿ.", "ಪೀಠಿಕೆ, ಶ್ರಮದ ಮಹತ್ವ, ರೈತನ ಉದಾಹರಣೆ ಮತ್ತು ಉಪಸಂಹಾರ.")
            )
        ),
        ModelExamPaper(
            id = "model_kan_02", subjectId = SubjectId.KANNADA, setNumber = 2,
            title = "Kannada Model Paper — Set 2 (ಹಳಗನ್ನಡ & ಛಂದಸ್ಸು)",
            blueprintSummary = "Paper 18 of 24 • ವೃಕ್ಷಸಾಕ್ಷಿ, ವಡ್ಡಾರಾಧನೆ, ರನ್ನ, ಪಂಪ & ಷಟ್ಪದಿ • 10 Timed MCQs + ಪ್ರಸ್ತಾರ Rubric",
            durationMinutes = 20,
            objectiveMcqIds = subjectMcqSlice(SubjectId.KANNADA, 5, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(4, "ಕಂಠಪಾಠ (ಹಳಗನ್ನಡ)", "'ಛಲಮನೆ ಮೆಱೆವೆಂ' ಅಥವಾ 'ಕೌರವೇಂದ್ರನ ಕೊಂದೆ ನೀನು' ಪದ್ಯ ಕಂಠಪಾಠ ಬರೆಯಿರಿ.", "ಹಳಗನ್ನಡ ರಳ-ಕುಳ ಅಕ್ಷರ ಶುದ್ಧಿ ಕಾಪಾಡಿ."),
                DescriptiveModelItem(3, "ಕವಿ ಪರಿಚಯ", "ಆದಿಕವಿ ಪಂಪ ಅಥವಾ ಕವಿಚಕ್ರವರ್ತಿ ರನ್ನನ ಪರಿಚಯ ಬರೆಯಿರಿ.", "ಕಾಲ, ಸ್ಥಳ, ಆಶ್ರಯದಾತ, ಕೃತಿಗಳು ಮತ್ತು ಬಿರುದುಗಳನ್ನು ಕ್ರಮವಾಗಿ ಬರೆಯಿರಿ.")
            )
        ),
        ModelExamPaper(
            id = "model_kan_03", subjectId = SubjectId.KANNADA, setNumber = 3,
            title = "Kannada Model Paper — Set 3 (ಪಠ್ಯಪೂರಕ & ವ್ಯಾಕರಣ)",
            blueprintSummary = "Paper 19 of 24 • ಭಗತ್‌ಸಿಂಗ್, ವಚನಗಳು, ಸಮಾಸ & ಅಲಂಕಾರ • 10 Timed MCQs + ಪತ್ರಲೇಖನ Rubric",
            durationMinutes = 20,
            objectiveMcqIds = subjectMcqSlice(SubjectId.KANNADA, 10, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(5, "ವ್ಯಾವಹಾರಿಕ ಪತ್ರ", "ನಿಮ್ಮ ಬಡಾವಣೆಗೆ ಶುದ್ಧ ಕುಡಿಯುವ ನೀರಿನ ವ್ಯವಸ್ಥೆ ಕೋರಿ ನಗರಸಭೆಗೆ ಪತ್ರ ಬರೆಯಿರಿ.", "ಇಂದ, ಗೆ, ಮಾನ್ಯರೇ, ವಿಷಯ, ಒಡಲು, ವಂದನೆಗಳು, ಇಂತಿ ತಮ್ಮ ವಿಶ್ವಾಸಿ."),
                DescriptiveModelItem(3, "ಅಲಂಕಾರ ಸಮನ್ವಯ", "ಉಪಮಾ ಮತ್ತು ರೂಪಕ ಅಲಂಕಾರಗಳನ್ನು ಉದಾಹರಣೆ ಸಹಿತ ಸಮನ್ವಯಗೊಳಿಸಿ.", "ಉಪಮೇಯ, ಉಪಮಾನ, ಉಪಮಾವಾಚಕ ಮತ್ತು ಸಮಾನಧರ್ಮ ಗುರುತಿಸಿ.")
            )
        ),
        ModelExamPaper(
            id = "model_kan_04", subjectId = SubjectId.KANNADA, setNumber = 4,
            title = "Kannada Model Paper — Set 4 (ಸಂಪೂರ್ಣ 100 ಅಂಕದ Grand Mock)",
            blueprintSummary = "Paper 20 of 24 • Complete 18-Chapter Siri Kannada Mock • 10 Timed MCQs + ಪ್ರಬಂಧ Rubric",
            durationMinutes = 25,
            objectiveMcqIds = subjectMcqSlice(SubjectId.KANNADA, 14, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(5, "ಪ್ರಬಂಧ ರಚನೆ", "'ಪರಿಸರ ಸಂರಕ್ಷಣೆ' ಅಥವಾ 'ಸ್ವಚ್ಛ ಭಾರತ ಅಭಿಯಾನ' ಕುರಿತು ಪ್ರಬಂಧ ಬರೆಯಿರಿ.", "ಪೀಠಿಕೆ, ವಿಷಯ ವಿವರಣೆ (3 ಉಪಶೀರ್ಷಿಕೆ), ಉಪಸಂಹಾರ."),
                DescriptiveModelItem(4, "ಸಂದರ್ಭ ಸಹಿತ ಸ್ವಾರಸ್ಯ", "ಭಾಗ್ಯಶಿಲ್ಪಿಗಳು ಮತ್ತು ಎದೆಗೆ ಬಿದ್ದ ಅಕ್ಷರ ಪಾಠಗಳ ಪ್ರಮುಖ ವಾಕ್ಯಗಳ ಸಂದರ್ಭ ವಿವರಿಸಿ.", "ಆಯ್ಕೆ (ಪಾಠ/ಲೇಖಕ), ಸಂದರ್ಭ ಮತ್ತು ಸ್ವಾರಸ್ಯ 3 ಹಂತಗಳಲ್ಲಿ ಬರೆಯಿರಿ.")
            )
        ),

        // ==================== HINDI: 4 MODEL PAPERS (21–24) ====================
        ModelExamPaper(
            id = "model_hin_01", subjectId = SubjectId.HINDI, setNumber = 1,
            title = "Hindi Model Paper — Set 1 (वल्लरी 61-H)",
            blueprintSummary = "Paper 21 of 24 • पाठ 1–7, तुलसी दोहे व व्याकरण • 10 Timed MCQs + पत्र Rubric",
            durationMinutes = 20,
            objectiveMcqIds = subjectMcqSlice(SubjectId.HINDI, 0, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(4, "कंठस्थ दोहे", "तुलसीदास के किन्हीं दो दोहों को शुद्ध रूप से लिखिए।", "'मुखिया मुख सो चाहिए...' और 'दया धर्म का मूल है...' शुद्ध वर्तनी सहित।"),
                DescriptiveModelItem(4, "प्रार्थना-पत्र", "तीन दिन के अवकाश के लिए प्रधानाध्यापक को प्रार्थना-पत्र लिखिए।", "सेवा में, विषय, महोदय, कारण व आपका आज्ञाकारी छात्र।")
            )
        ),
        ModelExamPaper(
            id = "model_hin_02", subjectId = SubjectId.HINDI, setNumber = 2,
            title = "Hindi Model Paper — Set 2 (इंटरनेट, व्यंग्य व विज्ञान कथा)",
            blueprintSummary = "Paper 22 of 24 • पाठ 8–13 (इंटरनेट, परसाई, बछेंद्री पाल) • 10 Timed MCQs + निबंध Rubric",
            durationMinutes = 20,
            objectiveMcqIds = subjectMcqSlice(SubjectId.HINDI, 5, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(4, "निबंध लेखन", "'इंटरनेट क्रांति' या 'स्वच्छ भारत अभियान' पर 15 पंक्तियों का निबंध लिखिए।", "प्रस्तावना, लाभ, सावधानियाँ और उपसंहार।"),
                DescriptiveModelItem(3, "दीर्घ उत्तर", "बछेंद्री पाल के एवरेस्ट अभियान और साहस का वर्णन कीजिए।", "23 मई 1984, हिमस्खलन से बचाव, तिरंगा फहराना।")
            )
        ),
        ModelExamPaper(
            id = "model_hin_03", subjectId = SubjectId.HINDI, setNumber = 3,
            title = "Hindi Model Paper — Set 3 (सूर-श्याम, कर्नाटक व पूरक वाचन)",
            blueprintSummary = "Paper 23 of 24 • पाठ 14–20 (सूरदास, कर्नाटक संपदा, शनि ग्रह) • 10 Timed MCQs + अनुवाद Rubric",
            durationMinutes = 20,
            objectiveMcqIds = subjectMcqSlice(SubjectId.HINDI, 10, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(4, "अनुवाद (कन्नड़/अंग्रेज़ी → हिन्दी)", "चार सरल वाक्यों का शुद्ध हिन्दी अनुवाद कीजिए।", "कर्ता, क्रिया और काल का शुद्ध लिंग-वचन मेल जाँचें।"),
                DescriptiveModelItem(3, "भावार्थ", "'कोशिश करनेवालों की कभी हार नहीं होती' कविता का संदेश लिखिए।", "नन्ही चींटी और गोताखोर के उदाहरण सहित।")
            )
        ),
        ModelExamPaper(
            id = "model_hin_04", subjectId = SubjectId.HINDI, setNumber = 4,
            title = "Hindi Model Paper — Set 4 (संपूर्ण 61-H Grand Mock)",
            blueprintSummary = "Paper 24 of 24 • Complete 21-Chapter Vallari Grand Mock • 10 Timed MCQs + अपठित गद्यांश Rubric",
            durationMinutes = 25,
            objectiveMcqIds = subjectMcqSlice(SubjectId.HINDI, 14, 10),
            marksPerMcq = 2,
            descriptiveReviewItems = listOf(
                DescriptiveModelItem(4, "अपठित गद्यांश", "दिए गए अपठित गद्यांश को पढ़कर 4 प्रश्नों के उत्तर व उचित शीर्षक लिखिए।", "उत्तर गद्यांश के तथ्य पर आधारित और संक्षिप्त हों।"),
                DescriptiveModelItem(4, "व्याकरण अभ्यास", "विलोम, प्रेरणार्थक क्रिया, संधि-विच्छेद और समास के 8 प्रश्न हल कीजिए।", "हिम+आलय (दीर्घ), सु+आगत (यण), माता-पिता (द्वंद्व)।")
            )
        )
    )

    val diagramGuides: List<DiagramStudyGuide> = listOf(
        DiagramStudyGuide(
            id = "diag_ohms",
            subjectId = SubjectId.SCIENCE,
            title = "Ohm's Law Verification Circuit",
            summary = "Series ammeter (A) measures current I while parallel voltmeter (V) measures potential difference across nichrome resistor R.",
            labels = listOf("Battery (+ / −)", "Plug Key (K)", "Rheostat (Rh)", "Ammeter (A) in series", "Voltmeter (V) in parallel", "Nichrome Wire (R)"),
            diagramType = DiagramType.OHMS_LAW_CIRCUIT
        ),
        DiagramStudyGuide(
            id = "diag_mirror",
            subjectId = SubjectId.SCIENCE,
            title = "Concave Mirror Ray Diagram (Object beyond C)",
            summary = "Parallel ray passes through Focus F; ray through C retraces path. Forms a real, inverted, diminished image between C and F.",
            labels = listOf("Principal Axis", "Pole (P)", "Focus (F)", "Centre of Curvature (C)", "Object (AB)", "Image (A'B')"),
            diagramType = DiagramType.CONCAVE_MIRROR_RAY
        ),
        DiagramStudyGuide(
            id = "diag_trig",
            subjectId = SubjectId.MATHEMATICS,
            title = "Right Triangle Trigonometric Ratios",
            summary = "With acute angle θ at base: sin θ = Opposite / Hypotenuse, cos θ = Adjacent / Hypotenuse, tan θ = Opposite / Adjacent.",
            labels = listOf("Right Angle (90°)", "Acute Angle θ", "Opposite Side", "Adjacent Side", "Hypotenuse (longest side)"),
            diagramType = DiagramType.TRIG_RIGHT_TRIANGLE
        ),
        DiagramStudyGuide(
            id = "diag_tangent",
            subjectId = SubjectId.MATHEMATICS,
            title = "Equal Tangents from an External Point",
            summary = "Tangents PQ and PR from external point P satisfy PQ = PR, OQ ⊥ PQ, OR ⊥ PR, and ∠QPR + ∠QOR = 180°.",
            labels = listOf("Centre O", "External Point P", "Points of Contact Q & R", "Radii OQ = OR", "90° Right Angles"),
            diagramType = DiagramType.CIRCLE_TANGENT_THEOREM
        ),
        DiagramStudyGuide(
            id = "diag_heart",
            subjectId = SubjectId.SCIENCE,
            title = "Schematic Double Circulation in Humans",
            summary = "Right side pumps deoxygenated blood to lungs; left side pumps oxygenated blood to the entire body through the aorta.",
            labels = listOf("Lungs (Gas Exchange)", "Right Atrium & Ventricle", "Left Atrium & Ventricle", "Body Organs (Capillaries)"),
            diagramType = DiagramType.HUMAN_HEART_FLOW
        ),
        DiagramStudyGuide(
            id = "diag_ph",
            subjectId = SubjectId.SCIENCE,
            title = "pH Scale & Everyday Substances",
            summary = "pH < 7 is acidic (higher H⁺), pH = 7 is neutral (pure water), pH > 7 is basic/alkaline (higher OH⁻).",
            labels = listOf("0–2 Strong Acid (HCl/Gastric)", "4–6 Weak Acid (Lemon/Coffee)", "7 Neutral (Pure Water)", "8–10 Weak Base (Baking Soda)", "12–14 Strong Base (NaOH)"),
            diagramType = DiagramType.PH_SCALE_BAR
        )
    )

    val bonusExamStrategyTips: List<Pair<String, String>> = listOf(
        "15-Minute Question Paper Reading Window" to "Use the KSEAB 15-minute cool-off time to mark internal-choice questions you know 100%, check graph/map questions, and plan your theorem proofs first.",
        "Step Marking in Mathematics" to "Even if an arithmetic slip happens late in a 3- or 4-mark problem, KSEAB awards step marks for writing the formula, substitution, Given/To Prove, and labeled diagram.",
        "Science Diagrams with Pencil & Right-Aligned Labels" to "Draw crisp pencil diagrams (Heart, Nephron, Ohm's Circuit, Ray Diagrams) and align all label arrows horizontally to the right for instant examiner clarity.",
        "Social Science Point-Wise Format" to "Answer 2-mark questions in 4 crisp bullet points and 3/4-mark questions in 6–8 structured points with underlined keywords and dates."
    )
}
