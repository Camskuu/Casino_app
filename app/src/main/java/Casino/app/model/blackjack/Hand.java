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

    /*public void displayHand(boolean showAll, LinearLayout layout) {
        String newCard;
        ImageView imageView = new ImageView(Hand.this);
        int imgID;
        /*StringBuilder result = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            if (!showAll && i == 0) {
                result.append("[Hidden Card]\n");
            } else {
                result.append(cards.get(i).toString()).append("\n");
            }
        }
        return result.toString();

        for (int i = 0; i < cards.size(); i++) {
            newCard = cards.get(i).toString();
            imgID = getResources().getIdentifier(newCard, "drawable", getPackageName());
            if (!showAll && i == 0) {
                //result.append("[Hidden Card]\n");
                imageView.setImageResource(R.drawable.card_back);
                addImg(layout, imageView, 200, 200);
            } else {
                //result.append(cards.get(i).toString()).append("\n");
                imageView.setImageResource(imgID);
                addImg(layout, imageView, 200, 200);
            }
        }

    }*/
    public void displayHand(Context context, boolean showAll, LinearLayout layout) {
        layout.removeAllViews();  // Optional: clear previous cards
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
            addImg(layout, imageView, 150, 600);
        }
    }

    private void addImg (LinearLayout layout, ImageView imageView, int width, int height) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width,height);
        params.setMargins(0,10,0,10);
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