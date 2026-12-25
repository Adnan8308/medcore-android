package com.medcore.app.data

data class AutoSortSuggestion(
    val subjectId: String,
    val topicId: String?,
    val confidence: Float,
    val reason: String
)

/**
 * Fully offline keyword-based auto-sorter.
 * Always suggests a subject & topic so the user can confirm in one tap.
 */
object AutoSorter {

    private val subjectKeywords: Map<String, List<String>> = mapOf(
        "pharma" to listOf(
            "drug", "dose", "receptor", "atropine", "cholinergic", "beta blocker",
            "ace", "enalapril", "lisinopril", "antibiotic", "penicillin", "cephalosporin",
            "antimicrobial", "pharma", "analgesic", "opioid", "ans", "cvs", "pharmacokinetics"
        ),
        "forensic" to listOf(
            "forensic", "autopsy", "post-mortem", "rigor", "algor", "livor",
            "injury", "wound", "fracture", "toxicology", "poison", "snakebite",
            "viper", "elapid", "asv", "jurisprudence", "ipc", "section", "consent"
        ),
        "patho" to listOf(
            "pathology", "necrosis", "apoptosis", "inflammation", "granuloma",
            "neoplasia", "carcinoma", "sarcoma", "anemia", "microcytic", "megaloblastic",
            "neutrophil", "biopsy", "glomerul", "renal", "hematology"
        ),
        "micro" to listOf(
            "micro", "bacteria", "gram", "staph", "strep", "catalase", "coagulase",
            "virus", "viral", "hiv", "hepatitis", "fungi", "parasite", "malaria",
            "immunology", "hypersensitivity", "ige", "vaccine", "culture"
        ),
        "anat" to listOf("anatomy", "foramen", "nerve", "muscle", "artery", "plexus", "thorax", "limb"),
        "physio" to listOf("physiology", "cardiac output", "gfr", "nephron", "action potential", "hormone"),
        "biochem" to listOf("biochemistry", "enzyme", "glycolysis", "krebs", "atp", "dna", "rna", "vitamin")
    )

    private val topicKeywords: Map<String, List<String>> = mapOf(
        "pharma_ans" to listOf("atropine", "cholinergic", "muscarinic", "adrenergic", "ans"),
        "pharma_abx" to listOf("penicillin", "cephalosporin", "antibiotic", "antimicrobial", "mrsa"),
        "pharma_cvs" to listOf("ace", "enalapril", "lisinopril", "beta blocker", "hypertension", "angiotensin"),
        "pharma_cns" to listOf("opioid", "analgesic", "sedative", "epilepsy", "cns"),
        "forensic_inj" to listOf("wound", "injury", "bruise", "laceration", "firearm"),
        "forensic_tox" to listOf("poison", "toxicology", "snakebite", "viper", "organophosphate"),
        "forensic_pm" to listOf("rigor", "algor", "livor", "post-mortem", "autopsy"),
        "forensic_law" to listOf("section", "consent", "negligence", "jurisprudence", "law"),
        "patho_cell" to listOf("necrosis", "apoptosis", "inflammation", "granuloma"),
        "patho_neo" to listOf("neoplasia", "tumor", "carcinoma", "sarcoma", "metastasis"),
        "patho_hema" to listOf("anemia", "hemoglobin", "leukemia", "rdw", "mcv"),
        "patho_renal" to listOf("glomerul", "nephrotic", "nephritic", "renal"),
        "micro_bact" to listOf("gram", "staph", "strep", "catalase", "coagulase"),
        "micro_imm" to listOf("hypersensitivity", "ige", "antibody", "complement", "vaccine"),
        "micro_viro" to listOf("virus", "viral", "hiv", "hepatitis", "influenza"),
        "micro_para" to listOf("parasite", "malaria", "plasmodium", "amoeba")
    )

    fun suggest(fileName: String, title: String, ocrText: String): AutoSortSuggestion {
        val haystack = "$fileName $title $ocrText".lowercase()
        var bestSubject = "pharma"
        var bestScore = 0
        var matchedWords = emptyList<String>()

        for ((subjectId, words) in subjectKeywords) {
            val hits = words.filter { haystack.contains(it) }
            if (hits.size > bestScore) {
                bestScore = hits.size
                bestSubject = subjectId
                matchedWords = hits
            }
        }

        val bestTopic = topicKeywords
            .filterKeys { it.startsWith("${bestSubject}_") }
            .maxByOrNull { (_, words) -> words.count { haystack.contains(it) } }
            ?.takeIf { (_, words) -> words.any { haystack.contains(it) } }
            ?.key

        val confidence = if (bestScore == 0) {
            0.35f
        } else {
            (0.58f + bestScore * 0.11f).coerceAtMost(0.96f)
        }

        val reason = if (matchedWords.isEmpty()) {
            "No strong keywords yet — please confirm folder"
        } else {
            "Matched keywords: ${matchedWords.take(4).joinToString(", ")}"
        }

        return AutoSortSuggestion(
            subjectId = bestSubject,
            topicId = bestTopic,
            confidence = confidence,
            reason = reason
        )
    }
}
