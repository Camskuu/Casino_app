package Casino.app.controller;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import Casino.app.R;
public class Statistics extends AppCompatActivity {
    public static int chips = 1000;
    private static int blackjackWins = 0;
    private static int blackjackGamesPlayed = 0;
    private static int blackjackChipsWon = 0;
    private static int blackjackChipsLost = 0;
    private static int chipsBought = 0;
    private static int rouletteGamesPlayed = 0;
    private static int rouletteWins = 0;
    private static int rouletteChipsWon = 0;
    private static int rouletteChipsLost = 0;

    private static String statsInfo = "";
    private static TextView statsText;
    private static Button buyChipsButton , resetStatsButton;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_stats);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        PageMovement.pageMoving(this, R.id.moveToStart, MainActivity.class);
        statsText = findViewById(R.id.statsText);
        buyChipsButton = findViewById(R.id.buyChipsButton);
        resetStatsButton = findViewById(R.id.resetStatsButton);

        updateStats();

        resetStatsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                chips = 1000;

                Slots.setTotalSpins(0);
                Slots.setWins(0);
                Slots.setLosses(0);
                Slots.setJackpots(0);
                Slots.setChipsWon(0);
                Slots.setChipsLost(0);

                blackjackWins = 0;
                blackjackGamesPlayed = 0;
                blackjackChipsWon = 0;
                blackjackChipsLost = 0;

                rouletteGamesPlayed = 0;
                rouletteWins = 0;
                rouletteChipsWon = 0;
                rouletteChipsLost = 0;

                chipsBought = 0;

                updateStats();
            }
        });

        buyChipsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                chips += 1000;
                chipsBought += 1000;
                updateStats();
            }
        });


    }
    //Update stats
    private static void updateStats() {
        statsInfo =
                "Slots Statistics:\n" +
                        "---------------------------\n" +
                        "Games Played: " + Slots.getTotalSpins() + "\n" +
                        "Wins: " + Slots.getWins() + "\n" +
                        "Loses: " + Slots.getLosses() + "\n" +
                        "Jackpots: " + Slots.getJackpots() + "\n" +
                        "Chips Won: " + Slots.getChipsWon() + "\n" +
                        "Chips Lost: " + Slots.getChipsLost() + "\n" +
                        "Win Rate: " + calcWinRate(Slots.getTotalSpins(), Slots.getWins()) + "\n\n" +
                        "Blackjack Statistics:\n" +
                        "---------------------------\n" +
                        "Games Played: " + getBlackjackGamesPlayed() + "\n" +
                        "Wins: " + getBlackjackWins() + "\n" +
                        "Chips Won: " + getBlackjackChipsWon() + "\n" +
                        "Chips Lost: " + getBlackjackChipsLost() + "\n" +
                        "Win Rate: " + calcWinRate(getBlackjackGamesPlayed(), getBlackjackWins()) + "\n\n" +
                        "Roulette Statistics:\n" +
                        "---------------------------\n" +
                        "Games played: " + rouletteGamesPlayed + "\n" +
                        "Wins: " + rouletteWins + "\n" +
                        "Chips Won: " + rouletteChipsWon + "\n" +
                        "Chips Lost: " + rouletteChipsLost + "\n\n" +
                        "Bought chips: " + chipsBought + "\n" +
                        "Win Rate: " + calcWinRate(rouletteGamesPlayed, rouletteWins) + "\n\n" +
                        "Current Chips: " + chips;
        statsText.setText(statsInfo);
    }

    private static String calcWinRate(int gamesPlayed, int wins) {
        if (gamesPlayed == 0){
            return "N/A";
        }

        double rate = ((double)wins/gamesPlayed) * 100.0;
        double roundedRate = Math.round(rate * 100.0) / 100.0;
        return roundedRate + "%";
    }
    //Blackjack Stats
    public static void addBlackjackWin() { blackjackWins++; }
    public static void addBlackjackGamePlayed() { blackjackGamesPlayed++; }
    public static void addBlackjackChipsWon(int amount) { blackjackChipsWon += amount; }
    public static void addBlackjackChipsLoss(int amount) { blackjackChipsLost += amount; }
    public static int getBlackjackWins() { return blackjackWins; }
    public static int getBlackjackGamesPlayed() { return blackjackGamesPlayed; }
    public static int getBlackjackChipsWon() { return blackjackChipsWon; }
    public static int getBlackjackChipsLost() { return blackjackChipsLost; }

    //Roulette methods
    public static void addRouletteGame() { rouletteGamesPlayed++; }
    public static void addRouletteWin() { rouletteWins++; }
    public static void addRouletteChipsWon(int amount) { rouletteChipsWon += amount; }
    public static void addRouletteChipsLost(int amount) { rouletteChipsLost += amount; }

    //Chips methods

    public static int getChipsBought(){ return chipsBought; }
    public static void setChipsBought(int chipsBought) {
        Statistics.chipsBought = chipsBought;
    }
}