package com.example.clockapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.PorterDuff;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.widget.AnalogClock;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.clockapp.utils.PreferencesHelper;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView digitalClock, dateText, tempText, descriptionText, batteryText;
    private AnalogClock analogClock;
    private ImageView weatherIcon;
    private RelativeLayout mainLayout;
    private Handler handler = new Handler();
    private WeatherService weatherService;

    private final Runnable refreshWeather = new Runnable() {
        @Override
        public void run() {
            fetchWeather();
            handler.postDelayed(this, 1000 * 60 * 30);
        }
    };

    private final BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            batteryText.setText(level + "%");
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupWeatherService();
        startClock();
        updateClockStyle();
        updateBatteryLevel();
        fetchWeather();

        findViewById(R.id.settings_button).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        handler.postDelayed(refreshWeather, 1000 * 60 * 30);

        setFullscreen(); // Полный экран
    }

    private void initViews() {
        digitalClock = findViewById(R.id.digital_clock);
        dateText = findViewById(R.id.date_text);
        analogClock = findViewById(R.id.analog_clock);
        tempText = findViewById(R.id.temp_text);
        descriptionText = findViewById(R.id.description_text);
        batteryText = findViewById(R.id.battery_text);
        weatherIcon = findViewById(R.id.weather_icon);
        mainLayout = findViewById(R.id.main_layout);
    }

    private void setupWeatherService() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.openweathermap.org/data/2.5/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        weatherService = retrofit.create(WeatherService.class);
    }

    private void startClock() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                updateClock();
                updateDate();
                adjustBrightness();
                applyTheme();
                handler.postDelayed(this, 1000);
            }
        });
    }

    private void updateClock() {
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(System.currentTimeMillis());
        digitalClock.setText(time);
    }

    private void updateDate() {
        Calendar c = Calendar.getInstance();
        int dayOfWeek = c.get(Calendar.DAY_OF_WEEK);
        String[] days = {"Вс", "Пн", "Вт", "Ср", "Чт", "Пт", "Сб"};
        String dayName = days[dayOfWeek - 1];
        String date = new SimpleDateFormat("d MMMM", new Locale("ru")).format(c.getTime());
        dateText.setText(dayName + ", " + date);
    }

    private void adjustBrightness() {
        if (PreferencesHelper.isAutoBrightness(this)) {
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            boolean isNight = hour >= 22 || hour < 7;
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.screenBrightness = isNight ? 0.1f : 1.0f;
            getWindow().setAttributes(lp);
        } else {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.screenBrightness = PreferencesHelper.getBrightnessLevel(this) / 100f;
            getWindow().setAttributes(lp);
        }
    }

    private void updateClockStyle() {
        String style = PreferencesHelper.getClockStyle(this);

        analogClock.setVisibility(style.equals("analog") ? View.VISIBLE : View.GONE);
        digitalClock.setVisibility(style.equals("analog") ? View.GONE : View.VISIBLE);
        dateText.setVisibility(style.equals("analog") ? View.GONE : View.VISIBLE);

        int clockSize = PreferencesHelper.getClockSize(this);
        int dateSize = PreferencesHelper.getDateSize(this);
        digitalClock.setTextSize(clockSize);
        dateText.setTextSize(dateSize);

        String font = PreferencesHelper.getClockFont(this);
        if (font.equals("sans-serif")) {
            digitalClock.setTypeface(null, android.graphics.Typeface.NORMAL);
            dateText.setTypeface(null, android.graphics.Typeface.NORMAL);
        } else if (font.equals("serif")) {
            digitalClock.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.NORMAL);
            dateText.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.NORMAL);
        } else {
            digitalClock.setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.NORMAL);
            dateText.setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.NORMAL);
        }

        if (style.equals("retro_green")) {
            setRetroStyle(0xFF00FF00, 0x8000FF00);
        } else if (style.equals("retro_red")) {
            setRetroStyle(0xFFFF0000, 0x80FF0000);
        } else if (style.equals("retro_blue")) {
            setRetroStyle(0xFF0000FF, 0x800000FF);
        } else {
            applyTheme();
        }

        setRequestedOrientation(PreferencesHelper.lockOrientation(this) ? 1 : 0);
    }

    private void setRetroStyle(int color, int glowColor) {
        digitalClock.setTextColor(color);
        dateText.setTextColor(color);
        digitalClock.setShadowLayer(25, 0, 0, glowColor);
        dateText.setShadowLayer(20, 0, 0, glowColor);
        mainLayout.setBackgroundColor(0xFF000000);
    }

    private void applyTheme() {
        String theme = PreferencesHelper.getAppTheme(this);
        boolean isNight = false;

        if (theme.equals("auto")) {
            String start = PreferencesHelper.getNightStart(this);
            String end = PreferencesHelper.getNightEnd(this);
            String[] startParts = start.split(":");
            String[] endParts = end.split(":");

            int startHour = Integer.parseInt(startParts[0]);
            int endHour = Integer.parseInt(endParts[0]);
            int currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);

            if (startHour > endHour) {
                isNight = currentHour >= startHour || currentHour < endHour;
            } else {
                isNight = currentHour >= startHour && currentHour < endHour;
            }
        }

        boolean useDark = theme.equals("dark") || (theme.equals("auto") && isNight);

        if (useDark) {
            mainLayout.setBackgroundColor(0xFF000000);
            tempText.setTextColor(0xFFFFFFFF);
            descriptionText.setTextColor(0xFFFFFFFF);
            batteryText.setTextColor(0xFF00FF00);
            if (weatherIcon.getDrawable() != null) {
                weatherIcon.setColorFilter(ContextCompat.getColor(this, R.color.weather_icon_dark), PorterDuff.Mode.SRC_IN);
            }
        } else {
            mainLayout.setBackgroundColor(0xFFFFFFFF);
            tempText.setTextColor(0xFF000000);
            descriptionText.setTextColor(0xFF666666);
            batteryText.setTextColor(0xFF000000);
            if (weatherIcon.getDrawable() != null) {
                weatherIcon.setColorFilter(ContextCompat.getColor(this, R.color.weather_icon_light), PorterDuff.Mode.SRC_IN);
            }
        }
    }

    private void updateBatteryLevel() {
        Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level = battery != null ? battery.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) : 0;
        batteryText.setText(level + "%");
        batteryText.setVisibility(PreferencesHelper.showBattery(this) ? View.VISIBLE : View.GONE);
    }

    private void fetchWeather() {
        Call<WeatherResponse> call = weatherService.getCurrentWeather(PreferencesHelper.getCityName(this));
        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    WeatherResponse.Main main = response.body().main;
                    WeatherResponse.Weather weather = response.body().weather[0];
                    tempText.setText(String.format("%.0f°C", main.temp));
                    descriptionText.setText(weather.description);

                    String iconCode = weather.main.toLowerCase();
                    int iconRes;
                    switch (iconCode) {
                        case "clear": iconRes = R.drawable.ic_sun; break;
                        case "clouds": iconRes = R.drawable.ic_cloud; break;
                        case "rain": case "drizzle": iconRes = R.drawable.ic_rain; break;
                        case "thunderstorm": iconRes = R.drawable.ic_storm; break;
                        case "snow": iconRes = R.drawable.ic_snow; break;
                        default: iconRes = R.drawable.ic_cloud; break;
                    }
                    weatherIcon.setImageResource(iconRes);
                }
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {
                descriptionText.setText("Ошибка погоды");
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateClockStyle();
        updateBatteryLevel();
        applyTheme();
        setFullscreen();

        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        registerReceiver(batteryReceiver, filter);
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(batteryReceiver);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            setFullscreen();
        }
    }

    private void setFullscreen() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );
    }
}