package com.ewaste.collector.ui;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ewaste.collector.R;
import com.ewaste.collector.data.AppDatabase;
import com.ewaste.collector.data.EWasteItem;
import com.ewaste.collector.data.PickupRequest;
import com.ewaste.collector.data.User;
import com.ewaste.collector.util.AppExecutors;
import com.ewaste.collector.util.Options;
import com.ewaste.collector.util.SessionManager;
import com.ewaste.collector.util.StatusFlow;
import com.ewaste.collector.util.Validator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Locale;

/** Collects pickup details for one registered item and creates a pickup request. */
public class RequestPickupActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM_ID = "item_id";

    private long itemId;
    private AppDatabase db;
    private SessionManager session;

    private TextInputLayout tilAddress;
    private TextInputLayout tilPhone;
    private TextInputLayout tilDate;
    private TextInputEditText etAddress;
    private TextInputEditText etPhone;
    private TextInputEditText etDate;
    private Spinner spSlot;
    private Button btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_pickup);

        itemId = getIntent().getLongExtra(EXTRA_ITEM_ID, -1);
        if (itemId == -1) {
            finish();
            return;
        }
        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        tilAddress = findViewById(R.id.tilAddress);
        tilPhone = findViewById(R.id.tilPhone);
        tilDate = findViewById(R.id.tilDate);
        etAddress = findViewById(R.id.etAddress);
        etPhone = findViewById(R.id.etPhone);
        etDate = findViewById(R.id.etDate);
        spSlot = findViewById(R.id.spSlot);
        btnSubmit = findViewById(R.id.btnSubmit);
        TextView tvItemSummary = findViewById(R.id.tvItemSummary);

        spSlot.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Options.TIME_SLOTS));
        etDate.setOnClickListener(v -> showDatePicker());
        btnSubmit.setOnClickListener(v -> submit());

        AppExecutors.io(() -> {
            EWasteItem item = db.itemDao().findById(itemId);
            User user = db.userDao().findById(session.getUserId());
            AppExecutors.main(() -> {
                if (item == null) {
                    finish();
                    return;
                }
                tvItemSummary.setText(item.name + "  (" + item.category + ", Qty "
                        + item.quantity + ")");
                if (user != null && etPhone.getText() != null
                        && etPhone.getText().length() == 0) {
                    etPhone.setText(user.phone);
                }
            });
        });
    }

    private void showDatePicker() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, y, m, d) ->
                etDate.setText(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)),
                now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        // Pickups can only be booked from today onwards.
        dialog.getDatePicker().setMinDate(now.getTimeInMillis() - 1000);
        dialog.show();
    }

    private void submit() {
        tilAddress.setError(null);
        tilPhone.setError(null);
        tilDate.setError(null);

        String address = text(etAddress);
        String phone = text(etPhone);
        String date = text(etDate);

        boolean ok = true;
        if (!Validator.isValidAddress(address)) {
            tilAddress.setError("Enter a full address (min 10 characters)");
            ok = false;
        }
        if (!Validator.isValidPhone(phone)) {
            tilPhone.setError("Enter a valid 10-digit mobile number");
            ok = false;
        }
        if (!Validator.isNotBlank(date)) {
            tilDate.setError("Choose a pickup date");
            ok = false;
        }
        if (!ok) {
            return;
        }

        PickupRequest req = new PickupRequest();
        req.userId = session.getUserId();
        req.itemId = itemId;
        req.address = address;
        req.contactPhone = phone;
        req.pickupDate = date;
        req.timeSlot = (String) spSlot.getSelectedItem();
        req.status = StatusFlow.PENDING;
        req.createdAt = System.currentTimeMillis();

        btnSubmit.setEnabled(false);
        AppExecutors.io(() -> {
            db.requestDao().insert(req);
            AppExecutors.main(() -> {
                Toast.makeText(this, "Pickup requested", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, RequestsActivity.class));
                finish();
            });
        });
    }

    private static String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
