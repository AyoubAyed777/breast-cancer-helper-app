package com.example.projetmobile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetmobile.adapter.OrganisationAdapter;
import com.example.projetmobile.model.Organisation;
import com.example.projetmobile.util.DummyDataRepository;

import java.util.ArrayList;
import java.util.List;

public class DirectoryActivity extends AppCompatActivity {

    private List<Organisation> allOrgs;
    private List<Organisation> filteredOrgs;
    private OrganisationAdapter adapter;
    private Spinner spinnerGov, spinnerType;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_directory);

        allOrgs = DummyDataRepository.getOrganisations();
        filteredOrgs = new ArrayList<>(allOrgs);

        spinnerGov = findViewById(R.id.spinnerFilterGov);
        spinnerType = findViewById(R.id.spinnerFilterType);
        RecyclerView rv = findViewById(R.id.rvOrganisations);
        tvEmptyState = findViewById(R.id.tvDirectoryEmptyState);

        String[] govs = new String[]{"Tous gouvernorats", "TN-11", "TN-31", "TN-51", "TN-61"};
        String[] types = new String[]{"Tous types", "Oncologie", "Psychologique", "Pairs / Soutien", "Aide CNAM"};

        spinnerGov.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, govs));
        spinnerType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrganisationAdapter(filteredOrgs, org -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + org.getContactPhone()));
            startActivity(callIntent);
        });
        rv.setAdapter(adapter);

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spinnerGov.setOnItemSelectedListener(filterListener);
        spinnerType.setOnItemSelectedListener(filterListener);
    }

    private void applyFilter() {
        String selGov = spinnerGov.getSelectedItem().toString();
        String selType = spinnerType.getSelectedItem().toString();

        filteredOrgs.clear();
        for (Organisation org : allOrgs) {
            boolean matchGov = selGov.startsWith("Tous") || org.getGovernorate().equalsIgnoreCase(selGov);
            boolean matchType = selType.startsWith("Tous") || org.getServiceType().equalsIgnoreCase(selType);

            if (matchGov && matchType) {
                filteredOrgs.add(org);
            }
        }
        if (tvEmptyState != null) {
            tvEmptyState.setVisibility(filteredOrgs.isEmpty() ? View.VISIBLE : View.GONE);
        }
        adapter.notifyDataSetChanged();
    }
}
