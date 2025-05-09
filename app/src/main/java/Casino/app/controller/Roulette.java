package Casino.app.controller;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import Casino.app.R;
import Casino.app.model.Stats.StatisticsModel;

/**
 * Activity class that handles the roulette game logic, UI elements, betting functionality, and wheel spinning animation.
 */
public class Roulette extends AppCompatActivity {
    ImageView wheelImage;
    TextView chipCountText;
    int degree = 0;
    String[] numbers = {
            "0", "32", "15", "19", "4", "21", "2", "25", "17", "34",
            "6", "27", "13", "36", "11", "30", "8", "23", "10", "5",
            "24", "16", "33", "1", "20", "14", "31", "9", "22", "18",
            "29", "7", "28", "12", "35", "3", "26"
    };
    GridLayout numberGrid;
    Button spinButton, clearButton;
    Button decreaseBet, increaseBet, maxBet;
    TextView resultText;
    Map<String, Integer> betMap = new HashMap<>();
    Map<String, Button> buttonMap = new HashMap<>();
    Random random = new Random();
    /**
     * Updates the displayed chip count in the UI.
     */
    private void updateChipDisplay() {
        chipCountText.setText("[" + StatisticsModel.chips + " Chips]");
    }
    /**
     * Updates the displayed bet size in the UI.
     */
    private void updateBetSizeText() {
        betSizeText.setText("[Bet Size: " + currentBetSize +"]  ");
    }
    TextView betSizeText;
    int currentBetSize = 0;
    boolean isSpinning = false;
    /**
     * Sets up the layout and initializes button listeners when the activity is created.
     * Creates all betting buttons
     * Tracks betting amount on board
     * Does rng for how much to spin the wheel
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_roulette);
        wheelImage = findViewById(R.id.wheelImage);
        numberGrid = findViewById(R.id.numberGrid);
        spinButton = findViewById(R.id.spinButton);
        clearButton = findViewById(R.id.clearButton);
        resultText = findViewById(R.id.resultText);
        chipCountText = findViewById(R.id.chipCountText);
        updateChipDisplay();
        betSizeText = findViewById(R.id.betSizeText);
        updateBetSizeText();
        decreaseBet = findViewById(R.id.decreaseBet);
        increaseBet = findViewById(R.id.increaseBet);
        maxBet = findViewById(R.id.maxBet);
        decreaseBet.setOnClickListener(v -> {
            if (!isSpinning && currentBetSize > 10) {
                currentBetSize -= 10;
                updateBetSizeText();
            } else if (!isSpinning) {
                currentBetSize = 0;
                updateBetSizeText();
            }
        });
        increaseBet.setOnClickListener(v -> {
            if (!isSpinning && StatisticsModel.chips >= currentBetSize + 10) {
                currentBetSize += 10;
                updateBetSizeText();
            }
        });
        maxBet.setOnClickListener(v -> {
            if (!isSpinning && StatisticsModel.chips > 0) {
                currentBetSize = StatisticsModel.chips;
                updateBetSizeText();
            }
        });
        Button homeButton = findViewById(R.id.homeButton);
        homeButton.setOnClickListener(v -> finish());
        for (int i = 1; i <= 36; i++) {
            String key = String.valueOf(i);
            addBetButtonWithColor(key);
        }
        addGroupBetButton("0", Color.parseColor("#228B22"), Color.BLACK);
        addGroupBetButton("Red", Color.RED, Color.WHITE);
        addGroupBetButton("Black", Color.BLACK, Color.WHITE);
        addGroupBetButton("1st 12", Color.DKGRAY, Color.WHITE);
        addGroupBetButton("2nd 12", Color.DKGRAY, Color.WHITE);
        addGroupBetButton("3rd 12", Color.DKGRAY, Color.WHITE);

        spinButton.setOnClickListener(view -> {
            if (betMap.isEmpty() || isSpinning) {
                Toast.makeText(this, "Place at least one bet.", Toast.LENGTH_SHORT).show();
                return;
            }
            int totalCost = 0;
            for (int val : betMap.values()) totalCost += val;
            if (totalCost > StatisticsModel.chips) {
                Toast.makeText(this, "Not enough chips to cover your bets!", Toast.LENGTH_SHORT).show();
                return;
            }
            isSpinning = true;
            setAllButtonsEnabled(false);
            spinButton.setEnabled(false);
            clearButton.setEnabled(false);
            increaseBet.setEnabled(false);
            decreaseBet.setEnabled(false);
            maxBet.setEnabled(false);
            int oldDegree = degree % 360;
            degree = random.nextInt(3600) + 720;
            RotateAnimation rotate = new RotateAnimation(
                    oldDegree, degree,
                    Animation.RELATIVE_TO_SELF, 0.5f,
                    Animation.RELATIVE_TO_SELF, 0.5f);
            rotate.setDuration(4000);
            rotate.setFillAfter(true);
            wheelImage.startAnimation(rotate);
            rotate.setAnimationListener(new Animation.AnimationListener() {
                /**
                 * Needed for animation method
                 */
                @Override
                public void onAnimationStart(Animation animation) {}
                /**
                 * Calculates the result of the roulette spin based on the final wheel position.
                 * Displays result
                 * Does payout based on what is landed on
                 */
                @Override
                public void onAnimationEnd(Animation animation) {
                    double sectorAngle = 360.0 / 37.0;
                    double visualOffset = -1.755;
                    double finalAngle = (360.0 - (degree % 360) + visualOffset + 360.0) % 360.0;
                    int index = (int)((finalAngle + (sectorAngle / 2.0)) / sectorAngle) % 37;

                    String result = numbers[index];
                    String color = getColorForNumber(result);
                    resultText.setText("Result: " + result + " (" + color + ")");
                    StatisticsModel.addRouletteGame();
                    int totalWinAmount = 0;
                    boolean wonAnything = false;

// Straight bet (35:1)
                    if (betMap.containsKey(result)) {
                        int bet = betMap.get(result);
                        int win = bet * 35;
                        totalWinAmount += win;
                        StatisticsModel.addRouletteChipsWon(win);
                        wonAnything = true;
                        Toast.makeText(Roulette.this, "You won on " + result + "! (+ " + win + ")", Toast.LENGTH_SHORT).show();
                    }

// Color bets (1:1)
                    if (color.equals("Red") && betMap.containsKey("Red")) {
                        int bet = betMap.get("Red");
                        int win = bet;
                        totalWinAmount += win;
                        StatisticsModel.addRouletteChipsWon(win);
                        wonAnything = true;
                        Toast.makeText(Roulette.this, "You won on Red! (+ " + win + ")", Toast.LENGTH_SHORT).show();
                    }
                    if (color.equals("Black") && betMap.containsKey("Black")) {
                        int bet = betMap.get("Black");
                        int win = bet;
                        totalWinAmount += win;
                        StatisticsModel.addRouletteChipsWon(win);
                        wonAnything = true;
                        Toast.makeText(Roulette.this, "You won on Black! (+ " + win + ")", Toast.LENGTH_SHORT).show();
                    }

// Dozen bets (2:1)
                    if (!result.equals("0")) {
                        int resultNum = Integer.parseInt(result);
                        if (resultNum >= 1 && resultNum <= 12 && betMap.containsKey("1st 12")) {
                            int bet = betMap.get("1st 12");
                            int win = bet * 2;
                            totalWinAmount += win;
                            StatisticsModel.addRouletteChipsWon(win);
                            wonAnything = true;
                            Toast.makeText(Roulette.this, "You won on 1st 12! (+ " + win + ")", Toast.LENGTH_SHORT).show();
                        }
                        if (resultNum >= 13 && resultNum <= 24 && betMap.containsKey("2nd 12")) {
                            int bet = betMap.get("2nd 12");
                            int win = bet * 2;
                            totalWinAmount += win;
                            StatisticsModel.addRouletteChipsWon(win);
                            wonAnything = true;
                            Toast.makeText(Roulette.this, "You won on 2nd 12! (+ " + win + ")", Toast.LENGTH_SHORT).show();
                        }
                        if (resultNum >= 25 && resultNum <= 36 && betMap.containsKey("3rd 12")) {
                            int bet = betMap.get("3rd 12");
                            int win = bet * 2;
                            totalWinAmount += win;
                            StatisticsModel.addRouletteChipsWon(win);
                            wonAnything = true;
                            Toast.makeText(Roulette.this, "You won on 3rd 12! (+ " + win + ")", Toast.LENGTH_SHORT).show();
                        }
                    }
                    for (Map.Entry<String, Integer> entry : betMap.entrySet()) {
                        String betKey = entry.getKey();
                        int betAmount = entry.getValue();
                        boolean won = false;
                        if (betKey.equals(result)) {
                            won = true;
                        }
                        if ((betKey.equals("Red") && color.equals("Red")) || (betKey.equals("Black") && color.equals("Black"))) {
                            won = true;
                        }
                        if (!result.equals("0")) {
                            int resultNum = Integer.parseInt(result);
                            if ((betKey.equals("1st 12") && resultNum >= 1 && resultNum <= 12) ||
                                    (betKey.equals("2nd 12") && resultNum >= 13 && resultNum <= 24) ||
                                    (betKey.equals("3rd 12") && resultNum >= 25 && resultNum <= 36)) {
                                won = true;
                            }
                        }
                        if (!won) {
                            StatisticsModel.chips -= betAmount;
                            StatisticsModel.addRouletteChipsLost(betAmount);
                        }
                    }
                    if (wonAnything) {
                        StatisticsModel.addRouletteWin();
                    }
                    StatisticsModel.chips += totalWinAmount;
                    updateChipDisplay();

                    isSpinning = false;
                    setAllButtonsEnabled(true);
                    spinButton.setEnabled(true);
                    clearButton.setEnabled(true);
                    increaseBet.setEnabled(true);
                    decreaseBet.setEnabled(true);
                    maxBet.setEnabled(true);
                }
                /**
                 * Checks if wheel is spinning
                 * Clears bets
                 * Sets button colors to default
                 * Resets result display
                 */
                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
        });
        clearButton.setOnClickListener(view -> {
            if (isSpinning) return;
            betMap.clear();
            for (String key : buttonMap.keySet()) {
                Button btn = buttonMap.get(key);
                btn.setText(key);
                btn.setBackground(null);
                if (key.equals("0")) {
                    btn.setBackgroundColor(Color.parseColor("#228B22"));
                    btn.setTextColor(Color.BLACK);
                } else if (key.equals("Red")) {
                    btn.setBackgroundColor(Color.RED);
                    btn.setTextColor(Color.WHITE);
                } else if (key.equals("Black")) {
                    btn.setBackgroundColor(Color.BLACK);
                    btn.setTextColor(Color.WHITE);
                } else if (key.equals("1st 12") || key.equals("2nd 12") || key.equals("3rd 12")) {
                    btn.setBackgroundColor(Color.DKGRAY);
                    btn.setTextColor(Color.WHITE);
                } else {
                    btn.setBackgroundColor(Color.LTGRAY);
                    btn.setTextColor(Color.BLACK);
                }
            }
            resultText.setText("Result:");
        });
    }
    /**
     * Updates the UI to enable or disable all betting buttons.
     */
    private void setAllButtonsEnabled(boolean enabled) {
        for (Button btn : buttonMap.values()) {
            btn.setEnabled(enabled);
        }
    }
    /**
     * When placing a bet on a button this highlights the button and displays the bet amount on the button
     */
    private void addGroupBetButton(String key, int bgColor, int textColor) {
        Button button = new Button(this);
        button.setText(key);
        button.setBackgroundColor(bgColor);
        button.setTextColor(textColor);
        button.setOnClickListener(v -> {
            if (currentBetSize == 0) return;
            int count = betMap.getOrDefault(key, 0) + currentBetSize;
            betMap.put(key, count);
            button.setText(key + " (x" + count + ")");
            GradientDrawable border = new GradientDrawable();
            border.setColor(bgColor);
            border.setStroke(5, Color.YELLOW);
            button.setBackground(border);
        });
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = GridLayout.LayoutParams.WRAP_CONTENT;
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        button.setLayoutParams(params);

        numberGrid.addView(button);
        buttonMap.put(key, button);
    }
    /**
     * Adds a bet button with a specified color and registers it in the UI.
     * Displays and updates bet size
     */
    private void addBetButtonWithColor(String key) {
        String color = getColorForNumber(key);
        int bg = color.equals("Red") ? Color.RED : Color.BLACK;
        int fg = Color.WHITE;

        Button button = new Button(this);
        button.setText(key);
        button.setBackgroundColor(Color.LTGRAY);
        button.setTextColor(Color.BLACK);

        button.setOnClickListener(v -> {
            if (currentBetSize == 0) return;
            int count = betMap.getOrDefault(key, 0) + currentBetSize;
            betMap.put(key, count);
            button.setText(key + " (x" + count + ")");
            button.setBackgroundColor(bg);
            button.setTextColor(fg);
        });

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = GridLayout.LayoutParams.WRAP_CONTENT;
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        button.setLayoutParams(params);

        numberGrid.addView(button);
        buttonMap.put(key, button);
    }
    /**
     * Set cases for what numbers are what color
     */
    private String getColorForNumber(String number) {
        switch (number) {
            case "0": return "Green";
            case "15": case "2": case "4": case "27": case "36": case "30": case "23": case "5":
            case "16": case "1": case "14": case "9": case "18": case "7": case "3": case "12":
            case "37": case "17":
                return "Red";
            default:
                return "Black";
        }
    }
}