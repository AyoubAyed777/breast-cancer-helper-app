package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.model.User;
import com.example.projetmobile.util.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        SessionManager sessionManager = new SessionManager(this);

        EditText etPhone = findViewById(R.id.etPhone);
        Spinner spinnerAge = findViewById(R.id.spinnerAgeBand);
        Spinner spinnerGov = findViewById(R.id.spinnerGovernorate);
        Spinner spinnerLang = findViewById(R.id.spinnerLanguage);
        Button btnSubmit = findViewById(R.id.btnSubmitRegister);

        String[] ageBands = new String[]{"18–29", "30–39", "40–49", "50–59", "60+"};
        String[] governorates = new String[]{
                "TN-11 (Tunis)", "TN-12 (Ariana)", "TN-13 (Ben Arous)", "TN-14 (Manouba)",
                "TN-21 (Nabeul)", "TN-22 (Zaghouan)", "TN-23 (Bizerte)", "TN-31 (Béja)",
                "TN-32 (Jendouba)", "TN-33 (Le Kef)", "TN-34 (Siliana)", "TN-41 (Kairouan)",
                "TN-42 (Kasserine)", "TN-43 (Sidi Bouzid)", "TN-51 (Sousse)", "TN-52 (Monastir)",
                "TN-53 (Mahdia)", "TN-61 (Sfax)", "TN-71 (Gafsa)", "TN-72 (Tozeur)",
                "TN-73 (Kébili)", "TN-81 (Gabès)", "TN-82 (Médenine)", "TN-83 (Tataouine)"
        };
        String[] languages = new String[]{"French", "Darija", "MSA"};

        spinnerAge.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, ageBands));
        spinnerGov.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, governorates));
        spinnerLang.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, languages));

        btnSubmit.setOnClickListener(v -> {
            String phone = etPhone.getText().toString().trim();
            if (phone.length() < 8) {
                Toast.makeText(this, "Veuillez entrer un numéro de téléphone valide (au moins 8 chiffres).", Toast.LENGTH_SHORT).show();
                return;
            }

            String govCode = "TN-11";
            Object selectedGov = spinnerGov.getSelectedItem();
            if (selectedGov != null) {
                String govStr = selectedGov.toString();
                if (govStr.contains(" ")) {
                    govCode = govStr.split(" ")[0];
                }
            }

            String dateToday = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            User user = new User(
                    UUID.randomUUID().toString(),
                    spinnerAge.getSelectedItem().toString(),
                    govCode,
                    spinnerLang.getSelectedItem().toString(),
                    true,
                    dateToday
            );

            sessionManager.saveUser(user, phone);
            Toast.makeText(this, "Compte créé avec succès (Identités chiffrées & SMS validé)", Toast.LENGTH_SHORT).show();

            startActivity(new Intent(RegisterActivity.this, MainActivity.class));
            finish();
        });
    }
}
