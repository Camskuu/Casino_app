package Casino.app.model.blackjack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a standard 52-card deck used in Blackjack.
 * Provides methods to shuffle and draw cards.
 *
 * @author Cameron Bergeron
 */
public class Deck {
    private List<Card> cards;
    private int currentIndex;

    /**
     * Constructs a new shuffled deck of 52 cards.
     */
    public Deck() {
        cards = new ArrayList<>();
        for (Card.Suit suit : Card.Suit.values()) {
            for (int value = 1; value <= 13; value++) {
                cards.add(new Card(suit, value));
            }
        }
        shuffle();
    }

    /**
     * Shuffles the deck and resets the draw position.
     */
    public void shuffle() {
        Collections.shuffle(cards);
        currentIndex = 0;
    }

    /**
     * Draws the next card from the deck.
     * Automatically reshuffles if all cards have been used.
     *
     * @return The next Card object from the deck.
     */
    public Card drawCard() {
        if (currentIndex >= cards.size()) {
            shuffle(); // Optionally reshuffle when deck is empty
        }
        return cards.get(currentIndex++);
    }
}