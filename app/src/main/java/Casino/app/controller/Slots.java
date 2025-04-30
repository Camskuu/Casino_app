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
import Casino.app.model.slots.Wheel;
import Casino.app.controller.Statistics;

public class Slots extends AppCompatActivity {
    private TextView winStatus, chipsNum, betAmountView;
    private ImageView img1, img2, img3;
    private Wheel wheel1, wheel2, wheel3;
    private Button spinner, increaseBet, decreaseBet, maxBet;
    private boolean isStarted;
    private static int wins = 0;
    private static int losses = 0;
    private static int chipsLost = 0;
    private static int chipsWon = 0;
    private static int totalSpins = 0;
    private static int jackpots = 0;
    private int betAmount = 10;
    private int winnings, currBet;
    public static final Random RANDOM = new Random();
    public static long randomLong(long lower, long upper){
        return lower + (long) (RANDOM.nextDouble() * (upper-lower));
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_page2);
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

        chipsNum.setText("Number of chips: "+ Statistics.chips);

        increaseBet.setOnClickListener(v -> {       //increases the bet by 10
            if (betAmount < Statistics.chips) {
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
            betAmount = Statistics.chips;
            betAmountView.setText("" + betAmount);
        });

        spinner.setOnClickListener(v -> {       //spin button on click
            if (!isStarted) {
                if (Statistics.chips < betAmount) {
                    winStatus.setText("Not enough chips to bet!");  //check for sufficient chips
                    return;
                }

                winnings = 0;
                currBet = betAmount;        //save current bet amount
                Statistics.chips -= betAmount;      //update and display new chip amount
                chipsNum.setText("Number of chips: " + Statistics.chips);

                //start spinning the wheels
                wheel1 = new Wheel(img -> runOnUiThread(() -> img1.setImageResource(img)), 200, randomLong(0, 200));
                wheel1.start();

                wheel2 = new Wheel(img -> runOnUiThread(() -> img2.setImageResource(img)), 200, randomLong(0, 200));
                wheel2.start();

                wheel3 = new Wheel(img -> runOnUiThread(() -> img3.setImageResource(img)), 200, randomLong(0, 200));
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
                                Statistics.chips+=winnings;         //update num chips with winnings and display
                                chipsNum.setText("Number of chips: " + Statistics.chips);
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

    //@return returns number of wins
    public static int getWins(){
        return wins;
    }

    public static void setWins(int wins) {Slots.wins = wins;}

    //@return returns number of losses
    public static int getLosses(){
        return losses;
    }

    public static void setLosses(int losses){Slots.losses = losses;}

    //@return returns number of chips won
    public static int getChipsWon(){
        return chipsWon;
    }

    public static void setChipsWon(int chipsWon){Slots.chipsWon = chipsWon;}

    //@return returns number of chips lost
    public static int getChipsLost(){
        return chipsLost;
    }

    public static void setChipsLost(int chipsLost){Slots.chipsLost = chipsLost;}

    //@return returns number of total spins
    public static int getTotalSpins(){
        return totalSpins;
    }

    public static void setTotalSpins(int totalSpins) {Slots.totalSpins = totalSpins;}

    //returns number of jackpots
    public static int getJackpots(){
        return jackpots;
    }

    public static void setJackpots(int jackpots){Slots.jackpots = jackpots;}
}