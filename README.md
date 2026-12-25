# MedCore

An **offline-first Android study vault** that opens straight to your four core subject folders and files each document by subject and chapter/topic.

## Home Screen

🔍 *Search all files*

| | |
|:---:|:---:|
| 💊 **Pharmacology** | ⚖️ **Forensic** |
| 🔬 **Pathology** | 🦠 **Microbiology** |

🕘 *Recent files* · ➕ *Import* · 📥 *Inbox* · 📚 *Library*

## Core Features (v1)

- **Subject folders & chapters**: Tapping a folder expands into its chapters/topics holding PDFs, slides, photos, and voice notes.
- **One-tap import**: Receives files shared directly from **WhatsApp** or **Telegram** via Android `ACTION_SEND` / `ACTION_SEND_MULTIPLE` intent filters, plus local SAF document picking.
- **Auto-sorting**: Offline keyword classifier (`AutoSorter.kt`) suggests a subject and topic with confidence and matched keywords; you confirm in **Inbox**.
- **Full-text search + OCR**: Room `@Fts4` index searches filenames, titles, annotations, tags, and scanned-page text extracted on-device via **ML Kit Text Recognition**.
- **Study tags**: Mark material as *High-yield*, *Viva*, *Past question*, or *Weak topic*.
- **Duplicate detection**: SHA-256 content hashing flags repeated copies before filing.
- **Other screens**:
  1. **Library**: Extra subjects (`Anatomy`, `Physiology`, `Biochemistry`).
  2. **Inbox**: Unsorted files awaiting confirmation.
  3. **Viewer**: Highlights, annotations, bookmarks, tags, and indexed OCR text.

> **Privacy:** Keep identifiable patient or case photos out unless you have permission and can protect them.

## Tech Stack & Build Order

- Kotlin, Jetpack Compose (Material 3 + `SharedTransitionLayout`), Room with FTS4, and ML Kit Text Recognition (on-device OCR).
1. Home grid, folders, import, and viewer.
2. Search, tags, and duplicate detection.
3. OCR and auto-sorting.
4. *(Add later)* Spaced-revision reminders, textbook-checked summaries/flashcards/MCQs, cloud backup & batchmate sharing.

## Interaction Design (from `21ar/open-ui`)

1. **[Trackables Card Morph to Screen (`1925098757`)](https://github.com/21ar/open-ui/blob/main/guides/references/1925098757/DESIGN.md)** — Applied to the 2×2 core subject grid (and Library cards) opening into `SubjectFolderScreen`.
   - **Trigger**: Tap or keyboard `Enter`/`Space` on a subject folder card.
   - **Persistent anchor**: Card container (`sharedBounds`), emoji badge, and title (`sharedElement`).
   - **Settle**: Fluid spring (`dampingRatio = 0.86f`, `stiffness = Spring.StiffnessMediumLow`); reverses smoothly on Back/`Esc` and switches to `snap()` under reduced motion.
2. **[Google AI Mode Search Morph (`1851038948`)](https://github.com/21ar/open-ui/blob/main/guides/references/1851038948/DESIGN.md)** — Applied to the `Search all files` bar expanding into `SearchScreen`.
   - **Trigger**: Tap on the search pill, or keyboard `Ctrl+K` / `/`.
   - **Persistent anchor**: Search pill container (`sharedBounds`), magnifying glass icon (`sharedElement`), and continuous query/caret state.
   - **Settle**: Home grid fades out (`140ms`), search bar settles at the top (`dampingRatio = 0.90f`), and tag filter pills stagger in (`40ms` step) without blocking typing; stagger and vertical travel are disabled under reduced motion.

## Accessibility & Input

- **Touch**: Full-card hit targets and one-tap Inbox confirmation.
- **Keyboard**: `Ctrl+K` or `/` opens Search, `Enter`/`Space` opens focused cards/rows, `Esc` navigates back.
- **Reduced motion**: Reads `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` automatically, with an in-app **Motion / Still** toggle in the Home header.
