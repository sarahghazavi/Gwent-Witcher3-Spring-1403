package server.model.Cards;

import server.controller.UserController;
import server.model.Game;
import server.controller.LeaderController;
import server.model.Player;

import java.util.ArrayList;

public class Card {
    private static final ArrayList<Card> allCards = new ArrayList<>();
    private static int cardID = 0;
    protected Game game;
    protected Player player;
    protected final String name;
    protected final int power;
    protected int currentPower;
    private final String position;
    private final String ability;
    private final String faction;
    private final boolean isHero;
    private final boolean isUnit;
    private final int id;
    protected int dropIndex;

    protected Card(String name, Player player) {
        this.id = cardID++;
        this.name = name;
        this.player = player;
        ArrayList<String> fields = UserController.getCardFields(name);
        isUnit = fields.get(1).equals("Unit Card");
        position = fields.get(2);
        ability = fields.get(3);
        power = Integer.parseInt(fields.get(4));
        currentPower = power;
        faction = fields.get(5);
        isHero = fields.get(6).equals("true");
        allCards.add(this);

        switch (position) {
            case "Close Combat Unit":
                dropIndex = 0;
                break;
            case "Ranged Unit":
                dropIndex = 1;
                break;
            case "Siege Unit":
                dropIndex = 2;
                break;
            case "Weather":
                dropIndex = 6;
                break;
            default:
                dropIndex = -1;
                break;
        }
    }

    public static Card getCard(String cardName, Player player) {
        if (!UserController.isUnitCard(cardName))
            return new Special(cardName, player);
        try {
            return (Card) Class.forName("server.model.Cards." + findAbility(cardName)).
                    getConstructor(String.class, Player.class).newInstance(cardName, player);
        } catch (Exception e) {
            return new Card(cardName, player);
        }
    }

    private static String findAbility(String cardName) {
        ArrayList<String> fields = UserController.getCardFields(cardName);
        return fields.get(3).replaceAll("[ ']", "");
    }

    public String getName() {
        return name;
    }

    public int getPower() {
        return power;
    }

    public int getCurrentPower() {
        return currentPower;
    }

    public String getPosition() {
        return position;
    }

    public String getAbility() {
        return ability;
    }

    public String getFaction() {
        return faction;
    }

    public boolean isHero() {
        return isHero;
    }

    public boolean isUnit() {
        return isUnit;
    }

    public int getId() {
        return id;
    }

    public void setDropIndex(int index) {
        dropIndex = index;
    }

    public int getDropIndex() {
        return dropIndex;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public int setCurrentPower(ArrayList<Card> row, boolean horn, boolean isWeather) {
        if (isHero)
            return power;

        // weather effect
        if (isWeather && ((game.getCurrentPlayer().getLeader().equals("King Bran") &&
                game.getCurrentPlayer().leaderHasPlayed() && game.getCurrentPlayer().leaderCanPlay())
                || (game.getCurrentPlayer().getEnemy().getLeader().equals("King Bran") &&
                game.getCurrentPlayer().getEnemy().leaderHasPlayed() && game.getCurrentPlayer().getEnemy().leaderCanPlay())))
            currentPower = getPower() / 2;
        else if (isWeather)
            currentPower = getPower() > 0 ? 1 : 0;
        else
            currentPower = getPower();

        // moral boost effect
        for (Card card : row)
            if (!card.equals(this) && card.getAbility().equals("Moral Boost"))
                currentPower++;

        // commander's horn effect
        boolean isDoubled = horn;
        for (Card card : row)
            if (!card.equals(this) && card.getAbility().equals("Commander's Horn")) {
                isDoubled = true;
                break;
            }

        isDoubled = isDoubled || LeaderController.isDoubledByLeader(game, dropIndex);
        currentPower = isDoubled ? currentPower * 2 : currentPower;
        return currentPower;
    }

    public void executeAction() {
    }

    public static Card getCardByID(int id) {
        for (Card card : allCards)
            if (card.getId() == id)
                return card;
        System.out.println("card wasn't found");
        return null;
    }
}