package Casino.app.model.blackjack;
import android.content.Context;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

import Casino.app.R;
import Casino.app.controller.Blackjack;

public class Hand{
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
     *
     * @param context
     * @param showAll
     * @param layout
     * finds the image ID and calls addImg to add image to respective layouts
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
     *
     * @param layout
     * @param imageView
     * @param width
     * @param height
     * takes params of image and adds to layout
     */
    private void addImg (LinearLayout layout, ImageView imageView, int width, int height) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width,height);
        params.setMargins(0,5,0,5);
        imageView.setLayoutParams(params);
        layout.addView(imageView);
    }

    public boolean isBust() {
        return getValue() > 21;
    }

    public void clear() {
        cards.clear();
    }
}