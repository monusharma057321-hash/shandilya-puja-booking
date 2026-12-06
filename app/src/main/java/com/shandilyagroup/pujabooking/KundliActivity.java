package com.shandilyagroup.pujabooking;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.*;
import java.util.Calendar;
import java.util.Locale;

public class KundliActivity extends Activity {

    private final String api =
        "https://shandilya-kundli-api.monusharma057321.workers.dev/";

    private int day, month, year, hours, minutes;
    private EditText place, latitude, longitude, timezone;
    private TextView dateText, timeText, result;
    private LinearLayout layout;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        Calendar c = Calendar.getInstance();
        day = c.get(Calendar.DAY_OF_MONTH);
        month = c.get(Calendar.MONTH) + 1;
        year = c.get(Calendar.YEAR);
        hours = 12;
        minutes = 0;

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 20, 20, 30);
        layout.setBackgroundColor(Color.rgb(250,247,239));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("॥ श्री गणेशाय नमः ॥\nजन्म कुंडली निर्माण");
        title.setTextSize(25);
        title.setTextColor(Color.rgb(7,27,73));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0,20,0,25);
        layout.addView(title);

        dateText = new TextView(this);
        dateText.setTextSize(17);
        layout.addView(dateText);
        Button dateButton = new Button(this);
        dateButton.setText("जन्म तारीख चुनें");
        layout.addView(dateButton);
        dateButton.setOnClickListener(v ->
            new DatePickerDialog(this, (view,y,m,d) -> {
                day = d;
                month = m + 1;
                year = y;
                dateText.setText("जन्म तारीख: " + day + "/" + month + "/" + year);
            }, year, month - 1, day).show()
        );
        dateText.setText("जन्म तारीख: " + day + "/" + month + "/" + year);

        timeText = new TextView(this);
        timeText.setTextSize(17);
        layout.addView(timeText);
        Button timeButton = new Button(this);
        timeButton.setText("जन्म समय चुनें");
        layout.addView(timeButton);
        timeButton.setOnClickListener(v ->
            new TimePickerDialog(this, (view,h,m) -> {
                hours = h;
                minutes = m;
                updateTime();
            }, hours, minutes, true).show()
        );
        updateTime();

        place = field("जन्म स्थान / शहर");
        latitude = field("Latitude");
        longitude = field("Longitude");
        timezone = field("Timezone (भारत के लिए 5.5)");
        latitude.setText("28.6139");
        longitude.setText("77.2090");
        timezone.setText("5.5");

        Button generate = new Button(this);
        generate.setText("कुंडली बनाएँ");
        generate.setTextColor(Color.WHITE);
        generate.setBackgroundColor(Color.rgb(7,27,73));
        layout.addView(generate);
        generate.setOnClickListener(v -> generateKundli());

        result = new TextView(this);
        result.setTextSize(16);
        result.setTextColor(Color.BLACK);
        result.setPadding(5,25,5,10);
        layout.addView(result);

        Button back = new Button(this);
        back.setText("वापस जाएँ");
        layout.addView(back);
        back.setOnClickListener(v -> finish());
    }

    private EditText field(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(16);
        layout.addView(e);
        return e;
    }

    private void updateTime() {
        timeText.setText(String.format(Locale.US,
            "जन्म समय: %02d:%02d", hours, minutes));
    }

    private void generateKundli() {
        try {
            JSONObject data = new JSONObject();
            data.put("date", day);
            data.put("month", month);
            data.put("year", year);
            data.put("hours", hours);
            data.put("minutes", minutes);
            data.put("latitude",
                Double.parseDouble(latitude.getText().toString().trim()));
            data.put("longitude",
                Double.parseDouble(longitude.getText().toString().trim()));
            data.put("timezone",
                Double.parseDouble(timezone.getText().toString().trim()));

            ProgressDialog progress = new ProgressDialog(this);
            progress.setMessage("कुंडली बनाई जा रही है...");
            progress.setCancelable(false);
            progress.show();

            new Thread(() -> {
                HttpURLConnection connection = null;
                try {
                    connection = (HttpURLConnection)
                        new URL(api).openConnection();
                    connection.setRequestMethod("POST");
                    connection.setDoOutput(true);
                    connection.setConnectTimeout(20000);
                    connection.setReadTimeout(30000);
                    connection.setRequestProperty(
                        "Content-Type", "application/json");

                    try (OutputStream os = connection.getOutputStream()) {
                        os.write(data.toString().getBytes("UTF-8"));
                    }

                    int code = connection.getResponseCode();
                    InputStream stream = code >= 200 && code < 300
                        ? connection.getInputStream()
                        : connection.getErrorStream();

                    StringBuilder response = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(stream, "UTF-8"))) {
                        String line;
                        while ((line = reader.readLine()) != null)
                            response.append(line);
                    }

                    String output = response.toString();
                    runOnUiThread(() -> {
                        progress.dismiss();
                        showResult(output);
                    });

                } catch (Exception ex) {
                    runOnUiThread(() -> {
                        progress.dismiss();
                        Toast.makeText(this,
                            "API Error: " + ex.getMessage(),
                            Toast.LENGTH_LONG).show();
                    });
                } finally {
                    if (connection != null) connection.disconnect();
                }
            }).start();

        } catch (Exception e) {
            Toast.makeText(this,
                "जन्म स्थान और coordinates सही भरें।",
                Toast.LENGTH_LONG).show();
        }
    }

    private void showResult(String response) {
        try {
            JSONObject root = new JSONObject(response);
            JSONObject output = root.getJSONObject("output");
            JSONObject asc = output.getJSONObject("ascendant");

            StringBuilder text = new StringBuilder();
            text.append("॥ आपकी जन्म कुंडली ॥\n\n");
            text.append("लग्न: ")
                .append(asc.optString("zodiac_sign_name")).append("\n");
            text.append("लग्न नक्षत्र: ")
                .append(asc.optString("nakshatra_name")).append("\n");
            text.append("लग्न स्वामी: ")
                .append(asc.optString("zodiac_sign_lord")).append("\n\n");
            text.append("ग्रहों की स्थिति\n\n");

            JSONObject planets = output.getJSONObject("planets");
            java.util.Iterator<String> keys = planets.keys();

            while (keys.hasNext()) {
                String name = keys.next();
                JSONObject p = planets.getJSONObject(name);
                text.append(name).append(": ")
                    .append(p.optString("zodiac_sign_name"))
                    .append(" | भाव ")
                    .append(p.optInt("house_number"))
                    .append(" | नक्षत्र ")
                    .append(p.optString("nakshatra_name"))
                    .append("\n");
            }

            result.setText(text.toString());

        } catch (Exception e) {
            result.setText("कुंडली परिणाम पढ़ने में समस्या:\n" + response);
        }
    }
}
