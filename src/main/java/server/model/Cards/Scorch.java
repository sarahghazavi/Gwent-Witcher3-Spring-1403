package server.model.Cards;

import server.GameServer;
import server.controller.LeaderController;
import server.model.Log;
import server.model.Player;

public class Scorch extends Card {
    public Scorch(String name, Player player) {
        super(name, player);
    }

    @Override
    public void executeAction() {
        boolean hasPlayed = game.getCurrentPlayer().leaderHasPlayed();
        try {
            switch ((getPosition())) {
                case "Close Combat Unit":
                    new LeaderController().executeAction("Queen of Dol Blathanna",
                            game.getCurrentPlayer().getUsername());
                    break;
                case "Ranged Unit":
                    new LeaderController().executeAction("Son of Medell",
                            game.getCurrentPlayer().getUsername());
                    break;
                case "Siege Unit":
                    new LeaderController().executeAction("Lord Commander of the North",
                            game.getCurrentPlayer().getUsername());
                    break;
            }
            game.getCurrentPlayer().setLeaderHasPlayed(hasPlayed);
            GameServer.appendLog(game.getCurrentPlayer().getUsername(), Log.LEADER_ACTION_RESET.getValue() +
                    game.getCurrentPlayer().getUsername());
        } catch (Exception e) {
            System.out.println("Scorch : executeAction");
        }
    }
}