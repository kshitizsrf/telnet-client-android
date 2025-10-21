package com.kshitiz.telnetclient;

import static android.view.View.VISIBLE;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.kshitiz.telnetclient.network.PingTask;
import com.kshitiz.telnetclient.network.TelnetTask;

import java.net.InetAddress;

@SuppressLint({"SetTextI18n", "StaticFieldLeak"})
public class MainActivity extends AppCompatActivity {
    public static InetAddress[] inetAddresses;
    public static TextView resultTextView;
    public static Button connectButton, pingButton;
    public static InetAddress resolvedAddress = null;
    public static LoadingTask loadingTask = new LoadingTask();
    private SharedPreferences sharedPrefs;
    private EditText ipEditText, portEditText;
    private TelnetTask telnetTask;
    private RadioGroup portRequiredRadioGroup;
    private RadioButton portRequiredRadioYes, portRequiredRadioNo;

    public static void changeButtonLayout(int colorId, int stringId) {
        connectButton.setBackgroundColor(colorId);
        connectButton.setText(stringId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ipEditText = findViewById(R.id.ipEditText);
        portEditText = findViewById(R.id.portEditText);

        portRequiredRadioGroup = findViewById(R.id.portRequiredRadioGroup);
        portRequiredRadioYes = findViewById(R.id.portRequiredRadioYes);
        portRequiredRadioNo = findViewById(R.id.portRequiredRadioNo);

        sharedPrefs = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE);
        String savedHostString = sharedPrefs.getString("host", "");
        String savedPortString = sharedPrefs.getString("port", "");
        if (!savedHostString.isEmpty()) ipEditText.setText(savedHostString);
        if (!savedPortString.isEmpty()) portEditText.setText(savedPortString);

        portRequiredRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (portRequiredRadioYes.isChecked()) {
                portEditText.setVisibility(VISIBLE);
            }
            if (portRequiredRadioNo.isChecked()) {
                portEditText.setText("");
                portEditText.setVisibility(View.INVISIBLE);
            }
        });

        connectButton = findViewById(R.id.connectButton);
        pingButton = findViewById(R.id.pingButton);

        resultTextView = findViewById(R.id.resultTextView);

        pingButton.setOnClickListener(v -> {
            loadingTask.start();
            new PingTask(4).execute(ipEditText.getText().toString()); // Example address to ping
        });
        connectButton.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(ipEditText.getWindowToken(), InputMethodManager.HIDE_IMPLICIT_ONLY);
            imm.hideSoftInputFromWindow(portEditText.getWindowToken(), InputMethodManager.HIDE_IMPLICIT_ONLY);

            if (resolvedAddress == null) {
                // Connect
                loadingTask.start();
                telnetTask = new TelnetTask();

                String hostString = ipEditText.getText().toString();
                String portString = portEditText.getText().toString();

                SharedPreferences.Editor editor = sharedPrefs.edit();
                editor.putString("host", hostString);
                editor.putString("port", portString);
                editor.apply();

                if (!hostString.isEmpty()) {
                    try {
                        telnetTask.execute(hostString, portString, MainActivity.this);
                    } catch (IllegalStateException e) {
                        Log.e("MainActivity.java", "onCreate: ", e);
                    }
                } else {
                    resultTextView.setText("Please enter network address.");
                    loadingTask.stop();
                }
            } else {
                // Disconnect
                if (telnetTask != null) {
                    telnetTask.disconnect();
                }
                resolvedAddress = null;

                changeButtonLayout(getColor(R.color.default_button), R.string.connect);
                resultTextView.append("\nDisconnected.\n");
            }
        });
    }
}
