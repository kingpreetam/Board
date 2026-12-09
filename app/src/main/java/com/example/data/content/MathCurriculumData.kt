package com.example.data.content

import com.example.data.model.ChapterContent
import com.example.data.model.DefinitionItem
import com.example.data.model.DifficultyLevel
import com.example.data.model.LbaMaterial
import com.example.data.model.LbaQuestionItem
import com.example.data.model.SubjectId
import com.example.data.model.SubjectiveQuestion

object MathCurriculumData {

    private const val EDITION_PART_1 = "KTBS SSLC 2026–27 • Mathematics Part 1"
    private const val EDITION_PART_2 = "KTBS SSLC 2026–27 • Mathematics Part 2"

    val chapters: List<ChapterContent> = listOf(
        ChapterContent(
            id = "math_01",
            subjectId = SubjectId.MATHEMATICS,
            chapterNumber = 1,
            unitGroup = "Part 1 • Number System",
            title = "Real Numbers",
            overview = "Fundamental Theorem of Arithmetic, prime factorization for HCF and LCM, and proof of irrationality of √2, √3, √5.",
            detailedExplanation = "Under the rationalized KTBS/NCERT 2026–27 SSLC Mathematics syllabus, Real Numbers centres on the Fundamental Theorem of Arithmetic: every composite number can be expressed uniquely as a product of primes, apart from the order of factors. Using prime factorisation, HCF is the product of the smallest power of each common prime factor, while LCM is the product of the greatest power of each prime factor involved. For any two positive integers a and b, HCF(a, b) × LCM(a, b) = a × b. Students also prove that √2, √3, √5, and combinations like 3 + 2√5 are irrational by proof by contradiction.",
            definitions = listOf(
                DefinitionItem("Fundamental Theorem of Arithmetic", "Every composite number can be factorised as a product of primes in a unique way, ignoring the order of prime factors."),
                DefinitionItem("Prime Factorisation", "Expressing a positive integer greater than 1 as a product of prime numbers."),
                DefinitionItem("Irrational Number", "A real number that cannot be expressed in the form p/q where p and q are coprime integers and q ≠ 0.")
            ),
            formulasOrGrammar = listOf(
                "HCF(a, b) × LCM(a, b) = a × b (for two positive integers a and b)",
                "If prime p divides a², then p divides a (where a is a positive integer)",
                "Composite number = Product of unique prime powers"
            ),
            revisionNotes = listOf(
                "Note: Euclid's Division Lemma and decimal expansion theorems are excluded in the rationalized 2026–27 syllabus.",
                "HCF(a, b, c) × LCM(a, b, c) ≠ a × b × c in general — the identity holds strictly for two integers.",
                "A number ends with the digit 0 only if its prime factorisation contains both 2 and 5."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_math_01_1",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_01",
                    marks = 2,
                    question = "Find the HCF and LCM of 26 and 91 using prime factorisation and verify HCF × LCM = product of the two numbers.",
                    answer = "26 = 2 × 13; 91 = 7 × 13. HCF = 13; LCM = 2 × 7 × 13 = 182. HCF × LCM = 13 × 182 = 2366, and 26 × 91 = 2366. Verified.",
                    conceptTag = "Prime Factorisation"
                ),
                SubjectiveQuestion(
                    id = "sq_math_01_2",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_01",
                    marks = 3,
                    question = "Prove that √3 is an irrational number.",
                    answer = "Assume √3 = a/b where a, b are coprime integers (b ≠ 0). Squaring gives 3b² = a², so 3 divides a² and hence 3 divides a. Let a = 3c; then 3b² = 9c² ⇒ b² = 3c², so 3 divides b. Thus a and b have common factor 3, contradicting that they are coprime. Hence √3 is irrational.",
                    conceptTag = "Irrationality Proof"
                )
            ),
            practiceExercises = listOf(
                "Express 140 and 3825 as products of their prime factors.",
                "Check whether 6ⁿ can end with the digit 0 for any natural number n.",
                "Prove that 5 - √3 is irrational given that √3 is irrational."
            ),
            textbookEdition = EDITION_PART_1,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 1: Real Numbers",
                learningOutcomes = listOf(
                    "Apply the Fundamental Theorem of Arithmetic to compute HCF and LCM.",
                    "Prove irrationality of square roots of prime numbers using contradiction."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_math_01_1", DifficultyLevel.EASY, "Knowledge", "State the Fundamental Theorem of Arithmetic.", "Every composite number can be expressed uniquely as a product of primes, apart from the order in which the prime factors occur."),
                    LbaQuestionItem("lba_math_01_2", DifficultyLevel.MEDIUM, "Application", "Given HCF(306, 657) = 9, find LCM(306, 657).", "LCM = (306 × 657) / 9 = 34 × 657 = 22338."),
                    LbaQuestionItem("lba_math_01_3", DifficultyLevel.DIFFICULT, "Reasoning", "Explain why 7 × 11 × 13 + 13 is a composite number.", "7 × 11 × 13 + 13 = 13(7 × 11 + 1) = 13 × 78 = 13 × 2 × 3 × 13. Since it has prime factors other than 1 and itself, it is composite.")
                ),
                formativeActivity = "Construct factor trees for 156, 5005, and 7429 and verify their uniqueness."
            )
        ),
        ChapterContent(
            id = "math_02",
            subjectId = SubjectId.MATHEMATICS,
            chapterNumber = 2,
            unitGroup = "Part 1 • Algebra",
            title = "Polynomials",
            overview = "Geometrical meaning of zeroes of a polynomial and relationship between zeroes and coefficients of quadratic polynomials.",
            detailedExplanation = "A polynomial p(x) of degree n has at most n real zeroes. Geometrically, the zeroes of y = p(x) are the x-coordinates of the points where the graph intersects the x-axis. For a quadratic polynomial p(x) = ax² + bx + c (a ≠ 0) with zeroes α and β, the sum of zeroes α + β = -b/a and product of zeroes αβ = c/a. Conversely, a quadratic polynomial with given sum S and product P is k[x² - Sx + P]. (Note: Division Algorithm for polynomials is omitted in the rationalized 2026–27 KTBS edition.)",
            definitions = listOf(
                DefinitionItem("Zero of a Polynomial", "A real number k such that p(k) = 0."),
                DefinitionItem("Degree of a Polynomial", "The highest power of the variable x in p(x)."),
                DefinitionItem("Quadratic Polynomial", "A polynomial of degree 2 of the form ax² + bx + c where a ≠ 0.")
            ),
            formulasOrGrammar = listOf(
                "Sum of zeroes: α + β = -b / a",
                "Product of zeroes: αβ = c / a",
                "Quadratic polynomial from zeroes: p(x) = k[x² - (α + β)x + αβ]",
                "Number of zeroes = number of x-axis intersections of y = p(x)"
            ),
            revisionNotes = listOf(
                "A parabola opens upward if a > 0 and downward if a < 0.",
                "If a graph touches the x-axis at 1 point without crossing, the quadratic has two equal real zeroes.",
                "Always verify α + β = -b/a and αβ = c/a after finding zeroes by splitting the middle term."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_math_02_1",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_02",
                    marks = 2,
                    question = "Find the zeroes of the quadratic polynomial x² + 7x + 10 and verify the relationship between zeroes and coefficients.",
                    answer = "x² + 7x + 10 = (x + 2)(x + 5) ⇒ zeroes are α = -2, β = -5. Sum α + β = -7 = -7/1 = -b/a. Product αβ = 10 = 10/1 = c/a.",
                    conceptTag = "Zeroes & Coefficients"
                ),
                SubjectiveQuestion(
                    id = "sq_math_02_2",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_02",
                    marks = 2,
                    question = "Find a quadratic polynomial whose sum and product of zeroes are -3 and 2 respectively.",
                    answer = "p(x) = x² - (sum)x + product = x² - (-3)x + 2 = x² + 3x + 2.",
                    conceptTag = "Forming Polynomials"
                )
            ),
            practiceExercises = listOf(
                "Find the zeroes of 6x² - 3 - 7x and verify the coefficient relations.",
                "Write a quadratic polynomial whose zeroes have sum 1/4 and product -1.",
                "If α and β are zeroes of x² - 5x + 6, find the value of α² + β²."
            ),
            textbookEdition = EDITION_PART_1,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 2: Polynomials",
                learningOutcomes = listOf(
                    "Identify the number of zeroes of y = p(x) from its graph.",
                    "Derive and verify the sum and product relations of quadratic zeroes."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_math_02_1", DifficultyLevel.EASY, "Understanding", "How many zeroes does a polynomial whose graph cuts the x-axis at 3 distinct points have?", "3 real zeroes."),
                    LbaQuestionItem("lba_math_02_2", DifficultyLevel.MEDIUM, "Application", "Find the zeroes of t² - 15.", "t² - 15 = (t - √15)(t + √15) ⇒ t = √15 and t = -√15."),
                    LbaQuestionItem("lba_math_02_3", DifficultyLevel.DIFFICULT, "Analysis", "If one zero of p(x) = (k - 1)x² + kx + 1 is -3, find k.", "p(-3) = 0 ⇒ 9(k - 1) - 3k + 1 = 0 ⇒ 6k - 8 = 0 ⇒ k = 4/3.")
                ),
                formativeActivity = "Plot y = x² - 3x - 4 on graph paper and read its zeroes directly from x-axis intercepts."
            )
        ),
        ChapterContent(
            id = "math_03",
            subjectId = SubjectId.MATHEMATICS,
            chapterNumber = 3,
            unitGroup = "Part 1 • Algebra",
            title = "Pair of Linear Equations in Two Variables",
            overview = "Graphical representation, consistency ratio conditions, substitution method, and elimination method.",
            detailedExplanation = "A pair of linear equations a₁x + b₁y + c₁ = 0 and a₂x + b₂y + c₂ = 0 represents two straight lines in the Cartesian plane. By comparing coefficient ratios a₁/a₂, b₁/b₂, and c₁/c₂, we determine whether lines intersect (unique solution, consistent), coincide (infinitely many solutions, dependent consistent), or are parallel (no solution, inconsistent). Algebraic solutions are obtained using Substitution or Elimination. (Cross-multiplication and reducible equations are omitted in the 2026–27 rationalized edition.)",
            definitions = listOf(
                DefinitionItem("Consistent System", "A pair of linear equations that has at least one solution (intersecting or coincident lines)."),
                DefinitionItem("Inconsistent System", "A pair of linear equations having no solution (parallel lines).")
            ),
            formulasOrGrammar = listOf(
                "Intersecting (Unique solution): a₁/a₂ ≠ b₁/b₂",
                "Coincident (Infinitely many solutions): a₁/a₂ = b₁/b₂ = c₁/c₂",
                "Parallel (No solution): a₁/a₂ = b₁/b₂ ≠ c₁/c₂"
            ),
            revisionNotes = listOf(
                "Graphical solution (4 marks) is a staple question in KSEAB SSLC board exams — label both axes, scale, and intersection point clearly.",
                "Always verify your (x, y) solution by substituting back into both original equations."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_math_03_1",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_03",
                    marks = 2,
                    question = "Solve by elimination method: 2x + y = 8 and x - y = 1.",
                    answer = "Adding both equations: 3x = 9 ⇒ x = 3. Substituting in 2(3) + y = 8 ⇒ y = 2. Solution: (3, 2).",
                    conceptTag = "Elimination Method"
                ),
                SubjectiveQuestion(
                    id = "sq_math_03_2",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_03",
                    marks = 4,
                    question = "Solve graphically: x + y = 5 and 2x - y = 4.",
                    answer = "For x + y = 5: points (0,5), (5,0), (3,2). For 2x - y = 4: points (0,-4), (2,0), (3,2). Both lines intersect at (3, 2), hence x = 3, y = 2.",
                    conceptTag = "Graphical Solution"
                )
            ),
            practiceExercises = listOf(
                "Find k for which kx + 3y = k - 3 and 12x + ky = k have infinitely many solutions.",
                "Solve 3x + 4y = 10 and 2x - 2y = 2 using substitution."
            ),
            textbookEdition = EDITION_PART_1,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 3: Pair of Linear Equations",
                learningOutcomes = listOf(
                    "Classify linear systems as intersecting, coincident, or parallel via ratio comparison.",
                    "Solve real-life word problems using substitution, elimination, and graphical methods."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_math_03_1", DifficultyLevel.EASY, "Knowledge", "Write the condition for a pair of linear equations to have a unique solution.", "a₁/a₂ ≠ b₁/b₂."),
                    LbaQuestionItem("lba_math_03_2", DifficultyLevel.MEDIUM, "Application", "For what value of p are lines 3x - y - 5 = 0 and 6x - 2y - p = 0 parallel?", "3/6 = -1/-2 ≠ -5/-p ⇒ 1/2 ≠ 5/p ⇒ p ≠ 10."),
                    LbaQuestionItem("lba_math_03_3", DifficultyLevel.DIFFICULT, "Problem Solving", "The sum of two numbers is 27 and their difference is 5. Find the numbers.", "x + y = 27 and x - y = 5 ⇒ 2x = 32 ⇒ x = 16, y = 11.")
                ),
                formativeActivity = "Plot two intersecting lines on 1cm grid paper and cross-check the coordinates algebraically."
            )
        ),
        ChapterContent(
            id = "math_04",
            subjectId = SubjectId.MATHEMATICS,
            chapterNumber = 4,
            unitGroup = "Part 1 • Algebra",
            title = "Quadratic Equations",
            overview = "Standard form ax² + bx + c = 0, factorisation, quadratic formula, and discriminant analysis of roots.",
            detailedExplanation = "A quadratic equation in x has standard form ax² + bx + c = 0 (a ≠ 0). Roots are found via factorisation or the quadratic formula x = [-b ± √(b² - 4ac)] / (2a). The discriminant D = b² - 4ac decides the nature of roots: D > 0 gives two distinct real roots, D = 0 gives two equal real roots, and D < 0 means no real roots. (Completing the square is omitted in the rationalized 2026–27 edition.)",
            definitions = listOf(
                DefinitionItem("Discriminant (D)", "The expression b² - 4ac that determines the nature of roots of ax² + bx + c = 0."),
                DefinitionItem("Roots of Equation", "Values of x satisfying ax² + bx + c = 0.")
            ),
            formulasOrGrammar = listOf(
                "Quadratic Formula: x = (-b ± √(b² - 4ac)) / 2a",
                "Discriminant: D = b² - 4ac",
                "D > 0 ⇒ 2 distinct real roots; D = 0 ⇒ 2 equal real roots; D < 0 ⇒ No real roots"
            ),
            revisionNotes = listOf(
                "Always rewrite the equation in standard form ax² + bx + c = 0 before identifying a, b, c with signs.",
                "Reject physically impossible roots (such as negative speed or negative length) in word problems."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_math_04_1",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_04",
                    marks = 2,
                    question = "Find the discriminant of 2x² - 4x + 3 = 0 and state the nature of its roots.",
                    answer = "a = 2, b = -4, c = 3. D = (-4)² - 4(2)(3) = 16 - 24 = -8 < 0. Hence, the equation has no real roots.",
                    conceptTag = "Discriminant"
                ),
                SubjectiveQuestion(
                    id = "sq_math_04_2",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_04",
                    marks = 3,
                    question = "Find the value of k for which 2x² + kx + 3 = 0 has two equal real roots.",
                    answer = "For equal roots, D = 0 ⇒ k² - 4(2)(3) = 0 ⇒ k² = 24 ⇒ k = ±2√6.",
                    conceptTag = "Nature of Roots"
                )
            ),
            practiceExercises = listOf(
                "Solve 2x² + x - 6 = 0 using factorisation and verify with the quadratic formula.",
                "A train travels 360 km at uniform speed; if speed were 5 km/h more it would take 1 hour less. Find the speed."
            ),
            textbookEdition = EDITION_PART_1,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 4: Quadratic Equations",
                learningOutcomes = listOf(
                    "Solve quadratic equations by factorisation and the quadratic formula.",
                    "Determine the nature of roots using discriminant D = b² - 4ac."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_math_04_1", DifficultyLevel.EASY, "Knowledge", "Write the standard form of a quadratic equation.", "ax² + bx + c = 0, where a, b, c are real numbers and a ≠ 0."),
                    LbaQuestionItem("lba_math_04_2", DifficultyLevel.MEDIUM, "Application", "Solve x² - 3x - 10 = 0 by factorisation.", "(x - 5)(x + 2) = 0 ⇒ x = 5 or x = -2."),
                    LbaQuestionItem("lba_math_04_3", DifficultyLevel.DIFFICULT, "Reasoning", "Find two consecutive positive integers whose sum of squares is 365.", "x² + (x + 1)² = 365 ⇒ x² + x - 182 = 0 ⇒ (x + 14)(x - 13) = 0 ⇒ integers are 13 and 14.")
                ),
                formativeActivity = "Compare root outcomes for D > 0, D = 0, and D < 0 using three self-created equations."
            )
        ),
        ChapterContent(
            id = "math_05",
            subjectId = SubjectId.MATHEMATICS,
            chapterNumber = 5,
            unitGroup = "Part 1 • Algebra",
            title = "Arithmetic Progressions",
            overview = "Sequences with constant common difference, nth term formula aₙ, and sum of first n terms Sₙ.",
            detailedExplanation = "An Arithmetic Progression (AP) is a list of numbers in which each term is obtained by adding a fixed number d (common difference) to the preceding term. With first term a and common difference d, the nth term is aₙ = a + (n - 1)d. The sum of the first n terms is Sₙ = (n/2)[2a + (n - 1)d] or Sₙ = (n/2)(a + l) when the last term l is known. Also aₙ = Sₙ - Sₙ₋₁.",
            definitions = listOf(
                DefinitionItem("Arithmetic Progression (AP)", "A sequence a, a+d, a+2d, ... where consecutive terms differ by a constant d."),
                DefinitionItem("Common Difference (d)", "Fixed difference d = aₙ₊₁ - aₙ, which may be positive, negative, or zero.")
            ),
            formulasOrGrammar = listOf(
                "nth term: aₙ = a + (n - 1)d",
                "Sum of first n terms: Sₙ = (n / 2) [2a + (n - 1)d]",
                "Sum using last term l: Sₙ = (n / 2)(a + l)",
                "Sum of first n natural numbers: Sₙ = n(n + 1) / 2"
            ),
            revisionNotes = listOf(
                "Check at least two consecutive differences (a₂ - a₁ and a₃ - a₂) before concluding a list is an AP.",
                "Three terms in AP are conveniently chosen as (a - d), a, (a + d) when their sum is given."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_math_05_1",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_05",
                    marks = 2,
                    question = "Find the 20th term of the AP: 3, 8, 13, 18, ...",
                    answer = "a = 3, d = 5, n = 20. a₂₀ = 3 + (20 - 1)(5) = 3 + 95 = 98.",
                    conceptTag = "nth Term"
                ),
                SubjectiveQuestion(
                    id = "sq_math_05_2",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_05",
                    marks = 3,
                    question = "Find the sum of the first 22 terms of the AP: 8, 3, -2, ...",
                    answer = "a = 8, d = -5, n = 22. S₂₂ = (22/2)[2(8) + 21(-5)] = 11[16 - 105] = 11(-89) = -979.",
                    conceptTag = "Sum of AP"
                )
            ),
            practiceExercises = listOf(
                "How many 2-digit numbers are divisible by 3?",
                "Find the 11th term from the end of the AP: 10, 7, 4, ..., -62."
            ),
            textbookEdition = EDITION_PART_1,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 5: Arithmetic Progressions",
                learningOutcomes = listOf(
                    "Identify APs and compute any term using aₙ = a + (n - 1)d.",
                    "Compute finite series sums using Sₙ formulas in real-world savings and seating contexts."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_math_05_1", DifficultyLevel.EASY, "Knowledge", "Find the common difference of the AP: 10, 6, 2, -2, ...", "d = 6 - 10 = -4."),
                    LbaQuestionItem("lba_math_05_2", DifficultyLevel.MEDIUM, "Application", "Which term of the AP 21, 18, 15, ... is -81?", "-81 = 21 + (n - 1)(-3) ⇒ -102 = -3(n - 1) ⇒ n - 1 = 34 ⇒ n = 35th term."),
                    LbaQuestionItem("lba_math_05_3", DifficultyLevel.DIFFICULT, "Application", "Find the sum of the first 40 positive integers divisible by 6.", "AP is 6, 12, 18, ... with a = 6, d = 6, n = 40. S₄₀ = 20[12 + 39(6)] = 20 × 246 = 4920.")
                ),
                formativeActivity = "Model a monthly recurring savings plan increasing by ₹50 per month and compute the 12-month total."
            )
        ),
        ChapterContent(
            id = "math_06",
            subjectId = SubjectId.MATHEMATICS,
            chapterNumber = 6,
            unitGroup = "Part 1 • Geometry",
            title = "Triangles",
            overview = "Similarity of triangles, Basic Proportionality Theorem (Thales Theorem), and AAA, SSS, SAS similarity criteria.",
            detailedExplanation = "Two triangles are similar if their corresponding angles are equal and corresponding sides are in the same ratio. The Basic Proportionality Theorem (Thales Theorem) states that a line drawn parallel to one side of a triangle divides the other two sides in the same ratio. Similarity is established using AAA (or AA), SSS, and SAS criteria. (Note: Areas of Similar Triangles and Pythagoras Theorem proofs are omitted in the rationalized 2026–27 KTBS syllabus.)",
            definitions = listOf(
                DefinitionItem("Similar Triangles", "Triangles with equal corresponding angles and proportional corresponding sides."),
                DefinitionItem("Basic Proportionality Theorem (BPT)", "A line parallel to one side of a triangle intersecting the other two sides divides them in the same ratio.")
            ),
            formulasOrGrammar = listOf(
                "BPT: If DE ∥ BC in ΔABC, then AD / DB = AE / EC",
                "Converse of BPT: If AD / DB = AE / EC, then DE ∥ BC",
                "Similarity Criteria: AA / AAA, SSS, SAS"
            ),
            revisionNotes = listOf(
                "The proof of Basic Proportionality Theorem (Thales Theorem) is one of the highest-probability 4/5-mark theorems in KSEAB SSLC exams.",
                "Always write vertices of similar triangles in exact corresponding order (e.g., ΔABC ~ ΔDEF)."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_math_06_1",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_06",
                    marks = 4,
                    question = "State and prove Basic Proportionality Theorem (Thales Theorem).",
                    answer = "Statement: If a line is drawn parallel to one side of a triangle to intersect the other two sides in distinct points, the other two sides are divided in the same ratio. Proof: Join BE, CD and draw DM ⊥ AC, EN ⊥ AB. Compare ar(ΔADE)/ar(ΔBDE) = AD/DB and ar(ΔADE)/ar(ΔCDE) = AE/EC. Since ΔBDE and ΔCDE lie on the same base DE between parallels DE ∥ BC, their areas are equal. Hence AD/DB = AE/EC.",
                    conceptTag = "Thales Theorem"
                ),
                SubjectiveQuestion(
                    id = "sq_math_06_2",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_06",
                    marks = 2,
                    question = "In ΔABC, DE ∥ BC. If AD = 1.5 cm, DB = 3 cm, and AE = 1 cm, find EC.",
                    answer = "By BPT, AD/DB = AE/EC ⇒ 1.5/3 = 1/EC ⇒ EC = 2 cm.",
                    conceptTag = "BPT Application"
                )
            ),
            practiceExercises = listOf(
                "Prove the AAA similarity criterion for two triangles.",
                "A vertical pole of length 6 m casts a shadow 4 m long; at the same time a tower casts a shadow 28 m long. Find the height of the tower."
            ),
            textbookEdition = EDITION_PART_1,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 6: Triangles",
                learningOutcomes = listOf(
                    "State and prove the Basic Proportionality Theorem.",
                    "Apply AA, SAS, and SSS criteria to prove similarity and compute unknown lengths."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_math_06_1", DifficultyLevel.EASY, "Knowledge", "Are all equilateral triangles similar? Give reason.", "Yes, every angle of an equilateral triangle is 60°, so all equilateral triangles are similar by AAA."),
                    LbaQuestionItem("lba_math_06_2", DifficultyLevel.MEDIUM, "Application", "In ΔABC, DE ∥ BC with AD = 2 cm, BD = 6 cm, AE = 3 cm. Find AC.", "EC = (6 × 3)/2 = 9 cm, so AC = AE + EC = 3 + 9 = 12 cm."),
                    LbaQuestionItem("lba_math_06_3", DifficultyLevel.DIFFICULT, "Proof", "Diagonals of trapezium ABCD with AB ∥ DC intersect at O. Show OA/OC = OB/OD.", "In ΔAOB and ΔCOD, ∠OAB = ∠OCD and ∠OBA = ∠ODC (alternate interior angles), so ΔAOB ~ ΔCOD by AA ⇒ OA/OC = OB/OD.")
                ),
                formativeActivity = "Measure shadow lengths of a 1 m stick and your school flagpole to compute the pole height using similar triangles."
            )
        ),
        ChapterContent(
            id = "math_07",
            subjectId = SubjectId.MATHEMATICS,
            chapterNumber = 7,
            unitGroup = "Part 1 • Coordinate Geometry",
            title = "Coordinate Geometry",
            overview = "Distance formula, section formula for internal division, and midpoint formula in the Cartesian plane.",
            detailedExplanation = "Coordinate geometry links algebra and geometry. The distance between P(x₁, y₁) and Q(x₂, y₂) is √[(x₂ - x₁)² + (y₂ - y₁)²]. A point P(x, y) dividing the segment joining A(x₁, y₁) and B(x₂, y₂) internally in ratio m₁ : m₂ has coordinates ((m₁x₂ + m₂x₁)/(m₁ + m₂), (m₁y₂ + m₂y₁)/(m₁ + m₂)). When m₁ = m₂ = 1, we obtain the midpoint formula. (Note: Area of a Triangle formula is omitted in the rationalized 2026–27 KTBS edition.)",
            definitions = listOf(
                DefinitionItem("Distance Formula", "Formula giving the Euclidean length between two points in the XY-plane."),
                DefinitionItem("Section Formula", "Formula finding coordinates of a point dividing a line segment internally in ratio m₁:m₂.")
            ),
            formulasOrGrammar = listOf(
                "Distance: d = √[(x₂ - x₁)² + (y₂ - y₁)²]",
                "Distance from origin: d = √(x² + y²)",
                "Section Formula: ((m₁x₂ + m₂x₁)/(m₁ + m₂), (m₁y₂ + m₂y₁)/(m₁ + m₂))",
                "Midpoint: ((x₁ + x₂)/2, (y₁ + y₂)/2)"
            ),
            revisionNotes = listOf(
                "Points on the x-axis have coordinates (x, 0); points on the y-axis have coordinates (0, y).",
                "To find the ratio in which a point divides AB, assume ratio k : 1 to simplify algebra."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_math_07_1",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_07",
                    marks = 2,
                    question = "Find the distance between A(2, 3) and B(4, 1).",
                    answer = "AB = √[(4 - 2)² + (1 - 3)²] = √(4 + 4) = √8 = 2√2 units.",
                    conceptTag = "Distance Formula"
                ),
                SubjectiveQuestion(
                    id = "sq_math_07_2",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_07",
                    marks = 3,
                    question = "Find the coordinates of the point which divides the join of (-1, 7) and (4, -3) in the ratio 2 : 3.",
                    answer = "x = (2×4 + 3×(-1))/(2 + 3) = 5/5 = 1; y = (2×(-3) + 3×7)/5 = 15/5 = 3. Point is (1, 3).",
                    conceptTag = "Section Formula"
                )
            ),
            practiceExercises = listOf(
                "Find a point on the x-axis equidistant from (2, -5) and (-2, 9).",
                "Find the coordinates of the points of trisection of the segment joining (4, -1) and (-2, -3)."
            ),
            textbookEdition = EDITION_PART_1,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 7: Coordinate Geometry",
                learningOutcomes = listOf(
                    "Compute distances between Cartesian points and classify triangles/quadrilaterals.",
                    "Determine internal division points and midpoints using the section formula."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_math_07_1", DifficultyLevel.EASY, "Knowledge", "Find the distance of point P(3, -4) from the origin.", "OP = √(3² + (-4)²) = √25 = 5 units."),
                    LbaQuestionItem("lba_math_07_2", DifficultyLevel.MEDIUM, "Application", "Find the midpoint of the line segment joining (-5, 7) and (-1, 3).", "((-5 - 1)/2, (7 + 3)/2) = (-3, 5)."),
                    LbaQuestionItem("lba_math_07_3", DifficultyLevel.DIFFICULT, "Application", "Find the ratio in which the y-axis divides the segment joining (5, -6) and (-1, -4).", "On y-axis, x = 0. Taking ratio k:1, (-k + 5)/(k + 1) = 0 ⇒ k = 5. Ratio is 5 : 1.")
                ),
                formativeActivity = "Plot vertices of a parallelogram on graph paper and verify that both diagonals share the exact same midpoint."
            )
        ),
        ChapterContent(
            id = "math_08",
            subjectId = SubjectId.MATHEMATICS,
            chapterNumber = 8,
            unitGroup = "Part 2 • Trigonometry",
            title = "Introduction to Trigonometry",
            overview = "Six trigonometric ratios of an acute angle, standard angles (0°, 30°, 45°, 60°, 90°), and fundamental identities.",
            detailedExplanation = "In a right-angled triangle, the six trigonometric ratios (sin, cos, tan, cosec, sec, cot) relate an acute angle to side ratios. Standard values at 0°, 30°, 45°, 60°, and 90° must be memorised accurately. The three Pythagorean identities are sin²A + cos²A = 1, 1 + tan²A = sec²A, and 1 + cot²A = cosec²A. (Note: Trigonometric ratios of complementary angles are omitted in the 2026–27 rationalized edition.)",
            definitions = listOf(
                DefinitionItem("Sine (sin θ)", "Ratio of Opposite side to Hypotenuse in a right-angled triangle."),
                DefinitionItem("Trigonometric Identity", "An equation involving trigonometric ratios true for all permitted values of the angle.")
            ),
            formulasOrGrammar = listOf(
                "sin θ = Opp/Hyp, cos θ = Adj/Hyp, tan θ = Opp/Adj = sin θ / cos θ",
                "sin²A + cos²A = 1",
                "1 + tan²A = sec²A",
                "1 + cot²A = cosec²A"
            ),
            revisionNotes = listOf(
                "sin θ and cos θ never exceed 1 for acute angles; tan 90° is undefined.",
                "To prove identities, convert all terms to sin and cos when no direct algebraic simplification appears."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_math_08_1",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_08",
                    marks = 2,
                    question = "Evaluate: 2 tan² 45° + cos² 30° - sin² 60°.",
                    answer = "2(1)² + (√3/2)² - (√3/2)² = 2 + 3/4 - 3/4 = 2.",
                    conceptTag = "Standard Values"
                ),
                SubjectiveQuestion(
                    id = "sq_math_08_2",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_08",
                    marks = 3,
                    question = "Prove that (1 + tan² A) / (1 + cot² A) = tan² A.",
                    answer = "LHS = sec²A / cosec²A = (1/cos²A) / (1/sin²A) = sin²A / cos²A = tan²A = RHS.",
                    conceptTag = "Trigonometric Identities"
                )
            ),
            practiceExercises = listOf(
                "If sin A = 3/4, calculate cos A and tan A.",
                "Prove that (sec A + tan A)(1 - sin A) = cos A."
            ),
            textbookEdition = EDITION_PART_2,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 8: Introduction to Trigonometry",
                learningOutcomes = listOf(
                    "Compute trigonometric ratios of acute and standard angles.",
                    "Prove algebraic trigonometric identities using the three fundamental identities."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_math_08_1", DifficultyLevel.EASY, "Knowledge", "Evaluate sin 30° + cos 60°.", "1/2 + 1/2 = 1."),
                    LbaQuestionItem("lba_math_08_2", DifficultyLevel.MEDIUM, "Application", "If 15 cot A = 8, find sin A and sec A.", "cot A = 8/15 ⇒ Hyp = √(8² + 15²) = 17. Hence sin A = 15/17 and sec A = 17/8."),
                    LbaQuestionItem("lba_math_08_3", DifficultyLevel.DIFFICULT, "Proof", "Prove that √[(1 + sin A)/(1 - sin A)] = sec A + tan A.", "Multiply numerator and denominator inside root by (1 + sin A): √[(1 + sin A)² / cos²A] = (1 + sin A)/cos A = sec A + tan A.")
                ),
                formativeActivity = "Construct a rapid reference table of all 6 trigonometric ratios for 0°, 30°, 45°, 60°, and 90°."
            )
        ),
        ChapterContent(
            id = "math_09",
            subjectId = SubjectId.MATHEMATICS,
            chapterNumber = 9,
            unitGroup = "Part 2 • Trigonometry",
            title = "Some Applications of Trigonometry",
            overview = "Heights and distances problems using line of sight, angle of elevation, and angle of depression.",
            detailedExplanation = "Trigonometry allows indirect measurement of heights of towers, buildings, trees, and widths of rivers. The line of sight joins the observer's eye to the viewed object. When looking upward above the horizontal, the angle formed is the angle of elevation; when looking downward below the horizontal, it is the angle of depression (equal to the alternate interior angle of elevation from the ground).",
            definitions = listOf(
                DefinitionItem("Angle of Elevation", "Angle formed by the line of sight with the horizontal when the object lies above the horizontal level."),
                DefinitionItem("Angle of Depression", "Angle formed by the line of sight with the horizontal when the object lies below the horizontal level.")
            ),
            formulasOrGrammar = listOf(
                "tan θ = Height / Horizontal Distance",
                "sin θ = Height / Line of Sight",
                "tan 30° = 1/√3, tan 45° = 1, tan 60° = √3"
            ),
            revisionNotes = listOf(
                "Always draw a neat labelled right-triangle diagram before writing equations.",
                "Use √3 = 1.732 only if specified; otherwise keep exact radical form unless decimal is asked."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_math_09_1",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_09",
                    marks = 3,
                    question = "A tower stands vertically on the ground. From a point 15 m away from its foot, the angle of elevation of the top is 60°. Find the height of the tower.",
                    answer = "tan 60° = h / 15 ⇒ √3 = h / 15 ⇒ h = 15√3 m.",
                    conceptTag = "Angle of Elevation"
                ),
                SubjectiveQuestion(
                    id = "sq_math_09_2",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_09",
                    marks = 4,
                    question = "From the top of a 7 m high building, the angle of elevation of the top of a cable tower is 60° and the angle of depression of its foot is 45°. Determine the height of the tower.",
                    answer = "Horizontal distance d = 7 / tan 45° = 7 m. Upper height of tower above building = d tan 60° = 7√3 m. Total height = 7 + 7√3 = 7(√3 + 1) m.",
                    conceptTag = "Elevation & Depression"
                )
            ),
            practiceExercises = listOf(
                "A kite flies at height 60 m with string inclined at 60° to the ground. Find the length of the string.",
                "The angles of elevation of the top of a tower from two points at distances 4 m and 9 m are complementary. Prove the height is 6 m."
            ),
            textbookEdition = EDITION_PART_2,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 9: Applications of Trigonometry",
                learningOutcomes = listOf(
                    "Model real-world heights and distances problems with labelled right triangles.",
                    "Apply tan, sin, and cos ratios for 30°, 45°, and 60° to find inaccessible heights."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_math_09_1", DifficultyLevel.EASY, "Knowledge", "If the height of a pole equals the length of its shadow, what is the Sun's angle of elevation?", "tan θ = h/h = 1 ⇒ θ = 45°."),
                    LbaQuestionItem("lba_math_09_2", DifficultyLevel.MEDIUM, "Application", "A circus artist climbs a 20 m rope tied from the top of a vertical pole at 30° to the ground. Find the pole height.", "sin 30° = h / 20 ⇒ 1/2 = h / 20 ⇒ h = 10 m."),
                    LbaQuestionItem("lba_math_09_3", DifficultyLevel.DIFFICULT, "Problem Solving", "Two poles of equal height stand opposite each other on either side of an 80 m wide road. Angles of elevation from a point between them are 60° and 30°. Find the pole height.", "Let distances be x and 80 - x. h = x√3 = (80 - x)/√3 ⇒ 3x = 80 - x ⇒ x = 20 m ⇒ h = 20√3 m.")
                ),
                formativeActivity = "Build a simple cardboard clinometer with a protractor and thread to estimate a tree's height."
            )
        ),
        ChapterContent(
            id = "math_10",
            subjectId = SubjectId.MATHEMATICS,
            chapterNumber = 10,
            unitGroup = "Part 2 • Geometry",
            title = "Circles",
            overview = "Tangent to a circle, perpendicularity of radius at point of contact, and equal tangents from an external point.",
            detailedExplanation = "A tangent touches a circle at exactly one point called the point of contact. Theorem 10.1 states that the tangent at any point of a circle is perpendicular to the radius through the point of contact. Theorem 10.2 proves that the lengths of tangents drawn from an external point to a circle are equal. Both theorems are high-priority KSEAB SSLC 3-mark proofs.",
            definitions = listOf(
                DefinitionItem("Tangent", "A line intersecting a circle at exactly one point."),
                DefinitionItem("Secant", "A line intersecting a circle at two distinct points.")
            ),
            formulasOrGrammar = listOf(
                "Radius ⊥ Tangent at point of contact (∠OPT = 90°)",
                "External tangents are equal: PA = PB",
                "OP² = OT² + PT² (Pythagoras in right triangle OTP)"
            ),
            revisionNotes = listOf(
                "Exactly two tangents can be drawn from an external point; one from a point on the circle; zero from an interior point.",
                "The angle between two tangents from an external point is supplementary to the angle subtended by the contact radii at the centre."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_math_10_1",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_10",
                    marks = 3,
                    question = "Prove that the lengths of tangents drawn from an external point to a circle are equal.",
                    answer = "In right triangles ΔOAP and ΔOBP, ∠OAP = ∠OBP = 90°, OA = OB (radii), OP = OP (common). By RHS congruence, ΔOAP ≅ ΔOBP, hence PA = PB (CPCT).",
                    conceptTag = "Tangent Theorem 10.2"
                ),
                SubjectiveQuestion(
                    id = "sq_math_10_2",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_10",
                    marks = 2,
                    question = "From point Q, the tangent length is 24 cm and Q is 25 cm from the centre. Find the radius.",
                    answer = "r = √(25² - 24²) = √(625 - 576) = √49 = 7 cm.",
                    conceptTag = "Tangent Length"
                )
            ),
            practiceExercises = listOf(
                "Prove that tangents drawn at the ends of a diameter of a circle are parallel.",
                "Two concentric circles have radii 5 cm and 3 cm. Find the length of the chord of the larger circle touching the smaller circle."
            ),
            textbookEdition = EDITION_PART_2,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 10: Circles",
                learningOutcomes = listOf(
                    "Prove perpendicularity of tangent to radius and equality of external tangents.",
                    "Solve geometric rider problems involving chords, tangents, and concentric circles."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_math_10_1", DifficultyLevel.EASY, "Knowledge", "How many parallel tangents can a circle have at most?", "At most two parallel tangents (at opposite ends of a diameter)."),
                    LbaQuestionItem("lba_math_10_2", DifficultyLevel.MEDIUM, "Application", "If tangents PA and PB from P to a circle with centre O are inclined at 80°, find ∠POA.", "∠AOB = 180° - 80° = 100°, and OP bisects ∠AOB, so ∠POA = 50°."),
                    LbaQuestionItem("lba_math_10_3", DifficultyLevel.DIFFICULT, "Proof", "Prove that the parallelogram circumscribing a circle is a rhombus.", "Using equal tangents from vertices A, B, C, D: AB + CD = AD + BC. Since opposite sides of a parallelogram are equal, 2AB = 2AD ⇒ AB = AD, hence all four sides are equal (rhombus).")
                ),
                formativeActivity = "Draw two tangents from an external point using compass & ruler and verify PA = PB by measurement."
            )
        ),
        ChapterContent(
            id = "math_11",
            subjectId = SubjectId.MATHEMATICS,
            chapterNumber = 11,
            unitGroup = "Part 2 • Mensuration",
            title = "Areas Related to Circles",
            overview = "Length of an arc, area of a sector (minor & major), and area of a segment of a circle.",
            detailedExplanation = "For a circle of radius r and central angle θ (in degrees), the length of the arc is (θ/360) × 2πr and the area of the minor sector is (θ/360) × πr². The area of the corresponding major sector is πr² - Area of minor sector. The area of a minor segment is Area of sector - Area of the corresponding triangle (½ r² sin θ). (Note: Combinations of plane figures exercise is omitted in the 2026–27 rationalized edition.)",
            definitions = listOf(
                DefinitionItem("Sector", "Region enclosed by two radii and the intercepted arc of a circle."),
                DefinitionItem("Segment", "Region enclosed by a chord and the corresponding arc of a circle.")
            ),
            formulasOrGrammar = listOf(
                "Arc length: l = (θ / 360°) × 2πr",
                "Area of sector: A = (θ / 360°) × πr² = ½ × l × r",
                "Area of segment = (θ / 360°) × πr² - ½ r² sin θ"
            ),
            revisionNotes = listOf(
                "A clock minute hand sweeps 6° per minute (360° / 60).",
                "Use π = 22/7 unless 3.14 is explicitly instructed in the question."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_math_11_1",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_11",
                    marks = 2,
                    question = "Find the area of a sector of a circle with radius 6 cm if the angle of the sector is 60°.",
                    answer = "Area = (60/360) × (22/7) × 6 × 6 = (1/6) × (22/7) × 36 = 132/7 cm² ≈ 18.86 cm².",
                    conceptTag = "Sector Area"
                ),
                SubjectiveQuestion(
                    id = "sq_math_11_2",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_11",
                    marks = 3,
                    question = "In a circle of radius 21 cm, an arc subtends an angle of 60° at the centre. Find the length of the arc and area of the sector.",
                    answer = "Arc length = (60/360) × 2 × (22/7) × 21 = 22 cm. Sector area = (60/360) × (22/7) × 21 × 21 = 231 cm².",
                    conceptTag = "Arc & Sector"
                )
            ),
            practiceExercises = listOf(
                "Find the area of a quadrant of a circle whose circumference is 22 cm.",
                "A chord of a circle of radius 10 cm subtends a right angle at the centre. Find the area of the minor segment (π = 3.14)."
            ),
            textbookEdition = EDITION_PART_2,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 11: Areas Related to Circles",
                learningOutcomes = listOf(
                    "Calculate arc lengths and sector areas for arbitrary central angles.",
                    "Compute minor and major segment areas accurately."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_math_11_1", DifficultyLevel.EASY, "Knowledge", "Write the formula for the area of a sector of radius r and angle p°.", "(p / 360) × πr²."),
                    LbaQuestionItem("lba_math_11_2", DifficultyLevel.MEDIUM, "Application", "The length of a minute hand is 14 cm. Find the area swept by it in 5 minutes.", "Angle in 5 min = 30°. Area = (30/360) × (22/7) × 14 × 14 = 154/3 cm²."),
                    LbaQuestionItem("lba_math_11_3", DifficultyLevel.DIFFICULT, "Application", "An umbrella has 8 equally spaced ribs of radius 45 cm. Find the area between two consecutive ribs.", "θ = 360°/8 = 45°. Area = (1/8) × (22/7) × 45 × 45 = 22275/28 cm².")
                ),
                formativeActivity = "Cut paper sectors of 60°, 90°, and 120° from a circle of radius 7 cm and compare their measured areas."
            )
        ),
        ChapterContent(
            id = "math_12",
            subjectId = SubjectId.MATHEMATICS,
            chapterNumber = 12,
            unitGroup = "Part 2 • Mensuration",
            title = "Surface Areas and Volumes",
            overview = "Surface areas and volumes of combinations of solids (cuboids, cubes, cylinders, cones, spheres, hemispheres).",
            detailedExplanation = "Real-world containers and toys combine basic 3D solids such as a cylinder surmounted by hemispheres (medicine capsule) or a cone mounted on a hemisphere (spinning top). Total exposed surface area equals the sum of visible curved/flat surfaces (shared joined faces are excluded), while total volume equals the sum of individual volumes. (Note: Conversion of solids and Frustum of a cone are omitted in the rationalized 2026–27 KTBS edition.)",
            definitions = listOf(
                DefinitionItem("Curved Surface Area (CSA)", "Area of only the curved boundary of a 3D solid, excluding flat bases."),
                DefinitionItem("Slant Height (l)", "Distance from apex to rim of a cone: l = √(r² + h²).")
            ),
            formulasOrGrammar = listOf(
                "Cylinder: CSA = 2πrh, TSA = 2πr(r + h), V = πr²h",
                "Cone: CSA = πrl, TSA = πr(r + l), V = (1/3)πr²h",
                "Sphere: SA = 4πr², V = (4/3)πr³",
                "Hemisphere: CSA = 2πr², TSA = 3πr², V = (2/3)πr³"
            ),
            revisionNotes = listOf(
                "Never add the hidden circular joint area when computing TSA of combined solids.",
                "Always factor out common terms like πr before substituting π = 22/7 to avoid arithmetic mistakes."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_math_12_1",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_12",
                    marks = 3,
                    question = "Two cubes each of volume 64 cm³ are joined end to end. Find the surface area of the resulting cuboid.",
                    answer = "Side a = ∛64 = 4 cm. Cuboid dimensions: l = 8 cm, b = 4 cm, h = 4 cm. TSA = 2(lb + bh + hl) = 2(32 + 16 + 32) = 160 cm².",
                    conceptTag = "Combined Surface Area"
                ),
                SubjectiveQuestion(
                    id = "sq_math_12_2",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_12",
                    marks = 4,
                    question = "A solid is in the shape of a cone standing on a hemisphere with both radii equal to 1 cm and height of cone equal to its radius. Find the volume in terms of π.",
                    answer = "V = (1/3)πr²h + (2/3)πr³ = (1/3)π(1)²(1) + (2/3)π(1)³ = π cm³.",
                    conceptTag = "Combined Volume"
                )
            ),
            practiceExercises = listOf(
                "A toy is in the form of a cone of radius 3.5 cm mounted on a hemisphere of the same radius; total height is 15.5 cm. Find its TSA.",
                "A medicine capsule is a cylinder with two hemispheres stuck to each end (total length 14 mm, diameter 5 mm). Find its surface area."
            ),
            textbookEdition = EDITION_PART_2,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 12: Surface Areas & Volumes",
                learningOutcomes = listOf(
                    "Identify exposed surfaces in combinations of 3D solids.",
                    "Compute total surface area and volume of composite solids accurately."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_math_12_1", DifficultyLevel.EASY, "Knowledge", "Write the formula for total surface area of a solid hemisphere of radius r.", "TSA = 3πr²."),
                    LbaQuestionItem("lba_math_12_2", DifficultyLevel.MEDIUM, "Application", "A conical cavity of same height 2.4 cm and diameter 1.4 cm is hollowed out from a solid cylinder. Find the slant height of the cone.", "r = 0.7 cm, h = 2.4 cm ⇒ l = √(0.7² + 2.4²) = √6.25 = 2.5 cm."),
                    LbaQuestionItem("lba_math_12_3", DifficultyLevel.DIFFICULT, "Application", "A tent is cylindrical up to height 2.1 m and conical above with diameter 4 m and slant height 2.8 m. Find the canvas area required.", "r = 2 m. Canvas Area = 2πrh + πrl = πr(2h + l) = (22/7)×2×(4.2 + 2.8) = 44 m².")
                ),
                formativeActivity = "Measure a cylindrical pencil box or water bottle and compute its CSA and internal volume."
            )
        ),
        ChapterContent(
            id = "math_13",
            subjectId = SubjectId.MATHEMATICS,
            chapterNumber = 13,
            unitGroup = "Part 2 • Statistics & Probability",
            title = "Statistics",
            overview = "Mean (Direct, Assumed Mean, Step-Deviation), Mode, and Median of grouped frequency distributions.",
            detailedExplanation = "For grouped data, class mark xᵢ = (Upper limit + Lower limit)/2. Mean x̄ is computed via Direct method (Σfᵢxᵢ / Σfᵢ), Assumed Mean (a + Σfᵢdᵢ / Σfᵢ), or Step-Deviation (a + (Σfᵢuᵢ / Σfᵢ) × h). Mode uses the modal class with highest frequency, and Median uses cumulative frequency cf and class containing n/2. The empirical relationship links all three: 3 Median = Mode + 2 Mean. (Note: Ogive / cumulative frequency graphs are omitted in the 2026–27 rationalized edition.)",
            definitions = listOf(
                DefinitionItem("Modal Class", "The class interval with the maximum frequency."),
                DefinitionItem("Median Class", "The class interval whose cumulative frequency is just greater than or equal to n/2.")
            ),
            formulasOrGrammar = listOf(
                "Mean (Direct): x̄ = Σ(fᵢxᵢ) / Σfᵢ",
                "Mode = l + [(f₁ - f₀) / (2f₁ - f₀ - f₂)] × h",
                "Median = l + [(n/2 - cf) / f] × h",
                "Empirical Relation: 3 Median = Mode + 2 Mean"
            ),
            revisionNotes = listOf(
                "In the Median formula, cf is the cumulative frequency of the class PRECEDING the median class.",
                "Always ensure class intervals are continuous before computing l and h."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_math_13_1",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_13",
                    marks = 3,
                    question = "Find the mode for the data: 10–20 (f=4), 20–30 (f=8), 30–40 (f=12), 40–50 (f=6), 50–60 (f=2).",
                    answer = "Modal class is 30–40: l = 30, h = 10, f₁ = 12, f₀ = 8, f₂ = 6. Mode = 30 + [(12 - 8)/(24 - 8 - 6)] × 10 = 30 + (4/10)×10 = 34.",
                    conceptTag = "Grouped Mode"
                ),
                SubjectiveQuestion(
                    id = "sq_math_13_2",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_13",
                    marks = 3,
                    question = "If the Mean of a distribution is 24 and Median is 26, find its Mode using the empirical formula.",
                    answer = "Mode = 3 Median - 2 Mean = 3(26) - 2(24) = 78 - 48 = 30.",
                    conceptTag = "Empirical Formula"
                )
            ),
            practiceExercises = listOf(
                "Calculate the mean of daily pocket allowance of students using the Assumed Mean method.",
                "Find the missing frequency f if the median of a 60-observation grouped table is 28.5."
            ),
            textbookEdition = EDITION_PART_2,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 13: Statistics",
                learningOutcomes = listOf(
                    "Compute Mean, Mode, and Median of grouped frequency distributions accurately.",
                    "Apply the empirical relationship 3 Median = Mode + 2 Mean."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_math_13_1", DifficultyLevel.EASY, "Knowledge", "Write the class mark of the class interval 25–35.", "Class mark = (25 + 35) / 2 = 30."),
                    LbaQuestionItem("lba_math_13_2", DifficultyLevel.MEDIUM, "Application", "Write the empirical relationship connecting Mean, Median, and Mode.", "3 Median = Mode + 2 Mean."),
                    LbaQuestionItem("lba_math_13_3", DifficultyLevel.DIFFICULT, "Calculation", "For a grouped table with n = 50, median class 20–30, cf = 18, f = 14, h = 10, compute the Median.", "Median = 20 + [(25 - 18)/14] × 10 = 20 + (7/14)×10 = 25.")
                ),
                formativeActivity = "Collect SSLC mock test scores of 15 classmates, group into intervals of 10, and find Mean and Mode."
            )
        ),
        ChapterContent(
            id = "math_14",
            subjectId = SubjectId.MATHEMATICS,
            chapterNumber = 14,
            unitGroup = "Part 2 • Statistics & Probability",
            title = "Probability",
            overview = "Theoretical probability of equally likely events, complementary events, coins, dice, and playing cards.",
            detailedExplanation = "Theoretical (classical) probability of an event E is P(E) = (Number of outcomes favourable to E) / (Total number of possible equally likely outcomes). For any event, 0 ≤ P(E) ≤ 1. An impossible event has probability 0, a sure event has probability 1, and the complement satisfies P(E) + P(not E) = 1. Standard problems involve single/two coins, single/two dice (36 outcomes), a standard deck of 52 cards (4 suits × 13 cards; 12 face cards), and coloured balls.",
            definitions = listOf(
                DefinitionItem("Elementary Event", "An event having only one outcome of a random experiment; sum of all elementary probabilities is 1."),
                DefinitionItem("Complementary Event", "Event 'not E' denoted Ē, with P(Ē) = 1 - P(E).")
            ),
            formulasOrGrammar = listOf(
                "P(E) = n(E) / n(S)",
                "0 ≤ P(E) ≤ 1",
                "P(E) + P(Ē) = 1"
            ),
            revisionNotes = listOf(
                "A probability can NEVER be negative or greater than 1 (e.g., 1.5 or -0.2 cannot be a probability).",
                "In a 52-card deck: 26 red, 26 black, 12 face cards (J, Q, K of 4 suits), 4 Aces."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_math_14_1",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_14",
                    marks = 2,
                    question = "A die is thrown once. Find the probability of getting (i) a prime number (ii) an odd number.",
                    answer = "S = {1,2,3,4,5,6}, n(S) = 6. (i) Primes {2,3,5} ⇒ P = 3/6 = 1/2. (ii) Odd {1,3,5} ⇒ P = 3/6 = 1/2.",
                    conceptTag = "Dice Probability"
                ),
                SubjectiveQuestion(
                    id = "sq_math_14_2",
                    subjectId = SubjectId.MATHEMATICS,
                    chapterId = "math_14",
                    marks = 2,
                    question = "A bag contains 3 red balls and 5 black balls. A ball is drawn at random. What is the probability it is (i) red (ii) not red?",
                    answer = "Total = 8 balls. (i) P(Red) = 3/8. (ii) P(Not Red) = 1 - 3/8 = 5/8.",
                    conceptTag = "Complementary Event"
                )
            ),
            practiceExercises = listOf(
                "Two dice are thrown simultaneously. Find the probability that the sum of numbers is 8.",
                "One card is drawn from a well-shuffled deck of 52 cards. Find the probability of getting a king of red colour."
            ),
            textbookEdition = EDITION_PART_2,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 14: Probability",
                learningOutcomes = listOf(
                    "Calculate theoretical probability for coins, dice, cards, and random draws.",
                    "Apply the complementary event rule P(E) + P(Ē) = 1."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_math_14_1", DifficultyLevel.EASY, "Knowledge", "If P(E) = 0.05, what is the probability of 'not E'?", "P(not E) = 1 - 0.05 = 0.95."),
                    LbaQuestionItem("lba_math_14_2", DifficultyLevel.MEDIUM, "Application", "Two coins are tossed together. Find the probability of getting at least one head.", "S = {HH, HT, TH, TT}. Favourable = {HH, HT, TH} ⇒ P = 3/4."),
                    LbaQuestionItem("lba_math_14_3", DifficultyLevel.DIFFICULT, "Application", "A box contains 90 discs numbered 1 to 90. One disc is drawn at random. Find the probability it bears a perfect square.", "Perfect squares ≤ 90: {1, 4, 9, 16, 25, 36, 49, 64, 81} (9 outcomes). P = 9/90 = 1/10.")
                ),
                formativeActivity = "Toss a coin 50 times, record experimental heads frequency, and compare it with the theoretical value 0.5."
            )
        )
    )
}
