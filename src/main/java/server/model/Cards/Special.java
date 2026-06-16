package server.model.Cards;

import server.GameServer;
import server.model.Log;
import server.model.Player;

import java.util.ArrayList;

public class Special extends Card {
    public Special(String cardName, Player player) {
        super(cardName, player);
    }

    @Override
    public void executeAction() {
        try {
            Special.class.getMethod(getName().toLowerCase().
                    replaceAll("[ \\-']", "")).invoke(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void impenetrablefog() {
        game.setHasFog(true);
        game.getWeatherCards().add(this);
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ADD.getValue() +
                "board " + name + " " +
                game.getCurrentPlayer().getUsername() + " " + getId() + " " + 6);
    }

    public void torrentialrain() {
        game.setHasRain(true);
        game.getWeatherCards().add(this);
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ADD.getValue() +
                "board " + name + " " +
                game.getCurrentPlayer().getUsername() + " " + getId() + " " + 6);

    }

    public void skelligestorm() {
        game.setHasRain(true);
        game.setHasFog(true);
        game.getWeatherCards().add(this);
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ADD.getValue() +
                "board " + name + " " +
                game.getCurrentPlayer().getUsername() + " " + getId() + " " + 6);
    }

    public void bitingfrost() {
        game.setHasFrost(true);
        game.getWeatherCards().add(this);
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ADD.getValue() +
                "board " + name + " " +
                game.getCurrentPlayer().getUsername() + " " + getId() + " " + 6);
    }

    public void clearweather() {
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.CLEAR_WEATHER.getValue());
        boolean storm = false;
        for (int i = game.getWeatherCards().size() - 1; i >= 0; i--) {
            if (game.getWeatherCards().get(i).getName().equals("Skellige Storm"))
                storm = true;
            else {
                Card card = game.getWeatherCards().get(i);
                if (card.player.getUsername().equals(game.getCurrentPlayer().getUsername()))
                    game.getCurrentPlayer().getDeadCards().add(card);
                else
                    game.getCurrentPlayer().getEnemy().getDeadCards().add(card);
                game.getWeatherCards().remove(card);
            }
        }

        game.setHasFrost(false);

        if (!storm) {
            game.setHasRain(false);
            game.setHasFog(false);
        }
        game.getCurrentPlayer().getDeadCards().add(this);
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ADD.getValue() +
                "discard " + name + " " +
                game.getCurrentPlayer().getUsername() + " " + getId());
    }

    public void mardroeme() {
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.MARDROEME.getValue() +
                game.getCurrentPlayer().getUsername() + " " + (dropIndex - 3));
        ArrayList<Card> row = new ArrayList<>();
        switch (dropIndex) {
            case 3:
                row = game.getCurrentPlayer().getCloseCombat();
                break;
            case 4:
                row = game.getCurrentPlayer().getRanged();
                break;
            case 5:
                row = game.getCurrentPlayer().getSiege();
                break;
        }
        for (Card card : row)
            if (card.getAbility().equals("Berserker"))
                ((Berserker) card).transformToBear();
    }

    public void scorch() {
        ArrayList<Card> maxCards = new ArrayList<>();
        int power = 0;

        ArrayList<Card> allCards = new ArrayList<>(game.getStarter().getCloseCombat());
        allCards.addAll(game.getStarter().getRanged());
        allCards.addAll(game.getStarter().getSiege());
        allCards.addAll(game.getFollower().getCloseCombat());
        allCards.addAll(game.getFollower().getRanged());
        allCards.addAll(game.getFollower().getSiege());
        for (Card card : allCards)
            if (card.getCurrentPower() >= power && !card.isHero()) {
                if (card.getCurrentPower() > power)
                    maxCards.clear();
                maxCards.add(card);
                power = card.getCurrentPower();
            }

        for (Card card : maxCards) {
            GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ANIMATION.getValue() +
                    card.getId());
            if (game.getCurrentPlayer().getCloseCombat().contains(card) ||
                    game.getCurrentPlayer().getRanged().contains(card) ||
                    game.getCurrentPlayer().getSiege().contains(card)) {
                game.getCurrentPlayer().getDeadCards().add(card);
            } else {
                game.getCurrentPlayer().getEnemy().getDeadCards().add(card);
            }
            game.getStarter().getSiege().remove(card);
            game.getStarter().getRanged().remove(card);
            game.getStarter().getCloseCombat().remove(card);
            game.getFollower().getRanged().remove(card);
            game.getFollower().getSiege().remove(card);
            game.getFollower().getCloseCombat().remove(card);
        }
    }

    public void commandershorn() {
        Card prevCard = null;
        switch (dropIndex) {
            case 3:
                prevCard = game.getCurrentPlayer().getCloseHorn();
                game.getCurrentPlayer().setCloseHorn(this);
                break;
            case 4:
                prevCard = game.getCurrentPlayer().getRangedHorn();
                game.getCurrentPlayer().setRangedHorn(this);
                break;
            case 5:
                prevCard = game.getCurrentPlayer().getSiegeHorn();
                game.getCurrentPlayer().setSiegeHorn(this);
        }
        if (prevCard != null) {
            GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.REMOVE.getValue() +
                    "board " + prevCard.getName() + " " +
                    game.getCurrentPlayer().getUsername() + " " + prevCard.getId());
            GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ADD.getValue() +
                    "discard " + prevCard.getName() + " " + game.getCurrentPlayer().getUsername() + " " + prevCard.getId());
        }
    }

    public void decoy() {
    }
}