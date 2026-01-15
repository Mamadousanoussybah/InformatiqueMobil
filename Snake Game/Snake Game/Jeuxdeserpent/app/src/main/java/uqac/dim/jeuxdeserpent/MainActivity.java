package uqac.dim.jeuxdeserpent;

import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.TextView;
import android.view.KeyEvent;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageButton;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends AppCompatActivity implements SurfaceHolder.Callback {

    // Liste des points du serpent
    private final List<SnakePoints> snakePointsList = new ArrayList<>();
    private SurfaceView surfaceView; // Vue pour afficher le jeu
    private TextView scoreTV; // Affiche le score
    private SurfaceHolder surfaceHolder; // Détient le contrôle sur la surface pour dessiner
    private String movingPosition = "right"; // Position initiale du serpent
    private int score = 0; // Score du joueur
    private static final int pointSize = 28; // Taille des points à manger et des segments du serpent
    private static final int defaultTalePoints = 3; // Taille initiale du serpent
    private int snakeSpeed; // Vitesse du serpent
    private int positionX, positionY; // Position du point à manger
    private Timer timer; // Timer pour déplacer le serpent
    private Canvas canvas = null; // Canvas pour dessiner sur la surface
    private Paint pointColor = null; // Couleur des points et du serpent
    private boolean isPaused = false; // Indique si le jeu est en pause
    private MediaPlayer mediaPlayer; // Musique de fond
    private SoundPool soundPool; // Pour jouer des sons
    private int gameOverSoundId; // Son de fin de jeu
    private DatabaseHelper databaseHelper; // Accès à la base de données

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Récupérer les données passées via l'Intent de DifficultyActivity
        Intent intent = getIntent();
        snakeSpeed = intent.getIntExtra("speed", 800);  // Par défaut, vitesse 800
        surfaceView = findViewById(R.id.surfaceView); // Trouver la vue Surface
        scoreTV = findViewById(R.id.scoreTV); // Trouver la vue pour afficher le score
        databaseHelper = new DatabaseHelper(this); // Initialiser l'accès à la base de données
        final AppCompatImageButton topBtn = findViewById(R.id.topBtn);
        final AppCompatImageButton leftBtn = findViewById(R.id.leftBtn);
        final AppCompatImageButton rightBtn = findViewById(R.id.rightBtn);
        final AppCompatImageButton bottomBtn = findViewById(R.id.bottomBtn);
        final AppCompatImageButton backBtn = findViewById(R.id.backBtn);

        surfaceView.getHolder().addCallback(this); // Ajouter un callback pour la surface

        // Gestion des touches pour déplacer le serpent
        topBtn.setOnClickListener(v -> {
            if (!movingPosition.equals("bottom")) movingPosition = "top";
        });

        leftBtn.setOnClickListener(v -> {
            if (!movingPosition.equals("right")) movingPosition = "left";
        });

        rightBtn.setOnClickListener(v -> {
            if (!movingPosition.equals("left")) movingPosition = "right";
        });

        bottomBtn.setOnClickListener(v -> {
            if (!movingPosition.equals("top")) movingPosition = "bottom";
        });

        // Mettre la vue Surface en focus
        surfaceView.setFocusable(true);
        surfaceView.setFocusableInTouchMode(true);
        surfaceView.requestFocus();

        // Bouton pour afficher les meilleurs scores
        final AppCompatImageButton bestScoreBtn = findViewById(R.id.bestScoreBtn);
        bestScoreBtn.setOnClickListener(v -> {
            pauseGame(); // Mettre le jeu en pause
            Intent bestScoreIntent = new Intent(MainActivity.this, BestScoreActivity.class);
            startActivity(bestScoreIntent);
        });

        // Bouton pour mettre le jeu en pause ou reprendre
        final AppCompatImageButton pauseBtn = findViewById(R.id.pauseBtn);
        pauseBtn.setOnClickListener(v -> {
            Log.d("MainActivity", "Pause button clicked");

            if (isPaused) {
                resumeGame(); // Reprendre le jeu
                pauseBtn.setImageResource(R.drawable.pausebtn); // Afficher l'icône "jouer"
            } else {
                pauseGame(); // Mettre le jeu en pause
                pauseBtn.setImageResource(R.drawable.pausebtn); // Afficher l'icône "pause"
            }
        });

        // Musique de fond
        mediaPlayer = MediaPlayer.create(this, R.raw.alain);
        mediaPlayer.setLooping(true);
        mediaPlayer.start();

        // Initialisation du SoundPool pour les effets sonores
        soundPool = new SoundPool.Builder()
                .setMaxStreams(1)
                .build();
        gameOverSoundId = soundPool.load(this, R.raw.dofi, 1);

        // Retour à l'écran de sélection de la difficulté
        backBtn.setOnClickListener(v -> {
            pauseGame(); // Mettre le jeu en pause
            Intent returnIntent = new Intent(MainActivity.this, DifficultyActivity.class);
            startActivity(returnIntent);
            finish(); // Fermer l'activité actuelle
        });
    }
    @Override

    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // Gestion des touches directionnelles pour déplacer le serpent

        if (keyCode == KeyEvent.KEYCODE_DPAD_UP && !movingPosition.equals("bottom")) {

            movingPosition = "top";

        } else if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN && !movingPosition.equals("top")) {

            movingPosition = "bottom";

        } else if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT && !movingPosition.equals("right")) {

            movingPosition = "left";

        } else if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT && !movingPosition.equals("left")) {

            movingPosition = "right";

        }

        return super.onKeyDown(keyCode, event);

    }
    @Override

    public void surfaceCreated(@NonNull SurfaceHolder holder) {
        this.surfaceHolder = holder; // Initialiser le SurfaceHolder
        init(); // Initialiser le jeu
    }
    @Override

    protected void onDestroy() {

        super.onDestroy();
        // Libérer les ressources audio lors de la destruction de l'activité
        if (mediaPlayer != null) {

            if (mediaPlayer.isPlaying()) {

                mediaPlayer.stop();

            }
            mediaPlayer.release();
            mediaPlayer = null;

        }

        if (soundPool != null) {
            soundPool.release();
            soundPool = null;

        }

    }

    @Override

    public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) {}

    @Override

    public void surfaceDestroyed(@NonNull SurfaceHolder holder) {}

    private void init() {
        snakePointsList.clear(); // Réinitialiser les points du serpent
        scoreTV.setText("0"); // Réinitialiser le score à 0
        score = 0;

        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop(); // Arrêter la musique si elle joue déjà
            }
            mediaPlayer.release();
        }
        mediaPlayer = MediaPlayer.create(this, R.raw.alain); // Relancer la musique
        mediaPlayer.setLooping(true);
        mediaPlayer.start();
        movingPosition = "right"; // Initialiser la direction du serpent

        // Position initiale du serpent
        int startPositionX = (pointSize) * defaultTalePoints;
        for (int i = 0; i < defaultTalePoints; i++) {
            SnakePoints snakePoints = new SnakePoints(startPositionX, pointSize);
            snakePointsList.add(snakePoints);
            startPositionX = startPositionX - (pointSize * 2); // Déplacer le serpent sur l'axe X
        }

        addPoint(); // Ajouter un point à manger
        moveSnake(); // Démarrer le mouvement du serpent
    }
    private void addPoint() {
        // Positionner aléatoirement le point à manger
        int surfaceWidth = surfaceView.getWidth() - (pointSize * 2);

        int surfaceHeight = surfaceView.getHeight() - (pointSize * 2);

        int randomXPosition = new Random().nextInt(surfaceWidth / pointSize);

        int randomYPosition = new Random().nextInt(surfaceHeight / pointSize);
        // Assurer que la position est un multiple de pointSize
        if (randomXPosition % 2 != 0) randomXPosition++;

        if (randomYPosition % 2 != 0) randomYPosition++;

        positionX = (pointSize * randomXPosition) + pointSize;

        positionY = (pointSize * randomYPosition) + pointSize;

    }

    private void moveSnake() {

        if (isPaused || snakePointsList.isEmpty()) return;

        // Vérifier si un timer existe déjà et l'annuler si nécessaire
        if (timer != null) {
            timer.cancel();
            timer.purge();  // Purger les anciennes tâches de timer
        }

        // Créer un nouveau Timer
        timer = new Timer();

        // Démarrer une nouvelle tâche de Timer
        timer.schedule(new TimerTask() {

            @Override
            public void run() {

                if (snakePointsList.isEmpty()) return;

                int headPositionX = snakePointsList.get(0).getPositionX();
                int headPositionY = snakePointsList.get(0).getPositionY();

                // Assurez-vous que les coordonnées sont multiples de pointSize
                headPositionX = (headPositionX / pointSize) * pointSize;
                headPositionY = (headPositionY / pointSize) * pointSize;

                // Si le serpent mange un point
                if (headPositionX == positionX && headPositionY == positionY) {
                    growSnake();
                    addPoint();
                }

                // Déplacer le serpent dans la direction spécifiée
                switch (movingPosition) {
                    case "right":
                        snakePointsList.get(0).setPositionX(headPositionX + (pointSize * 2));
                        snakePointsList.get(0).setPositionY(headPositionY);
                        break;
                    case "left":
                        snakePointsList.get(0).setPositionX(headPositionX - (pointSize * 2));
                        break;
                    case "top":
                        snakePointsList.get(0).setPositionY(headPositionY - (pointSize * 2));
                        break;
                    case "bottom":
                        snakePointsList.get(0).setPositionY(headPositionY + (pointSize * 2));
                        break;
                }

                // Vérifier si le jeu est terminé (collision)
                if (checkGameOver(headPositionX, headPositionY)) {

                    // Annuler le timer et le purger
                    timer.purge();
                    timer.cancel();

                    /// Lancer l'activité GameOverActivity avec le score
                    Intent intent = new Intent(MainActivity.this, GameOverActivity.class);
                    intent.putExtra("SCORE", score);  // Passer le score à l'activité Game Over
                    startActivity(intent);

                   // finish();

                } else {


                    // Dessiner le serpent sur le canvas
                    canvas = surfaceHolder.lockCanvas();

                    if (canvas != null) {
                        canvas.drawColor(Color.BLACK); // Réinitialiser l'écran

                        // Dessiner le point à manger avant de dessiner le serpent
                        canvas.drawCircle(positionX, positionY, pointSize, createPointColor());

                        // Dessiner la tête du serpent
                        canvas.drawCircle(snakePointsList.get(0).getPositionX(), snakePointsList.get(0).getPositionY(),
                                pointSize, createPointColor());

                        int headPositionXTemp = headPositionX;
                        int headPositionYTemp = headPositionY;

                        // Dessiner le reste du corps du serpent
                        for (int i = 1; i < snakePointsList.size(); i++) {
                            int tempX = snakePointsList.get(i).getPositionX();
                            int tempY = snakePointsList.get(i).getPositionY();

                            snakePointsList.get(i).setPositionX(headPositionXTemp);
                            snakePointsList.get(i).setPositionY(headPositionYTemp);

                            canvas.drawCircle(snakePointsList.get(i).getPositionX(), snakePointsList.get(i).getPositionY(),
                                    pointSize, createPointColor());

                            headPositionXTemp = tempX;
                            headPositionYTemp = tempY;
                        }

                        // Finaliser le dessin sur le canvas
                        surfaceHolder.unlockCanvasAndPost(canvas);
                    }
                }

            }

        }, 1000 - snakeSpeed, 1000 - snakeSpeed); // Utiliser la vitesse définie du serpent
    }

    private void growSnake() {
        SnakePoints snakePoints = new SnakePoints(0, 0);
        snakePointsList.add(snakePoints);
        score++;

        // Mettre à jour le score dans le thread principal
        runOnUiThread(() -> scoreTV.setText(String.valueOf(score)));

        // Récupération du meilleur score à partir du Cursor
        Cursor cursor = databaseHelper.getUserBestScore(1); // Remplacez "1" par l'ID réel de l'utilisateur
        int bestScore = 0; // Valeur par défaut si aucun résultat n'est trouvé

        if (cursor != null && cursor.moveToFirst()) {
            // Vérifier si la colonne existe avant d'y accéder
            int bestScoreIndex = cursor.getColumnIndex("best_score");

            if (bestScoreIndex >= 0) {
                // Si l'indice de la colonne est valide, on extrait la valeur
                bestScore = cursor.getInt(bestScoreIndex);
                Log.d("BestScoreActivity", String.valueOf(bestScore));
                Log.d("BestScoreActivity", "Colonne 'best_score' trouvable dans la base de données");
            } else {
                // Si la colonne n'est pas trouvée, on laisse la valeur de `bestScore` à 0
                Log.e("BestScoreActivity", "Colonne 'best_score' introuvable dans la base de données");
            }
            cursor.close(); // Fermer le cursor après l'utilisation
        }
        int userId = getUserId();
        // Comparaison et mise à jour du meilleur score
        if (score > bestScore) {
            Log.d("BestScoreActivity", String.valueOf(score));
            Log.d("BestScoreActivity", "Colonne 'best_score' trouvable dans la base de données");
            databaseHelper.addNewScore(userId, score); // Met à jour le meilleur score dans la base de données
        }

        if (userId != -1) { // Vérifie que l'ID utilisateur est valide
            addScore(userId, score);  // Utiliser l'ID de l'utilisateur et le score actuel
        } else {
            Log.e("MainActivity", "ID utilisateur non valide, score non ajouté.");
        }
    }

    private int getUserId() {
        SharedPreferences preferences = getSharedPreferences("userPrefs", MODE_PRIVATE);
        return preferences.getInt("userId", -1); // Retourne -1 si l'ID de l'utilisateur n'est pas trouvé
    }


    private boolean checkGameOver(int headPositionX, int headPositionY) {
// Vérifier si le serpent touche les bords ou se mord lui-même
        if (snakePointsList.get(0).getPositionX() < 0 || snakePointsList.get(0).getPositionY() < 0 ||
                snakePointsList.get(0).getPositionX() >= surfaceView.getWidth() ||
                snakePointsList.get(0).getPositionY() >= surfaceView.getHeight()){

            if (soundPool != null) {

                soundPool.play(gameOverSoundId, 1, 1, 0, 0, 1);

            }

            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.stop(); // Arrêter la musique lorsque le jeu est terminé
                mediaPlayer.release(); // Libérer le média si vous ne souhaitez pas le réutiliser
                mediaPlayer = null; // Mettre à null pour éviter les fuites de mémoire
            }

            return true;
        }

        for (int i = 1; i < snakePointsList.size(); i++) {

            if (headPositionX == snakePointsList.get(i).getPositionX() && headPositionY == snakePointsList.get(i).getPositionY()) {

                if (soundPool != null) {

                    soundPool.play(gameOverSoundId, 1, 1, 0, 0, 1);

                }

                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    mediaPlayer.stop(); // Arrêter la musique lorsque le jeu est terminé
                    mediaPlayer.release(); // Libérer le média si vous ne souhaitez pas le réutiliser
                    mediaPlayer = null; // Mettre à null pour éviter les fuites de mémoire
                }

                return true;
            }
        }

        return false;
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveGameState();
    }
    private void saveGameState() {
        SharedPreferences preferences = getSharedPreferences("gameState", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();

        editor.putInt("score", score);
        editor.putString("direction", movingPosition);
        editor.putInt("pointX", positionX);
        editor.putInt("pointY", positionY);
        editor.putInt("snakeSize", snakePointsList.size());

        for (int i = 0; i < snakePointsList.size(); i++) {
            editor.putInt("snakeX_" + i, snakePointsList.get(i).getPositionX());
            editor.putInt("snakeY_" + i, snakePointsList.get(i).getPositionY());
        }

        editor.apply();
    }

    private void pauseGame() {

        isPaused = true;

        if (timer != null) {

            timer.cancel();

        }

        if (mediaPlayer != null && mediaPlayer.isPlaying()) {

            mediaPlayer.pause(); // Met en pause la musique

        }

    }
    private void resumeGame() {

        isPaused = false;

        moveSnake();

        if (mediaPlayer != null) {

            mediaPlayer.start(); // Reprend la musique

        }

    }
    @Override
    protected void onResume() {
        super.onResume();
        if (isPaused) {
            resumeGame(); // ➕ Reprendre le jeu automatiquement
        }
    }

    private Paint createPointColor() {

        if (pointColor == null) {

            pointColor = new Paint();

            pointColor.setColor(Color.GREEN);

            pointColor.setStyle(Paint.Style.FILL);

            pointColor.setAntiAlias(true);

        }
        return pointColor;

    }
    public boolean addScore(int userId, int score) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("score", score);
        long result = db.insert("scores", null, values);

        if (result != -1) {
            Log.d("DEBUG", "Score ajouté avec succès : " + score + " pour user " + userId);
        } else {
            Log.d("DEBUG", "Échec de l'ajout du score");
        }

        db.close();
        return result != -1;
    }

}