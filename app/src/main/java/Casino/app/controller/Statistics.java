package Casino.app.controller;
import android.os.Bundle;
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
    private static int slotsWins = 0;
    private static int blackjackGamesPlayed = 0;
    private static int slotsGamesPlayed = 0;
    private static int blackjackChipsWon = 0;
    private static int slotsChipsWon = 0;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_page3);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        PageMovement.pageMoving(this, R.id.moveToStart, MainActivity.class);
        TextView statsText = findViewById(R.id.statsText);
        String statsInfo = "Slots Statistics:\n" +
                "Wins: " + getSlotsWins() + "\n" +
                "Games Played: " + getSlotsGamesPlayed() + "\n" +
                "Chips Won: " + getSlotsChipsWon() + "\n\n" +
                "Blackjack Statistics:\n" +
                "Wins: " + getBlackjackWins() + "\n" +
                "Games Played: " + getBlackjackGamesPlayed() + "\n" +
                "Chips Won: " + getBlackjackChipsWon() + "\n\n" +
                "Current Chips: " + chips;
        statsText.setText(statsInfo);
    }
    //Blackjack Stats
    public static void addBlackjackWin() { blackjackWins++; }
    public static void addBlackjackGamePlayed() { blackjackGamesPlayed++; }
    public static void addBlackjackChipsWon(int amount) { blackjackChipsWon += amount; }
    public static int getBlackjackWins() { return blackjackWins; }
    public static int getBlackjackGamesPlayed() { return blackjackGamesPlayed; }
    public static int getBlackjackChipsWon() { return blackjackChipsWon; }
    //Slots Stats
    public static void addSlotsWin() { slotsWins++; }
    public static void addSlotsGamePlayed() { slotsGamesPlayed++; }
    public static void addSlotsChipsWon(int amount) { slotsChipsWon += amount; }
    public static int getSlotsWins() { return slotsWins; }
    public static int getSlotsGamesPlayed() { return slotsGamesPlayed; }
    public static int getSlotsChipsWon() { return slotsChipsWon; }
}