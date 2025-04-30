package Casino.app.model.blackjack;

public class Card {
    public enum Suit {
        hearts, diamonds, clubs, spades
    }

    private Suit suit;
    private int value;

    public Card(Suit suit, int value) {
        this.suit = suit;
        this.value = value;
    }

    public Suit getSuit() {
        return suit;
    }

    public int getValue() {
        return value;
    }

    public String toString() {
        String[] values = {"a", "2", "3", "4", "5", "6", "7", "8", "9", "10", "j", "q", "k"};
        //return values[value - 1] + "" + suit.toString();
        return suit.toString() + "" + values[value - 1];
    }
}