package client.model;

import server.controller.UserController;

import java.util.ArrayList;

public class Card {
    private static final ArrayList<Card> allCards = new ArrayList<>();
    protected final String name;
    private final int power;
    protected int currentPower;
    private final String position;
    private final String ability;
    private final String faction;
    private final boolean isHero;
    private final boolean isUnit;
    private final int id;

    public Card(String name, int id) {
        this.id = id;
        this.name = name;
        ArrayList<String> fields = UserController.getCardFields(name);
        isUnit = fields.get(1).equals("Unit Card");
        position = fields.get(2);
        ability = fields.get(3);
        power = Integer.parseInt(fields.get(4));
        currentPower = power;
        faction = fields.get(5);
        isHero = fields.get(6).equals("true");
        allCards.add(this);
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

    public void executeAction() {
    }

    public static Card getCard(int id) {
        for (Card card : allCards)
            if (card.id == id)
                return card;
        System.out.println("Card not found");
        return null;
    }
}