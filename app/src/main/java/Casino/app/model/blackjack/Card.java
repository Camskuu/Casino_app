package Casino.app.model.blackjack;

/**
 * Represents a single playing card in a standard 52-card deck used for Blackjack.
 *
 * @author High-Stakes Studios
 */
public class Card {

    /**
     * Enumeration for the four suits in a standard deck of cards.
     */
    public enum Suit {
        hearts, diamonds, clubs, spades
    }

    private Suit suit;
    private int value;

    /**
     * Constructs a new Card with the given suit and value.
     *
     * @param suit  The suit of the card (hearts, diamonds, clubs, spades).
     * @param value The value of the card (1 for Ace, 11 for Jack, etc.).
     */
    public Card(Suit suit, int value) {
        this.suit = suit;
        this.value = value;
    }

    /**
     * @return The card's suit.
     */
    public Suit getSuit() {
        return suit;
    }

    /**
     * @return The card's value.
     */
    public int getValue() {
        return value;
    }

    /**
     * Returns a string representation of the card,
     * combining its suit and value (e.g., "heartsA", "spades10").
     *
     * @return The string representation of the card.
     */
    public String toString() {
        String[] values = {"a", "2", "3", "4", "5", "6", "7", "8", "9", "10", "j", "q", "k"};
        return suit.toString() + "" + values[value - 1];
    }
}