package com.shandilyagroup.poojabooking;


import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Typeface;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(24, 30, 24, 24);
            layout.setBackgroundColor(Color.WHITE);

            TextView title = new TextView(this);
            title.setText("॥ श्री गणेशाय नमः ॥\nShandilya Group");
            title.setTextSize(27);
            title.setTextColor(Color.rgb(7, 27, 73));
            title.setTypeface(null, Typeface.BOLD);
            title.setGravity(Gravity.CENTER);
            layout.addView(title);

            TextView subtitle = new TextView(this);
            subtitle.setText("पूजा बुकिंग सेवा");
            subtitle.setTextSize(21);
            subtitle.setTextColor(Color.rgb(180, 130, 35));
            subtitle.setGravity(Gravity.CENTER);
            layout.addView(subtitle);

            EditText name = new EditText(this);
            name.setHint("अपना नाम लिखें");
            layout.addView(name);

            EditText mobile = new EditText(this);
            mobile.setHint("मोबाइल नंबर लिखें");
            mobile.setInputType(3);
            layout.addView(mobile);

            EditText address = new EditText(this);
            address.setHint("अपना पता लिखें");
            layout.addView(address);

            String[] pujas = {
                "गृह प्रवेश पूजा", "सत्यनारायण कथा",
                "विवाह पूजा", "सुंदरकांड पाठ",
                "जनेऊ संस्कार", "अन्य पूजा"
            };

            Spinner spinner = new Spinner(this);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                pujas
            );
            spinner.setAdapter(adapter);
            layout.addView(spinner);

            Button book = new Button(this);
            book.setText("पूजा बुकिंग करें");
            layout.addView(book);

            book.setOnClickListener(v -> {
                if (name.getText().toString().trim().isEmpty()
                    || mobile.getText().toString().trim().isEmpty()
                    || address.getText().toString().trim().isEmpty()) {
                    Toast.makeText(this, "कृपया सभी जानकारी भरें",
                        Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "बुकिंग सर्वर अभी जोड़ना बाकी है",
                        Toast.LENGTH_LONG).show();
                }
            });

            ScrollView scroll = new ScrollView(this);
            scroll.addView(layout);
            setContentView(scroll);

        } catch (Exception e) {
            Toast.makeText(this, "App Error: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
        }
    }
}
