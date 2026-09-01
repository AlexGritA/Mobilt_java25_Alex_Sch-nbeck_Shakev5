package com.alex.shakev5;

import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private TextView tvX, tvY, tvZ;
    private long lastToastTime = 0;
    private boolean useGyroscope = false;
    private Sensor gyroscope;
    private float threshold = 12f;
    private boolean sessionActive = false;
    private ImageView imgRotate;
    private Button btnSession;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        tvX = findViewById(R.id.tvX);
        tvY = findViewById(R.id.tvY);
        tvZ = findViewById(R.id.tvZ);
        imgRotate = findViewById(R.id.imgRotate);
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);

        Switch switchSensor = findViewById(R.id.switchSensor);
        switchSensor.setOnCheckedChangeListener((btn, isChecked) -> {
            useGyroscope = isChecked;
            sensorManager.unregisterListener(this);
            Sensor activeSensor = useGyroscope ? gyroscope : accelerometer;
            sensorManager.registerListener(this, activeSensor, SensorManager.SENSOR_DELAY_UI);
        });

        SeekBar seekThreshold = findViewById(R.id.seekThreshold);
        seekThreshold.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                threshold = progress;
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnSession = findViewById(R.id.btnSessionStart);
        btnSession.setOnClickListener(v -> {
            String action = sessionActive ? "stop" : "start";
            new AlertDialog.Builder(this)
                    .setTitle("Sensor Session")
                    .setMessage("Do you want to " + action + " the sensor?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        sessionActive = !sessionActive;
                        if (sessionActive) {
                            btnSession.setText("Stop Session");
                            Sensor activeSensor = useGyroscope ? gyroscope : accelerometer;
                            sensorManager.registerListener(this, activeSensor, SensorManager.SENSOR_DELAY_UI);
                        } else {
                            btnSession.setText("Start Session");
                            sensorManager.unregisterListener(this);
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionActive) {
            Sensor activeSensor = useGyroscope ? gyroscope : accelerometer;
            sensorManager.registerListener(this, activeSensor, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        tvX.setText("X: " + x);
        tvY.setText("Y: " + y);
        tvZ.setText("Z: " + z);

        imgRotate.setRotation(x * 10);

        float magnitude = (float) Math.sqrt(x * x + y * y + z * z);

        if (magnitude > threshold) {
            long now = System.currentTimeMillis();
            if (now - lastToastTime > 1000) {
                Log.d("SensorData", "Threshold reached: " + magnitude);
                Toast.makeText(this, "Shake detected!", Toast.LENGTH_SHORT).show();
                lastToastTime = now;
            }
        }
        if (magnitude > threshold) {
            btnSession.setBackgroundColor(Color.RED);
        } else {
            btnSession.setBackgroundColor(ContextCompat.getColor(this, R.color.button_default));
        }
    }


    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

}