package com.example.projetmobile;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.util.SessionManager;

public class SurveyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_survey);

        SessionManager sessionManager = new SessionManager(this);

        TextView tvWarning = findViewById(R.id.tvNoSurveyConsentWarning);
        LinearLayout layoutContent = findViewById(R.id.layoutSurveyContent);

        if (!sessionManager.hasConsentSurvey()) {
            tvWarning.setVisibility(View.VISIBLE);
            layoutContent.setVisibility(View.GONE);
            return;
        }

        Spinner spinnerSat = findViewById(R.id.spinnerSatisfaction);
        String[] scores = new String[]{"5 - Très satisfait(e)", "4 - Satisfait(e)", "3 - Neutre", "2 - Insatisfait(e)", "1 - Très insatisfait(e)"};
        spinnerSat.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, scores));

        Button btnSubmit = findViewById(R.id.btnSubmitSurvey);
        btnSubmit.setOnClickListener(v -> {
            Toast.makeText(this, "Merci pour votre participation à l'enquête !", Toast.LENGTH_LONG).show();
            finish();
        });
    }
}
