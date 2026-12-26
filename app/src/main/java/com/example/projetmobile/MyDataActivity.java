package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.model.User;
import com.example.projetmobile.util.SessionManager;
import com.google.gson.GsonBuilder;

public class MyDataActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_data);

        SessionManager sessionManager = new SessionManager(this);

        Switch switchService = findViewById(R.id.switchMyServiceConsent);
        Switch switchHealth = findViewById(R.id.switchMyHealthConsent);
        Switch switchSurvey = findViewById(R.id.switchMySurveyConsent);

        Button btnExport = findViewById(R.id.btnExportData);
        Button btnDelete = findViewById(R.id.btnDeleteAccount);

        switchService.setChecked(sessionManager.hasConsentService());
        switchHealth.setChecked(sessionManager.hasConsentHealth());
        switchSurvey.setChecked(sessionManager.hasConsentSurvey());

        switchService.setOnCheckedChangeListener((btn, isChecked) -> {
            sessionManager.setConsentService(isChecked);
            Toast.makeText(this, "Consentement utilisation mis à jour.", Toast.LENGTH_SHORT).show();
        });

        switchHealth.setOnCheckedChangeListener((btn, isChecked) -> {
            sessionManager.setConsentHealth(isChecked);
            Toast.makeText(this, "Consentement santé mis à jour.", Toast.LENGTH_SHORT).show();
        });

        switchSurvey.setOnCheckedChangeListener((btn, isChecked) -> {
            sessionManager.setConsentSurvey(isChecked);
            Toast.makeText(this, "Consentement enquête mis à jour.", Toast.LENGTH_SHORT).show();
        });

        btnExport.setOnClickListener(v -> {
            User user = sessionManager.getUser();
            if (user != null) {
                String jsonExport = new GsonBuilder().setPrettyPrinting().create().toJson(user);
                new AlertDialog.Builder(this)
                        .setTitle("📥 Exportation de vos données (JSON)")
                        .setMessage(jsonExport)
                        .setPositiveButton("Fermer", null)
                        .show();
            }
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("🗑️ Supprimer mon compte")
                    .setMessage("Êtes-vous sûre de vouloir supprimer votre compte ? Vos données personnelles seront supprimées définitivement conformément aux règles de protection des données.")
                    .setPositiveButton("Oui, supprimer", (dialog, which) -> {
                        sessionManager.clearSession();
                        Toast.makeText(this, "Compte supprimé avec succès.", Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(MyDataActivity.this, SplashActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });
    }
}
