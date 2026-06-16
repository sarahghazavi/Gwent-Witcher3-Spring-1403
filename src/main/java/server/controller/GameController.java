package server.controller;

import javafx.util.Pair;
import server.model.Game;
import server.GameServer;
import server.model.Cards.Card;
import server.model.Log;
import server.model.Player;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class GameController {
    public static void fillHand(Player player) {
        ArrayList<Card> deck = player.getDeck();
        ArrayList<Card> hand = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            hand.add(deck.get(ThreadLocalRandom.current().nextInt(0, deck.size())));
            deck.remove(hand.get(hand.size() - 1));
        }
        player.setHand(hand);
    }

    public static void endRound(Game game) {
        ArrayList<Card> playerCards = new ArrayList<>(game.getStarter().getCloseCombat());
        playerCards.addAll(game.getStarter().getRanged());
        playerCards.addAll(game.getStarter().getSiege());
        if (game.getStarter().getCloseHorn() != null)
            playerCards.add(game.getStarter().getCloseHorn());
        if (game.getStarter().getRangedHorn() != null)
            playerCards.add(game.getStarter().getRangedHorn());
        if (game.getStarter().getSiegeHorn() != null)
            playerCards.add(game.getStarter().getSiegeHorn());
        int randomCard;
        do {
            randomCard = (game.getStarter().getFaction().equals("Monsters") && playerCards.size() > 0) ? new SecureRandom().nextInt(playerCards.size()) : -1;
        } while (randomCard != -1 && (playerCards.get(randomCard).getAbility().equals("Special") || playerCards.get(randomCard).getAbility().equals("Transformer")));
        try {
            for (Card card : playerCards) {
                if (card.getAbility().equals("Transformer"))
                    continue;
                else if (randomCard != -1 && card.equals(playerCards.get(randomCard)))
                    continue;
                // graphic part
                GameServer.appendLog(game.getStarter().getUsername(), Log.REMOVE.getValue() + "board " + card.getName() +
                        " " + game.getStarter().getUsername() + " " + card.getId());
                GameServer.appendLog(game.getStarter().getUsername(), Log.ADD.getValue() + "discard " + card.getName() +
                        " " + game.getStarter().getUsername() + " " + card.getId());
                // logic part
                game.getStarter().getDeadCards().add(card);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        game.getStarter().getCloseCombat().clear();
        game.getStarter().getRanged().clear();
        game.getStarter().getSiege().clear();
        game.getStarter().setCloseHorn(null);
        game.getStarter().setRangedHorn(null);
        game.getStarter().setSiegeHorn(null);
        if (randomCard != -1)
            game.getStarter().declareCardPlace(playerCards.get(randomCard).getDropIndex(), playerCards.get(randomCard));
        for (Card card : playerCards)
            if (card.getAbility().equals("Transformer")) {
                Card newCard = getRandomCard(card, game.getStarter());
                newCard.setDropIndex(card.getDropIndex());
                GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.TRANSFORM.getValue() + card.getId() +
                        " " + newCard.getName() + " " + newCard.getId());
                game.getStarter().declareCardPlace(newCard.getDropIndex(), newCard);
            }
        applyFactionAbility(game.getStarter());

        ArrayList<Card> enemyCards = new ArrayList<>(game.getFollower().getCloseCombat());
        enemyCards.addAll(game.getFollower().getRanged());
        enemyCards.addAll(game.getFollower().getSiege());
        if (game.getFollower().getCloseHorn() != null)
            enemyCards.add(game.getFollower().getCloseHorn());
        if (game.getFollower().getRangedHorn() != null)
            enemyCards.add(game.getFollower().getRangedHorn());
        if (game.getFollower().getSiegeHorn() != null)
            enemyCards.add(game.getFollower().getSiegeHorn());
        do {
            randomCard = (game.getFollower().getFaction().equals("Monsters") && enemyCards.size() > 0) ? new SecureRandom().nextInt(enemyCards.size()) : -1;
        } while (randomCard != -1 && enemyCards.get(randomCard).getAbility().equals("Special"));
        for (Card card : enemyCards) {
            if (card.getAbility().equals("Transformer"))
                continue;
            else if (randomCard != -1 && card.equals(enemyCards.get(randomCard)))
                continue;
            // graphic part
            GameServer.appendLog(game.getStarter().getUsername(), Log.REMOVE.getValue() + "board " + card.getName() +
                    " " + game.getFollower().getUsername() + " " + card.getId());
            GameServer.appendLog(game.getStarter().getUsername(), Log.ADD.getValue() + "discard " + card.getName() +
                    " " + game.getFollower().getUsername() + " " + card.getId());
            // logic part
            game.getFollower().getDeadCards().add(card);
        }
        game.getFollower().getCloseCombat().clear();
        game.getFollower().getRanged().clear();
        game.getFollower().getSiege().clear();
        game.getFollower().setCloseHorn(null);
        game.getFollower().setRangedHorn(null);
        game.getFollower().setSiegeHorn(null);
        if (randomCard != -1)
            game.getFollower().declareCardPlace(enemyCards.get(randomCard).getDropIndex(), enemyCards.get(randomCard));
        for (Card card : enemyCards)
            if (card.getAbility().equals("Transformer")) {
                Card newCard = getRandomCard(card, game.getFollower());
                newCard.setDropIndex(card.getDropIndex());
                GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.TRANSFORM.getValue() + card.getId() +
                        " " + newCard.getName() + " " + newCard.getId());
                game.getFollower().declareCardPlace(newCard.getDropIndex(), newCard);
            }

        applyFactionAbility(game.getFollower());

        for (Card card : game.getWeatherCards()) {
            // graphic part
            GameServer.appendLog(game.getStarter().getUsername(), Log.REMOVE.getValue() + "board " + card.getName() +
                    " " + game.getFollower().getUsername() + " " + card.getId());
            GameServer.appendLog(game.getStarter().getUsername(), Log.ADD.getValue() + "discard " + card.getName() +
                    " " + game.getFollower().getUsername() + " " + card.getId());
            // logic part
            game.getFollower().getDeadCards().add(card);
        }
        game.getWeatherCards().clear();
        game.setHasFrost(false);
        game.setHasFog(false);
        game.setHasRain(false);
        GameServer.appendLog(game.getStarter().getUsername(), Log.CLEAR_WEATHER.getValue());
        game.setRoundNumber(game.getRoundNumber() + 1);
    }

    public static void applyFactionAbility(Player player) {
        if (player.getFaction().equals("Realms Northern")) {
            if (player.getRoundScore(player.getGame().getRoundNumber()) > player.getEnemy().getRoundScore(player.getGame().getRoundNumber())) {
                // a label showing realms northern ability is applied
                int randomCard = new SecureRandom().nextInt(player.getDeck().size());
                // graphic part
                GameServer.appendLog(player.getUsername(), Log.REMOVE.getValue() + "deck " +
                        player.getDeck().get(randomCard).getName() + " " + player.getUsername() + " " + player.getDeck().get(randomCard).getId());
                GameServer.appendLog(player.getUsername(), Log.ADD.getValue() + "hand " +
                        player.getDeck().get(randomCard).getName() + " " + player.getUsername() + " " + player.getDeck().get(randomCard).getId());
                // logic part
                player.getHand().add(player.getDeck().get(randomCard));
                player.getDeck().remove(player.getDeck().get(randomCard));
            }
        } else if (player.getFaction().equals("Skellige") && player.getGame().getRoundNumber() == 2) {
            for (int i = 0; i < 2 && !player.getDeadCards().isEmpty(); i++) {
                int randomCard = new SecureRandom().nextInt(player.getDeadCards().size());
                // graphic part
                GameServer.appendLog(player.getUsername(), Log.REMOVE.getValue() + "discard " +
                        player.getDeadCards().get(randomCard).getName() + " " + player.getUsername() + " " +
                        player.getDeadCards().get(randomCard).getId());
                GameServer.appendLog(player.getUsername(), Log.ADD.getValue() + "hand " +
                        player.getDeadCards().get(randomCard).getName() + " " + player.getUsername() + " " +
                        player.getDeadCards().get(randomCard).getId());
                putCard(player.getUsername(), String.valueOf(player.getDeadCards().get(randomCard).getId()),
                        String.valueOf(player.getDeadCards().get(randomCard).getDropIndex()));
                // logic part
                player.getDeadCards().remove(player.getDeadCards().get(randomCard));
            }
        }
    }

    public static Card getRandomCard(Card card, Player player) {
        if (card.getPosition().equals("Close Combat Unit"))
            return Card.getCard("Yennefer of Vengerberg", player);
        return Card.getCard("Vidkaarl", player);
    }

    public static String getCurrentPlayer(String username) {
        return Objects.requireNonNull(Player.getPlayerByName(username)).getGame().getCurrentPlayer().getUsername();
    }

    public static void redraw(String username, String ID) {
        int cardID = Integer.parseInt(ID);
        Player player = Player.getPlayerByName(username);
        Card card = Card.getCardByID(cardID);
        assert player != null;
        assert card != null;
        Card deckCard = player.getDeck().get(0);
        int deckId = player.getDeck().get(0).getId();
        String deckName = player.getDeck().get(0).getName();
        player.getHand().remove(card);
        GameServer.appendLog(username, "IGNORE " + username + " " + Log.REMOVE.getValue() + "hand " +
                card.getName() + " " + username + " " + cardID);
        player.getDeck().add(card);
        GameServer.appendLog(username, "IGNORE " + username + " " + Log.ADD.getValue() + "deck " +
                card.getName() + " " + username + " " + cardID);
        player.getDeck().remove(deckCard);
        GameServer.appendLog(username, "IGNORE " + username + " " + Log.REMOVE.getValue() + "deck " +
                deckName + " " + username + " " + deckId);
        player.getHand().add(deckCard);
        GameServer.appendLog(username, "IGNORE " + username + " " + Log.ADD.getValue() + "hand " +
                deckName + " " + username + " " + deckId);
    }

    public static void putCard(String username, String ID, String index) {
        Card card = Card.getCardByID(Integer.parseInt(ID));
        Player player = Player.getPlayerByName(username);
        assert card != null;
        assert player != null;
        // remove from hand
        player.getHand().remove(card);
        GameServer.appendLog(username, Log.REMOVE.getValue() + "hand " + card.getName() + " " + username + " " +
                card.getId());

        // Call Animations [weather]
        card.setDropIndex(Integer.parseInt(index));
        card.executeAction();

        // add to game board, except for decoy, spy and clear weather
        if (!card.getName().equals("Decoy") && !card.getAbility().equals("Spy")
                && !card.getPosition().equals("Weather")) {
            player.declareCardPlace(Integer.parseInt(index), card);
            GameServer.appendLog(username, Log.ADD.getValue() +
                    "board " + card.getName() + " " + username + " " + card.getId() + " " + index);
        } else if (card.getAbility().equals("Spy")) {
            player.getEnemy().declareCardPlace(Integer.parseInt(index), card);
            GameServer.appendLog(username, Log.ADD.getValue() +
                    "board " + card.getName() + " " + player.getEnemy().getUsername() + " " + card.getId() + " " + index);
        }
        changeScore(player);
        GameServer.appendLog(username, Log.CHANGE_TURN.getValue());
    }

    public static void putDecoy(String username, String decoyID, String cardID) {
        Player player = Player.getPlayerByName(username);
        Card decoy = Card.getCardByID(Integer.parseInt(decoyID));
        Card card = Card.getCardByID(Integer.parseInt(cardID));

        assert decoy != null;
        assert player != null;

        player.getHand().remove(decoy);
        GameServer.appendLog(username, Log.REMOVE.getValue() + "hand " + decoy.getName() + " " + username + " " + decoy.getId());

        player.getDeadCards().add(decoy);
        GameServer.appendLog(username, Log.ADD.getValue() + "discard " + decoy.getName() + " " + username + " " + decoy.getId());

        player.getCloseCombat().remove(card);
        player.getRanged().remove(card);
        player.getSiege().remove(card);
        GameServer.appendLog(username, Log.REMOVE.getValue() + "board " + card.getName() + " " + username + " " + card.getId());

        player.getHand().add(card);
        GameServer.appendLog(username, Log.ADD.getValue() + "hand " + card.getName() + " " + username + " " + card.getId());

        if (card.getAbility().equals("Spy"))
            card.setPlayer(player);

        changeScore(player);
        GameServer.appendLog(username, Log.CHANGE_TURN.getValue());
    }

    public void putMedic(String username, String medicID, String cardID, String medicDropIndex, String cardDropIndex) {
        Player player = Player.getPlayerByName(username);
        Card medic = Card.getCardByID(Integer.parseInt(medicID));
        Card card = Card.getCardByID(Integer.parseInt(cardID));
        assert player != null;
        assert medic != null;
        player.getHand().remove(medic);
        GameServer.appendLog(username, Log.REMOVE.getValue() + "hand " + medic.getName() + " " + username + " " + medic.getId());

        player.declareCardPlace(Integer.parseInt(medicDropIndex), medic);
        GameServer.appendLog(username, Log.ADD.getValue() + "board " + medic.getName() + " " + username + " " + medic.getId() + " " + medicDropIndex);

        if (card != null) {
            player.getDeadCards().remove(card);
            GameServer.appendLog(username, Log.REMOVE.getValue() + "discard " + card.getName() + " " + username + " " + card.getId());

            card.setDropIndex(Integer.parseInt(cardDropIndex));
            card.executeAction();

            if (!card.getName().equals("Decoy") && !card.getAbility().equals("Spy")
                    && !card.getPosition().equals("Weather")) {
                player.declareCardPlace(Integer.parseInt(cardDropIndex), card);
                GameServer.appendLog(username, Log.ADD.getValue() +
                        "board " + card.getName() + " " + username + " " + card.getId() + " " + cardDropIndex);
            } else if (card.getAbility().equals("Spy")) {
                player.getEnemy().declareCardPlace(Integer.parseInt(cardDropIndex), card);
                GameServer.appendLog(username, Log.ADD.getValue() +
                        "board " + card.getName() + " " + player.getEnemy().getUsername() + " " + card.getId() + " " + cardDropIndex);
            }
        }
        changeScore(player);
        GameServer.appendLog(username, Log.CHANGE_TURN.getValue());
    }

    public void relentless(String username, String cardID) {
        Player player = Player.getPlayerByName(username);
        Card card = Card.getCardByID(Integer.parseInt(cardID));
        assert player != null;
        assert card != null;

        player.getEnemy().getDeadCards().remove(card);
        GameServer.appendLog(username, Log.REMOVE.getValue() + "discard " + card.getName() + " " + player.getEnemy().getUsername() + " " + card.getId());

        player.getHand().add(card);
        GameServer.appendLog(username, Log.ADD.getValue() + "hand " + card.getName() + " " + username + " " + card.getId());

        changeScore(player);
        GameServer.appendLog(username, Log.CHANGE_TURN.getValue());
    }

    public void kingOfWildHunt(String username, String cardID) {
        Player player = Player.getPlayerByName(username);
        Card card = Card.getCardByID(Integer.parseInt(cardID));
        assert player != null;
        assert card != null;
        player.getDeadCards().remove(card);
        GameServer.appendLog(username, Log.REMOVE.getValue() + "discard " + card.getName() + " " + player.getUsername() + " " + card.getId());

        player.getHand().add(card);
        GameServer.appendLog(username, Log.ADD.getValue() + "hand " + card.getName() + " " + username + " " + card.getId());
    }


    public static Pair<Integer, Integer> changeScore(Player player) {
        int playerCloseScore = 0;

        for (Card card : player.getCloseCombat())
            playerCloseScore += card.setCurrentPower(player.getCloseCombat(),
                    player.getCloseHorn() != null &&
                            player.getCloseHorn().getName().equals("Commander's Horn"), player.getGame().hasFrost());

        int playerRangedScore = 0;
        for (Card card : player.getRanged())
            playerRangedScore += card.setCurrentPower(player.getRanged(),
                    player.getRangedHorn() != null &&
                            player.getRangedHorn().getName().equals("Commander's Horn"), player.getGame().hasFog());

        int playerSiegeScore = 0;
        for (Card card : player.getSiege())
            playerSiegeScore += card.setCurrentPower(player.getSiege(),
                    player.getSiegeHorn() != null &&
                            player.getSiegeHorn().getName().equals("Commander's Horn"), player.getGame().hasRain());

        int enemyCloseScore = 0;
        for (Card card : player.getEnemy().getCloseCombat())
            enemyCloseScore += card.setCurrentPower(player.getEnemy().getCloseCombat(),
                    player.getEnemy().getCloseHorn() != null &&
                            player.getEnemy().getCloseHorn().getName().equals("Commander's Horn"), player.getGame().hasFrost());

        int enemyRangedScore = 0;
        for (Card card : player.getEnemy().getRanged())
            enemyRangedScore += card.setCurrentPower(player.getEnemy().getRanged(),
                    player.getEnemy().getRangedHorn() != null &&
                            player.getEnemy().getRangedHorn().getName().equals("Commander's Horn"), player.getGame().hasFog());

        int enemySiegeScore = 0;
        for (Card card : player.getEnemy().getSiege())
            enemySiegeScore += card.setCurrentPower(player.getEnemy().getSiege(),
                    player.getEnemy().getSiegeHorn() != null &&
                            player.getEnemy().getSiegeHorn().getName().equals("Commander's Horn"), player.getGame().hasRain());
        GameServer.appendLog(player.getUsername(), Log.SET_SCORE.getValue() + player.getUsername() +
                " " + playerCloseScore + " " + playerRangedScore + " " + playerSiegeScore + " " +
                player.getEnemy().getUsername() + " " + enemyCloseScore + " " + enemyRangedScore + " " + enemySiegeScore);
        return new Pair<>(playerCloseScore + playerRangedScore + playerSiegeScore, enemyCloseScore + enemyRangedScore + enemySiegeScore);
    }

    public static void passRound(String username) {
        Player player = Player.getPlayerByName(username);
        assert player != null;
        player.setHasPassedRound(true);
        if (!player.getEnemy().hasPassedRound()) {
            GameServer.appendLog(player.getUsername(), Log.PASS.getValue() + player.getUsername());
            changeScore(player);
            GameServer.appendLog(player.getUsername(), Log.CHANGE_TURN.getValue());
        } else {
            try {
                endRound(username);
            } catch (Exception e) {
                System.out.println("GameController : passRound");
            }
        }
    }

    public static void endRound(String username) {
        Player player = Player.getPlayerByName(username);
        assert player != null;
        Player enemy = player.getEnemy();
        Pair<Integer, Integer> totalScores = changeScore(player);
        player.setRoundScore(player.getGame().getRoundNumber(), totalScores.getKey());
        player.getEnemy().setRoundScore(player.getGame().getRoundNumber(), totalScores.getValue());
        if (Objects.equals(totalScores.getKey(), totalScores.getValue())) {
            // tie
            if (player.getFaction().equals("Empire Nilfgaardian") &&
                    !player.getEnemy().getFaction().equals("Empire Nilfgaardian")) {
                player.getEnemy().setLife(player.getEnemy().getLife() - 1);
                GameServer.appendLog(username, Log.LOSE_LIFE.getValue() + enemy.getUsername());
                System.out.println("player won");
            } else if (!player.getFaction().equals("Empire Nilfgaardian") &&
                    player.getEnemy().getFaction().equals("Empire Nilfgaardian")) {
                player.setLife(player.getLife() - 1);
                GameServer.appendLog(username, Log.LOSE_LIFE.getValue() + player.getUsername());
                System.out.println("enemy won");
            } else {
                player.getEnemy().setLife(player.getEnemy().getLife() - 1);
                player.setLife(player.getLife() - 1);
                GameServer.appendLog(username, Log.LOSE_LIFE.getValue() + enemy.getUsername());
                GameServer.appendLog(username, Log.LOSE_LIFE.getValue() + player.getUsername());
                System.out.println("that's a tie");
            }
        } else if (totalScores.getKey() > totalScores.getValue()) {
            // player won
            player.getEnemy().setLife(player.getEnemy().getLife() - 1);
            GameServer.appendLog(username, Log.LOSE_LIFE.getValue() + enemy.getUsername());
            System.out.println("Player won");
        } else {
            // enemy won
            player.setLife(player.getLife() - 1);
            GameServer.appendLog(username, Log.LOSE_LIFE.getValue() + player.getUsername());
            System.out.println("Enemy won");
        }

        GameServer.appendLog(player.getUsername(), Log.END_ROUND.getValue() + player.getGame().getRoundNumber());
        if (player.getLife() == 0 || player.getEnemy().getLife() == 0) {
            String winner = (player.getLife() == 0) ? player.getEnemy().getUsername() : player.getUsername();
            String loser = (player.getLife() == 0) ? player.getUsername() : player.getEnemy().getUsername();
            GameServer.appendLog(player.getUsername(), Log.END_GAME.getValue() + winner + " " + loser + (
                    (player.getLife() + player.getEnemy().getLife() == 0) ? " tie" : ""));
            System.out.println("game over");
            try {
                Files.createFile(Paths.get("src/main/resources/Players/" +
                        player.getEnemy().getUsername() + "/turn.txt"));
                System.out.println("i released " + player.getEnemy().getUsername());
            } catch (Exception e) {
                System.out.println("GameController : passRound");
            }
        } else {
            // remove all on board cards and add them to discard pile (and apply faction ability)
            try {
                endRound(player.getGame());
            } catch (Exception e) {
                System.out.println("in end round 1");
                e.printStackTrace();
            }
            // reset scores
            changeScore(player);
            // reset round info
            player.setHasPassedRound(false);
            player.getEnemy().setHasPassedRound(false);
        }
    }

    public void CommanderoftheRedRiders(String username, String cardID) {
        Player player = Player.getPlayerByName(username);
        Card card = Card.getCardByID(Integer.parseInt(cardID));
        assert player != null;
        assert card != null;

        player.getDeck().remove(card);
        GameServer.appendLog(username, Log.REMOVE.getValue() + "deck " + card.getName() + " " + player.getUsername() + " " + card.getId());

        card.executeAction();
        changeScore(player);
        GameServer.appendLog(username, Log.CHANGE_TURN.getValue());
    }

    public void DestroyerofWorlds(String username, String hand1ID, String hand2ID, String deckID) {
        Player player = Player.getPlayerByName(username);
        Card hand1 = Card.getCardByID(Integer.parseInt(hand1ID));
        Card hand2 = Card.getCardByID(Integer.parseInt(hand2ID));
        Card deck = Card.getCardByID(Integer.parseInt(deckID));
        assert player != null;
        assert hand1 != null;
        assert hand2 != null;
        assert deck != null;
        player.getHand().remove(hand1);
        GameServer.appendLog(username, Log.REMOVE.getValue() + "hand " + hand1.getName() + " " + username + " " + hand1.getId());
        player.getDeadCards().add(hand1);
        GameServer.appendLog(username, Log.ADD.getValue() + "discard " + hand1.getName() + " " + username + " " + hand1.getId());

        player.getHand().remove(hand2);
        GameServer.appendLog(username, Log.REMOVE.getValue() + "hand " + hand2.getName() + " " + username + " " + hand2.getId());
        player.getDeadCards().add(hand2);
        GameServer.appendLog(username, Log.ADD.getValue() + "discard " + hand2.getName() + " " + username + " " + hand2.getId());

        player.getDeck().remove(deck);
        GameServer.appendLog(username, Log.REMOVE.getValue() + "deck " + deck.getName() + " " + player.getUsername() + " " + deck.getId());
        player.getHand().add(deck);
        GameServer.appendLog(username, Log.ADD.getValue() + "hand " + deck.getName() + " " + username + " " + deck.getId());
    }


    /* cheat code methods */
    public static void fulfillLife(String username) {
        Objects.requireNonNull(Player.getPlayerByName(username)).setLife(2);
        GameServer.appendLog(username, Log.RESET_LIFE.getValue() + username);
    }

    public static void clearWeather(String username) {
        Game game = Objects.requireNonNull(Player.getPlayerByName(username)).getGame();
        game.setHasFog(false);
        game.setHasFrost(false);
        game.setHasRain(false);
        game.getWeatherCards().clear();
        GameServer.appendLog(username, Log.CLEAR_WEATHER.getValue() + " storm included");
    }

    public static void addDiscardToHand(String username) {
        Player player = Player.getPlayerByName(username);
        assert player != null;
        if (player.getDeadCards().isEmpty())
            return;
        Card card = player.getDeadCards().get(new SecureRandom().nextInt(player.getDeadCards().size()));
        player.getDeadCards().remove(card);
        player.getHand().add(card);
        GameServer.appendLog(username, Log.REMOVE.getValue() + "discard " + card.getName() + " " + username + " " +
                card.getId());
        GameServer.appendLog(username, Log.ADD.getValue() + "hand " + card.getName() + " " + username + " " +
                card.getId());
    }

    public static void putWeatherFromDeck(String username) {
        Player player = Player.getPlayerByName(username);
        for (int i = 0; i < Objects.requireNonNull(player).getDeck().size(); i++)
            if (player.getDeck().get(i).getPosition().equals("Weather")) {
                Card card = player.getDeck().get(i);
                player.getDeck().remove(card);
                GameServer.appendLog(username, Log.REMOVE.getValue() + "deck " + card.getName() + " " + username + " " +
                        card.getId());
                card.executeAction();
                break;
            }
    }

    public static void passWithoutEnd(String username) {
        GameServer.appendLog(username, Log.CHANGE_TURN.getValue());
    }

    public static void addNewCardToDeck(String username) {
        Player player = Player.getPlayerByName(username);
        assert player != null;
        Card randomCard = player.getDeck().get(new SecureRandom().nextInt(player.getDeck().size()));
        Card newCard = Card.getCard(randomCard.getName(), player);
        GameServer.appendLog(username, Log.APPEND_NEW_CARD.getValue() + "deck " + newCard.getName() + " " + username + " " +
                newCard.getId());
    }
}