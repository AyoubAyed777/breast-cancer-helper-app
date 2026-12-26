package com.example.projetmobile;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.model.KbItem;

public class KbDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kb_detail);

        KbItem item = (KbItem) getIntent().getSerializableExtra("kb_item");
        if (item != null) {
            TextView tvTitle = findViewById(R.id.tvDetailTitle);
            TextView tvTopic = findViewById(R.id.tvDetailTopic);
            TextView tvSource = findViewById(R.id.tvDetailSource);
            TextView tvContent = findViewById(R.id.tvDetailContent);

            tvTitle.setText(item.getTitle());
            tvTopic.setText("Sujet : " + item.getTopic());
            tvSource.setText("Source : " + item.getSourceReference() + " | Reu le : " + item.getReviewDate());
            tvContent.setText(item.getContentText());
        }
    }
}
