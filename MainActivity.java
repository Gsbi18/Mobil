package hu.unideb.inf.shakerjo;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.SoundPool;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private SensorManager sensorManager;
    private Sensor accelerometer;

    private ImageView imgInstrument;
    private TextView txtInstrumentName, txtStatus;
    private ImageButton btnLeft, btnRight;

    private SoundPool soundPool;
    private int[] sounds = new int[3];

    private int currentIndex = 0;
    private static final float SHAKE_THRESHOLD = 15f;

    private final String[] names = {"Shaker", "Rumba tök", "Csengő"};
    private final int[] images = {
            R.drawable.shaker,
            R.drawable.rumba,
            R.drawable.bell
    };

    private final SensorEventListener sensorListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            float acceleration = (float) Math.sqrt(x*x + y*y + z*z);

            if (acceleration > SHAKE_THRESHOLD) {
                txtStatus.setText("Rázás: " + names[currentIndex]);
                soundPool.play(sounds[currentIndex], 1, 1, 0, 0, 1);
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imgInstrument = findViewById(R.id.imgInstrument);
        txtInstrumentName = findViewById(R.id.txtInstrumentName);
        txtStatus = findViewById(R.id.txtStatus);
        btnLeft = findViewById(R.id.btnLeft);
        btnRight = findViewById(R.id.btnRight);

        // SoundPool
        soundPool = new SoundPool.Builder().setMaxStreams(3).build();
        sounds[0] = soundPool.load(this, R.raw.shaker, 1);
        sounds[1] = soundPool.load(this, R.raw.rumba, 1);
        sounds[2] = soundPool.load(this, R.raw.bell, 1);

        // Sensor
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        btnLeft.setOnClickListener(v -> {
            currentIndex = (currentIndex - 1 + names.length) % names.length;
            updateUI();
        });

        btnRight.setOnClickListener(v -> {
            currentIndex = (currentIndex + 1) % names.length;
            updateUI();
        });

        updateUI();
    }

    private void updateUI() {
        imgInstrument.setImageResource(images[currentIndex]);
        txtInstrumentName.setText(names[currentIndex]);
        txtStatus.setText("Rázd meg a telefont!");
    }

    @Override
    protected void onResume() {
        super.onResume();
        sensorManager.registerListener(sensorListener, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(sensorListener);
    }
}