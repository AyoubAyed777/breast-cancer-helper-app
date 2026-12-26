package com.example.projetmobile;

import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class GameModuleActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        RadioGroup rg = findViewById(R.id.rgQuizOptions);
        Button btnSubmit = findViewById(R.id.btnSubmitQuiz);
        TextView tvResult = findViewById(R.id.tvQuizResult);

        btnSubmit.setOnClickListener(v -> {
            int selectedId = rg.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Veuillez sélectionner une réponse.", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton rb = findViewById(selectedId);
            if (rb.getId() == R.id.rbOpt1) {
                tvResult.setText("🎉 Excellent ! Réponse correcte (Score : 100/100).\nExplication : Le dépistage précoce permet une prise en charge rapide et augmente considérablement les chances de guérison.");
            } else {
                tvResult.setText("❌ Réponse incorrecte (Score : 0/100).\nExplication : Au contraire, le dépistage précoce est la mesure la plus efficace pour détecter et traiter le cancer du sein à un stade précoce.");
            }
        });
    }
}
