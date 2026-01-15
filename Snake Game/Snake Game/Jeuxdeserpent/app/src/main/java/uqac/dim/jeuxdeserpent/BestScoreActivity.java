package uqac.dim.jeuxdeserpent;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class BestScoreActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private TextView textBestScore;
    private TextView textAllScores;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_best_score);

        textBestScore = findViewById(R.id.textBestScore);
        textAllScores = findViewById(R.id.textAllScores);
        Button buttonBack = findViewById(R.id.buttonBack);

        databaseHelper = new DatabaseHelper(this);
        userId = getUserId();

        if (userId != -1) {
            afficherMeilleurScore();
            afficherTousLesScores();
        } else {
            textBestScore.setText("Utilisateur non connecté");
            textAllScores.setText("Utilisateur non connecté");
        }

        buttonBack.setOnClickListener(v -> finish());
        Button buttonResetScores = findViewById(R.id.buttonResetScores);
        buttonResetScores.setOnClickListener(v -> {
            new AlertDialog.Builder(BestScoreActivity.this)
                    .setTitle("Confirmation")
                    .setMessage("Es-tu sûr de vouloir réinitialiser tous tes scores ?")
                    .setPositiveButton("Oui", (dialog, which) -> {
                        databaseHelper.resetUserScores(userId);
                        afficherMeilleurScore();
                        afficherTousLesScores();
                        Toast.makeText(this, "Scores réinitialisés", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });

    }

    private int getUserId() {
        SharedPreferences preferences = getSharedPreferences("userPrefs", MODE_PRIVATE);
        return preferences.getInt("userId", -1);
    }

    private void afficherMeilleurScore() {
        Cursor cursor = databaseHelper.getUserBestScore(userId);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    int columnIndex = cursor.getColumnIndex("best_score");
                    if (columnIndex != -1) {
                        int bestScore = cursor.getInt(columnIndex);
                        textBestScore.setText("Meilleur Score : " + bestScore);
                    } else {
                        textBestScore.setText("Meilleur Score : Non disponible");
                    }
                } else {
                    textBestScore.setText("Meilleur Score : Aucun score trouvé");
                }
            } finally {
                cursor.close();
            }
        } else {
            textBestScore.setText("Erreur lors de la récupération du score");
        }
    }

    private void afficherTousLesScores() {
        Cursor cursor = databaseHelper.getUserScores(userId);
        StringBuilder builder = new StringBuilder();

        int index = 1;
        int scoreColumnIndex = cursor.getColumnIndex("score");

        if (scoreColumnIndex != -1) {
            while (cursor.moveToNext()) {
                int score = cursor.getInt(scoreColumnIndex);
                builder.append("Score ").append(index++).append(": ").append(score).append("\n");
            }
        } else {
            builder.append("Erreur : colonne 'score' introuvable.");
        }

        cursor.close();
        textAllScores.setText(builder.toString());
    }
}
