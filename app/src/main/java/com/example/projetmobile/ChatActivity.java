package com.example.projetmobile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetmobile.adapter.ChatAdapter;
import com.example.projetmobile.model.ChatMessage;
import com.example.projetmobile.model.KbItem;
import com.example.projetmobile.util.DummyDataRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class ChatActivity extends AppCompatActivity {

    private List<ChatMessage> messageList;
    private ChatAdapter adapter;
    private LinearLayout layoutAlert;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        messageList = new ArrayList<>();
        layoutAlert = findViewById(R.id.layoutDistressAlert);

        // Initial welcome message from AI
        String now = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        messageList.add(new ChatMessage(
                UUID.randomUUID().toString(),
                "AI",
                "Bonjour 🎀 Je suis votre compagnon CHIFAA. Posez-moi vos questions sur le cancer du sein, les traitements ou le suivi. (Je réponds à partir de nos fiches médicales validées).",
                now,
                false
        ));

        RecyclerView rv = findViewById(R.id.rvChatMessages);
        EditText etMessage = findViewById(R.id.etChatMessage);
        Button btnSend = findViewById(R.id.btnSendMessage);
        Button btnEmergencyCall = findViewById(R.id.btnCallEmergency);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ChatAdapter(messageList);
        rv.setAdapter(adapter);

        btnEmergencyCall.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:+21671570000"));
            startActivity(callIntent);
        });

        btnSend.setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();
            if (text.isEmpty()) return;

            String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
            messageList.add(new ChatMessage(UUID.randomUUID().toString(), "User", text, time, false));
            adapter.notifyItemInserted(messageList.size() - 1);
            rv.smoothScrollToPosition(messageList.size() - 1);
            etMessage.setText("");

            processBotReply(text);
        });
    }

    private void processBotReply(String userQuery) {
        String lower = userQuery.toLowerCase();
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());

        // 1. Check Distress Keywords
        boolean isDistress = false;
        for (String keyword : DummyDataRepository.getDistressKeywords()) {
            if (lower.contains(keyword)) {
                isDistress = true;
                break;
            }
        }

        if (isDistress) {
            layoutAlert.setVisibility(View.VISIBLE);
            messageList.add(new ChatMessage(
                    UUID.randomUUID().toString(),
                    "AI",
                    "⚠️ J'ai détecté des mots exprimant une détresse importante. Vous n'êtes pas seule. Veuillez cliquer sur le bouton ci-dessus pour contacter immédiatement notre ligne d'assistance médicale.",
                    time,
                    true
            ));
        } else {
            // 2. Search in KB
            String matchReply = null;
            for (KbItem item : DummyDataRepository.getKbItems()) {
                if (lower.contains(item.getTopic().toLowerCase()) || lower.contains(item.getTitle().toLowerCase())) {
                    matchReply = "📌 [" + item.getTitle() + "]\n" + item.getContentText();
                    break;
                }
            }

            if (matchReply == null) {
                matchReply = "Je ne trouve pas de fiche médicale directement liée à votre question. Pour des conseils spécifiques ou des prescriptions, veuillez consulter votre équipe soignante ou notre annuaire de services.";
            }

            messageList.add(new ChatMessage(UUID.randomUUID().toString(), "AI", matchReply, time, false));
        }

        adapter.notifyItemInserted(messageList.size() - 1);
    }
}
