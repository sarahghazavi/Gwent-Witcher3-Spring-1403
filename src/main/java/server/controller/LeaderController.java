package server.controller;

import server.GameServer;
import server.model.Cards.Card;
import server.model.Cards.Special;
import server.model.Game;
import server.model.Log;
import server.model.Player;

import java.security.SecureRandom;
import java.util.*;

public class LeaderController {
    Player player;

    public void executeAction(String leaderName, String username) {
        player = Player.getPlayerByName(username);
        assert player != null;
        Game game = player.getGame();
        game.getCurrentPlayer().setLeaderHasPlayed(true);
        GameServer.appendLog(username, Log.LEADER_ACTION.getValue() + username);
        try {
            LeaderController.class.getMethod(leaderName.toLowerCase().
                    replaceAll("[ -]", ""), Game.class).invoke(this, game);
        } catch (Exception e) {
            System.out.println("Leader action failed!");
        }
    }

    public void thesiegemaster(Game game) {
        ArrayList<Card> cards = game.getCurrentPlayer().getDeckCardByName("Impenetrable Fog");
        if (cards.isEmpty())
            return;
        Special special = (Special) cards.get(0);
        game.getCurrentPlayer().getDeck().remove(special);
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.REMOVE.getValue() +
                "deck " + special.getName() + " " + game.getCurrentPlayer().getUsername() + " " + special.getId());
        special.executeAction();
        GameController.changeScore(game.getCurrentPlayer());
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.CHANGE_TURN.getValue());
    }

    public void thesteelforged(Game game) {
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.CLEAR_WEATHER.getValue());
        boolean storm = false;
        for (int i = game.getWeatherCards().size() - 1; i >= 0; i--) {
            if (game.getWeatherCards().get(i).getName().equals("Skellige Storm"))
                storm = true;
            else
                game.getWeatherCards().remove(game.getWeatherCards().get(i));
        }
        game.setHasFrost(false);
        if (!storm) {
            game.setHasRain(false);
            game.setHasFog(false);
        }
    }

    public void lordcommanderofthenorth(Game game) {
        int score = 0;
        for (Card card : game.getCurrentPlayer().getEnemy().getSiege())
            if (!card.isHero())
                score += card.getCurrentPower();
        if (score < 10) return;
        ArrayList<Card> toRemove = new ArrayList<>();
        int power = 0;

        for (Card card : game.getCurrentPlayer().getEnemy().getSiege()) {
            if (card.getCurrentPower() >= power && !card.isHero()) {
                if (card.getCurrentPower() > power)
                    toRemove = new ArrayList<>();
                toRemove.add(card);
                power = card.getCurrentPower();
            }
        }

        for (Card card : toRemove) {
            GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ANIMATION.getValue() + card.getId());
            game.getCurrentPlayer().getEnemy().getSiege().remove(card);
            game.getCurrentPlayer().getEnemy().getDeadCards().add(card);
        }
    }

    public void sonofmedell(Game game) {
        int score = 0;
        for (Card card : game.getCurrentPlayer().getEnemy().getRanged())
            if (!card.isHero())
                score += card.getCurrentPower();
        if (score < 10) return;
        ArrayList<Card> toRemove = new ArrayList<>();
        int power = 0;

        for (Card card : game.getCurrentPlayer().getEnemy().getRanged()) {
            if (card.getCurrentPower() >= power && !card.isHero()) {
                if (card.getCurrentPower() > power)
                    toRemove = new ArrayList<>();
                toRemove.add(card);
                power = card.getCurrentPower();
            }
        }

        for (Card card : toRemove) {
            GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ANIMATION.getValue() + card.getId());
            game.getCurrentPlayer().getEnemy().getRanged().remove(card);
            game.getCurrentPlayer().getEnemy().getDeadCards().add(card);
        }
    }

    public void thewhiteflame(Game game) {
        ArrayList<Card> cards = game.getCurrentPlayer().getDeckCardByName("Torrential Rain");
        if (cards.isEmpty())
            return;
        Special special = (Special) cards.get(0);
        game.getCurrentPlayer().getDeck().remove(special);
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.REMOVE.getValue() +
                "deck " + special.getName() + " " + game.getCurrentPlayer().getUsername() + " " + special.getId());
        special.executeAction();
        GameController.changeScore(game.getCurrentPlayer());
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.CHANGE_TURN.getValue());
    }

    public void hisimperialmajesty(Game game) {
    }

    public void emperorofnilfgaard(Game game) {
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ELIMINATE_OPPONENT_LEADER.getValue()
                + game.getCurrentPlayer().getEnemy().getUsername());
        game.getCurrentPlayer().getEnemy().setLeaderCanPlay(false);
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.LEADER_CAN_PLAY.getValue()
                + "false " + game.getCurrentPlayer().getUsername());
    }

    public void therelentless(Game game) {
    }

    public void invaderofthenorth(Game game) {
        boolean hasUnHero = false;
        for (Card card : game.getCurrentPlayer().getDeadCards())
            if (!card.isHero()) {
                hasUnHero = true;
                break;
            }
        if (!hasUnHero) return;

        hasUnHero = false;
        for (Card card : game.getCurrentPlayer().getEnemy().getDeadCards())
            if (!card.isHero()) {
                hasUnHero = true;
                break;
            }
        if (!hasUnHero) return;

        Card playerCard;
        do
            playerCard = game.getCurrentPlayer().getDeadCards().get(new SecureRandom().nextInt(
                    game.getCurrentPlayer().getDeadCards().size()));
        while ((playerCard.isHero()));

        Card enemyCard;
        do
            enemyCard = game.getCurrentPlayer().getEnemy().getDeadCards().get(new SecureRandom().nextInt(
                    game.getCurrentPlayer().getEnemy().getDeadCards().size()));
        while ((enemyCard.isHero()));

        game.getCurrentPlayer().getDeadCards().remove(playerCard);
        GameServer.appendLog(game.getCurrentPlayer().getUsername(),
                Log.REMOVE.getValue() + "discard " + playerCard.getName() + " " +
                        game.getCurrentPlayer().getUsername() + " " + playerCard.getId());

        game.getCurrentPlayer().getHand().add(playerCard);
        GameServer.appendLog(game.getCurrentPlayer().getUsername(),
                Log.ADD.getValue() + "hand " + playerCard.getName() + " " +
                        game.getCurrentPlayer().getUsername() + " " + playerCard.getId());

        game.getCurrentPlayer().getEnemy().getDeadCards().remove(enemyCard);
        GameServer.appendLog(game.getCurrentPlayer().getUsername(),
                Log.REMOVE.getValue() + "discard " + enemyCard.getName() + " " +
                        game.getCurrentPlayer().getEnemy().getUsername() + " " + enemyCard.getId());

        game.getCurrentPlayer().getEnemy().getHand().add(enemyCard);
        GameServer.appendLog(game.getCurrentPlayer().getUsername(),
                Log.ADD.getValue() + "hand " + enemyCard.getName() + " " +
                        game.getCurrentPlayer().getEnemy().getUsername() + " " + enemyCard.getId());
    }

    public void kingofthewildhunt(Game game) {
    }

    public void destroyerofworlds(Game game) {
    }

    public void commanderoftheredriders(Game game) {
    }

    public void queenofdolblathanna(Game game) {
        int score = 0;
        for (Card card : game.getCurrentPlayer().getEnemy().getCloseCombat())
            if (!card.isHero())
                score += card.getCurrentPower();
        if (score < 10) return;
        ArrayList<Card> toRemove = new ArrayList<>();
        int power = 0;

        for (Card card : game.getCurrentPlayer().getEnemy().getCloseCombat()) {
            if (card.getCurrentPower() >= power && !card.isHero()) {
                if (card.getCurrentPower() > power)
                    toRemove = new ArrayList<>();
                toRemove.add(card);
                power = card.getCurrentPower();
            }
        }
        for (Card card : toRemove) {
            GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ANIMATION.getValue() + card.getId());
            game.getCurrentPlayer().getEnemy().getCloseCombat().remove(card);
            game.getCurrentPlayer().getEnemy().getDeadCards().add(card);
        }

    }

    public void daisyofthevalley(Game game) {
        Card card = player.getDeck().get(new SecureRandom().nextInt(
                player.getDeck().size()));

        player.getDeck().remove(card);

        player.getHand().add(card);
    }

    public void purebloodelf(Game game) {
        ArrayList<Card> cards = game.getCurrentPlayer().getDeckCardByName("Biting Frost");
        if (cards.isEmpty())
            return;
        Special special = (Special) cards.get(0);
        game.getCurrentPlayer().getDeck().remove(special);
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.REMOVE.getValue() +
                "deck " + special.getName() + " " + game.getCurrentPlayer().getUsername() + " " + special.getId());
        special.executeAction();
        GameController.changeScore(game.getCurrentPlayer());
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.CHANGE_TURN.getValue());
    }

    public void hopeoftheaenseidhe(Game game) {
        int closeScore = 0, rangedScore = 0;
        for (Card card : game.getCurrentPlayer().getCloseCombat())
            if (card.getPosition().equals("Agile Unit")) {
                closeScore = card.setCurrentPower(game.getCurrentPlayer().getCloseCombat(),
                        game.getCurrentPlayer().getCloseHorn() != null, game.hasFrost());

                game.getCurrentPlayer().getCloseCombat().remove(card);
                game.getCurrentPlayer().getRanged().add(card);

                rangedScore = card.setCurrentPower(game.getCurrentPlayer().getRanged(),
                        game.getCurrentPlayer().getRangedHorn() != null, game.hasFog());
                game.getCurrentPlayer().getCloseCombat().add(card);
                game.getCurrentPlayer().getRanged().remove(card);
                break;
            }

        if (rangedScore > closeScore) {
            Iterator<Card> iterator = game.getCurrentPlayer().getCloseCombat().iterator();
            while (iterator.hasNext()) {
                Card card = iterator.next();
                if (card.getPosition().equals("Agile Unit")) {
                    GameServer.appendLog(game.getCurrentPlayer().getUsername(),
                            Log.REMOVE.getValue() + "board " + card.getName() + " " +
                                    game.getCurrentPlayer().getUsername() + " " + card.getId());

                    GameServer.appendLog(game.getCurrentPlayer().getUsername(),
                            Log.ADD.getValue() + "board " + card.getName() + " " +
                                    game.getCurrentPlayer().getUsername() + " " + card.getId() + " " + 1);

                    game.getCurrentPlayer().getRanged().add(card);
                    iterator.remove();
                }
            }
        }

        if (rangedScore < closeScore) {
            Iterator<Card> iterator = game.getCurrentPlayer().getRanged().iterator();
            while (iterator.hasNext()) {
                Card card = iterator.next();
                if (card.getPosition().equals("Agile Unit")) {
                    GameServer.appendLog(game.getCurrentPlayer().getUsername(),
                            Log.REMOVE.getValue() + "board " + card.getName() + " " +
                                    game.getCurrentPlayer().getUsername() + " " + card.getId());

                    GameServer.appendLog(game.getCurrentPlayer().getUsername(),
                            Log.ADD.getValue() + "board " + card.getName() + " " +
                                    game.getCurrentPlayer().getUsername() + " " + card.getId() + " " + 0);

                    game.getCurrentPlayer().getCloseCombat().add(card);
                    iterator.remove();
                }
            }
        }
    }

    public void crachancraite(Game game) {
        ArrayList<Card> playerDeck = game.getCurrentPlayer().getDeck();
        ArrayList<Card> enemyDeck = game.getCurrentPlayer().getEnemy().getDeck();
        ArrayList<Card> playerDead = game.getCurrentPlayer().getDeadCards();
        ArrayList<Card> enemyDead = game.getCurrentPlayer().getEnemy().getDeadCards();

        for (Card card : playerDead) {
            GameServer.appendLog(game.getCurrentPlayer().getUsername(),
                    Log.REMOVE.getValue() + "discard " + card.getName() + " " +
                            game.getCurrentPlayer().getUsername() + " " + card.getId());

            GameServer.appendLog(game.getCurrentPlayer().getUsername(),
                    Log.ADD.getValue() + "deck " + card.getName() + " " +
                            game.getCurrentPlayer().getUsername() + " " + card.getId());
        }

        for (Card card : enemyDead) {
            GameServer.appendLog(game.getCurrentPlayer().getUsername(),
                    Log.REMOVE.getValue() + "discard " + card.getName() + " " +
                            game.getCurrentPlayer().getEnemy().getUsername() + " " + card.getId());

            GameServer.appendLog(game.getCurrentPlayer().getUsername(),
                    Log.ADD.getValue() + "deck " + card.getName() + " " +
                            game.getCurrentPlayer().getEnemy().getUsername() + " " + card.getId());
        }

        playerDeck.addAll(playerDead);
        enemyDeck.addAll(enemyDead);
        playerDead.clear();
        enemyDead.clear();
    }

    public static boolean isDoubledByLeader(Game game, int index) {
        try {
            return (boolean) LeaderController.class.getMethod(game.getCurrentPlayer().getLeader().toLowerCase().
                            replaceAll("[ \\-]", "") + "Doubled", Game.class, Integer.TYPE).
                    invoke(null, game, index);
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean kingoftemeriaDoubled(Game game, int index) {
        return game.getCurrentPlayer().leaderHasPlayed() && game.getCurrentPlayer().leaderCanPlay() &&
                index == 2;
    }

    public static boolean bringerofdeathDoubled(Game game, int index) {
        return game.getCurrentPlayer().leaderHasPlayed() && game.getCurrentPlayer().leaderCanPlay() &&
                index == 0;
    }

    public static boolean thebeautifulDoubled(Game game, int index) {
        return game.getCurrentPlayer().leaderHasPlayed() && game.getCurrentPlayer().leaderCanPlay() &&
                index == 1;
    }

    public static boolean thetreacherousDoubled(Game game, int index) {
        return (game.getCurrentPlayer().leaderHasPlayed() && game.getCurrentPlayer().leaderCanPlay()) ||
                (game.getCurrentPlayer().getEnemy().leaderHasPlayed() && game.getCurrentPlayer().getEnemy().leaderCanPlay());
    }
}