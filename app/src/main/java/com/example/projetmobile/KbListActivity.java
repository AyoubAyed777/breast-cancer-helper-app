package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetmobile.adapter.KbAdapter;
import com.example.projetmobile.model.KbItem;
import com.example.projetmobile.util.DummyDataRepository;

import java.util.ArrayList;
import java.util.List;

public class KbListActivity extends AppCompatActivity {

    private List<KbItem> allItems;
    private List<KbItem> filteredList;
    private KbAdapter adapter;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kb_list);

        allItems = DummyDataRepository.getKbItems();
        filteredList = new ArrayList<>(allItems);

        EditText etSearch = findViewById(R.id.etSearchKb);
        RecyclerView rv = findViewById(R.id.rvKbItems);
        tvEmptyState = findViewById(R.id.tvKbEmptyState);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new KbAdapter(filteredList, item -> {
            Intent intent = new Intent(KbListActivity.this, KbDetailActivity.class);
            intent.putExtra("kb_item", item);
            startActivity(intent);
        });
        rv.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterItems(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterItems(String query) {
        filteredList.clear();
        if (query.trim().isEmpty()) {
            filteredList.addAll(allItems);
        } else {
            String lower = query.toLowerCase().trim();
            for (KbItem item : allItems) {
                if (item.getTitle().toLowerCase().contains(lower) ||
                    item.getContentText().toLowerCase().contains(lower) ||
                    item.getTopic().toLowerCase().contains(lower)) {
                    filteredList.add(item);
                }
            }
        }
        tvEmptyState.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.notifyDataSetChanged();
    }
}
