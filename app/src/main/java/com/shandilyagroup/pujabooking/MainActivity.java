
package com.shandilyagroup.pujabooking;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    int navy = Color.rgb(7, 27, 73);
    int gold = Color.rgb(202, 158, 65);
    int cream = Color.rgb(250, 247, 239);
    LinearLayout layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        homeScreen();
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    void setup(String heading) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 22, 20, 25);
        layout.setBackgroundColor(cream);

        scroll.addView(layout);
        setContentView(scroll);

        TextView title = text(heading, 23, navy, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 10, 0, 22);
        layout.addView(title);
    }

    void logo() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(20, 25, 20, 25);
        card.setBackground(shape(navy, 24));

        TextView emblem = text("🪔", 38, gold, true);
        emblem.setGravity(Gravity.CENTER);
        card.addView(emblem);

        TextView sg = text("S G", 36, gold, true);
        sg.setGravity(Gravity.CENTER);
        card.addView(sg);

        TextView name = text("SHANDILYA GROUP", 21, Color.WHITE, true);
        name.setGravity(Gravity.CENTER);
        card.addView(name);

        TextView line = text("पूजा बुकिंग एवं पंडित सेवा", 15, gold, true);
        line.setGravity(Gravity.CENTER);
        line.setPadding(0, 8, 0, 0);
        card.addView(line);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 0, 0, 20);
        layout.addView(card, p);
    }

    void section(String heading) {
        TextView t = text(heading, 19, navy, true);
        t.setPadding(2, 18, 2, 10);
        layout.addView(t);
    }

    void pujaCard(String emoji, String name) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(15, 15, 15, 15);
        card.setBackground(shape(Color.WHITE, 16));

        TextView icon = text(emoji, 29, navy, true);
        card.addView(icon);

        TextView title = text(name, 17, navy, true);
        title.setPadding(18, 0, 0, 0);
        card.addView(title);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 5, 0, 5);
        layout.addView(card, p);
    }

    void button(String name, Runnable action) {
        Button b = new Button(this);
        b.setText(name);
        b.setTextSize(16);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(navy)
        );

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 7, 0, 7);
        layout.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    EditText field(String hint, int type) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(16);
        e.setSingleLine(true);
        e.setInputType(type);
        e.setPadding(14, 10, 14, 10);
        e.setBackground(shape(Color.WHITE, 12));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 6, 0, 6);
        layout.addView(e, p);
        return e;
    }

    void homeScreen() {
        setup("॥ श्री गणेशाय नमः ॥");
        logo();

        TextView welcome = text(
            "आपकी पूजा, हमारी सेवा",
            22, navy, true
        );
        welcome.setGravity(Gravity.CENTER);
        layout.addView(welcome);

        TextView sub = text(
            "गुरुग्राम और आसपास पूजा के लिए पंडित बुक करें",
            14, Color.DKGRAY, false
        );
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 8, 0, 15);
        layout.addView(sub);

        button("🙏  पूजा बुक करें", () -> bookingScreen());

        section("हमारी पूजा सेवाएँ");
        pujaCard("🪔", "सत्यनारायण कथा");
        pujaCard("🏠", "गृह प्रवेश पूजा");
        pujaCard("💐", "विवाह पूजा");
        pujaCard("📿", "सुंदरकांड पाठ");
        pujaCard("🔥", "हवन एवं रुद्राभिषेक");
        pujaCard("🙏", "नामकरण एवं जनेऊ संस्कार");

        section("लॉगिन");
        button("पंडित जी लॉगिन", () -> priestScreen());
        button("Admin लॉगिन", () -> adminScreen());

        TextView footer = text(
            "SHANDILYA GROUP  •  GURUGRAM",
            12, gold, true
        );
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 22, 0, 10);
        layout.addView(footer);
    }

    void bookingScreen() {
        setup("पूजा बुकिंग");
        section("अपनी जानकारी भरें");

        EditText name = field("आपका नाम", 1);
        EditText phone = field("मोबाइल नंबर", 3);
        EditText address = field("पूजा का पूरा पता", 1);

        section("पूजा का प्रकार");
        Spinner puja = new Spinner(this);
        String[] pujas = {
            "सत्यनारायण कथा", "गृह प्रवेश पूजा",
            "विवाह पूजा", "सुंदरकांड पाठ",
            "हवन", "रुद्राभिषेक",
            "नामकरण", "जनेऊ संस्कार", "अन्य पूजा"
        };
        puja.setAdapter(new ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_dropdown_item, pujas
        ));
        layout.addView(puja);

        EditText date = field("पूजा की तारीख", 1);
        EditText fee = field("पूजा की फीस (₹)", 2);

        section("भुगतान का तरीका");
        Spinner payment = new Spinner(this);
        payment.setAdapter(new ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_dropdown_item,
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
            } else {
                Toast.makeText(this,
                    "ऑनलाइन सबमिशन जोड़ना अभी बाकी है।",
                    Toast.LENGTH_LONG).show();
            }
        });

        button("वापस जाएँ", () -> homeScreen());
    }

    void priestScreen() {
        setup("पंडित जी पोर्टल");
        logo();
        section("काम करने का तरीका चुनें");
        button("बुकिंग के आधार पर काम", () ->
            Toast.makeText(this, "पंडित बुकिंग सेक्शन बाद में जुड़ेगा",
                Toast.LENGTH_SHORT).show());
        button("मासिक सैलरी पर काम", () ->
            Toast.makeText(this, "सैलरी सेक्शन बाद में जुड़ेगा",
                Toast.LENGTH_SHORT).show());
        button("वापस जाएँ", () -> homeScreen());
    }

    void adminScreen() {
        setup("Admin Dashboard");
        logo();
        section("प्रशासन");
        pujaCard("📋", "बुकिंग प्रबंधन");
        pujaCard("👨‍🦳", "पंडित प्रबंधन");
        pujaCard("💰", "कमाई एवं भुगतान");
        addInfo("ग्रुप कमीशन: 10%");
        addInfo("भुगतान: नकद और UPI");
        button("वापस जाएँ", () -> homeScreen());
    }

    void addInfo(String value) {
        TextView t = text(value, 16, navy, true);
        t.setPadding(5, 12, 5, 12);
        layout.addView(t);
    }

    @Override
    public void onBackPressed() {
        homeScreen();
    }
}
