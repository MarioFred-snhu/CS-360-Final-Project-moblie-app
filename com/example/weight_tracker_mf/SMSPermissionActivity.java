package com.example.weight_tracker_mf;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/**
 * SMSPermissionActivity
 * --------------------------
 * Requests SEND_SMS permission and displays result message.
 */
public class SMSPermissionActivity extends AppCompatActivity {

    private static final int REQUEST_SMS_PERMISSION = 100;
    TextView textViewSMSPrompt;
    Button buttonRequestSMS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sms_permission_layout);

        textViewSMSPrompt = findViewById(R.id.textViewSMSPrompt);
        buttonRequestSMS = findViewById(R.id.buttonRequestSMS);

        buttonRequestSMS.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ContextCompat.checkSelfPermission(
                        SMSPermissionActivity.this,
                        Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {

                    ActivityCompat.requestPermissions(SMSPermissionActivity.this,
                            new String[]{Manifest.permission.SEND_SMS},
                            REQUEST_SMS_PERMISSION);
                } else {
                    textViewSMSPrompt.setText("SMS permission already granted.");
                }
            }
        });
    }

    // Handle the result of the permission dialog
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_SMS_PERMISSION) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                textViewSMSPrompt.setText("SMS permission granted. Notifications enabled.");
            } else {
                textViewSMSPrompt.setText("Permission denied. SMS notifications disabled.");
            }
        }
    }
}