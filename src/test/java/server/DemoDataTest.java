package server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import server.controller.UserController;
import server.model.Player;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class DemoDataTest {
    @TempDir Path temp;
    String previous;
    @BeforeEach void isolate() {
        previous = System.getProperty("gwent.dataDir");
        System.setProperty("gwent.dataDir", temp.toString());
    }
    @AfterEach void restore() {
        if (previous == null) System.clearProperty("gwent.dataDir");
        else System.setProperty("gwent.dataDir", previous);
    }
    @Test void demoAccountsHaveUsableProductionDecksWithoutEmail() throws Exception {
        DemoData.seed();
        for (String name : new String[]{"DemoAlice", "DemoBob"}) {
            assertEquals("true", UserController.getUserField(name, "isVerified"));
            assertEquals("Demo1234@", UserController.getUserField(name, "password"));
            Player player = new Player(name);
            UserController.setInitialDeck(name);
            assertEquals(22, player.getDeck().size());
            assertTrue(player.getDeck().stream().allMatch(card -> card.isUnit()));
            assertEquals("Monsters", player.getFaction());
        }
    }
    @Test void demoSeedingRefusesAnExistingUserDirectory() {
        UserController.makeUser("existing", "Unchanged", "demo@example.com", "Existing");
        assertThrows(IllegalStateException.class, DemoData::seed);
        assertEquals("Unchanged", UserController.getUserField("existing", "password"));
        assertFalse(UserController.usernameExists("DemoAlice"));
    }
}
