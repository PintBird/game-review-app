package lootbox;

import java.time.LocalDate;
import java.util.Map;

/**
 * Holds the demo catalogue that was formerly hard‑coded in Main.seed().
 * Keeping it here means the console UI and the future GUI share the same data,
 * and it can be unit‑tested independently.
 */
public final class DemoData {

    private DemoData() { }

    /** Twenty-one games + two users, exactly as the demo data seeds them. */
    public static void seed(GameCatalog catalog, AuthService accounts) {
        // Admin account (true admin flag)
        accounts.register("admin", "admin@lootbox.dev", "admin123", true);

        // Regular user
        accounts.register("PintBird", "pintbird@example.com", "password1", false);

        // Games
        Game hadesTwo = catalog.addGame("Hades 2",
                "Melinoë, Princess of the Underworld, journeys through the Underworld and across the surface to defeat Chronos, the Titan of Time. This fast-paced roguelike blends witchcraft, Olympian boons, and evolving encounters across repeatable runs.",
                "Action", "Supergiant Games", LocalDate.of(2025, 9, 25),
                "PC, macOS, PlayStation 5, Xbox Series X|S, Nintendo Switch, Nintendo Switch 2");
        // Pin the Hades II record so a broad "Hades 2" search cannot select an unrelated game.
        hadesTwo.setCoverImageUrl(
                "https://media.rawg.io/media/games/8fd/8fd2e8317849fd265ad8781c324d4ec2.jpg");

        catalog.addGame("Hades",
                "Zagreus, prince of the Underworld, repeatedly attempts to escape his father Hades and reach the surface. Each run combines fast combat, randomized chambers, Olympian boons, and character-driven story encounters.",
                "Action", "Supergiant Games", LocalDate.of(2020, 9, 17),
                "PC, Linux, macOS, PlayStation 4, PlayStation 5, Xbox One, Xbox Series X|S, Nintendo Switch");

        catalog.addGame("Pyre",
                "A banished wanderer joins a group of exiles who compete in mystical rites for a chance to return home. Build a team, master each character's abilities, and play a blend of tactical matches and narrative choices.",
                "Adventure", "Supergiant Games", LocalDate.of(2017, 7, 25),
                "PC, Linux, macOS, PlayStation 4");

        catalog.addGame("Marvel Rivals",
                "Marvel heroes and villains battle in teams across destructible environments inspired by locations from the Marvel Universe. Choose a hero, combine powers with teammates, and adapt as the battlefield changes.",
                "Action", "NetEase Games", LocalDate.of(2024, 12, 6),
                "PC, PlayStation 5, Xbox Series X|S");

        catalog.addGame("Cuphead",
                "Cuphead and Mugman set out to repay a debt to the Devil by taking on a series of dangerous bosses. Run-and-gun stages, precise platforming, and hand-drawn animation bring its challenging cartoon world to life.",
                "Platformer", "Studio MDHR", LocalDate.of(2017, 9, 29),
                "PC, macOS, Xbox One, PlayStation 4, Nintendo Switch");

        catalog.addGame("Subnautica",
                "After crash-landing on an ocean-covered alien planet, a lone survivor searches for resources and a way to escape. Explore underwater biomes, craft equipment, and uncover the secrets behind the planet's abandoned facilities.",
                "Survival", "Unknown Worlds", LocalDate.of(2018, 1, 23),
                "PC, macOS, PlayStation 4, PlayStation 5, Xbox One, Xbox Series X|S, Nintendo Switch");

        catalog.addGame("Grand Theft Auto VI",
                "Set in the neon-soaked state of Leonida, the game follows Lucia and Jason as they navigate crime, loyalty, and ambition across Vice City and beyond. Its open-world action blends character-driven missions with free-roaming exploration.",
                "Action", "Rockstar Games", LocalDate.of(2026, 11, 19),
                "PlayStation 5, Xbox Series X|S");

        catalog.addGame("The Legend of Zelda: Ocarina of Time (2026)",
                "A young hero is drawn into a quest to stop Ganondorf from taking control of Hyrule and the Triforce. Players explore dungeons, solve time-based puzzles, and travel between childhood and adulthood.",
                "Action-adventure", "Nintendo", LocalDate.of(1998, 11, 21),
                "Nintendo 64, GameCube, Wii, Wii U, Nintendo Switch");

        catalog.addGame("Resident Evil: Requiem",
                "FBI analyst Grace Ashcroft investigates a mysterious case that leads her into a new survival-horror nightmare. The story also brings Leon S. Kennedy back into the fight against a spreading threat.",
                "Survival horror", "Capcom", LocalDate.of(2026, 2, 27),
                "PC, PlayStation 5, Xbox Series X|S, Nintendo Switch 2");

        catalog.addGame("Sonic Unleashed",
                "Sonic races to stop Dr. Eggman from unleashing an ancient force that fractures the planet. Daytime stages focus on high-speed platforming, while nighttime stages shift to brawling as Sonic transforms into the Werehog.",
                "Platformer", "Sonic Team", LocalDate.of(2008, 11, 18),
                "Xbox 360, PlayStation 3, Wii, PlayStation 2");

        catalog.addGame("Elden Ring",
                "An exiled Tarnished returns to the Lands Between to seek the Great Runes and the Elden Ring. This open-world action RPG combines exploration, challenging combat, character building, and a mythic fantasy setting.",
                "Action RPG", "FromSoftware", LocalDate.of(2022, 2, 25),
                "PC, PlayStation 4, PlayStation 5, Xbox One, Xbox Series X|S, Nintendo Switch 2");

        catalog.addGame("Final Fantasy VII Remake",
                "In Midgar, mercenary Cloud Strife joins the eco-terrorist group Avalanche as they resist the Shinra Electric Power Company. This reimagined RPG expands the opening arc with real-time combat, character switching, and new story developments.",
                "Role-playing", "Square Enix", LocalDate.of(2020, 4, 10),
                "PC, PlayStation 4, PlayStation 5, Xbox Series X|S, Nintendo Switch 2");

        catalog.addGame("Pokémon Legends: Z-A",
                "Set in Lumiose City, the adventure follows a plan to reshape the city into a place where people and Pokémon can live together. Players explore urban zones, catch Pokémon, and battle in a real-time action system.",
                "Role-playing", "Game Freak", LocalDate.of(2025, 10, 16),
                "Nintendo Switch, Nintendo Switch 2");

        catalog.addGame("Tekken 8",
                "The King of Iron Fist Tournament continues as Jin Kazama faces his father, Kazuya Mishima, in a conflict spanning the Mishima family. Its fighting system emphasizes aggressive Heat mechanics, with a large roster of returning and new fighters.",
                "Fighting", "Bandai Namco Studios", LocalDate.of(2024, 1, 26),
                "PC, PlayStation 5, Xbox Series X|S");

        catalog.addGame("Street Fighter 6",
                "New challengers enter the ring as veteran fighters and rising talents compete across a global fighting scene. World Tour, Fighting Ground, and Battle Hub offer a story-driven adventure, traditional matches, and online community play.",
                "Fighting", "Capcom", LocalDate.of(2023, 6, 2),
                "PC, PlayStation 4, PlayStation 5, Xbox Series X|S, Nintendo Switch 2");

        catalog.addGame("Dragon Ball FighterZ",
                "Iconic Dragon Ball heroes and villains clash in fast-paced three-on-three tag battles. A new Android threat drives the original story mode, while team composition and assist attacks shape competitive matches.",
                "Fighting", "Arc System Works", LocalDate.of(2018, 1, 26),
                "PC, PlayStation 4, PlayStation 5, Xbox One, Xbox Series X|S, Nintendo Switch");

        catalog.addGame("Marvel's Wolverine (2026)",
                "Logan follows a violent trail across the world as he confronts enemies connected to his past. This action-adventure puts his claws, healing factor, and close-quarters combat at the center of the experience.",
                "Action-adventure", "Insomniac Games", null,
                "PlayStation 5");

        catalog.addGame("Call of Duty: Modern Warfare 4 (2026)",
                "A new Modern Warfare entry returns players to contemporary military conflicts and high-stakes operations. Its first-person action builds on the series' focus on cinematic missions and competitive combat.",
                "First-person shooter", "Activision", null,
                "PlayStation 5, Xbox Series X|S, PC, Nintendo Switch 2");

        catalog.addGame("LEGO Batman: Legacy of the Dark Knight",
                "Batman rises from his origins to protect Gotham as the city's most infamous villains threaten it. This action-adventure combines LEGO-style combat, exploration, puzzle-solving, and a roster of allies from the Bat-Family.",
                "Action-adventure", "TT Games", null,
                "PlayStation 5, Xbox Series X|S, PC, Nintendo Switch 2");

        catalog.addGame("Super Mario Odyssey",
                "Mario travels across diverse kingdoms with Cappy, a living hat that lets him capture objects and enemies. Explore open-ended levels, uncover Power Moons, and stop Bowser from forcing a royal wedding.",
                "Platformer", "Nintendo", LocalDate.of(2017, 10, 27),
                "Nintendo Switch");

        catalog.addGame("Mortal Kombat 1",
                "Fire God Liu Kang's reimagined timeline reshapes the Mortal Kombat universe and its familiar fighters. The cinematic story mode, competitive battles, and Kameo Fighter assists add new dimensions to the series' brutal combat.",
                "Fighting", "NetherRealm Studios", LocalDate.of(2023, 9, 19),
                "PlayStation 5, Xbox Series X|S, PC, Nintendo Switch");

        setSeededCoverImages(catalog);

        // Reviews (reviewIds start at 1 in Main.seed; we continue from there)
        // We don't create reviews here to keep DemoData independent of reviewIds state;
        // Main.seed() will still publish its own review after calling this.
    }

    private static void setSeededCoverImages(GameCatalog catalog) {
        // Pin RAWG results so every seeded title loads its own art instead of an ambiguous search result.
        Map<String, String> coverUrls = Map.ofEntries(
                Map.entry("Hades", "https://media.rawg.io/media/games/1f4/1f47a270b8f241e4676b14d39ec620f7.jpg"),
                Map.entry("Pyre", "https://media.rawg.io/media/games/e63/e635b8c7fbe3ffd69ad6c1c586cd250e.jpg"),
                Map.entry("Marvel Rivals", "https://media.rawg.io/media/screenshots/3f0/3f0fdfc7c71655366aa83ab80ecab9b8.jpg"),
                Map.entry("Cuphead", "https://media.rawg.io/media/games/226/2262cea0b385db6cf399f4be831603b0.jpg"),
                Map.entry("Subnautica", "https://media.rawg.io/media/games/739/73990e3ec9f43a9e8ecafe207fa4f368.jpg"),
                Map.entry("Grand Theft Auto VI", "https://media.rawg.io/media/games/734/7342a1cd82c8997ec620084ae4c2e7e4.jpg"),
                Map.entry("The Legend of Zelda: Ocarina of Time (2026)", "https://media.rawg.io/media/games/c3b/c3bc70310175785b0c9d7bfc93624d5f.jpg"),
                Map.entry("Resident Evil: Requiem", "https://media.rawg.io/media/games/ed6/ed613937e113a4d43fa0db771e527a2f.jpg"),
                Map.entry("Sonic Unleashed", "https://media.rawg.io/media/games/553/553274881e0897c95ad75de9627265c3.jpg"),
                Map.entry("Elden Ring", "https://media.rawg.io/media/games/b29/b294fdd866dcdb643e7bab370a552855.jpg"),
                Map.entry("Final Fantasy VII Remake", "https://media.rawg.io/media/games/acf/acf26d699ac392c014656f7fb3224d3d.jpg"),
                Map.entry("Pokémon Legends: Z-A", "https://media.rawg.io/media/games/845/84559a11f5ee0c73f23a4e3016cf7cba.jpg"),
                Map.entry("Tekken 8", "https://media.rawg.io/media/games/ed3/ed3a5e9fab79022979de9ef420137f73.jpg"),
                Map.entry("Street Fighter 6", "https://media.rawg.io/media/games/ce2/ce2463db40cec363f360c29ddcc56884.jpg"),
                Map.entry("Dragon Ball FighterZ", "https://media.rawg.io/media/games/96b/96b9420bbd4bd1b79bf2a67f7779733a.jpg"),
                Map.entry("Marvel's Wolverine (2026)", "https://media.rawg.io/media/games/28d/28d61be51ec0411e24c28f71122dcaaf.jpeg"),
                Map.entry("Call of Duty: Modern Warfare 4 (2026)", "https://media.rawg.io/media/games/a93/a9304d97c8f264da59566a0f5e0a2181.jpeg"),
                Map.entry("LEGO Batman: Legacy of the Dark Knight", "https://media.rawg.io/media/games/69a/69a6a1097f82210dbf8583f8e0d09123.jpg"),
                Map.entry("Super Mario Odyssey", "https://media.rawg.io/media/games/267/267bd0dbc496f52692487d07d014c061.jpg"),
                Map.entry("Mortal Kombat 1", "https://media.rawg.io/media/games/155/155087d7b9c1225cda0ab9e586b6374d.jpg"));
        for (Game game : catalog.all()) {
            String coverUrl = coverUrls.get(game.getTitle());
            if (coverUrl != null) {
                game.setCoverImageUrl(coverUrl);
            }
        }
    }
}
