package rs.nikola.doservice.ui.activity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.flexbox.FlexboxLayout;

import java.util.ArrayList;
import java.util.Calendar;


import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import rs.nikola.doservice.R;
import rs.nikola.doservice.model.LookupItem;
import rs.nikola.doservice.model.LookupsResponse;
import rs.nikola.doservice.util.AuthManager;
import rs.nikola.doservice.model.Task;
import rs.nikola.doservice.network.LookupService;
import rs.nikola.doservice.network.TaskService;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etClientName, etClientContact, etClientAddress, etDescription;
    private EditText etAssignedDate, etCompletionDate;
    private Spinner spinnerServiceType, spinnerStatus;
    private FlexboxLayout technicianCheckboxContainer;

    private Button btnSave, btnCancel;
    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        authManager = new AuthManager(this);

        etClientName = findViewById(R.id.etClientName);
        etClientContact = findViewById(R.id.etClientContact);
        etClientAddress = findViewById(R.id.etClientAddress);
        etDescription = findViewById(R.id.etDescription);
        etAssignedDate = findViewById(R.id.etAssignedDate);
        etCompletionDate = findViewById(R.id.etCompletionDate);
        spinnerServiceType = findViewById(R.id.spinnerServiceType);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        technicianCheckboxContainer = findViewById(R.id.technicianCheckboxContainer);
        btnSave = findViewById(R.id.btnSaveTask);
        btnCancel = findViewById(R.id.btnCancelTask);
        etAssignedDate.setOnClickListener(v -> showDateTimePicker(etAssignedDate));
        etCompletionDate.setOnClickListener(v -> showDateTimePicker(etCompletionDate));

        btnSave.setOnClickListener(v -> saveTask());
        btnCancel.setOnClickListener(v -> finish());
        loadLookups();
    }

    private void showDateTimePicker(EditText target) {
        Calendar calendar = Calendar.getInstance();

        new DatePickerDialog(this, (dateView, year, month, dayOfMonth) -> {
            new TimePickerDialog(this, (timeView, hourOfDay, minute) -> {
                String formatted = String.format("%04d-%02d-%02dT%02d:%02d",
                        year, month + 1, dayOfMonth, hourOfDay, minute);
                target.setText(formatted);
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();

        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void loadLookups() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/api/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        LookupService service = retrofit.create(LookupService.class);
        Call<LookupsResponse> call = service.getLookupForTask(authManager.getBasicAuthHeader());

        call.enqueue(new Callback<LookupsResponse>() {
            @Override
            public void onResponse(Call<LookupsResponse> call, Response<LookupsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LookupsResponse data = response.body();

                    ArrayAdapter<LookupItem> serviceAdapter = new ArrayAdapter<>(AddTaskActivity.this,
                            android.R.layout.simple_spinner_item, data.getServiceTypes());
                    serviceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerServiceType.setAdapter(serviceAdapter);

                    ArrayAdapter<LookupItem> statusAdapter = new ArrayAdapter<>(AddTaskActivity.this,
                            android.R.layout.simple_spinner_item, data.getStatuses());
                    statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerStatus.setAdapter(statusAdapter);

                    technicianCheckboxContainer.removeAllViews();
                    for (LookupItem item : data.getTechnicians()) {
                        CheckBox checkBox = new CheckBox(AddTaskActivity.this);
                        checkBox.setText(item.getName());
                        checkBox.setTag(item.getId());

                        FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                        );
                        params.setMargins(8, 8, 8, 8);
                        checkBox.setLayoutParams(params);

                        technicianCheckboxContainer.addView(checkBox);
                    }
                }
            }

            @Override
            public void onFailure(Call<LookupsResponse> call, Throwable t) {
                Toast.makeText(AddTaskActivity.this, "Greška pri učitavanju podataka", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveTask() {
        Task task = new Task();
        task.clientName = etClientName.getText().toString();
        task.clientContact = etClientContact.getText().toString();
        task.clientAddress = etClientAddress.getText().toString();
        task.description = etDescription.getText().toString();
        task.assignedDate = etAssignedDate.getText().toString();
        task.completionDate = etCompletionDate.getText().toString();

        LookupItem selectedService = (LookupItem) spinnerServiceType.getSelectedItem();
        if (selectedService != null) task.serviceTypeId = selectedService.getId();

        LookupItem selectedStatus = (LookupItem) spinnerStatus.getSelectedItem();
        if (selectedStatus != null) task.taskStatusId = selectedStatus.getId();

        task.technicianIds = new ArrayList<>();
        for (int i = 0; i < technicianCheckboxContainer.getChildCount(); i++) {
            View view = technicianCheckboxContainer.getChildAt(i);
            if (view instanceof CheckBox && ((CheckBox) view).isChecked()) {
                task.technicianIds.add((Long) view.getTag());
            }
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/api/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        TaskService taskService = retrofit.create(TaskService.class);
        Call<Void> call = taskService.createTask(authManager.getBasicAuthHeader(), task);

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(AddTaskActivity.this, "Zadatak sačuvan", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddTaskActivity.this, "Greška: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(AddTaskActivity.this, "Greška u mreži", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
