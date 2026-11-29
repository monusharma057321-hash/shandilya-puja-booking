package com.shandilyagroup.pujabooking;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private final int navy = Color.rgb(7, 27, 73);
    private final int gold = Color.rgb(205, 163, 75);
    private final int cream = Color.rgb(250, 247, 239);
    private final String bookingPhone = "917357299479";
    private LinearLayout layout;
    private String selectedPuja = "";
    private String selectedDate = "";
    private String selectedTime = "";
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    private static class Puja {
        String category, name, description, samagri;
        Puja(String c, String n, String d, String s) {
            category = c; name = n; description = d; samagri = s;
        }
    }

    private final List<Puja> pujas = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        getWindow().getDecorView().setSystemUiVisibility(0);
        initializeFirebase();
        addPujas();
        home();
    }


    private void initializeFirebase() {
        try {
            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setApiKey("AIzaSyAUIppunx1B2mMOnpAf_ckrHRn_FJLnecQ")
                    .setApplicationId("1:3164501932:android:cbea83e95775bcf2bb2c09")
                    .setProjectId("shandilya-pooja-booking")
                    .setGcmSenderId("3164501932")
                    .setStorageBucket("shandilya-pooja-booking.firebasestorage.app")
                    .build();
            FirebaseApp app = FirebaseApp.getApps(this).isEmpty()
                    ? FirebaseApp.initializeApp(this, options)
                    : FirebaseApp.getInstance();
            firebaseAuth = FirebaseAuth.getInstance(app);
            firestore = FirebaseFirestore.getInstance(app);
        } catch (Exception e) {
            Toast.makeText(this, "Firebase शुरू नहीं हो पाया: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void saveBookingToFirebase(String name, String phone, String address, String extra,
                                       String puja, String date, String time, Runnable onSaved) {
        if (firebaseAuth == null || firestore == null) {
            Toast.makeText(this, "Firebase कनेक्शन उपलब्ध नहीं है।", Toast.LENGTH_LONG).show();
            return;
        }
        if (firebaseAuth.getCurrentUser() != null) {
            writeBooking(name, phone, address, extra, puja, date, time, onSaved);
        } else {
            firebaseAuth.signInAnonymously().addOnSuccessListener(result ->
                    writeBooking(name, phone, address, extra, puja, date, time, onSaved))
                .addOnFailureListener(error -> Toast.makeText(this,
                    "साइन-इन नहीं हुआ: " + error.getMessage(), Toast.LENGTH_LONG).show());
        }
    }

    private void writeBooking(String name, String phone, String address, String extra,
                              String puja, String date, String time, Runnable onSaved) {
        Map<String, Object> booking = new HashMap<>();
        booking.put("customerName", name);
        booking.put("customerPhone", phone);
        booking.put("address", address);
        booking.put("notes", extra);
        booking.put("pujaName", puja);
        booking.put("bookingDate", date);
        booking.put("bookingTime", time);
        booking.put("status", "नई बुकिंग");
        booking.put("createdAt", com.google.firebase.Timestamp.now());
        booking.put("createdBy", firebaseAuth.getCurrentUser().getUid());
        firestore.collection("bookings").add(booking)
            .addOnSuccessListener(document -> onSaved.run())
            .addOnFailureListener(error -> Toast.makeText(this,
                "बुकिंग Database में सेव नहीं हुई: " + error.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void addPujas() {
        add("दैनिक एवं विशेष पूजा",
            "गणेश पूजा", "लक्ष्मी पूजा", "सत्यनारायण कथा", "शिव पूजा",
            "रुद्राभिषेक", "दुर्गा पूजा", "नवग्रह पूजा", "शनि पूजा",
            "हनुमान पूजा", "विष्णु पूजा");
        add("गृह एवं व्यापार पूजा",
            "गृह प्रवेश पूजा", "वास्तु शांति", "भूमि पूजन", "नींव पूजन",
            "दुकान उद्घाटन पूजा", "ऑफिस उद्घाटन पूजा", "वाहन पूजा");
        add("पाठ एवं जाप",
            "सुंदरकांड पाठ", "अखंड रामायण पाठ", "भागवत कथा",
            "दुर्गा सप्तशती पाठ", "चंडी पाठ", "महामृत्युंजय जाप",
            "गायत्री जाप", "विष्णु सहस्रनाम");
        add("हवन एवं यज्ञ",
            "नवचंडी यज्ञ", "शतचंडी यज्ञ");
        add("त्योहार पूजा",
            "दीपावली पूजा", "धनतेरस पूजा", "गोवर्धन पूजा");
        add("संस्कार एवं पारिवारिक पूजा",
            "नामकरण संस्कार", "अन्नप्राशन संस्कार", "मुंडन संस्कार",
            "जनेऊ संस्कार", "विवाह संस्कार", "जन्मदिन पूजा");
        add("शांति एवं दोष निवारण",
            "महामृत्युंजय शांति", "कालसर्प दोष पूजा",
            "पितृ दोष निवारण", "श्राद्ध एवं तर्पण");
    }

    private void add(String category, String... names) {
        for (String n : names) {
            pujas.add(new Puja(category, n,
                n + " के लिए पंडित जी से विधि, समय और आवश्यक सामग्री की जानकारी प्राप्त करें।",
                "पूजा के अनुसार रोली, मौली, अक्षत, पुष्प, फल, दीपक, घी, धूप, नारियल एवं अन्य सामग्री।"));
        }
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(1, gold);
        return d;
    }

    private TextView txt(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private void setup() {
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 24);
        layout.setBackgroundColor(cream);
        scroll.addView(layout);
        setContentView(scroll);
    }

    private void logo() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(12, 22, 12, 22);
        box.setBackground(bg(navy, 22));

        String[] lines = {"ॐ", "श्री गणेशाय नमः", "S G",
                "SHANDILYA GROUP", "पूजा बुकिंग एवं पंडित सेवा",
                "✦  ☾  ✧  ॐ  ✧  ☽  ✦"};
        int[] sizes = {32, 17, 44, 21, 15, 18};
        for (int i = 0; i < lines.length; i++) {
            TextView t = txt(lines[i], sizes[i], i == 0 || i == 2 || i == 5 ? gold : Color.WHITE, true);
            if (i == 4) t.setTextColor(gold);
            t.setGravity(Gravity.CENTER);
            box.addView(t);
        }
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = 16;
        layout.addView(box, p);
    }

    private void heading(String s) {
        TextView t = txt(s, 20, navy, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, 15, 0, 10);
        layout.addView(t);
    }

    private void button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(navy));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 5, 0, 5);
        layout.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    private void home() {
        setup();
        logo();

        TextView welcome = txt("आपकी पूजा, हमारी सेवा", 22, navy, true);
        welcome.setGravity(Gravity.CENTER);
        layout.addView(welcome);

        TextView detail = txt("गुरुग्राम और आसपास पूजा के लिए पंडित बुक करें", 14, Color.DKGRAY, false);
        detail.setGravity(Gravity.CENTER);
        detail.setPadding(0, 8, 0, 10);
        layout.addView(detail);

        button("🙏  पूजा बुक करें", () -> allPujas());
        heading("लोकप्रिय पूजा सेवाएँ");
        String[] popular = {"सत्यनारायण कथा", "गृह प्रवेश पूजा", "विवाह संस्कार",
                "सुंदरकांड पाठ", "रुद्राभिषेक", "नामकरण संस्कार"};
        for (String name : popular) serviceButton(name);

        button("सभी पूजा देखें (40 सेवाएँ)", () -> allPujas());

        heading("लॉगिन");
        button("पंडित जी लॉगिन", () -> infoPage("पंडित जी पोर्टल",
                "पंडित जी का रजिस्ट्रेशन, प्रोफाइल और बुकिंग प्रबंधन अगली सुविधा में जोड़ा जाएगा।"));
        button("Admin लॉगिन", () -> infoPage("Admin पोर्टल",
                "Admin के लिए बुकिंग, पंडित, भुगतान और शिकायत प्रबंधन अगली सुविधा में जोड़ा जाएगा।"));
        button("ग्राहक बुकिंग", () -> allPujas());

        TextView footer = txt("SHANDILYA GROUP  •  GURUGRAM\n॥ धर्मो रक्षति रक्षितः ॥",
                13, gold, true);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 22, 0, 8);
        layout.addView(footer);
    }

    private void serviceButton(String name) {
        TextView t = txt("🪔  " + name + "     ›", 16, navy, true);
        t.setPadding(14, 14, 14, 14);
        t.setBackground(bg(Color.WHITE, 12));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 4, 0, 4);
        layout.addView(t, p);
        t.setOnClickListener(v -> pujaDetails(name));
    }

    private void allPujas() {
        setup();
        heading("सभी पूजा सेवाएँ");
        String current = "";
        for (Puja p : pujas) {
            if (!p.category.equals(current)) {
                current = p.category;
                TextView h = txt(current, 17, gold, true);
                h.setPadding(4, 16, 4, 6);
                layout.addView(h);
            }
            serviceButton(p.name);
        }
        button("होम पर वापस जाएँ", () -> home());
    }

    private Puja findPuja(String name) {
        for (Puja p : pujas) if (p.name.equals(name)) return p;
        return new Puja("पूजा सेवा", name,
                "इस पूजा की विधि और समय पंडित जी से तय करें।",
                "रोली, मौली, अक्षत, पुष्प, फल, दीपक, धूप एवं पूजा अनुसार सामग्री।");
    }

    private void pujaDetails(String name) {
        Puja p = findPuja(name);
        selectedPuja = p.name;
        setup();
        logo();
        heading(p.name);
        TextView category = txt("श्रेणी: " + p.category, 14, gold, true);
        layout.addView(category);
        addParagraph("पूजा की जानकारी", p.description);
        addParagraph("सामग्री की सामान्य सूची", p.samagri);
        addParagraph("बुकिंग प्रक्रिया", "तारीख, समय और पूरा पता भरें। आपकी जानकारी WhatsApp पर भेजने के लिए खुलेगी। पंडित जी और दक्षिणा की पुष्टि अलग से की जाएगी।");
        button("इस पूजा की बुकिंग करें", () -> bookingForm(p.name));
        button("सभी पूजा देखें", () -> allPujas());
        button("होम", () -> home());
    }

    private void addParagraph(String title, String body) {
        TextView h = txt(title, 16, navy, true);
        h.setPadding(0, 12, 0, 4);
        layout.addView(h);
        TextView b = txt(body, 14, Color.DKGRAY, false);
        b.setPadding(0, 2, 0, 8);
        layout.addView(b);
    }

    private EditText field(String hint, int inputType) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(15);
        e.setSingleLine(false);
        e.setInputType(inputType);
        e.setPadding(12, 10, 12, 10);
        e.setBackground(bg(Color.WHITE, 12));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 6, 0, 6);
        layout.addView(e, p);
        return e;
    }

    private void bookingForm(String pujaName) {
        selectedPuja = pujaName;
        selectedDate = "";
        selectedTime = "";
        setup();
        heading("पूजा बुकिंग");
        TextView chosen = txt("चुनी गई पूजा: " + pujaName, 16, navy, true);
        chosen.setPadding(0, 4, 0, 10);
        layout.addView(chosen);

        EditText name = field("ग्राहक का पूरा नाम", 1);
        EditText phone = field("ग्राहक का मोबाइल नंबर", 3);
        EditText address = field("पूजा का पूरा पता", 1);
        EditText notes = field("अतिरिक्त जानकारी (वैकल्पिक)", 1);

        button("पूजा की तारीख चुनें", () -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                selectedDate = String.format(Locale.getDefault(), "%02d-%02d-%04d", day, month + 1, year);
                Toast.makeText(this, "तारीख: " + selectedDate, Toast.LENGTH_SHORT).show();
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        button("पूजा का समय चुनें", () -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(this, (view, hour, minute) -> {
                selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
                Toast.makeText(this, "समय: " + selectedTime, Toast.LENGTH_SHORT).show();
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        });

        button("WhatsApp पर बुकिंग भेजें", () -> {
            String n = name.getText().toString().trim();
            String ph = phone.getText().toString().trim();
            String addr = address.getText().toString().trim();
            String extra = notes.getText().toString().trim();

            if (n.isEmpty() || ph.isEmpty() || addr.isEmpty() ||
                    selectedDate.isEmpty() || selectedTime.isEmpty()) {
                Toast.makeText(this, "नाम, मोबाइल, पता, तारीख और समय भरें।", Toast.LENGTH_LONG).show();
                return;
            }
            if (ph.length() < 10) {
                Toast.makeText(this, "सही मोबाइल नंबर भरें।", Toast.LENGTH_SHORT).show();
                return;
            }

            String message = "॥ श्री गणेशाय नमः ॥\nनई पूजा बुकिंग\n"
                    + "नाम: " + n + "\nमोबाइल: " + ph
                    + "\nपूजा: " + selectedPuja
                    + "\nतारीख: " + selectedDate
                    + "\nसमय: " + selectedTime
                    + "\nपता: " + addr
                    + (extra.isEmpty() ? "" : "\nअन्य जानकारी: " + extra)
                    + "\n\nShandilya Group Pooja Booking";

            saveBookingToFirebase(n, ph, addr, extra, selectedPuja, selectedDate, selectedTime, () -> {
                Toast.makeText(this, "बुकिंग ऑनलाइन सेव हो गई।", Toast.LENGTH_SHORT).show();
                try {
                    String url = "https://wa.me/" + bookingPhone + "?text="
                            + URLEncoder.encode(message, "UTF-8");
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                } catch (Exception ex) {
                    Toast.makeText(this, "बुकिंग सेव है, लेकिन WhatsApp नहीं खुला।", Toast.LENGTH_LONG).show();
                }
            });
        });

        button("वापस जाएँ", () -> pujaDetails(pujaName));
    }

    private void infoPage(String title, String message) {
        setup();
        heading(title);
        addParagraph("जानकारी", message);
        button("होम पर वापस जाएँ", () -> home());
    }

    @Override
    public void onBackPressed() {
        home();
    }
}
