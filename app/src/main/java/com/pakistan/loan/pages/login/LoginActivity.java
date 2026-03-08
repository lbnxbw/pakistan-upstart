package com.pakistan.loan.pages.login;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pakistan.loan.R;
import com.pakistan.loan.databinding.ActivityLoginBinding;
import com.pakistan.loan.utils.MyToast;

public class LoginActivity extends AppCompatActivity {

    ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnRegister.setOnClickListener(view -> {
            Intent intent = new Intent(binding.btnRegister.getContext(), RegisterActivity.class);
            startActivity(intent);
        });

        binding.btnForgot.setOnClickListener(view -> {
            Intent intent = new Intent(binding.btnForgot.getContext(), ForgotActivity.class);
            startActivity(intent);
        });
    }


}