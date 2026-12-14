package com.ewaste.collector.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ewaste.collector.R;
import com.ewaste.collector.data.AppDatabase;
import com.ewaste.collector.data.ItemWithRequestCount;
import com.ewaste.collector.util.AppExecutors;
import com.ewaste.collector.util.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/** Dashboard: lists the user's registered e-waste items. */
public class HomeActivity extends AppCompatActivity {

    private SessionManager session;
    private AppDatabase db;
    private ItemAdapter adapter;
    private TextView tvSummary;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            goToLogin();
            return;
        }
        setContentView(R.layout.activity_home);
        db = AppDatabase.getInstance(this);

        TextView tvGreeting = findViewById(R.id.tvGreeting);
        tvSummary = findViewById(R.id.tvSummary);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvGreeting.setText("Hello, " + session.getUserName());

        RecyclerView rv = findViewById(R.id.rvItems);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ItemAdapter(new ItemAdapter.Listener() {
            @Override
            public void onRequestPickup(ItemWithRequestCount row) {
                Intent i = new Intent(HomeActivity.this, RequestPickupActivity.class);
                i.putExtra(RequestPickupActivity.EXTRA_ITEM_ID, row.item.id);
                startActivity(i);
            }

            @Override
            public void onDelete(ItemWithRequestCount row) {
                confirmDelete(row);
            }
        });
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> startActivity(new Intent(this, AddEWasteActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session.isLoggedIn() && db != null) {
            loadItems();
        }
    }

    private void loadItems() {
        long userId = session.getUserId();
        AppExecutors.io(() -> {
            List<ItemWithRequestCount> rows = db.itemDao().getByUserWithRequestCount(userId);
            AppExecutors.main(() -> {
                adapter.submit(new ArrayList<>(rows));
                int pending = 0;
                for (ItemWithRequestCount r : rows) {
                    if (r.activeRequests > 0) {
                        pending++;
                    }
                }
                tvSummary.setText(rows.size() + " item(s) registered, "
                        + pending + " with an active pickup request");
                tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }

    private void confirmDelete(ItemWithRequestCount row) {
        new AlertDialog.Builder(this)
                .setTitle("Delete item?")
                .setMessage("\"" + row.item.name + "\" and its pickup requests will be removed.")
                .setPositiveButton("Delete", (d, w) -> AppExecutors.io(() -> {
                    db.itemDao().deleteById(row.item.id);
                    AppExecutors.main(this::loadItems);
                }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_requests) {
            startActivity(new Intent(this, RequestsActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            session.logout();
            goToLogin();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void goToLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
