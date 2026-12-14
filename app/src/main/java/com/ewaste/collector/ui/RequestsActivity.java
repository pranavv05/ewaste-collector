package com.ewaste.collector.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ewaste.collector.R;
import com.ewaste.collector.data.AppDatabase;
import com.ewaste.collector.data.RequestDetail;
import com.ewaste.collector.util.AppExecutors;
import com.ewaste.collector.util.SessionManager;
import com.ewaste.collector.util.StatusFlow;

import java.util.ArrayList;
import java.util.List;

/** Shows all pickup requests of the user and lets them track / cancel them. */
public class RequestsActivity extends AppCompatActivity {

    private AppDatabase db;
    private SessionManager session;
    private RequestAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_requests);
        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);
        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView rv = findViewById(R.id.rvRequests);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestAdapter(new RequestAdapter.Listener() {
            @Override
            public void onCancel(RequestDetail r) {
                changeStatus(r.requestId, StatusFlow.CANCELLED);
            }

            @Override
            public void onAdvance(RequestDetail r) {
                String next = StatusFlow.next(r.status);
                if (next != null) {
                    changeStatus(r.requestId, next);
                }
            }
        });
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void changeStatus(long requestId, String status) {
        AppExecutors.io(() -> {
            db.requestDao().updateStatus(requestId, status);
            AppExecutors.main(this::load);
        });
    }

    private void load() {
        long userId = session.getUserId();
        AppExecutors.io(() -> {
            List<RequestDetail> rows = db.requestDao().getDetailsByUser(userId);
            AppExecutors.main(() -> {
                adapter.submit(new ArrayList<>(rows));
                tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }
}
