package com.shandilyagroup.pujabooking;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.app.ProgressDialog;
import android.location.Address;
import android.location.Geocoder;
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
    private String timezoneId = "";
    private EditText place, latitude, longitude, timezone;
    private TextView dateText, timeText, result;
    private LinearLayout layout;
    private EditText personName;
    private Spinner gender, marital, occupation;
    private CheckBox saveDetails;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        Calendar c = Calendar.getInstance();
        day = c.get(Calendar.DAY_OF_MONTH);
        month = c.get(Calendar.MONTH) + 1;
        year = c.get(Calendar.YEAR);
        hours = 12;
        minutes = 0;

        final int navy = Color.rgb(7, 27, 73);
        final int gold = Color.rgb(205, 163, 75);
        final int cream = Color.rgb(250, 247, 239);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 18, 20, 28);
        layout.setBackgroundColor(Color.rgb(20, 20, 24));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(layout);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("॥ श्री गणेशाय नमः ॥\nजन्म कुंडली");
        title.setTextSize(25);
        title.setTextColor(gold);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 18, 0, 20);
        layout.addView(title);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        Button openTab = new Button(this);
        openTab.setText("कुंडली खोलें");
        Button newTab = new Button(this);
        newTab.setText("नवीन कुंडली");
        openTab.setTextColor(Color.WHITE);
        newTab.setTextColor(navy);
        newTab.setBackgroundColor(Color.DKGRAY);
        newTab.setBackgroundTintList(null);
        newTab.setBackgroundColor(gold);
        tabs.addView(openTab, new LinearLayout.LayoutParams(0, -2, 1));
        tabs.addView(newTab, new LinearLayout.LayoutParams(0, -2, 1));
        layout.addView(tabs);
        openTab.setOnClickListener(v -> showSavedBirthProfiles());
        newTab.setOnClickListener(v ->
            Toast.makeText(this, "नई कुंडली का फॉर्म खुला है",
                Toast.LENGTH_SHORT).show());

        TextView heading = new TextView(this);
        heading.setText("जन्म विवरण भरें");
        heading.setTextColor(gold);
        heading.setTextSize(19);
        heading.setPadding(4, 22, 4, 10);
        layout.addView(heading);

        personName = field("जातक का नाम लिखें");

        dateText = new TextView(this);
        dateText.setTextColor(Color.WHITE);
        dateText.setTextSize(16);
        dateText.setPadding(8, 14, 8, 5);
        layout.addView(dateText);

        Button dateButton = new Button(this);
        dateButton.setText("जन्म तारीख चुनें");
        dateButton.setTextColor(navy);
        dateButton.setBackgroundColor(gold);
        layout.addView(dateButton);
        dateButton.setOnClickListener(v ->
            new DatePickerDialog(this, (view, y, m, d) -> {
                day = d;
                month = m + 1;
                year = y;
                dateText.setText("जन्म तारीख: " + day + "/" + month + "/" + year);
                updateTimezoneOffset();
            }, year, month - 1, day).show()
        );
        dateText.setText("जन्म तारीख: " + day + "/" + month + "/" + year);

        timeText = new TextView(this);
        timeText.setTextColor(Color.WHITE);
        timeText.setTextSize(16);
        timeText.setPadding(8, 14, 8, 5);
        layout.addView(timeText);

        Button timeButton = new Button(this);
        timeButton.setText("जन्म समय चुनें");
        timeButton.setTextColor(navy);
        timeButton.setBackgroundColor(gold);
        layout.addView(timeButton);
        timeButton.setOnClickListener(v ->
            new TimePickerDialog(this, (view, h, m) -> {
                hours = h;
                minutes = m;
                updateTime();
                updateTimezoneOffset();
            }, hours, minutes, true).show()
        );
        updateTime();

        place = field("जन्म स्थान / शहर और देश लिखें");
        Button findPlace = new Button(this);
        findPlace.setText("जन्म स्थान खोजें");
        findPlace.setTextColor(navy);
        findPlace.setBackgroundColor(gold);
        layout.addView(findPlace);
        findPlace.setOnClickListener(v -> findCoordinates());

        latitude = field("Latitude");
        longitude = field("Longitude");
        timezone = field("Timezone UTC offset");

        TextView genderLabel = new TextView(this);
        genderLabel.setText("लिंग");
        genderLabel.setTextColor(gold);
        genderLabel.setTextSize(16);
        genderLabel.setPadding(5, 14, 5, 4);
        layout.addView(genderLabel);

        gender = new Spinner(this);
        gender.setAdapter(new ArrayAdapter<String>(this,
            android.R.layout.simple_spinner_dropdown_item,
            new String[]{"पुरुष", "महिला", "अन्य"}));
        layout.addView(gender);

        TextView maritalLabel = new TextView(this);
        maritalLabel.setText("वैवाहिक स्थिति");
        maritalLabel.setTextColor(gold);
        maritalLabel.setTextSize(16);
        maritalLabel.setPadding(5, 14, 5, 4);
        layout.addView(maritalLabel);

        marital = new Spinner(this);
        marital.setAdapter(new ArrayAdapter<String>(this,
            android.R.layout.simple_spinner_dropdown_item,
            new String[]{"अविवाहित", "विवाहित", "तलाकशुदा", "विधवा / विधुर"}));
        layout.addView(marital);

        TextView occupationLabel = new TextView(this);
        occupationLabel.setText("व्यवसाय / कार्य");
        occupationLabel.setTextColor(gold);
        occupationLabel.setTextSize(16);
        occupationLabel.setPadding(5, 14, 5, 4);
        layout.addView(occupationLabel);

        occupation = new Spinner(this);
        occupation.setAdapter(new ArrayAdapter<String>(this,
            android.R.layout.simple_spinner_dropdown_item,
            new String[]{"नौकरी", "व्यापार", "विद्यार्थी", "गृहिणी",
                "कृषि", "धार्मिक कार्य", "अन्य"}));
        layout.addView(occupation);

        saveDetails = new CheckBox(this);
        saveDetails.setText("जन्म विवरण सुरक्षित रखें");
        saveDetails.setTextColor(Color.WHITE);
        layout.addView(saveDetails);

        Button generate = new Button(this);
        generate.setText("कुंडली दिखाइए");
        generate.setTextSize(18);
        generate.setTextColor(navy);
        generate.setBackgroundColor(gold);
        LinearLayout.LayoutParams gp =
            new LinearLayout.LayoutParams(-1, -2);
        gp.setMargins(0, 22, 0, 12);
        layout.addView(generate, gp);
        generate.setOnClickListener(v -> {
            if (personName.getText().toString().trim().isEmpty()) {
                personName.setError("जातक का नाम लिखें");
                return;
            }
            if (saveDetails.isChecked()) {
                saveBirthProfile();
            }
            generateKundli();
        });

        result = new TextView(this);
        result.setTextSize(16);
        result.setTextColor(Color.WHITE);
        result.setPadding(8, 22, 8, 15);
        layout.addView(result);

        Button back = new Button(this);
        back.setText("वापस जाएँ");
        back.setTextColor(navy);
        back.setBackgroundColor(gold);
        layout.addView(back);
        back.setOnClickListener(v -> finish());
    }


    private void saveBirthProfile() {
        try {
            android.content.SharedPreferences prefs =
                getSharedPreferences("kundli_profiles", MODE_PRIVATE);

            org.json.JSONArray profiles;
            try {
                profiles = new org.json.JSONArray(
                    prefs.getString("profiles", "[]"));
            } catch (Exception e) {
                profiles = new org.json.JSONArray();
            }

            org.json.JSONObject item = new org.json.JSONObject();
            item.put("name", personName.getText().toString().trim());
            item.put("day", day);
            item.put("month", month);
            item.put("year", year);
            item.put("hours", hours);
            item.put("minutes", minutes);
            item.put("dateText", dateText.getText().toString());
            item.put("timeText", timeText.getText().toString());
            item.put("place", place.getText().toString());
            item.put("latitude", latitude.getText().toString());
            item.put("longitude", longitude.getText().toString());
            item.put("timezone", timezone.getText().toString());
            item.put("timezoneId", timezoneId);
            item.put("gender", gender.getSelectedItem().toString());
            item.put("marital", marital.getSelectedItem().toString());
            item.put("occupation", occupation.getSelectedItem().toString());

            profiles.put(item);
            prefs.edit().putString("profiles", profiles.toString()).apply();

            Toast.makeText(this, "जन्म विवरण सुरक्षित हो गए।",
                Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "सेव नहीं हो पाया: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
        }
    }

    private void showSavedBirthProfiles() {
        try {
            android.content.SharedPreferences prefs =
                getSharedPreferences("kundli_profiles", MODE_PRIVATE);
            org.json.JSONArray profiles =
                new org.json.JSONArray(prefs.getString("profiles", "[]"));

            if (profiles.length() == 0) {
                new android.app.AlertDialog.Builder(this)
                    .setMessage("अभी कोई कुंडली सुरक्षित नहीं है।")
                    .setPositiveButton("ठीक है", null)
                    .show();
                return;
            }

            String[] names = new String[profiles.length()];
            for (int i = 0; i < profiles.length(); i++) {
                org.json.JSONObject item = profiles.getJSONObject(i);
                names[i] = item.optString("name", "बिना नाम की कुंडली")
                    + " — " + item.optString("dateText", "");
            }

            new android.app.AlertDialog.Builder(this)
                .setTitle("सुरक्षित कुंडली चुनें")
                .setItems(names, (dialog, which) -> loadBirthProfile(which))
                .setNegativeButton("बंद करें", null)
                .show();

        } catch (Exception e) {
            Toast.makeText(this, "सूची खोलने में समस्या हुई।",
                Toast.LENGTH_LONG).show();
        }
    }

    private void loadBirthProfile(int index) {
        try {
            android.content.SharedPreferences prefs =
                getSharedPreferences("kundli_profiles", MODE_PRIVATE);
            org.json.JSONArray profiles =
                new org.json.JSONArray(prefs.getString("profiles", "[]"));
            org.json.JSONObject item = profiles.getJSONObject(index);

            personName.setText(item.optString("name", ""));
            day = item.optInt("day", day);
            month = item.optInt("month", month);
            year = item.optInt("year", year);
            hours = item.optInt("hours", hours);
            minutes = item.optInt("minutes", minutes);

            dateText.setText(item.optString("dateText", ""));
            timeText.setText(item.optString("timeText", ""));
            place.setText(item.optString("place", ""));
            latitude.setText(item.optString("latitude", ""));
            longitude.setText(item.optString("longitude", ""));
            timezone.setText(item.optString("timezone", ""));
            timezoneId = item.optString("timezoneId", "");

            selectSpinnerValue(gender, item.optString("gender", ""));
            selectSpinnerValue(marital, item.optString("marital", ""));
            selectSpinnerValue(occupation, item.optString("occupation", ""));

            Toast.makeText(this, "जन्म विवरण फ़ॉर्म में भर दिए गए।",
                Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "कुंडली लोड नहीं हो पाई।",
                Toast.LENGTH_LONG).show();
        }
    }

    private void selectSpinnerValue(Spinner spinner, String value) {
        if (spinner == null || value == null) return;
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(value)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void findCoordinates() {
        String city = place.getText().toString().trim();
        if (city.isEmpty()) {
            place.setError("जन्म स्थान लिखें");
            return;
        }

        latitude.setText("");
        longitude.setText("");
        timezone.setText("");
        timezoneId = "";

        if (!Geocoder.isPresent()) {
            Toast.makeText(this, "इस फोन में स्थान खोज उपलब्ध नहीं है",
                Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "स्थान और Timezone खोज रहे हैं...",
            Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                java.util.List<Address> matches =
                    geocoder.getFromLocationName(city, 1);

                if (matches == null || matches.isEmpty()) {
                    runOnUiThread(() -> Toast.makeText(this,
                        "स्थान नहीं मिला। शहर और देश लिखें।",
                        Toast.LENGTH_LONG).show());
                    return;
                }

                Address a = matches.get(0);
                double lat = a.getLatitude();
                double lon = a.getLongitude();

                String lookupUrl =
                    "https://hourora.app/api/v1/lookup?lat=" + lat +
                    "&lng=" + lon;

                HttpURLConnection tzConnection = (HttpURLConnection)
                    new URL(lookupUrl).openConnection();
                tzConnection.setRequestMethod("GET");
                tzConnection.setConnectTimeout(15000);
                tzConnection.setReadTimeout(15000);

                int responseCode = tzConnection.getResponseCode();
                if (responseCode != 200) {
                    tzConnection.disconnect();
                    throw new IOException("Timezone API HTTP " + responseCode);
                }

                StringBuilder response = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(tzConnection.getInputStream(),
                            "UTF-8"))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                } finally {
                    tzConnection.disconnect();
                }

                JSONObject timezoneData =
                    new JSONObject(response.toString());
                String zone = timezoneData.getString("zone");
                boolean approximate =
                    timezoneData.optBoolean("approximate", true);
                String found = a.getAddressLine(0);

                runOnUiThread(() -> {
                    latitude.setText(String.valueOf(lat));
                    longitude.setText(String.valueOf(lon));
                    timezoneId = zone;
                    updateTimezoneOffset();

                    Toast.makeText(this,
                        "स्थान मिला: " + (found == null ? city : found) +
                        "\nTimezone: " + zone +
                        (approximate
                            ? "\nध्यान दें: timezone नज़दीकी शहर से अनुमानित है।"
                            : ""),
                        Toast.LENGTH_LONG).show();
                });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                    "स्थान/Timezone खोजने में समस्या: " + e.getMessage(),
                    Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void updateTimezoneOffset() {
        if (timezoneId == null || timezoneId.isEmpty()) {
            return;
        }

        java.util.TimeZone zone =
            java.util.TimeZone.getTimeZone(timezoneId);

        Calendar birth = Calendar.getInstance(zone);
        birth.clear();
        birth.set(year, month - 1, day, hours, minutes, 0);

        int offsetMillis = zone.getOffset(birth.getTimeInMillis());
        double offsetHours = offsetMillis / 3600000.0;

        timezone.setText(String.format(Locale.US, "%.2f", offsetHours));
    }

    private EditText field(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(16);
        e.setSingleLine(true);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(Color.LTGRAY);
        e.setPadding(12, 12, 12, 12);
        e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
            Color.rgb(205, 163, 75)));
        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 5, 0, 8);
        layout.addView(e, params);
        return e;
    }

    private void updateTime() {
        timeText.setText(String.format(Locale.US,
            "जन्म समय: %02d:%02d", hours, minutes));
    }

    private void generateKundli() {
        try {
            if (place.getText().toString().trim().isEmpty()) {
                place.setError("जन्म स्थान लिखें");
                return;
            }

            String latText = latitude.getText().toString().trim();
            String lonText = longitude.getText().toString().trim();
            String tzText = timezone.getText().toString().trim();

            if (latText.isEmpty() || lonText.isEmpty()) {
                Toast.makeText(this, "पहले जन्म स्थान खोजें",
                    Toast.LENGTH_LONG).show();
                return;
            }
            if (tzText.isEmpty()) {
                timezone.setError("Timezone UTC offset भरें");
                return;
            }

            double latValue = Double.parseDouble(latText);
            double lonValue = Double.parseDouble(lonText);
            double tzValue = Double.parseDouble(tzText);

            if (!Double.isFinite(latValue) || latValue < -90 || latValue > 90
                    || !Double.isFinite(lonValue) || lonValue < -180 || lonValue > 180) {
                Toast.makeText(this, "Latitude या Longitude गलत है",
                    Toast.LENGTH_LONG).show();
                return;
            }
            if (!Double.isFinite(tzValue) || tzValue < -12 || tzValue > 14) {
                timezone.setError("Timezone -12 से +14 के बीच होना चाहिए");
                return;
            }

            JSONObject data = new JSONObject();
            data.put("date", day);
            data.put("month", month);
            data.put("year", year);
            data.put("hours", hours);
            data.put("minutes", minutes);
            data.put("latitude", latValue);
            data.put("longitude", lonValue);
            data.put("timezone", tzValue);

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
