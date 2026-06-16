package server.model.Cards;

import server.GameServer;
import server.model.Log;
import server.model.Player;

public class Muster extends Card {
    public Muster(String cardName, Player player) {
        super(cardName, player);
    }

    @Override
    public void executeAction() {
        // function that puts this in board game
        for (int i = game.getCurrentPlayer().getDeck().size() - 1; i >= 0; i--) {
            Card card = game.getCurrentPlayer().getDeck().get(i);
            if ((name.contains(":") && card.getName().contains(":") &&
                    card.getName().substring(0, card.getName().indexOf(":"))
                            .equals(name.substring(0, name.indexOf(":")))) || card.getName().equals(this.name) ||
                    (card.getName().contains("Gaunter") && name.contains("Gaunter"))) {
                // logic part
                game.getCurrentPlayer().getDeck().remove(card);
                game.getCurrentPlayer().declareCardPlace(card.getDropIndex(), card);
                // graphic part
                GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.REMOVE.getValue() + "deck " +
                        card.getName() + " " + game.getCurrentPlayer().getUsername() + " " + card.getId());
                GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ADD.getValue() +
                        "board " + card.getName() + " " +
                        game.getCurrentPlayer().getUsername() + " " + card.getId() + " " + card.getDropIndex());
            }
        }

        for (int i = game.getCurrentPlayer().getHand().size() - 1; i >= 0; i--) {
            Card card = game.getCurrentPlayer().getHand().get(i);
            if ((name.contains(":") && card.getName().contains(":") &&
                    card.getName().substring(0, card.getName().indexOf(":"))
                            .equals(name.substring(0, name.indexOf(":")))) ||
                    card.getName().equals(this.name) ||
                    (card.getName().contains("Gaunter") && name.contains("Gaunter"))) {
                // logic part
                game.getCurrentPlayer().getHand().remove(card);
                game.getCurrentPlayer().declareCardPlace(card.getDropIndex(), card);
                // graphic part
                GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.REMOVE.getValue() + "hand " +
                        card.getName() + " " + game.getCurrentPlayer().getUsername() + " " + card.getId());
                GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.ADD.getValue() +
                        "board " + card.getName() + " " +
                        game.getCurrentPlayer().getUsername() + " " + card.getId() + " " + card.getDropIndex());
            }
        }
    }
}