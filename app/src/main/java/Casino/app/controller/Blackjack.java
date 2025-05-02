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
    private Button increaseBet, decreaseBet, maxBet, setBetButton;
    private int betAmount = 0;
    private int currBet = 0;
    private boolean setBet = false;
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
        setBetButton = findViewById(R.id.setBetButton);

        hitButton.setOnClickListener(v -> hit(imgPlayerHand, imgDealerHand));
        standButton.setOnClickListener(v -> stand(imgPlayerHand, imgDealerHand));
        increaseBet.setOnClickListener(v -> addBet());
        decreaseBet.setOnClickListener(v -> minusBet());
        maxBet.setOnClickListener(v -> betAll());
        setBetButton.setOnClickListener(v -> setBet());
        chipsNum.setText("Number of chips: "+ Statistics.chips);
        PageMovement.pageMoving(this, R.id.homeButton, MainActivity.class);
        //newGameButton.setOnClickListener(v -> startGame());
        newGameButton.setOnClickListener(v -> {
            imgPlayerHand.removeAllViews();
            imgDealerHand.removeAllViews();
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

       // while(setBet) {
            //currBet = betAmount;        //save current bet amount
            //Statistics.chips -= betAmount;      //update and display new chip amount
            //chipsNum.setText("Number of chips: " + Statistics.chips);
            updateUI(false, imgPlayerHand, imgDealerHand);
            statusText.setText("Your move!");
            //updateTxt();

        //}
    }
    private void hit(LinearLayout imgPlayerHand, LinearLayout imgDealerHand) {
        if (gameOver) return;
        if(!setBet) return;

//        if (Statistics.chips < betAmount) {
//            statusText.setText("Not enough chips to bet!");  //check for sufficient chips
//            return;
//        }
        playerHand.addCard(deck.drawCard());
        updateUI(false, imgPlayerHand, imgDealerHand);

        if (playerHand.isBust()) {
            statusText.setText("You busted! Dealer wins.");
            Statistics.addBlackjackGamePlayed();
            Statistics.addBlackjackChipsLoss(currBet);
            //Statistics.chips -= betAmount;
            gameOver = true;
        }
    }
    private void stand(LinearLayout imgPlayerHand, LinearLayout imgDealerHand) {
        if (gameOver) return;
        if (!setBet) return;

//        if (Statistics.chips < betAmount) {
//            statusText.setText("Not enough chips to bet!");  //check for sufficient chips
//            return;
//        }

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
            Statistics.addBlackjackChipsLoss(currBet);
            //Statistics.chips -= betAmount;
        } else {
            statusText.setText("It's a tie!");
        }
        gameOver = true;
    }
    private void updateTxt(){
        int playerValue = playerHand.getValue();
        int dealerValue = dealerHand.getValue();
        playerText.setText("Player's Score = " + playerValue);
        dealerText.setText("Dealer's Score = " + dealerValue);

    }
    private void updateUI(boolean showDealerFull, LinearLayout imgPlayerHand, LinearLayout imgDealerHand) {
        //playerText.setText("Player:\n " + playerHand.displayHand(true));
        //dealerText.setText("Dealer:\n " + dealerHand.displayHand(showDealerFull));
        playerHand.displayHand(this, true, imgPlayerHand);
        dealerHand.displayHand(this, showDealerFull, imgDealerHand);

    }
}
