# game-review-app

## FR1: Accounts (implemented)

Requirements: JDK 21 (`winget install EclipseAdoptium.Temurin.21.JDK`).

```powershell
# Maven wrapper (no global Maven install needed)
.\mvnw.cmd test
.\mvnw.cmd package
java -jar target\lootbox-0.1.0-SNAPSHOT.jar
```

With Maven installed, `mvn test` and `mvn exec:java` also work.

The app opens on the LootBox login screen. Accounts are saved to `users.txt` in
the working directory as `id,username,pbkdf2-hash`; delete that file to reset the
demo. Passwords are hashed with PBKDF2-HMAC-SHA256, and usernames are unique
regardless of upper/lower case.

Rules: usernames are 3-20 letters, numbers, or underscores; passwords are at
least 8 characters.

## Project Plan

End of Week 1:
Set up the project skeleton with the basic classes implemented. Write the run instructions, and complete FR-1.

End of Week 2:
Build a basic UI and connect it to the class logic.

End of Week 3: 
Get the remaining FRs working. Add input validation and error handling.

End of Week 4:
Deliver a complete, tested, and documented application. Gather evidence for the NFRs, and polish the final product.