package com.example.data.content

import com.example.data.model.ChapterContent
import com.example.data.model.DefinitionItem
import com.example.data.model.DifficultyLevel
import com.example.data.model.LbaMaterial
import com.example.data.model.LbaQuestionItem
import com.example.data.model.SubjectId
import com.example.data.model.SubjectiveQuestion

object ScienceCurriculumData {

    private const val EDITION_PART_1 = "KTBS SSLC 2026–27 • Science Part 1"
    private const val EDITION_PART_2 = "KTBS SSLC 2026–27 • Science Part 2"

    val chapters: List<ChapterContent> = listOf(
        ChapterContent(
            id = "sci_01",
            subjectId = SubjectId.SCIENCE,
            chapterNumber = 1,
            unitGroup = "Part 1 • Chemistry",
            title = "Chemical Reactions and Equations",
            overview = "Balancing chemical equations, five types of reactions, redox processes, corrosion, and rancidity.",
            detailedExplanation = "A chemical reaction rearranges atoms to form new substances, obeying the Law of Conservation of Mass. Major types include Combination, Decomposition (thermal, electrolytic, photolytic), Displacement, Double Displacement (precipitation), and Redox (oxidation-reduction). Exothermic reactions release heat (respiration, slaking of lime), whereas endothermic reactions absorb energy. Everyday oxidation phenomena include rusting of iron (corrosion) and rancidity of oily foods.",
            definitions = listOf(
                DefinitionItem("Redox Reaction", "A reaction in which one reactant gets oxidised (gains O / loses H) while another gets reduced simultaneously."),
                DefinitionItem("Rancidity", "Oxidation of fats and oils in food causing unpleasant smell and taste, prevented by nitrogen flushing or antioxidants.")
            ),
            formulasOrGrammar = listOf(
                "Combination: CaO(s) + H₂O(l) → Ca(OH)₂(aq) + Heat",
                "Thermal Decomposition: 2FeSO₄ → Fe₂O₃ + SO₂ + SO₃",
                "Double Displacement: Na₂SO₄ + BaCl₂ → BaSO₄↓ (white) + 2NaCl",
                "Redox: CuO + H₂ → Cu + H₂O"
            ),
            revisionNotes = listOf(
                "Silver chloride (AgCl) and Silver bromide (AgBr) undergo photolytic decomposition in sunlight (used in black-and-white photography).",
                "Respiration is an exothermic process because glucose oxidises inside cells releasing energy."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_sci_01_1",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_01",
                    marks = 2,
                    question = "Why should a magnesium ribbon be cleaned before burning in air?",
                    answer = "Magnesium reacts with atmospheric oxygen to form a protective layer of magnesium oxide (MgO). Cleaning with sandpaper removes this oxide coat so magnesium burns smoothly.",
                    conceptTag = "Chemical Reactions"
                ),
                SubjectiveQuestion(
                    id = "sq_sci_01_2",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_01",
                    marks = 3,
                    question = "Write balanced equations for thermal, electrolytic, and photolytic decomposition reactions.",
                    answer = "Thermal: CaCO₃ → CaO + CO₂. Electrolytic: 2H₂O → 2H₂ + O₂. Photolytic: 2AgCl → 2Ag + Cl₂.",
                    conceptTag = "Decomposition Types"
                )
            ),
            practiceExercises = listOf(
                "Balance: Fe + H₂O → Fe₃O₄ + H₂ and HNO₃ + Ca(OH)₂ → Ca(NO₃)₂ + H₂O.",
                "Explain why iron nails turn brownish and copper sulphate solution fades when dipped together."
            ),
            textbookEdition = EDITION_PART_1,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 1: Chemical Reactions & Equations",
                learningOutcomes = listOf(
                    "Balance skeletal chemical equations obeying conservation of mass.",
                    "Classify reactions as combination, decomposition, displacement, double displacement, or redox."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_sci_01_1", DifficultyLevel.EASY, "Knowledge", "Why are chips packets flushed with nitrogen gas?", "Nitrogen is an unreactive antioxidant gas that prevents oxidation (rancidity) of fats and oils in chips."),
                    LbaQuestionItem("lba_sci_01_2", DifficultyLevel.MEDIUM, "Understanding", "Identify the substance oxidised and reduced in ZnO + C → Zn + CO.", "Carbon (C) is oxidised to CO; Zinc oxide (ZnO) is reduced to Zn."),
                    LbaQuestionItem("lba_sci_01_3", DifficultyLevel.DIFFICULT, "Application", "During electrolysis of water, why is the volume of gas collected at cathode double that at anode?", "2H₂O → 2H₂ + O₂ produces 2 volumes of hydrogen at cathode for every 1 volume of oxygen at anode.")
                ),
                formativeActivity = "Prepare a colour-coded chart showing reactants, conditions, and products for all 5 reaction types."
            )
        ),
        ChapterContent(
            id = "sci_02",
            subjectId = SubjectId.SCIENCE,
            chapterNumber = 2,
            unitGroup = "Part 1 • Chemistry",
            title = "Acids, Bases and Salts",
            overview = "Indicators, reactions of acids/bases, pH scale in daily life, chlor-alkali process, and important salts.",
            detailedExplanation = "Acids produce H⁺/H₃O⁺ ions in aqueous solution and turn blue litmus red; bases produce OH⁻ ions and turn red litmus blue. The pH scale (0–14) measures H⁺ concentration: pH < 7 acidic, pH = 7 neutral, pH > 7 basic. Key industrial salts include Sodium hydroxide (chlor-alkali process), Bleaching powder (CaOCl₂), Baking soda (NaHCO₃), Washing soda (Na₂CO₃·10H₂O), and Plaster of Paris (CaSO₄·½H₂O).",
            definitions = listOf(
                DefinitionItem("Neutralisation", "Reaction between an acid and a base producing salt and water."),
                DefinitionItem("Water of Crystallisation", "Fixed number of water molecules chemically bound to one formula unit of a salt.")
            ),
            formulasOrGrammar = listOf(
                "Acid + Metal → Salt + H₂↑ (pop sound test)",
                "Chlor-alkali: 2NaCl + 2H₂O → 2NaOH + Cl₂ + H₂",
                "Bleaching Powder: Ca(OH)₂ + Cl₂ → CaOCl₂ + H₂O",
                "Plaster of Paris: CaSO₄·½H₂O + 1½H₂O → CaSO₄·2H₂O (Gypsum)"
            ),
            revisionNotes = listOf(
                "Always add acid slowly to water with stirring — never add water to concentrated acid (exothermic splash hazard).",
                "Tooth decay begins when mouth pH drops below 5.5."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_sci_02_1",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_02",
                    marks = 2,
                    question = "Write the chemical name, formula, and two uses of Baking Soda.",
                    answer = "Sodium hydrogencarbonate (NaHCO₃). Uses: (1) Ingredient in antacids to neutralise excess stomach acid, (2) Used in soda-acid fire extinguishers and baking powder.",
                    conceptTag = "Salts"
                ),
                SubjectiveQuestion(
                    id = "sq_sci_02_2",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_02",
                    marks = 3,
                    question = "Explain the importance of pH in everyday life with three examples.",
                    answer = "(1) Human body works within pH 7.0–7.8. (2) Tooth enamel corrodes below pH 5.5. (3) Stomach secretes HCl for digestion; excess acid is neutralised using mild antacids like Mg(OH)₂.",
                    conceptTag = "pH Scale"
                )
            ),
            practiceExercises = listOf(
                "Why does dry HCl gas not change the colour of dry litmus paper?",
                "How is Plaster of Paris prepared from gypsum and why must it be stored in moisture-proof containers?"
            ),
            textbookEdition = EDITION_PART_1,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 2: Acids, Bases and Salts",
                learningOutcomes = listOf(
                    "Interpret pH values and explain neutralisation in biology and agriculture.",
                    "Write preparation equations and uses of industrial salts."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_sci_02_1", DifficultyLevel.EASY, "Knowledge", "Name the acid present in ant sting and the mild base used for relief.", "Methanoic acid (formic acid); baking soda (NaHCO₃) provides relief."),
                    LbaQuestionItem("lba_sci_02_2", DifficultyLevel.MEDIUM, "Application", "A milkman adds a small amount of baking soda to fresh milk. Why?", "It shifts milk pH slightly alkaline so lactic acid formation is delayed and the milk takes longer to set as curd."),
                    LbaQuestionItem("lba_sci_02_3", DifficultyLevel.DIFFICULT, "Analysis", "Three solutions A, B, C have pH 2, 7, and 11. Arrange them in increasing order of H⁺ ion concentration.", "C (pH 11) < B (pH 7) < A (pH 2), because lower pH means higher H⁺ concentration.")
                ),
                formativeActivity = "Test lemon juice, soap solution, tap water, and vinegar with turmeric paper to classify household acids and bases."
            )
        ),
        ChapterContent(
            id = "sci_03",
            subjectId = SubjectId.SCIENCE,
            chapterNumber = 3,
            unitGroup = "Part 1 • Chemistry",
            title = "Metals and Non-metals",
            overview = "Physical/chemical properties, amphoteric oxides, reactivity series, ionic bonding, metallurgy, and alloys.",
            detailedExplanation = "Metals are lustrous, malleable, ductile, and form basic oxides, whereas non-metals are brittle and form acidic/neutral oxides. Amphoteric oxides (Al₂O₃, ZnO) react with both acids and bases. Ionic compounds form by electron transfer (e.g., NaCl, MgCl₂), having high melting points and conducting electricity in molten/aqueous states. Extraction depends on reactivity: low-reactivity metals by roasting, middle-reactivity by roasting/calcination + carbon reduction (or thermit reaction), and high-reactivity metals by electrolytic reduction.",
            definitions = listOf(
                DefinitionItem("Amphoteric Oxides", "Metal oxides such as Al₂O₃ and ZnO that react with both acids and bases to yield salt and water."),
                DefinitionItem("Roasting vs Calcination", "Roasting heats sulphide ores strongly in excess air; calcination heats carbonate ores in limited air.")
            ),
            formulasOrGrammar = listOf(
                "Thermit Reaction: Fe₂O₃(s) + 2Al(s) → 2Fe(l) + Al₂O₃(s) + Heat",
                "Reactivity Series: K > Na > Ca > Mg > Al > Zn > Fe > Pb > [H] > Cu > Hg > Ag > Au",
                "Alloys: Brass (Cu + Zn), Bronze (Cu + Sn), Solder (Pb + Sn)"
            ),
            revisionNotes = listOf(
                "Sodium and potassium are stored under kerosene because they react vigorously with moisture and oxygen.",
                "Galvanisation coats iron with zinc, protecting iron even if the coating is scratched."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_sci_03_1",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_03",
                    marks = 3,
                    question = "Show the formation of MgCl₂ by electron transfer and state two properties of ionic compounds.",
                    answer = "Mg (2,8,2) donates two electrons to two Cl atoms (2,8,7 each), forming Mg²⁺ and 2Cl⁻ held by strong electrostatic forces. Properties: (1) High melting/boiling points, (2) Conduct electricity in molten/aqueous states.",
                    conceptTag = "Ionic Compounds"
                ),
                SubjectiveQuestion(
                    id = "sq_sci_03_2",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_03",
                    marks = 2,
                    question = "What is the thermit reaction? Mention its practical use.",
                    answer = "Displacement reaction of iron(III) oxide with aluminium (Fe₂O₃ + 2Al → 2Fe + Al₂O₃ + Heat). It is highly exothermic and used to join railway tracks and cracked machine parts.",
                    conceptTag = "Metallurgy"
                )
            ),
            practiceExercises = listOf(
                "Differentiate between roasting and calcination with balanced equations.",
                "Draw a neat labelled diagram of electrolytic refining of copper."
            ),
            textbookEdition = EDITION_PART_1,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 3: Metals and Non-metals",
                learningOutcomes = listOf(
                    "Predict displacement reactions using the reactivity series.",
                    "Explain ionic bonding and metallurgical extraction steps."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_sci_03_1", DifficultyLevel.EASY, "Knowledge", "Name a metal liquid at room temperature and a non-metal that is lustrous.", "Mercury (liquid metal); Iodine (lustrous non-metal)."),
                    LbaQuestionItem("lba_sci_03_2", DifficultyLevel.MEDIUM, "Understanding", "Why do ionic compounds not conduct electricity in the solid state?", "In solids, ions are held rigidly in fixed crystal positions and cannot move freely to carry charge."),
                    LbaQuestionItem("lba_sci_03_3", DifficultyLevel.DIFFICULT, "Application", "Why is copper used to make hot water tanks and not steel (iron alloy)?", "Copper does not react with cold water, hot water, or steam, whereas iron reacts with steam forming iron oxide and hydrogen.")
                ),
                formativeActivity = "Draw electron-dot structures for Na₂O, MgO, and MgCl₂ showing complete octets."
            )
        ),
        ChapterContent(
            id = "sci_04",
            subjectId = SubjectId.SCIENCE,
            chapterNumber = 4,
            unitGroup = "Part 2 • Chemistry",
            title = "Carbon and its Compounds",
            overview = "Covalent bonding, catenation, homologous series, IUPAC naming, ethanol, ethanoic acid, and soaps/detergents.",
            detailedExplanation = "Carbon's tetravalency and catenation allow it to form millions of covalent compounds. Saturated hydrocarbons (alkanes, CₙH₂ₙ₊₂) have single bonds; unsaturated hydrocarbons include alkenes (CₙH₂ₙ) and alkynes (CₙH₂ₙ₋₂). Functional groups (-OH, -CHO, >C=O, -COOH) govern chemical properties. Key reactions include combustion, oxidation (ethanol → ethanoic acid with alkaline KMnO₄), addition (hydrogenation of oils with Ni catalyst), substitution, and esterification. Soap molecules form micelles to trap oily dirt, while detergents remain effective even in hard water.",
            definitions = listOf(
                DefinitionItem("Catenation", "Unique ability of carbon atoms to bond with other carbon atoms forming long chains, branches, or rings."),
                DefinitionItem("Homologous Series", "Series of organic compounds with the same functional group where successive members differ by a -CH₂- unit (14 u).")
            ),
            formulasOrGrammar = listOf(
                "Alkanes: CₙH₂ₙ₊₂ | Alkenes: CₙH₂ₙ | Alkynes: CₙH₂ₙ₋₂",
                "Esterification: CH₃COOH + C₂H₅OH → CH₃COOC₂H₅ + H₂O (conc. H₂SO₄)",
                "Dehydration of Ethanol: C₂H₅OH → CH₂=CH₂ + H₂O (hot conc. H₂SO₄, 443 K)"
            ),
            revisionNotes = listOf(
                "Saturated hydrocarbons burn with a clean blue flame; unsaturated ones burn with a yellow sooty flame.",
                "Soaps form insoluble scum with Ca²⁺ and Mg²⁺ ions in hard water; detergents do not."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_sci_04_1",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_04",
                    marks = 3,
                    question = "Explain the cleansing action of soap with the concept of micelles.",
                    answer = "Soap molecules have a hydrophobic hydrocarbon tail (oil-soluble) and a hydrophilic ionic head (water-soluble). In water, tails point inward toward oily dirt forming spherical clusters called micelles, while heads face water. Agitation lifts the micelles into emulsion, rinsing dirt away.",
                    conceptTag = "Soaps & Micelles"
                ),
                SubjectiveQuestion(
                    id = "sq_sci_04_2",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_04",
                    marks = 2,
                    question = "What is hydrogenation? Mention its industrial application.",
                    answer = "Addition of hydrogen to unsaturated hydrocarbons in the presence of nickel/palladium catalyst. Industrially used to convert liquid vegetable oils into solid vanaspati ghee.",
                    conceptTag = "Addition Reaction"
                )
            ),
            practiceExercises = listOf(
                "Draw electron dot structures for methane (CH₄), ethene (C₂H₄), and ethyne (C₂H₂).",
                "Distinguish between ethanol and ethanoic acid using sodium carbonate test."
            ),
            textbookEdition = EDITION_PART_2,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 4: Carbon and its Compounds",
                learningOutcomes = listOf(
                    "Identify homologous series, structural isomers, and functional groups.",
                    "Explain reactions of ethanol/ethanoic acid and micelle cleansing action."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_sci_04_1", DifficultyLevel.EASY, "Knowledge", "How many covalent bonds are present in ethane (C₂H₆)?", "7 covalent bonds (one C–C bond and six C–H bonds)."),
                    LbaQuestionItem("lba_sci_04_2", DifficultyLevel.MEDIUM, "Application", "Write the molecular formula and name of the third member of the alkene homologous series.", "Butene (C₄H₈), since alkenes start with ethene (C₂H₄), propene (C₃H₆), butene (C₄H₈)."),
                    LbaQuestionItem("lba_sci_04_3", DifficultyLevel.DIFFICULT, "Analysis", "An organic compound X reacts with NaHCO₃ giving brisk effervescence of CO₂. Identify X's functional group and write its reaction with ethanol.", "Functional group is carboxylic acid (-COOH), e.g., CH₃COOH. With ethanol and conc. H₂SO₄ it forms sweet-smelling ester CH₃COOC₂H₅ + H₂O.")
                ),
                formativeActivity = "Draw all structural isomers of butane (C₄H₁₀) and pentane (C₅H₁₂)."
            )
        ),
        ChapterContent(
            id = "sci_05",
            subjectId = SubjectId.SCIENCE,
            chapterNumber = 5,
            unitGroup = "Part 1 • Biology",
            title = "Life Processes",
            overview = "Nutrition (photosynthesis & human digestion), respiration, double circulation in humans, plant transport, and excretion.",
            detailedExplanation = "Life processes maintain living organisms: Autotrophic nutrition via photosynthesis (6CO₂ + 12H₂O → C₆H₁₂O₆ + 6O₂ + 6H₂O), human digestion (salivary amylase, pepsin, bile, trypsin, lipase, villi absorption), aerobic vs anaerobic respiration, double circulation through the four-chambered human heart, xylem/phloem transport in plants, and excretion via nephrons in kidneys.",
            definitions = listOf(
                DefinitionItem("Double Circulation", "Blood passes through the heart twice in one complete cycle (pulmonary + systemic), keeping oxygenated and deoxygenated blood separate."),
                DefinitionItem("Nephron", "Structural and functional filtration unit of the kidney consisting of Bowman's capsule, glomerulus, and tubule.")
            ),
            formulasOrGrammar = listOf(
                "Photosynthesis: 6CO₂ + 12H₂O —(Sunlight, Chlorophyll)→ C₆H₁₂O₆ + 6O₂ + 6H₂O",
                "Aerobic Respiration: Glucose → Pyruvate → CO₂ + H₂O + Energy (38 ATP)",
                "Xylem = unidirectional water/minerals | Phloem = bidirectional food translocation (uses ATP)"
            ),
            revisionNotes = listOf(
                "Schematic diagram of the Human Heart and Open/Closed Stomata are frequent KSEAB 3/4-mark drawing questions.",
                "Left ventricle has the thickest muscular wall because it pumps blood to the entire body."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_sci_05_1",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_05",
                    marks = 3,
                    question = "State three differences between arteries and veins.",
                    answer = "Arteries carry blood away from the heart under high pressure, have thick elastic walls, and lack valves. Veins bring blood back to the heart under low pressure, have thinner walls, and contain valves preventing backflow.",
                    conceptTag = "Circulation"
                ),
                SubjectiveQuestion(
                    id = "sq_sci_05_2",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_05",
                    marks = 3,
                    question = "How are alveoli designed to maximise gas exchange in humans?",
                    answer = "Alveoli are millions of balloon-like sacs providing an enormous surface area, have extremely thin moist walls (one cell thick), and are surrounded by a dense network of blood capillaries.",
                    conceptTag = "Respiration"
                )
            ),
            practiceExercises = listOf(
                "Draw a neat labelled diagram of the human excretory system.",
                "Explain the role of HCl and mucus in the human stomach."
            ),
            textbookEdition = EDITION_PART_1,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 5: Life Processes",
                learningOutcomes = listOf(
                    "Explain human digestive, respiratory, circulatory, and excretory mechanisms.",
                    "Differentiate between xylem ascent of sap and phloem translocation."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_sci_05_1", DifficultyLevel.EASY, "Knowledge", "Which enzyme in human saliva breaks down starch into simple sugars?", "Salivary amylase."),
                    LbaQuestionItem("lba_sci_05_2", DifficultyLevel.MEDIUM, "Understanding", "Why is separation of oxygenated and deoxygenated blood necessary in mammals and birds?", "They are warm-blooded animals needing high energy to maintain constant body temperature, requiring efficient oxygen supply."),
                    LbaQuestionItem("lba_sci_05_3", DifficultyLevel.DIFFICULT, "Application", "What happens to the rate of urine formation if excess water is consumed vs during hot summer days?", "Selective reabsorption in kidney tubules adjusts: less water is reabsorbed when excess water is drunk (dilute urine), and more water is reabsorbed on hot days (concentrated urine).")
                ),
                formativeActivity = "Draw and colour-code the schematic double circulation pathway showing pulmonary and systemic loops."
            )
        ),
        ChapterContent(
            id = "sci_06",
            subjectId = SubjectId.SCIENCE,
            chapterNumber = 6,
            unitGroup = "Part 1 • Biology",
            title = "Control and Coordination",
            overview = "Neuron structure, reflex arc, human brain parts, plant tropisms and hormones, and human endocrine glands.",
            detailedExplanation = "Animals coordinate rapidly via the nervous system (neurons, synapse, reflex arc in spinal cord, and brain regions: Forebrain/Cerebrum for thinking, Cerebellum for posture/balance, Medulla for involuntary actions like heartbeat/BP) and chemically via endocrine hormones (thyroxine, insulin, adrenaline, growth hormone). Plants coordinate via phytohormones (auxin, gibberellin, cytokinin, abscisic acid) and tropic movements (phototropism, geotropism, hydrotropism, chemotropism).",
            definitions = listOf(
                DefinitionItem("Synapse", "Microscopic gap between axon terminal of one neuron and dendrite of the next where neurotransmitters transmit impulses."),
                DefinitionItem("Reflex Arc", "Neural pathway (Receptor → Sensory neuron → Spinal cord → Motor neuron → Effector) enabling rapid involuntary response.")
            ),
            formulasOrGrammar = listOf(
                "Cerebrum = Thinking/Memory | Cerebellum = Balance/Posture | Medulla = Involuntary control",
                "Thyroxine (Thyroid, needs Iodine) | Insulin (Pancreas, lowers blood sugar) | Adrenaline (Adrenal, fight-or-flight)",
                "Auxin = Cell elongation | Abscisic Acid = Growth inhibitor (wilting)"
            ),
            revisionNotes = listOf(
                "Labelled diagram of Human Brain and Neuron are classic KSEAB board questions.",
                "Feedback mechanism regulates hormone levels — e.g., rising blood sugar triggers insulin release from pancreas."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_sci_06_1",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_06",
                    marks = 3,
                    question = "How does adrenaline prepare the human body to deal with emergency situations?",
                    answer = "Adrenaline increases heart rate to supply more oxygen to muscles, diverts blood from digestive system/skin toward skeletal muscles, and raises breathing rate for quick fight-or-flight action.",
                    conceptTag = "Endocrine System"
                ),
                SubjectiveQuestion(
                    id = "sq_sci_06_2",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_06",
                    marks = 2,
                    question = "Why is the use of iodised salt advisable?",
                    answer = "Iodine is essential for the thyroid gland to synthesise thyroxine hormone, which regulates carbohydrate, protein, and fat metabolism. Deficiency causes goitre.",
                    conceptTag = "Hormones"
                )
            ),
            practiceExercises = listOf(
                "Draw a neat labelled diagram of the human brain marking cerebrum, cerebellum, and medulla.",
                "Explain how auxins promote phototropism in plant shoots."
            ),
            textbookEdition = EDITION_PART_1,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 6: Control and Coordination",
                learningOutcomes = listOf(
                    "Trace a reflex arc and match human brain regions to their functions.",
                    "Explain plant hormones and endocrine feedback regulation."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_sci_06_1", DifficultyLevel.EASY, "Knowledge", "Which part of the brain maintains posture and equilibrium of the body?", "Cerebellum."),
                    LbaQuestionItem("lba_sci_06_2", DifficultyLevel.MEDIUM, "Understanding", "How is the movement of sensitive plant (Mimosa pudica) leaves different from shoot movement toward light?", "Mimosa folding is a rapid nastic movement caused by water turgor change (non-growth), whereas phototropism is a slow directional growth movement controlled by auxin."),
                    LbaQuestionItem("lba_sci_06_3", DifficultyLevel.DIFFICULT, "Application", "Why are some diabetic patients treated with insulin injections?", "Their pancreas produces insufficient insulin, causing elevated blood glucose levels; injected insulin helps cells absorb glucose.")
                ),
                formativeActivity = "Trace the exact 5-step reflex pathway when accidentally touching a hot vessel."
            )
        ),
        ChapterContent(
            id = "sci_07",
            subjectId = SubjectId.SCIENCE,
            chapterNumber = 7,
            unitGroup = "Part 2 • Biology",
            title = "How do Organisms Reproduce?",
            overview = "DNA copying, asexual reproduction modes, sexual reproduction in flowering plants, and human reproductive health.",
            detailedExplanation = "Reproduction ensures species continuity and introduces beneficial variations through DNA copying. Asexual modes include binary/multiple fission (Amoeba, Plasmodium), fragmentation (Spirogyra), regeneration (Planaria), budding (Hydra, Yeast), vegetative propagation (Bryophyllum), and spore formation (Rhizopus). Flowering plants reproduce sexually via pollination and double fertilisation inside the ovule (forming seed) and ovary (forming fruit). Human reproduction covers male/female organs, placenta nourishment, menstruation, and safe contraception.",
            definitions = listOf(
                DefinitionItem("Pollination", "Transfer of pollen grains from anther to stigma (self-pollination or cross-pollination)."),
                DefinitionItem("Placenta", "Disc-like special tissue embedded in the uterine wall supplying glucose/oxygen to the embryo and removing wastes.")
            ),
            formulasOrGrammar = listOf(
                "Ovule → Seed | Ovary → Fruit | Zygote → Embryo",
                "Asexual modes: Fission, Budding, Fragmentation, Regeneration, Spore formation, Vegetative propagation",
                "Contraceptive categories: Mechanical barrier (condom), Chemical (oral pills), IUCD (Copper-T), Surgical (vasectomy/tubectomy)"
            ),
            revisionNotes = listOf(
                "Longitudinal section of a flower and Germination of Pollen on Stigma are very frequent KSEAB diagram questions.",
                "Testes lie outside the abdominal cavity in scrotum because sperm formation requires 2–3°C lower temperature than normal body temperature."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_sci_07_1",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_07",
                    marks = 2,
                    question = "What is the role of the placenta in human embryo development?",
                    answer = "Placenta provides a large surface area of villi for glucose and oxygen to pass from mother's blood to the embryo, and removes carbon dioxide and metabolic wastes from the embryo back into maternal blood.",
                    conceptTag = "Human Reproduction"
                ),
                SubjectiveQuestion(
                    id = "sq_sci_07_2",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_07",
                    marks = 2,
                    question = "List two advantages of vegetative propagation.",
                    answer = "(1) Plants bear flowers and fruits earlier than seed-grown plants. (2) Seedless varieties (banana, rose, jasmine) can be propagated while preserving exact parent traits.",
                    conceptTag = "Vegetative Propagation"
                )
            ),
            practiceExercises = listOf(
                "Draw a neat labelled diagram showing germination of pollen on stigma.",
                "Distinguish between binary fission in Amoeba and multiple fission in Plasmodium."
            ),
            textbookEdition = EDITION_PART_2,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 7: How do Organisms Reproduce?",
                learningOutcomes = listOf(
                    "Compare asexual and sexual reproduction modes with examples.",
                    "Explain fertilisation in flowering plants and human reproductive health."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_sci_07_1", DifficultyLevel.EASY, "Knowledge", "Which organism reproduces by budding and regeneration?", "Hydra reproduces by budding (and also shows regeneration); Planaria shows regeneration."),
                    LbaQuestionItem("lba_sci_07_2", DifficultyLevel.MEDIUM, "Understanding", "How does DNA copying ensure species stability while still enabling evolution?", "DNA copying creates nearly identical blueprints keeping body design stable, while slight biochemical inaccuracies create variations useful for survival if environments change."),
                    LbaQuestionItem("lba_sci_07_3", DifficultyLevel.DIFFICULT, "Application", "What happens in the human female reproductive system if the egg is not fertilised?", "The thickened spongy uterine lining prepared for implantation breaks down and exits through the vagina as blood and mucus during menstruation (2–8 days).")
                ),
                formativeActivity = "Dissect a hibiscus flower to identify sepals, petals, stamen (anther + filament), and carpel (stigma, style, ovary)."
            )
        ),
        ChapterContent(
            id = "sci_08",
            subjectId = SubjectId.SCIENCE,
            chapterNumber = 8,
            unitGroup = "Part 2 • Biology",
            title = "Heredity",
            overview = "Accumulation of variation, Mendel's monohybrid and dihybrid pea experiments, dominant/recessive traits, and sex determination.",
            detailedExplanation = "Heredity is the transmission of traits from parents to offspring via genes on chromosomes. Gregor Mendel crossed pea plants (Pisum sativum) to demonstrate dominant and recessive alleles. A monohybrid cross (TT × tt) yields all tall F₁ (Tt) and F₂ phenotypic ratio 3:1 (genotypic 1:2:1). A dihybrid cross (RRYY × rryy) yields F₂ phenotypic ratio 9:3:3:1, proving independent assortment. In humans, mothers pass only an X chromosome while fathers pass X or Y — hence the father's sperm determines the child's sex (XX female, XY male). (Note: Evolution section is omitted in the rationalized 2026–27 KTBS edition.)",
            definitions = listOf(
                DefinitionItem("Dominant Trait", "Trait expressed in F₁ generation even when only one copy of the allele is present (e.g., T in Tt)."),
                DefinitionItem("Recessive Trait", "Trait expressed only in homozygous condition (e.g., tt).")
            ),
            formulasOrGrammar = listOf(
                "Monohybrid F₂ Phenotypic Ratio = 3 : 1 | Genotypic Ratio = 1 : 2 : 1 (TT : Tt : tt)",
                "Dihybrid F₂ Phenotypic Ratio = 9 : 3 : 3 : 1",
                "Human Sex Chromosomes: Female = XX, Male = XY (50% chance each)"
            ),
            revisionNotes = listOf(
                "Checkerboard (Punnett square) for Mendel's dihybrid cross (RRYY × rryy) is a classic 3/4-mark SSLC question.",
                "Every child inherits an X chromosome from the mother; inheriting X or Y from the father determines sex."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_sci_08_1",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_08",
                    marks = 3,
                    question = "Explain how the sex of a child is determined in human beings with a flow chart.",
                    answer = "Mother has XX chromosomes (all ova carry X). Father has XY chromosomes (50% sperm carry X, 50% carry Y). If X-sperm fertilises egg → XX (girl); if Y-sperm fertilises egg → XY (boy). Thus there is an equal 50% probability.",
                    conceptTag = "Sex Determination"
                ),
                SubjectiveQuestion(
                    id = "sq_sci_08_2",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_08",
                    marks = 3,
                    question = "Represent Mendel's monohybrid cross between tall (TT) and dwarf (tt) pea plants up to F₂ generation.",
                    answer = "P: TT × tt → F₁: All Tt (Tall). Selfing F₁ (Tt × Tt) → F₂: TT, Tt, Tt, tt. Phenotypic ratio = 3 Tall : 1 Dwarf; Genotypic ratio = 1 TT : 2 Tt : 1 tt.",
                    conceptTag = "Monohybrid Cross"
                )
            ),
            practiceExercises = listOf(
                "Construct the 16-box Punnett square for Mendel's dihybrid cross (Round Yellow × Wrinkled Green).",
                "Why did Mendel select pea plants for his heredity experiments?"
            ),
            textbookEdition = EDITION_PART_2,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 8: Heredity",
                learningOutcomes = listOf(
                    "Draw Punnett squares for monohybrid and dihybrid crosses and derive F₂ ratios.",
                    "Explain chromosomal sex determination in humans scientifically."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_sci_08_1", DifficultyLevel.EASY, "Knowledge", "State the F₂ phenotypic ratio of Mendel's dihybrid cross.", "9 : 3 : 3 : 1."),
                    LbaQuestionItem("lba_sci_08_2", DifficultyLevel.MEDIUM, "Understanding", "If trait A exists in 10% of an asexually reproducing species and trait B exists in 60%, which trait likely arose earlier?", "Trait B, because in asexual reproduction traits accumulate across generations, so wider prevalence indicates earlier origin."),
                    LbaQuestionItem("lba_sci_08_3", DifficultyLevel.DIFFICULT, "Analysis", "A man with blood group A marries a woman with blood group O and their daughter has blood group O. Is this enough to say which trait is dominant?", "No; the father could be heterozygous Iᴬi and mother ii, yielding daughter ii (O), so from this single case alone dominance cannot be conclusively proved without knowing parental genotypes.")
                ),
                formativeActivity = "Build a Punnett square poster comparing monohybrid (3:1) and dihybrid (9:3:3:1) crosses."
            )
        ),
        ChapterContent(
            id = "sci_09",
            subjectId = SubjectId.SCIENCE,
            chapterNumber = 9,
            unitGroup = "Part 1 • Physics",
            title = "Light – Reflection and Refraction",
            overview = "Spherical mirrors, ray diagrams, mirror/lens formulas, magnification, Snell's law, refractive index, and power of a lens.",
            detailedExplanation = "Spherical mirrors (concave and convex) follow the mirror formula 1/v + 1/u = 1/f with magnification m = -v/u. Refraction bends light across optical media following Snell's law (sin i / sin r = n₂₁ = c / v). Convex and concave lenses obey 1/v - 1/u = 1/f with m = v/u. Power of a lens is P = 1/f (f in metres), measured in Dioptre (D): positive for convex (converging) lenses and negative for concave (diverging) lenses.",
            definitions = listOf(
                DefinitionItem("Power of a Lens", "Reciprocal of focal length in metres (P = 1/f); SI unit is Dioptre (D)."),
                DefinitionItem("Refractive Index", "Ratio of speed of light in vacuum (c) to its speed in the medium (v): n = c / v.")
            ),
            formulasOrGrammar = listOf(
                "Mirror Formula: 1/v + 1/u = 1/f | Magnification: m = h'/h = -v/u",
                "Lens Formula: 1/v - 1/u = 1/f | Magnification: m = h'/h = v/u",
                "Focal Length: f = R / 2 | Power: P = 1 / f(m)",
                "Snell's Law: sin i / sin r = constant (n₂₁)"
            ),
            revisionNotes = listOf(
                "Under New Cartesian Sign Convention, object distance u is ALWAYS negative.",
                "Convex mirrors always produce virtual, erect, diminished images — ideal for vehicle rear-view mirrors."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_sci_09_1",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_09",
                    marks = 3,
                    question = "A concave lens has focal length 15 cm. At what distance should an object be placed so that it forms an image at 10 cm from the lens? Find magnification.",
                    answer = "f = -15 cm, v = -10 cm. 1/u = 1/v - 1/f = -1/10 - (-1/15) = -1/30 ⇒ u = -30 cm. Magnification m = v/u = (-10)/(-30) = +1/3 (virtual, erect, diminished).",
                    conceptTag = "Lens Numerical"
                ),
                SubjectiveQuestion(
                    id = "sq_sci_09_2",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_09",
                    marks = 2,
                    question = "Draw the ray diagram for image formation by a concave mirror when the object is placed between C and F.",
                    answer = "One ray parallel to principal axis passes through F; another through F becomes parallel. They meet beyond C forming a real, inverted, enlarged image.",
                    conceptTag = "Ray Diagram"
                )
            ),
            practiceExercises = listOf(
                "Find the power of a concave lens of focal length 2 m.",
                "Light enters glass of refractive index 1.50 from air (c = 3×10⁸ m/s). Calculate speed of light in glass."
            ),
            textbookEdition = EDITION_PART_1,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 9: Light – Reflection & Refraction",
                learningOutcomes = listOf(
                    "Draw accurate ray diagrams for all object positions of mirrors and lenses.",
                    "Solve numericals using New Cartesian Sign Convention, Snell's law, and Dioptre power."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_sci_09_1", DifficultyLevel.EASY, "Knowledge", "Define 1 Dioptre of power of a lens.", "1 Dioptre is the power of a lens whose focal length is 1 metre."),
                    LbaQuestionItem("lba_sci_09_2", DifficultyLevel.MEDIUM, "Application", "The refractive index of diamond is 2.42. What does this statement mean?", "The ratio of speed of light in air/vacuum to the speed of light in diamond is 2.42 (light travels 2.42 times slower in diamond)."),
                    LbaQuestionItem("lba_sci_09_3", DifficultyLevel.DIFFICULT, "Numerical", "An object is placed at 10 cm from a convex mirror of focal length 15 cm. Find the position and nature of the image.", "u = -10 cm, f = +15 cm. 1/v = 1/15 - (-1/10) = 5/30 = 1/6 ⇒ v = +6 cm. Image is virtual, erect, and 6 cm behind the mirror.")
                ),
                formativeActivity = "Verify focal length of a convex lens by focusing distant sunlight/window image onto a white screen."
            )
        ),
        ChapterContent(
            id = "sci_10",
            subjectId = SubjectId.SCIENCE,
            chapterNumber = 10,
            unitGroup = "Part 2 • Physics",
            title = "The Human Eye and the Colourful World",
            overview = "Structure of the eye, power of accommodation, myopia/hypermetropia/presbyopia, prism dispersion, atmospheric refraction, and Tyndall scattering.",
            detailedExplanation = "The crystalline eye lens adjusts its focal length via ciliary muscles (power of accommodation; near point 25 cm, far point ∞). Myopia (near-sightedness) is corrected with a concave lens; hypermetropia (far-sightedness) with a convex lens; presbyopia with bifocal lenses. White light splits into VIBGYOR spectrum through a glass prism (red deviates least, violet most). Atmospheric refraction causes twinkling of stars and 2-minute early sunrise/delayed sunset. Scattering of shorter blue wavelengths gives the sky its blue colour (Tyndall effect). (Note: Colour of sun at sunrise/sunset box is omitted in the rationalized edition.)",
            definitions = listOf(
                DefinitionItem("Power of Accommodation", "Ability of the eye lens to adjust its focal length to focus near and distant objects clearly on the retina."),
                DefinitionItem("Dispersion of Light", "Splitting of white light into its seven constituent colours (VIBGYOR) on passing through a prism.")
            ),
            formulasOrGrammar = listOf(
                "Myopia (image before retina) → Corrected by Concave lens (negative P)",
                "Hypermetropia (image behind retina) → Corrected by Convex lens (positive P)",
                "Normal Near Point = 25 cm | Normal Far Point = Infinity"
            ),
            revisionNotes = listOf(
                "Planets do not twinkle because they act as extended light sources whose point-source variations average out to zero.",
                "Danger signals are red because red has the longest wavelength and scatters the least in fog or smoke."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_sci_10_1",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_10",
                    marks = 3,
                    question = "What is myopia? State its two causes and explain how it is corrected.",
                    answer = "Myopia (near-sightedness) is a defect where distant objects appear blurred as the image forms in front of the retina. Causes: (1) Excessive curvature of eye lens, (2) Elongation of eyeball. Correction: Concave lens of suitable negative power.",
                    conceptTag = "Eye Defects"
                ),
                SubjectiveQuestion(
                    id = "sq_sci_10_2",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_10",
                    marks = 2,
                    question = "Why does the clear sky appear blue, whereas it looks dark to an astronaut in space?",
                    answer = "Fine atmospheric molecules scatter shorter-wavelength blue light strongly toward our eyes. In outer space there is no atmosphere to scatter sunlight, so the sky appears dark.",
                    conceptTag = "Scattering of Light"
                )
            ),
            practiceExercises = listOf(
                "A person needs a lens of power -4.5 D for distant vision. What defect does the person have and what is the focal length?",
                "Explain Newton's double-prism recombination of white light with a neat diagram."
            ),
            textbookEdition = EDITION_PART_2,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 10: Human Eye & Colourful World",
                learningOutcomes = listOf(
                    "Diagnose myopia, hypermetropia, and presbyopia and prescribe corrective lenses.",
                    "Explain dispersion, rainbow formation, star twinkling, and Tyndall scattering."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_sci_10_1", DifficultyLevel.EASY, "Knowledge", "Which part of the human eye controls the size of the pupil?", "Iris."),
                    LbaQuestionItem("lba_sci_10_2", DifficultyLevel.MEDIUM, "Application", "A student sitting at the last bench cannot read the blackboard clearly. Name the defect and corrective lens.", "Myopia (near-sightedness); corrected using a concave lens."),
                    LbaQuestionItem("lba_sci_10_3", DifficultyLevel.DIFFICULT, "Reasoning", "Explain why stars appear slightly higher than their actual position when viewed near the horizon.", "Starlight passes through atmospheric layers of gradually increasing refractive index and bends continuously toward the normal, shifting the apparent star position upward.")
                ),
                formativeActivity = "Draw corrective ray diagrams side-by-side for both Myopia (concave) and Hypermetropia (convex)."
            )
        ),
        ChapterContent(
            id = "sci_11",
            subjectId = SubjectId.SCIENCE,
            chapterNumber = 11,
            unitGroup = "Part 1 • Physics",
            title = "Electricity",
            overview = "Electric current, potential difference, Ohm's law, resistivity, series/parallel resistors, Joule's heating law, and electric power.",
            detailedExplanation = "Current I = Q/t (Ampere), potential difference V = W/Q (Volt). Ohm's law states V = IR at constant temperature. Resistance R = ρ(l/A) depends on length, cross-sectional area, and material resistivity ρ. Series combination gives Rₛ = R₁ + R₂ + R₃ (same current); parallel gives 1/Rₚ = 1/R₁ + 1/R₂ + 1/R₃ (same voltage). Joule's law of heating: H = I²Rt. Electric power P = VI = I²R = V²/R; commercial unit of energy is 1 kWh = 3.6 × 10⁶ J.",
            definitions = listOf(
                DefinitionItem("Ohm's Law", "At constant temperature, potential difference V across a conductor is directly proportional to current I flowing through it (V = IR)."),
                DefinitionItem("Joule's Law of Heating", "Heat produced in a resistor is directly proportional to I², R, and time t (H = I²Rt).")
            ),
            formulasOrGrammar = listOf(
                "I = Q / t | V = W / Q | V = I × R",
                "R = ρ (l / A) | Series: Rₛ = ΣRᵢ | Parallel: 1/Rₚ = Σ(1/Rᵢ)",
                "H = I²Rt = VIt | P = VI = I²R = V²/R",
                "1 kWh (1 unit) = 3.6 × 10⁶ Joules"
            ),
            revisionNotes = listOf(
                "Ammeter is always connected in series (low resistance); Voltmeter is always connected in parallel (high resistance).",
                "Tungsten is used in bulb filaments (high melting point 3380°C); nichrome alloy is used in heating coils (high resistivity, does not oxidise easily)."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_sci_11_1",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_11",
                    marks = 3,
                    question = "Three resistors 2 Ω, 3 Ω, and 6 Ω are connected in parallel across a 12 V battery. Find total resistance and total current.",
                    answer = "1/Rₚ = 1/2 + 1/3 + 1/6 = (3 + 2 + 1)/6 = 1 ⇒ Rₚ = 1 Ω. Total current I = V / Rₚ = 12 / 1 = 12 A.",
                    conceptTag = "Parallel Circuits"
                ),
                SubjectiveQuestion(
                    id = "sq_sci_11_2",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_11",
                    marks = 3,
                    question = "An electric refrigerator rated 400 W operates 8 hours/day. What is the cost of energy to operate it for 30 days at ₹3.00 per kWh?",
                    answer = "Energy = 400 W × 8 h × 30 = 96,000 Wh = 96 kWh. Cost = 96 × ₹3 = ₹288.",
                    conceptTag = "Commercial Energy"
                )
            ),
            practiceExercises = listOf(
                "Why are domestic electrical appliances connected in parallel rather than series?",
                "Compute the heat generated while transferring 96000 C of charge in 1 hour through a potential difference of 50 V."
            ),
            textbookEdition = EDITION_PART_1,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 11: Electricity",
                learningOutcomes = listOf(
                    "Apply Ohm's law, resistivity, and series/parallel formulas to circuit numericals.",
                    "Calculate Joule heating and monthly electricity bills in kWh."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_sci_11_1", DifficultyLevel.EASY, "Knowledge", "State the SI units of electric current, resistance, and electric power.", "Ampere (A), Ohm (Ω), and Watt (W)."),
                    LbaQuestionItem("lba_sci_11_2", DifficultyLevel.MEDIUM, "Application", "A wire of resistance 20 Ω is stretched uniformly to double its length (halving area). What is its new resistance?", "R' = ρ(2l / (A/2)) = 4ρ(l/A) = 4 × 20 = 80 Ω."),
                    LbaQuestionItem("lba_sci_11_3", DifficultyLevel.DIFFICULT, "Numerical", "100 J of heat is produced each second in a 4 Ω resistor. Find the potential difference across the resistor.", "H = I²Rt ⇒ 100 = I² × 4 × 1 ⇒ I = 5 A. Hence V = IR = 5 × 4 = 20 V.")
                ),
                formativeActivity = "Read your home electricity bill to calculate daily kWh consumption of LED bulbs vs ceiling fans."
            )
        ),
        ChapterContent(
            id = "sci_12",
            subjectId = SubjectId.SCIENCE,
            chapterNumber = 12,
            unitGroup = "Part 2 • Physics",
            title = "Magnetic Effects of Electric Current",
            overview = "Magnetic field lines, Right-Hand Thumb Rule, solenoid, Fleming's Left-Hand Rule, and domestic electric circuits.",
            detailedExplanation = "A current-carrying conductor produces a magnetic field whose direction is given by Maxwell's Right-Hand Thumb Rule. A current-carrying solenoid acts like a bar magnet with uniform field inside and creates an electromagnet with a soft iron core. A current-carrying conductor in a magnetic field experiences a force given by Fleming's Left-Hand Rule. Domestic circuits run at 220 V AC (50 Hz in India) using Live (red), Neutral (black), and Earth (green) wires protected by fuses against overloading and short-circuiting. (Note: Electric motor, EMI, and Electric generator are omitted in the rationalized 2026–27 KTBS edition.)",
            definitions = listOf(
                DefinitionItem("Right-Hand Thumb Rule", "Point right thumb in current direction; curled fingers indicate magnetic field line direction."),
                DefinitionItem("Fleming's Left-Hand Rule", "Mutually perpendicular left Forefinger (Field), Middle finger (Current), and Thumb (Force/Motion).")
            ),
            formulasOrGrammar = listOf(
                "Magnetic field lines emerge from North pole, enter South pole outside, and never intersect",
                "Indian Domestic AC Supply: 220 V, 50 Hz",
                "Safety Devices: Fuse (series in live wire) & Earth wire (low-resistance safety path)"
            ),
            revisionNotes = listOf(
                "Two magnetic field lines can never intersect because that would imply two directions of magnetic field at one point, which is impossible.",
                "Overloading happens when too many high-power appliances are plugged into a single socket."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_sci_12_1",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_12",
                    marks = 2,
                    question = "List three properties of magnetic field lines.",
                    answer = "(1) They emerge from North pole and merge at South pole outside a magnet (closed curves). (2) Closer lines indicate stronger magnetic field. (3) No two field lines ever intersect.",
                    conceptTag = "Magnetic Field Lines"
                ),
                SubjectiveQuestion(
                    id = "sq_sci_12_2",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_12",
                    marks = 2,
                    question = "What is the function of an earth wire? Why is it necessary to earth metallic appliances?",
                    answer = "The earth wire provides a low-resistance conducting path to ground. If live insulation leaks onto a metallic casing (iron, toaster), current safely flows to earth preventing severe electric shock.",
                    conceptTag = "Domestic Safety"
                )
            ),
            practiceExercises = listOf(
                "Draw the magnetic field pattern around a current-carrying solenoid.",
                "Distinguish between overloading and short-circuiting in domestic wiring."
            ),
            textbookEdition = EDITION_PART_2,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 12: Magnetic Effects of Current",
                learningOutcomes = listOf(
                    "Apply Right-Hand Thumb Rule and Fleming's Left-Hand Rule to predict field and force directions.",
                    "Explain domestic circuit wiring, earthing, and fuse protection."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_sci_12_1", DifficultyLevel.EASY, "Knowledge", "How is the magnetic field inside a long straight current-carrying solenoid?", "Uniform and parallel straight lines at all points inside the solenoid."),
                    LbaQuestionItem("lba_sci_12_2", DifficultyLevel.MEDIUM, "Application", "An electric oven of 2 kW power rating is operated in a 220 V domestic circuit with a 5 A fuse. What happens?", "Current I = P/V = 2000/220 ≈ 9.09 A > 5 A. The 5 A fuse wire melts and breaks the circuit to prevent fire."),
                    LbaQuestionItem("lba_sci_12_3", DifficultyLevel.DIFFICULT, "Reasoning", "A positively charged alpha particle projected toward west is deflected toward north by a magnetic field. Find the magnetic field direction.", "Current (alpha motion) = West, Force = North. By Fleming's Left-Hand Rule, the magnetic field is directed Upward.")
                ),
                formativeActivity = "Sketch a schematic domestic wiring diagram showing electricity meter, main fuse, live/neutral/earth wires, and two parallel sockets."
            )
        ),
        ChapterContent(
            id = "sci_13",
            subjectId = SubjectId.SCIENCE,
            chapterNumber = 13,
            unitGroup = "Part 2 • Biology & Ecology",
            title = "Our Environment",
            overview = "Ecosystem components, food chains and trophic levels, 10% energy law, biological magnification, ozone depletion, and waste management.",
            detailedExplanation = "An ecosystem comprises biotic (producers, consumers, decomposers) and abiotic factors. Energy flows unidirectionally through trophic levels obeying Lindeman's 10% law (only 10% of energy passes to the next level, limiting food chains to 3–4 steps). Non-biodegradable pesticides accumulate up the food chain via biological magnification. Stratospheric ozone (O₃) shields Earth from UV radiation; CFCs deplete ozone, regulated under the 1987 UNEP Montreal Protocol. Proper segregation of biodegradable and non-biodegradable waste protects ecosystems.",
            definitions = listOf(
                DefinitionItem("10% Energy Law", "Only about 10% of the energy at one trophic level is transferred to the next higher trophic level; the rest dissipates as heat."),
                DefinitionItem("Biological Magnification", "Progressive increase in concentration of non-biodegradable toxic chemicals (like DDT) at each successive trophic level.")
            ),
            formulasOrGrammar = listOf(
                "Ozone Formation: O₂ —(UV)→ O + O ; O + O₂ → O₃",
                "Unidirectional Energy Flow: Sun → Producers (1%) → Primary → Secondary → Tertiary Consumers (10% each step)",
                "Decomposers (Bacteria & Fungi) recycle organic matter back into soil"
            ),
            revisionNotes = listOf(
                "Human beings occupy the top trophic level in most food chains, so they accumulate the highest concentration of pesticide residues.",
                "Note: 'Sources of Energy' and 'Sustainable Management of Natural Resources' are omitted in the rationalized 2026–27 KTBS syllabus."
            ),
            importantQuestions = listOf(
                SubjectiveQuestion(
                    id = "sq_sci_13_1",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_13",
                    marks = 2,
                    question = "In the food chain Grass → Deer → Lion, if 20,000 J of energy is available to grass, how much energy reaches the lion?",
                    answer = "Deer receives 10% of 20,000 J = 2,000 J. Lion receives 10% of 2,000 J = 200 J.",
                    conceptTag = "10% Law"
                ),
                SubjectiveQuestion(
                    id = "sq_sci_13_2",
                    subjectId = SubjectId.SCIENCE,
                    chapterId = "sci_13",
                    marks = 2,
                    question = "How is ozone formed in the upper atmosphere and why is its depletion a concern?",
                    answer = "UV radiation splits O₂ into free oxygen atoms (O), which combine with O₂ to form O₃. Ozone shields Earth from harmful UV rays that cause skin cancer, cataracts, and crop damage.",
                    conceptTag = "Ozone Layer"
                )
            ),
            practiceExercises = listOf(
                "Differentiate between biodegradable and non-biodegradable wastes with two examples each.",
                "What would happen if all decomposers were eliminated from an ecosystem?"
            ),
            textbookEdition = EDITION_PART_2,
            lbaMaterial = LbaMaterial(
                title = "LBA • Chapter 13: Our Environment",
                learningOutcomes = listOf(
                    "Compute energy transfer across trophic levels using the 10% law.",
                    "Explain biological magnification, ozone layer protection, and waste segregation."
                ),
                questions = listOf(
                    LbaQuestionItem("lba_sci_13_1", DifficultyLevel.EASY, "Knowledge", "Name the main synthetic chemical responsible for ozone layer depletion.", "Chlorofluorocarbons (CFCs)."),
                    LbaQuestionItem("lba_sci_13_2", DifficultyLevel.MEDIUM, "Understanding", "Why do food chains rarely have more than 4 trophic levels?", "Because 90% of energy is lost at every step, leaving very little usable energy beyond the fourth trophic level."),
                    LbaQuestionItem("lba_sci_13_3", DifficultyLevel.DIFFICULT, "Application", "Suggest two eco-friendly school practices to reduce non-biodegradable waste.", "Using reusable steel water bottles/lunchboxes instead of single-use plastics, and segregating wet organic waste for school composting.")
                ),
                formativeActivity = "Audit your household waste for 3 days by separating biodegradable kitchen waste from recyclable plastics and paper."
            )
        )
    )
}
