package uqac.dim.jeuxdeserpent;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "users.db";
    private static final int DATABASE_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);

    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE_USERS = "CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT, " +
                "email TEXT, " +
                "password TEXT)";
        db.execSQL(CREATE_TABLE_USERS);

        String CREATE_TABLE_SCORES = "CREATE TABLE scores (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "score INTEGER, " +
                "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)";
        db.execSQL(CREATE_TABLE_SCORES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS scores");
        onCreate(db);
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM users WHERE email = ? AND password = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email, password});

        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        db.close();
        return exists;
    }
    public int getUserId(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Récupère l'ID de l'utilisateur à partir de l'email et du mot de passe
        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE email = ? AND password = ?", new String[]{email, password});

        if (cursor.moveToFirst())
 {
            // Vérifie que la colonne 'id' existe
            int columnIndex = cursor.getColumnIndex("id");
            if (columnIndex != -1) {
                // Si la colonne existe, on récupère l'ID
                int userId = cursor.getInt(columnIndex);
                cursor.close();
                return userId;
            } else {
                // Si la colonne n'existe pas, retourne une erreur ou une valeur par défaut
                cursor.close();
                return -1;
            }
        }

        cursor.close();
        return -1; // Retourne -1 si l'utilisateur n'est pas trouvé
    }

    public Cursor getUserScores(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT score FROM scores WHERE user_id = ? ORDER BY score DESC";
        return db.rawQuery(query, new String[]{String.valueOf(userId)});
    }


    // Correction : Retourne un Cursor au lieu d'un int
    public Cursor getUserBestScore(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT MAX(score) AS best_score FROM scores WHERE user_id = ?";
        return db.rawQuery(query, new String[]{String.valueOf(userId)});
    }


    public void addNewScore(int userId, int score) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("score", score);
        db.insert("scores", null, values);
        db.close();
    }



    public void resetUserScores(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("scores", "user_id = ?", new String[]{String.valueOf(userId)});
        db.close();
        Log.d("Database", "Scores de l'utilisateur " + userId + " supprimés.");
    }

}