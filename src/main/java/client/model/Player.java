package client.model;

import server.controller.UserController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class Player {
    private final String username;
    private Player enemy;
    private String leader;
    private String faction;
    private boolean hasPassedRound = false;
    private boolean leaderHasPlayed = false;
    private boolean leaderCanPlay = true;
    private ArrayList<Card> hand;
    private ArrayList<Card> deck;
    private final ArrayList<Card> deadCards;
    private final ArrayList<Card> closeCombat = new ArrayList<>(),
            ranged = new ArrayList<>(), siege = new ArrayList<>();
    private int life = 2;
    private final int[] scores = new int[3]; // round scores

    public Player(String username, String faction, String leader,
                  HashMap<Integer, String> deck, HashMap<Integer, String> hand) {
        this.username = username;
        this.leader = leader;
        if (leader.equals("Daisy of the Valley"))
            leaderHasPlayed = true;
        this.faction = faction;
        this.deck = getArrayCard(deck);
        this.hand = getArrayCard(hand);
        deadCards = new ArrayList<>();
        Arrays.fill(scores, 0);
    }

    private ArrayList<Card> getArrayCard(HashMap<Integer, String> hashCard) {
        ArrayList<Card> cards = new ArrayList<>();
        for (Map.Entry<Integer, String> entry : hashCard.entrySet())
            cards.add(new Card(entry.getValue(), entry.getKey()));
        return cards;
    }

    public String getUsername() {
        return username;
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

    public boolean leaderCanPlay() {
        return leaderCanPlay;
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

    public void setLeaderCanPlay(boolean leaderCanPlay) {
        this.leaderCanPlay = leaderCanPlay;
    }

    public void setLife(int life) {
        this.life = life;
    }

    public int getLife() {
        return life;
    }

    public int getRoundScore(int roundNumber) {
        return scores[roundNumber];
    }

    public void setRoundScore(int roundNumber, int score) {
        scores[roundNumber - 1] = score;
    }
}