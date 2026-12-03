# game-review-app

## Run the app

The app is a Java Swing application with a console mode. Requirements: JDK 21+ and Git.

## Run from Command Prompt (cmd.exe)

```powershell
cd "C:\Users\pchmu\Documents\Code\game-review-app"

javac -d out -sourcepath src/main/java src/main/java/lootbox/Main.java

java -cp out lootbox.Main
```

The graphical landing screen includes live game search. Select a game to open its detail
page, save it to your account, view reviews, and submit a review. Search results use cover
thumbnails, and unmatched searches show popular games. Use the profile menu to sign in,
create an account, or open Saved Games. Saved games persist in `saved-games.txt`; reviews
submitted from the Swing UI are kept in memory for the current run. Game detail pages show
supported platforms and place the synopsis in a scrollable panel.

To load RAWG cover art, set `RAWG_API_KEY` in the environment or in a root `.env` file.
The app falls back to a bundled local image when the key, image URL, or network response
is unavailable.

Use `--console` to start the original text interface instead:

```powershell
java -cp out lootbox.Main --console
```

### Run via JAR

```powershell
# From the repo root
jar cfe LootBox.jar lootbox.Main -C out . -C src/main/resources .
java -jar LootBox.jar
```

Pass `--console` after the JAR name to use the text interface:

```powershell
java -jar LootBox.jar --console
```

### Running from an IDE

Import the project as a standard Java project. Set the source root to `src/main/java` and the
package to `lootbox`. The entry point is `lootbox.Main` with `main(String[] args)`.

## Project structure

```
src/main/java/lootbox/
    Main.java       — Application entry point and console UI
    LootBoxUI.java  — Swing landing page, genre browsing, and live game search
    User.java       — User model with email, admin flag, and saved-game lists
    UserList.java   — A named list of games (e.g. "Favorites")
    Game.java       — Game model with title, synopsis, platforms, cover art, and metadata
    GameCatalog.java— Game catalogue with search, browse-by-genre, trending/new
    Review.java     — Review with scoring, disclosure, and voting
    Vote.java       — A user's upvote (+1) or downvote (-1) on a review
    AdminGame.java  — Admin add/edit game
    AuthService.java— Account persistence (users.txt) with register/login/logout
```

## Frames of reference (FR)

| FR | Description |
|----|-------------|
| FR1 | Creating accounts and logging in. Users are stored in `users.txt`. |
| FR2 | Searching games by title. |
| FR3 | When no matches are found, fall back to trending + newly released games. |
| FR4 | Browsing games by genre. |
| FR5 | Writing a review with a mandatory disclosure (PURCHASED / RECEIVED_FREE / PAID_TO_REVIEW). |
| FR6 | Voting (up/down) on existing reviews; cannot vote on one's own review. |
| FR7 | Adding a game to a user's saved list ("Favorites" etc.). |
| FR8 | Administrator can add and edit games. |
| FR9 | Admin and regular users have separate menu paths. |

## File format

`users.txt`

```
id,username,email,admin,password
```

The file is listed in `.gitignore` so it never gets committed.

`saved-games.txt` stores saved game IDs by user ID, one `userId,gameId` pair per line.
It is also listed in `.gitignore`.



End of Week 1: Set up the project skeleton with the basic classes implemented. Write the run instructions, and complete FR-1.

End of Week 2: Build a basic UI and connect it to the class logic.

End of Week 3: Get the remaining FRs working. Add input validation and error handling.

End of Week 4: Deliver a complete, tested, and documented application. Gather evidence for the NFRs, and polish the final product.
