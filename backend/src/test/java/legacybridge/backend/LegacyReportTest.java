package legacybridge.backend;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** What must not leave the player's computer in a bug report, and what must stay readable. */
class LegacyReportTest {
    private static String clean(String text) { return LegacyReport.clean(text, "C:\\Users\\Jo Smith\\Prism\\minecraft", "C:\\Users\\Jo Smith", LegacyReport.names(text)); }

    @Test
    void foldersLoseTheAccountName() {
        assertEquals("in <game>\\mods", clean("in C:\\Users\\Jo Smith\\Prism\\minecraft\\mods"));
        assertEquals("file:/<game>/a.jar", clean("file:/C:/Users/Jo%20Smith/Prism/minecraft/a.jar"));
        assertEquals("\"<home>\\\\x\"", clean("\"C:\\\\Users\\\\Jo Smith\\\\x\""));
        assertEquals("/home/<user>/x", clean("/home/anna/x"));
    }

    @Test
    void playersChatAndAddressesGo() {
        String log = clean("""
                [10:00:00] [Render thread/INFO] [minecraft/Minecraft]: Setting user: JoCraft
                [10:00:01] [User Authenticator #1/INFO] [minecraft/ServerLogin]: UUID of player Anna_9 is 069a79f4-44e9-4726-a5be-fca90e38aaf5
                [10:00:01] [Server thread/INFO] [minecraft/PlayerList]: Anna_9[/192.168.0.7:54312] logged in with entity id 5
                [10:00:01] [Server thread/INFO] [minecraft/PlayerList]: Bob[/[0:0:0:0:0:0:0:1]:54312] logged in with entity id 6
                [10:00:02] [Server thread/INFO] [minecraft/MinecraftServer]: Cat joined the game
                [10:00:03] [Server thread/INFO] [minecraft/MinecraftServer]: <Anna_9> my secret
                [10:00:03] [Server thread/INFO] [minecraft/MinecraftServer]: [Not Secure] <Anna_9> my secret
                [10:00:03] [Render thread/INFO] [minecraft/ChatComponent]: [System] [CHAT] <Anna_9> my secret
                [10:00:04] [Render thread/INFO] [minecraft/ConnectScreen]: Connecting to play.example.org, 25565
                [10:00:05] [Render thread/WARN] [ic2/]: JoCraft and Cat fell
                """);
        for (String gone : List.of("JoCraft", "Anna", "Bob", "Cat ", "secret", "192.168", "0:0:0", "069a79f4", "example"))
            assertFalse(log.contains(gone), gone + " in " + log);
        assertTrue(log.contains("<player>[/<address>] logged in with entity id 5"), log);
        assertTrue(log.contains("<player> and <player> fell"), log);
    }

    @Test
    void versionsAndCodeStay() {
        for (String s : List.of("libs/neoforge/26.3.0.101/neoforge-26.3.0.101.jar", "no model block/bed:12] item/face]", "at ic2.core.IC2.load(IC2.java:209) ~[ic2.jar!/:?]", "[10:00:00] [main/INFO] [x/]: Map<String, X> of 3"))
            assertEquals(s, clean(s));
    }

    @Test
    void anOddLogDoesNotHoldTheGameUp() {
        for (String s : List.of("/" + "abcdef01".repeat(130_000), "w".repeat(200_000), "[a]: [b] ".repeat(100_000)))
            assertTimeoutPreemptively(java.time.Duration.ofSeconds(5), () -> clean(s));
    }
}
