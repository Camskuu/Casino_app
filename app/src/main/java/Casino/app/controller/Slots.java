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

public class Slots extends AppCompatActivity {
    private TextView winStatus;
    private ImageView img1, img2, img3;
    private Wheel wheel1, wheel2, wheel3;
    private Button spinner;
    private boolean isStarted;
    private int wins = 0;
    private int losses = 0;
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

        PageMovement.pageMoving(this, R.id.moveToStart, MainActivity.class);

        img1 = findViewById(R.id.img1);
        img2 = findViewById(R.id.img2);
        img3 = findViewById(R.id.img3);
        spinner = findViewById(R.id.spinButton);
        winStatus = findViewById(R.id.winStatus);

        spinner.setOnClickListener(v -> {
            if (!isStarted) {
                // Start the wheels
                wheel1 = new Wheel(img -> runOnUiThread(() -> img1.setImageResource(img)), 200, randomLong(0, 200));
                wheel1.start();

                wheel2 = new Wheel(img -> runOnUiThread(() -> img2.setImageResource(img)), 200, randomLong(0, 200));
                wheel2.start();

                wheel3 = new Wheel(img -> runOnUiThread(() -> img3.setImageResource(img)), 200, randomLong(0, 200));
                wheel3.start();

                spinner.setText("Spinning");
                winStatus.setText("");
                isStarted = true;

                new Handler().postDelayed(() -> {

                    wheel1.stopWheel();
                    new Handler().postDelayed(() -> wheel2.stopWheel(), 500);
                    new Handler().postDelayed(() -> wheel3.stopWheel(), 1000);


                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (wheel1.isStopped && wheel2.isStopped && wheel3.isStopped) {
                                if (wheel1.finalImageIndex == wheel2.finalImageIndex &&
                                        wheel2.finalImageIndex == wheel3.finalImageIndex) {
                                    winStatus.setText("You win big");
                                    wins++;
                                } else if (wheel1.finalImageIndex == wheel2.finalImageIndex ||
                                        wheel2.finalImageIndex == wheel3.finalImageIndex ||
                                        wheel1.finalImageIndex == wheel3.finalImageIndex) {
                                    winStatus.setText("You win small");
                                    wins++;
                                } else {
                                    winStatus.setText("You lose");
                                    losses++;
                                }

                                spinner.setText("Start");
                                isStarted = false;
                            } else {

                                new Handler().postDelayed(this, 50);
                            }
                        }
                    }, 50);
                }, 2000);
            }
        });
    }
    //@return returns number of wins
    public int getWins(){
        return wins;
    }
    //@return returns number of losses
    public int getLosses(){
        return losses;
    }
}