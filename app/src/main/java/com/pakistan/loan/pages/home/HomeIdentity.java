package com.pakistan.loan.pages.home;

import android.os.Bundle;
import android.content.Intent;
import android.widget.ImageView;
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.R;

public class HomeIdentity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.fragment_home_identity);
        ImageView btnFinish = findViewById(R.id.btn_finish);
        btnFinish.setOnClickListener(v -> {
            finish(); // 关闭当前页面，返回上一个页面
        });
        Button information = findViewById(R.id.information);
        information.setOnClickListener(v -> {
            Intent intent = new Intent(HomeIdentity.this, Information.class);
            startActivity(intent);

        });

    }
}