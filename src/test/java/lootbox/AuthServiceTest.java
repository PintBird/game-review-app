package lootbox;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    @TempDir
    Path tempDir;

    private AuthService newService() {
        return new AuthService(tempDir.resolve("users.txt"));
    }

    @Test
    void registerCreatesAnAccountThatCanLogIn() {
        AuthService auth = newService();

        assertNull(auth.register("PintBird", "password1"));

        User user = auth.login("PintBird", "password1");
        assertNotNull(user);
        assertEquals("PintBird", user.getUsername());
        assertTrue(user.isLoggedIn());
        assertEquals(user, auth.getCurrentUser());
    }

    @Test
    void usernamesAreUniqueIgnoringCase() throws IOException {
        AuthService auth = newService();
        assertNull(auth.register("PintBird", "password1"));

        assertNotNull(auth.register("pintbird", "password2"));
        assertNotNull(auth.register("PINTBIRD", "password3"));
        assertEquals(1, countLines(auth.getUserFile()));
    }

    @Test
    void invalidUsernamesAreRejected() {
        AuthService auth = newService();

        assertNotNull(auth.register("ab", "password1"));
        assertNotNull(auth.register("a".repeat(21), "password1"));
        assertNotNull(auth.register("bad-name", "password1"));
        assertNotNull(auth.register("bad name", "password1"));
        assertNull(auth.login("bad-name", "password1"));
    }

    @Test
    void shortPasswordsAreRejected() {
        AuthService auth = newService();

        assertNotNull(auth.register("PintBird", "short"));
        assertNull(auth.login("PintBird", "short"));
    }

    @Test
    void wrongPasswordIsRejected() {
        AuthService auth = newService();
        assertNull(auth.register("PintBird", "password1"));

        assertNull(auth.login("PintBird", "password2"));
        assertNull(auth.getCurrentUser());
    }

    @Test
    void nullCredentialsAreRejected() {
        AuthService auth = newService();

        assertNotNull(auth.register(null, "password1"));
        assertNotNull(auth.register("PintBird", null));
        assertNull(auth.login(null, "password1"));
        assertNull(auth.login("PintBird", null));
    }

    @Test
    void logoutClearsTheSession() {
        AuthService auth = newService();
        assertNull(auth.register("PintBird", "password1"));
        User user = auth.login("PintBird", "password1");
        assertNotNull(user);

        auth.logout();

        assertNull(auth.getCurrentUser());
        assertFalse(user.isLoggedIn());
    }

    @Test
    void accountsSurviveARestart() {
        AuthService first = newService();
        assertNull(first.register("PintBird", "password1"));

        AuthService restarted = new AuthService(first.getUserFile());
        User user = restarted.login("PintBird", "password1");

        assertNotNull(user);
        assertEquals("PintBird", user.getUsername());
    }

    @Test
    void passwordIsNeverStoredInPlainText() throws IOException {
        AuthService auth = newService();
        assertNull(auth.register("PintBird", "password1"));

        String file = Files.readString(auth.getUserFile(), StandardCharsets.UTF_8);

        assertFalse(file.contains("password1"));
        assertTrue(file.contains(PasswordHasher.PREFIX + "$"));
    }

    @Test
    void idsStayUniqueAfterReloading() {
        AuthService first = newService();
        assertNull(first.register("alice", "password1"));
        assertNull(first.register("bob", "password2"));

        AuthService restarted = new AuthService(first.getUserFile());
        assertNull(restarted.register("carol", "password3"));

        User carol = restarted.login("carol", "password3");
        assertNotNull(carol);
        assertEquals(3, carol.getUserId());
    }

    @Test
    void legacyPlainTextFileIsUpgraded() throws IOException {
        Path file = tempDir.resolve("users.txt");
        Files.writeString(file, "1,olduser,password1\n", StandardCharsets.UTF_8);

        AuthService auth = new AuthService(file);
        User user = auth.login("olduser", "password1");

        assertNotNull(user);
        String saved = Files.readString(file, StandardCharsets.UTF_8);
        assertFalse(saved.contains("password1"));
        assertTrue(saved.contains(PasswordHasher.PREFIX + "$"));
    }

    @Test
    void usernamesAreTrimmed() {
        AuthService auth = newService();

        assertNull(auth.register("  PintBird  ", "password1"));
        assertNotNull(auth.login(" PintBird ", "password1"));
    }

    private long countLines(Path file) throws IOException {
        try (var lines = Files.lines(file)) {
            return lines.count();
        }
    }
}
