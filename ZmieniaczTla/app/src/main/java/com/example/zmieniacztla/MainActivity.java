package com.example.zmieniacztla;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    String[] texts;
    int index = 0;

    int[] styles = {
            Typeface.NORMAL,
            Typeface.BOLD,
            Typeface.ITALIC,
            Typeface.BOLD_ITALIC
    };
    int styleIndex = 0;

    int[] colors = {R.color.text_color, R.color.text_opt2, R.color.text_opt3};
    int colorIndex = 0;

    int[] backgrounds = {R.drawable.tlo1, R.drawable.tlo2, R.drawable.tlo3};
    int bgIndex = 0;

    private CardView cardView;
    private SwitchCompat switchNight;
    private TextView tvText;
    private Button btnAuto;
    private int defaultCardColor;

    private SensorManager sensorManager;
    private Sensor lightSensor;
    private boolean autoMode = false;
    private boolean currentNight = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        texts = getResources().getStringArray(R.array.texts);

        tvText = findViewById(R.id.tvText);
        Button btnChangeText = findViewById(R.id.btnChangeText);
        Button btnChangeColor = findViewById(R.id.btnChangeColor);
        Button btnChangeBg = findViewById(R.id.btnChangeBg);
        btnAuto = findViewById(R.id.btnAuto);
        ImageView bgImage = findViewById(R.id.bglmage);
        cardView = findViewById(R.id.MaterialCardView);
        switchNight = findViewById(R.id.switchNight);

        defaultCardColor = ContextCompat.getColor(this, R.color.card_bg);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        }

        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        colorIndex = prefs.getInt("color", 0);

        tvText.setText(texts[index]);
        tvText.setTypeface(null, styles[styleIndex]);
        tvText.setTextColor(ContextCompat.getColor(this, colors[colorIndex]));
        bgImage.setImageResource(backgrounds[bgIndex]);

        applyDayNight(switchNight.isChecked());

        switchNight.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                autoMode = false;
                updateAutoButton();
            }
            applyDayNight(isChecked);
        });

        btnAuto.setOnClickListener(v -> {
            autoMode = !autoMode;
            updateAutoButton();
            if (autoMode) {
                registerLightSensor();
            } else {
                unregisterLightSensor();
            }
        });

        btnChangeText.setOnClickListener(v -> {
            index++;
            if (index == texts.length) {
                index = 0;
            }
            tvText.setText(texts[index]);

            styleIndex++;
            if (styleIndex == styles.length) {
                styleIndex = 0;
            }
            tvText.setTypeface(null, styles[styleIndex]);
        });

        btnChangeColor.setOnClickListener(v -> {
            colorIndex++;
            if (colorIndex == colors.length) {
                colorIndex = 0;
            }
            tvText.setTextColor(ContextCompat.getColor(this, colors[colorIndex]));
            prefs.edit().putInt("color", colorIndex).apply();
        });

        btnChangeBg.setOnClickListener(v -> {
            bgIndex++;
            if (bgIndex == backgrounds.length) {
                bgIndex = 0;
            }
            bgImage.setImageResource(backgrounds[bgIndex]);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (autoMode) {
            registerLightSensor();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterLightSensor();
    }

    private void registerLightSensor() {
        if (sensorManager != null && lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    private void unregisterLightSensor() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    private void updateAutoButton() {
        btnAuto.setText(autoMode ? "AUTO: WŁ." : "AUTO");
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (!autoMode || event.sensor.getType() != Sensor.TYPE_LIGHT) {
            return;
        }
        float lux = event.values[0];
        if (lux < 30f && !currentNight) {
            switchNight.setChecked(true);
            applyDayNight(true);
        } else if (lux > 50f && currentNight) {
            switchNight.setChecked(false);
            applyDayNight(false);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

    }

    private void applyDayNight(boolean night) {
        currentNight = night;
        if (night) {
            cardView.setCardBackgroundColor(Color.parseColor("#1E1E1E"));
            switchNight.setTextColor(Color.WHITE);
            tvText.setTextColor(Color.WHITE);
        } else {
            cardView.setCardBackgroundColor(defaultCardColor);
            switchNight.setTextColor(Color.BLACK);
            tvText.setTextColor(ContextCompat.getColor(this, colors[colorIndex]));
        }
    }
}