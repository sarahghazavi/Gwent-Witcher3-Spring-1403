package server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import server.controller.GameController;
import server.controller.UserController;
import server.model.Game;
import server.model.Player;
import server.model.Cards.Card;
import server.model.Cards.Special;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class GameRulesTest {
    @TempDir Path temp;
    String previous;
    Player first, second;
    Game game;
    @BeforeEach void prepareGame() {
        previous = System.getProperty("gwent.dataDir");
        System.setProperty("gwent.dataDir", temp.toString());
        first = player("first-" + UUID.randomUUID());
        second = player("second-" + UUID.randomUUID());
        first.setEnemy(second); second.setEnemy(first);
        game = new Game(first, second, 42, false);
        game.launchGame();
        GameServer.getRunningGames().put(game, new StringBuilder());
    }
    Player player(String name) {
        UserController.makeUser(name, "Test-only-password-123", "demo@example.com", "Demo");
        Player player = new Player(name);
        player.setFaction("Monsters"); player.setLeader("Bringer of Death");
        player.setHand(new ArrayList<>());
        return player;
    }
    Card card(String name) {
        Card card = Card.getCard(name, first);
        card.setGame(game);
        return card;
    }
    @AfterEach void cleanup() {
        GameServer.getRunningGames().remove(game);
        if (previous == null) System.clearProperty("gwent.dataDir");
        else System.setProperty("gwent.dataDir", previous);
    }
    @Test void normalGameStartsWithInitiatorAndAssignsBothPlayers() {
        assertSame(first, game.getCurrentPlayer());
        assertSame(game, first.getGame()); assertSame(game, second.getGame());
        assertEquals(1, game.getRoundNumber());
    }
    @Test void scoiataelFollowerStartsFirst() {
        second.setFaction("Scoia'tael");
        game.launchGame();
        assertSame(second, game.getStarter());
        assertSame(second, game.getCurrentPlayer());
        assertSame(first, game.getFollower());
    }
    @Test void scoresUseRoundNumbersOneThroughThree() {
        for (int round = 1; round <= 3; round++) first.setRoundScore(round, round * 7);
        for (int round = 1; round <= 3; round++) assertEquals(round * 7, first.getRoundScore(round));
    }
    @Test void weatherReducesOrdinaryUnitsBeforeHornMultiplier() {
        Card unit = card("Heavy Zerrikanian Fire Scorpion");
        ArrayList<Card> row = new ArrayList<>(); row.add(unit);
        assertEquals(10, unit.setCurrentPower(row, false, false));
        assertEquals(1, unit.setCurrentPower(row, false, true));
        assertEquals(2, unit.setCurrentPower(row, true, true));
        assertEquals(20, unit.setCurrentPower(row, true, false));
    }
    @Test void heroesIgnoreWeatherAndHorn() {
        Card hero = card("Geralt of Rivia");
        assertTrue(hero.isHero());
        assertEquals(15, hero.setCurrentPower(new ArrayList<>(), true, true));
    }
    @Test void moralBoostAffectsOtherCardsOnly() {
        Card unit = card("Heavy Zerrikanian Fire Scorpion");
        Card booster = card("Kaedweni Siege Expert");
        ArrayList<Card> row = new ArrayList<>(); row.add(unit); row.add(booster);
        assertEquals(11, unit.setCurrentPower(row, false, false));
        assertEquals(1, booster.setCurrentPower(row, false, false));
    }
    @Test void frostAndClearWeatherUpdateBoardDiscardAndPersistentLog() throws Exception {
        Special frost = (Special) card("Biting Frost");
        frost.bitingfrost();
        assertTrue(game.hasFrost()); assertTrue(game.getWeatherCards().contains(frost));
        Special clear = (Special) card("Clear Weather"); clear.clearweather();
        assertFalse(game.hasFrost()); assertTrue(game.getWeatherCards().isEmpty());
        assertTrue(first.getDeadCards().contains(frost)); assertTrue(first.getDeadCards().contains(clear));
        assertFalse(Files.readString(temp.resolve("Games/42.txt")).isBlank());
    }
    @Test void drawingInitialHandMovesTenCardsWithoutDuplicatingThem() {
        for (int index = 0; index < 12; index++) first.getDeck().add(card("Heavy Zerrikanian Fire Scorpion"));
        GameController.fillHand(first);
        assertEquals(10, first.getHand().size()); assertEquals(2, first.getDeck().size());
        assertTrue(first.getHand().stream().noneMatch(first.getDeck()::contains));
        assertEquals(10, first.getHand().stream().map(Card::getId).distinct().count());
    }
    @Test void resettingPlayerClearsRoundAndCardState() {
        first.getCloseCombat().add(card("Geralt of Rivia"));
        first.getDeck().add(card("Biting Frost")); first.setHasPassedRound(true);
        first.setLeaderHasPlayed(true); first.setLeaderCanPlay(false); first.setLife(1);
        first.setRoundScore(3, 45); first.reset();
        assertTrue(first.getCloseCombat().isEmpty()); assertTrue(first.getDeck().isEmpty());
        assertTrue(first.getHand().isEmpty()); assertFalse(first.hasPassedRound());
        assertFalse(first.leaderHasPlayed()); assertTrue(first.leaderCanPlay());
        assertEquals(2, first.getLife()); assertEquals(0, first.getRoundScore(3));
    }
}
