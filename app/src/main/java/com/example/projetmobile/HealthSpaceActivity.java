package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.model.HealthCheckin;
import com.example.projetmobile.model.HealthProfile;
import com.example.projetmobile.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class HealthSpaceActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private Spinner spinnerCancer, spinnerPhase, spinnerBand;
    private CheckBox cbFertility;
    private TextView tvHistoryText;
    private LinearLayout layoutContent;
    private TextView tvWarning;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_space);

        sessionManager = new SessionManager(this);

        tvWarning = findViewById(R.id.tvNoHealthConsentWarning);
        layoutContent = findViewById(R.id.layoutHealthContent);

        if (!sessionManager.hasConsentHealth()) {
            tvWarning.setVisibility(View.VISIBLE);
            layoutContent.setVisibility(View.GONE);
            return;
        }

        spinnerCancer = findViewById(R.id.spinnerCancerType);
        spinnerPhase = findViewById(R.id.spinnerCarePhase);
        spinnerBand = findViewById(R.id.spinnerDiagnosisBand);
        cbFertility = findViewById(R.id.cbFertilityInterest);
        tvHistoryText = findViewById(R.id.tvCheckinHistoryText);
        Button btnSave = findViewById(R.id.btnSaveProfile);
        Button btnNewCheckin = findViewById(R.id.btnNewCheckin);

        String[] cancerTypes = new String[]{"Breast", "Cervical", "Other", "Prefer not to say"};
        String[] carePhases = new String[]{"Screening", "Diagnosis", "Initial Treatment", "Surveillance", "Survivorship", "Palliative Care", "Prefer not to say"};
        String[] bands = new String[]{"<1 yr", "1–2 yrs", "3–5 yrs", ">5 yrs"};

        spinnerCancer.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, cancerTypes));
        spinnerPhase.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, carePhases));
        spinnerBand.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, bands));

        HealthProfile profile = sessionManager.getHealthProfile();
        if (profile != null) {
            cbFertility.setChecked(profile.isFertilityInfoInterest());
        }

        btnSave.setOnClickListener(v -> {
            HealthProfile p = new HealthProfile(
                    spinnerCancer.getSelectedItem().toString(),
                    spinnerPhase.getSelectedItem().toString(),
                    spinnerBand.getSelectedItem().toString(),
                    2023,
                    "Public hospital",
                    cbFertility.isChecked(),
                    new ArrayList<>()
            );
            sessionManager.saveHealthProfile(p);
            Toast.makeText(this, "Parcours de soin mis à jour avec succès.", Toast.LENGTH_SHORT).show();
        });

        btnNewCheckin.setOnClickListener(v ->
                startActivity(new Intent(HealthSpaceActivity.this, CheckinActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionManager != null && sessionManager.hasConsentHealth()) {
            loadCheckinHistory();
        }
    }

    private void loadCheckinHistory() {
        List<HealthCheckin> checkins = sessionManager.getHealthCheckins();
        if (checkins.isEmpty()) {
            tvHistoryText.setText("Aucun bilan d'effets secondaires enregistré pour le moment.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (HealthCheckin c : checkins) {
                sb.append("• ").append(c.getCheckinDate()).append(" : ")
                        .append(c.getSideEffects().toString()).append("\n");
            }
            tvHistoryText.setText(sb.toString());
        }
    }
}
