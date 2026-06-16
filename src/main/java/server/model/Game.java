package server.model;

import server.controller.LeaderController;
import server.model.Cards.Card;

import java.util.ArrayList;

public class Game {
    private final int id;
    private Player starter;
    private Player follower;
    private Player currentPlayer;
    private LeaderController leaderController = new LeaderController();
    private boolean hasFog, hasFrost, hasRain;
    private final ArrayList<Card> weatherCards = new ArrayList<>();
    private int roundNumber = 1; // should be a label
    private final boolean isPublic;

    public Game(Player player1, Player player2, int id, boolean isPublic) {
        this.id = id;
        starter = player1;
        follower = player2; // for now. we've got to change it in network phase
        starter.setGame(this);
        follower.setGame(this);
        this.isPublic = isPublic;
        leaderController = new LeaderController();
    }

    public void launchGame() {
        if (follower.getFaction().equals("Scoia'tael")) {
            currentPlayer = follower;
            follower = starter;
            starter = currentPlayer;
        } else
            currentPlayer = starter;

        for (Card card : starter.getDeck())
            card.setGame(this);
        for (Card card : follower.getDeck())
            card.setGame(this);
        for (Card card : starter.getHand())
            card.setGame(this);
        for (Card card : follower.getHand())
            card.setGame(this);

        if (starter.getLeader().equals("Daisy of the Valley")) {
            leaderController.executeAction("Daisy of the Valley", starter.getUsername());
            currentPlayer = follower;
        }

        if (follower.getLeader().equals("Daisy of the Valley")) {
            leaderController.executeAction("Daisy of the Valley", follower.getUsername());
            currentPlayer = starter;
        }
    }

    public boolean hasFrost() {
        return hasFrost;
    }

    public boolean hasFog() {
        return hasFog;
    }

    public boolean hasRain() {
        return hasRain;
    }

    public ArrayList<Card> getWeatherCards() {
        return weatherCards;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

//    public Leader getLeader() {
//        return leader;
//    }

    public int getId() {
        return id;
    }

    public Player getStarter() {
        return starter;
    }

    public Player getFollower() {
        return follower;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setRoundNumber(int roundNumber) {
        this.roundNumber = roundNumber;
    }

    public void setCurrentPlayer(Player currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public void setHasFog(boolean hasFog) {
        this.hasFog = hasFog;
    }

    public void setHasFrost(boolean hasFrost) {
        this.hasFrost = hasFrost;
    }

    public void setHasRain(boolean hasRain) {
        this.hasRain = hasRain;
    }
}