   
package com.shandilyagroup.pujabooking;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    int navy = Color.rgb(7, 27, 73);
    int gold = Color.rgb(205, 163, 75);
    int cream = Color.rgb(250, 247, 239);
    LinearLayout layout;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        home();
    }

    GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(1, gold);
        return d;
    }

    TextView txt(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    void setup() {
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(16, 16, 16, 24);
        layout.setBackgroundColor(cream);
        scroll.addView(layout);
        setContentView(scroll);
    }

    void logo() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1);
        box.setGravity(Gravity.CENTER);
        box.setPadding(12, 25, 12, 25);
        box.setBackground(bg(navy, 22));

        TextView om = txt("ॐ", 34, gold, true);
        om.setGravity(Gravity.CENTER);
        box.addView(om);

        TextView ganesh = txt("श्री गणेशाय नमः", 17, Color.WHITE, true);
        ganesh.setGravity(Gravity.CENTER);
        box.addView(ganesh);

        TextView sg = txt("S G", 48, gold, true);
        sg.setGravity(Gravity.CENTER);
        box.addView(sg);

        TextView brand = txt("SHANDILYA GROUP", 21, Color.WHITE, true);
        brand.setGravity(Gravity.CENTER);
        box.addView(brand);

        TextView sub = txt("पूजा बुकिंग एवं पंडित सेवा", 15, gold, true);
        sub.setGravity(Gravity.CENTER);
        box.addView(sub);

        TextView zodiac = txt("✦  ☾  ✧  ॐ  ✧  ☽  ✦", 19, gold, true);
        zodiac.setGravity(Gravity.CENTER);
        zodiac.setPadding(0, 12, 0, 0);
        box.addView(zodiac);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 0, 0, 18);
        layout.addView(box, p);
    }

    void heading(String s) {
        TextView t = txt(s, 20, navy, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, 16, 0, 12);
        layout.addView(t);
    }

    void services() {
        String[] names = {
            "सत्यनारायण\nकथा", "गृह प्रवेश\nपूजा", "विवाह\nपूजा",
            "सुंदरकांड\nपाठ", "रुद्राभिषेक\nहवन", "नामकरण\nजनेऊ"
        };
        String[] icons = {"🪔", "🏠", "💐", "📿", "🔥", "🙏"};

        for (int i = 0; i < names.length; i += 3) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(0);
            for (int j = i; j < i + 3; j++) {
                final String selected = names[j].replace("\n", " ");
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(1);
                card.setGravity(Gravity.CENTER);
                card.setPadding(4, 15, 4, 15);
                card.setBackground(bg(Color.WHITE, 15));

                TextView icon = txt(icons[j], 27, navy, true);
                icon.setGravity(Gravity.CENTER);
                card.addView(icon);

                TextView label = txt(names[j], 13, navy, true);
                label.setGravity(Gravity.CENTER);
                label.setPadding(0, 7, 0, 0);
                card.addView(label);

                LinearLayout.LayoutParams cp =
                    new LinearLayout.LayoutParams(0, 125, 1);
                cp.setMargins(4, 4, 4, 4);
                row.addView(card, cp);

                card.setOnClickListener(v -> booking(selected));
            }
            layout.addView(row);
        }
    }

    void button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(16);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(navy));
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 6, 0, 6);
        layout.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    void home() {
        setup();
        logo();

        TextView welcome = txt("आपकी पूजा, हमारी सेवा", 22, navy, true);
        welcome.setGravity(Gravity.CENTER);
        layout.addView(welcome);

        TextView detail = txt(
            "गुरुग्राम और आसपास पूजा के लिए पंडित बुक करें",
            14, Color.DKGRAY, false);
        detail.setGravity(Gravity.CENTER);
        detail.setPadding(0, 8, 0, 10);
        layout.addView(detail);

        button("🙏  पूजा बुक करें", () -> booking(""));

        heading("हमारी पूजा सेवाएँ");
        services();

        heading("लॉगिन");
        button("पंडित जी लॉगिन", () -> priest());
        button("Admin लॉगिन", () -> admin());
        button("ग्राहक बुकिंग", () -> booking(""));

        TextView footer = txt(
            "SHANDILYA GROUP  •  GURUGRAM\n॥ धर्मो रक्षति रक्षितः ॥",
            13, gold, true);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 25, 0, 10);
        layout.addView(footer);
    }

    EditText field(String hint, int type) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(16);
        e.setSingleLine(true);
        e.setInputType(type);
        e.setBackground(bg(Color.WHITE, 12));
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 7, 0, 7);
        layout.addView(e, p);
        return e;
    }

    void booking(String selected) {
        setup();
        heading("पूजा बुकिंग");

        EditText name = field("आपका नाम", 1);
        EditText phone = field("मोबाइल नंबर", 3);
        EditText address = field("पूजा का पूरा पता", 1);
        EditText puja = field("पूजा का प्रकार", 1);
        puja.setText(selected);
        EditText date = field("पूजा की तारीख", 1);

        button("बुकिंग सबमिट करें", () -> {
            if (name.getText().length() == 0 ||
                phone.getText().length() == 0 ||
                address.getText().length() == 0) {
                Toast.makeText(this, "जानकारी पूरी भरें",
                    Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this,
                    "ऑनलाइन सबमिशन अभी जोड़ना बाकी है",
                    Toast.LENGTH_LONG).show();
            }
        });
        button("वापस जाएँ", () -> home());
    }

    void priest() {
        setup();
        heading("पंडित जी पोर्टल");
        logo();
        button("बुकिंग के आधार पर काम", () ->
            Toast.makeText(this, "यह सुविधा बाद में जुड़ेगी",
                Toast.LENGTH_SHORT).show());
        button("मासिक सैलरी पर काम", () ->
            Toast.makeText(this, "यह सुविधा बाद में जुड़ेगी",
                Toast.LENGTH_SHORT).show());
        button("वापस जाएँ", () -> home());
    }

    void admin() {
        setup();
        heading("Admin Dashboard");
        logo();
        heading("प्रशासन");
        button("बुकिंग प्रबंधन", () -> {});
        button("पंडित प्रबंधन", () -> {});
        button("कमाई एवं भुगतान", () -> {});
        button("वापस जाएँ", () -> home());
    }

    @Override
    public void onBackPressed() {
        home();
    }
}
