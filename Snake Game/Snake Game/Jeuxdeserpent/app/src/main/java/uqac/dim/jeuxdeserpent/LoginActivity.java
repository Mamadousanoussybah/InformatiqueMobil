package uqac.dim.jeuxdeserpent;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText editTextEmail;
    private EditText editTextPassword;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Vérifier si l'utilisateur est déjà connecté
        checkUserLogin();

        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        dbHelper = new DatabaseHelper(this); // Initialisation de la base de données
    }

    // Vérifier si l'utilisateur est déjà connecté
    private void checkUserLogin() {
        SharedPreferences preferences = getSharedPreferences("userPrefs", MODE_PRIVATE);
        int userId = preferences.getInt("userId", -1);  // Récupère l'ID de l'utilisateur, -1 si aucun utilisateur n'est connecté
        if (userId != -1) {
            // L'utilisateur est déjà connecté, on redirige vers l'activité suivante
            Intent intent = new Intent(LoginActivity.this, DifficultyActivity.class);
            startActivity(intent);
            finish();  // Ferme la page de connexion
        }
    }

    // Méthode de connexion
    public void login(View view) {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (email.isEmpty()) {
            editTextEmail.setError("Veuillez entrer votre e-mail");
            return;
        }
        if (password.isEmpty()) {
            editTextPassword.setError("Veuillez entrer votre mot de passe");
            return;
        }

        // Vérifier si l'utilisateur existe dans la base de données
        boolean userExists = dbHelper.checkUser(email, password);

        if (userExists) {
            int userId = dbHelper.getUserId(email, password);  // Récupère l'ID de l'utilisateur
            saveUserId(userId);

            Toast.makeText(this, "Connexion réussie", Toast.LENGTH_SHORT).show();

            // Passer à l'activité de sélection de la difficulté
            Intent intent = new Intent(LoginActivity.this, DifficultyActivity.class);
            startActivity(intent);
            finish();  // Ferme la page de connexion après la redirection
        } else {
            Toast.makeText(this, "Email ou mot de passe incorrect", Toast.LENGTH_SHORT).show();
        }
    }

    // Méthode d'inscription
    public void register(View view) {
        startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
    }

    // Sauvegarder l'ID de l'utilisateur dans les SharedPreferences
    private void saveUserId(int userId) {
        SharedPreferences preferences = getSharedPreferences("userPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putInt("userId", userId); // Sauvegarder l'ID de l'utilisateur
        editor.apply();
    }
    // Méthode pour gérer le bouton "Mot de passe oublié"



}
