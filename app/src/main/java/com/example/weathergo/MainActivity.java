package com.example.weathergo;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import org.json.JSONObject;
import org.json.JSONArray;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerCity;

    private TextView tvTemperature;
    private TextView tvWeather;
    private TextView tvWeatherIcon;
    private TextView tvDetails;

    private Button btnSearch;
    private Button btnForecast;
    private Button btnAdvice;
    private Button btnFavorite;

    private JSONObject weatherData;

    private double temperature;
    private int rainProbability;

    private String loadedCity;

    private final String[] cities = {
            "台北市",
            "新北市",
            "桃園市",
            "新竹市",
            "台中市",
            "彰化市",
            "台南市",
            "高雄市",
            "花蓮市",
            "台東市"
    };

    private final double[] latitudes = {
            25.0330,
            25.0169,
            24.9937,
            24.8138,
            24.1477,
            24.0756,
            22.9999,
            22.6273,
            23.9911,
            22.7583
    };

    private final double[] longitudes = {
            121.5654,
            121.4628,
            121.3010,
            120.9675,
            120.6736,
            120.5423,
            120.2269,
            120.3014,
            121.6112,
            121.1444
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    int padding = (int) (20 *
                            getResources().getDisplayMetrics().density);

                    v.setPadding(
                            padding + bars.left,
                            padding + bars.top,
                            padding + bars.right,
                            padding + bars.bottom);

                    return insets;
                });

        spinnerCity = findViewById(R.id.spinnerCity);

        tvTemperature = findViewById(R.id.tvTemperature);
        tvWeather = findViewById(R.id.tvWeather);
        tvWeatherIcon = findViewById(R.id.tvWeatherIcon);
        tvDetails = findViewById(R.id.tvDetails);

        btnSearch = findViewById(R.id.btnSearch);
        btnForecast = findViewById(R.id.btnForecast);
        btnAdvice = findViewById(R.id.btnAdvice);
        btnFavorite = findViewById(R.id.btnFavorite);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        cities);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerCity.setAdapter(adapter);

        // 預設選擇台中市
        spinnerCity.setSelection(4);

        btnSearch.setOnClickListener(v -> loadWeather());

        btnForecast.setOnClickListener(v -> showForecast());

        btnAdvice.setOnClickListener(v -> showAdvice());

        btnFavorite.setOnClickListener(v -> {

            Toast.makeText(
                    this,
                    "收藏功能將於 Firebase 階段加入",
                    Toast.LENGTH_SHORT
            ).show();
        });

        loadWeather();
    }

    private void loadWeather() {

        int position = spinnerCity.getSelectedItemPosition();

        double latitude = latitudes[position];
        double longitude = longitudes[position];

        String city = cities[position];

        btnSearch.setEnabled(false);
        spinnerCity.setEnabled(false);

        tvWeather.setText("正在查詢天氣...");

        new Thread(() -> {

            try {

                JSONObject result =
                        WeatherApi.getWeather(latitude, longitude);

                JSONObject current =
                        result.getJSONObject("current");

                JSONObject daily =
                        result.getJSONObject("daily");

                double temp =
                        current.getDouble("temperature_2m");

                double humidity =
                        current.getDouble("relative_humidity_2m");

                double wind =
                        current.getDouble("wind_speed_10m");

                double feelsLike =
                        current.getDouble("apparent_temperature");

                int code =
                        current.getInt("weather_code");

                int rain = daily
                        .getJSONArray(
                                "precipitation_probability_max")
                        .optInt(0, -1);

                runOnUiThread(() -> {

                    weatherData = result;
                    temperature = temp;
                    rainProbability = rain;
                    loadedCity = city;

                    tvTemperature.setText(temp + "°C");

                    tvWeather.setText(
                            city + "・" + getWeatherName(code));

                    tvWeatherIcon.setText(
                            getWeatherIcon(code));

                    String rainText = rain >= 0
                            ? rain + "%" : "無資料";

                    tvDetails.setText(
                            "濕度：" + humidity + "%\n"
                                    + "風速：" + wind + " km/h\n"
                                    + "體感溫度：" + feelsLike + "°C\n"
                                    + "今日最高降雨機率：" + rainText
                    );

                    btnSearch.setEnabled(true);
                    spinnerCity.setEnabled(true);

                    Toast.makeText(
                            this,
                            "天氣更新成功",
                            Toast.LENGTH_SHORT
                    ).show();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    weatherData = null;

                    tvTemperature.setText("--°C");
                    tvWeatherIcon.setText("☁️");
                    tvDetails.setText("目前無天氣資料");

                    tvWeather.setText("天氣查詢失敗");

                    btnSearch.setEnabled(true);
                    spinnerCity.setEnabled(true);

                    Toast.makeText(
                            this,
                            "請確認網路連線",
                            Toast.LENGTH_LONG
                    ).show();
                });
            }

        }).start();
    }

    private boolean checkWeather() {

        if (weatherData == null ||
                !spinnerCity.getSelectedItem()
                        .toString().equals(loadedCity)
                || !btnSearch.isEnabled()) {

            Toast.makeText(
                    this,
                    "請先查詢目前選擇的城市",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        return true;
    }

    private void showForecast() {

        if (!checkWeather()) {
            return;
        }

        Intent intent = new Intent(
                MainActivity.this,
                ForecastActivity.class
        );

        intent.putExtra("city", loadedCity);

        intent.putExtra(
                "weatherData",
                weatherData.toString()
        );

        startActivity(intent);
    }

    private void showAdvice() {

        if (!checkWeather()) {
            return;
        }

        String advice;

        if (temperature >= 30) {

            advice = "建議穿著短袖、透氣衣物，"
                    + "並注意防曬及補充水分。";

        } else if (temperature >= 25) {

            advice = "建議穿著短袖及舒適衣物。";

        } else if (temperature >= 20) {

            advice = "建議穿著薄長袖或攜帶薄外套。";

        } else if (temperature >= 15) {

            advice = "建議穿著長袖及保暖外套。";

        } else {

            advice = "建議穿著厚外套及保暖衣物。";
        }

        if (rainProbability >= 50) {

            advice += "\n\n今日降雨機率較高，"
                    + "建議攜帶雨傘。";
        }

        new AlertDialog.Builder(this)
                .setTitle(loadedCity + " 今日穿搭建議")
                .setMessage(advice)
                .setPositiveButton("確定", null)
                .show();
    }

    private String getWeatherName(int code) {

        if (code == 0) return "晴天";
        if (code == 1) return "晴時多雲";
        if (code == 2) return "多雲";
        if (code == 3) return "陰天";
        if (code == 45 || code == 48) return "霧";
        if (code >= 51 && code <= 57) return "毛毛雨";
        if (code >= 61 && code <= 67) return "下雨";
        if (code >= 71 && code <= 77) return "下雪";
        if (code >= 80 && code <= 82) return "陣雨";
        if (code == 85 || code == 86) return "陣雪";
        if (code >= 95) return "雷雨";

        return "未知天氣";
    }

    private String getWeatherIcon(int code) {

        if (code == 0) return "☀️";
        if (code == 1 || code == 2) return "🌤️";
        if (code == 3) return "☁️";
        if (code == 45 || code == 48) return "🌫️";
        if (code >= 95) return "⛈️";

        if ((code >= 71 && code <= 77)
                || code == 85 || code == 86) return "❄️";

        if (code >= 51 && code <= 82) return "🌧️";

        return "☁️";
    }
}