package server;

import common.GamePaths;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import server.controller.UserController;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class UserPersistenceTest {
    @TempDir Path temp;
    String previous;
    @BeforeEach void isolateState() {
        previous = System.getProperty("gwent.dataDir");
        System.setProperty("gwent.dataDir", temp.toString());
    }
    @AfterEach void restoreState() {
        if (previous == null) System.clearProperty("gwent.dataDir");
        else System.setProperty("gwent.dataDir", previous);
    }
    void create(String name) {
        UserController.makeUser(name, "Test-only-password-123", "demo@example.com", "Demo");
    }
    @Test void registrationPersistsInConfiguredDirectory() {
        create("alice");
        assertTrue(UserController.usernameExists("alice"));
        assertEquals("Demo", UserController.getUserField("alice", "nickname"));
        assertEquals("demo@example.com", UserController.getUserField("alice", "email"));
        assertNotNull(UserController.getUserField("alice", "leader"));
        assertTrue(Files.isDirectory(temp.resolve("Players/alice/decks")));
        assertTrue(Files.isRegularFile(temp.resolve("Players/alice/details.json")));
    }
    @Test void fieldUpdatesPreserveStringsAndJsonCollections() {
        create("alice");
        UserController.setField("alice", "nickname", "Updated Demo");
        UserController.setField("alice", "friends", "[\"bob\",\"carol\"]");
        assertEquals("Updated Demo", UserController.getUserField("alice", "nickname"));
        assertEquals(List.of("bob", "carol"), UserController.getArrayFields("alice", "friends"));
    }
    @Test void renameAndRemovalAffectOnlyThatUser() {
        create("alice"); create("bob");
        UserController.setUsername("alice", "renamed");
        assertFalse(UserController.usernameExists("alice"));
        assertEquals("demo@example.com", UserController.getUserField("renamed", "email"));
        UserController.removeUser("renamed");
        assertFalse(UserController.usernameExists("renamed"));
        assertTrue(UserController.usernameExists("bob"));
    }
    @Test void rememberLoginCanBeCleared() {
        assertNull(UserController.getStayUser());
        UserController.setStayLogin("alice", true);
        assertEquals("alice", UserController.getStayUser());
        UserController.setStayLogin("", false);
        assertNull(UserController.getStayUser());
    }
    @Test void matchmakingPoolRoundTripStartsEmpty() {
        assertEquals(List.of(), UserController.getRandoms());
        UserController.addRandom("alice"); UserController.addRandom("bob");
        assertEquals(List.of("alice", "bob"), UserController.getRandoms());
        UserController.removeRandom("alice");
        assertEquals(List.of("bob"), UserController.getRandoms());
    }
    @Test void championsCanBeAddedAndReset() {
        assertEquals(List.of(), UserController.getChampions());
        UserController.addChampion("alice");
        assertEquals(List.of("alice"), UserController.getChampions());
        UserController.removeChampions();
        assertEquals(List.of(), UserController.getChampions());
    }
    @Test void initializingPathsNeverOverwritesExistingData() throws Exception {
        GamePaths.state("Players/");
        Path randoms = temp.resolve("random.json");
        Files.writeString(randoms, "{\"randoms\":[\"existing\"]}");
        GamePaths.state("Games/");
        assertEquals(List.of("existing"), UserController.getRandoms());
    }
    @Test void assetsComeFromProductionResources() {
        assertTrue(Files.isRegularFile(Path.of(GamePaths.asset("Cards/details.json"))));
        assertEquals("10", UserController.getCardFields("Heavy Zerrikanian Fire Scorpion").get(4));
        assertFalse(GamePaths.asset("Cards/details.json").contains("src/test"));
    }
}
