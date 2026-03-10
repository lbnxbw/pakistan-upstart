package com.pakistan.loan.pages.home;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.R;
import com.pakistan.loan.databinding.ActivityHomeIdentityBinding;

public class Information extends AppCompatActivity {



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_home_information);


//        Button information = findViewById(R.id.GoLoan);
//        information.setOnClickListener(v -> {
//            Intent intent = new Intent(Information.this, NumberLoans.class);
//            startActivity(intent);
//
//        });
    }
}