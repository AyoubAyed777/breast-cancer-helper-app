package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.model.User;
import com.example.projetmobile.util.SessionManager;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SessionManager sessionManager = new SessionManager(this);
        User user = sessionManager.getUser();

        TextView tvPid = findViewById(R.id.tvUserPidInfo);

        if (user != null) {
            String prefix = getResources().getString(R.string.main_id_prefix);
            tvPid.setText(prefix + user.getUserPid());
        }

        findViewById(R.id.cardHealthSpace).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HealthSpaceActivity.class)));

        findViewById(R.id.cardKb).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, KbListActivity.class)));

        findViewById(R.id.cardChat).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ChatActivity.class)));

        findViewById(R.id.cardDirectory).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, DirectoryActivity.class)));

        findViewById(R.id.cardMyData).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MyDataActivity.class)));

        findViewById(R.id.cardGame).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, GameModuleActivity.class)));

        findViewById(R.id.cardSurvey).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SurveyActivity.class)));
    }
}
