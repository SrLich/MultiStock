package cruz.moises.multistock;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SuccessEmployeeActivity extends AppCompatActivity {

    private TextView tvBusinessName, tvUserName;
    private Button btnGoDashboard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_success_employee);

        String businessName = getIntent().getStringExtra("business_name");
        String userName = getIntent().getStringExtra("user_name");

        tvBusinessName = findViewById(R.id.tvBusinessName);
        tvUserName = findViewById(R.id.tvUserName);
        btnGoDashboard = findViewById(R.id.btnGoDashboard);

        tvBusinessName.setText(businessName);
        tvUserName.setText(userName);

        btnGoDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        // Deshabilitar
    }
}