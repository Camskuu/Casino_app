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
import Casino.app.model.Stats.StatisticsModel;

public class Statistics extends AppCompatActivity {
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
       TextView statsText = findViewById(R.id.statsText);
       Button buyChipsButton = findViewById(R.id.buyChipsButton);
       Button resetStatsButton = findViewById(R.id.resetStatsButton);

        statsText.setText(StatisticsModel.updatedStats());

        resetStatsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StatisticsModel.resetStats();
                statsText.setText(StatisticsModel.updatedStats());
            }
        });

        buyChipsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StatisticsModel.buyChips(1000);
                statsText.setText(StatisticsModel.updatedStats());
            }
        });


    }
}