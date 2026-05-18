package com.example.studyflow.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studyflow.MainActivity;
import com.example.studyflow.R;
import com.google.android.gms.auth.api.signin.*;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText edtEmail, edtPassword;
    private Button btnLogin, btnGoogle, btnRegister;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private GoogleSignInClient googleSignInClient;

    private static final int RC_SIGN_IN = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        initViews();

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // ===== GOOGLE SIGN IN =====

        GoogleSignInOptions gso =
                new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestIdToken(getString(R.string.default_web_client_id))
                        .requestEmail()
                        .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        // ===== LOGIN EMAIL =====

        btnLogin.setOnClickListener(v -> loginUser());

        // ===== LOGIN GOOGLE =====

        btnGoogle.setOnClickListener(v -> signInWithGoogle());

        // ===== GO REGISTER =====

        btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void initViews() {

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);

        btnLogin = findViewById(R.id.btnLogin);
        btnGoogle = findViewById(R.id.btnGoogle);

        btnRegister = findViewById(R.id.btnRegister);
    }

    // =========================================================
    // EMAIL LOGIN
    // =========================================================

    private void loginUser() {

        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (email.isEmpty()) {
            edtEmail.setError("Nhập email");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Email không hợp lệ");
            return;
        }

        if (password.isEmpty()) {
            edtPassword.setError("Nhập mật khẩu");
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        Toast.makeText(this,
                                "Đăng nhập thành công",
                                Toast.LENGTH_SHORT).show();

                        goToMain();

                    } else {

                        Toast.makeText(this,
                                task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // =========================================================
    // GOOGLE LOGIN
    // =========================================================

    private void signInWithGoogle() {

        Intent signInIntent = googleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    protected void onActivityResult(int requestCode,
                                    int resultCode,
                                    Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {

            Task<GoogleSignInAccount> task =
                    GoogleSignIn.getSignedInAccountFromIntent(data);

            try {

                GoogleSignInAccount account =
                        task.getResult(ApiException.class);

                firebaseAuthWithGoogle(account.getIdToken());

            } catch (ApiException e) {

                Toast.makeText(this,
                        e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {

        AuthCredential credential =
                GoogleAuthProvider.getCredential(idToken, null);

        auth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser firebaseUser =
                                auth.getCurrentUser();

                        saveGoogleUser(firebaseUser);

                    } else {

                        Toast.makeText(this,
                                "Google login failed",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveGoogleUser(FirebaseUser firebaseUser) {

        String userId = firebaseUser.getUid();

        Map<String, Object> userMap = new HashMap<>();

        userMap.put("userId", userId);
        userMap.put("email", firebaseUser.getEmail());
        userMap.put("fullName", firebaseUser.getDisplayName());
        userMap.put("avatarUrl",
                firebaseUser.getPhotoUrl() != null
                        ? firebaseUser.getPhotoUrl().toString()
                        : "");

        userMap.put("dob", "");
        userMap.put("male", "");
        userMap.put("loginProvider", "google");
        userMap.put("online", true);
        userMap.put("createAt", System.currentTimeMillis());

        db.collection("users")
                .document(userId)
                .set(userMap)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(this,
                            "Đăng nhập Google thành công",
                            Toast.LENGTH_SHORT).show();

                    goToMain();
                });
    }

    // =========================================================

    private void goToMain() {

        Intent intent =
                new Intent(LoginActivity.this,
                        MainActivity.class);

        startActivity(intent);

        finish();
    }
}