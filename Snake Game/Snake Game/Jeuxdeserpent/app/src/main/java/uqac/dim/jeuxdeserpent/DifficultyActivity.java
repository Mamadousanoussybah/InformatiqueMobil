package uqac.dim.jeuxdeserpent;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;

public class DifficultyActivity extends AppCompatActivity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_difficulty);

        // Lier les boutons aux actions

        findViewById(R.id.btnEasy).setOnClickListener(this);
        findViewById(R.id.btnMedium).setOnClickListener(this);
        findViewById(R.id.btnHard).setOnClickListener(this);
        findViewById(R.id.btnExpert).setOnClickListener(this);
        findViewById(R.id.btnMaster).setOnClickListener(this);
        findViewById(R.id.btnExtreme).setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        String difficulty = "";
        int speed = 0;

        if (v.getId() == R.id.btnEasy) {
            difficulty = "Facile";
            speed = 600; // Facile -> 500 ms
        } else if (v.getId() == R.id.btnMedium) {
            difficulty = "Moyen";
            speed = 650;  // Moyen -> 500 ms
        } else if (v.getId() == R.id.btnHard) {
            difficulty = "Difficile";
            speed = 750;  // Difficile -> 600 ms
        } else if (v.getId() == R.id.btnExpert) {
            difficulty = "Expert";
            speed = 800;  // Expert -> 800 ms
        } else if (v.getId() == R.id.btnMaster) {
            difficulty = "Maître";
            speed = 850;  // Maître -> 900 ms
        } else if (v.getId() == R.id.btnExtreme) {
            difficulty = "Extrême";
            speed = 900;  // Extrême -> 950 ms
        }

        // Créer l'Intent pour StartActivity
        Intent intent = new Intent(DifficultyActivity.this, StartActivity.class);
        intent.putExtra("difficulty", difficulty);  // Utilisation de "difficulty"
        intent.putExtra("speed", speed);  // Ajout de la vitesse
        startActivity(intent);
    }
    // Méthode de déconnexion
    public void logout(View view) {
        SharedPreferences preferences = getSharedPreferences("userPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.remove("userId"); // Supprimer l'ID de l'utilisateur
        editor.apply();

        Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();

        // Rediriger vers la page de connexion
        Intent intent = new Intent(DifficultyActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();  // Ferme la page actuelle
    }
}
