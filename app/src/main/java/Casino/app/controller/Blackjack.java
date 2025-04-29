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
    private TextView playerText, dealerText, statusText, chipsNum;
    private Button hitButton, standButton, newGameButton, homeButton;
    private Button increaseBet, decreaseBet, maxBet;
    private int betAmount = 10;
    private int winnings, currBet;

    private boolean gameOver = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_page1);
        playerText = findViewById(R.id.playerHand);
        dealerText = findViewById(R.id.dealerHand);
        statusText = findViewById(R.id.status);
        hitButton = findViewById(R.id.hitButton);
        standButton = findViewById(R.id.standButton);
        newGameButton = findViewById(R.id.newGameButton);
        homeButton = findViewById(R.id.homeButton);
        increaseBet = findViewById(R.id.increaseBet);
        decreaseBet = findViewById(R.id.decreaseBet);
        maxBet = findViewById(R.id.maxBet);
        newGameButton.setOnClickListener(v -> startGame());
        hitButton.setOnClickListener(v -> hit());
        standButton.setOnClickListener(v -> stand());
        increaseBet.setOnClickListener(v -> addBet());
        decreaseBet.setOnClickListener(v -> minusBet());
        maxBet.setOnClickListener(v -> betAll());
        chipsNum.setText("Number of chips: "+ Statistics.chips);

        PageMovement.pageMoving(this, R.id.homeButton, MainActivity.class);
        startGame();

    }


    private void addBet(){
        //todo
    }
    private void minusBet(){
        //todo
    }
    private void betAll(){
        //todo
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

        updateUI(false);
        statusText.setText("Your move!");
    }
    private void hit() {
        if (gameOver) return;

        playerHand.addCard(deck.drawCard());
        updateUI(false);

        if (playerHand.isBust()) {
            statusText.setText("You busted! Dealer wins.");
            Statistics.addBlackjackGamePlayed();
            gameOver = true;
        }
    }
    private void stand() {
        if (gameOver) return;

        while (dealerHand.getValue() < 17) {
            dealerHand.addCard(deck.drawCard());
        }
        updateUI(true);
        int playerValue = playerHand.getValue();
        int dealerValue = dealerHand.getValue();
        Statistics.addBlackjackGamePlayed();
        if (dealerHand.isBust() || playerValue > dealerValue) {
            statusText.setText("You win!");
            Statistics.addBlackjackWin();
            Statistics.addBlackjackChipsWon(50);
            Statistics.chips += 50;
        } else if (dealerValue > playerValue) {
            statusText.setText("Dealer wins!");
        } else {
            statusText.setText("It's a tie!");
        }
        gameOver = true;
    }
    private void updateUI(boolean showDealerFull) {
        playerText.setText("Player:\n " + playerHand.displayHand(true));
        dealerText.setText("Dealer:\n " + dealerHand.displayHand(showDealerFull));
    }
}
