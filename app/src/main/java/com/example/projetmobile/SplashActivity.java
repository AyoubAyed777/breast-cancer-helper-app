package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.util.SessionManager;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager sessionManager = new SessionManager(this);

            if (!sessionManager.isAgeVerified()) {
                startActivity(new Intent(SplashActivity.this, AgeVerificationActivity.class));
            } else if (!sessionManager.isRegistered()) {
                startActivity(new Intent(SplashActivity.this, ConsentActivity.class));
            } else {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            }
            finish();
        }, 1500);
    }
}
