package Casino.app.controller;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import Casino.app.R;
import Casino.app.model.Stats.StatisticsModel;
import Casino.app.model.blackjack.Deck;
import Casino.app.model.blackjack.Hand;
import android.view.View;
import android.widget.*;
/**
 * Blackjack activity for the Casino app.
 * Handles the UI and gameplay logic for a basic Blackjack game.
 *
 * @author Cameron Bergeron
 */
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

    /**
     * Initializes the Blackjack activity and sets up event listeners
     * for UI components including betting and gameplay actions.
     *
     * @param savedInstanceState Previously saved state of the activity.
     */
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
        chipsNum.setText("Number of chips: "+ StatisticsModel.chips);
        PageMovement.pageMoving(this, R.id.homeButton, MainActivity.class);
        hitButton.setVisibility(View.GONE);
        standButton.setVisibility(View.GONE);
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

    /**
     * Increases the bet amount by 10 chips, if betting is still open.
     */
    private void addBet(){
        if (setBet) return;
        if (betAmount < StatisticsModel.chips) {
            betAmount += 10;
            betAmountView.setText("Current Bet: " + betAmount);
        }
    }

    /**
     * Decreases the bet amount by 10 chips, as long as it remains above the minimum.
     */
    private void minusBet(){
        if (setBet) return;
        if (betAmount > 10) {
            betAmount -= 10;
            betAmountView.setText("Current Bet: " + betAmount);
        }
    }

    /**
     * Sets the current bet to the maximum number of available chips.
     */
    private void betAll(){
        if (setBet) return;
        if (StatisticsModel.chips <= 0) {
            betAmount = 0;
        }else{
            betAmount = StatisticsModel.chips;
            betAmountView.setText("Current Bet: " + betAmount);
        }
    }

    /**
     * Locks in the bet amount and starts the game if the amount is valid.
     * Updates chip count and reveals hit/stand options.
     */
    private void setBet() {
        if (setBet) return;
        if (betAmount > 0 && betAmount <= StatisticsModel.chips) {
            setBet = true;
            currBet = betAmount;
            StatisticsModel.chips -= betAmount;
            chipsNum.setText("Number of chips: " + StatisticsModel.chips);
            chipsImage.setVisibility(View.GONE);
            hitButton.setVisibility(View.VISIBLE);
            standButton.setVisibility(View.VISIBLE);
            startGame();
        } else {
            statusText.setText("Invalid bet amount.");
        }
    }

    /**
     * Starts or resets a round of Blackjack.
     * Deals two cards each to the player and dealer, and updates the UI.
     */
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

    /**
     * Handles the player's action to "Hit", adding a card to the hand.
     * Ends the game with a loss if the player busts.
     *
     * @param imgPlayerHand LinearLayout containing player's card images.
     * @param imgDealerHand LinearLayout containing dealer's card images.
     */
    private void hit(LinearLayout imgPlayerHand, LinearLayout imgDealerHand) {
        if (gameOver) return;
        if(!setBet) return;
        playerHand.addCard(deck.drawCard());
        updateUI(false, imgPlayerHand, imgDealerHand);
        updateTxt(false);
        if (playerHand.isBust()) {
            statusText.setText("You busted! Dealer wins.");
            StatisticsModel.addBlackjackGamePlayed();
            StatisticsModel.addBlackjackChipsLoss(currBet);
            gameOver = true;
        }
    }

    /**
     * Handles the player's action to "Stand", finalizing their turn.
     * The dealer draws until reaching 17 or higher, and the outcome is determined.
     *
     * @param imgPlayerHand LinearLayout containing player's card images.
     * @param imgDealerHand LinearLayout containing dealer's card images.
     */
    private void stand(LinearLayout imgPlayerHand, LinearLayout imgDealerHand) {
        if (gameOver) return;
        if (!setBet) return;


        while (dealerHand.getValue() < 17) {
            dealerHand.addCard(deck.drawCard());
        }
        updateUI(true, imgPlayerHand, imgDealerHand);
        int playerValue = playerHand.getValue();
        int dealerValue = dealerHand.getValue();
        StatisticsModel.addBlackjackGamePlayed();
        updateTxt(true);

        if (dealerHand.isBust() || playerValue > dealerValue) {
            statusText.setText("You win!");
            StatisticsModel.addBlackjackWin();
            StatisticsModel.chips += currBet * 2;
            StatisticsModel.addBlackjackChipsWon(currBet * 2);
            chipsNum.setText("Number of chips: " + StatisticsModel.chips);
        } else if (dealerValue > playerValue) {
            statusText.setText("Dealer wins!");
            StatisticsModel.addBlackjackChipsLoss(currBet);

        } else {
            statusText.setText("It's a tie!");
            StatisticsModel.chips += currBet;
        }
        gameOver = true;
    }

    /**
     * Updates the displayed text scores for both the player and dealer.
     * Dealer's full score is shown only if specified.
     *
     * @param showDealerFull Whether to show the dealer's full hand value.
     */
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
     * This function calls the function that shows the card images onto the screen
     *
     * @param showDealerFull Whether to show all dealer cards or keep one hidden.
     * @param imgPlayerHand LinearLayout for player's cards.
     * @param imgDealerHand LinearLayout for dealer's cards.
     */
    private void updateUI(boolean showDealerFull, LinearLayout imgPlayerHand, LinearLayout imgDealerHand) {
        playerHand.displayHand(this, true, imgPlayerHand);
        dealerHand.displayHand(this, showDealerFull, imgDealerHand);

    }
}
