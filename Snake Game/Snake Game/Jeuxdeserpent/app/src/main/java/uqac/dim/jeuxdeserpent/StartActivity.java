package uqac.dim.jeuxdeserpent;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class StartActivity extends AppCompatActivity {
   private int snakeSpeed; // Vitesse du serpent

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start);

        // Récupération des données passées via l'intent
        Intent intent = getIntent();
        String difficulty = intent.getStringExtra("difficulty");
        int snakeSpeed = intent.getIntExtra("speed", 800);  // Récupère la vitesse choisie

        // Affichage de la difficulté dans un TextView
        TextView difficultyTextView = findViewById(R.id.difficultyTextView);
        difficultyTextView.setText("Difficulté choisie : " + difficulty);

        // Lorsque l'utilisateur clique sur le bouton, démarrer MainActivity
        Button startButton = findViewById(R.id.startButton);
        startButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Créer l'Intent pour MainActivity et transmettre la vitesse
                Intent intent = new Intent(StartActivity.this, MainActivity.class);
                intent.putExtra("difficulty", difficulty);  // Passer la difficulté
                intent.putExtra("speed", snakeSpeed);  // Passer la vitesse
                startActivity(intent);
                finish();  // Ferme StartActivity
            }
        });
    }
}
