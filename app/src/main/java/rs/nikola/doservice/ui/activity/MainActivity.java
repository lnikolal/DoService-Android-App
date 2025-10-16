package rs.nikola.doservice.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.nio.charset.StandardCharsets;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import rs.nikola.doservice.R;
import rs.nikola.doservice.network.LoginService;
import rs.nikola.doservice.model.LoginResponse;
import rs.nikola.doservice.util.AuthManager;

public class MainActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        authManager = new AuthManager(this);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Unesite oba polja", Toast.LENGTH_SHORT).show();
                return;
            }

            String creds = "Basic " + Base64.encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl("http://10.0.2.2:8080/api/") // Emulator za localhost
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

           LoginService service =  retrofit.create(LoginService.class);
            Call<LoginResponse> call = service.login(creds);

            call.enqueue(new Callback<LoginResponse>() {
                @Override
                public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                    if (response.isSuccessful()) {
                        authManager.saveCredentials(username, password);
                        Intent intent = new Intent(MainActivity.this, DashboardActivity.class);

                        startActivity(intent);
                        finish();
                    } else {

                        Toast.makeText(MainActivity.this, "Login neuspešan!", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<LoginResponse> call, Throwable t) {
                    Toast.makeText(MainActivity.this, "Greška u mreži", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
