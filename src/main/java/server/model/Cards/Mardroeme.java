package server.model.Cards;

import server.GameServer;
import server.model.Log;
import server.model.Player;

import java.util.ArrayList;

public class Mardroeme extends Card {

    protected Mardroeme(String name, Player player) {
        super(name, player);
    }
    @Override
    public void executeAction(){
        GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.MARDROEME.getValue() +
                game.getCurrentPlayer().getUsername() + " " + dropIndex);
        ArrayList<Card> row = new ArrayList<>();
        switch (dropIndex) {
            case 0:
                row = game.getCurrentPlayer().getCloseCombat();
                break;
            case 1:
                row = game.getCurrentPlayer().getRanged();
                break;
            case 2:
                row = game.getCurrentPlayer().getSiege();
                break;
        }
        for (Card card : row)
            if (card.getAbility().equals("Berserker"))
                ((Berserker) card).transformToBear();
    }
}
