package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.util.SessionManager;

public class AgeVerificationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_age_verification);

        SessionManager sessionManager = new SessionManager(this);

        Button btnConfirm = findViewById(R.id.btnConfirmAge);
        Button btnRefuse = findViewById(R.id.btnRefuseAge);
        View msgCard = findViewById(R.id.tvOrientationMsg);

        btnConfirm.setOnClickListener(v -> {
            sessionManager.setAgeVerified(true);
            startActivity(new Intent(AgeVerificationActivity.this, ConsentActivity.class));
            finish();
        });

        btnRefuse.setOnClickListener(v -> msgCard.setVisibility(View.VISIBLE));
    }
}
