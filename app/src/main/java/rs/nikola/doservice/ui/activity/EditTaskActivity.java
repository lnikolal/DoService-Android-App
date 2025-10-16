package rs.nikola.doservice.ui.activity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.*;
import retrofit2.*;
import retrofit2.converter.gson.GsonConverterFactory;
import rs.nikola.doservice.R;
import rs.nikola.doservice.model.LookupItem;
import rs.nikola.doservice.model.Task;
import rs.nikola.doservice.network.TaskService;
import rs.nikola.doservice.network.LookupService;
import rs.nikola.doservice.util.AuthManager;

public class EditTaskActivity extends AppCompatActivity {

    private EditText etClientName, etClientContact, etClientAddress, etAssignedDate, etCompletionDate, etDescription;
    private Spinner spinnerServiceType, spinnerTaskStatus;
    private ChipGroup chipGroupTechnicians, chipGroupFiles;
    private Button btnSave, btnCancel;
    private Long taskId;
    private Task loadedTask;
    private AuthManager authManager;

    private Map<String, Long> serviceTypeMap = new HashMap<>();
    private Map<String, Long> taskStatusMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_task);

        authManager = new AuthManager(this);

        etClientName = findViewById(R.id.etClientName);
        etClientContact = findViewById(R.id.etClientContact);
        etClientAddress = findViewById(R.id.etClientAddress);
        etAssignedDate = findViewById(R.id.etAssignedDate);
        etCompletionDate = findViewById(R.id.etCompletionDate);
        etDescription = findViewById(R.id.etDescription);
        spinnerServiceType = findViewById(R.id.spinnerServiceType);
        spinnerTaskStatus = findViewById(R.id.spinnerTaskStatus);
        chipGroupTechnicians = findViewById(R.id.chipGroupTechnicians);
        chipGroupFiles = findViewById(R.id.chipGroupFiles);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        taskId = getIntent().getLongExtra("task_id", -1);
        Log.d("EDIT_TASK", "Received task ID: " + taskId);
        if (taskId == -1) {
            Toast.makeText(this, "Nevalidan ID taska", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fetchLookupsAndThenLoadTask(taskId);
      //  loadTaskData(taskId);

        etAssignedDate.setOnClickListener(v -> showDateTimePicker(etAssignedDate));
        etCompletionDate.setOnClickListener(v -> showDateTimePicker(etCompletionDate));

        btnSave.setOnClickListener(v -> {
            if (loadedTask == null) return;
            boolean changed =
                    !etClientName.getText().toString().equals(loadedTask.clientName)
                            || !etClientContact.getText().toString().equals(loadedTask.clientContact)
                            || !etClientAddress.getText().toString().equals(loadedTask.clientAddress)
                            || !etDescription.getText().toString().equals(loadedTask.description)
                            || !etAssignedDate.getText().toString().equals(loadedTask.assignedDate)
                            || !etCompletionDate.getText().toString().equals(
                            loadedTask.completionDate == null ? "" : loadedTask.completionDate)
                            || !spinnerServiceType.getSelectedItem().toString().equals(loadedTask.serviceTypeName)
                            || !spinnerTaskStatus.getSelectedItem().toString().equals(loadedTask.taskStatusName);


            if (changed) {
                loadedTask.clientName = etClientName.getText().toString();
                loadedTask.clientContact = etClientContact.getText().toString();
                loadedTask.clientAddress = etClientAddress.getText().toString();
                loadedTask.description = etDescription.getText().toString();
                loadedTask.assignedDate = etAssignedDate.getText().toString();
                loadedTask.completionDate = etCompletionDate.getText().toString();
                loadedTask.serviceTypeId = serviceTypeMap.get(spinnerServiceType.getSelectedItem().toString());
                loadedTask.taskStatusId = taskStatusMap.get(spinnerTaskStatus.getSelectedItem().toString());

                saveChanges();
            } else {
                Toast.makeText(this, "Nema promena", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> finish());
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

    private void fetchLookupsAndThenLoadTask(Long taskId) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/api/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        LookupService lookupService = retrofit.create(LookupService.class);
        String auth = authManager.getBasicAuthHeader();

        Call<List<LookupItem>> serviceTypesCall = lookupService.getServiceTypes(auth);
        Call<List<LookupItem>> statusesCall = lookupService.getTaskStatuses(auth);

        serviceTypesCall.enqueue(new Callback<List<LookupItem>>() {
            @Override
            public void onResponse(Call<List<LookupItem>> call, Response<List<LookupItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<String> names = new ArrayList<>();
                    for (LookupItem item : response.body()) {
                        names.add(item.name);
                        serviceTypeMap.put(item.name, item.id);
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(EditTaskActivity.this,
                            android.R.layout.simple_spinner_item, names);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerServiceType.setAdapter(adapter);


                    if (spinnerTaskStatus.getAdapter() != null)
                        loadTaskData(taskId);
                }
            }

            @Override
            public void onFailure(Call<List<LookupItem>> call, Throwable t) {
                Toast.makeText(EditTaskActivity.this, "Greška u dohvatanju tipova", Toast.LENGTH_SHORT).show();
            }
        });

        statusesCall.enqueue(new Callback<List<LookupItem>>() {
            @Override
            public void onResponse(Call<List<LookupItem>> call, Response<List<LookupItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<String> names = new ArrayList<>();
                    for (LookupItem item : response.body()) {
                        names.add(item.name);
                        taskStatusMap.put(item.name, item.id);
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(EditTaskActivity.this,
                            android.R.layout.simple_spinner_item, names);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerTaskStatus.setAdapter(adapter);


                    if (spinnerServiceType.getAdapter() != null)
                        loadTaskData(taskId);
                }
            }

            @Override
            public void onFailure(Call<List<LookupItem>> call, Throwable t) {
                Toast.makeText(EditTaskActivity.this, "Greška u dohvatanju statusa", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTaskData(Long id) {

        Log.d("EDIT_TASK", "Pozivam backend za task ID: " + id);
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/api/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        TaskService taskService = retrofit.create(TaskService.class);
        String auth = authManager.getBasicAuthHeader();

        taskService.getTaskById(id, auth).enqueue(new Callback<Task>() {
            @Override
            public void onResponse(Call<Task> call, Response<Task> response) {
                if (response.isSuccessful() && response.body() != null) {
                    loadedTask = response.body();


                    etClientName.setText(loadedTask.clientName);
                    etClientContact.setText(loadedTask.clientContact);
                    etClientAddress.setText(loadedTask.clientAddress);
                    etDescription.setText(loadedTask.description);
                    etAssignedDate.setText(loadedTask.assignedDate);
                    etCompletionDate.setText(loadedTask.completionDate);


                    if (loadedTask.serviceTypeName != null) {
                        int pos = ((ArrayAdapter<String>) spinnerServiceType.getAdapter()).getPosition(loadedTask.serviceTypeName);
                        if (pos >= 0) spinnerServiceType.setSelection(pos);
                    }
                    if (loadedTask.taskStatusName != null) {
                        int pos = ((ArrayAdapter<String>) spinnerTaskStatus.getAdapter()).getPosition(loadedTask.taskStatusName);
                        if (pos >= 0) spinnerTaskStatus.setSelection(pos);
                    }

                    LayoutInflater inflater = LayoutInflater.from(EditTaskActivity.this);

                    new Handler(Looper.getMainLooper()).post(() -> {
                        chipGroupTechnicians.removeAllViews();

                        if (loadedTask.technicianNames != null) {
                            for (String name : loadedTask.technicianNames) {
                                Chip chip = (Chip) inflater.inflate(R.layout.item_chip, chipGroupTechnicians, false);
                                chip.setText(name);
                                chipGroupTechnicians.addView(chip);
                            }
                        }

                        chipGroupFiles.removeAllViews();
                        if (loadedTask.taskFileUrls != null) {
                            for (String fileUrl : loadedTask.taskFileUrls) {
                                Chip chip = (Chip) inflater.inflate(R.layout.item_chip, chipGroupFiles, false);
                                chip.setText(fileUrl);
                                chipGroupFiles.addView(chip);
                            }
                        }
                    });

                } else {
                    Toast.makeText(EditTaskActivity.this, "Greška pri učitavanju taska", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onFailure(Call<Task> call, Throwable t) {
                Log.e("RETROFIT_ERROR", "Greška pri učitavanju taska", t);
                Toast.makeText(EditTaskActivity.this, "Mrežna greška", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }


    private void saveChanges() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/api/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        TaskService taskService = retrofit.create(TaskService.class);
        String auth = authManager.getBasicAuthHeader();

        taskService.updateTask(taskId, loadedTask, auth).enqueue(new Callback<Task>() {
            @Override
            public void onResponse(Call<Task> call, Response<Task> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(EditTaskActivity.this, "Uspešno sačuvano", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(EditTaskActivity.this, "Greška pri čuvanju", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Task> call, Throwable t) {
                Log.e("RETROFIT_ERROR", "Greška u mreži pri dodavanju podataka za task", t);
                Toast.makeText(EditTaskActivity.this, "Greška u mreži", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
