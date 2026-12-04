# game-review-app Description

LootBoxis a Java application with a Swing graphical user interface and a console mode for browsing games, reading and writing reviews, and managing saved game lists. Users can search titles with cover thumbnails (backed by the RAWG API with a local fallback image), view game details and scrollable synopses, submit reviews with mandatory disclosure labels, vote on other users' reviews, and save games to saved-games.txt. Administrators can add and edit game entries, while user accounts persist in users.txt.

## Run the app

The app is a Java Swing application with a console mode. Requirements: JDK 21+ and Git.

## Run from Command Prompt (cmd.exe)

```powershell
cd root directory ex( C:\Users\pchmu\Documents\Code\game-review-app)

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

### Running tests

Run the JUnit 5 NFR1 search performance test from the repository root with PowerShell:

```powershell
.\run-tests.ps1
```

The script downloads the standalone JUnit runner into `.tools/`, compiles the main and
test sources into `out-test/`, and runs the 10,000-game in-memory search benchmark.
If PowerShell's execution policy blocks local scripts, run it with a process-scoped
bypass instead:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\run-tests.ps1
```
NF2 Fallback Preformace -
```powershell
$JunitJar = (Get-ChildItem -Path lib -Filter "junit-platform-console-standalone-*.jar" | Select-Object -First 1).FullName
New-Item -ItemType Directory -Force -Path out\main, out\test | Out-Null
javac -encoding UTF-8 -cp $JunitJar -d out\main (Get-ChildItem -Path src\main\java -Filter *.java -Recurse).FullName
javac -encoding UTF-8 -cp "out\main;$JunitJar" -d out\test (Get-ChildItem -Path src\test\java -Filter *.java -Recurse).FullName
java -jar $JunitJar execute --class-path "out\main;out\test" --select-class lootbox.NFR2
```
### Run via JAR

```powershell
# From the repo root
jar cfe LootBox.jar lootbox.Main -C out . -C src/main/resources .
java -jar LootBox.jar
```


|    | Description |
|----|-------------|
| FR1 | The system shall let a user create an account with a unique username and password and log in to that account.  |
| FR2 | The system shall display a list of all games whose title contains the text entered in the search box.  |
| FR3 |The system shall display a "No matches found" message followed by a list of trending and newly released games when a search returns no results.  |
| FR4 | The system shall require a reviewer to state whether they received the game for free or were paid to review it, and shall display that disclosure on the review. |
| FR5 | The system shall let a logged-in user cast one upvote or downvote on any review written by another user.  |
| FR6 | The system shall display a game's reviews in descending order of net votes. |
| FR7 |The system shall let an administrator add a game and edit its details (title, genre, developer, release date).  |

## File format

`users.txt`

```
id,username,email,admin,password
```

The file is listed in `.gitignore` so it never gets committed.

`saved-games.txt` stores saved game IDs by user ID, one `userId,gameId` pair per line.
It is also listed in `.gitignore`.

## Plan on Project

End of Week 1: Set up the project skeleton with the basic classes implemented. Write the run instructions, and complete FR-1.

End of Week 2: Build a basic UI and connect it to the class logic.

End of Week 3: Get the remaining FRs working. Add input validation and error handling.

End of Week 4: Deliver a complete, tested, and documented application. Gather evidence for the NFRs, and polish the final product.
