package com.example.data

import com.example.R
import com.example.model.CarouselQuiz
import com.example.model.CarouselSlide
import com.example.model.Creator
import com.example.model.DailyQuizStory
import com.example.model.DiagramHotspot
import com.example.model.PostFormat
import com.example.model.QaComment
import com.example.model.QaReply
import com.example.model.StudentProfile
import com.example.model.StudyBoard
import com.example.model.StudyPost
import com.example.model.TopicCategory
import com.example.model.VideoNotes

object MockStudyData {

    val currentStudent = StudentProfile(
        name = "Aarav Mehta",
        handle = "@aarav.learns",
        bio = "CS & Bio undergrad • Building visual mental models for algorithms, cell biology, and UI systems.",
        initials = "AM",
        streakDays = 14,
        totalXp = 1280,
        quizzesSolved = 32,
        masteryByTopic = mapOf(
            TopicCategory.CODING to 0.84f,
            TopicCategory.SCIENCE to 0.72f,
            TopicCategory.DESIGN to 0.65f
        )
    )

    val creators = listOf(
        Creator(
            id = "c_maya",
            name = "Maya Lin",
            handle = "@maya.codes",
            role = "Staff Algorithms Mentor",
            initials = "ML",
            avatarColorHex = 0xFF3B49DF,
            followersCount = 28400
        ),
        Creator(
            id = "c_elena",
            name = "Dr. Elena Vance",
            handle = "@dr.elena.bio",
            role = "Molecular Biology PhD",
            initials = "EV",
            avatarColorHex = 0xFF0D9488,
            followersCount = 41200
        ),
        Creator(
            id = "c_leo",
            name = "Leo Takahashi",
            handle = "@leo.quantum",
            role = "Physics Visualist",
            initials = "LT",
            avatarColorHex = 0xFF6366F1,
            followersCount = 19800
        ),
        Creator(
            id = "c_soren",
            name = "Soren Kjeldsen",
            handle = "@soren.ui",
            role = "Design Systems Lead",
            initials = "SK",
            avatarColorHex = 0xFFDB2777,
            followersCount = 33500
        ),
        Creator(
            id = "c_aria",
            name = "Aria Patel",
            handle = "@aria.design",
            role = "Accessibility Engineer",
            initials = "AP",
            avatarColorHex = 0xFFD97706,
            followersCount = 15600
        )
    )

    val initialStories = listOf(
        DailyQuizStory(
            id = "story_1",
            creatorName = "Maya",
            creatorInitials = "ML",
            topicTag = "Algorithms",
            ringColorHex = 0xFF3B49DF,
            hoursRemaining = 18,
            question = "What is the worst-case search time in a balanced Binary Search Tree with N nodes?",
            options = listOf("O(1)", "O(log N)", "O(N)", "O(N log N)"),
            correctIndex = 1,
            explanation = "Each comparison halves the remaining search space, yielding logarithmic O(log N) height.",
            xpReward = 25
        ),
        DailyQuizStory(
            id = "story_2",
            creatorName = "Elena",
            creatorInitials = "EV",
            topicTag = "Biology",
            ringColorHex = 0xFF0D9488,
            hoursRemaining = 14,
            question = "Which organelle modifies, sorts, and packages proteins into vesicles for secretion?",
            options = listOf("Mitochondria", "Lysosome", "Golgi Apparatus", "Centriole"),
            correctIndex = 2,
            explanation = "The Golgi Apparatus receives proteins from the ER and tags them for their final cellular destination.",
            xpReward = 25
        ),
        DailyQuizStory(
            id = "story_3",
            creatorName = "Leo",
            creatorInitials = "LT",
            topicTag = "Physics",
            ringColorHex = 0xFF7C3AED,
            hoursRemaining = 11,
            question = "In the double-slit experiment, what disappears when you measure which slit an electron enters?",
            options = listOf("The electron mass", "The interference pattern", "The electric charge", "The screen glow"),
            correctIndex = 1,
            explanation = "Which-path measurement collapses the superposition, replacing the wave interference bands with two particle clumps.",
            xpReward = 30
        ),
        DailyQuizStory(
            id = "story_4",
            creatorName = "Soren",
            creatorInitials = "SK",
            topicTag = "UI Grid",
            ringColorHex = 0xFFDB2777,
            hoursRemaining = 8,
            question = "What is the minimum recommended touch target size in Material Design 3 for accessibility?",
            options = listOf("24dp × 24dp", "36dp × 36dp", "48dp × 48dp", "64dp × 64dp"),
            correctIndex = 2,
            explanation = "48dp × 48dp (~9mm) ensures comfortable finger tapping and complies with Material & WCAG touch guidelines.",
            xpReward = 20
        ),
        DailyQuizStory(
            id = "story_5",
            creatorName = "Aria",
            creatorInitials = "AP",
            topicTag = "WCAG",
            ringColorHex = 0xFFD97706,
            hoursRemaining = 5,
            question = "What is the minimum contrast ratio required by WCAG AA for normal body text?",
            options = listOf("3.0 : 1", "4.5 : 1", "7.0 : 1", "2.1 : 1"),
            correctIndex = 1,
            explanation = "WCAG Level AA requires at least 4.5:1 for normal text and 3.0:1 for large text (18pt+ or 14pt bold).",
            xpReward = 25
        )
    )

    val initialBoards = listOf(
        StudyBoard(
            id = "board_bio",
            name = "Biology Revision",
            description = "Cell organelles, metabolic pathways & genetics diagrams",
            colorHex = 0xFF0D9488,
            savedPostIds = listOf("post_cell_diagram")
        ),
        StudyBoard(
            id = "board_ui",
            name = "UI Design",
            description = "8dp grids, WCAG typography contrast & layout spacing",
            colorHex = 0xFFDB2777,
            savedPostIds = listOf("post_ui_diagram", "post_wcag_carousel")
        ),
        StudyBoard(
            id = "board_cs",
            name = "Algorithms & CS",
            description = "Trees, Big-O mental models & interview prep",
            colorHex = 0xFF3B49DF,
            savedPostIds = listOf("post_bst_carousel")
        )
    )

    val initialPosts = listOf(
        StudyPost(
            id = "post_bst_carousel",
            creator = creators[0],
            category = TopicCategory.CODING,
            format = PostFormat.EDU_CAROUSEL,
            title = "Binary Search Trees & Why O(log n) Feels Like Magic",
            caption = "Swipe through 3 visual breakdowns to master BST invariants—and test your intuition on Slide 4.",
            tags = listOf("Algorithms", "DataStructures", "Kotlin"),
            timestamp = "2h ago",
            readTimeLabel = "4 slides • 2 min",
            helpfulCount = 342,
            slides = listOf(
                CarouselSlide(
                    id = "s1",
                    stepLabel = "SLIDE 1 OF 4 • CORE CONCEPT",
                    heading = "Half the Tree Disappears Every Step",
                    body = "In a Binary Search Tree, every left descendant is smaller than the root, and every right descendant is larger. Searching 1,000,000 sorted items takes at most ~20 comparisons.",
                    imageRes = R.drawable.img_carousel_algorithms,
                    highlightTip = "Left < Node < Right holds recursively at every single node.",
                    accentColorHex = 0xFF3B49DF
                ),
                CarouselSlide(
                    id = "s2",
                    stepLabel = "SLIDE 2 OF 4 • CLEAN CODE",
                    heading = "Iterative Search in 8 Lines of Kotlin",
                    body = "Prefer an iterative loop over recursion in production to guarantee O(1) extra call-stack memory while keeping O(log n) time.",
                    codeSnippet = """
                        fun searchBst(root: TreeNode?, target: Int): TreeNode? {
                            var curr = root
                            while (curr != null) {
                                curr = when {
                                    target == curr.value -> return curr
                                    target < curr.value  -> curr.left
                                    else                 -> curr.right
                                }
                            }
                            return null
                        }
                    """.trimIndent(),
                    highlightTip = "Space complexity drops from O(h) to O(1) when iterative.",
                    accentColorHex = 0xFF0D9488
                ),
                CarouselSlide(
                    id = "s3",
                    stepLabel = "SLIDE 3 OF 4 • WATCH OUT",
                    heading = "The Skewed Tree Trap",
                    body = "Inserting already-sorted numbers [1, 2, 3, 4, 5] into a plain BST turns it into a linked list! Height degrades to O(n) unless self-balancing (AVL or Red-Black) rotations are used.",
                    highlightTip = "Self-balancing trees keep height h ≈ 1.44 log₂(n).",
                    accentColorHex = 0xFFD97706
                )
            ),
            carouselQuiz = CarouselQuiz(
                question = "Suppose you insert [10, 5, 15, 3, 7] into an empty BST. Which traversal outputs them in sorted ascending order?",
                options = listOf(
                    "Pre-order (Root → Left → Right)",
                    "In-order (Left → Root → Right)",
                    "Post-order (Left → Right → Root)",
                    "Level-order (Breadth-First)"
                ),
                correctIndex = 1,
                explanation = "In-order traversal visits all smaller left values first, then the root, then larger right values—always producing sorted output for a valid BST!"
            ),
            comments = listOf(
                QaComment(
                    id = "q1",
                    authorName = "Devika Nair",
                    authorHandle = "@devika.cs",
                    authorInitials = "DN",
                    avatarColorHex = 0xFF6366F1,
                    text = "When do real standard libraries choose Red-Black trees over AVL trees?",
                    timestamp = "1h ago",
                    upvotes = 29,
                    isPinnedBestAnswer = true,
                    replies = listOf(
                        QaReply(
                            id = "r1",
                            authorName = "Maya Lin",
                            authorHandle = "@maya.codes",
                            authorInitials = "ML",
                            avatarColorHex = 0xFF3B49DF,
                            text = "Great question! Red-Black trees (used in Java TreeMap & C++ std::map) allow slightly looser balance, which means fewer rotations during frequent insertions and deletions.",
                            timestamp = "48m ago",
                            isOriginalPoster = true
                        )
                    )
                ),
                QaComment(
                    id = "q2",
                    authorName = "Samir K.",
                    authorHandle = "@samir.dev",
                    authorInitials = "SK",
                    avatarColorHex = 0xFF0D9488,
                    text = "Does Kotlin's sortedMapOf() use a Red-Black tree under the hood on JVM?",
                    timestamp = "35m ago",
                    upvotes = 11,
                    isPinnedBestAnswer = false,
                    replies = listOf(
                        QaReply(
                            id = "r2",
                            authorName = "Maya Lin",
                            authorHandle = "@maya.codes",
                            authorInitials = "ML",
                            avatarColorHex = 0xFF3B49DF,
                            text = "Yes! sortedMapOf() returns java.util.TreeMap on the JVM, which is a Red-Black tree.",
                            timestamp = "20m ago",
                            isOriginalPoster = true
                        )
                    )
                )
            )
        ),
        StudyPost(
            id = "post_cell_diagram",
            creator = creators[1],
            category = TopicCategory.SCIENCE,
            format = PostFormat.ANNOTATED_DIAGRAM,
            title = "Inside the Eukaryotic Cell: Interactive Organelle Map",
            caption = "Tap any numbered hotspot pin on the cross-section to inspect its structure and metabolic role.",
            tags = listOf("Biology", "CellStructure", "PreMed"),
            timestamp = "4h ago",
            readTimeLabel = "4 hotspots • 3 min",
            helpfulCount = 518,
            diagramImageRes = R.drawable.img_diagram_cell,
            diagramHotspots = listOf(
                DiagramHotspot(
                    id = "hs_nucleus",
                    number = 1,
                    label = "Nucleus & Nucleolus",
                    definition = "Double-membrane control center housing chromosomal DNA and coordinating transcription and ribosome assembly.",
                    keyFact = "Nuclear pores regulate selective mRNA export into the cytoplasm.",
                    xFraction = 0.62f,
                    yFraction = 0.39f
                ),
                DiagramHotspot(
                    id = "hs_mito",
                    number = 2,
                    label = "Mitochondrion",
                    definition = "Powerhouse organelle with folded inner cristae where oxidative phosphorylation generates cellular ATP.",
                    keyFact = "Contains its own circular mtDNA inherited maternally.",
                    xFraction = 0.46f,
                    yFraction = 0.21f
                ),
                DiagramHotspot(
                    id = "hs_er",
                    number = 3,
                    label = "Rough Endoplasmic Reticulum",
                    definition = "Ribosome-studded membrane network contiguous with the nuclear envelope that folds and glycosylates secretory proteins.",
                    keyFact = "Smooth ER nearby handles lipid synthesis and detoxification.",
                    xFraction = 0.49f,
                    yFraction = 0.56f
                ),
                DiagramHotspot(
                    id = "hs_golgi",
                    number = 4,
                    label = "Golgi Apparatus",
                    definition = "Stacked cisternae acting as the post office of the cell—modifying, sorting, and dispatching cargo vesicles.",
                    keyFact = "Receives vesicles at the cis face and buds them off the trans face.",
                    xFraction = 0.39f,
                    yFraction = 0.68f
                )
            ),
            comments = listOf(
                QaComment(
                    id = "q_bio1",
                    authorName = "Nadia Brooks",
                    authorHandle = "@nadia.med",
                    authorInitials = "NB",
                    avatarColorHex = 0xFFDB2777,
                    text = "Why are mitochondrial inner membranes folded into cristae instead of being smooth?",
                    timestamp = "3h ago",
                    upvotes = 44,
                    isPinnedBestAnswer = true,
                    replies = listOf(
                        QaReply(
                            id = "r_bio1",
                            authorName = "Dr. Elena Vance",
                            authorHandle = "@dr.elena.bio",
                            authorInitials = "EV",
                            avatarColorHex = 0xFF0D9488,
                            text = "Folding dramatically increases surface area so thousands of ATP synthase complexes and electron transport chains can pack into a single mitochondrion!",
                            timestamp = "2h ago",
                            isOriginalPoster = true
                        )
                    )
                )
            )
        ),
        StudyPost(
            id = "post_quantum_reel",
            creator = creators[2],
            category = TopicCategory.SCIENCE,
            format = PostFormat.BITE_SIZED_VIDEO,
            title = "Wave-Particle Duality & The Double-Slit Paradox",
            caption = "Watch how probability waves interfere—even when electrons are fired one at a time. Expand the notes drawer below for the de Broglie equation.",
            tags = listOf("Physics", "QuantumMechanics", "STEM"),
            timestamp = "6h ago",
            readTimeLabel = "0:45 Reel",
            helpfulCount = 689,
            videoNotes = VideoNotes(
                durationSeconds = 45,
                themeMode = "quantum",
                coverRes = R.drawable.img_reel_quantum,
                formulaOrCodeTitle = "de Broglie Wavelength & Probability Amplitude",
                formulaOrCode = """
                    λ = h / p = h / (m · v)
                    P(x) = |Ψ₁(x) + Ψ₂(x)|²
                    // Constructive interference: Δφ = 2πn
                """.trimIndent(),
                keyTakeaways = listOf(
                    "Every particle carries an associated matter wave whose wavelength λ scales inversely with momentum p.",
                    "Firing single electrons sequentially still builds an interference pattern over time—each electron interferes with itself.",
                    "Placing a which-path detector entangles the electron with the sensor, erasing the phase coherence between Ψ₁ and Ψ₂."
                ),
                captions = listOf(
                    "0:00 — Fire electrons one by one toward two microscopic slits...",
                    "0:12 — Each electron passes as a probability wave Ψ₁ + Ψ₂",
                    "0:26 — Peaks reinforce; troughs cancel into dark nodal bands",
                    "0:38 — Observe a slit → superposition collapses into two bands"
                )
            ),
            comments = listOf(
                QaComment(
                    id = "q_phys1",
                    authorName = "Owen Chen",
                    authorHandle = "@owen.astro",
                    authorInitials = "OC",
                    avatarColorHex = 0xFFD97706,
                    text = "Does the interference pattern still vanish if we don't look at the detector readout until later?",
                    timestamp = "5h ago",
                    upvotes = 62,
                    isPinnedBestAnswer = true,
                    replies = listOf(
                        QaReply(
                            id = "r_phys1",
                            authorName = "Leo Takahashi",
                            authorHandle = "@leo.quantum",
                            authorInitials = "LT",
                            avatarColorHex = 0xFF6366F1,
                            text = "Yes! It's not human consciousness—it's the physical interaction (entanglement) with the detector that records which-way information in the environment.",
                            timestamp = "4h ago",
                            isOriginalPoster = true
                        )
                    )
                )
            )
        ),
        StudyPost(
            id = "post_ui_diagram",
            creator = creators[3],
            category = TopicCategory.DESIGN,
            format = PostFormat.ANNOTATED_DIAGRAM,
            title = "8dp Baseline Grid & Mobile Card Hierarchy Blueprint",
            caption = "Why clean apps feel effortless: tap the 4 layout hotspots to inspect spacing tokens, proportions, and touch ergonomics.",
            tags = listOf("UIDesign", "Material3", "DesignSystems"),
            timestamp = "9h ago",
            readTimeLabel = "4 hotspots • 2 min",
            helpfulCount = 415,
            diagramImageRes = R.drawable.img_diagram_ui_grid,
            diagramHotspots = listOf(
                DiagramHotspot(
                    id = "hs_grid",
                    number = 1,
                    label = "8dp Baseline Rhythm",
                    definition = "All margins, gutters, and vertical spacing snap to multiples of 8dp (or 4dp for tight icon/text pairs).",
                    keyFact = "Eliminates arbitrary magic numbers across phone and tablet breakpoints.",
                    xFraction = 0.68f,
                    yFraction = 0.25f
                ),
                DiagramHotspot(
                    id = "hs_media",
                    number = 2,
                    label = "16:9 / Golden Media Anchor",
                    definition = "Consistent aspect-ratio media container anchors visual weight at the top of the card before text scanning begins.",
                    keyFact = "Rounded 16dp corners soften card density and clarify containment.",
                    xFraction = 0.49f,
                    yFraction = 0.34f
                ),
                DiagramHotspot(
                    id = "hs_type",
                    number = 3,
                    label = "3-Tier Type Hierarchy",
                    definition = "Title (Bold 18sp), Supporting Body (14sp, 65% contrast), and Metadata Label (12sp) create instant scannability.",
                    keyFact = "Limit card text width to ~60 characters for comfortable reading.",
                    xFraction = 0.46f,
                    yFraction = 0.51f
                ),
                DiagramHotspot(
                    id = "hs_cta",
                    number = 4,
                    label = "48dp Primary Action Row",
                    definition = "Primary CTA pill and icon actions maintain >= 48dp touch height and clear horizontal separation.",
                    keyFact = "Bottom-aligned actions sit naturally inside the thumb comfort arc.",
                    xFraction = 0.52f,
                    yFraction = 0.83f
                )
            ),
            comments = listOf(
                QaComment(
                    id = "q_ui1",
                    authorName = "Hana Park",
                    authorHandle = "@hana.ux",
                    authorInitials = "HP",
                    avatarColorHex = 0xFF3B49DF,
                    text = "When should we break the 8dp grid and use 4dp or 2dp instead?",
                    timestamp = "7h ago",
                    upvotes = 19,
                    isPinnedBestAnswer = false,
                    replies = emptyList()
                )
            )
        ),
        StudyPost(
            id = "post_wcag_carousel",
            creator = creators[4],
            category = TopicCategory.DESIGN,
            format = PostFormat.EDU_CAROUSEL,
            title = "Accessible Color Tokens & Contrast Ratios in Practice",
            caption = "Stop guessing hex contrast! Swipe through the 3 core rules and solve the final contrast quiz.",
            tags = listOf("Accessibility", "WCAG", "ColorTokens"),
            timestamp = "1d ago",
            readTimeLabel = "4 slides • 2 min",
            helpfulCount = 276,
            slides = listOf(
                CarouselSlide(
                    id = "w1",
                    stepLabel = "SLIDE 1 OF 4 • CONTRAST RULE",
                    heading = "4.5:1 Is Your Everyday Floor",
                    body = "Body text under 18pt (or 14pt bold) must achieve at least a 4.5:1 luminance contrast ratio against its surface background so low-vision readers and sunlit screens stay legible.",
                    highlightTip = "Large headlines (18pt+ / 24px+) require a minimum of 3.0:1.",
                    accentColorHex = 0xFFD97706
                ),
                CarouselSlide(
                    id = "w2",
                    stepLabel = "SLIDE 2 OF 4 • SEMANTIC TOKENS",
                    heading = "Pair 'Surface' + 'OnSurface' Tokens",
                    body = "Never hardcode gray #999999 on cards! Instead, define semantic pairs in Compose so Light and Dark themes automatically guarantee contrast.",
                    codeSnippet = """
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ) {
                            Text("Guaranteed AA Contrast")
                        }
                    """.trimIndent(),
                    highlightTip = "Semantic tokens prevent invisible text when toggling Dark Mode.",
                    accentColorHex = 0xFF3B49DF
                ),
                CarouselSlide(
                    id = "w3",
                    stepLabel = "SLIDE 3 OF 4 • COLORBLIND SAFETY",
                    heading = "Never Rely on Color Alone",
                    body = "Roughly 1 in 12 men experience red-green color deficiency. Always pair green/red status colors with explicit icons (✓ / ✕) or text labels.",
                    highlightTip = "Icon + Color + Label = 100% unambiguous feedback.",
                    accentColorHex = 0xFF0D9488
                )
            ),
            carouselQuiz = CarouselQuiz(
                question = "You place a 12sp caption in light gray (#94A3B8) on a pure white (#FFFFFF) card (~2.5:1 contrast). How do you fix it for WCAG AA?",
                options = listOf(
                    "Add a drop shadow behind the card",
                    "Darken the text token to Slate-600 (#475569, ~7.5:1)",
                    "Reduce the font size to 10sp",
                    "Use italics instead of regular weight"
                ),
                correctIndex = 1,
                explanation = "Slate-600 (#475569) on white delivers ~7.5:1 contrast—exceeding both WCAG AA (4.5:1) and AAA (7.0:1)!"
            ),
            comments = listOf(
                QaComment(
                    id = "q_w1",
                    authorName = "Carlos Mendez",
                    authorHandle = "@carlos.ui",
                    authorInitials = "CM",
                    avatarColorHex = 0xFF0D9488,
                    text = "Do disabled buttons also have to pass the 4.5:1 contrast check?",
                    timestamp = "18h ago",
                    upvotes = 23,
                    isPinnedBestAnswer = true,
                    replies = listOf(
                        QaReply(
                            id = "r_w1",
                            authorName = "Aria Patel",
                            authorHandle = "@aria.design",
                            authorInitials = "AP",
                            avatarColorHex = 0xFFD97706,
                            text = "Strictly speaking, WCAG 1.4.3 exempts inactive/disabled UI controls—but keeping disabled labels at least ~3:1 still helps users understand why an action isn't ready yet.",
                            timestamp = "16h ago",
                            isOriginalPoster = true
                        )
                    )
                )
            )
        )
    )
}
