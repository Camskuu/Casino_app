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

public class Roulette extends AppCompatActivity {

    ImageView wheelImage;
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

    int currentBetSize = 1;
    boolean isSpinning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_roulette);

        wheelImage = findViewById(R.id.wheelImage);
        numberGrid = findViewById(R.id.numberGrid);
        spinButton = findViewById(R.id.spinButton);
        clearButton = findViewById(R.id.clearButton);
        resultText = findViewById(R.id.resultText);
        decreaseBet = findViewById(R.id.decreaseBet);
        increaseBet = findViewById(R.id.increaseBet);
        maxBet = findViewById(R.id.maxBet);

        Button homeButton = findViewById(R.id.homeButton);
        homeButton.setOnClickListener(v -> finish());

        decreaseBet.setOnClickListener(v -> {
            if (!isSpinning && currentBetSize > 1) {
                currentBetSize--;
                Toast.makeText(this, "Bet size: " + currentBetSize, Toast.LENGTH_SHORT).show();
            }
        });

        increaseBet.setOnClickListener(v -> {
            if (!isSpinning) {
                currentBetSize++;
                Toast.makeText(this, "Bet size: " + currentBetSize, Toast.LENGTH_SHORT).show();
            }
        });

        maxBet.setOnClickListener(v -> {
            if (!isSpinning) {
                currentBetSize = 10;
                Toast.makeText(this, "Max bet size: " + currentBetSize, Toast.LENGTH_SHORT).show();
            }
        });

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
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    double sectorAngle = 360.0 / 37.0;
                    double visualOffset = -1.550;
                    double finalAngle = (360.0 - (degree % 360) + visualOffset + 360.0) % 360.0;
                    int index = (int)((finalAngle + (sectorAngle / 2.0)) / sectorAngle) % 37;

                    String result = numbers[index];
                    String color = getColorForNumber(result);
                    resultText.setText("Result: " + result + " (" + color + ")");

                    if (betMap.containsKey(result)) {
                        int winAmount = betMap.get(result);
                        Toast.makeText(Roulette.this, "You won on " + result + " (x" + winAmount + ")!", Toast.LENGTH_SHORT).show();
                    }

                    if (color.equals("Red") && betMap.containsKey("Red")) {
                        int winAmount = betMap.get("Red");
                        Toast.makeText(Roulette.this, "You won on Red! (x" + winAmount + ")", Toast.LENGTH_SHORT).show();
                    }
                    if (color.equals("Black") && betMap.containsKey("Black")) {
                        int winAmount = betMap.get("Black");
                        Toast.makeText(Roulette.this, "You won on Black! (x" + winAmount + ")", Toast.LENGTH_SHORT).show();
                    }

                    int resultNum = Integer.parseInt(result);
                    if (resultNum >= 1 && resultNum <= 12 && betMap.containsKey("1st 12")) {
                        Toast.makeText(Roulette.this, "You won on 1st 12!", Toast.LENGTH_SHORT).show();
                    } else if (resultNum >= 13 && resultNum <= 24 && betMap.containsKey("2nd 12")) {
                        Toast.makeText(Roulette.this, "You won on 2nd 12!", Toast.LENGTH_SHORT).show();
                    } else if (resultNum >= 25 && resultNum <= 36 && betMap.containsKey("3rd 12")) {
                        Toast.makeText(Roulette.this, "You won on 3rd 12!", Toast.LENGTH_SHORT).show();
                    }

                    isSpinning = false;
                    setAllButtonsEnabled(true);
                    spinButton.setEnabled(true);
                    clearButton.setEnabled(true);
                    increaseBet.setEnabled(true);
                    decreaseBet.setEnabled(true);
                    maxBet.setEnabled(true);
                }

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
    private void setAllButtonsEnabled(boolean enabled) {
        for (Button btn : buttonMap.values()) {
            btn.setEnabled(enabled);
        }
    }

    private void addBetButton(String key, int bgColor, int textColor) {
        Button button = new Button(this);
        button.setText(key);
        button.setBackgroundColor(bgColor);
        button.setTextColor(textColor);

        button.setOnClickListener(v -> {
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

    private void addGroupBetButton(String key, int bgColor, int textColor) {
        Button button = new Button(this);
        button.setText(key);
        button.setBackgroundColor(bgColor);
        button.setTextColor(textColor);

        button.setOnClickListener(v -> {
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

    private void addBetButtonWithColor(String key) {
        String color = getColorForNumber(key);
        int bg = color.equals("Red") ? Color.RED : Color.BLACK;
        int fg = Color.WHITE;

        Button button = new Button(this);
        button.setText(key);
        button.setBackgroundColor(Color.LTGRAY);
        button.setTextColor(Color.BLACK);

        button.setOnClickListener(v -> {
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

    private String getColorForNumber(String number) {
        switch (number) {
            case "0": return "Green";
            case "15": case "2": case "4": case "27": case "36": case "30": case "23": case "5":
            case "16": case "1": case "14": case "9": case "18": case "7": case "3":
                return "Red";
            default:
                return "Black";
        }
    }
}