package com.example.studyflow.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studyflow.R;
import com.example.studyflow.data.model.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Objects;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText edtFullName;
    private TextInputEditText edtEmail;
    private TextInputEditText edtPassword;
    private TextInputEditText edtConfirmPassword;
    private Button btnRegister,btnLogin;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.act_register);

        initViews();

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnRegister.setOnClickListener(v -> registerUser());
        btnLogin.setOnClickListener(v->{
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void initViews() {

        edtFullName = findViewById(R.id.edtFullName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        btnLogin = findViewById(R.id.btnLogin);
    }

    private void registerUser() {

        String fullName = Objects.requireNonNull(edtFullName.getText()).toString().trim();
        String email = Objects.requireNonNull(edtEmail.getText()).toString().trim();
        String password = Objects.requireNonNull(edtPassword.getText()).toString().trim();
        String confirmPassword = Objects.requireNonNull(edtConfirmPassword.getText()).toString().trim();

        // ===== VALIDATE FULL NAME =====

        if (fullName.isEmpty()) {
            edtFullName.setError("Vui lòng nhập họ tên");
            edtFullName.requestFocus();
            return;
        }

        // ===== VALIDATE EMAIL =====

        if (email.isEmpty()) {
            edtEmail.setError("Vui lòng nhập email");
            edtEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Email không hợp lệ");
            edtEmail.requestFocus();
            return;
        }

        // ===== PASSWORD =====

        if (password.isEmpty()) {
            edtPassword.setError("Vui lòng nhập mật khẩu");
            edtPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            edtPassword.setError("Mật khẩu tối thiểu 6 ký tự");
            edtPassword.requestFocus();
            return;
        }

        // ===== CONFIRM PASSWORD =====

        if (confirmPassword.isEmpty()) {
            edtConfirmPassword.setError("Vui lòng xác nhận mật khẩu");
            edtConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            edtConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            edtConfirmPassword.requestFocus();
            return;
        }

        // ===== LOADING =====

        btnRegister.setEnabled(false);
        btnRegister.setText("Đang đăng ký...");

        // ===== CREATE ACCOUNT =====

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {

                        if (task.isSuccessful()) {

                            assert auth.getCurrentUser() != null;
                            String userId = auth.getCurrentUser().getUid();

                            User user = new User(
                                    userId,
                                    email,
                                    fullName,
                                    "",
                                    "",
                                    "",
                                    "email",
                                    true,
                                    System.currentTimeMillis()
                            );

                            saveUserToFirestore(user);

                        } else {

                            btnRegister.setEnabled(true);
                            btnRegister.setText("Đăng ký");

                            if (task.getException() instanceof FirebaseAuthUserCollisionException) {

                                edtEmail.setError("Email đã tồn tại");
                                edtEmail.requestFocus();

                            } else {

                                Toast.makeText(RegisterActivity.this,
                                        task.getException().getMessage(),
                                        Toast.LENGTH_LONG).show();
                            }
                        }
                    }
                });
    }

    private void saveUserToFirestore(User user) {

        db.collection("users")
                .document(user.getUserId())
                .set(user)
                .addOnSuccessListener(unused -> {

                    btnRegister.setEnabled(true);
                    btnRegister.setText("Đăng ký");

                    Toast.makeText(RegisterActivity.this,
                            "Đăng ký thành công",
                            Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {

                    btnRegister.setEnabled(true);
                    btnRegister.setText("Đăng ký");

                    Toast.makeText(RegisterActivity.this,
                            e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}