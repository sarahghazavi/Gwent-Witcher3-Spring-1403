package server.model.Cards;

import server.model.Player;

import java.util.ArrayList;

public class TightBond extends Card {
    public TightBond(String name, Player player) {
        super(name, player);
    }

    @Override
    public int setCurrentPower(ArrayList<Card> row, boolean horn, boolean isWeather) {
        super.setCurrentPower(row, horn, isWeather);
        int numberOfOccurrence = 1;
        for (Card card : row)
            if (!card.equals(this) && card.getAbility().equals("Tight Bond") &&
                    card.getPower() == this.getPower())
                numberOfOccurrence++;

        currentPower *= numberOfOccurrence;
        return currentPower;
    }
}