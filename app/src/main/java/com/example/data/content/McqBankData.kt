package com.example.data.content

import com.example.data.model.DifficultyLevel
import com.example.data.model.McqQuestion
import com.example.data.model.SubjectId

object McqBankData {

    val allMcqs: List<McqQuestion> = listOf(
        // ==================== MATHEMATICS (24 MCQs — Mapped to Verified 2026–27 Ch 1–14) ====================
        McqQuestion(
            id = "mcq_math_01", subjectId = SubjectId.MATHEMATICS, chapterId = "math_01",
            topic = "Real Numbers", difficulty = DifficultyLevel.EASY,
            question = "If HCF(26, 91) = 13, then LCM(26, 91) equals:",
            options = listOf("91", "182", "364", "2366"),
            correctIndex = 1,
            explanation = "HCF × LCM = a × b ⇒ LCM = (26 × 91) / 13 = 2 × 91 = 182.",
            pyqYear = 2025
        ),
        McqQuestion(
            id = "mcq_math_02", subjectId = SubjectId.MATHEMATICS, chapterId = "math_01",
            topic = "Real Numbers", difficulty = DifficultyLevel.MEDIUM,
            question = "The prime factorisation of 140 is:",
            options = listOf("2 × 5 × 7", "2² × 5 × 7", "2 × 5² × 7", "2³ × 5 × 7"),
            correctIndex = 1,
            explanation = "140 = 4 × 35 = 2² × 5 × 7."
        ),
        McqQuestion(
            id = "mcq_math_03", subjectId = SubjectId.MATHEMATICS, chapterId = "math_02",
            topic = "Polynomials", difficulty = DifficultyLevel.EASY,
            question = "The sum of the zeroes of the quadratic polynomial x² − 5x + 6 is:",
            options = listOf("−5", "5", "6", "−6"),
            correctIndex = 1,
            explanation = "For ax² + bx + c, sum of zeroes α + β = −b/a = −(−5)/1 = 5."
        ),
        McqQuestion(
            id = "mcq_math_04", subjectId = SubjectId.MATHEMATICS, chapterId = "math_02",
            topic = "Polynomials", difficulty = DifficultyLevel.MEDIUM,
            question = "The zeroes of the quadratic polynomial x² − 15 are:",
            options = listOf("15 and −15", "√15 and −√15", "3 and 5", "√15 and √15"),
            correctIndex = 1,
            explanation = "x² − 15 = (x − √15)(x + √15) = 0 ⇒ x = √15 or x = −√15.",
            pyqYear = 2024
        ),
        McqQuestion(
            id = "mcq_math_05", subjectId = SubjectId.MATHEMATICS, chapterId = "math_03",
            topic = "Linear Equations", difficulty = DifficultyLevel.EASY,
            question = "If a₁/a₂ = b₁/b₂ ≠ c₁/c₂, the graphical representation of the pair of linear equations is:",
            options = listOf("Intersecting lines", "Coincident lines", "Parallel lines", "Perpendicular lines"),
            correctIndex = 2,
            explanation = "When a₁/a₂ = b₁/b₂ ≠ c₁/c₂, the lines are parallel and have no solution (inconsistent).",
            pyqYear = 2024
        ),
        McqQuestion(
            id = "mcq_math_06", subjectId = SubjectId.MATHEMATICS, chapterId = "math_03",
            topic = "Linear Equations", difficulty = DifficultyLevel.MEDIUM,
            question = "The solution of the linear system x + y = 14 and x − y = 4 is:",
            options = listOf("x = 9, y = 5", "x = 10, y = 4", "x = 8, y = 6", "x = 7, y = 3"),
            correctIndex = 0,
            explanation = "Adding gives 2x = 18 ⇒ x = 9; then y = 14 − 9 = 5."
        ),
        McqQuestion(
            id = "mcq_math_07", subjectId = SubjectId.MATHEMATICS, chapterId = "math_04",
            topic = "Quadratic Equations", difficulty = DifficultyLevel.MEDIUM,
            question = "For what value of k does the quadratic equation x² − 4x + k = 0 have equal real roots?",
            options = listOf("2", "4", "8", "16"),
            correctIndex = 1,
            explanation = "For equal roots, D = b² − 4ac = 0 ⇒ (−4)² − 4(1)(k) = 0 ⇒ 16 = 4k ⇒ k = 4."
        ),
        McqQuestion(
            id = "mcq_math_08", subjectId = SubjectId.MATHEMATICS, chapterId = "math_04",
            topic = "Quadratic Equations", difficulty = DifficultyLevel.EASY,
            question = "The discriminant of the quadratic equation 2x² − 4x + 3 = 0 is:",
            options = listOf("−8", "8", "40", "0"),
            correctIndex = 0,
            explanation = "D = b² − 4ac = (−4)² − 4(2)(3) = 16 − 24 = −8."
        ),
        McqQuestion(
            id = "mcq_math_09", subjectId = SubjectId.MATHEMATICS, chapterId = "math_05",
            topic = "Arithmetic Progressions", difficulty = DifficultyLevel.EASY,
            question = "What is the common difference of the Arithmetic Progression 7, 11, 15, 19, ...?",
            options = listOf("3", "4", "5", "7"),
            correctIndex = 1,
            explanation = "Common difference d = a₂ − a₁ = 11 − 7 = 4."
        ),
        McqQuestion(
            id = "mcq_math_10", subjectId = SubjectId.MATHEMATICS, chapterId = "math_05",
            topic = "Arithmetic Progressions", difficulty = DifficultyLevel.MEDIUM,
            question = "The 10th term of the AP 2, 7, 12, ... is:",
            options = listOf("45", "47", "50", "52"),
            correctIndex = 1,
            explanation = "a = 2, d = 5, n = 10. a₁₀ = 2 + (10 − 1)(5) = 2 + 45 = 47.",
            pyqYear = 2024
        ),
        McqQuestion(
            id = "mcq_math_11", subjectId = SubjectId.MATHEMATICS, chapterId = "math_05",
            topic = "Arithmetic Progressions", difficulty = DifficultyLevel.DIFFICULT,
            question = "If the nth term of an AP is aₙ = 3n − 2, then the sum of its first 10 terms is:",
            options = listOf("145", "150", "155", "160"),
            correctIndex = 0,
            explanation = "a₁ = 1 and a₁₀ = 28. S₁₀ = (10/2)(1 + 28) = 5 × 29 = 145."
        ),
        McqQuestion(
            id = "mcq_math_12", subjectId = SubjectId.MATHEMATICS, chapterId = "math_06",
            topic = "Triangles & BPT", difficulty = DifficultyLevel.MEDIUM,
            question = "In ΔABC, DE ∥ BC. If AD = 2 cm, DB = 4 cm, and AE = 3 cm, then EC equals:",
            options = listOf("4 cm", "5 cm", "6 cm", "8 cm"),
            correctIndex = 2,
            explanation = "By Thales (BPT) Theorem, AD/DB = AE/EC ⇒ 2/4 = 3/EC ⇒ EC = 6 cm.",
            pyqYear = 2023
        ),
        McqQuestion(
            id = "mcq_math_13", subjectId = SubjectId.MATHEMATICS, chapterId = "math_07",
            topic = "Coordinate Geometry", difficulty = DifficultyLevel.EASY,
            question = "The distance of the point P(3, 4) from the origin (0, 0) is:",
            options = listOf("3 units", "4 units", "5 units", "7 units"),
            correctIndex = 2,
            explanation = "Distance from origin = √(x² + y²) = √(3² + 4²) = √25 = 5 units."
        ),
        McqQuestion(
            id = "mcq_math_14", subjectId = SubjectId.MATHEMATICS, chapterId = "math_07",
            topic = "Coordinate Geometry", difficulty = DifficultyLevel.MEDIUM,
            question = "The midpoint of the line segment joining A(−2, 8) and B(−6, −4) is:",
            options = listOf("(−4, 2)", "(−4, 6)", "(4, 2)", "(−2, 4)"),
            correctIndex = 0,
            explanation = "Midpoint = ((−2 − 6)/2, (8 − 4)/2) = (−4, 2)."
        ),
        McqQuestion(
            id = "mcq_math_15", subjectId = SubjectId.MATHEMATICS, chapterId = "math_08",
            topic = "Trigonometry", difficulty = DifficultyLevel.EASY,
            question = "The value of sin²30° + cos²30° is:",
            options = listOf("0", "1/2", "1", "√3/2"),
            correctIndex = 2,
            explanation = "By the fundamental identity sin²θ + cos²θ = 1 for any angle θ."
        ),
        McqQuestion(
            id = "mcq_math_16", subjectId = SubjectId.MATHEMATICS, chapterId = "math_08",
            topic = "Trigonometry", difficulty = DifficultyLevel.MEDIUM,
            question = "The value of 9 sec²A − 9 tan²A is:",
            options = listOf("1", "9", "8", "0"),
            correctIndex = 1,
            explanation = "9(sec²A − tan²A) = 9(1) = 9.",
            pyqYear = 2023
        ),
        McqQuestion(
            id = "mcq_math_17", subjectId = SubjectId.MATHEMATICS, chapterId = "math_09",
            topic = "Applications of Trigonometry", difficulty = DifficultyLevel.MEDIUM,
            question = "If the height of a vertical tower equals the length of its shadow on the ground, the Sun's angle of elevation is:",
            options = listOf("30°", "45°", "60°", "90°"),
            correctIndex = 1,
            explanation = "tan θ = height / shadow = 1 ⇒ θ = 45°."
        ),
        McqQuestion(
            id = "mcq_math_18", subjectId = SubjectId.MATHEMATICS, chapterId = "math_10",
            topic = "Circles & Tangents", difficulty = DifficultyLevel.EASY,
            question = "The angle between a tangent to a circle and the radius drawn through the point of contact is:",
            options = listOf("45°", "60°", "90°", "180°"),
            correctIndex = 2,
            explanation = "Theorem 10.1: A tangent at any point of a circle is perpendicular (90°) to the radius through the point of contact."
        ),
        McqQuestion(
            id = "mcq_math_19", subjectId = SubjectId.MATHEMATICS, chapterId = "math_10",
            topic = "Circles & Tangents", difficulty = DifficultyLevel.DIFFICULT,
            question = "If tangents PA and PB from an external point P to a circle with centre O are inclined at 80°, then ∠POA equals:",
            options = listOf("50°", "60°", "70°", "80°"),
            correctIndex = 0,
            explanation = "∠AOB = 180° − 80° = 100°. Since ΔPOA ≅ ΔPOB, ∠POA = ½∠AOB = 50°.",
            pyqYear = 2025
        ),
        McqQuestion(
            id = "mcq_math_20", subjectId = SubjectId.MATHEMATICS, chapterId = "math_11",
            topic = "Areas Related to Circles", difficulty = DifficultyLevel.MEDIUM,
            question = "The area of a sector of angle p (in degrees) of a circle with radius R is:",
            options = listOf("(p/180) × 2πR", "(p/180) × πR²", "(p/360) × 2πR", "(p/720) × 2πR²"),
            correctIndex = 3,
            explanation = "(p/720) × 2πR² simplifies to (p/360) × πR², the exact area of a sector."
        ),
        McqQuestion(
            id = "mcq_math_21", subjectId = SubjectId.MATHEMATICS, chapterId = "math_12",
            topic = "Surface Areas & Volumes", difficulty = DifficultyLevel.DIFFICULT,
            question = "The ratio of the volumes of a cylinder and a cone having the same base radius and same height is:",
            options = listOf("1 : 3", "3 : 1", "2 : 3", "3 : 2"),
            correctIndex = 1,
            explanation = "V(cylinder) = πr²h and V(cone) = (1/3)πr²h, so their ratio is 3 : 1."
        ),
        McqQuestion(
            id = "mcq_math_22", subjectId = SubjectId.MATHEMATICS, chapterId = "math_13",
            topic = "Statistics", difficulty = DifficultyLevel.MEDIUM,
            question = "In a grouped frequency distribution, if Mean = 20 and Median = 22, then the Mode is:",
            options = listOf("24", "26", "28", "30"),
            correctIndex = 1,
            explanation = "Using 3 Median = Mode + 2 Mean ⇒ Mode = 3(22) − 2(20) = 66 − 40 = 26."
        ),
        McqQuestion(
            id = "mcq_math_23", subjectId = SubjectId.MATHEMATICS, chapterId = "math_14",
            topic = "Probability", difficulty = DifficultyLevel.EASY,
            question = "Which of the following CANNOT be the probability of an event?",
            options = listOf("2/3", "0.7", "15%", "−1.5"),
            correctIndex = 3,
            explanation = "Probability always satisfies 0 ≤ P(E) ≤ 1; it can never be negative.",
            pyqYear = 2024
        ),
        McqQuestion(
            id = "mcq_math_24", subjectId = SubjectId.MATHEMATICS, chapterId = "math_14",
            topic = "Probability", difficulty = DifficultyLevel.MEDIUM,
            question = "If P(E) = 0.05, then the probability of 'not E' is:",
            options = listOf("0.05", "0.50", "0.95", "0.90"),
            correctIndex = 2,
            explanation = "P(not E) = 1 − P(E) = 1 − 0.05 = 0.95."
        ),

        // ==================== SCIENCE (22 MCQs — Mapped to Verified 2026–27 Ch 1–13) ====================
        McqQuestion(
            id = "mcq_sci_01", subjectId = SubjectId.SCIENCE, chapterId = "sci_01",
            topic = "Chemical Reactions", difficulty = DifficultyLevel.EASY,
            question = "The reaction Fe₂O₃ + 2Al → Al₂O₃ + 2Fe is an example of a:",
            options = listOf("Combination reaction", "Double displacement reaction", "Decomposition reaction", "Displacement reaction"),
            correctIndex = 3,
            explanation = "More reactive aluminium displaces iron from iron(III) oxide (Thermit reaction).",
            pyqYear = 2023
        ),
        McqQuestion(
            id = "mcq_sci_02", subjectId = SubjectId.SCIENCE, chapterId = "sci_01",
            topic = "Chemical Reactions", difficulty = DifficultyLevel.MEDIUM,
            question = "Which gas is flushed into bags of potato chips to prevent rancidity?",
            options = listOf("Oxygen", "Nitrogen", "Carbon dioxide", "Hydrogen"),
            correctIndex = 1,
            explanation = "Unreactive nitrogen gas prevents oxidation of fats and oils in chips."
        ),
        McqQuestion(
            id = "mcq_sci_03", subjectId = SubjectId.SCIENCE, chapterId = "sci_02",
            topic = "Acids, Bases & Salts", difficulty = DifficultyLevel.EASY,
            question = "A solution turns red litmus blue. Its pH is likely to be:",
            options = listOf("1", "4", "5", "10"),
            correctIndex = 3,
            explanation = "Bases turn red litmus blue and have pH values greater than 7 (here 10)."
        ),
        McqQuestion(
            id = "mcq_sci_04", subjectId = SubjectId.SCIENCE, chapterId = "sci_02",
            topic = "Acids, Bases & Salts", difficulty = DifficultyLevel.MEDIUM,
            question = "Which salt is used for removing permanent hardness of water?",
            options = listOf("Baking soda (NaHCO₃)", "Washing soda (Na₂CO₃·10H₂O)", "Bleaching powder (CaOCl₂)", "Plaster of Paris"),
            correctIndex = 1,
            explanation = "Sodium carbonate decahydrate (Washing soda) removes permanent hardness caused by Ca²⁺/Mg²⁺ salts.",
            pyqYear = 2024
        ),
        McqQuestion(
            id = "mcq_sci_05", subjectId = SubjectId.SCIENCE, chapterId = "sci_03",
            topic = "Metals & Non-metals", difficulty = DifficultyLevel.EASY,
            question = "Which of the following metals is liquid at room temperature?",
            options = listOf("Sodium", "Mercury", "Gallium", "Lead"),
            correctIndex = 1,
            explanation = "Mercury (Hg) is the only metal that exists in liquid state at room temperature."
        ),
        McqQuestion(
            id = "mcq_sci_06", subjectId = SubjectId.SCIENCE, chapterId = "sci_03",
            topic = "Metals & Non-metals", difficulty = DifficultyLevel.MEDIUM,
            question = "Which of the following is an amphoteric oxide?",
            options = listOf("Na₂O", "MgO", "Al₂O₃", "SO₂"),
            correctIndex = 2,
            explanation = "Aluminium oxide (Al₂O₃) and Zinc oxide (ZnO) react with both acids and bases."
        ),
        McqQuestion(
            id = "mcq_sci_07", subjectId = SubjectId.SCIENCE, chapterId = "sci_04",
            topic = "Carbon Compounds", difficulty = DifficultyLevel.MEDIUM,
            question = "Ethane with the molecular formula C₂H₆ has how many covalent bonds?",
            options = listOf("6 covalent bonds", "7 covalent bonds", "8 covalent bonds", "9 covalent bonds"),
            correctIndex = 1,
            explanation = "C₂H₆ has one C–C bond and six C–H bonds, making a total of 7 covalent bonds.",
            pyqYear = 2025
        ),
        McqQuestion(
            id = "mcq_sci_08", subjectId = SubjectId.SCIENCE, chapterId = "sci_04",
            topic = "Carbon Compounds", difficulty = DifficultyLevel.DIFFICULT,
            question = "The functional group present in butanone (CH₃–CO–CH₂–CH₃) is:",
            options = listOf("Carboxylic acid", "Aldehyde", "Ketone", "Alcohol"),
            correctIndex = 2,
            explanation = "The suffix '-one' indicates a ketone functional group (>C=O)."
        ),
        McqQuestion(
            id = "mcq_sci_09", subjectId = SubjectId.SCIENCE, chapterId = "sci_05",
            topic = "Life Processes", difficulty = DifficultyLevel.EASY,
            question = "The xylem in plants is responsible for:",
            options = listOf("Transport of water", "Transport of food", "Transport of amino acids", "Transport of oxygen"),
            correctIndex = 0,
            explanation = "Xylem tissue transports water and dissolved minerals from roots to leaves."
        ),
        McqQuestion(
            id = "mcq_sci_10", subjectId = SubjectId.SCIENCE, chapterId = "sci_05",
            topic = "Life Processes", difficulty = DifficultyLevel.MEDIUM,
            question = "The breakdown of pyruvate to give carbon dioxide, water, and energy takes place in:",
            options = listOf("Cytoplasm", "Mitochondria", "Chloroplast", "Nucleus"),
            correctIndex = 1,
            explanation = "Aerobic breakdown of pyruvate occurs inside the mitochondria."
        ),
        McqQuestion(
            id = "mcq_sci_11", subjectId = SubjectId.SCIENCE, chapterId = "sci_06",
            topic = "Control & Coordination", difficulty = DifficultyLevel.EASY,
            question = "The gap between two neurons is called a:",
            options = listOf("Dendrite", "Synapse", "Axon", "Impulse"),
            correctIndex = 1,
            explanation = "A synapse is the microscopic functional junction between two neurons."
        ),
        McqQuestion(
            id = "mcq_sci_12", subjectId = SubjectId.SCIENCE, chapterId = "sci_06",
            topic = "Control & Coordination", difficulty = DifficultyLevel.MEDIUM,
            question = "Which part of the human brain maintains posture and balance?",
            options = listOf("Cerebrum", "Medulla", "Cerebellum", "Hypothalamus"),
            correctIndex = 2,
            explanation = "The cerebellum in the hindbrain coordinates precision of voluntary actions, posture, and balance."
        ),
        McqQuestion(
            id = "mcq_sci_13", subjectId = SubjectId.SCIENCE, chapterId = "sci_07",
            topic = "Reproduction", difficulty = DifficultyLevel.EASY,
            question = "Asexual reproduction takes place through budding in:",
            options = listOf("Amoeba", "Yeast", "Plasmodium", "Leishmania"),
            correctIndex = 1,
            explanation = "Yeast and Hydra reproduce asexually by budding."
        ),
        McqQuestion(
            id = "mcq_sci_14", subjectId = SubjectId.SCIENCE, chapterId = "sci_07",
            topic = "Reproduction", difficulty = DifficultyLevel.MEDIUM,
            question = "The anther of a flowering plant contains:",
            options = listOf("Sepals", "Ovules", "Carpel", "Pollen grains"),
            correctIndex = 3,
            explanation = "Anthers produce pollen grains containing the male germ cells."
        ),
        McqQuestion(
            id = "mcq_sci_15", subjectId = SubjectId.SCIENCE, chapterId = "sci_08",
            topic = "Heredity", difficulty = DifficultyLevel.MEDIUM,
            question = "The phenotypic ratio obtained in the F₂ generation of Mendel's dihybrid cross is:",
            options = listOf("3 : 1", "1 : 2 : 1", "9 : 3 : 3 : 1", "9 : 7"),
            correctIndex = 2,
            explanation = "Mendel's dihybrid cross (RRYY × rryy) yields an F₂ phenotypic ratio of 9:3:3:1.",
            pyqYear = 2024
        ),
        McqQuestion(
            id = "mcq_sci_16", subjectId = SubjectId.SCIENCE, chapterId = "sci_09",
            topic = "Light & Optics", difficulty = DifficultyLevel.MEDIUM,
            question = "Where should an object be placed in front of a convex lens to get a real image of the same size as the object?",
            options = listOf("At the principal focus", "At twice the focal length (2F)", "At infinity", "Between optical centre and focus"),
            correctIndex = 1,
            explanation = "Placing an object at 2F₁ forms a real, inverted image of the exact same size at 2F₂."
        ),
        McqQuestion(
            id = "mcq_sci_17", subjectId = SubjectId.SCIENCE, chapterId = "sci_09",
            topic = "Light & Optics", difficulty = DifficultyLevel.EASY,
            question = "The SI unit of power of a lens is:",
            options = listOf("Watt", "Dioptre", "Metre", "Joule"),
            correctIndex = 1,
            explanation = "Power P = 1/f(m) is measured in Dioptre (D)."
        ),
        McqQuestion(
            id = "mcq_sci_18", subjectId = SubjectId.SCIENCE, chapterId = "sci_10",
            topic = "Human Eye", difficulty = DifficultyLevel.EASY,
            question = "The least distance of distinct vision for a young adult with normal vision is about:",
            options = listOf("25 m", "2.5 cm", "25 cm", "2.5 m"),
            correctIndex = 2,
            explanation = "The standard near point of a normal human eye is 25 cm."
        ),
        McqQuestion(
            id = "mcq_sci_19", subjectId = SubjectId.SCIENCE, chapterId = "sci_11",
            topic = "Electricity", difficulty = DifficultyLevel.DIFFICULT,
            question = "An electric bulb is rated 220 V and 100 W. When operated on 110 V, the power consumed will be:",
            options = listOf("100 W", "75 W", "50 W", "25 W"),
            correctIndex = 3,
            explanation = "Resistance R = V²/P = 220²/100 = 484 Ω. At 110 V, P' = 110² / 484 = 25 W.",
            pyqYear = 2023
        ),
        McqQuestion(
            id = "mcq_sci_20", subjectId = SubjectId.SCIENCE, chapterId = "sci_11",
            topic = "Electricity", difficulty = DifficultyLevel.EASY,
            question = "1 kilowatt-hour (1 kWh) is equal to:",
            options = listOf("3.6 × 10⁴ J", "3.6 × 10⁵ J", "3.6 × 10⁶ J", "3.6 × 10⁷ J"),
            correctIndex = 2,
            explanation = "1 kWh = 1000 W × 3600 s = 3.6 × 10⁶ Joules."
        ),
        McqQuestion(
            id = "mcq_sci_21", subjectId = SubjectId.SCIENCE, chapterId = "sci_12",
            topic = "Magnetism", difficulty = DifficultyLevel.MEDIUM,
            question = "The magnetic field inside a long straight solenoid carrying current:",
            options = listOf("Is zero", "Decreases towards its end", "Increases towards its end", "Is uniform at all points"),
            correctIndex = 3,
            explanation = "Magnetic field lines inside a long solenoid are parallel and equidistant, indicating a uniform field."
        ),
        McqQuestion(
            id = "mcq_sci_22", subjectId = SubjectId.SCIENCE, chapterId = "sci_13",
            topic = "Our Environment", difficulty = DifficultyLevel.EASY,
            question = "If 1000 J of solar energy is captured by green plants, how much energy reaches the secondary consumer (3rd trophic level)?",
            options = listOf("100 J", "10 J", "1 J", "0.1 J"),
            correctIndex = 1,
            explanation = "By the 10% law: Plants (1000 J) → Primary consumers (100 J) → Secondary consumers (10 J)."
        ),

        // ==================== SOCIAL SCIENCE (20 MCQs — Mapped to Verified 2026–27 Ch 1–33) ====================
        McqQuestion(
            id = "mcq_soc_01", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_01",
            topic = "Advent of Europeans", difficulty = DifficultyLevel.EASY,
            question = "The city considered the 'Gateway of European Trade' before 1453 was:",
            options = listOf("Rome", "Constantinople", "Venice", "Lisbon"),
            correctIndex = 1,
            explanation = "Constantinople connected Europe and Asia until Ottoman Turks captured it in 1453.",
            pyqYear = 2024
        ),
        McqQuestion(
            id = "mcq_soc_02", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_02",
            topic = "Extension of British Rule", difficulty = DifficultyLevel.EASY,
            question = "Which Indian state was the first to accept Lord Wellesley's Subsidiary Alliance (1798)?",
            options = listOf("Mysore", "Hyderabad", "Awadh", "Satara"),
            correctIndex = 1,
            explanation = "The Nizam of Hyderabad was the first ruler to sign the Subsidiary Alliance in 1798."
        ),
        McqQuestion(
            id = "mcq_soc_03", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_03",
            topic = "Impact of British Rule", difficulty = DifficultyLevel.MEDIUM,
            question = "Who implemented the Permanent Zamindari System in Bengal in 1793?",
            options = listOf("Lord Dalhousie", "Lord Cornwallis", "Thomas Munro", "Warren Hastings"),
            correctIndex = 1,
            explanation = "Lord Cornwallis introduced the Permanent Zamindari settlement in 1793."
        ),
        McqQuestion(
            id = "mcq_soc_04", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_04",
            topic = "Karnataka History", difficulty = DifficultyLevel.EASY,
            question = "The Third Anglo-Mysore War ended with which treaty?",
            options = listOf("Treaty of Madras", "Treaty of Mangalore", "Treaty of Srirangapatna", "Treaty of Salbai"),
            correctIndex = 2,
            explanation = "Tipu Sultan signed the Treaty of Srirangapatna with Lord Cornwallis in 1792.",
            pyqYear = 2023
        ),
        McqQuestion(
            id = "mcq_soc_05", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_05",
            topic = "Reform Movements", difficulty = DifficultyLevel.EASY,
            question = "Who founded the Satyashodhak Samaj in 1873?",
            options = listOf("Raja Ram Mohan Roy", "Jyotiba Phule", "Dayananda Saraswati", "Atmaram Pandurang"),
            correctIndex = 1,
            explanation = "Mahatma Jyotiba Phule founded Satyashodhak Samaj in Maharashtra to fight caste inequality."
        ),
        McqQuestion(
            id = "mcq_soc_06", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_06",
            topic = "Public Administration", difficulty = DifficultyLevel.EASY,
            question = "Who is regarded as the Father of Public Administration?",
            options = listOf("Luther Gulick", "Woodrow Wilson", "Max Weber", "Aristotle"),
            correctIndex = 1,
            explanation = "Former US President Woodrow Wilson is hailed as the Father of Public Administration."
        ),
        McqQuestion(
            id = "mcq_soc_07", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_08",
            topic = "Social Stratification", difficulty = DifficultyLevel.EASY,
            question = "Which Article of the Indian Constitution abolishes untouchability?",
            options = listOf("Article 14", "Article 17", "Article 21", "Article 32"),
            correctIndex = 1,
            explanation = "Article 17 strictly abolishes untouchability and forbids its practice in any form.",
            pyqYear = 2025
        ),
        McqQuestion(
            id = "mcq_soc_08", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_11",
            topic = "Indian Seasons", difficulty = DifficultyLevel.MEDIUM,
            question = "Which place in India receives the highest average annual rainfall?",
            options = listOf("Agumbe", "Cherrapunji", "Mawsynram", "Mahabaleshwar"),
            correctIndex = 2,
            explanation = "Mawsynram in Meghalaya receives the highest rainfall in India."
        ),
        McqQuestion(
            id = "mcq_soc_09", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_12",
            topic = "Indian Soils", difficulty = DifficultyLevel.EASY,
            question = "Which soil is also known as 'Regur Soil' and is ideal for growing cotton?",
            options = listOf("Alluvial soil", "Black soil", "Red soil", "Laterite soil"),
            correctIndex = 1,
            explanation = "Black soil (Regur soil) retains moisture well and is ideal for cotton cultivation."
        ),
        McqQuestion(
            id = "mcq_soc_10", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_14",
            topic = "Water Resources", difficulty = DifficultyLevel.MEDIUM,
            question = "India's first multipurpose river valley project was built on which river?",
            options = listOf("Sutlej", "Damodar", "Mahanadi", "Krishna"),
            correctIndex = 1,
            explanation = "The Damodar Valley Project (1948) was independent India's first multipurpose river valley project."
        ),
        McqQuestion(
            id = "mcq_soc_11", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_15",
            topic = "Economy & Government", difficulty = DifficultyLevel.EASY,
            question = "Who is regarded as the Father of the Green Revolution in India?",
            options = listOf("Sir M. Visvesvaraya", "Dr. M.S. Swaminathan", "Dr. Varghese Kurien", "Amartya Sen"),
            correctIndex = 1,
            explanation = "Dr. M.S. Swaminathan spearheaded high-yielding wheat and rice varieties in India."
        ),
        McqQuestion(
            id = "mcq_soc_12", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_16",
            topic = "Bank Transactions", difficulty = DifficultyLevel.EASY,
            question = "Which bank account is generally opened by businessmen who perform a large number of daily transactions?",
            options = listOf("Savings Bank Account", "Current Account", "Recurring Deposit Account", "Fixed Deposit Account"),
            correctIndex = 1,
            explanation = "Current Accounts allow unlimited daily deposits and withdrawals for traders and businesses."
        ),
        McqQuestion(
            id = "mcq_soc_13", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_18",
            topic = "Freedom Struggle", difficulty = DifficultyLevel.MEDIUM,
            question = "Who propounded the 'Drain Theory' explaining how British rule drained India's wealth?",
            options = listOf("Gopal Krishna Gokhale", "Dadabhai Naoroji", "Bal Gangadhar Tilak", "Lala Lajpat Rai"),
            correctIndex = 1,
            explanation = "Dadabhai Naoroji published the Drain Theory documenting British economic exploitation."
        ),
        McqQuestion(
            id = "mcq_soc_14", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_19",
            topic = "India After Independence", difficulty = DifficultyLevel.MEDIUM,
            question = "Who was called the 'Iron Man of India' for integrating the princely states?",
            options = listOf("Jawaharlal Nehru", "Sardar Vallabhbhai Patel", "Subhas Chandra Bose", "Dr. Rajendra Prasad"),
            correctIndex = 1,
            explanation = "Sardar Vallabhbhai Patel successfully integrated 562 princely states into the Indian Union."
        ),
        McqQuestion(
            id = "mcq_soc_15", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_22",
            topic = "World Organisations", difficulty = DifficultyLevel.MEDIUM,
            question = "Where is the headquarters of the International Court of Justice (ICJ) located?",
            options = listOf("New York", "Geneva", "The Hague", "Paris"),
            correctIndex = 2,
            explanation = "The International Court of Justice is headquartered at The Hague in the Netherlands."
        ),
        McqQuestion(
            id = "mcq_soc_16", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_23",
            topic = "Social Movements", difficulty = DifficultyLevel.MEDIUM,
            question = "Who led the environmental protest against the Kaiga Nuclear Power Plant in Karnataka?",
            options = listOf("Sunderlal Bahuguna", "Dr. K. Shivaram Karanth", "Medha Patkar", "Kusuma Soraba"),
            correctIndex = 1,
            explanation = "Jnanpith awardee Dr. K. Shivaram Karanth led the anti-Kaiga ecological movement."
        ),
        McqQuestion(
            id = "mcq_soc_17", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_27",
            topic = "Transport & Ports", difficulty = DifficultyLevel.EASY,
            question = "Which seaport is proudly known as the 'Gateway of Karnataka'?",
            options = listOf("Karwar Port", "New Mangalore Port", "Kochi Port", "Mormugao Port"),
            correctIndex = 1,
            explanation = "New Mangalore Port handles Karnataka's major maritime exports and imports."
        ),
        McqQuestion(
            id = "mcq_soc_18", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_28",
            topic = "Major Industries", difficulty = DifficultyLevel.EASY,
            question = "Which Indian city is known as the 'Silicon Valley of India'?",
            options = listOf("Hyderabad", "Bengaluru", "Pune", "Chennai"),
            correctIndex = 1,
            explanation = "Bengaluru is India's premier Information Technology and aerospace hub."
        ),
        McqQuestion(
            id = "mcq_soc_19", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_30",
            topic = "Rural Development", difficulty = DifficultyLevel.MEDIUM,
            question = "The 73rd Constitutional Amendment Act (1993) is directly related to:",
            options = listOf("Goods and Services Tax", "Panchayat Raj System", "Nationalisation of Banks", "Right to Information"),
            correctIndex = 1,
            explanation = "The 73rd Amendment established a uniform three-tier Panchayat Raj system across India.",
            pyqYear = 2024
        ),
        McqQuestion(
            id = "mcq_soc_20", subjectId = SubjectId.SOCIAL_SCIENCE, chapterId = "soc_33",
            topic = "Consumer Protection", difficulty = DifficultyLevel.DIFFICULT,
            question = "World Consumer Rights Day is celebrated every year on:",
            options = listOf("December 10", "March 15", "June 5", "October 24"),
            correctIndex = 1,
            explanation = "World Consumer Rights Day is observed globally on March 15."
        ),

        // ==================== ENGLISH (20 MCQs — Mapped to Verified 2026–27 Ch 1–21) ====================
        McqQuestion(
            id = "mcq_eng_01", subjectId = SubjectId.ENGLISH, chapterId = "eng_01",
            topic = "Prose: A Hero", difficulty = DifficultyLevel.EASY,
            question = "In 'A Hero', where did Swami's father insist he sleep alone?",
            options = listOf("In the verandah", "In the office room", "In the kitchen", "In the garden"),
            correctIndex = 1,
            explanation = "Swami's father made him sleep alone in the office room to test his courage."
        ),
        McqQuestion(
            id = "mcq_eng_02", subjectId = SubjectId.ENGLISH, chapterId = "eng_02",
            topic = "Prose: Girl by the Tracks", difficulty = DifficultyLevel.EASY,
            question = "Who jumped off the moving Mumbai local train to rescue Roma Talreja?",
            options = listOf("Dinesh Talreja", "Baleshwar Mishra", "Dr. Anil Agarwal", "Vijay"),
            correctIndex = 1,
            explanation = "Baleshwar Mishra pulled the emergency chain and jumped off the moving train to save Roma."
        ),
        McqQuestion(
            id = "mcq_eng_03", subjectId = SubjectId.ENGLISH, chapterId = "eng_03",
            topic = "Prose: Rio en Medio", difficulty = DifficultyLevel.MEDIUM,
            question = "Why did Don Anselmo refuse the extra money offered by the Americans?",
            options = listOf("He wanted gold instead", "He was a man of principles and stood by his word", "He did not know the price", "His family forbade him"),
            correctIndex = 1,
            explanation = "Don Anselmo felt insulted by the extra payment because he had already agreed to $1200."
        ),
        McqQuestion(
            id = "mcq_eng_04", subjectId = SubjectId.ENGLISH, chapterId = "eng_04",
            topic = "Prose: Dr. B.R. Ambedkar", difficulty = DifficultyLevel.EASY,
            question = "Jawaharlal Nehru described Dr. B.R. Ambedkar as a:",
            options = listOf("Father of Politics", "Symbol of Revolt", "Master of Economics", "Voice of Poetry"),
            correctIndex = 1,
            explanation = "Nehru paid tribute to Dr. Ambedkar as a 'symbol of revolt' against social injustice.",
            pyqYear = 2024
        ),
        McqQuestion(
            id = "mcq_eng_05", subjectId = SubjectId.ENGLISH, chapterId = "eng_05",
            topic = "Prose: The Concert", difficulty = DifficultyLevel.EASY,
            question = "Which musical instrument was Pandit Ravi Shankar famous for playing in 'The Concert'?",
            options = listOf("Tabla", "Flute", "Sitar", "Violin"),
            correctIndex = 2,
            explanation = "Pandit Ravi Shankar was a world-renowned Sitar maestro."
        ),
        McqQuestion(
            id = "mcq_eng_06", subjectId = SubjectId.ENGLISH, chapterId = "eng_06",
            topic = "Drama: The Discovery", difficulty = DifficultyLevel.MEDIUM,
            question = "In Herman Ould's 'The Discovery', who was the loyal young page who defended Columbus?",
            options = listOf("Diego", "Guillermo", "Pepe", "Francisco"),
            correctIndex = 2,
            explanation = "Pepe warned Columbus and stood fearlessly before the mutinous sailors."
        ),
        McqQuestion(
            id = "mcq_eng_07", subjectId = SubjectId.ENGLISH, chapterId = "eng_07",
            topic = "Prose: Colours of Silence", difficulty = DifficultyLevel.EASY,
            question = "Which famous landmark in New Delhi was designed by architect-artist Satish Gujral?",
            options = listOf("Lotus Temple", "Belgian Embassy", "India Gate", "Rashtrapati Bhavan"),
            correctIndex = 1,
            explanation = "Satish Gujral designed the iconic Belgian Embassy in New Delhi."
        ),
        McqQuestion(
            id = "mcq_eng_08", subjectId = SubjectId.ENGLISH, chapterId = "eng_08",
            topic = "Prose: Science & Survival", difficulty = DifficultyLevel.MEDIUM,
            question = "Why was Russian scientist Keilis-Borok summoned to Geneva in 1960?",
            options = listOf("To launch a satellite", "To help detect underground nuclear explosions", "To predict volcanic eruptions", "To build a dam"),
            correctIndex = 1,
            explanation = "His seismic wave research helped distinguish underground nuclear tests from natural earthquakes."
        ),
        McqQuestion(
            id = "mcq_eng_09", subjectId = SubjectId.ENGLISH, chapterId = "eng_09",
            topic = "Poem: Grandma Climbs a Tree", difficulty = DifficultyLevel.EASY,
            question = "At what age did Ruskin Bond's Grandma learn to climb trees from her brother?",
            options = listOf("Six", "Twelve", "Twenty", "Sixty-two"),
            correctIndex = 0,
            explanation = "Grandma learned tree-climbing from her loving brother at age six and still climbed at sixty-two."
        ),
        McqQuestion(
            id = "mcq_eng_10", subjectId = SubjectId.ENGLISH, chapterId = "eng_10",
            topic = "Poem: Quality of Mercy", difficulty = DifficultyLevel.MEDIUM,
            question = "In 'Quality of Mercy', mercy is said to be 'twice blest' because:",
            options = listOf("It falls twice a year", "It blesses him that gives and him that takes", "Kings and queens both use it", "It doubles wealth"),
            correctIndex = 1,
            explanation = "Shakespeare writes: 'It is twice blest: It blesseth him that gives, and him that takes.'"
        ),
        McqQuestion(
            id = "mcq_eng_11", subjectId = SubjectId.ENGLISH, chapterId = "eng_11",
            topic = "Poem: I Am the Land", difficulty = DifficultyLevel.EASY,
            question = "Which refrain is repeated throughout 'I Am the Land' to show Earth's endurance?",
            options = listOf("I shout", "I wait", "I cry", "I fight"),
            correctIndex = 1,
            explanation = "The refrain 'I wait' emphasises Mother Earth's quiet patience."
        ),
        McqQuestion(
            id = "mcq_eng_12", subjectId = SubjectId.ENGLISH, chapterId = "eng_12",
            topic = "Poem: Song of India", difficulty = DifficultyLevel.MEDIUM,
            question = "Who is the poet of 'The Song of India'?",
            options = listOf("Ruskin Bond", "V.K. Gokak", "Norman Nicholson", "Colley Cibber"),
            correctIndex = 1,
            explanation = "Jnanpith laureate V.K. Gokak composed 'The Song of India'."
        ),
        McqQuestion(
            id = "mcq_eng_13", subjectId = SubjectId.ENGLISH, chapterId = "eng_14",
            topic = "Poem: Ballad of the Tempest", difficulty = DifficultyLevel.EASY,
            question = "Who restored courage to the frightened sailors in 'Ballad of the Tempest'?",
            options = listOf("The chief mate", "The captain's little daughter", "An old fisherman", "The lighthouse keeper"),
            correctIndex = 1,
            explanation = "The captain's little daughter asked calmly: 'Isn't God upon the ocean, just the same as on the land?'"
        ),
        McqQuestion(
            id = "mcq_eng_14", subjectId = SubjectId.ENGLISH, chapterId = "eng_17",
            topic = "Supplementary: Narayanpur", difficulty = DifficultyLevel.MEDIUM,
            question = "In 'Narayanpur Incident', what was hidden in Mohan's puja room?",
            options = listOf("A radio transmitter", "A cyclostyling machine", "A printing press", "Secret maps"),
            correctIndex = 1,
            explanation = "Students used a cyclostyling machine secretly to copy Mahatma Gandhi's Quit India speech."
        ),
        McqQuestion(
            id = "mcq_eng_15", subjectId = SubjectId.ENGLISH, chapterId = "eng_18",
            topic = "Supplementary: Dicky Dolma", difficulty = DifficultyLevel.EASY,
            question = "At what age did Dicky Dolma summit Mount Everest in May 1993?",
            options = listOf("16", "19", "24", "28"),
            correctIndex = 1,
            explanation = "Dicky Dolma scaled Mount Everest on 10 May 1993 at age 19."
        ),
        McqQuestion(
            id = "mcq_eng_16", subjectId = SubjectId.ENGLISH, chapterId = "eng_21",
            topic = "Grammar: Question Tags", difficulty = DifficultyLevel.EASY,
            question = "Choose the correct question tag: 'Sheela sings melodiously, ____?'",
            options = listOf("does she", "doesn't she", "isn't she", "didn't she"),
            correctIndex = 1,
            explanation = "Simple present positive statement with 'sings' takes the negative tag 'doesn't she?'."
        ),
        McqQuestion(
            id = "mcq_eng_17", subjectId = SubjectId.ENGLISH, chapterId = "eng_21",
            topic = "Grammar: Passive Voice", difficulty = DifficultyLevel.MEDIUM,
            question = "Select the correct passive form of: 'Ramesh is painting a picture.'",
            options = listOf("A picture was painted by Ramesh.", "A picture is painted by Ramesh.", "A picture is being painted by Ramesh.", "A picture has been painted by Ramesh."),
            correctIndex = 2,
            explanation = "Present continuous active ('is painting') converts to 'is being painted' in passive voice.",
            pyqYear = 2023
        ),
        McqQuestion(
            id = "mcq_eng_18", subjectId = SubjectId.ENGLISH, chapterId = "eng_21",
            topic = "Grammar: If-Clause", difficulty = DifficultyLevel.DIFFICULT,
            question = "Complete the conditional sentence: 'If you had studied hard, you ____ first class.'",
            options = listOf("will get", "would get", "would have got", "got"),
            correctIndex = 2,
            explanation = "Type 3 conditional uses: If + had + V₃ ..., ... would have + V₃."
        ),
        McqQuestion(
            id = "mcq_eng_19", subjectId = SubjectId.ENGLISH, chapterId = "eng_21",
            topic = "Vocabulary: Syllabification", difficulty = DifficultyLevel.MEDIUM,
            question = "Which of the following words has TWO syllables?",
            options = listOf("School", "Beautiful", "Paper", "Examination"),
            correctIndex = 2,
            explanation = "Pa-per has 2 syllables (School = 1, Beau-ti-ful = 3, Ex-am-i-na-tion = 5)."
        ),
        McqQuestion(
            id = "mcq_eng_20", subjectId = SubjectId.ENGLISH, chapterId = "eng_21",
            topic = "Grammar: Prepositions", difficulty = DifficultyLevel.EASY,
            question = "Fill in the blank: 'Satish was fond ____ drawing and painting.'",
            options = listOf("at", "of", "for", "with"),
            correctIndex = 1,
            explanation = "The adjective 'fond' always collocates with the preposition 'of'."
        ),

        // ==================== KANNADA (20 MCQs — Mapped to Verified 2026–27 Ch 1–18) ====================
        McqQuestion(
            id = "mcq_kan_01", subjectId = SubjectId.KANNADA, chapterId = "kan_01",
            topic = "ಗದ್ಯ: ಯುದ್ಧ", difficulty = DifficultyLevel.EASY,
            question = "'ಯುದ್ಧ' ಪಾಠದ ಲೇಖಕಿ ಯಾರು?",
            options = listOf("ದೇವನೂರ ಮಹಾದೇವ", "ಸಾರಾ ಅಬೂಬಕ್ಕರ್", "ಪು.ತಿ. ನರಸಿಂಹಾಚಾರ್", "ವಿ.ಕೃ. ಗೋಕಾಕ್"),
            correctIndex = 1,
            explanation = "'ಯುದ್ಧ' ಕಥೆಯನ್ನು ಖ್ಯಾತ ಲೇಖಕಿ ಸಾರಾ ಅಬೂಬಕ್ಕರ್ ಅವರು ಬರೆದಿದ್ದಾರೆ."
        ),
        McqQuestion(
            id = "mcq_kan_02", subjectId = SubjectId.KANNADA, chapterId = "kan_02",
            topic = "ಗದ್ಯ: ಶಬರಿ", difficulty = DifficultyLevel.EASY,
            question = "'ಶಬರಿ' ಗೀತನಾಟಕವನ್ನು ರಚಿಸಿದ ಕವಿ ಯಾರು?",
            options = listOf("ಕುವೆಂಪು", "ಪು.ತಿ. ನರಸಿಂಹಾಚಾರ್", "ದ.ರಾ. ಬೇಂದ್ರೆ", "ರನ್ನ"),
            correctIndex = 1,
            explanation = "ಪು.ತಿ. ನರಸಿಂಹಾಚಾರ್ (ಪುತಿನ) ಅವರು 'ಶಬರಿ' ಗೀತನಾಟಕ ರಚಿಸಿದ್ದಾರೆ."
        ),
        McqQuestion(
            id = "mcq_kan_03", subjectId = SubjectId.KANNADA, chapterId = "kan_03",
            topic = "ಗದ್ಯ: ಲಂಡನ್ ನಗರ", difficulty = DifficultyLevel.MEDIUM,
            question = "'ಲಂಡನ್ ನಗರ' ಪ್ರವಾಸ ಕಥನವನ್ನು ವಿ.ಕೃ. ಗೋಕಾಕ್ ಅವರ ಯಾವ ಕೃತಿಯಿಂದ ಆರಿಸಲಾಗಿದೆ?",
            options = listOf("ಭಾರತ ಸಿಂಧು ರಶ್ಮಿ", "ಸಮುದ್ರದಾಚೆಯಿಂದ", "ದ್ಯಾವಾ ಪೃಥಿವೀ", "ಸಮರಸವೇ ಜೀವನ"),
            correctIndex = 1,
            explanation = "'ಸಮುದ್ರದಾಚೆಯಿಂದ' ಎಂಬ ಪ್ರವಾಸ ಕಥನದಿಂದ 'ಲಂಡನ್ ನಗರ' ಪಾಠವನ್ನು ಆರಿಸಲಾಗಿದೆ."
        ),
        McqQuestion(
            id = "mcq_kan_04", subjectId = SubjectId.KANNADA, chapterId = "kan_04",
            topic = "ಗದ್ಯ: ಭಾಗ್ಯಶಿಲ್ಪಿಗಳು", difficulty = DifficultyLevel.EASY,
            question = "ನಾಲ್ವಡಿ ಕೃಷ್ಣರಾಜ ಒಡೆಯರ್ ಅವರಿಗೆ 'ರಾಜರ್ಷಿ' ಎಂದು ಕರೆದವರು ಯಾರು?",
            options = listOf("ಜವಾಹರಲಾಲ್ ನೆಹರು", "ಮಹಾತ್ಮ ಗಾಂಧೀಜಿ", "ಸರ್ ಎಂ. ವಿಶ್ವೇಶ್ವರಯ್ಯ", "ಕುವೆಂಪು"),
            correctIndex = 1,
            explanation = "ಮಹಾತ್ಮ ಗಾಂಧೀಜಿಯವರು ನಾಲ್ವಡಿ ಕೃಷ್ಣರಾಜ ಒಡೆಯರ್ ಅವರ ಪ್ರಜಾಹಿತ ಆಡಳಿತವನ್ನು ಮೆಚ್ಚಿ 'ರಾಜರ್ಷಿ' ಎಂದರು.",
            pyqYear = 2024
        ),
        McqQuestion(
            id = "mcq_kan_05", subjectId = SubjectId.KANNADA, chapterId = "kan_05",
            topic = "ಗದ್ಯ: ಎದೆಗೆ ಬಿದ್ದ ಅಕ್ಷರ", difficulty = DifficultyLevel.EASY,
            question = "'ಎದೆಗೆ ಬಿದ್ದ ಅಕ್ಷರ' ಪಾಠದ ಲೇಖಕರು ಯಾರು?",
            options = listOf("ಎ.ಎನ್. ಮೂರ್ತಿರಾವ್", "ದೇವನೂರ ಮಹಾದೇವ", "ದುರ್ಗಸಿಂಹ", "ಶಿವಕೋಟ್ಯಾಚಾರ್ಯ"),
            correctIndex = 1,
            explanation = "ದೇವನೂರ ಮಹಾದೇವ ಅವರು 'ಎದೆಗೆ ಬಿದ್ದ ಅಕ್ಷರ' ಕೃತಿಯ ಕರ್ತೃ."
        ),
        McqQuestion(
            id = "mcq_kan_06", subjectId = SubjectId.KANNADA, chapterId = "kan_07",
            topic = "ಗದ್ಯ: ವೃಕ್ಷಸಾಕ್ಷಿ", difficulty = DifficultyLevel.MEDIUM,
            question = "'ವೃಕ್ಷಸಾಕ್ಷಿ' ಹಳಗನ್ನಡ ಗದ್ಯದ ಕರ್ತೃ ಯಾರು?",
            options = listOf("ಪಂಪ", "ರನ್ನ", "ದುರ್ಗಸಿಂಹ", "ಲಕ್ಷ್ಮೀಶ"),
            correctIndex = 2,
            explanation = "ದುರ್ಗಸಿಂಹ ವಿರಚಿತ 'ಕರ್ಣಾಟಕ ಪಂಚತಂತ್ರಂ' ಕೃತಿಯಿಂದ 'ವೃಕ್ಷಸಾಕ್ಷಿ' ಆರಿಸಲಾಗಿದೆ."
        ),
        McqQuestion(
            id = "mcq_kan_07", subjectId = SubjectId.KANNADA, chapterId = "kan_08",
            topic = "ಗದ್ಯ: ಸುಕುಮಾರಸ್ವಾಮಿ", difficulty = DifficultyLevel.EASY,
            question = "ಕನ್ನಡದ ಮೊಟ್ಟಮೊದಲ ಉಪಲಬ್ಧ ಗದ್ಯಗ್ರಂಥ ಯಾವುದು?",
            options = listOf("ವಡ್ಡಾರಾಧನೆ", "ಕವಿರಾಜಮಾರ್ಗ", "ಆದಿಪುರಾಣ", "ಗದಾಯುದ್ಧ"),
            correctIndex = 0,
            explanation = "ಶಿವಕೋಟ್ಯಾಚಾರ್ಯರ 'ವಡ್ಡಾರಾಧನೆ' ಕನ್ನಡದ ಪ್ರಪ್ರಥಮ ಗದ್ಯ ಗ್ರಂಥ."
        ),
        McqQuestion(
            id = "mcq_kan_08", subjectId = SubjectId.KANNADA, chapterId = "kan_09",
            topic = "ಪದ್ಯ: ಸಂಕಲ್ಪಗೀತೆ", difficulty = DifficultyLevel.EASY,
            question = "'ಸಂಕಲ್ಪಗೀತೆ' ಪದ್ಯದ ಕವಿ ಯಾರು?",
            options = listOf("ದ.ರಾ. ಬೇಂದ್ರೆ", "ಜಿ.ಎಸ್. ಶಿವರುದ್ರಪ್ಪ", "ಕುವೆಂಪು", "ಕುಮಾರವ್ಯಾಸ"),
            correctIndex = 1,
            explanation = "ರಾಷ್ಟ್ರಕವಿ ಜಿ.ಎಸ್. ಶಿವರುದ್ರಪ್ಪ ಅವರು 'ಸಂಕಲ್ಪಗೀತೆ' ಪದ್ಯವನ್ನು ರಚಿಸಿದ್ದಾರೆ."
        ),
        McqQuestion(
            id = "mcq_kan_09", subjectId = SubjectId.KANNADA, chapterId = "kan_10",
            topic = "ಪದ್ಯ: ಹಕ್ಕಿ ಹಾರುತಿದೆ", difficulty = DifficultyLevel.MEDIUM,
            question = "'ಹಕ್ಕಿ ಹಾರುತಿದೆ ನೋಡಿದಿರಾ' ಪದ್ಯದಲ್ಲಿ 'ಹಕ್ಕಿ' ಯಾವುದರ ಸಂಕೇತವಾಗಿದೆ?",
            options = listOf("ಆಕಾಶ", "ಕಾಲ (Time)", "ಮಳೆ", "ಭೂಮಿ"),
            correctIndex = 1,
            explanation = "ದ.ರಾ. ಬೇಂದ್ರೆಯವರು ನಿರಂತರ ಚಲನಶೀಲವಾದ 'ಕಾಲ'ವನ್ನು ಹಾರುವ ಹಕ್ಕಿಗೆ ಹೋಲಿಸಿದ್ದಾರೆ."
        ),
        McqQuestion(
            id = "mcq_kan_10", subjectId = SubjectId.KANNADA, chapterId = "kan_11",
            topic = "ಪದ್ಯ: ಹಲಗಲಿ ಬೇಡರು", difficulty = DifficultyLevel.EASY,
            question = "ಹಲಗಲಿ ಗ್ರಾಮವು ಕರ್ನಾಟಕದ ಯಾವ ಜಿಲ್ಲೆಯಲ್ಲಿದೆ?",
            options = listOf("ಧಾರವಾಡ", "ಬಾಗಲಕೋಟೆ", "ಮೈಸೂರು", "ಶಿವಮೊಗ್ಗ"),
            correctIndex = 1,
            explanation = "ಹಲಗಲಿ ಬಾಗಲಕೋಟೆ ಜಿಲ್ಲೆಯ ಮುಧೋಳ ತಾಲ್ಲೂಕಿನಲ್ಲಿದೆ."
        ),
        McqQuestion(
            id = "mcq_kan_11", subjectId = SubjectId.KANNADA, chapterId = "kan_12",
            topic = "ಪದ್ಯ: ಕೌರವೇಂದ್ರನ ಕೊಂದೆ ನೀನು", difficulty = DifficultyLevel.MEDIUM,
            question = "ಕುಮಾರವ್ಯಾಸನಿಗೆ ಇರುವ ಪ್ರಸಿದ್ಧ ಬಿರುದು ಯಾವುದು?",
            options = listOf("ಆದಿಕವಿ", "ಕವಿಚಕ್ರವರ್ತಿ", "ರೂಪಕ ಸಾಮ್ರಾಜ್ಯ ಚಕ್ರವರ್ತಿ", "ಉಪಮಾಲೋಲ"),
            correctIndex = 2,
            explanation = "ಗದುಗಿನ ನಾರಣಪ್ಪ (ಕುಮಾರವ್ಯಾಸ) 'ರೂಪಕ ಸಾಮ್ರಾಜ್ಯ ಚಕ್ರವರ್ತಿ' ಎಂದು ಪ್ರಸಿದ್ಧರು."
        ),
        McqQuestion(
            id = "mcq_kan_12", subjectId = SubjectId.KANNADA, chapterId = "kan_13",
            topic = "ಪದ್ಯ: ಹಸುರು", difficulty = DifficultyLevel.EASY,
            question = "'ಹಸುರು' ಕವಿತೆಯ ಕವಿ ಕುವೆಂಪು ಅವರ ಪೂರ್ಣ ಹೆಸರೇನು?",
            options = listOf("ಕುಪ್ಪಳಿ ವೆಂಕಟಪ್ಪ ಪುಟ್ಟಪ್ಪ", "ದತ್ತಾತ್ರೇಯ ರಾಮಚಂದ್ರ ಬೇಂದ್ರೆ", "ವಿನಾಯಕ ಕೃಷ್ಣ ಗೋಕಾಕ್", "ಮಂಜೇಶ್ವರ ಗೋವಿಂದ ಪೈ"),
            correctIndex = 0,
            explanation = "ಕುವೆಂಪು — ಕುಪ್ಪಳಿ ವೆಂಕಟಪ್ಪ ಪುಟ್ಟಪ್ಪ."
        ),
        McqQuestion(
            id = "mcq_kan_13", subjectId = SubjectId.KANNADA, chapterId = "kan_14",
            topic = "ಪದ್ಯ: ಛಲಮನೆ ಮೆಱೆವೆಂ", difficulty = DifficultyLevel.MEDIUM,
            question = "ರನ್ನನ 'ಸಾಹಸಭೀಮ ವಿಜಯಂ' ಕೃತಿಯ ಇನ್ನೊಂದು ಹೆಸರೇನು?",
            options = listOf("ವಿಕ್ರಮಾರ್ಜುನ ವಿಜಯಂ", "ಗದಾಯುದ್ಧ", "ಜೈಮಿನಿ ಭಾರತ", "ಆದಿಪುರಾಣ"),
            correctIndex = 1,
            explanation = "ರನ್ನನ 'ಸಾಹಸಭೀಮ ವಿಜಯಂ' ಕೃತಿಯನ್ನು 'ಗದಾಯುದ್ಧ' ಎಂದೂ ಕರೆಯುತ್ತಾರೆ."
        ),
        McqQuestion(
            id = "mcq_kan_14", subjectId = SubjectId.KANNADA, chapterId = "kan_16",
            topic = "ಪದ್ಯ: ಕೆಮ್ಮನೆ ಮೀಸೆವೊತ್ತನೇ", difficulty = DifficultyLevel.EASY,
            question = "ಕನ್ನಡದ 'ಆದಿಕವಿ' ಎಂದು ಯಾರನ್ನು ಕರೆಯಲಾಗುತ್ತದೆ?",
            options = listOf("ರನ್ನ", "ಪಂಪ", "ಪೊನ್ನ", "ಜನ್ನ"),
            correctIndex = 1,
            explanation = "ಪಂಪನನ್ನು ಕನ್ನಡದ 'ಆದಿಕವಿ' ಎಂದು ಗೌರವಿಸಲಾಗುತ್ತದೆ."
        ),
        McqQuestion(
            id = "mcq_kan_15", subjectId = SubjectId.KANNADA, chapterId = "kan_18",
            topic = "ವ್ಯಾಕರಣ: ಸಂಧಿ", difficulty = DifficultyLevel.EASY,
            question = "'ದೇವಾಲಯ' ಪದವು ಯಾವ ಸಂಧಿಗೆ ಉದಾಹರಣೆಯಾಗಿದೆ?",
            options = listOf("ಗುಣಸಂಧಿ", "ಸವರ್ಣದೀರ್ಘ ಸಂಧಿ", "ಲೋಪಸಂಧಿ", "ಆದೇಶಸಂಧಿ"),
            correctIndex = 1,
            explanation = "ದೇವ + ಆಲಯ = ದೇವಾಲಯ (ಅ + ಆ = ಆ) — ಸವರ್ಣದೀರ್ಘ ಸಂಧಿ.",
            pyqYear = 2023
        ),
        McqQuestion(
            id = "mcq_kan_16", subjectId = SubjectId.KANNADA, chapterId = "kan_18",
            topic = "ವ್ಯಾಕರಣ: ಸಂಧಿ", difficulty = DifficultyLevel.MEDIUM,
            question = "'ಮಳೆಗಾಲ' ಪದದಲ್ಲಿ ನಡೆದಿರುವ ಸಂಧಿ ಯಾವುದು?",
            options = listOf("ಲೋಪಸಂಧಿ", "ಆಗಮಸಂಧಿ", "ಆದೇಶಸಂಧಿ", "ವೃದ್ಧಿಸಂಧಿ"),
            correctIndex = 2,
            explanation = "ಮಳೆ + ಕಾಲ = ಮಳೆಗಾಲ; 'ಕ'ಕಾರಕ್ಕೆ 'ಗ'ಕಾರ ಆದೇಶವಾಗಿ ಬಂದಿರುವುದರಿಂದ ಆದೇಶಸಂಧಿ."
        ),
        McqQuestion(
            id = "mcq_kan_17", subjectId = SubjectId.KANNADA, chapterId = "kan_18",
            topic = "ವ್ಯಾಕರಣ: ಸಮಾಸ", difficulty = DifficultyLevel.MEDIUM,
            question = "'ಮುಕ್ಕಣ್ಣು' ಪದವು ಯಾವ ಸಮಾಸಕ್ಕೆ ಉದಾಹರಣೆಯಾಗಿದೆ?",
            options = listOf("ತತ್ಪುರುಷ ಸಮಾಸ", "ದ್ವಿಗು ಸಮಾಸ", "ದ್ವಂದ್ವ ಸಮಾಸ", "ಕ್ರಿಯಾಸಮಾಸ"),
            correctIndex = 1,
            explanation = "ಮೂರು + ಕಣ್ಣು = ಮುಕ್ಕಣ್ಣು; ಪೂರ್ವಪದವು ಸಂಖ್ಯಾವಾಚಕವಾಗಿರುವುದರಿಂದ ದ್ವಿಗು ಸಮಾಸ."
        ),
        McqQuestion(
            id = "mcq_kan_18", subjectId = SubjectId.KANNADA, chapterId = "kan_18",
            topic = "ವ್ಯಾಕರಣ: ತತ್ಸಮ-ತದ್ಭವ", difficulty = DifficultyLevel.EASY,
            question = "'ವಿದ್ಯೆ' ಪದದ ತದ್ಭವ ರೂಪ ಯಾವುದು?",
            options = listOf("ವಿಧ್ಯೆ", "ಬಿಜ್ಜೆ", "ವಿದ್ಯಾ", "ಬುದ್ಧಿ"),
            correctIndex = 1,
            explanation = "'ವಿದ್ಯೆ' (ತತ್ಸಮ) ಪದದ ತದ್ಭವ ರೂಪ 'ಬಿಜ್ಜೆ'."
        ),
        McqQuestion(
            id = "mcq_kan_19", subjectId = SubjectId.KANNADA, chapterId = "kan_18",
            topic = "ವ್ಯಾಕರಣ: ಛಂದಸ್ಸು", difficulty = DifficultyLevel.DIFFICULT,
            question = "ಭಾಮಿನಿ ಷಟ್ಪದಿಯ 1, 2, 4 ಮತ್ತು 5ನೇ ಸಾಲುಗಳಲ್ಲಿ ಎಷ್ಟು ಮಾತ್ರೆಗಳಿರುತ್ತವೆ?",
            options = listOf("12 ಮಾತ್ರೆಗಳು", "14 ಮಾತ್ರೆಗಳು", "16 ಮಾತ್ರೆಗಳು", "20 ಮಾತ್ರೆಗಳು"),
            correctIndex = 1,
            explanation = "ಭಾಮಿನಿ ಷಟ್ಪದಿಯ 1, 2, 4, 5ನೇ ಸಾಲುಗಳಲ್ಲಿ 3+4+3+4 = 14 ಮಾತ್ರೆಗಳಿರುತ್ತವೆ.",
            pyqYear = 2025
        ),
        McqQuestion(
            id = "mcq_kan_20", subjectId = SubjectId.KANNADA, chapterId = "kan_18",
            topic = "ವ್ಯಾಕರಣ: ಅಲಂಕಾರ", difficulty = DifficultyLevel.MEDIUM,
            question = "'ಭೀಮನು ಸಿಂಹದಂತೆ ಘರ್ಜಿಸಿದನು' — ಈ ವಾಕ್ಯದಲ್ಲಿರುವ ಅಲಂಕಾರ ಯಾವುದು?",
            options = listOf("ರೂಪಕಾಲಂಕಾರ", "ಉಪಮಾಲಂಕಾರ", "ಉತ್ಪ್ರೇಕ್ಷಾಲಂಕಾರ", "ಶ್ಲೇಷಾಲಂಕಾರ"),
            correctIndex = 1,
            explanation = "'ಅಂತೆ' ಎಂಬ ಉಪಮಾವಾಚಕ ಪದದಿಂದ ಭೀಮನನ್ನು ಸಿಂಹಕ್ಕೆ ಹೋಲಿಸಿರುವುದರಿಂದ ಉಪಮಾಲಂಕಾರ."
        ),

        // ==================== HINDI (20 MCQs — Mapped to Verified 2026–27 Ch 1–21) ====================
        McqQuestion(
            id = "mcq_hin_01", subjectId = SubjectId.HINDI, chapterId = "hin_01",
            topic = "पद्य: मातृभूमि", difficulty = DifficultyLevel.EASY,
            question = "'मातृभूमि' कविता के कवि कौन हैं?",
            options = listOf("तुलसीदास", "भगवतीचरण वर्मा", "रामधारी सिंह दिनकर", "मैथिलीशरण गुप्त"),
            correctIndex = 1,
            explanation = "'मातृभूमि' कविता के रचयिता भगवतीचरण वर्मा हैं।"
        ),
        McqQuestion(
            id = "mcq_hin_02", subjectId = SubjectId.HINDI, chapterId = "hin_02",
            topic = "गद्य: कश्मीरी सेब", difficulty = DifficultyLevel.EASY,
            question = "'कश्मीरी सेब' पाठ के लेखक कौन हैं?",
            options = listOf("प्रेमचंद", "महादेवी वर्मा", "हरिशंकर परसाई", "विष्णु प्रभाकर"),
            correctIndex = 0,
            explanation = "कश्मीरी सेब कहानी उपन्यास सम्राट मुंशी प्रेमचंद द्वारा रचित है।",
            pyqYear = 2024
        ),
        McqQuestion(
            id = "mcq_hin_03", subjectId = SubjectId.HINDI, chapterId = "hin_03",
            topic = "गद्य: गिल्लू", difficulty = DifficultyLevel.EASY,
            question = "गिल्लू का सबसे प्रिय खाद्य क्या था?",
            options = listOf("बादाम", "काजू", "बिस्कुट", "अंगूर"),
            correctIndex = 1,
            explanation = "गिल्लू को काजू बहुत पसंद था; कई दिन काजू न मिलने पर वह अन्य खाने की चीजें फेंक देता था।"
        ),
        McqQuestion(
            id = "mcq_hin_04", subjectId = SubjectId.HINDI, chapterId = "hin_04",
            topic = "पद्य: अभिनव मनुष्य", difficulty = DifficultyLevel.MEDIUM,
            question = "'अभिनव मनुष्य' कविता के रचयिता कौन हैं?",
            options = listOf("सूरदास", "रामधारी सिंह 'दिनकर'", "सोहनलाल द्विवेदी", "सियारामशरण गुप्त"),
            correctIndex = 1,
            explanation = "राष्ट्रकवि रामधारी सिंह 'दिनकर' ने 'अभिनव मनुष्य' कविता लिखी है।"
        ),
        McqQuestion(
            id = "mcq_hin_05", subjectId = SubjectId.HINDI, chapterId = "hin_05",
            topic = "गद्य: मेरा बचपन", difficulty = DifficultyLevel.EASY,
            question = "डॉ. ए.पी.जे. अब्दुल कलाम का जन्म कहाँ हुआ था?",
            options = listOf("मदुरै", "रामेश्वरम", "चेन्नई", "बेंगलुरु"),
            correctIndex = 1,
            explanation = "डॉ. कलाम का जन्म तमिलनाडु के रामेश्वरम कस्बे में हुआ था।"
        ),
        McqQuestion(
            id = "mcq_hin_06", subjectId = SubjectId.HINDI, chapterId = "hin_06",
            topic = "एकांकी: बसंत की सच्चाई", difficulty = DifficultyLevel.MEDIUM,
            question = "'बसंत की सच्चाई' एकांकी के लेखक कौन हैं?",
            options = listOf("जगतराम आर्य", "विष्णु प्रभाकर", "प्रेमचंद", "गुणाकर मुले"),
            correctIndex = 1,
            explanation = "विष्णु प्रभाकर ने गरीब स्वाभिमानी बालक बसंत पर यह एकांकी लिखा है।"
        ),
        McqQuestion(
            id = "mcq_hin_07", subjectId = SubjectId.HINDI, chapterId = "hin_07",
            topic = "पद्य: तुलसी के दोहे", difficulty = DifficultyLevel.MEDIUM,
            question = "तुलसीदास के अनुसार मुखिया को किसके समान होना चाहिए?",
            options = listOf("हाथ के समान", "आँख के समान", "मुख के समान", "पैर के समान"),
            correctIndex = 2,
            explanation = "'मुखिया मुख सो चाहिए, खान-पान को एक' — जो सब अंगों का समान पालन करे।",
            pyqYear = 2023
        ),
        McqQuestion(
            id = "mcq_hin_08", subjectId = SubjectId.HINDI, chapterId = "hin_09",
            topic = "व्यंग्य: ईमानदारों के सम्मेलन", difficulty = DifficultyLevel.EASY,
            question = "'ईमानदारों के सम्मेलन में' व्यंग्य के लेखक कौन हैं?",
            options = listOf("हरिशंकर परसाई", "प्रेमचंद", "महादेवी वर्मा", "डॉ. विजया गुप्ता"),
            correctIndex = 0,
            explanation = "प्रसिद्ध व्यंग्यकार हरिशंकर परसाई ने कथनी-करनी के अंतर पर यह व्यंग्य लिखा है।"
        ),
        McqQuestion(
            id = "mcq_hin_09", subjectId = SubjectId.HINDI, chapterId = "hin_10",
            topic = "गद्य: पहला मकान", difficulty = DifficultyLevel.MEDIUM,
            question = "दुनिया का पहला मकान बनाने में लालभाई-कालाभाई ने खंभे गाड़ना किस पशु से सीखा?",
            options = listOf("साँप", "हाथी", "भैंस", "मछली"),
            correctIndex = 1,
            explanation = "हाथी के मजबूत पैरों से उन्होंने मोटे लकड़ी के खंभे गाड़ना सीखा।"
        ),
        McqQuestion(
            id = "mcq_hin_10", subjectId = SubjectId.HINDI, chapterId = "hin_11",
            topic = "पद्य: समय की पहचान", difficulty = DifficultyLevel.EASY,
            question = "कवि सियारामशरण गुप्त के अनुसार किसके लिए सदा सुसमय बना रहता है?",
            options = listOf("आलसी के लिए", "उद्योगी के लिए", "धनी के लिए", "राजा के लिए"),
            correctIndex = 1,
            explanation = "परिश्रमी (उद्योगी) व्यक्ति के लिए हर क्षण सुअवसर होता है।"
        ),
        McqQuestion(
            id = "mcq_hin_11", subjectId = SubjectId.HINDI, chapterId = "hin_13",
            topic = "जीवनी: बछेंद्री पाल", difficulty = DifficultyLevel.EASY,
            question = "माउंट एवरेस्ट शिखर पर पहुँचने वाली प्रथम भारतीय महिला कौन हैं?",
            options = listOf("संतोष यादव", "बछेंद्री पाल", "अरुणिमा सिन्हा", "कल्पना चावला"),
            correctIndex = 1,
            explanation = "बछेंद्री पाल ने 23 मई 1984 को माउंट एवरेस्ट पर तिरंगा फहराया।"
        ),
        McqQuestion(
            id = "mcq_hin_12", subjectId = SubjectId.HINDI, chapterId = "hin_14",
            topic = "पद्य: सूर-श्याम", difficulty = DifficultyLevel.MEDIUM,
            question = "'सूर-श्याम' पद में बालकृष्ण माता यशोदा से किसकी शिकायत करते हैं?",
            options = listOf("सुदामा की", "बलराम (दाऊ) की", "नंद बाबा की", "ग्वालों की"),
            correctIndex = 1,
            explanation = "बालकृष्ण कहते हैं — 'मैया मोहि दाऊ बहुत खिझायो'।"
        ),
        McqQuestion(
            id = "mcq_hin_13", subjectId = SubjectId.HINDI, chapterId = "hin_15",
            topic = "गद्य: कर्नाटक संपदा", difficulty = DifficultyLevel.EASY,
            question = "विश्वप्रसिद्ध 'गोलगुंबज' कर्नाटक के किस नगर में स्थित है?",
            options = listOf("मैसूर", "बीजापुर (विजयपुरा)", "हम्पी", "मंगलुरु"),
            correctIndex = 1,
            explanation = "गोलगुंबज विजयपुरा (बीजापुर) की विश्वप्रसिद्ध वास्तुकला धरोहर है।"
        ),
        McqQuestion(
            id = "mcq_hin_14", subjectId = SubjectId.HINDI, chapterId = "hin_17",
            topic = "पद्य: कोशिश करनेवालों की", difficulty = DifficultyLevel.EASY,
            question = "'लहरों से डरकर ____ पार नहीं होती।' सही शब्द चुनिए:",
            options = listOf("नदी", "नौका", "हवा", "चींटी"),
            correctIndex = 1,
            explanation = "सोहनलाल द्विवेदी की प्रसिद्ध पंक्ति: 'लहरों से डरकर नौका पार नहीं होती'।"
        ),
        McqQuestion(
            id = "mcq_hin_15", subjectId = SubjectId.HINDI, chapterId = "hin_18",
            topic = "पूरक वाचन: शनि ग्रह", difficulty = DifficultyLevel.MEDIUM,
            question = "शनि ग्रह का सबसे बड़ा उपग्रह कौन-सा है?",
            options = listOf("चंद्रमा", "टाइटन", "फोबोस", "यूरोपा"),
            correctIndex = 1,
            explanation = "टाइटन शनि ग्रह का सबसे बड़ा उपग्रह है।"
        ),
        McqQuestion(
            id = "mcq_hin_16", subjectId = SubjectId.HINDI, chapterId = "hin_21",
            topic = "व्याकरण: समास", difficulty = DifficultyLevel.MEDIUM,
            question = "'माता-पिता' शब्द में कौन-सा समास है?",
            options = listOf("द्विगु समास", "द्वंद्व समास", "तत्पुरुष समास", "अव्ययीभाव समास"),
            correctIndex = 1,
            explanation = "'माता और पिता' — दोनों पद प्रधान होने के कारण द्वंद्व समास है।"
        ),
        McqQuestion(
            id = "mcq_hin_17", subjectId = SubjectId.HINDI, chapterId = "hin_21",
            topic = "व्याकरण: विलोम शब्द", difficulty = DifficultyLevel.EASY,
            question = "'उन्नति' शब्द का सही विलोम शब्द क्या है?",
            options = listOf("प्रगति", "अवनति", "विजय", "सुगति"),
            correctIndex = 1,
            explanation = "'उन्नति' (आगे बढ़ना) का विलोम शब्द 'अवनति' (गिरावट) है।"
        ),
        McqQuestion(
            id = "mcq_hin_18", subjectId = SubjectId.HINDI, chapterId = "hin_21",
            topic = "व्याकरण: उपसर्ग", difficulty = DifficultyLevel.MEDIUM,
            question = "'विज्ञान' शब्द में प्रयुक्त उपसर्ग कौन-सा है?",
            options = listOf("विज्ञ", "वि", "ज्ञान", "आन"),
            correctIndex = 1,
            explanation = "वि (उपसर्ग) + ज्ञान (मूल शब्द) = विज्ञान।"
        ),
        McqQuestion(
            id = "mcq_hin_19", subjectId = SubjectId.HINDI, chapterId = "hin_21",
            topic = "व्याकरण: मुहावरे", difficulty = DifficultyLevel.EASY,
            question = "'नौ दो ग्यारह होना' मुहावरे का सही अर्थ है:",
            options = listOf("गिनती करना", "भाग जाना", "गुस्सा होना", "मित्र बनना"),
            correctIndex = 1,
            explanation = "'नौ दो ग्यारह होना' का अर्थ 'तुरंत भाग जाना' होता है।"
        ),
        McqQuestion(
            id = "mcq_hin_20", subjectId = SubjectId.HINDI, chapterId = "hin_21",
            topic = "व्याकरण: संधि", difficulty = DifficultyLevel.DIFFICULT,
            question = "'हिमालय' शब्द का सही संधि-विच्छेद है:",
            options = listOf("हिमा + लय", "हिम + आलय", "हि + मालय", "हिम + अलय"),
            correctIndex = 1,
            explanation = "हिम + आलय = हिमालय (दीर्घ स्वर संधि: अ + आ = आ)।"
        )
    )
}
