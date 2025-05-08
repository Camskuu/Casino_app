package Casino.app.model.blackjack;

import android.content.Context;
import android.widget.ImageView;
import android.widget.LinearLayout;
import java.util.ArrayList;
import java.util.List;
import Casino.app.R;

/**
 * Represents a player's or dealer's hand in Blackjack.
 * Handles logic for scoring, bust detection, and card display.
 *
 * @author Cameron Bergeron
 */
public class Hand{
    private List<Card> cards;

    /**
     * Constructs an empty hand.
     */
    public Hand() {
        cards = new ArrayList<>();
    }

    /**
     * @param card The Card to be added.
     */
    public void addCard(Card card) {
        cards.add(card);
    }

    /**
     * Calculates the total value of the hand, accounting for Aces as 1 or 11.
     *
     * @return The total Blackjack value of the hand.
     */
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

    /**
     * Calculates the visible value of the hand,
     * hiding the first card (used for the dealer's hidden card).
     *
     * @return The visible Blackjack value of the hand.
     */
    public int getVisibleValue() {
        int value = 0;
        int aceCount = 0;

        for (int i = 1; i < cards.size(); i++) {
            int cardValue = cards.get(i).getValue();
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

    /**
     * Displays the cards in the hand using ImageViews inside a LinearLayout.
     *
     * @param context The application context.
     * @param showAll If false, the first card is shown face-down.
     * @param layout  The layout where cards are to be displayed.
     */
    public void displayHand(Context context, boolean showAll, LinearLayout layout) {
        layout.removeAllViews();  //clear previous cards
        for (int i = 0; i < cards.size(); i++) {
            ImageView imageView = new ImageView(context);
            String newCard = cards.get(i).toString();
            int imgID = context.getResources().getIdentifier(newCard, "drawable", context.getPackageName());
            if (!showAll && i == 0) {
                imageView.setImageResource(R.drawable.card_back);
            } else {
                imageView.setImageResource(imgID);
            }
            //change the two numbers to change card size
            addImg(layout, imageView, 200, 600);
        }
    }

    /**
     * Adds an ImageView (card image) to the given layout with specific size.
     *
     * @param layout     The layout to add the image to.
     * @param imageView  The image view representing a card.
     * @param width      The width of the card image.
     * @param height     The height of the card image.
     */
    private void addImg (LinearLayout layout, ImageView imageView, int width, int height) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width,height);
        params.setMargins(0,5,0,5);
        imageView.setLayoutParams(params);
        layout.addView(imageView);
    }

    /**
     * Checks whether the hand has busted (value over 21).
     *
     * @return True if the hand is a bust, false otherwise.
     */
    public boolean isBust() {
        return getValue() > 21;
    }


    /**
     * Clears the hand, removing all cards.
     */
    public void clear() {
        cards.clear();
    }
}