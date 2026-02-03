package com.deepdefender.ai_detector;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.deepdefender.ai_detector.ListFiles.HistoryAdapter;
import com.deepdefender.ai_detector.ListFiles.HistoryModel;
import com.deepdefender.ai_detector.ListFiles.HistoryStorage;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerHistory;
    private LinearLayout emptyLayout;
    private Button btnAll, btnAI, btnReal;

    private HistoryAdapter adapter;
    private List<HistoryModel> fullList = new ArrayList<>();
    private List<HistoryModel> filteredList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        setupToolbar();
        initViews();
        setupRecyclerView();
        loadDummyData();
        updateUI();
        setupTabClicks();
    }

    // ---------------- Toolbar ----------------
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Detection History");
        }

        toolbar.setNavigationOnClickListener(v -> finish());
    }

    // ---------------- Views ----------------
    private void initViews() {
        recyclerHistory = findViewById(R.id.recyclerHistory);
        emptyLayout = findViewById(R.id.emptyLayout);

        btnAll = findViewById(R.id.btnAll);
        btnAI = findViewById(R.id.btnAI);
        btnReal = findViewById(R.id.btnReal);
    }

    // ---------------- RecyclerView ----------------
    private void setupRecyclerView() {
        recyclerHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoryAdapter(filteredList);
        recyclerHistory.setAdapter(adapter);
    }

    // ---------------- Dummy Data (Replace with DB later) ----------------
    private void loadDummyData() {
        fullList.clear();
        fullList.addAll(HistoryStorage.getAll());

        filteredList.clear();
        filteredList.addAll(fullList);
    }


    // ---------------- Tabs ----------------
    private void setupTabClicks() {

        btnAll.setOnClickListener(v -> {
            selectTab(btnAll);
            filteredList.clear();
            filteredList.addAll(fullList);
            adapter.notifyDataSetChanged();
            updateUI();
        });

        btnAI.setOnClickListener(v -> {
            selectTab(btnAI);
            filterByAI(true);
        });

        btnReal.setOnClickListener(v -> {
            selectTab(btnReal);
            filterByAI(false);
        });
    }

    private void filterByAI(boolean isAI) {
        filteredList.clear();
        for (HistoryModel model : fullList) {
            if (model.isAiGenerated() == isAI) {
                filteredList.add(model);
            }
        }
        adapter.notifyDataSetChanged();
        updateUI();
    }

    private void selectTab(Button selected) {
        btnAll.setBackgroundResource(R.drawable.bg_tab_unselected);
        btnAI.setBackgroundResource(R.drawable.bg_tab_unselected);
        btnReal.setBackgroundResource(R.drawable.bg_tab_unselected);

        btnAll.setTextColor(getColor(R.color.text_inactive));
        btnAI.setTextColor(getColor(R.color.text_inactive));
        btnReal.setTextColor(getColor(R.color.text_inactive));

        selected.setBackgroundResource(R.drawable.bg_tab_selected);
        selected.setTextColor(getColor(android.R.color.white));
    }

    // ---------------- Empty State ----------------
    private void updateUI() {
        if (filteredList.isEmpty()) {
            emptyLayout.setVisibility(View.VISIBLE);
            recyclerHistory.setVisibility(View.GONE);
        } else {
            emptyLayout.setVisibility(View.GONE);
            recyclerHistory.setVisibility(View.VISIBLE);
        }
    }

    // ---------------- Menu ----------------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_history, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        if (item.getItemId() == R.id.action_clear) {
            showClearDialog();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // ---------------- Clear History ----------------
    private void showClearDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Clear History")
                .setMessage("Are you sure you want to delete all detection history?")
                .setPositiveButton("Clear", (dialog, which) -> {
                    fullList.clear();
                    filteredList.clear();
                    adapter.notifyDataSetChanged();
                    updateUI();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
