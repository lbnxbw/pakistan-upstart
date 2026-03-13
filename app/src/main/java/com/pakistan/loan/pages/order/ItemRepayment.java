package com.pakistan.loan.pages.order;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.R;
import com.pakistan.loan.databinding.ActivityItemRepaymentBinding;
import com.pakistan.loan.databinding.ActivityMyRepaymentBinding;

public class ItemRepayment extends AppCompatActivity {

    private LinearLayout details;
    private ActivityItemRepaymentBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_item_repayment);

//        details = findViewById(R.id.details);
        binding = ActivityItemRepaymentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
//        binding.details.setOnClickListener(v -> {
//            Log.d("123123123", "onCreate: ");
//            Intent intent = new Intent(ItemRepayment.this, BillDetails.class);
//            startActivity(intent);
//        });
    }
}