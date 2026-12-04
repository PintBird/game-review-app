Date  -  Person  -   Prompt(Copy Past Exact Prompt)  -   What the AI produced(Summary)  -    What you changed or rejected, and why 

11/28 - Piotr - Implement the JDK class using our existing Class skeleton while keeping existing method signatures and behavior intact. Handle edge cases cleanly, explain key implementation choices briefly, and do not alter unrelated classes or public interfaces unless necessary. - reformated our file strucutre to work with JDK so moved all our files into src/main/java/lootbox, then rewrote our readme to know how to access said file - Two methods in the original skeleton had non-standard capitalization, which tempted a cleanup pass, but renaming them would break existing interface contracts across the package.

11/29 - Piotr - Update my Java implementation in [path/to/your/src or Activity/Controller] to match the layout in the attached LootBox screen and add a functional game search bar:
2. Functional Search Behavior:
   - Filter games dynamically as the user types (case-insensitive match on game title, and optionally genre/tags) and support submitting/clearing the search.
   - Show matching game results clearly (and an empty state when no games match), while keeping the default browse view when the search query is empty.
   - Wire search filtering cleanly through a dedicated filter/search method or service class in Java rather than putting all logic inside the UI/event handlers.
   - AI rewrote some of the exisiting documention to allow GameSearchService now handles case-insensitive game searches, recommendations, and genre filtering for Main and GameCatalog, while DemoData centralizes startup seed data and Game includes a new coverUrl field for cover art - I made sure that search implementation worked and I had to fix a bug where Allowed users to still find games like Hades II or Marvel Rivals even with minor spelling mistakes

11/30 - Piotr - Update my Java implementation in [path/to/your/src or Activity/Controller] to match the layout in the attached LootBox screen and add a functional game search bar: 1. Top Bar & Search Bar: - Keep a top bar with a menu icon on the left, a lightning bolt + "LootBox" title in coral/salmon serif styling in the center, and a circular profile avatar on the right. - Add a pill-shaped search bar below the top bar with "Search Video Game" placeholder text and a search icon. - Added a Swing landing screen styled after the reference, with a live search using GameSearchService, matching game results and empty state, clickable game details, popular cards, and genre browsing. Kept console mode available via --console and updated run instructions; compiled and smoke-tested search/navigation before final visual refinements. - I had to go in and fix alignment of cover page of the game and had to fix the alignment of text on the landing page when it opens up to that. 
12/03 - Piotr - Add an NFR1 search performance test for 10,000 synthetic games with warm-up runs and a strict 300 ms limit, plus a standalone PowerShell test runner. - Added a JUnit 5 benchmark for specific-title, common-term, and no-match searches through GameCatalog.searchGame, with no demo data or network requests. - JUnit artifacts and compiled test output are ignored and generated locally by run-tests.ps1.

12/2 - Dre - *Task:** Add 5 new games (with 2-sentence synopses, cover images, and supported platforms) to the existing catalog, display supported platforms underneath the title on every game's detail page, ensure every game in the catalog has a 2-sentence synopsis (inside a scrollable container when needed), fix search bar thumbnail image scaling/cropping, and update *Hades II*'s cover image to official artwork from its September 2025 v1.0 release.
**Requirements:**

1. **Add 5 New Games to the Existing Catalog (`DemoData.java` / `GameCatalog.java` / `Game.java`):**

- Keep all existing games intact and add these 5 titles with their platforms and a concise **2-sentence synopsis** each:

1. **Marvel's Wolverine (2026)** — Platforms: `PlayStation 5`
2. **Call of Duty: Modern Warfare 4 (2026)** — Platforms: `PlayStation 5, Xbox Series X|S, PC, Nintendo Switch 2`
3. **LEGO Batman: Legacy of the Dark Knight** — Platforms: `PlayStation 5, Xbox Series X|S, PC, Nintendo Switch 2`
4. **Super Mario Odyssey** — Platforms: `Nintendo Switch`
5. **Mortal Kombat 1** — Platforms: `PlayStation 5, Xbox Series X|S, PC, Nintendo Switch`
- Provide cover artwork for all 5 games (using the RAWG API integration via `RAWG_API_KEY` or local image assets with a reliable fallback).
2. **Backfill Missing Synopses Across All Games:**

- Audit all existing games in the catalog (`DemoData.java` / `GameCatalog.java`) and add an accurate **2-sentence synopsis** to any game that currently lacks one.
- Add a `platforms` (or `consoles`) field on `Game.java` (preserving backward-compatible constructors) and populate platform data for both the new and existing games.
3. **Display Consoles & Make Synopsis Scrollable on Game Detail Page (`LootBoxUI.java`):**

- When clicking into any game's detail/landing page, display the game's supported consoles/platforms directly underneath the game title.
- Wrap the synopsis text area in a scrollable container (e.g., `JScrollPane` with vertical scrolling enabled and horizontal scrollbar disabled, styled cleanly to match the card/page background) so longer synopses never clip or overflow their box.
4. **Fix Search Bar Thumbnail Fit (`LootBoxUI.java`):**

- Ensure every game picture shown inside the search bar dropdown/results fits properly inside its thumbnail frame (scaled cleanly with proper aspect ratio/cropping and fixed thumbnail bounds, without stretching, overflowing, or clipping awkwardly).
5. **Update *Hades II* Cover Art:**

- Update *Hades II*'s cover image to official key art from the full 2025 v1.0 release (Supergiant Games, released September 25, 2025) rather than older Early Access placeholder art.
6. **Verification:**

- Preserve the existing overall UI theme, card layout, and navigation behavior, and verify that the project compiles and runs without errors. - I didnt really need to change anything the ai agent pretty much did everything fine.


12/2 - Dre - Task:** Add 10 new games (with cover art and 2-sentence synopses) to the existing game catalog without removing existing games, display each game's cover thumbnail instead of its first letter in search dropdown/results, and fall back to showing the most popular games when a search query has no matches or random/nonsense input.

**Requirements:**

1. **Add 10 New Games to the Existing Catalog (`DemoData.java` / `GameCatalog.java` / `Game.java`):**

- Keep all currently existing games in the catalog intact and append these 10 titles (using clean, properly spelled titles):

1. *Grand Theft Auto VI*
2. *The Legend of Zelda: Ocarina of Time (2026)*
3. *Resident Evil: Requiem*
4. *Sonic Unleashed*
5. *Elden Ring*
6. *Final Fantasy VII Remake*
7. *Pokémon Legends: Z-A*
8. *Tekken 8*
9. *Street Fighter 6*
10. *Dragon Ball FighterZ*
- Write an accurate, engaging **2-sentence synopsis** for each of the 10 games and store it in each game's description/synopsis field.
- Provide cover artwork for all 10 games (either fetched via the existing RAWG API integration using `RAWG_API_KEY` or generated/saved locally as clean cover image assets in the workspace and linked on each `Game` object, with a safe fallback if offline).
2. **Show Game Thumbnail Instead of Initial Letter in Search (`LootBoxUI.java`):**

- In the search bar autocomplete/results list, replace the single-letter initial badge next to each game title with a scaled thumbnail of that game's cover image.
- Keep the existing row height, alignment, padding, and overall UI styling intact, falling back to the initial letter or default icon only if an image is missing or fails to load.
3. **Fallback to Most Popular Games on Unmatched / Random Search Queries (`GameSearchService.java` & `LootBoxUI.java`):**

- When a user types random text or a query that matches zero games, return and display the **most popular games** (sorted by highest rating/review count/popularity in the catalog) instead of an empty screen.
- Optionally show a subtle non-intrusive label (e.g., *"No exact matches — Popular games"*) only if it fits cleanly without breaking existing layout dimensions.
4. **Verification:**

- Ensure the project compiles cleanly and that existing game cards, reviews, and navigation work without regressions.


12/2 - Dre - *Task:** Fetch real game cover art (`background_image`) from the RAWG API using `RAWG_API_KEY` and bind it to existing image slots in the app **without modifying any UI layout, styling, sizing, or component structure**.

**Strict UI Preservation Constraint (Highest Priority):**

- **Do NOT alter** existing UI layout, component hierarchy, spacing, margins, padding, colors, fonts, CSS/Swing/JavaFX styles, or card/page dimensions.
- Only bind the fetched image URL (or single fallback image) into the **existing** image placeholders/containers that already exist in `LootBoxUI.java` (and related game card/landing views). Do not add new UI elements, text labels, or structural wrappers.
**Requirements:**

1. **API Key & Configuration:**

- Read `RAWG_API_KEY` from the environment or the root `.env` file without hardcoding the key or printing it in logs/UI.
2. **Model & Service Updates (`Game.java`, `GameSearchService.java`, `GameCatalog.java`, `DemoData.java`):**

- Add a cover image URL field (e.g., `coverImageUrl`) with getters/setters on `Game.java`, keeping existing constructors backward-compatible.
- Parse `background_image` from RAWG API JSON responses in `GameSearchService.java` (and keep `GameCatalog.java` / `DemoData.java` working without breaking existing data).
- Handle null, empty, or malformed URLs gracefully without throwing exceptions.
3. **Image Binding & Fallback (`LootBoxUI.java`):**

- Render the game's `background_image` URL inside the existing game card and game landing page image areas, preserving their exact current dimensions and aspect fit/clipping behavior.
- Use **one** shared local fallback image when `background_image` is null/empty or fails to load (create a single simple placeholder image file if one does not already exist).
4. **Verification:**

- Verify that the project compiles cleanly and that existing search, review, and navigation features work identically to before—with real RAWG cover images appearing inside the existing UI slots.


12/2 - Dre - **Task:** Add a "Save" button next to the game title on the game landing page so users can add or remove the game from a saved list accessible from the profile menu.

**Requirements:**

1. **Game Landing Page UI:**

- Place a save/bookmark button immediately next to the game title in the header/title section.
- Show a clear active/saved state (for example, filled icon or "Saved" label) when the game is already in the user's saved list, and allow toggling it off to remove the game.
- Match the existing design system, styling, and layout responsiveness.
2. **State & Persistence:**

- Persist saved games across page reloads and sessions (using the project's existing backend API, database, or client storage/auth state).
- Handle unauthenticated/guest users gracefully (such as prompting sign-in or storing locally if supported by the app).
3. **Profile Menu Access:**

- Add an entry or link in the profile menu (e.g., "Saved Games" or "Lists") that navigates to or opens the user's saved games list.
- Ensure the saved games list updates when games are added or removed and allows opening each game's landing page.
4. **Edge Cases & Feedback:**

- Provide brief visual feedback (such as a toast, status message, or icon state change) on save/remove or error.
- Keep existing game landing page and profile menu behavior intact.
