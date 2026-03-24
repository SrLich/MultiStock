package cruz.moises.multistock;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SuccessOwnerActivity extends AppCompatActivity {

    private TextView tvBusinessName, tvBusinessCode, tvUserName;
    private Button btnCopyCode, btnGoDashboard;

    private String businessName, businessCode, userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_success_owner);

        businessName = getIntent().getStringExtra("business_name");
        businessCode = getIntent().getStringExtra("business_code");
        userName = getIntent().getStringExtra("user_name");

        initViews();
        displayInfo();
        setupListeners();
    }

    private void initViews() {
        tvBusinessName = findViewById(R.id.tvBusinessName);
        tvBusinessCode = findViewById(R.id.tvBusinessCode);
        tvUserName = findViewById(R.id.tvUserName);
        btnCopyCode = findViewById(R.id.btnCopyCode);
        btnGoDashboard = findViewById(R.id.btnGoDashboard);
    }

    private void displayInfo() {
        tvBusinessName.setText(businessName);
        tvBusinessCode.setText(businessCode);
        tvUserName.setText(userName);
    }

    private void setupListeners() {
        btnCopyCode.setOnClickListener(v -> copyCodeToClipboard());
        btnGoDashboard.setOnClickListener(v -> goToDashboard());
    }

    private void copyCodeToClipboard() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Código MultiStock", businessCode);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, R.string.code_copied, Toast.LENGTH_SHORT).show();
    }

    private void goToDashboard() {
        // TODO: Ir a DashboardActivity
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        // Deshabilitar botón atrás (debe ir al dashboard)
    }
}