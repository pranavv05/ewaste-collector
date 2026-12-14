package com.ewaste.collector.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ewaste.collector.R;
import com.ewaste.collector.data.AppDatabase;
import com.ewaste.collector.data.EWasteItem;
import com.ewaste.collector.util.AppExecutors;
import com.ewaste.collector.util.Options;
import com.ewaste.collector.util.SessionManager;
import com.ewaste.collector.util.Validator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Registers a new e-waste item for the logged-in user. */
public class AddEWasteActivity extends AppCompatActivity {

    private Spinner spCategory;
    private Spinner spCondition;
    private TextInputLayout tilName;
    private TextInputLayout tilQuantity;
    private TextInputEditText etName;
    private TextInputEditText etQuantity;
    private TextInputEditText etNotes;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_ewaste);

        spCategory = findViewById(R.id.spCategory);
        spCondition = findViewById(R.id.spCondition);
        tilName = findViewById(R.id.tilItemName);
        tilQuantity = findViewById(R.id.tilQuantity);
        etName = findViewById(R.id.etItemName);
        etQuantity = findViewById(R.id.etQuantity);
        etNotes = findViewById(R.id.etNotes);
        btnSave = findViewById(R.id.btnSave);

        spCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Options.CATEGORIES));
        spCondition.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Options.CONDITIONS));

        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        tilName.setError(null);
        tilQuantity.setError(null);

        String name = text(etName);
        int quantity = Validator.parseQuantity(text(etQuantity));
        boolean ok = true;
        if (!Validator.isNotBlank(name)) {
            tilName.setError("Enter the item name");
            ok = false;
        }
        if (quantity < 0) {
            tilQuantity.setError("Enter a quantity between 1 and 100");
            ok = false;
        }
        if (!ok) {
            return;
        }

        EWasteItem item = new EWasteItem();
        item.userId = new SessionManager(this).getUserId();
        item.category = (String) spCategory.getSelectedItem();
        item.name = name;
        item.quantity = quantity;
        item.condition = (String) spCondition.getSelectedItem();
        item.notes = text(etNotes);
        item.dateAdded = System.currentTimeMillis();

        btnSave.setEnabled(false);
        AppDatabase db = AppDatabase.getInstance(this);
        AppExecutors.io(() -> {
            db.itemDao().insert(item);
            AppExecutors.main(() -> {
                Toast.makeText(this, "Item saved", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    private static String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
