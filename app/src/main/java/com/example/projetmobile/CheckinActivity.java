package com.example.projetmobile;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.model.HealthCheckin;
import com.example.projetmobile.util.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class CheckinActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkin);

        SessionManager sessionManager = new SessionManager(this);

        CheckBox cbFatigue = findViewById(R.id.cbFatigue);
        CheckBox cbNausea = findViewById(R.id.cbNausea);
        CheckBox cbPain = findViewById(R.id.cbPain);
        CheckBox cbHairLoss = findViewById(R.id.cbHairLoss);
        CheckBox cbNeuropathy = findViewById(R.id.cbNeuropathy);
        CheckBox cbInsomnia = findViewById(R.id.cbInsomnia);
        CheckBox cbAnxiety = findViewById(R.id.cbAnxiety);

        Button btnSave = findViewById(R.id.btnSaveCheckin);

        btnSave.setOnClickListener(v -> {
            List<String> selectedEffects = new ArrayList<>();
            if (cbFatigue.isChecked()) selectedEffects.add("Fatigue");
            if (cbNausea.isChecked()) selectedEffects.add("Nausées");
            if (cbPain.isChecked()) selectedEffects.add("Douleurs");
            if (cbHairLoss.isChecked()) selectedEffects.add("Alopécie");
            if (cbNeuropathy.isChecked()) selectedEffects.add("Névralgie");
            if (cbInsomnia.isChecked()) selectedEffects.add("Insomnie");
            if (cbAnxiety.isChecked()) selectedEffects.add("Anxiété");

            if (selectedEffects.isEmpty()) {
                Toast.makeText(this, "Veuillez cocher au moins un symptôme ou effet secondaire.", Toast.LENGTH_SHORT).show();
                return;
            }

            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            HealthCheckin checkin = new HealthCheckin(UUID.randomUUID().toString(), today, selectedEffects);

            sessionManager.addHealthCheckin(checkin);
            Toast.makeText(this, "Bilan enregistré avec succès.", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
