Date  -  Person  -   Prompt(Copy Past Exact Prompt)  -   What the AI produced(Summary)  -    What you changed or rejected, and why 

11/28 - Piotr - Implement the JDK class using our existing Class skeleton while keeping existing method signatures and behavior intact. Handle edge cases cleanly, explain key implementation choices briefly, and do not alter unrelated classes or public interfaces unless necessary. - reformated our file strucutre to work with JDK so moved all our files into src/main/java/lootbox, then rewrote our readme to know how to access said file - Two methods in the original skeleton had non-standard capitalization, which tempted a cleanup pass, but renaming them would break existing interface contracts across the package.

11/29 - Piotr - Update my Java implementation in [path/to/your/src or Activity/Controller] to match the layout in the attached LootBox screen and add a functional game search bar:
2. Functional Search Behavior:
   - Filter games dynamically as the user types (case-insensitive match on game title, and optionally genre/tags) and support submitting/clearing the search.
   - Show matching game results clearly (and an empty state when no games match), while keeping the default browse view when the search query is empty.
   - Wire search filtering cleanly through a dedicated filter/search method or service class in Java rather than putting all logic inside the UI/event handlers.
   - AI rewrote some of the exisiting documention to allow GameSearchService now handles case-insensitive game searches, recommendations, and genre filtering for Main and GameCatalog, while DemoData centralizes startup seed data and Game includes a new coverUrl field for cover art - I made sure that search implementation worked and I had to fix a bug where Allowed users to still find games like Hades II or Marvel Rivals even with minor spelling mistakes
