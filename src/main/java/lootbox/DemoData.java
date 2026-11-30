package lootbox;

import java.time.LocalDate;

/**
 * Holds the demo catalogue that was formerly hard‑coded in Main.seed().
 * Keeping it here means the console UI and the future GUI share the same data,
 * and it can be unit‑tested independently.
 */
public final class DemoData {

    private DemoData() { }

    /** Ten games + two users, exactly as Main.seed() originally seeded. */
    public static void seed(GameCatalog catalog, AuthService accounts) {
        // Admin account (true admin flag)
        accounts.register("admin", "admin@lootbox.dev", "admin123", true);

        // Regular user
        accounts.register("PintBird", "pintbird@example.com", "password1", false);

        // Games
        catalog.addGame("Hades 2", "Battle beyond the Underworld using dark sorcery to take on the Titan of Time in this bewitching sequel to the award-winning rogue-like dungeon crawler.",
                "Action", "Supergiant Games", LocalDate.of(2025, 9, 25));

        catalog.addGame("Hades", "Defy the god of the dead", "Action", "Supergiant Games", LocalDate.of(2020, 9, 17));

        catalog.addGame("Pyre", "Pyre is a party-based RPG", "Adventure", "Supergiant Games", LocalDate.of(2017, 7, 25));

        catalog.addGame("Marvel Rivals", "Team-based hero shooter", "Action", "NetEase Games", LocalDate.of(2024, 12, 6));

        catalog.addGame("Cuphead", "Run-and-gun boss rush in 1930s cartoon style", "Platformer", "Studio MDHR", LocalDate.of(2017, 9, 29));

        catalog.addGame("Subnautica", "Survive on an alien ocean world", "Survival", "Unknown Worlds", LocalDate.of(2018, 1, 23));

        // Reviews (reviewIds start at 1 in Main.seed; we continue from there)
        // We don't create reviews here to keep DemoData independent of reviewIds state;
        // Main.seed() will still publish its own review after calling this.
    }
}
