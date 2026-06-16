package server.model.Cards;

import server.GameServer;
import server.controller.LeaderController;
import server.model.Log;
import server.model.Player;

import java.security.SecureRandom;
import java.util.ArrayList;

public class Spy extends Card {
    public Spy(String name, Player player) {
        super(name, player);
    }

    @Override
    public void executeAction() {
        ArrayList<Card> deck = game.getCurrentPlayer().getDeck();

        System.out.println("reaching Spy " + name + " " + getId());

        Card card = deck.get(new SecureRandom().nextInt(deck.size()));
        // logic part
        deck.remove(card);
        game.getCurrentPlayer().getHand().add(card);

        // log
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.REMOVE.getValue() + "deck " +
                card.getName() + " " + game.getCurrentPlayer().getUsername() + " " + card.getId());
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ADD.getValue() + "hand " + card.getName() +
                " " + game.getCurrentPlayer().getUsername() + " " + card.getId());

        card = deck.get(new SecureRandom().nextInt(deck.size()));
        // logic part
        deck.remove(card);
        game.getCurrentPlayer().getHand().add(card);

        // log
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.REMOVE.getValue() + "deck " +
                card.getName() + " " + game.getCurrentPlayer().getUsername() + " " + card.getId());
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ADD.getValue() + "hand " + card.getName() +
                " " + game.getCurrentPlayer().getUsername() + " " + card.getId());
    }

    @Override
    public int setCurrentPower(ArrayList<Card> row, boolean horn, boolean isWeather) {
        super.setCurrentPower(row, horn, isWeather);
        boolean isDoubled = false;
        if (LeaderController.isDoubledByLeader(game, -1))
            isDoubled = true;
        game.setCurrentPlayer(game.getCurrentPlayer().getEnemy());
        if (LeaderController.isDoubledByLeader(game, -1))
            isDoubled = true;
        game.setCurrentPlayer(game.getCurrentPlayer().getEnemy());
        currentPower = (isDoubled) ? currentPower * 2 : currentPower;
        return currentPower;
    }
}