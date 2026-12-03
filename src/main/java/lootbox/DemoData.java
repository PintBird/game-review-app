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

        catalog.addGame("Grand Theft Auto VI",
                "Set in the neon-soaked state of Leonida, the game follows Lucia and Jason as they navigate crime, loyalty, and ambition across Vice City and beyond. Its open-world action blends character-driven missions with free-roaming exploration.",
                "Action", "Rockstar Games", LocalDate.of(2026, 11, 19));

        catalog.addGame("The Legend of Zelda: Ocarina of Time (2026)",
                "A young hero is drawn into a quest to stop Ganondorf from taking control of Hyrule and the Triforce. Players explore dungeons, solve time-based puzzles, and travel between childhood and adulthood.",
                "Action-adventure", "Nintendo", LocalDate.of(1998, 11, 21));

        catalog.addGame("Resident Evil: Requiem",
                "FBI analyst Grace Ashcroft investigates a mysterious case that leads her into a new survival-horror nightmare. The story also brings Leon S. Kennedy back into the fight against a spreading threat.",
                "Survival horror", "Capcom", LocalDate.of(2026, 2, 27));

        catalog.addGame("Sonic Unleashed",
                "Sonic races to stop Dr. Eggman from unleashing an ancient force that fractures the planet. Daytime stages focus on high-speed platforming, while nighttime stages shift to brawling as Sonic transforms into the Werehog.",
                "Platformer", "Sonic Team", LocalDate.of(2008, 11, 18));

        catalog.addGame("Elden Ring",
                "An exiled Tarnished returns to the Lands Between to seek the Great Runes and the Elden Ring. This open-world action RPG combines exploration, challenging combat, character building, and a mythic fantasy setting.",
                "Action RPG", "FromSoftware", LocalDate.of(2022, 2, 25));

        catalog.addGame("Final Fantasy VII Remake",
                "In Midgar, mercenary Cloud Strife joins the eco-terrorist group Avalanche as they resist the Shinra Electric Power Company. This reimagined RPG expands the opening arc with real-time combat, character switching, and new story developments.",
                "Role-playing", "Square Enix", LocalDate.of(2020, 4, 10));

        catalog.addGame("Pokémon Legends: Z-A",
                "Set in Lumiose City, the adventure follows a plan to reshape the city into a place where people and Pokémon can live together. Players explore urban zones, catch Pokémon, and battle in a real-time action system.",
                "Role-playing", "Game Freak", LocalDate.of(2025, 10, 16));

        catalog.addGame("Tekken 8",
                "The King of Iron Fist Tournament continues as Jin Kazama faces his father, Kazuya Mishima, in a conflict spanning the Mishima family. Its fighting system emphasizes aggressive Heat mechanics, with a large roster of returning and new fighters.",
                "Fighting", "Bandai Namco Studios", LocalDate.of(2024, 1, 26));

        catalog.addGame("Street Fighter 6",
                "New challengers enter the ring as veteran fighters and rising talents compete across a global fighting scene. World Tour, Fighting Ground, and Battle Hub offer a story-driven adventure, traditional matches, and online community play.",
                "Fighting", "Capcom", LocalDate.of(2023, 6, 2));

        catalog.addGame("Dragon Ball FighterZ",
                "Iconic Dragon Ball heroes and villains clash in fast-paced three-on-three tag battles. A new Android threat drives the original story mode, while team composition and assist attacks shape competitive matches.",
                "Fighting", "Arc System Works", LocalDate.of(2018, 1, 26));

        // Reviews (reviewIds start at 1 in Main.seed; we continue from there)
        // We don't create reviews here to keep DemoData independent of reviewIds state;
        // Main.seed() will still publish its own review after calling this.
    }
}
