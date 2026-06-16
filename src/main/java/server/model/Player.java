package server.model;

import server.controller.UserController;
import server.model.Cards.Card;

import java.util.ArrayList;
import java.util.Arrays;

public class Player {
    private static final ArrayList<Player> allPlayers = new ArrayList<>();
    private final String username;
    private Game game;
    private Player enemy;
    private String leader;
    private String faction;
    private boolean hasPassedRound = false;
    private boolean leaderHasPlayed = false;
    private boolean leaderCanPlay = true;
    private ArrayList<Card> hand;
    private ArrayList<Card> deck;
    private ArrayList<Card> deadCards;
    private ArrayList<Card> closeCombat = new ArrayList<>();
    private ArrayList<Card> ranged = new ArrayList<>();
    private ArrayList<Card> siege = new ArrayList<>();
    private Card closeHorn = null, rangedHorn = null, siegeHorn = null;
    private int life = 2;
    private int[] scores = new int[3]; // round scores

    public Player(String username) {
        this.username = username;
        leader = UserController.getUserField(username, "leader");
        faction = UserController.getUserField(username, "faction");
        allPlayers.add(this);
        deck = new ArrayList<>();
        deadCards = new ArrayList<>();
        Arrays.fill(scores, 0);
    }

    public String getUsername() {
        return username;
    }

    public Game getGame() {
        return game;
    }

    public Player getEnemy() {
        return enemy;
    }

    public String getLeader() {
        return leader;
    }

    public String getFaction() {
        return faction;
    }

    public boolean hasPassedRound() {
        return hasPassedRound;
    }

    public boolean leaderHasPlayed() {
        return leaderHasPlayed;
    }

    public ArrayList<Card> getHand() {
        return hand;
    }

    public ArrayList<Card> getDeck() {
        return deck;
    }

    public ArrayList<Card> getDeckCardByName(String name) {
        ArrayList<Card> out = new ArrayList<>();
        for (Card card : deck)
            if (card.getName().equals(name))
                out.add(card);
        return out;
    }

    public ArrayList<Card> getDeadCards() {
        return deadCards;
    }

    public ArrayList<Card> getCloseCombat() {
        return closeCombat;
    }

    public ArrayList<Card> getRanged() {
        return ranged;
    }

    public ArrayList<Card> getSiege() {
        return siege;
    }

    public Card getCloseHorn() {
        return closeHorn;
    }

    public void setCloseHorn(Card closeHorn) {
        this.closeHorn = closeHorn;
    }

    public Card getRangedHorn() {
        return rangedHorn;
    }

    public void setRangedHorn(Card rangedHorn) {
        this.rangedHorn = rangedHorn;
    }

    public Card getSiegeHorn() {
        return siegeHorn;
    }

    public void setSiegeHorn(Card siegeHorn) {
        this.siegeHorn = siegeHorn;
    }

    public boolean leaderCanPlay() {
        return leaderCanPlay;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public void setEnemy(Player enemy) {
        this.enemy = enemy;
    }

    public void setLeader(String leader) {
        this.leader = leader;
        UserController.setField(username, "leader", leader);
    }

    public void setFaction(String faction) {
        this.faction = faction;
        UserController.setField(username, "faction", faction);
    }

    public void setHasPassedRound(boolean hasPassedRound) {
        this.hasPassedRound = hasPassedRound;
    }

    public void setLeaderHasPlayed(boolean leaderHasPlayed) {
        this.leaderHasPlayed = leaderHasPlayed;
    }

    public void setHand(ArrayList<Card> hand) {
        this.hand = hand;
    }

    public void setDeck(ArrayList<Card> cards) {
        deck = cards;
    }

    public void declareCardPlace(int index, Card card) {
        switch (index) {
            case 0:
                closeCombat.add(card);
                break;
            case 1:
                ranged.add(card);
                break;
            case 2:
                siege.add(card);
                break;
            case 3:
                closeHorn = card;
                break;
            case 4:
                rangedHorn = card;
                break;
            case 5:
                siegeHorn = card;
        }
    }

    public void setLeaderCanPlay(boolean leaderCanPlay) {
        this.leaderCanPlay = leaderCanPlay;
    }

    public void setLife(int life) {
        this.life = life;
    }

    public int getLife() {
        return life;
    }

    public static Player getPlayerByName(String name) {
        for (Player player : allPlayers)
            if (player.getUsername().equals(name))
                return player;
        return null;
    }

    public int getRoundScore(int roundNumber) {
        return scores[roundNumber];
    }

    public void setRoundScore(int roundNumber, int score) {
        scores[roundNumber - 1] = score;
    }

    public void reset() {
        ranged = new ArrayList<>();
        siege = new ArrayList<>();
        closeCombat = new ArrayList<>();
        closeHorn = null;
        siegeHorn = null;
        rangedHorn = null;
        deck = new ArrayList<>();
        hand = new ArrayList<>();
        hasPassedRound = false;
        leaderHasPlayed = false;
        leaderCanPlay = true;
        deadCards = new ArrayList<>();
        life = 2;
        scores = new int[3];
    }
}