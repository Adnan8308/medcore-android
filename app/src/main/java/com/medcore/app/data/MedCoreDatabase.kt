package com.medcore.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        SubjectEntity::class,
        TopicEntity::class,
        DocumentEntity::class,
        DocumentFtsEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class MedCoreDatabase : RoomDatabase() {
    abstract fun medCoreDao(): MedCoreDao

    companion object {
        @Volatile
        private var INSTANCE: MedCoreDatabase? = null

        fun getInstance(context: Context): MedCoreDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): MedCoreDatabase {
            lateinit var db: MedCoreDatabase
            db = Room.databaseBuilder(
                context.applicationContext,
                MedCoreDatabase::class.java,
                "medcore_offline.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(sqliteDb: SupportSQLiteDatabase) {
                        super.onCreate(sqliteDb)
                        CoroutineScope(Dispatchers.IO).launch {
                            SeedData.populate(db.medCoreDao())
                        }
                    }
                })
                .build()
            return db
        }
    }
}

object SeedData {
    suspend fun populate(dao: MedCoreDao) {
        if (dao.countSubjects() > 0) return

        val subjects = listOf(
            // Core 4 home folders
            SubjectEntity("pharma", "Pharmacology", "💊", "ANS · Antimicrobials · CVS", 0xFF38BDF8, true, 0),
            SubjectEntity("forensic", "Forensic", "⚖️", "Injuries · Toxicology · Law", 0xFFF43F5E, true, 1),
            SubjectEntity("patho", "Pathology", "🔬", "General · Hematology · Systemic", 0xFFA855F7, true, 2),
            SubjectEntity("micro", "Microbiology", "🦠", "Bacteriology · Virology · Immuno", 0xFF10B981, true, 3),
            // Library extra subjects
            SubjectEntity("anat", "Anatomy", "🦴", "Upper limb · Neuro · Thorax", 0xFFF59E0B, false, 4),
            SubjectEntity("physio", "Physiology", "🫀", "CVS · Renal · Endocrine", 0xFFEC4899, false, 5),
            SubjectEntity("biochem", "Biochemistry", "🧬", "Metabolism · Enzymes · Genetics", 0xFF6366F1, false, 6)
        )

        val topics = listOf(
            TopicEntity("pharma_ans", "pharma", 1, "Autonomic Nervous System", 0),
            TopicEntity("pharma_abx", "pharma", 2, "Antimicrobials", 1),
            TopicEntity("pharma_cvs", "pharma", 3, "Cardiovascular Drugs", 2),
            TopicEntity("pharma_cns", "pharma", 4, "CNS & Analgesics", 3),

            TopicEntity("forensic_inj", "forensic", 1, "Mechanical Injuries", 0),
            TopicEntity("forensic_tox", "forensic", 2, "Toxicology & Poisons", 1),
            TopicEntity("forensic_pm", "forensic", 3, "Post-mortem Changes", 2),
            TopicEntity("forensic_law", "forensic", 4, "Medical Jurisprudence", 3),

            TopicEntity("patho_cell", "patho", 1, "Cell Injury & Inflammation", 0),
            TopicEntity("patho_neo", "patho", 2, "Neoplasia", 1),
            TopicEntity("patho_hema", "patho", 3, "Hematology & Anemias", 2),
            TopicEntity("patho_renal", "patho", 4, "Renal Pathology", 3),

            TopicEntity("micro_bact", "micro", 1, "General Bacteriology", 0),
            TopicEntity("micro_imm", "micro", 2, "Immunology", 1),
            TopicEntity("micro_viro", "micro", 3, "Virology", 2),
            TopicEntity("micro_para", "micro", 4, "Parasitology", 3),

            TopicEntity("anat_neuro", "anat", 1, "Neuroanatomy", 0),
            TopicEntity("physio_renal", "physio", 1, "Renal Physiology", 0),
            TopicEntity("biochem_met", "biochem", 1, "Carbohydrate Metabolism", 0)
        )

        val now = System.currentTimeMillis()
        val hour = 3_600_000L

        val documents = listOf(
            DocumentEntity(
                id = "doc_1",
                title = "Cholinergic & Anticholinergic Drugs",
                fileName = "ANS_Cholinergics_Summary.pdf",
                fileType = FileType.PDF.name,
                mimeType = "application/pdf",
                contentUri = "local://seed/ans_cholinergics.pdf",
                contentHash = "sha256_ans_cholinergics_001",
                sizeBytes = 2_480_000L,
                subjectId = "pharma",
                topicId = "pharma_ans",
                ocrText = "Atropine blocks muscarinic receptors competitively. Organophosphate poisoning causes cholinergic crisis: SLUDGE, miosis, bronchorrhea. Treat with atropine and pralidoxime.",
                tagsCsv = "high-yield,viva",
                sourceApp = "Local",
                isBookmarked = true,
                highlightSummary = "Atropine vs Pralidoxime dosing in OP poisoning.",
                annotationNotes = "Common viva comparison: physostigmine crosses BBB, neostigmine does not.",
                lastOpenedAt = now - 1 * hour,
                createdAt = now - 48 * hour
            ),
            DocumentEntity(
                id = "doc_2",
                title = "Beta-Lactams & Resistance Table",
                fileName = "Antimicrobials_BetaLactams.pptx",
                fileType = FileType.SLIDE.name,
                mimeType = "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                contentUri = "local://seed/betalactams.pptx",
                contentHash = "sha256_betalactams_002",
                sizeBytes = 5_120_000L,
                subjectId = "pharma",
                topicId = "pharma_abx",
                ocrText = "Penicillin G, ampicillin, piperacillin-tazobactam, cephalosporins generations 1 to 5. MRSA uses altered PBP2a.",
                tagsCsv = "high-yield,past-question",
                sourceApp = "Telegram",
                lastOpenedAt = now - 6 * hour,
                createdAt = now - 72 * hour
            ),
            DocumentEntity(
                id = "doc_3",
                title = "Rigor Mortis & Algor Mortis Timeline",
                fileName = "PostMortem_Changes_Notes.jpg",
                fileType = FileType.PHOTO.name,
                mimeType = "image/jpeg",
                contentUri = "local://seed/pm_timeline.jpg",
                contentHash = "sha256_pm_timeline_003",
                sizeBytes = 1_340_000L,
                subjectId = "forensic",
                topicId = "forensic_pm",
                ocrText = "Rigor mortis starts 1-2 hours after death in small muscles of eyelids and jaw, complete in 12 hours, passes off in 24-36 hours.",
                tagsCsv = "viva,weak-topic",
                sourceApp = "WhatsApp",
                isBookmarked = true,
                annotationNotes = "Verify temperature adjustments for Bangladesh humid climate.",
                lastOpenedAt = now - 3 * hour,
                createdAt = now - 36 * hour
            ),
            DocumentEntity(
                id = "doc_4",
                title = "Snakebite & Organophosphate Toxicology",
                fileName = "Toxicology_OP_Viper.pdf",
                fileType = FileType.PDF.name,
                mimeType = "application/pdf",
                contentUri = "local://seed/tox_viper.pdf",
                contentHash = "sha256_tox_viper_004",
                sizeBytes = 3_910_000L,
                subjectId = "forensic",
                topicId = "forensic_tox",
                ocrText = "Elapid vs Viperine bite. 20-minute whole blood clotting test. Antisnake venom (ASV) indications. Gastric lavage contraindications in corrosives.",
                tagsCsv = "high-yield,past-question",
                sourceApp = "Local",
                lastOpenedAt = now - 10 * hour,
                createdAt = now - 96 * hour
            ),
            DocumentEntity(
                id = "doc_5",
                title = "Acute vs Chronic Inflammation",
                fileName = "Inflammation_Mediators.pdf",
                fileType = FileType.PDF.name,
                mimeType = "application/pdf",
                contentUri = "local://seed/inflammation.pdf",
                contentHash = "sha256_inflammation_005",
                sizeBytes = 4_200_000L,
                subjectId = "patho",
                topicId = "patho_cell",
                ocrText = "Neutrophils dominate acute inflammation. Macrophages and lymphocytes dominate chronic. Granuloma consists of epithelioid cells and Langhans giant cells.",
                tagsCsv = "high-yield",
                sourceApp = "Local",
                lastOpenedAt = now - 4 * hour,
                createdAt = now - 120 * hour
            ),
            DocumentEntity(
                id = "doc_6",
                title = "Megaloblastic vs Microcytic Anemia Viva",
                fileName = "Anemia_Viva_Recap.m4a",
                fileType = FileType.VOICE_NOTE.name,
                mimeType = "audio/mp4",
                contentUri = "local://seed/anemia_viva.m4a",
                contentHash = "sha256_anemia_viva_006",
                sizeBytes = 1_850_000L,
                subjectId = "patho",
                topicId = "patho_hema",
                ocrText = "Voice transcript: Hypersegmented neutrophils suggest B12 or folate deficiency. High RDW with low MCV points toward iron deficiency anemia.",
                tagsCsv = "viva,weak-topic",
                sourceApp = "Local",
                lastOpenedAt = now - 8 * hour,
                createdAt = now - 60 * hour
            ),
            DocumentEntity(
                id = "doc_7",
                title = "Gram-Positive Cocci Flowchart",
                fileName = "GramPositive_Staph_Strep.jpg",
                fileType = FileType.PHOTO.name,
                mimeType = "image/jpeg",
                contentUri = "local://seed/gram_pos.jpg",
                contentHash = "sha256_gram_pos_007",
                sizeBytes = 980_000L,
                subjectId = "micro",
                topicId = "micro_bact",
                ocrText = "Catalase positive: Staphylococcus. Coagulase positive: S. aureus. Optochin sensitive: S. pneumoniae. Bacitracin sensitive: S. pyogenes.",
                tagsCsv = "high-yield,viva",
                sourceApp = "Telegram",
                isBookmarked = true,
                lastOpenedAt = now - 2 * hour,
                createdAt = now - 24 * hour
            ),
            DocumentEntity(
                id = "doc_8",
                title = "Hypersensitivity Types I–IV",
                fileName = "Immunology_Hypersensitivity.pptx",
                fileType = FileType.SLIDE.name,
                mimeType = "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                contentUri = "local://seed/hypersensitivity.pptx",
                contentHash = "sha256_hypersensitivity_008",
                sizeBytes = 3_100_000L,
                subjectId = "micro",
                topicId = "micro_imm",
                ocrText = "Type I IgE anaphylaxis. Type II cytotoxic antibody. Type III immune complex serum sickness. Type IV delayed T-cell tuberculin test.",
                tagsCsv = "past-question",
                sourceApp = "WhatsApp",
                lastOpenedAt = now - 14 * hour,
                createdAt = now - 140 * hour
            ),
            DocumentEntity(
                id = "doc_9",
                title = "Cranial Nerves Exit Foramina",
                fileName = "Neuroanatomy_Foramina.pdf",
                fileType = FileType.PDF.name,
                mimeType = "application/pdf",
                contentUri = "local://seed/foramina.pdf",
                contentHash = "sha256_foramina_009",
                sizeBytes = 1_600_000L,
                subjectId = "anat",
                topicId = "anat_neuro",
                ocrText = "Superior orbital fissure: CN III, IV, V1, VI. Foramen rotundum: V2. Foramen ovale: V3. Jugular foramen: IX, X, XI.",
                tagsCsv = "high-yield",
                sourceApp = "Local",
                lastOpenedAt = now - 20 * hour,
                createdAt = now - 200 * hour
            ),
            // Inbox items awaiting confirmation
            DocumentEntity(
                id = "inbox_1",
                title = "ACE Inhibitors & ARBs Handout",
                fileName = "WA_ACE_Inhibitors_2026.pdf",
                fileType = FileType.PDF.name,
                mimeType = "application/pdf",
                contentUri = "local://inbox/wa_ace.pdf",
                contentHash = "sha256_inbox_ace_101",
                sizeBytes = 1_120_000L,
                subjectId = null,
                topicId = null,
                ocrText = "Captopril, enalapril, lisinopril block ACE, reduce angiotensin II, increase bradykinin causing dry cough.",
                tagsCsv = "high-yield",
                isInbox = true,
                suggestedSubjectId = "pharma",
                suggestedTopicId = "pharma_cvs",
                suggestionConfidence = 0.94f,
                suggestionReason = "Matched keywords: ACE, enalapril, lisinopril, angiotensin",
                sourceApp = "WhatsApp",
                createdAt = now - 1 * hour
            ),
            DocumentEntity(
                id = "inbox_2",
                title = "Beta-Lactams & Resistance (copy)",
                fileName = "TG_Antimicrobials_BetaLactams_dup.pptx",
                fileType = FileType.SLIDE.name,
                mimeType = "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                contentUri = "local://inbox/tg_dup.pptx",
                contentHash = "sha256_betalactams_002", // intentional duplicate match
                sizeBytes = 5_120_000L,
                subjectId = null,
                topicId = null,
                ocrText = "Penicillin G, ampicillin, cephalosporins generations 1 to 5.",
                tagsCsv = "past-question",
                isInbox = true,
                suggestedSubjectId = "pharma",
                suggestedTopicId = "pharma_abx",
                suggestionConfidence = 0.89f,
                suggestionReason = "Matched keywords: penicillin, cephalosporin, antimicrobial",
                duplicateOfId = "doc_2",
                sourceApp = "Telegram",
                createdAt = now - 30 * 60_000L
            )
        )

        dao.insertSubjects(subjects)
        dao.insertTopics(topics)
        dao.insertDocuments(documents)
    }
}
