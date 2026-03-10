package com.pakistan.loan.pages.home;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pakistan.loan.R;

public class NumberLoans extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_number_loans);

        Button information = findViewById(R.id.PaymentInformation);
        information.setOnClickListener(v -> {
            Intent intent = new Intent(NumberLoans.this, PaymentInformation.class);
            startActivity(intent);

        });
    }
}