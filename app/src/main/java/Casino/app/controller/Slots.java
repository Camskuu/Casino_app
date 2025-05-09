package Casino.app.controller;

import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Random;

import Casino.app.R;
import Casino.app.model.Stats.StatisticsModel;
import Casino.app.model.slots.Wheel;
/**
 * Casino activity for the Casino app.
 * Handles the UI and gameplay logic for the casino game.
 *
 * @author Ryan Vick
 */
public class Slots extends AppCompatActivity {
    private TextView winStatus, chipsNum, betAmountView;
    private ImageView img1, img2, img3;
    private Wheel wheel1, wheel2, wheel3;
    private Button spinner, increaseBet, decreaseBet, maxBet;
    private boolean isStarted;
    private static int wins = 0, losses = 0, chipsLost = 0, chipsWon = 0, totalSpins = 0, jackpots = 0;
    private int betAmount = 10;
    private int winnings, currBet;
    public static final Random RANDOM = new Random();

    /**
     * generates a random long between two bounds
     *
     * @param lower lower bound
     * @param upper upper bound
     * @return randomly generated long within the bounds
     */
    public static long randomLong(long lower, long upper){
        return lower + (long) (RANDOM.nextDouble() * (upper-lower));
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_slots);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        PageMovement.pageMoving(this, R.id.moveToStart, MainActivity.class); //button to move pages

        img1 = findViewById(R.id.img1); //Wheel assignments
        img2 = findViewById(R.id.img2);
        img3 = findViewById(R.id.img3);

        winStatus = findViewById(R.id.winStatus);   //TextView assignments
        chipsNum = findViewById(R.id.chipsAmount);
        betAmountView = findViewById(R.id.betAmount);

        spinner = findViewById(R.id.spinButton);    //Button assignments
        increaseBet = findViewById(R.id.increaseBet);
        decreaseBet = findViewById(R.id.decreaseBet);
        maxBet = findViewById(R.id.maxBet);

        chipsNum.setText("Number of chips: "+ StatisticsModel.chips);

        increaseBet.setOnClickListener(v -> {       //increases the bet by 10
            if (betAmount < StatisticsModel.chips) {
                betAmount += 10;
                betAmountView.setText("" + betAmount);
            }
        });

        decreaseBet.setOnClickListener(v -> {       //decreases the bet by 10
            if (betAmount > 10) {
                betAmount -= 10;
                betAmountView.setText("" + betAmount);
            }
        });

        maxBet.setOnClickListener(v -> {            //sets bet equal to num chips
            betAmount = StatisticsModel.chips;
            betAmountView.setText("" + betAmount);
        });

        spinner.setOnClickListener(v -> {       //spin button on click
            if (!isStarted) {
                if (StatisticsModel.chips < betAmount) {
                    winStatus.setText("Not enough chips to bet!");  //check for sufficient chips
                    return;
                }

                winnings = 0;
                currBet = betAmount;        //save current bet amount
                StatisticsModel.chips -= betAmount;      //update and display new chip amount
                chipsNum.setText("Number of chips: " + StatisticsModel.chips);

                //start spinning the wheels
                wheel1 = new Wheel(img -> runOnUiThread(() -> img1.setImageResource(img)), 125, randomLong(0, 200));
                wheel1.start();

                wheel2 = new Wheel(img -> runOnUiThread(() -> img2.setImageResource(img)), 125, randomLong(0, 200));
                wheel2.start();

                wheel3 = new Wheel(img -> runOnUiThread(() -> img3.setImageResource(img)), 125, randomLong(0, 200));
                wheel3.start();

                spinner.setText("Spinning");
                winStatus.setText("");
                isStarted = true;
                //stop wheels after delay
                new Handler().postDelayed(() -> {

                    wheel1.stopWheel();
                    new Handler().postDelayed(() -> wheel2.stopWheel(), 500);   //stagger the wheels stopping
                    new Handler().postDelayed(() -> wheel3.stopWheel(), 1000);

                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() { //check win statuses
                            if (wheel1.isStopped && wheel2.isStopped && wheel3.isStopped) {

                                if (wheel1.finalImageIndex == wheel2.finalImageIndex && wheel2.finalImageIndex == wheel3.finalImageIndex) {
                                    winnings = currBet * 5;     //all 3 img match
                                    winStatus.setText("You won " + winnings + " chips!");
                                    wins++;
                                    totalSpins++;
                                    chipsWon += winnings;
                                    jackpots++;
                                } else if (wheel1.finalImageIndex == wheel2.finalImageIndex || wheel2.finalImageIndex == wheel3.finalImageIndex || wheel1.finalImageIndex == wheel3.finalImageIndex) {
                                    winnings = currBet * 2;     // 2 img match
                                    winStatus.setText("You won " + winnings + " chips!");
                                    wins++;
                                    totalSpins++;
                                    chipsWon += winnings;
                                } else {
                                    winStatus.setText("You lose");      // no img match
                                    losses++;
                                    totalSpins++;
                                    chipsLost += currBet;
                                }
                                StatisticsModel.chips+=winnings;         //update num chips with winnings and display
                                chipsNum.setText("Number of chips: " + StatisticsModel.chips);
                                spinner.setText("Spin");
                                isStarted = false;
                            } else {
                                new Handler().postDelayed(this, 50);        //if wheels are still spinning, wait and check again 50ms later
                            }
                        }
                    }, 50);
                }, 2000);
            }
        });
    }

    /**
     * @return the number of wins
     */
    public static int getWins(){
        return wins;
    }

    /**
     * sets the number of wins. initialized to 0 on start
     * @param wins the number of wins to set
     */
    public static void setWins(int wins) {Slots.wins = wins;}

    /**
     * @return the number of losses
     */
    public static int getLosses(){
        return losses;
    }

    /**
     * sets the number of losses. initialized to 0 on start
     * @param losses the number of losses to set
     */
    public static void setLosses(int losses){Slots.losses = losses;}

    /**
     * @return the number of chips won
     */
    public static int getChipsWon(){
        return chipsWon;
    }

    /**
     * sets the number of chipsWon. initialized to 0 on start
     * @param chipsWon the number of chipsWon to set
     */
    public static void setChipsWon(int chipsWon){Slots.chipsWon = chipsWon;}

    /**
     * @return the number of chips lost
     */
    public static int getChipsLost(){
        return chipsLost;
    }

    /**
     * sets the number of chipsLost. initialized to 0 on start
     * @param chipsLost the number of chipsLost to set
     */
    public static void setChipsLost(int chipsLost){Slots.chipsLost = chipsLost;}

    /**
     * @return the number of total spins
     */
    public static int getTotalSpins(){
        return totalSpins;
    }

    /**
     * sets the number of totalSpins. initialized to 0 on start
     * @param totalSpins the number of totalSpins to set
     */
    public static void setTotalSpins(int totalSpins) {Slots.totalSpins = totalSpins;}

    /**
     * @return the number of jackpots
     */
    public static int getJackpots(){
        return jackpots;
    }

    /**
     * sets the number of jackpots. initialized to 0 on start
     * @param jackpots the number of jackpots to set
     */
    public static void setJackpots(int jackpots){Slots.jackpots = jackpots;}
}