package uqac.dim.jeuxdeserpent;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class GameOverActivity extends AppCompatActivity {

    private TextView scoreTextView;
    private Button restartButton;
    private Button quitButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_over); // Assurez-vous d'avoir un layout XML pour GameOverActivity

        // Initialiser les vues
        scoreTextView = findViewById(R.id.scoreTextView);
        restartButton = findViewById(R.id.restartButton);
        quitButton=findViewById(R.id.quitButton);


        // Récupérer le score envoyé par l'activité principale
        int score = getIntent().getIntExtra("SCORE", 0);
        scoreTextView.setText("Votre score : " + score);

        // Gérer le clic sur le bouton Recommencer
        restartButton.setOnClickListener(v -> {
            // Redémarrer le jeu
            Intent intent = new Intent(GameOverActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        // Quitter le jeu
        quitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Quitter l'application
                finishAffinity();  // Cela ferme l'application.
           }

        });
    }

}