package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.util.SessionManager;

public class ConsentActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consent);

        SessionManager sessionManager = new SessionManager(this);

        Switch switchService = findViewById(R.id.switchConsentService);
        Switch switchHealth = findViewById(R.id.switchConsentHealth);
        Switch switchSurvey = findViewById(R.id.switchConsentSurvey);
        Button btnContinue = findViewById(R.id.btnContinueConsent);

        btnContinue.setOnClickListener(v -> {
            if (!switchService.isChecked()) {
                Toast.makeText(this, "Le consentement à l'utilisation du service est obligatoire.", Toast.LENGTH_LONG).show();
                return;
            }

            sessionManager.setConsentService(switchService.isChecked());
            sessionManager.setConsentHealth(switchHealth.isChecked());
            sessionManager.setConsentSurvey(switchSurvey.isChecked());

            startActivity(new Intent(ConsentActivity.this, RegisterActivity.class));
            finish();
        });
    }
}
