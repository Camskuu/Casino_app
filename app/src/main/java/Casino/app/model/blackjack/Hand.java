package Casino.app.model.blackjack;
import java.util.ArrayList;
import java.util.List;

public class Hand {
    private List<Card> cards;

    public Hand() {
        cards = new ArrayList<>();
    }

    public void addCard(Card card) {
        cards.add(card);
    }

    public int getValue() {
        int value = 0;
        int aceCount = 0;

        for (Card card : cards) {
            int cardValue = card.getValue();
            if (cardValue > 10) {
                cardValue = 10; // Face cards
            } else if (cardValue == 1) {
                aceCount++;
                cardValue = 11;
            }
            value += cardValue;
        }

        while (value > 21 && aceCount > 0) {
            value -= 10;
            aceCount--;
        }

        return value;
    }

    public String displayHand(boolean showAll) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            if (!showAll && i == 0) {
                result.append("[Hidden Card]\n");
            } else {
                result.append(cards.get(i).toString()).append("\n");
            }
        }
        return result.toString();
    }

    public boolean isBust() {
        return getValue() > 21;
    }

    public void clear() {
        cards.clear();
    }
}