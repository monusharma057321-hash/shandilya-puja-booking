

package com.shandilyagroup.pujabooking;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;

public class MainActivity extends Activity {

    LinearLayout layout;
    int navy = Color.rgb(7, 27, 73);
    int gold = Color.rgb(190, 145, 45);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(Color.BLACK);

        homeScreen();
    }

    void setup(String heading) {
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(22, 25, 22, 25);
        layout.setBackgroundColor(Color.WHITE);
        scroll.addView(layout);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText(heading);
        title.setTextSize(25);
        title.setTextColor(navy);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 15, 0, 25);
        layout.addView(title);
    }

    void addText(String value) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(16);
        t.setTextColor(navy);
        t.setPadding(4, 12, 4, 8);
        layout.addView(t);
    }

    EditText field(String hint, int type) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(16);
        e.setInputType(type);
        layout.addView(e);
        return e;
    }

    void button(String name, Runnable action) {
        Button b = new Button(this);
        b.setText(name);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(navy)
        );

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 9, 0, 9);
        layout.addView(b, p);

        b.setOnClickListener(v -> action.run());
    }

    void homeScreen() {
        setup("॥ श्री गणेशाय नमः ॥");

        addText("SHANDILYA GROUP");
        addText("पूजा बुकिंग एवं पंडित सेवा");
        addText("गुरुग्राम और आसपास पूजा बुक करें");

        button("पूजा बुक करें", () -> bookingScreen());

        button("पंडित जी लॉगिन", () -> priestScreen());

        button("Admin लॉगिन", () -> adminScreen());

        addText("जन्म कुंडली • पूजा पाठ • ज्योतिष परामर्श");
    }

    void bookingScreen() {
        setup("पूजा बुकिंग");

        EditText name = field("आपका नाम",
            InputType.TYPE_CLASS_TEXT);

        EditText phone = field("मोबाइल नंबर",
            InputType.TYPE_CLASS_PHONE);

        EditText address = field("पूजा का स्थान",
            InputType.TYPE_CLASS_TEXT);

        addText("पूजा का प्रकार");

        Spinner puja = new Spinner(this);
        String[] pujas = {
            "सत्यनारायण कथा",
            "गृह प्रवेश पूजा",
            "विवाह पूजा",
            "सुंदरकांड पाठ",
            "हवन",
            "जनेऊ संस्कार",
            "अन्य पूजा"
        };

        puja.setAdapter(new ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            pujas
        ));
        layout.addView(puja);

        EditText date = field("पूजा की तारीख",
            InputType.TYPE_CLASS_DATETIME);

        EditText fee = field("पूजा की फीस (₹)",
            InputType.TYPE_CLASS_NUMBER);

        addText("भुगतान का तरीका");

        Spinner payment = new Spinner(this);
        payment.setAdapter(new ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            new String[]{"नकद", "UPI"}
        ));
        layout.addView(payment);

        button("बुकिंग सबमिट करें", () -> {
            if (name.getText().toString().trim().isEmpty()
                || phone.getText().toString().trim().isEmpty()
                || address.getText().toString().trim().isEmpty()) {
                Toast.makeText(this,
                    "नाम, मोबाइल और पता भरें",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this,
                "बुकिंग फॉर्म तैयार है। ऑनलाइन सबमिशन अभी जोड़ा जाना बाकी है।",
                Toast.LENGTH_LONG).show();
        });

        button("वापस जाएँ", () -> homeScreen());
    }

    void priestScreen() {
        setup("पंडित जी");

        addText("Shandilya Group पंडित सेवा");

        button("बुकिंग के आधार पर काम", () ->
            Toast.makeText(this, "बुकिंग मॉडल", Toast.LENGTH_SHORT).show());

        button("सैलरी के आधार पर काम", () ->
            Toast.makeText(this, "सैलरी मॉडल", Toast.LENGTH_SHORT).show());

        button("वापस जाएँ", () -> homeScreen());
    }

    void adminScreen() {
        setup("Admin Dashboard");

        addText("Shandilya Group प्रशासन");

        addText("कमीशन मॉडल: 10%");

        addText("₹1000 पूजा फीस का उदाहरण:");

        addText("Admin कमीशन: ₹100");

        addText("पंडित जी का हिस्सा: ₹900");

        addText("भुगतान: नकद और UPI");

        button("वापस जाएँ", () -> homeScreen());
    }

    @Override
    public void onBackPressed() {
        homeScreen();
    }
}
