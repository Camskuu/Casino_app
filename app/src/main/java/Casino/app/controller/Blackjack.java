package Casino.app.controller;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import Casino.app.R;
import Casino.app.model.blackjack.Deck;
import Casino.app.model.blackjack.Hand;
import android.view.View;
import android.widget.*;

public class Blackjack extends AppCompatActivity {
    private Deck deck;
    private Hand playerHand;
    private Hand dealerHand;
    private LinearLayout imgPlayerHand, imgDealerHand;
    private ImageView chipsImage;
    private TextView playerText, dealerText, statusText, chipsNum, betAmountView;
    private Button hitButton, standButton, newGameButton, homeButton;
    private Button increaseBet, decreaseBet, maxBet, setBetButton;
    private int betAmount = 0;
    private int currBet = 0;
    private boolean setBet = false;
    private boolean gameOver = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blackjack);
        playerText = findViewById(R.id.playerText);
        dealerText = findViewById(R.id.dealerText);
        imgPlayerHand = findViewById(R.id.playerHand);
        imgDealerHand = findViewById(R.id.dealerHand);
        chipsImage = findViewById(R.id.chipsImage);
        statusText = findViewById(R.id.status);
        betAmountView = findViewById(R.id.betAmount);
        hitButton = findViewById(R.id.hitButton);
        standButton = findViewById(R.id.standButton);
        newGameButton = findViewById(R.id.newGameButton);
        homeButton = findViewById(R.id.homeButton);
        increaseBet = findViewById(R.id.increaseBet);
        decreaseBet = findViewById(R.id.decreaseBet);
        chipsNum = findViewById(R.id.chipsAmount);
        maxBet = findViewById(R.id.maxBet);
        setBetButton = findViewById(R.id.setBetButton);
        hitButton.setOnClickListener(v -> hit(imgPlayerHand, imgDealerHand));
        standButton.setOnClickListener(v -> stand(imgPlayerHand, imgDealerHand));
        increaseBet.setOnClickListener(v -> addBet());
        decreaseBet.setOnClickListener(v -> minusBet());
        maxBet.setOnClickListener(v -> betAll());
        setBetButton.setOnClickListener(v -> setBet());
        chipsNum.setText("Number of chips: "+ Statistics.chips);
        PageMovement.pageMoving(this, R.id.homeButton, MainActivity.class);
        hitButton.setVisibility(View.GONE);
        standButton.setVisibility(View.GONE);
        //newGameButton.setOnClickListener(v -> startGame());
        newGameButton.setOnClickListener(v -> {
            imgPlayerHand.removeAllViews();
            imgDealerHand.removeAllViews();
            hitButton.setVisibility(View.GONE);
            standButton.setVisibility(View.GONE);
            chipsImage.setVisibility(View.VISIBLE);
            playerText.setText(" ");
            dealerText.setText(" ");
            setBet = false;
            betAmount = 0;
            betAmountView.setText("Current Bet: " + betAmount);
            statusText.setText("Place your bet.");
        });
        startGame();

    }
    private void addBet(){
        if (setBet) return;
        if (betAmount < Statistics.chips) {
            betAmount += 10;
            betAmountView.setText("Current Bet: " + betAmount);
        }
    }
    private void minusBet(){
        if (setBet) return;
        if (betAmount > 10) {
            betAmount -= 10;
            betAmountView.setText("Current Bet: " + betAmount);
        }
    }
    private void betAll(){
        if (setBet) return;
        if (Statistics.chips <= 0) {
            betAmount = 0;
        }else{
            betAmount = Statistics.chips;
            betAmountView.setText("Current Bet: " + betAmount);
        }
    }
    private void setBet() {
        if (setBet) return;
        if (betAmount > 0 && betAmount <= Statistics.chips) {
            setBet = true;
            currBet = betAmount;
            Statistics.chips -= betAmount;
            chipsNum.setText("Number of chips: " + Statistics.chips);
            chipsImage.setVisibility(View.GONE);
            hitButton.setVisibility(View.VISIBLE);
            standButton.setVisibility(View.VISIBLE);
            startGame();
        } else {
            statusText.setText("Invalid bet amount.");
        }
    }
    private void startGame() {
        if (!setBet) {
            statusText.setText("Please place and set your bet.");
            return;
        }
        gameOver = false;
        deck = new Deck();
        playerHand = new Hand();
        dealerHand = new Hand();
        playerHand.addCard(deck.drawCard());
        dealerHand.addCard(deck.drawCard());
        playerHand.addCard(deck.drawCard());
        dealerHand.addCard(deck.drawCard());

        updateUI(false, imgPlayerHand, imgDealerHand);
        updateTxt(false);
        statusText.setText("Your move!");
    }
    private void hit(LinearLayout imgPlayerHand, LinearLayout imgDealerHand) {
        if (gameOver) return;
        if(!setBet) return;
        playerHand.addCard(deck.drawCard());
        updateUI(false, imgPlayerHand, imgDealerHand);
        updateTxt(false);
        if (playerHand.isBust()) {
            statusText.setText("You busted! Dealer wins.");
            Statistics.addBlackjackGamePlayed();
            Statistics.addBlackjackChipsLoss(currBet);
            gameOver = true;
        }
    }
    private void stand(LinearLayout imgPlayerHand, LinearLayout imgDealerHand) {
        if (gameOver) return;
        if (!setBet) return;


        while (dealerHand.getValue() < 17) {
            dealerHand.addCard(deck.drawCard());
        }
        updateUI(true, imgPlayerHand, imgDealerHand);
        int playerValue = playerHand.getValue();
        int dealerValue = dealerHand.getValue();
        Statistics.addBlackjackGamePlayed();
        updateTxt(true);

        if (dealerHand.isBust() || playerValue > dealerValue) {
            statusText.setText("You win!");
            Statistics.addBlackjackWin();
            Statistics.chips += currBet * 2;
            Statistics.addBlackjackChipsWon(currBet * 2);
            chipsNum.setText("Number of chips: " + Statistics.chips);
        } else if (dealerValue > playerValue) {
            statusText.setText("Dealer wins!");
            Statistics.addBlackjackChipsLoss(currBet);

        } else {
            statusText.setText("It's a tie!");
            Statistics.chips += currBet;
        }
        gameOver = true;
    }
    private void updateTxt(boolean showDealerFull) {
        int playerValue = playerHand.getValue();
        int dealerValue = showDealerFull ? dealerHand.getValue() : dealerHand.getVisibleValue();

        playerText.setText("Player's Score = " + playerValue);
        if (showDealerFull) {
            dealerText.setText("Dealer's Score = " + dealerValue);
        } else {
            dealerText.setText("Dealer's Score = ? + " + dealerValue);
        }
    }

    /**
     *
     * @param showDealerFull
     * @param imgPlayerHand
     * @param imgDealerHand
     * this function calls the function that shows the card images onto the screen
     */
    private void updateUI(boolean showDealerFull, LinearLayout imgPlayerHand, LinearLayout imgDealerHand) {
        playerHand.displayHand(this, true, imgPlayerHand);
        dealerHand.displayHand(this, showDealerFull, imgDealerHand);

    }
}
