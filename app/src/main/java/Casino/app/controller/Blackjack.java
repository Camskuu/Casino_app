package Casino.app.controller;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import Casino.app.R;
import Casino.app.model.blackjack.Deck;
import Casino.app.model.blackjack.Hand;


import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.*;

public class Blackjack extends AppCompatActivity {

    private Deck deck;
    private Hand playerHand;
    private Hand dealerHand;
    private LinearLayout imgPlayerHand, imgDealerHand;
    private TextView playerText, dealerText, statusText, chipsNum, betAmountView;
    private Button hitButton, standButton, newGameButton, homeButton;
    private Button increaseBet, decreaseBet, maxBet;
    private int betAmount = 10;
    private int winnings = 0, currBet = 0;

    private boolean gameOver = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_page1);
        //playerText = findViewById(R.id.playerHand);
        //dealerText = findViewById(R.id.dealerHand);
        imgPlayerHand = findViewById(R.id.playerHand);
        imgDealerHand = findViewById(R.id.dealerHand);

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
        newGameButton.setOnClickListener(v -> startGame());
        hitButton.setOnClickListener(v -> hit(imgPlayerHand, imgDealerHand));
        standButton.setOnClickListener(v -> stand(imgPlayerHand, imgDealerHand));
        increaseBet.setOnClickListener(v -> addBet());
        decreaseBet.setOnClickListener(v -> minusBet());
        maxBet.setOnClickListener(v -> betAll());
        chipsNum.setText("Number of chips: "+ Statistics.chips);

        PageMovement.pageMoving(this, R.id.homeButton, MainActivity.class);
        startGame();

    }


    private void addBet(){
        if (betAmount < Statistics.chips) {
            betAmount += 10;
            betAmountView.setText("Current Bet: " + betAmount);
        }
    }
    private void minusBet(){
        if (betAmount > 10) {
            betAmount -= 10;
            betAmountView.setText("Current Bet: " + betAmount);
        }
    }
    private void betAll(){
        betAmount = Statistics.chips;
        betAmountView.setText("Current Bet: " + betAmount);
    }


    private void startGame() {
        deck = new Deck();
        playerHand = new Hand();
        dealerHand = new Hand();
        gameOver = false;
        playerHand.addCard(deck.drawCard());
        dealerHand.addCard(deck.drawCard());
        playerHand.addCard(deck.drawCard());
        dealerHand.addCard(deck.drawCard());

        currBet = betAmount;        //save current bet amount
        Statistics.chips -= betAmount;      //update and display new chip amount
        chipsNum.setText("Number of chips: " + Statistics.chips);

        updateUI(false, imgPlayerHand, imgDealerHand);
        statusText.setText("Your move!");
    }
    private void hit(LinearLayout imgPlayerHand, LinearLayout imgDealerHand) {
        if (gameOver) return;

        playerHand.addCard(deck.drawCard());
        updateUI(false, imgPlayerHand, imgDealerHand);

        if (playerHand.isBust()) {
            statusText.setText("You busted! Dealer wins.");
            Statistics.addBlackjackGamePlayed();
            gameOver = true;
        }
    }
    private void stand(LinearLayout imgPlayerHand, LinearLayout imgDealerHand) {
        if (gameOver) return;

        while (dealerHand.getValue() < 17) {
            dealerHand.addCard(deck.drawCard());
        }
        updateUI(true, imgPlayerHand, imgDealerHand);
        int playerValue = playerHand.getValue();
        int dealerValue = dealerHand.getValue();
        Statistics.addBlackjackGamePlayed();


        if (dealerHand.isBust() || playerValue > dealerValue) {
            statusText.setText("You win!");
            Statistics.addBlackjackWin();
            Statistics.chips += currBet * 2;
            Statistics.addBlackjackChipsWon(currBet * 2);
            chipsNum.setText("Number of chips: " + Statistics.chips);
        } else if (dealerValue > playerValue) {
            statusText.setText("Dealer wins!");
        } else {
            statusText.setText("It's a tie!");
        }
        gameOver = true;
    }
    private void updateUI(boolean showDealerFull, LinearLayout imgPlayerHand, LinearLayout imgDealerHand) {
        //playerText.setText("Player:\n " + playerHand.displayHand(true));
        //dealerText.setText("Dealer:\n " + dealerHand.displayHand(showDealerFull));
        playerHand.displayHand(this, true, imgPlayerHand);
        dealerHand.displayHand(this, showDealerFull, imgDealerHand);

    }
}
