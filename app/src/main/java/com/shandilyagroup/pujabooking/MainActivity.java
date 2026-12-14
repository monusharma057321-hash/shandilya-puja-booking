package com.shandilyagroup.pujabooking;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.Phonenumber;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import java.util.Collections;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.FirebaseUser;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {

    private final int navy = Color.rgb(7, 27, 73);
    private final int gold = Color.rgb(205, 163, 75);
    private final int cream = Color.rgb(250, 247, 239);
    private final String bookingPhone = "917357299479";
    private LinearLayout layout;
    private boolean darkHomeMode = false;
    private final Handler headerHandler = new Handler(Looper.getMainLooper());
    private Runnable headerTextRunnable;
    private String appLanguage = "hi";
    private String selectedPuja = "";
    private String selectedDate = "";
    private String selectedTime = "";
    private FirebaseFirestore firestore;
    private FirebaseStorage firebaseStorage;
    private Uri selectedProfileImage;
    private ImageView profilePhotoPreview;
    private String profilePhotoRole = "";

    private FirebaseAuth firebaseAuth;
    private AlertDialog otpDialog;
    private boolean phoneVerifiedAutomatically = false;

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
        appLanguage = getSharedPreferences("app_settings", MODE_PRIVATE).getString("language", "hi");
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        initFirebase();
        addPujas();
        home();
    }

    private void initFirebase() {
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
            firestore = FirebaseFirestore.getInstance(app);
            firebaseStorage = FirebaseStorage.getInstance(app);
            firebaseAuth = FirebaseAuth.getInstance(app);
        } catch (Exception e) {
            firestore = null;
        }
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
            String[] info = PujaCatalog.details(n);
            pujas.add(new Puja(category, n, info[0], info[1]));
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

    private boolean isEnglish() {
        return "en".equals(appLanguage);
    }

    private String tr(String hindi, String english) {
        return isEnglish() ? english : hindi;
    }

    private String categoryLabel(String hindi) {
        if (!isEnglish()) return hindi;
        switch (hindi) {
            case "दैनिक एवं विशेष पूजा": return "Daily & Special Puja";
            case "गृह एवं व्यापार पूजा": return "Home & Business Puja";
            case "पाठ एवं जाप": return "Recitation & Chanting";
            case "हवन एवं यज्ञ": return "Havan & Yajna";
            case "त्योहार पूजा": return "Festival Puja";
            case "संस्कार एवं पारिवारिक पूजा": return "Family Ceremonies";
            case "शांति एवं दोष निवारण": return "Peace & Dosha Remedies";
            default: return hindi;
        }
    }

    private String pujaLabel(String hindi) {
        if (!isEnglish()) return hindi;
        switch (hindi) {
            case "गणेश पूजा": return "Ganesh Puja";
            case "लक्ष्मी पूजा": return "Lakshmi Puja";
            case "सत्यनारायण कथा": return "Satyanarayan Katha";
            case "शिव पूजा": return "Shiva Puja";
            case "रुद्राभिषेक": return "Rudrabhishek";
            case "दुर्गा पूजा": return "Durga Puja";
            case "नवग्रह पूजा": return "Navgraha Puja";
            case "शनि पूजा": return "Shani Puja";
            case "हनुमान पूजा": return "Hanuman Puja";
            case "विष्णु पूजा": return "Vishnu Puja";
            case "गृह प्रवेश पूजा": return "Griha Pravesh Puja";
            case "वास्तु शांति": return "Vastu Shanti";
            case "भूमि पूजन": return "Bhumi Pujan";
            case "नींव पूजन": return "Foundation Puja";
            case "दुकान उद्घाटन पूजा": return "Shop Opening Puja";
            case "ऑफिस उद्घाटन पूजा": return "Office Opening Puja";
            case "वाहन पूजा": return "Vehicle Puja";
            case "सुंदरकांड पाठ": return "Sundarkand Recitation";
            case "अखंड रामायण पाठ": return "Akhand Ramayan Recitation";
            case "भागवत कथा": return "Bhagwat Katha";
            case "दुर्गा सप्तशती पाठ": return "Durga Saptashati Recitation";
            case "चंडी पाठ": return "Chandi Path";
            case "महामृत्युंजय जाप": return "Mahamrityunjaya Jaap";
            case "गायत्री जाप": return "Gayatri Jaap";
            case "विष्णु सहस्रनाम": return "Vishnu Sahasranama";
            case "नवचंडी यज्ञ": return "Navchandi Yajna";
            case "शतचंडी यज्ञ": return "Shatchandi Yajna";
            case "दीपावली पूजा": return "Diwali Puja";
            case "धनतेरस पूजा": return "Dhanteras Puja";
            case "गोवर्धन पूजा": return "Govardhan Puja";
            case "नामकरण संस्कार": return "Naming Ceremony";
            case "अन्नप्राशन संस्कार": return "Annaprashan Ceremony";
            case "मुंडन संस्कार": return "Mundan Ceremony";
            case "जनेऊ संस्कार": return "Janeu Ceremony";
            case "विवाह संस्कार": return "Wedding Ceremony";
            case "जन्मदिन पूजा": return "Birthday Puja";
            case "महामृत्युंजय शांति": return "Mahamrityunjaya Shanti";
            case "कालसर्प दोष पूजा": return "Kaal Sarp Dosha Puja";
            case "पितृ दोष निवारण": return "Pitru Dosha Remedy";
            case "श्राद्ध एवं तर्पण": return "Shraddha & Tarpan";
            default: return hindi;
        }
    }

    private void showLanguagePicker() {
        String[] languages = {"हिन्दी", "English"};
        new AlertDialog.Builder(this)
                .setTitle("भाषा चुनें / Choose Language")
                .setSingleChoiceItems(languages, isEnglish() ? 1 : 0,
                        (dialog, which) -> {
                            appLanguage = which == 1 ? "en" : "hi";
                            getSharedPreferences("app_settings", MODE_PRIVATE)
                                    .edit().putString("language", appLanguage).apply();
                            dialog.dismiss();
                            home();
                            Toast.makeText(this,
                                    isEnglish() ? "Language saved" : "भाषा सुरक्षित हो गई",
                                    Toast.LENGTH_SHORT).show();
                        })
                .setNegativeButton("बंद करें / Close", null)
                .show();
    }

    private void setup() {
        setup(false);
    }

    private void setup(boolean isHome) {
        darkHomeMode = isHome;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(isHome ? Color.rgb(5, 12, 29) : cream);

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(v.getPaddingLeft(), insets.getSystemWindowInsetTop(),
                    v.getPaddingRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(8), dp(5), dp(8), dp(5));
        top.setMinimumHeight(dp(88));
        top.setBackground(bg(isHome ? Color.rgb(5, 12, 29) : Color.rgb(7, 27, 73), 0));

        TextView menuButton = txt("☰", 30, gold, true);
        menuButton.setGravity(Gravity.CENTER);
        menuButton.setOnClickListener(v -> showAppMenu());
        top.addView(menuButton, new LinearLayout.LayoutParams(dp(48), dp(52)));

        LinearLayout brandBox = new LinearLayout(this);
        brandBox.setOrientation(LinearLayout.VERTICAL);
        brandBox.setGravity(Gravity.CENTER);
        brandBox.setPadding(dp(5), dp(5), dp(5), dp(5));

        TextView brand = txt("✦ SHANDILYA GROUP ✦", 18, gold, true);
        brand.setGravity(Gravity.CENTER);
        brand.setSingleLine(true);
        brandBox.addView(brand, new LinearLayout.LayoutParams(-1, dp(30)));

        TextView rotatingTagline = txt("पूजा बुकिंग एवं पंडित सेवा", 11, Color.WHITE, true);
        rotatingTagline.setGravity(Gravity.CENTER);
        rotatingTagline.setSingleLine(true);
        brandBox.addView(rotatingTagline, new LinearLayout.LayoutParams(-1, dp(24)));

        String[] headerMessages = {
                "पूजा बुकिंग एवं पंडित सेवा",
                "जन्म कुंडली एवं ज्योतिष परामर्श",
                "कुंडली मिलान एवं गुण मिलान",
                "शुभ मुहूर्त एवं पूजा उपाय",
                "अनुभवी पंडित जी की सेवा"
        };
        headerHandler.removeCallbacksAndMessages(null);
        headerTextRunnable = new Runnable() {
            int messageIndex = 0;
            @Override public void run() {
                messageIndex = (messageIndex + 1) % headerMessages.length;
                rotatingTagline.animate().alpha(0f).setDuration(180)
                        .withEndAction(() -> {
                            rotatingTagline.setText(headerMessages[messageIndex]);
                            rotatingTagline.animate().alpha(1f).setDuration(250).start();
                        }).start();
                headerHandler.postDelayed(this, 2500);
            }
        };
        headerHandler.postDelayed(headerTextRunnable, 2500);

        top.addView(brandBox, new LinearLayout.LayoutParams(0, -1, 1f));

        FrameLayout walletBox = new FrameLayout(this);
        android.widget.ImageView walletIcon = new android.widget.ImageView(this);
        walletIcon.setImageResource(R.drawable.ic_wallet_gold);
        walletIcon.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        FrameLayout.LayoutParams walletIconParams =
                new FrameLayout.LayoutParams(dp(42), dp(42), Gravity.CENTER);
        walletBox.addView(walletIcon, walletIconParams);
        TextView walletBalance = txt("₹0", 11, gold, true);
        walletBalance.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams walletTextParams =
                new FrameLayout.LayoutParams(dp(27), dp(20), Gravity.CENTER);
        walletTextParams.topMargin = dp(3);
        walletBox.addView(walletBalance, walletTextParams);
        walletBox.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(tr("वॉलेट", "Wallet"))
                        .setMessage(tr("आपका वॉलेट बैलेंस: ₹0",
                                "Your wallet balance: ₹0"))
                        .setPositiveButton("OK", null).show());
        top.addView(walletBox, new LinearLayout.LayoutParams(dp(48), dp(52)));

        FrameLayout notificationBox = new FrameLayout(this);
        android.widget.ImageView bell = new android.widget.ImageView(this);
        bell.setImageResource(R.drawable.ic_bell_gold);
        bell.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        notificationBox.addView(bell, new FrameLayout.LayoutParams(dp(36), dp(42), Gravity.CENTER));
        notificationBox.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(tr("नोटिफिकेशन", "Notifications"))
                        .setMessage(tr("नोटिफिकेशन सुविधा अगले चरण में जोड़ी जाएगी।",
                                "Notifications will be added in the next step."))
                        .setPositiveButton("OK", null).show());
        top.addView(notificationBox, new LinearLayout.LayoutParams(dp(48), dp(52)));

        android.widget.ImageView search = new android.widget.ImageView(this);
        search.setImageResource(R.drawable.ic_search_gold);
        search.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        search.setPadding(dp(6), dp(6), dp(6), dp(6));
        search.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(tr("सर्च", "Search"))
                        .setMessage(tr("सर्च सुविधा अगले चरण में जोड़ी जाएगी।",
                                "Search will be added in the next step."))
                        .setPositiveButton("OK", null).show());
        top.addView(search, new LinearLayout.LayoutParams(dp(48), dp(52)));

        root.addView(top, new LinearLayout.LayoutParams(-1, dp(88)));

        HorizontalScrollView tabScroll = new HorizontalScrollView(this);
        tabScroll.setHorizontalScrollBarEnabled(false);
        tabScroll.setBackgroundColor(isHome ? Color.rgb(10, 22, 46) : Color.WHITE);
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setGravity(Gravity.CENTER_VERTICAL);
        tabs.setPadding(dp(5), dp(5), dp(5), dp(5));

        String[] tabNames = isEnglish()
                ? new String[]{"Home", "2027", "Astroshop", "Consultation", "Reports"}
                : new String[]{"होम", "2027", "एस्ट्रोशॉप", "परामर्श", "रिपोर्ट"};

        for (int i = 0; i < tabNames.length; i++) {
            final int tabIndex = i;
            TextView tab = txt(tabNames[i], 13, isHome ? gold : navy, true);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(dp(15), dp(10), dp(15), dp(10));
            tab.setBackground(bg(isHome ? Color.rgb(25, 39, 66) : Color.rgb(238, 243, 255), 18));

            LinearLayout.LayoutParams tabParams =
                    new LinearLayout.LayoutParams(-2, -2);
            tabParams.setMargins(dp(4), 0, dp(4), 0);
            tabs.addView(tab, tabParams);

            tab.setOnClickListener(v -> {
                if (tabIndex == 0) {
                    home();
                } else {
                    Toast.makeText(this,
                            tabNames[tabIndex] + " - " +
                            tr("अगले चरण में जोड़ेंगे", "Coming in the next step"),
                            Toast.LENGTH_SHORT).show();
                }
            });
        }

        tabScroll.addView(tabs);
        root.addView(tabScroll, new LinearLayout.LayoutParams(-1, -2));



        HorizontalScrollView featureScroll = new HorizontalScrollView(this);
        featureScroll.setHorizontalScrollBarEnabled(false);
        featureScroll.setFillViewport(false);
        featureScroll.setBackgroundColor(isHome ? Color.rgb(8, 18, 38) : Color.rgb(248, 250, 255));

        LinearLayout featureRow = new LinearLayout(this);
        featureRow.setOrientation(LinearLayout.HORIZONTAL);
        featureRow.setGravity(Gravity.CENTER_VERTICAL);
        featureRow.setPadding(dp(7), dp(10), dp(7), dp(10));

        String[][] mainFeatures = {
            {"ic_kundli_gold", "कुंडली AI"},
            {"ic_match_gold", "कुंडली मिलान"},
            {"ic_rashifal_gold", "राशिफल"},
            {"ic_faladesh_gold", "फलादेश"},
            {"ic_puja_gold", "पूजा बुकिंग"},
            {"ic_puja_upay_gold", "पूजा एवं उपाय"},
            {"ic_partnership_gold", "बिजनेस पार्टनरशिप"},
            {"ic_health_gold", "स्वास्थ्य"},
            {"ic_progress_gold", "प्रगति एवं सफलता"},
            {"ic_legal_gold", "कानूनी सलाह"},
            {"ic_muhurat_gold", "शुभ मुहूर्त"},
            {"ic_pandit_gold", "पंडित सेवा"},
            {"ic_jyotish_gold", "ज्योतिष परामर्श"},
            {"ic_fitness_gold", "फिटनेस एवं स्वास्थ्य"},
            {"ic_career_gold", "करियर एवं व्यवसाय"},
            {"ic_favorites_gold", "पसंदीदा सेवाएँ"}
        };

        int[] featureColors = {
            Color.rgb(237, 228, 255),
            Color.rgb(255, 230, 239),
            Color.rgb(255, 244, 214),
            Color.rgb(224, 240, 255),
            Color.rgb(225, 244, 231)
        };

        for (int i = 0; i < (isHome ? 5 : mainFeatures.length); i++) {
            final int featureIndex = i;

            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setPadding(dp(2), dp(3), dp(2), dp(3));

            if (isHome) {
                ImageView symbol = new ImageView(this);
                int iconId = getResources().getIdentifier(
                        mainFeatures[i][0], "drawable", getPackageName());
                symbol.setImageResource(iconId);
                symbol.setScaleType(ImageView.ScaleType.FIT_CENTER);
                item.addView(symbol, new LinearLayout.LayoutParams(dp(48), dp(48)));
            } else {
                TextView symbol = txt("✦", 25, navy, true);
                symbol.setGravity(Gravity.CENTER);
                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(featureColors[i % featureColors.length]);
                symbol.setBackground(circle);
                item.addView(symbol, new LinearLayout.LayoutParams(dp(56), dp(56)));
            }

            TextView label = txt(mainFeatures[i][1], 10,
                    isHome ? Color.WHITE : navy, true);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(2);
            label.setPadding(0, dp(6), 0, 0);
            item.addView(label, new LinearLayout.LayoutParams(-1, dp(34)));

            LinearLayout.LayoutParams itemParams = isHome
                    ? new LinearLayout.LayoutParams(dp(86), -2)
                    : new LinearLayout.LayoutParams(-2, -2);
            featureRow.addView(item, itemParams);

            item.setOnClickListener(v -> {
                if (featureIndex == 0) {
                    startActivity(new Intent(this, KundliActivity.class));
                } else if (featureIndex == 4) {
                    allPujas();
                } else {
                    String feature = mainFeatures[featureIndex][1];
                    new AlertDialog.Builder(this)
                            .setTitle(feature)
                            .setMessage(tr(
                                "यह सुविधा अगले चरण में विकसित करेंगे।",
                                "We will develop this feature in the next step."))
                            .setPositiveButton("OK", null)
                            .show();
                }
            });
        }

        featureScroll.addView(featureRow, new HorizontalScrollView.LayoutParams(-2, -2));
        root.addView(featureScroll, new LinearLayout.LayoutParams(-1, -2));


        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 20);
        layout.setBackgroundColor(isHome ? Color.rgb(5, 12, 29) : cream);
        scroll.addView(layout, new ScrollView.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setBackgroundColor(isHome ? Color.rgb(5, 12, 29) : Color.rgb(7, 27, 73));
        nav.setPadding(0, dp(6), 0, dp(20));
        String[][] items = isEnglish()
                ? new String[][]{{"⌂", "Home"}, {"✧", "AI Jyotishi"}, {"◉", "Live"}, {"?", "Ask"}, {"▣", "My Bookings"}}
                : new String[][]{{"⌂", "होम"}, {"✧", "AI ज्योतिषी"}, {"◉", "लाइव"}, {"?", "पूछें"}, {"▣", "मेरी बुकिंग"}};

        for (int i = 0; i < items.length; i++) {
            final int index = i;
            LinearLayout tab = new LinearLayout(this);
            tab.setOrientation(LinearLayout.VERTICAL);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(dp(2), dp(6), dp(2), dp(6));

            TextView symbol = txt(items[i][0], 21, gold, true);
            symbol.setGravity(Gravity.CENTER);
            TextView label = txt(items[i][1], 10, Color.WHITE, true);
            label.setGravity(Gravity.CENTER);
            tab.addView(symbol);
            tab.addView(label);

            tab.setOnClickListener(v -> {
                if (index == 0) {
                    home();
                } else if (index == 1) {
                    startActivity(new Intent(this, KundliActivity.class));
                } else if (index == 2) {
                    Toast.makeText(this, tr("लाइव सुविधा जल्द उपलब्ध होगी।",
                            "Live feature coming soon."), Toast.LENGTH_SHORT).show();
                } else if (index == 3) {
                    scroll.post(() -> scroll.fullScroll(View.FOCUS_UP));
                } else {
                    FirebaseUser u = firebaseAuth == null ? null : firebaseAuth.getCurrentUser();
                    if (u == null) startPhoneLogin("ग्राहक");
                    else firestore.collection("users").document(u.getUid()).get()
                            .addOnSuccessListener(d -> {
                                if ("pandit".equals(d.getString("role"))) panditBookings();
                                else myBookings();
                            });
                }
            });
            nav.addView(tab, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(nav, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
    }

    private void showAppMenu() {
        ScrollView sc = new ScrollView(this);
        sc.setFillViewport(true);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(12), dp(16), dp(22));
        panel.setBackgroundColor(Color.BLACK);
        sc.addView(panel);

        FirebaseUser user = firebaseAuth == null ? null : firebaseAuth.getCurrentUser();

        // Profile header
        LinearLayout profile = new LinearLayout(this);
        profile.setOrientation(LinearLayout.HORIZONTAL);
        profile.setGravity(Gravity.CENTER_VERTICAL);
        profile.setPadding(dp(8), dp(18), dp(8), dp(18));

        ImageView photo = new ImageView(this);
        photo.setImageResource(android.R.drawable.ic_menu_myplaces);
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable photoBg = new GradientDrawable();
        photoBg.setShape(GradientDrawable.OVAL);
        photoBg.setColor(Color.rgb(45, 55, 90));
        photo.setBackground(photoBg);
        photo.setClipToOutline(true);
        profile.addView(photo, new LinearLayout.LayoutParams(dp(76), dp(76)));

        LinearLayout profileInfo = new LinearLayout(this);
        profileInfo.setOrientation(LinearLayout.VERTICAL);
        profileInfo.setPadding(dp(14), 0, 0, 0);

        TextView name = txt(tr("आपका प्रोफाइल", "Your Profile"), 20, Color.WHITE, true);
        TextView phone = txt("", 14, Color.LTGRAY, false);
        TextView accountType = txt(tr("बेसिक", "Basic"), 13, gold, true);
        profileInfo.addView(name);
        profileInfo.addView(phone);
        profileInfo.addView(accountType);
        profile.addView(profileInfo, new LinearLayout.LayoutParams(0, -2, 1f));
        panel.addView(profile);

        View separator = new View(this);
        separator.setBackgroundColor(Color.rgb(75, 75, 75));
        panel.addView(separator, new LinearLayout.LayoutParams(-1, dp(1)));

        if (user != null && firestore != null) {
            phone.setText(user.getPhoneNumber() == null ? "" : user.getPhoneNumber());
            firestore.collection("users").document(user.getUid()).get()
                    .addOnSuccessListener(doc -> {
                        String role = doc.getString("role");
                        boolean pandit = "pandit".equals(role);
                        accountType.setText(pandit
                                ? tr("पंडित अकाउंट", "Pandit Account")
                                : tr("बेसिक", "Basic"));
                        String collection = pandit ? "panditProfiles" : "customerProfiles";
                        firestore.collection(collection).document(user.getUid()).get()
                                .addOnSuccessListener(pr -> {
                                    String n = pr.getString("name");
                                    if (n != null && !n.trim().isEmpty()) name.setText(n);
                                    String url = pr.getString("photoUrl");
                                    if (url != null && !url.isEmpty()) {
                                        com.google.firebase.storage.FirebaseStorage.getInstance()
                                                .getReferenceFromUrl(url).getBytes(3 * 1024 * 1024)
                                                .addOnSuccessListener(bytes -> {
                                                    android.graphics.Bitmap bm =
                                                            android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                                                    if (bm != null) photo.setImageBitmap(bm);
                                                });
                                    }
                                });
                    });
        } else {
            phone.setText("");
            name.setText(tr("लॉगिन करें", "Log in"));
            accountType.setText(tr("बेसिक", "Basic"));
        }

        if (user == null) {
            profile.setOnClickListener(v -> startPhoneLogin("ग्राहक"));
        }

        String[] icons = {
                "⇧", "☷", "♟", "◎", "⬆", "⊘", "✉", "★",
                "♣", "▤", "▦", "⇩", "♧", "●", "▣"
        };

        String[] labels = {
                "अपनी कुण्डली अपलोड करें",
                "आपकी पसंद तय करें",
                "नोटिफिकेशन सेटिंग",
                "भाषा बदलें",
                "प्लान अपग्रेड करें",
                "विज्ञापन हटाएँ",
                "सुझाव दें",
                "ऐप को रेट करें",
                "हमारे बारे में",
                "ज्योतिषी पंजीकरण",
                "अपनी कुंडली चुनें",
                "डाउनलोड",
                "रेफर करें और कमाएँ",
                "मेरा अकाउंट",
                "सब्सक्रिप्शन मैनेज करें"
        };

        for (int i = 0; i < labels.length; i++) {
            final int item = i;

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(4), dp(15), dp(4), dp(15));
            row.setBackgroundColor(Color.BLACK);

            TextView icon = txt(icons[i], 23, Color.WHITE, true);
            icon.setGravity(Gravity.CENTER);
            row.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(34)));

            TextView entry = txt(labels[i], 18, Color.WHITE, true);
            entry.setGravity(Gravity.CENTER_VERTICAL);
            entry.setPadding(dp(12), 0, dp(4), 0);
            row.addView(entry, new LinearLayout.LayoutParams(0, -2, 1f));

            panel.addView(row);

            row.setOnClickListener(v -> {
                if (item == 3) {
                    showLanguagePicker();
                } else if (item == 9) {
                    startPhoneLogin("पंडित");
                } else if (item == 13) {
                    if (user == null) startPhoneLogin("ग्राहक");
                    else firestore.collection("users").document(user.getUid()).get()
                            .addOnSuccessListener(d -> {
                                if ("pandit".equals(d.getString("role"))) panditProfile();
                                else customerProfile();
                            });
                } else if (item == 8) {
                    new AlertDialog.Builder(this).setTitle("Shandilya Group")
                            .setMessage(tr("पूजा बुकिंग एवं पंडित सेवा",
                                    "Puja Booking and Pandit Services"))
                            .setPositiveButton("OK", null).show();
                } else {
                    Toast.makeText(this,
                            tr("यह सुविधा जल्द उपलब्ध होगी।",
                                    "This feature will be available soon."),
                            Toast.LENGTH_SHORT).show();
                }
            });
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(sc)
                .setNegativeButton(tr("बंद करें", "Close"), null)
                .create();
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.black);
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.88),
                    -1);
            dialog.getWindow().setGravity(Gravity.START);
        }
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(gold);
    }

    private View createKundliLogo(int size) {
        FrameLayout emblem = new FrameLayout(this);
        GradientDrawable outer = new GradientDrawable();
        outer.setShape(GradientDrawable.OVAL);
        outer.setColor(navy);
        outer.setStroke(dp(2), gold);
        emblem.setBackground(outer);
        TextView ring = txt("✦  ☽  ✦", 10, gold, true);
        ring.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams ringParams = new FrameLayout.LayoutParams(-1, -1);
        emblem.addView(ring, ringParams);
        TextView center = txt("SG", 19, gold, true);
        center.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams centerParams =
                new FrameLayout.LayoutParams(-1, -1);
        centerParams.setMargins(dp(7), dp(7), dp(7), dp(7));
        GradientDrawable inner = new GradientDrawable();
        inner.setShape(GradientDrawable.OVAL);
        inner.setColor(navy);
        inner.setStroke(dp(1), gold);
        center.setBackground(inner);
        emblem.addView(center, centerParams);
        emblem.setContentDescription("Shandilya Group Kundli Emblem");
        emblem.setLayoutParams(new LinearLayout.LayoutParams(dp(size), dp(size)));
        return emblem;
    }

    private void logo() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(12, 22, 12, 22);
        box.setBackground(bg(navy, 22));

        box.addView(createKundliLogo(104));
        String[] lines = {"ॐ", "श्री गणेशाय नमः",
                "SHANDILYA GROUP", "पूजा बुकिंग एवं पंडित सेवा"};
        int[] sizes = {28, 16, 21, 15};
        for (int i = 0; i < lines.length; i++) {
            TextView t = txt(lines[i], sizes[i],
                    i == 0 || i == 3 ? gold : Color.WHITE, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, dp(5), 0, dp(5));
            box.addView(t);
        }
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = 16;
        layout.addView(box, p);
    }

    private void homeLogo() {
        TextView watermark = txt("ॐ  S G  ✦", 19, gold, true);
        watermark.setGravity(Gravity.CENTER);
        watermark.setAlpha(0.35f);
        watermark.setPadding(0, dp(5), 0, dp(5));
        layout.addView(watermark, new LinearLayout.LayoutParams(-1, dp(34)));
    }

    private void heading(String s) {
        TextView t = txt(s, 20, darkHomeMode ? gold : navy, true);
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



    private void addConsultationSlider(String sectionTitle, String[] icons) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = txt(sectionTitle, 19, Color.WHITE, true);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView arrow = txt("❯", 20, gold, true);
        arrow.setGravity(Gravity.CENTER);
        header.addView(arrow, new LinearLayout.LayoutParams(dp(42), dp(42)));
        layout.addView(header);

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(2), dp(5), dp(2), dp(12));

        for (int i = 0; i < 20; i++) {
            TextView emptyCircle = txt("", 1, gold, false);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(Color.rgb(35, 35, 35));
            circle.setStroke(dp(2), gold);
            emptyCircle.setBackground(circle);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(dp(92), dp(92));
            params.setMargins(dp(10), dp(5), dp(10), dp(5));
            row.addView(emptyCircle, params);
        }

        scroll.addView(row);
        layout.addView(scroll);
        arrow.setOnClickListener(v -> scroll.smoothScrollBy(dp(220), 0));
    }


    private void addHomeShowcase(String titleText, String[] names, boolean articleCards, boolean productCards) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = txt(titleText, 20, Color.WHITE, true);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView arrow = txt("❯", 20, gold, true);
        arrow.setGravity(Gravity.CENTER);
        header.addView(arrow, new LinearLayout.LayoutParams(dp(42), dp(42)));
        layout.addView(header);

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(2), dp(5), dp(2), dp(12));

        int[] productImages = {
                R.drawable.product_gemstones,
                R.drawable.product_bracelet,
                R.drawable.product_rudraksha,
                R.drawable.product_puja,
                R.drawable.product_herbs,
                R.drawable.product_yantra,
                R.drawable.product_mala,
                R.drawable.product_idols,
                R.drawable.product_kundli
        };

        int[] reportImages = {
                R.drawable.report_brihat_kundli,
                R.drawable.report_raj_yog,
                R.drawable.report_varsh_patrika,
                R.drawable.report_varshik_kundli,
                R.drawable.report_shani,
                R.drawable.report_shishu_kundli,
                R.drawable.report_career_professional,
                R.drawable.report_shrimad_bhagwat_geeta,
                R.drawable.report_ramayan,
                R.drawable.report_love_romance
        };

        for (int i = 0; i < names.length; i++) {
            String name = names[i];
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setPadding(dp(5), dp(5), dp(5), dp(5));

            if (articleCards) {
                TextView image = txt("✦", 34, navy, true);
                image.setGravity(Gravity.CENTER);
                image.setBackground(bg(Color.rgb(250, 244, 225), 10));
                item.addView(image, new LinearLayout.LayoutParams(dp(220), dp(125)));

                TextView label = txt(name, 15, Color.WHITE, true);
                label.setMaxLines(2);
                label.setGravity(Gravity.CENTER);
                item.addView(label, new LinearLayout.LayoutParams(dp(220), dp(55)));
                row.addView(item, new LinearLayout.LayoutParams(dp(230), -2));
            } else if (productCards) {
                FrameLayout photoFrame = new FrameLayout(this);

                GradientDrawable border = new GradientDrawable();
                border.setShape(GradientDrawable.OVAL);
                border.setColor(Color.rgb(35, 35, 35));
                border.setStroke(dp(2), gold);
                photoFrame.setBackground(border);

                ImageView image = new ImageView(this);
                image.setImageResource(productImages[i % productImages.length]);
                image.setScaleType(ImageView.ScaleType.CENTER_CROP);

                GradientDrawable clip = new GradientDrawable();
                clip.setShape(GradientDrawable.OVAL);
                clip.setColor(Color.WHITE);
                image.setBackground(clip);
                image.setClipToOutline(true);

                FrameLayout.LayoutParams photoParams =
                        new FrameLayout.LayoutParams(
                                dp(106), dp(106), Gravity.CENTER);
                photoFrame.addView(image, photoParams);

                item.addView(photoFrame,
                        new LinearLayout.LayoutParams(dp(112), dp(112)));

                TextView label = txt(name, 15, Color.WHITE, true);
                label.setGravity(Gravity.CENTER);
                label.setMaxLines(2);
                item.addView(label, new LinearLayout.LayoutParams(dp(120), dp(48)));
                row.addView(item, new LinearLayout.LayoutParams(dp(128), -2));
            } else if (titleText.equals("रिपोर्ट्स") || titleText.equals("Reports")) {
                ImageView image = new ImageView(this);
                image.setImageResource(reportImages[i]);
                image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                item.addView(image, new LinearLayout.LayoutParams(dp(118), dp(170)));

                TextView label = txt(name, 14, Color.WHITE, true);
                label.setGravity(Gravity.CENTER);
                label.setMaxLines(2);
                item.addView(label, new LinearLayout.LayoutParams(dp(130), dp(48)));
                row.addView(item, new LinearLayout.LayoutParams(dp(138), -2));
            } else {
                TextView image = txt("✧", 36, gold, true);
                image.setGravity(Gravity.CENTER);
                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(Color.rgb(35, 35, 35));
                circle.setStroke(dp(2), gold);
                image.setBackground(circle);
                item.addView(image, new LinearLayout.LayoutParams(dp(112), dp(112)));

                TextView label = txt(name, 15, Color.WHITE, true);
                label.setGravity(Gravity.CENTER);
                label.setMaxLines(2);
                item.addView(label, new LinearLayout.LayoutParams(dp(120), dp(48)));
                row.addView(item, new LinearLayout.LayoutParams(dp(128), -2));
            }
        }

        scroll.addView(row);
        layout.addView(scroll);
        arrow.setOnClickListener(v -> scroll.smoothScrollBy(dp(220), 0));
    }

    private void addVideoShowcase(String titleText, String[] names) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = txt(titleText, 20, Color.WHITE, true);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView arrow = txt("❯", 20, gold, true);
        arrow.setGravity(Gravity.CENTER);
        header.addView(arrow, new LinearLayout.LayoutParams(dp(42), dp(42)));
        layout.addView(header);

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(2), dp(5), dp(2), dp(12));

        int[][] colors = {
                {Color.rgb(10, 35, 95), Color.rgb(35, 90, 170)},
                {Color.rgb(90, 20, 35), Color.rgb(180, 65, 45)},
                {Color.rgb(10, 75, 80), Color.rgb(20, 145, 135)},
                {Color.rgb(65, 25, 100), Color.rgb(130, 65, 175)}
        };

        for (int i = 0; i < names.length; i++) {
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setPadding(dp(3), dp(3), dp(3), dp(3));

            FrameLayout thumbnail = new FrameLayout(this);
            GradientDrawable background = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    colors[i % colors.length]);
            background.setCornerRadius(dp(12));
            thumbnail.setBackground(background);

            TextView symbol = txt("✦", 38, Color.WHITE, true);
            symbol.setGravity(Gravity.CENTER);
            thumbnail.addView(symbol, new FrameLayout.LayoutParams(
                    -1, -1));

            TextView play = txt("▶", 25, Color.WHITE, true);
            play.setGravity(Gravity.CENTER);
            play.setBackground(bg(Color.rgb(220, 55, 45), 30));
            FrameLayout.LayoutParams playParams =
                    new FrameLayout.LayoutParams(dp(54), dp(42), Gravity.CENTER);
            thumbnail.addView(play, playParams);

            item.addView(thumbnail,
                    new LinearLayout.LayoutParams(dp(220), dp(135)));

            TextView label = txt(names[i], 15, Color.WHITE, true);
            label.setGravity(Gravity.CENTER_VERTICAL);
            label.setMaxLines(2);
            label.setPadding(dp(2), dp(7), dp(2), dp(4));
            item.addView(label, new LinearLayout.LayoutParams(dp(220), dp(55)));

            row.addView(item, new LinearLayout.LayoutParams(dp(230), -2));

            final String videoName = names[i];
            item.setOnClickListener(v ->
                    new AlertDialog.Builder(this)
                            .setTitle(videoName)
                            .setMessage(tr("वीडियो लिंक अगले चरण में जोड़ा जाएगा।",
                                           "Video link will be added in the next step."))
                            .setPositiveButton("OK", null).show());
        }

        scroll.addView(row);
        layout.addView(scroll);
        arrow.setOnClickListener(v -> scroll.smoothScrollBy(dp(230), 0));
    }


    private void addOtherSection() {
        heading(tr("अन्य", "More"));

        String[][] firstRow = {
                {"☀", "दैनिक पंचांग"},
                {"☎", "ज्योतिषी से बात करें"},
                {"📖", "बृहत कुंडली"},
                {"▤", "दैनिक नोट्स"},
                {"", ""}, {"", ""}, {"", ""}, {"", ""}, {"", ""}
        };

        String[][] secondRow = {
                {"?", "प्रश्न पूछें"},
                {"AI+", "कुंडली एआई+"},
                {"३१", "अंक शास्त्र"},
                {"PDF", "मुफ्त 50+ पृष्ठ"},
                {"", ""}, {"", ""}, {"", ""}, {"", ""}
        };

        String[][][] rows = {firstRow, secondRow};

        for (String[][] features : rows) {
            HorizontalScrollView scroll = new HorizontalScrollView(this);
            scroll.setHorizontalScrollBarEnabled(false);
            scroll.setFillViewport(false);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(2), dp(8), dp(2), dp(12));

            for (String[] feature : features) {
                final String featureName = feature[1];

                LinearLayout item = new LinearLayout(this);
                item.setOrientation(LinearLayout.VERTICAL);
                item.setGravity(Gravity.CENTER);
                item.setPadding(dp(2), dp(3), dp(2), dp(3));

                TextView symbol = txt(
                        feature[0], 30, Color.rgb(255, 190, 0), true);
                symbol.setGravity(Gravity.CENTER);

                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(Color.rgb(35, 35, 35));
                symbol.setBackground(circle);

                item.addView(symbol,
                        new LinearLayout.LayoutParams(dp(88), dp(88)));

                TextView label = txt(featureName, 13, Color.WHITE, true);
                label.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
                label.setMaxLines(2);
                label.setPadding(0, dp(7), 0, 0);
                item.addView(label,
                        new LinearLayout.LayoutParams(-1, dp(46)));

                row.addView(item,
                        new LinearLayout.LayoutParams(dp(100), -2));

                if (!featureName.isEmpty()) {
                    item.setOnClickListener(v ->
                            new AlertDialog.Builder(this)
                                    .setTitle(featureName)
                                    .setMessage(tr(
                                            "यह सुविधा अगले चरण में जोड़ी जाएगी।",
                                            "This feature will be added in a future update."))
                                    .setPositiveButton("OK", null).show());
                }
            }

            scroll.addView(row);
            layout.addView(scroll,
                    new LinearLayout.LayoutParams(-1, -2));
        }

        TextView share = txt(
                tr("दोस्तों के साथ ऐप शेयर करें     ➜",
                   "Share app with friends     ➜"),
                20, Color.BLACK, true);
        share.setGravity(Gravity.CENTER);
        share.setPadding(dp(12), dp(18), dp(12), dp(18));
        share.setBackground(bg(Color.rgb(255, 190, 0), 14));

        LinearLayout.LayoutParams shareParams =
                new LinearLayout.LayoutParams(-1, -2);
        shareParams.setMargins(dp(5), dp(18), dp(5), dp(28));
        layout.addView(share, shareParams);

        share.setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT,
                    "Shandilya Group पूजा बुकिंग ऐप डाउनलोड करें।");
            startActivity(Intent.createChooser(send,
                    tr("ऐप शेयर करें", "Share app")));
        });
    }

    private void homeHero() {
        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setPadding(dp(17), dp(17), dp(12), dp(17));

        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(7, 27, 73), Color.rgb(30, 76, 137)});
        gradient.setCornerRadius(dp(18));
        banner.setBackground(gradient);
        banner.setElevation(dp(4));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        TextView tag = txt("✦ SHANDILYA AI ✦", 10, Color.rgb(244, 205, 112), true);
        content.addView(tag);

        TextView title = txt(
                tr("अपनी कुंडली को जानें", "Discover Your Horoscope"),
                19, Color.WHITE, true);
        title.setPadding(0, dp(7), 0, dp(5));
        content.addView(title);

        TextView description = txt(
                tr("ज्योतिष और AI के साथ पाएं जीवन के सवालों के जवाब",
                   "Explore life's questions with astrology and AI"),
                11, Color.WHITE, false);
        description.setMaxLines(2);
        content.addView(description);

        TextView action = txt(
                tr("अभी कुंडली बनाएं  →", "Create Kundli  →"),
                12, Color.WHITE, true);
        action.setGravity(Gravity.CENTER);
        action.setPadding(dp(13), dp(9), dp(13), dp(9));
        action.setBackground(bg(Color.rgb(180, 128, 40), 18));

        LinearLayout.LayoutParams actionParams =
                new LinearLayout.LayoutParams(-2, -2);
        actionParams.setMargins(0, dp(12), 0, 0);
        content.addView(action, actionParams);

        banner.addView(content, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView symbol = txt("🔮", 48, Color.WHITE, true);
        symbol.setGravity(Gravity.CENTER);
        banner.addView(symbol, new LinearLayout.LayoutParams(dp(70), dp(85)));

        LinearLayout.LayoutParams bannerParams =
                new LinearLayout.LayoutParams(-1, -2);
        bannerParams.setMargins(0, dp(5), 0, dp(12));
        layout.addView(banner, bannerParams);

        banner.setOnClickListener(v ->
                startActivity(new Intent(this, KundliActivity.class)));
        action.setOnClickListener(v ->
                startActivity(new Intent(this, KundliActivity.class)));
    }

    private void home() {
        setup(true);
        // ASTROLOGY HOME - reference inspired layout
        layout.setPadding(dp(10), dp(10), dp(10), dp(20));

        EditText question = new EditText(this);
        question.setSingleLine(true);
        question.setTextSize(14);
        question.setHint(tr("अपना ज्योतिष प्रश्न यहाँ लिखें...",
                            "Ask your astrology question..."));
        question.setHintTextColor(Color.LTGRAY);
        question.setTextColor(Color.WHITE);
        question.setPadding(dp(14), dp(10), dp(8), dp(10));
        question.setBackgroundColor(Color.rgb(25, 35, 55));

        LinearLayout askBox = new LinearLayout(this);
        askBox.setOrientation(LinearLayout.HORIZONTAL);
        askBox.setGravity(Gravity.CENTER_VERTICAL);
        askBox.setPadding(dp(5), dp(4), dp(5), dp(4));
        askBox.setBackground(bg(Color.rgb(25, 35, 55), 12));
        askBox.addView(question, new LinearLayout.LayoutParams(0, dp(48), 1f));

        TextView askButton = txt("➤", 22, navy, true);
        askButton.setGravity(Gravity.CENTER);
        askButton.setBackground(bg(gold, 10));
        askBox.addView(askButton, new LinearLayout.LayoutParams(dp(48), dp(44)));
        LinearLayout.LayoutParams askParams =
                new LinearLayout.LayoutParams(-1, -2);
        askParams.setMargins(0, dp(8), 0, dp(12));
        layout.addView(askBox, askParams);

        askButton.setOnClickListener(v -> {
            String q = question.getText().toString().trim();
            if (q.isEmpty()) {
                question.setError(tr("अपना प्रश्न लिखें", "Enter your question"));
            } else {
                new AlertDialog.Builder(this)
                        .setTitle(tr("ज्योतिष प्रश्न", "Astrology Question"))
                        .setMessage(tr("आपका प्रश्न दर्ज हो गया है। ज्योतिष AI सुविधा अगले चरण में जोड़ी जाएगी।",
                                       "Your question is noted. Astrology AI will be connected in the next step."))
                        .setPositiveButton("OK", null).show();
            }
        });

        heading(tr("ज्योतिष की विशेष सुविधाएँ", "Astrology Shortcuts"));

        String[][] shortcuts = {
            {"🕉️", "शुभ मुहूर्त"},
            {"💼", "व्यवसाय"},
            {"❤️", "स्वास्थ्य"},
            {"📈", "शेयर बाजार"},
            {"⚖️", "कानूनी सलाह"},
            {"🌟", "आज का राशिफल"},
            {"🧠", "मानसिक स्वास्थ्य"},
            {"👨‍⚕️", "परामर्शदाता"},
            {"⚖️", "वजन घटाना"},
            {"🏢", "कार्य क्षेत्र"},
            {"💗", "प्रेम"}
        };

        HorizontalScrollView shortcutScroll = new HorizontalScrollView(this);
        shortcutScroll.setHorizontalScrollBarEnabled(false);
        shortcutScroll.setFillViewport(false);

        LinearLayout shortcutRow = new LinearLayout(this);
        shortcutRow.setOrientation(LinearLayout.HORIZONTAL);
        shortcutRow.setPadding(dp(4), dp(5), dp(4), dp(8));

        for (int i = 0; i < shortcuts.length; i++) {
            final String shortcutName = shortcuts[i][1];

            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setPadding(dp(4), dp(5), dp(4), dp(5));

            TextView icon = txt(shortcuts[i][0], 23, gold, true);
            icon.setGravity(Gravity.CENTER);

            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(Color.rgb(22, 35, 59));
            circle.setStroke(dp(1), gold);
            icon.setBackground(circle);
            item.addView(icon, new LinearLayout.LayoutParams(dp(54), dp(54)));

            TextView name = txt(shortcutName, 10, Color.WHITE, true);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);
            item.addView(name, new LinearLayout.LayoutParams(dp(76), dp(36)));

            shortcutRow.addView(item, new LinearLayout.LayoutParams(dp(84), -2));

            item.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                    .setTitle(shortcutName)
                    .setMessage(tr("यह सुविधा अगले चरण में जोड़ी जाएगी।",
                                   "This feature will be added in the next step."))
                    .setPositiveButton("OK", null).show());
        }

        shortcutScroll.addView(shortcutRow);
        layout.addView(shortcutScroll);



        addConsultationSlider(tr("AI ज्योतिषी", "AI Astrologers"),
                new String[20]);
        addConsultationSlider(tr("कॉल और चैट", "Call & Chat"),
                new String[20]);
        addConsultationSlider(tr("लाइव", "Live"),
                new String[20]);

        addHomeShowcase(tr("रिपोर्ट्स", "Reports"),
                new String[]{"बृहत कुंडली", "राज योग", "वर्ष पत्रिका", "वार्षिक कुंडली",
                        "शनि", "शिशु कुण्डली", "करियर परामर्श प्रोफेशनल",
                        "श्रीमद् भागवत गीत", "रामायण", "लव एंड रोमांस"},
                false, false);

        addHomeShowcase(tr("शीर्ष 10 लेख", "Top 10 Articles"),
                new String[]{"लेख 1", "लेख 2", "लेख 3", "लेख 4", "लेख 5",
                        "लेख 6", "लेख 7", "लेख 8", "लेख 9", "लेख 10"},
                true, false);

        addHomeShowcase(tr("उत्पाद", "Products"),
                new String[]{"रत्न", "ब्रेसलेट", "रुद्राक्ष",
                        "पूजा सामग्री", "जड़ी-बूटी", "यंत्र",
                        "माला", "देवी देवता मूर्ति", "कुंडली"},
                false, true);

        addVideoShowcase(tr("वीडियो", "Videos"),
                new String[]{"Exclusive Interview", "Video 1",
                        "ज्योतिष समाचार", "विशेष बातचीत"});

        addVideoShowcase(tr("ज्योतिष सीखें", "Learn Astrology"),
                new String[]{"कुंडली कैसे पढ़ें", "ग्रहों का परिचय",
                        "नक्षत्र ज्ञान", "योग और दोष"});

        addOtherSection();

        heading(tr("पूजा एवं पंडित सेवाएँ", "Puja & Priest Services"));
        TextView pujaIntro = txt(
                tr("अपनी आवश्यकता के अनुसार पूजा चुनें",
                   "Choose a puja according to your needs"),
                14, Color.DKGRAY, false);
        pujaIntro.setGravity(Gravity.CENTER);
        layout.addView(pujaIntro);

        ArrayList<String> categories = new ArrayList<>();
        for (Puja p : pujas) {
            if (!categories.contains(p.category)) categories.add(p.category);
        }

        String[] symbols = {"🪔", "🙏", "🌺", "🔱", "🏠", "📿", "🌞", "🕉️"};
        LinearLayout row = null;
        int col = 0;

        for (int i = 0; i < categories.size(); i++) {
            if (row == null || col == 2) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                layout.addView(row);
                col = 0;
            }

            final String category = categories.get(i);
            int count = 0;
            for (Puja p : pujas) {
                if (p.category.equals(category)) count++;
            }

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER);
            card.setPadding(dp(8), dp(14), dp(8), dp(14));
            card.setMinimumHeight(dp(125));
            card.setBackground(bg(Color.rgb(255, 253, 247), 18));
            card.setElevation(dp(3));

            TextView icon = txt(symbols[i % symbols.length], 29, gold, true);
            icon.setGravity(Gravity.CENTER);
            card.addView(icon);

            TextView name = txt(categoryLabel(category), 15, navy, true);
            name.setGravity(Gravity.CENTER);
            name.setPadding(0, dp(7), 0, dp(4));
            card.addView(name);

            TextView total = txt(
                    tr(count + " पूजा सेवाएँ  ›", count + " puja services  ›"),
                    12, Color.rgb(130, 95, 35), true);
            total.setGravity(Gravity.CENTER);
            card.addView(total);

            LinearLayout.LayoutParams cp =
                    new LinearLayout.LayoutParams(0, -2, 1f);
            cp.setMargins(dp(4), dp(6), dp(4), dp(6));
            row.addView(card, cp);
            card.setOnClickListener(v -> openPujaCategory(category));
            col++;
        }

        if (row != null && col == 1) {
            View spacer = new View(this);
            row.addView(spacer, new LinearLayout.LayoutParams(0, dp(1), 1f));
        }

        button(tr("सभी पूजा सेवाएँ देखें  ›", "View All Puja Services  ›"),
                () -> allPujas());

        heading(tr("Shandilya Group से जुड़ें", "Join Shandilya Group"));

        LinearLayout logins = new LinearLayout(this);
        logins.setOrientation(LinearLayout.HORIZONTAL);
        logins.setGravity(Gravity.CENTER);
        layout.addView(logins);

        addLoginTile(logins, tr("ग्राहक", "Customer"), "👤",
                () -> startPhoneLogin("ग्राहक"), Color.rgb(20, 75, 145));
        addLoginTile(logins, tr("पंडित जी", "Priest"), "🙏",
                () -> startPhoneLogin("पंडित जी"), Color.rgb(150, 35, 45));
        addLoginTile(logins, tr("एडमिन", "Admin"), "⚙",
                () -> startPhoneLogin("एडमिन"), Color.rgb(25, 100, 65));

        TextView footer = txt(
                "SHANDILYA GROUP\n॥ धर्मो रक्षति रक्षितः ॥",
                13, gold, true);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(25), 0, dp(12));
        layout.addView(footer);
    }

    private void openPujaCategory(String category) {
        setup();
        logo();
        heading(categoryLabel(category));

        TextView intro = txt(tr("इस श्रेणी की पूजा सेवाएँ चुनें", "Choose a puja service in this category"), 14,
                Color.DKGRAY, false);
        intro.setGravity(Gravity.CENTER);
        layout.addView(intro);

        for (Puja p : pujas) {
            if (p.category.equals(category)) {
                serviceButton(p.name);
            }
        }

        button("सभी पूजा श्रेणियाँ", () -> home());
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void addLoginTile(LinearLayout parent, String label, String symbol, Runnable action, int color) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(4, 10, 4, 10);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(12));
        tile.setBackground(shape);
        TextView icon = txt(symbol, 20, Color.WHITE, true);
        icon.setGravity(Gravity.CENTER);
        TextView name = txt(label, 12, Color.WHITE, true);
        name.setGravity(Gravity.CENTER);
        tile.addView(icon);
        tile.addView(name);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
        lp.setMargins(dp(3), 0, dp(3), 0);
        parent.addView(tile, lp);
        tile.setOnClickListener(v -> action.run());
    }

    private void serviceButton(String name) {
        TextView t = txt("🪔  " + pujaLabel(name) + "     ›", 16, navy, true);
        t.setPadding(14, 14, 14, 14);
        t.setBackground(bg(Color.WHITE, 12));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 4, 0, 4);
        layout.addView(t, p);
        t.setOnClickListener(v -> pujaDetails(name));
    }

    private void allPujas() {
        setup();
        heading(tr("सभी पूजा सेवाएँ", "All Puja Services"));
        String current = "";
        for (Puja p : pujas) {
            if (!p.category.equals(current)) {
                current = p.category;
                TextView h = txt(categoryLabel(current), 17, gold, true);
                h.setPadding(4, 16, 4, 6);
                layout.addView(h);
            }
            serviceButton(p.name);
        }
        button(tr("होम पर वापस जाएँ", "Back to Home"), () -> home());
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
        heading(pujaLabel(p.name));
        TextView category = txt(tr("श्रेणी: " + p.category, "Category: " + categoryLabel(p.category)), 14, gold, true);
        layout.addView(category);
        String[] info = PujaCatalog.details(p.name);
        addParagraph(tr("पूजा की जानकारी", "About this Puja"), tr(p.description, info[2]));
        addParagraph(tr("सामग्री की सामान्य सूची", "General Samagri List"), tr(p.samagri, info[3]));
        addParagraph(tr("बुकिंग प्रक्रिया", "Booking Process"), tr("तारीख, समय और पूरा पता भरें। आपकी जानकारी WhatsApp पर भेजने के लिए खुलेगी। पंडित जी और दक्षिणा की पुष्टि अलग से की जाएगी।", "Enter the date, time and full address. Your booking details will be saved and opened in WhatsApp. Priest availability and dakshina will be confirmed separately."));
        button(tr("इस पूजा की बुकिंग करें", "Book This Puja"), () -> bookingForm(p.name));
        button(tr("सभी पूजा देखें", "View All Puja"), () -> allPujas());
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
        heading(tr("पूजा बुकिंग", "Puja Booking"));
        TextView chosen = txt(tr("चुनी गई पूजा: ", "Selected Puja: ") + pujaLabel(pujaName), 16, navy, true);
        chosen.setPadding(0, 4, 0, 10);
        layout.addView(chosen);

        EditText name = field(tr("ग्राहक का पूरा नाम", "Customer Full Name"), 1);
        EditText phone = field(tr("ग्राहक का मोबाइल नंबर", "Customer Mobile Number"), 3);
        EditText address = field(tr("पूजा का पूरा पता", "Full Puja Address"), 1);
        EditText notes = field(tr("अतिरिक्त जानकारी (वैकल्पिक)", "Additional Notes (Optional)"), 1);

        final String[] preferredPanditUid = {""};
        final String[] preferredPanditName = {""};
        final String[] availabilitySlotId = {""};
        final String[] selectedTimezone = {""};

        addParagraph(
                tr("उपलब्ध पंडित और समय", "Available Pandits and Time Slots"),
                tr("केवल पंडितों द्वारा उपलब्ध कराए गए खुले समय चुनें। Admin की पुष्टि के बाद ही बुकिंग पक्की होगी।",
                   "Choose an open slot published by a pandit. Booking is confirmed only after Admin approval.")
        );

        button(tr("उपलब्ध पंडित और समय चुनें", "Choose Available Pandit and Time"), () -> {
            if (firestore == null) return;

            if (firebaseAuth == null || firebaseAuth.getCurrentUser() == null) {
                Toast.makeText(this,
                        tr("उपलब्ध समय देखने के लिए ग्राहक OTP लॉगिन करें।",
                           "Please sign in with customer OTP to view available slots."),
                        Toast.LENGTH_LONG).show();
                startPhoneLogin("ग्राहक");
                return;
            }

            firestore.collection("availability")
                    .whereEqualTo("status", "open")
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        java.util.ArrayList<com.google.firebase.firestore.DocumentSnapshot> slots =
                                new java.util.ArrayList<>();
                        java.util.ArrayList<String> labels = new java.util.ArrayList<>();

                        java.text.SimpleDateFormat dateFormat =
                                new java.text.SimpleDateFormat("dd-MM-yyyy", Locale.US);
                        dateFormat.setLenient(false);

                        Calendar today = Calendar.getInstance();
                        today.set(Calendar.HOUR_OF_DAY, 0);
                        today.set(Calendar.MINUTE, 0);
                        today.set(Calendar.SECOND, 0);
                        today.set(Calendar.MILLISECOND, 0);

                        for (com.google.firebase.firestore.DocumentSnapshot doc
                                : snapshot.getDocuments()) {
                            try {
                                String date = doc.getString("date");
                                java.util.Date parsed = dateFormat.parse(date);
                                if (parsed != null && !parsed.before(today.getTime())) {
                                    slots.add(doc);
                                }
                            } catch (Exception ignored) { }
                        }

                        if (slots.isEmpty()) {
                            Toast.makeText(this,
                                    tr("अभी कोई भविष्य का उपलब्ध समय नहीं है।",
                                       "No future availability is currently listed."),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        java.util.Iterator<com.google.firebase.firestore.DocumentSnapshot> slotIterator =
                                slots.iterator();
                        while (slotIterator.hasNext()) {
                            com.google.firebase.firestore.DocumentSnapshot slot = slotIterator.next();
                            String uid = slot.getString("panditUid");
                            String time = slot.getString("time");
                            String timezone = slot.getString("timezone");
                            if (uid == null || uid.trim().isEmpty()
                                    || time == null || time.trim().isEmpty()
                                    || timezone == null || timezone.trim().isEmpty()) {
                                slotIterator.remove();
                            }
                        }

                        if (slots.isEmpty()) {
                            Toast.makeText(this,
                                    tr("सही जानकारी वाले उपलब्ध समय अभी नहीं हैं।",
                                       "No valid availability slots are currently listed."),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        final java.util.concurrent.atomic.AtomicInteger remaining =
                                new java.util.concurrent.atomic.AtomicInteger(slots.size());

                        for (int i = 0; i < slots.size(); i++) {
                            final int index = i;
                            final com.google.firebase.firestore.DocumentSnapshot slot = slots.get(i);
                            labels.add(tr("पंडित की जानकारी लोड हो रही है...",
                                          "Loading pandit details..."));

                            String panditUid = slot.getString("panditUid");
                            firestore.collection("publicPanditProfiles").document(panditUid)
                                    .get()
                                    .addOnSuccessListener(profile -> {
                                        String panditName = profile.exists()
                                                ? profile.getString("name") : null;
                                        String experience = profile.getString("experience");
                                        String city = profile.getString("city");

                                        if (panditName == null || panditName.trim().isEmpty()) {
                                            panditName = tr("स्वीकृत पंडित", "Approved Pandit");
                                        }

                                        String detail = panditName;
                                        if (experience != null && !experience.trim().isEmpty())
                                            detail += " • " + experience;
                                        if (city != null && !city.trim().isEmpty())
                                            detail += " • " + city;

                                        labels.set(index, detail
                                                + "\n" + slot.getString("date")
                                                + " • " + slot.getString("time")
                                                + " (" + slot.getString("timezone") + ")");

                                        if (remaining.decrementAndGet() == 0) {
                                            showAvailableSlotDialog(slots, labels,
                                                    preferredPanditUid, preferredPanditName,
                                                    availabilitySlotId, selectedTimezone);
                                        }
                                    })
                                    .addOnFailureListener(error -> {
                                        labels.set(index,
                                                tr("स्वीकृत पंडित", "Approved Pandit")
                                                + "\n" + slot.getString("date")
                                                + " • " + slot.getString("time"));

                                        if (remaining.decrementAndGet() == 0) {
                                            showAvailableSlotDialog(slots, labels,
                                                    preferredPanditUid, preferredPanditName,
                                                    availabilitySlotId, selectedTimezone);
                                        }
                                    });
                        }
                    })
                    .addOnFailureListener(error -> Toast.makeText(this,
                            tr("उपलब्ध समय नहीं मिल सके: ", "Could not load availability: ")
                                    + error.getMessage(), Toast.LENGTH_LONG).show());
        });

        button(tr("WhatsApp पर बुकिंग भेजें", "Send Booking on WhatsApp"), () -> {
            String n = name.getText().toString().trim();
            String ph = phone.getText().toString().trim();
            String addr = address.getText().toString().trim();
            String extra = notes.getText().toString().trim();

            if (n.isEmpty() || ph.isEmpty() || addr.isEmpty() ||
                    selectedDate.isEmpty() || selectedTime.isEmpty()
                    || preferredPanditUid[0].isEmpty()
                    || availabilitySlotId[0].isEmpty()
                    || preferredPanditName[0].isEmpty()
                    || selectedTimezone[0].isEmpty()) {
                Toast.makeText(this, tr("नाम, मोबाइल, पता, तारीख और समय भरें।", "Enter name, mobile, address, date and time."), Toast.LENGTH_LONG).show();
                return;
            }
            if (ph.length() < 10) {
                Toast.makeText(this, tr("सही मोबाइल नंबर भरें।", "Enter a valid mobile number."), Toast.LENGTH_SHORT).show();
                return;
            }

            String message = isEnglish()
                    ? "New Puja Booking\n"
                    : "॥ श्री गणेशाय नमः ॥\nनई पूजा बुकिंग\n";

            message += tr("नाम: ", "Name: ") + n
                    + "\n" + tr("मोबाइल: ", "Mobile: ") + ph
                    + "\n" + tr("पूजा: ", "Puja: ") + pujaLabel(selectedPuja)
                    + "\n" + tr("तारीख: ", "Date: ") + selectedDate
                    + "\n" + tr("समय: ", "Time: ") + selectedTime
                    + "\n" + tr("पंडित: ", "Pandit: ") + preferredPanditName[0]
                    + "\n" + tr("समय क्षेत्र: ", "Time Zone: ") + selectedTimezone[0]
                    + "\n" + tr("पता: ", "Address: ") + addr
                    + (extra.isEmpty() ? "" : "\n" + tr("अन्य जानकारी: ", "Additional Notes: ") + extra)
                    + "\n\nShandilya Group Pooja Booking";

            final String whatsappMessage = message;

            if (firestore == null) {
                Toast.makeText(this, tr("Firebase शुरू नहीं हुआ। इंटरनेट और Firebase सेटिंग जाँचें।", "Firebase is not initialized. Check internet and Firebase settings."), Toast.LENGTH_LONG).show();
                return;
            }
            if (firebaseAuth == null || firebaseAuth.getCurrentUser() == null) {
                Toast.makeText(this, tr("बुकिंग के लिए पहले ग्राहक OTP लॉगिन करें।", "Please sign in with customer OTP before booking."), Toast.LENGTH_LONG).show();
                startPhoneLogin("ग्राहक");
                return;
            }

            Map<String, Object> booking = new HashMap<>();
            booking.put("customerUid", firebaseAuth.getCurrentUser().getUid());
            booking.put("customerName", n);
            booking.put("phone", ph);
            booking.put("address", addr);
            booking.put("puja", selectedPuja);
            booking.put("date", selectedDate);
            booking.put("time", selectedTime);
            booking.put("preferredPanditUid", preferredPanditUid[0]);
            booking.put("availabilitySlotId", availabilitySlotId[0]);
            booking.put("timezone", selectedTimezone[0]);
            booking.put("notes", extra);
            booking.put("status", "नई बुकिंग");
            booking.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());

            final String customerUid = firebaseAuth.getCurrentUser().getUid();
            final com.google.firebase.firestore.DocumentReference slotRef =
                    firestore.collection("availability").document(availabilitySlotId[0]);
            final com.google.firebase.firestore.DocumentReference bookingRef =
                    firestore.collection("bookings").document();

            firestore.runTransaction(transaction -> {
                com.google.firebase.firestore.DocumentSnapshot slotSnapshot =
                        transaction.get(slotRef);

                if (!slotSnapshot.exists()
                        || !"open".equals(slotSnapshot.getString("status"))
                        || !preferredPanditUid[0].equals(slotSnapshot.getString("panditUid"))
                        || !selectedDate.equals(slotSnapshot.getString("date"))
                        || !selectedTime.equals(slotSnapshot.getString("time"))
                        || !selectedTimezone[0].equals(slotSnapshot.getString("timezone"))) {
                    throw new com.google.firebase.firestore.FirebaseFirestoreException(
                            "यह स्लॉट अब उपलब्ध नहीं है। कृपया दूसरा समय चुनें।",
                            com.google.firebase.firestore.FirebaseFirestoreException.Code.ABORTED
                    );
                }

                transaction.update(
                        slotRef,
                        "status", "booked",
                        "bookingId", bookingRef.getId(),
                        "bookedBy", customerUid,
                        "bookedAt", com.google.firebase.firestore.FieldValue.serverTimestamp()
                );

                transaction.set(bookingRef, booking);
                return null;
            })
            .addOnSuccessListener(result -> openWhatsApp(whatsappMessage))
            .addOnFailureListener(error -> Toast.makeText(this,
                    "बुकिंग सेव नहीं हुई: " + error.getMessage(),
                    Toast.LENGTH_LONG).show());
        });

        button(tr("वापस जाएँ", "Go Back"), () -> pujaDetails(pujaName));
    }


    private void showAvailableSlotDialog(
            java.util.ArrayList<com.google.firebase.firestore.DocumentSnapshot> slots,
            java.util.ArrayList<String> labels,
            String[] preferredPanditUid,
            String[] preferredPanditName,
            String[] availabilitySlotId,
            String[] selectedTimezone) {

        android.widget.LinearLayout list = new android.widget.LinearLayout(this);
        list.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = (int) (12 * getResources().getDisplayMetrics().density);
        list.setPadding(pad, pad, pad, pad);

        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.addView(list);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(tr("पंडित और उपलब्ध समय चुनें",
                             "Select Pandit and Available Time"))
                .setView(scroll)
                .setNegativeButton(tr("रद्द करें", "Cancel"), null)
                .create();

        String invalidLabel = tr("स्वीकृत पंडित", "Approved Pandit");
        int count = 0;

        for (int i = 0; i < slots.size() && i < labels.size(); i++) {
            final com.google.firebase.firestore.DocumentSnapshot slot = slots.get(i);
            final String label = labels.get(i);
            final String panditUid = slot.getString("panditUid");

            if (label == null || label.trim().isEmpty()
                    || label.startsWith(invalidLabel)
                    || panditUid == null || panditUid.trim().isEmpty()
                    || slot.getString("date") == null
                    || slot.getString("time") == null
                    || slot.getString("timezone") == null) {
                continue;
            }

            count++;

            android.widget.LinearLayout row = new android.widget.LinearLayout(this);
            row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setPadding(pad, pad, pad, pad);
            row.setBackgroundColor(Color.rgb(250, 247, 239));

            android.widget.ImageView photo = new android.widget.ImageView(this);
            int photoSize = (int) (76 * getResources().getDisplayMetrics().density);
            android.widget.LinearLayout.LayoutParams photoParams =
                    new android.widget.LinearLayout.LayoutParams(photoSize, photoSize);
            photoParams.setMargins(0, 0, pad, 0);
            photo.setLayoutParams(photoParams);
            photo.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            photo.setBackgroundColor(Color.rgb(230, 224, 210));
            photo.setImageResource(android.R.drawable.ic_menu_myplaces);
            row.addView(photo);

            android.widget.TextView details = new android.widget.TextView(this);
            details.setText(label);
            details.setTextColor(navy);
            details.setTextSize(15);
            details.setPadding(pad, pad, pad, pad);
            details.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                    0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            row.addView(details);

            row.setOnClickListener(v -> {
                preferredPanditUid[0] = panditUid;
                availabilitySlotId[0] = slot.getId();
                selectedTimezone[0] = slot.getString("timezone");
                preferredPanditName[0] = label.split("\\n")[0];
                selectedDate = slot.getString("date");
                selectedTime = slot.getString("time");

                Toast.makeText(this,
                        tr("चुना गया: ", "Selected: ")
                                + preferredPanditName[0]
                                + " • " + selectedDate + " • " + selectedTime,
                        Toast.LENGTH_LONG).show();
                dialog.dismiss();
            });

            list.addView(row);

            View separator = new View(this);
            separator.setBackgroundColor(gold);
            list.addView(separator, new android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                    (int) getResources().getDisplayMetrics().density));

            if (firestore != null && firebaseStorage != null) {
                firestore.collection("publicPanditProfiles")
                        .document(panditUid)
                        .get()
                        .addOnSuccessListener(profile -> {
                            if (!profile.exists()) return;
                            String photoUrl = profile.getString("photoUrl");
                            if (photoUrl == null || photoUrl.trim().isEmpty()) return;

                            firebaseStorage.getReferenceFromUrl(photoUrl)
                                    .getBytes(5 * 1024 * 1024)
                                    .addOnSuccessListener(bytes -> {
                                        android.graphics.Bitmap bitmap =
                                                android.graphics.BitmapFactory.decodeByteArray(
                                                        bytes, 0, bytes.length);
                                        if (bitmap != null) photo.setImageBitmap(bitmap);
                                    })
                                    .addOnFailureListener(error ->
                                            android.util.Log.e("PanditPhoto",
                                                    "Pandit photo load failed", error));
                        })
                        .addOnFailureListener(error ->
                                android.util.Log.e("PanditPhoto",
                                        "Pandit profile load failed", error));
            }
        }

        if (count == 0) {
            Toast.makeText(this,
                    tr("किसी पंडित की पूरी जानकारी उपलब्ध नहीं है। बाद में प्रयास करें।",
                       "No valid pandit availability is available. Please try again later."),
                    Toast.LENGTH_LONG).show();
            return;
        }

        dialog.show();
    }

    private void openWhatsApp(String message) {
        try {
            String url = "https://wa.me/" + bookingPhone + "?text="
                    + URLEncoder.encode(message, "UTF-8");
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
            Toast.makeText(this, "बुकिंग ऑनलाइन सेव हो गई। अब WhatsApp में Send दबाएँ।", Toast.LENGTH_LONG).show();
        } catch (Exception ex) {
            Toast.makeText(this, "बुकिंग सेव हो गई, लेकिन WhatsApp नहीं खुला।", Toast.LENGTH_LONG).show();
        }
    }


    private void startPhoneLogin(String role) {
        if (firebaseAuth == null) {
            Toast.makeText(this, "Firebase Auth शुरू नहीं हुआ।", Toast.LENGTH_LONG).show();
            return;
        }

        PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();
        List<String> countryRegions = new ArrayList<>(phoneUtil.getSupportedRegions());

        Collections.sort(countryRegions, (a, b) ->
                new Locale("", a).getDisplayCountry(Locale.getDefault())
                        .compareToIgnoreCase(
                                new Locale("", b).getDisplayCountry(Locale.getDefault())));

        List<String> countryLabels = new ArrayList<>();
        List<String> validRegions = new ArrayList<>();

        for (String region : countryRegions) {
            int callingCode = phoneUtil.getCountryCodeForRegion(region);
            if (callingCode > 0) {
                String countryName = new Locale("", region).getDisplayCountry(Locale.getDefault());
                countryLabels.add(countryName + " (+" + callingCode + ")");
                validRegions.add(region);
            }
        }

        LinearLayout inputLayout = new LinearLayout(this);
        inputLayout.setOrientation(LinearLayout.VERTICAL);
        inputLayout.setPadding(40, 12, 40, 8);

        TextView countryLabel = new TextView(this);
        countryLabel.setText(tr("अपना देश चुनें", "Choose your country"));
        inputLayout.addView(countryLabel);

        Spinner countrySpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, countryLabels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        countrySpinner.setAdapter(adapter);

        int indiaIndex = validRegions.indexOf("IN");
        if (indiaIndex >= 0) {
            countrySpinner.setSelection(indiaIndex);
        }
        inputLayout.addView(countrySpinner);

        TextView phoneLabel = new TextView(this);
        phoneLabel.setText(tr("मोबाइल नंबर (देश के कोड के बिना)", "Mobile Number (without country code)"));
        inputLayout.addView(phoneLabel);

        EditText phoneInput = new EditText(this);
        phoneInput.setHint(tr("मोबाइल नंबर डालें", "Enter mobile number"));
        phoneInput.setSingleLine(true);
        phoneInput.setInputType(3);
        phoneInput.setTextSize(18);
        inputLayout.addView(phoneInput);

        new AlertDialog.Builder(this)
                .setTitle(role + " " + tr("मोबाइल लॉगिन", "Mobile Login"))
                .setMessage(tr("अपना देश चुनें और मोबाइल नंबर डालें।", "Choose your country and enter your mobile number."))
                .setView(inputLayout)
                .setNegativeButton(tr("रद्द करें", "Cancel"), null)
                .setPositiveButton(tr("OTP भेजें", "Send OTP"), (dialog, which) -> {
                    String number = phoneInput.getText().toString().trim()
                            .replaceAll("[^0-9]", "");
                    int selectedPosition = countrySpinner.getSelectedItemPosition();

                    if (selectedPosition < 0 || selectedPosition >= validRegions.size()) {
                        Toast.makeText(this, tr("कृपया देश चुनें।", "Please choose a country."), Toast.LENGTH_LONG).show();
                        return;
                    }

                    String region = validRegions.get(selectedPosition);

                    try {
                        Phonenumber.PhoneNumber parsedNumber = phoneUtil.parse(number, region);

                        if (!phoneUtil.isValidNumber(parsedNumber)) {
                            Toast.makeText(this, tr("इस देश के लिए मोबाइल नंबर सही नहीं है।", "The mobile number is invalid for this country."),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        String internationalNumber = phoneUtil.format(
                                parsedNumber, PhoneNumberUtil.PhoneNumberFormat.E164);
                        sendPhoneOtp(internationalNumber, role);

                    } catch (NumberParseException e) {
                        Toast.makeText(this, tr("मोबाइल नंबर सही डालें।", "Enter a valid mobile number."), Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }

    private void sendPhoneOtp(String phoneNumber, String role) {
        phoneVerifiedAutomatically = false;
        otpDialog = null;

        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(PhoneAuthCredential credential) {
                        android.util.Log.i("SG_OTP", "VERIFICATION_COMPLETED");
                        phoneVerifiedAutomatically = true;
                        if (otpDialog != null && otpDialog.isShowing()) {
                            otpDialog.dismiss();
                        }
                        completePhoneLogin(credential, role);
                    }

                    @Override
                    public void onVerificationFailed(com.google.firebase.FirebaseException e) {
                        android.util.Log.e("SG_OTP", "VERIFICATION_FAILED", e);
                        String detail = e.getClass().getSimpleName() + ": " + e.getMessage();
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle(tr("Firebase OTP Error", "Firebase OTP Error"))
                                .setMessage(detail)
                                .setPositiveButton(tr("ठीक है", "OK"), null)
                                .show();
                    }

                    @Override
                    public void onCodeSent(String verificationId,
                            PhoneAuthProvider.ForceResendingToken token) {
                        android.util.Log.i("SG_OTP", "CODE_SENT callback received");
                        if (!phoneVerifiedAutomatically) {
                            showOtpDialog(verificationId, role);
                        }
                    }
                }).build();

        PhoneAuthProvider.verifyPhoneNumber(options);
        Toast.makeText(this, tr("OTP भेजने की प्रक्रिया शुरू हुई।", "OTP sending process started."), Toast.LENGTH_SHORT).show();
    }

    private void showOtpDialog(String verificationId, String role) {
        EditText otpInput = new EditText(this);
        otpInput.setHint(tr("6 अंकों का OTP", "6-digit OTP"));
        otpInput.setInputType(2);
        otpInput.setTextSize(20);

        otpDialog = new AlertDialog.Builder(this)
                .setTitle(tr("OTP सत्यापन", "OTP Verification"))
                .setMessage(tr("SMS में आया 6 अंकों का OTP डालें।", "Enter the 6-digit OTP received by SMS."))
                .setView(otpInput)
                .setNegativeButton(tr("रद्द करें", "Cancel"), null)
                .setPositiveButton(tr("सत्यापित करें", "Verify"), (dialog, which) -> {
                    String code = otpInput.getText().toString().trim();
                    if (!code.matches("[0-9]{6}")) {
                        Toast.makeText(this, tr("6 अंकों का OTP डालें।", "Enter the 6-digit OTP."), Toast.LENGTH_LONG).show();
                        return;
                    }
                    PhoneAuthCredential credential =
                            PhoneAuthProvider.getCredential(verificationId, code);
                    completePhoneLogin(credential, role);
                }).create();
        otpDialog.show();
    }

    private void completePhoneLogin(PhoneAuthCredential credential, String role) {
        if (firebaseAuth == null || firestore == null) {
            Toast.makeText(this, tr("Firebase उपलब्ध नहीं है।", "Firebase is not available."), Toast.LENGTH_LONG).show();
            return;
        }

        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (!task.isSuccessful()) {
                        Toast.makeText(this, tr("OTP सत्यापन असफल: ", "OTP verification failed: ")
                                + (task.getException() == null ? tr("कृपया दोबारा प्रयास करें।", "Please try again.")
                                : task.getException().getMessage()),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    FirebaseUser user = firebaseAuth.getCurrentUser();
                    if (user == null) {
                        Toast.makeText(this, tr("यूज़र सत्यापित नहीं हुआ।", "User could not be verified."), Toast.LENGTH_LONG).show();
                        return;
                    }

                    String uid = user.getUid();

                    // एडमिन को केवल Firebase के सुरक्षित admins रिकॉर्ड से अनुमति मिलेगी।
                    if (role.equals("एडमिन")) {
                        firestore.collection("admins").document(uid).get()
                                .addOnSuccessListener(adminDoc -> {
                                    if (adminDoc.exists()) {
                                        adminDashboard();
                                    } else {
                                        firebaseAuth.signOut();
                                        home();
                                        Toast.makeText(this,
                                                tr("यह मोबाइल नंबर एडमिन के रूप में अधिकृत नहीं है।", "This mobile number is not authorized as an admin."),
                                                Toast.LENGTH_LONG).show();
                                    }
                                })
                                .addOnFailureListener(e -> Toast.makeText(this,
                                        tr("एडमिन अनुमति जाँच नहीं हुई: ", "Admin authorization check failed: ") + e.getMessage(),
                                        Toast.LENGTH_LONG).show());
                        return;
                    }

                    firestore.collection("users").document(uid).get()
                            .addOnSuccessListener(doc -> {
                                if (!doc.exists()) {
                                    String newRole = role.equals("ग्राहक") ? "customer" : "pandit";
                                    String approval = newRole.equals("customer") ? "approved" : "pending";

                                    Map<String, Object> profile = new HashMap<>();
                                    profile.put("uid", uid);
                                    profile.put("phone", user.getPhoneNumber());
                                    profile.put("role", newRole);
                                    profile.put("approvalStatus", approval);
                                    profile.put("createdAt",
                                            com.google.firebase.firestore.FieldValue.serverTimestamp());
                                    profile.put("lastLoginAt",
                                            com.google.firebase.firestore.FieldValue.serverTimestamp());

                                    firestore.collection("users").document(uid).set(profile)
                                            .addOnSuccessListener(v -> openRoleHome(newRole, approval))
                                            .addOnFailureListener(e -> Toast.makeText(this,
                                                    tr("प्रोफाइल सेव नहीं हुई: ", "Profile could not be saved: ") + e.getMessage(),
                                                    Toast.LENGTH_LONG).show());
                                    return;
                                }

                                String savedRole = doc.getString("role");
                                String approval = doc.getString("approvalStatus");
                                String requestedRole = role.equals("ग्राहक") ? "customer" : "pandit";

                                if (savedRole == null || !savedRole.equals(requestedRole)) {
                                    Toast.makeText(this,
                                            tr("इस मोबाइल नंबर का अकाउंट पहले से ", "An account with this mobile number already exists as ")
                                                    + ("customer".equals(savedRole) ? tr("ग्राहक", "Customer") : tr("पंडित", "Pandit"))
                                                    + " के रूप में बना है।",
                                            Toast.LENGTH_LONG).show();
                                    return;
                                }

                                firestore.collection("users").document(uid).update(
                                        "lastLoginAt",
                                        com.google.firebase.firestore.FieldValue.serverTimestamp())
                                        .addOnSuccessListener(v -> openRoleHome(savedRole, approval))
                                        .addOnFailureListener(e -> Toast.makeText(this,
                                                tr("प्रोफाइल अपडेट नहीं हुई: ", "Profile could not be updated: ") + e.getMessage(),
                                                Toast.LENGTH_LONG).show());
                            })
                            .addOnFailureListener(e -> Toast.makeText(this,
                                    tr("प्रोफाइल जाँच नहीं हुई: ", "Profile check failed: ") + e.getMessage(),
                                    Toast.LENGTH_LONG).show());
                });
    }

    private void openRoleHome(String savedRole, String approvalStatus) {
        if ("customer".equals(savedRole)) {
            customerDashboard();
            return;
        }

        if (!"approved".equals(approvalStatus)) {
            String message = "rejected".equals(approvalStatus)
                    ? tr("आपका पंडित अकाउंट स्वीकृत नहीं किया गया है। कृपया एडमिन से संपर्क करें।", "Your pandit account was not approved. Please contact the admin.")
                    : tr("आपका पंडित अकाउंट एडमिन की मंजूरी के लिए लंबित है।", "Your pandit account is awaiting admin approval.");
            infoPage(tr("पंडित अकाउंट की स्थिति", "Pandit Account Status"), message);
            return;
        }

        panditDashboard();
    }



    private void panditDashboard() {
        if (firebaseAuth == null || firebaseAuth.getCurrentUser() == null) {
            startPhoneLogin("पंडित");
            return;
        }
        setup();
        logo();
        heading(tr("पंडित डैशबोर्ड", "Pandit Dashboard"));
        addParagraph("Shandilya Group", tr("अपनी पूजा बुकिंग और काम की स्थिति देखें।", "View your puja bookings and work status."));
        button(tr("मेरी मिली हुई बुकिंग देखें", "My Assigned Bookings"), () -> panditBookings());
        button(tr("मेरी प्रोफाइल बनाएँ / अपडेट करें", "Create / Update My Profile"), () -> panditProfile());
        button(tr("मेरी उपलब्धता (तारीख और समय)", "My Availability (Date and Time)"), () -> panditAvailability());
        button(tr("रिफ्रेश करें", "Refresh"), () -> panditDashboard());
        button(tr("लॉगआउट", "Logout"), () -> {
            firebaseAuth.signOut();
            home();
        });
    }



    private void panditAvailability() {
        if (firebaseAuth == null || firebaseAuth.getCurrentUser() == null || firestore == null) {
            Toast.makeText(this, tr("पहले पंडित लॉगिन करें।", "Please sign in as a pandit first."), Toast.LENGTH_LONG).show();
            return;
        }

        String uid = firebaseAuth.getCurrentUser().getUid();
        final String[] selectedDate = {""};
        final String[] selectedTime = {""};
        final String timezone = java.util.TimeZone.getDefault().getID();

        final java.util.ArrayList<Map<String, Object>> pendingSlots = new java.util.ArrayList<>();
        final java.util.ArrayList<String> pendingSlotIds = new java.util.ArrayList<>();

        setup();
        logo();
        heading(tr("मेरी उपलब्धता", "My Availability"));

        addParagraph(
                tr("पंडित जी", "Pandit"),
                tr("अपनी कई तारीखें और पूजा के समय जोड़ें। समय आपके फोन के Time Zone के अनुसार सेव होगा: ",
                   "Add multiple dates and puja timings. Times use your phone's time zone: ") + timezone
        );

        button(tr("तारीख चुनें", "Choose Date"), () -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog picker = new DatePickerDialog(this,
                    (view, year, month, day) -> {
                        selectedDate[0] = String.format(Locale.US, "%02d-%02d-%04d",
                                day, month + 1, year);
                        Toast.makeText(this,
                                tr("तारीख: ", "Date: ") + selectedDate[0],
                                Toast.LENGTH_SHORT).show();
                    },
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH));
            picker.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            picker.show();
        });

        button(tr("समय चुनें", "Choose Time"), () -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(this, (view, hour, minute) -> {
                selectedTime[0] = String.format(Locale.US, "%02d:%02d", hour, minute);
                Toast.makeText(this,
                        tr("समय: ", "Time: ") + selectedTime[0],
                        Toast.LENGTH_SHORT).show();
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        });

        button(tr("चुना हुआ समय सूची में जोड़ें", "Add Selected Slot"), () -> {
            if (selectedDate[0].isEmpty() || selectedTime[0].isEmpty()) {
                Toast.makeText(this,
                        tr("पहले तारीख और समय चुनें।", "Select date and time first."),
                        Toast.LENGTH_LONG).show();
                return;
            }

            if (pendingSlots.size() >= 450) {
                Toast.makeText(this,
                        tr("एक बार में अधिकतम 450 समय जोड़ सकते हैं।",
                           "You can add at most 450 slots at a time."),
                        Toast.LENGTH_LONG).show();
                return;
            }

            String dateKey = selectedDate[0].substring(6)
                    + selectedDate[0].substring(3, 5)
                    + selectedDate[0].substring(0, 2);
            String timeKey = selectedTime[0].replace(":", "");
            String slotId = uid + "_" + dateKey + "_" + timeKey;

            if (pendingSlotIds.contains(slotId)) {
                Toast.makeText(this,
                        tr("यह समय सूची में पहले से है।", "This slot is already in the list."),
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> slot = new HashMap<>();
            slot.put("panditUid", uid);
            slot.put("date", selectedDate[0]);
            slot.put("time", selectedTime[0]);
            slot.put("status", "open");
            slot.put("timezone", timezone);
            slot.put("createdAt",
                    com.google.firebase.firestore.FieldValue.serverTimestamp());

            pendingSlotIds.add(slotId);
            pendingSlots.add(slot);

            addParagraph(
                    tr("सूची में जोड़ा गया", "Added to list"),
                    selectedDate[0] + " - " + selectedTime[0]
            );

            selectedDate[0] = "";
            selectedTime[0] = "";

            Toast.makeText(this,
                    tr("समय सूची में जुड़ गया। अगली तारीख और समय भी जोड़ सकते हैं।",
                       "Slot added. You can add another date and time."),
                    Toast.LENGTH_LONG).show();
        });

        button(tr("सभी चुने समय सेव करें", "Save All Selected Slots"), () -> {
            if (pendingSlots.isEmpty()) {
                Toast.makeText(this,
                        tr("पहले कम से कम एक समय सूची में जोड़ें।",
                           "Please add at least one slot first."),
                        Toast.LENGTH_LONG).show();
                return;
            }

            firestore.collection("availability")
                    .whereEqualTo("panditUid", uid)
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        java.util.HashSet<String> existingIds = new java.util.HashSet<>();

                        for (com.google.firebase.firestore.DocumentSnapshot doc
                                : snapshot.getDocuments()) {
                            existingIds.add(doc.getId());
                        }

                        com.google.firebase.firestore.WriteBatch batch = firestore.batch();
                        int addedCount = 0;
                        int duplicateCount = 0;

                        for (int i = 0; i < pendingSlots.size(); i++) {
                            String slotId = pendingSlotIds.get(i);

                            if (existingIds.contains(slotId)) {
                                duplicateCount++;
                                continue;
                            }

                            batch.set(
                                    firestore.collection("availability").document(slotId),
                                    pendingSlots.get(i)
                            );
                            addedCount++;
                        }

                        if (addedCount == 0) {
                            Toast.makeText(this,
                                    tr("ये सभी समय पहले से सेव हैं।",
                                       "All these slots already exist."),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        final int saved = addedCount;
                        final int duplicates = duplicateCount;

                        batch.commit()
                                .addOnSuccessListener(v -> {
                                    Toast.makeText(this,
                                            tr("सेव हुए: ", "Saved: ") + saved
                                            + tr(", पहले से मौजूद: ", ", Already existed: ")
                                            + duplicates,
                                            Toast.LENGTH_LONG).show();
                                    panditAvailability();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this,
                                                tr("समय सेव नहीं हुए: ",
                                                   "Could not save slots: ") + e.getMessage(),
                                                Toast.LENGTH_LONG).show());
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    tr("पुराने समय की जाँच नहीं हुई: ",
                                       "Could not check existing slots: ") + e.getMessage(),
                                    Toast.LENGTH_LONG).show());
        });

        heading(tr("मेरे जोड़े गए समय", "My Added Time Slots"));

        firestore.collection("availability")
                .whereEqualTo("panditUid", uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        addParagraph(
                                tr("अभी कोई समय नहीं", "No time slots yet"),
                                tr("ऊपर से अपनी उपलब्ध तारीख और समय जोड़ें।",
                                   "Add your available dates and times above.")
                        );
                        return;
                    }

                    for (com.google.firebase.firestore.DocumentSnapshot doc
                            : snapshot.getDocuments()) {
                        addParagraph(
                                doc.getString("date"),
                                tr("समय: ", "Time: ") + doc.getString("time")
                                + "\n" + tr("स्थिति: ", "Status: ") + doc.getString("status")
                                + "\n" + tr("Time Zone: ", "Time Zone: ")
                                + doc.getString("timezone")
                        );
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                tr("उपलब्ध समय लोड नहीं हुए: ",
                                   "Could not load availability: ") + e.getMessage(),
                                Toast.LENGTH_LONG).show());

        button(tr("डैशबोर्ड पर वापस जाएँ", "Back to Dashboard"),
                () -> panditDashboard());
    }



    private EditText profileField(String hint, int inputType) {
        EditText e = field(hint, inputType);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.rgb(22, 22, 25));
        shape.setCornerRadius(dp(12));
        shape.setStroke(dp(1), gold);
        e.setBackground(shape);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(Color.LTGRAY);
        e.setPadding(dp(14), dp(12), dp(14), dp(12));
        return e;
    }

    private void profileHeading(String value) {
        TextView t = txt(value, 16, gold, true);
        t.setPadding(dp(2), dp(15), 0, dp(8));
        layout.addView(t);
    }

    private void profileParagraph(String label, String detail) {
        TextView t = txt(label, 14, gold, true);
        t.setPadding(dp(2), dp(7), 0, dp(2));
        layout.addView(t);
        TextView d = txt(detail, 11, Color.LTGRAY, false);
        d.setPadding(dp(2), 0, 0, dp(5));
        layout.addView(d);
    }

    private Spinner profileDropdown(String... options) {
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item,
                java.util.Arrays.asList(options));
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        layout.addView(spinner);
        return spinner;
    }

    private void selectProfileDropdown(Spinner spinner, String value) {
        if (value == null) return;
        for (int i = 0; i < spinner.getCount(); i++) {
            if (value.equals(spinner.getItemAtPosition(i).toString())) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void panditProfile() {
        if (firebaseAuth == null || firebaseAuth.getCurrentUser() == null) {
            startPhoneLogin("पंडित");
            return;
        }

        FirebaseUser user = firebaseAuth.getCurrentUser();
        String uid = user.getUid();
        selectedProfileImage = null;

        setup();
        layout.setBackgroundColor(Color.rgb(8, 8, 10));

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER);
        hero.setPadding(dp(18), dp(22), dp(18), dp(22));
        hero.setBackground(bg(Color.rgb(250, 247, 239), 22));
        hero.setElevation(dp(4));

        TextView emblem = txt("🙏", 36, gold, true);
        emblem.setGravity(Gravity.CENTER);
        hero.addView(emblem);

        TextView title = txt(tr("पंडित जी की प्रोफाइल", "Pandit Profile"), 23, navy, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(8), 0, dp(5));
        hero.addView(title);

        TextView subtitle = txt("SHANDILYA GROUP • PANDIT PROFILE",
                11, gold, true);
        subtitle.setGravity(Gravity.CENTER);
        hero.addView(subtitle);

        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.setMargins(0, 0, 0, dp(18));
        layout.addView(hero, hp);

        LinearLayout photoCard = new LinearLayout(this);
        photoCard.setOrientation(LinearLayout.VERTICAL);
        photoCard.setGravity(Gravity.CENTER);
        photoCard.setPadding(dp(12), dp(15), dp(12), dp(15));
        photoCard.setBackground(bg(Color.rgb(250, 247, 239), 18));
        photoCard.setElevation(dp(2));

        profilePhotoPreview = new ImageView(this);
        profilePhotoPreview.setImageResource(android.R.drawable.ic_menu_camera);
        profilePhotoPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        profilePhotoPreview.setBackground(bg(Color.rgb(245, 232, 199), 100));
        profilePhotoPreview.setPadding(dp(8), dp(8), dp(8), dp(8));

        LinearLayout.LayoutParams photoParams =
                new LinearLayout.LayoutParams(dp(116), dp(116));
        photoParams.gravity = Gravity.CENTER;
        photoCard.addView(profilePhotoPreview, photoParams);

        TextView photoLabel = txt(tr("अपनी प्रोफाइल फोटो लगाएँ", "Add Your Profile Photo"),
                14, navy, true);
        photoLabel.setGravity(Gravity.CENTER);
        photoLabel.setPadding(0, dp(10), 0, dp(3));
        photoCard.addView(photoLabel);

        TextView phoneLabel = txt(
                user.getPhoneNumber() == null
                        ? tr("OTP सत्यापित मोबाइल उपलब्ध नहीं", "Verified mobile number unavailable")
                        : "✓  " + user.getPhoneNumber(),
                13, Color.rgb(40, 115, 75), true);
        phoneLabel.setGravity(Gravity.CENTER);
        photoCard.addView(phoneLabel);

        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, -2);
        pp.setMargins(0, 0, 0, dp(14));
        layout.addView(photoCard, pp);

        button(tr("गैलरी से फोटो चुनें", "Choose Photo from Gallery"), () -> chooseProfilePhoto("pandit"));

        profileHeading(tr("01  •  व्यक्तिगत जानकारी", "01  •  Personal Information"));
        profileParagraph(tr("पूरा नाम", "Full Name"), tr("अपना सही नाम लिखें।", "Enter your correct name."));
        EditText name = profileField(tr("पंडित जी का पूरा नाम", "Pandit Full Name"), 1);
        profileParagraph(tr("ईमेल पता", "Email Address"), tr("ईमेल देना वैकल्पिक है।", "Email is optional."));
        EditText email = profileField(tr("ईमेल (वैकल्पिक)", "Email (Optional)"), 33);

        profileParagraph(tr("वैवाहिक स्थिति", "Marital Status"),
                tr("अपनी वैवाहिक स्थिति चुनें।", "Select your marital status."));
        Spinner maritalStatus = profileDropdown(
                tr("चुनें", "Select"), tr("अविवाहित", "Single"),
                tr("विवाहित", "Married"), tr("तलाकशुदा", "Divorced"),
                tr("विधवा/विधुर", "Widowed"), tr("अन्य", "Other"));

        profileParagraph(tr("व्यवसाय / पेशा", "Occupation / Profession"),
                tr("अपना कार्यक्षेत्र चुनें।", "Select your profession."));
        Spinner occupation = profileDropdown(
                tr("चुनें", "Select"), tr("पंडित / पूजा-पाठ", "Priest / Rituals"),
                tr("ज्योतिष", "Astrology"), tr("व्यवसाय", "Business"),
                tr("नौकरी", "Job"), tr("स्वरोजगार", "Self-employed"),
                tr("अन्य", "Other"));

        profileHeading(tr("02  •  अनुभव और कार्यक्षेत्र", "02  •  Experience and Service Area"));
        profileParagraph(tr("पूजा-पाठ का अनुभव", "Puja Experience"), tr("आप कितने वर्षों से पूजा करा रहे हैं?", "How many years have you been performing pujas?"));
        EditText experience = profileField(tr("अनुभव (वर्षों में)", "Experience (Years)"), 2);

        profileParagraph(tr("शहर", "City"), tr("जहाँ आप पूजा सेवा देना चाहते हैं।", "Where you want to provide puja services."));
        EditText city = profileField(tr("शहर का नाम", "City Name"), 1);

        profileHeading(tr("03  •  विशेषज्ञता और परिचय", "03  •  Expertise and Introduction"));
        EditText bio = profileField(tr("अपनी विशेषज्ञता, पूजा विधि और अनुभव का परिचय लिखें", "Describe your expertise, puja methods and experience"), 1);
        bio.setMinLines(4);
        bio.setGravity(Gravity.TOP | Gravity.START);

        LinearLayout saveCard = new LinearLayout(this);
        saveCard.setOrientation(LinearLayout.VERTICAL);
        saveCard.setPadding(dp(12), dp(12), dp(12), dp(12));
        saveCard.setBackground(bg(Color.rgb(22, 22, 25), 18));
        saveCard.setElevation(dp(2));

        TextView note = txt(
                tr("आपकी जानकारी सुरक्षित रूप से Shandilya Group में सेव होगी।", "Your information will be saved securely with Shandilya Group."),
                12, Color.LTGRAY, false);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, dp(4), 0, dp(10));
        saveCard.addView(note);

        Button save = new Button(this);
        save.setText(tr("प्रोफाइल सेव करें", "Save Profile"));
        save.setTextSize(16);
        save.setAllCaps(false);
        save.setTypeface(null, Typeface.BOLD);
        save.setTextColor(navy);
        save.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(gold));
        saveCard.addView(save, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(0, dp(16), 0, dp(12));
        layout.addView(saveCard, sp);

        save.setOnClickListener(v -> {
            String fullName = name.getText().toString().trim();
            if (fullName.length() < 2) {
                name.setError(tr("कम से कम 2 अक्षर का नाम लिखें", "Enter a name with at least 2 characters"));
                return;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("uid", uid);
            data.put("name", fullName);
            data.put("email", email.getText().toString().trim());
            data.put("maritalStatus", maritalStatus.getSelectedItem().toString());
            data.put("occupation", occupation.getSelectedItem().toString());
            data.put("experience", experience.getText().toString().trim());
            data.put("city", city.getText().toString().trim());
            data.put("bio", bio.getText().toString().trim());

            save.setEnabled(false);
            uploadProfilePhoto("panditProfiles", uid, data, () -> save.setEnabled(true));
        });

        if (firestore != null) {
            firestore.collection("panditProfiles").document(uid)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            name.setText(doc.getString("name"));
                            email.setText(doc.getString("email"));
                            selectProfileDropdown(maritalStatus, doc.getString("maritalStatus"));
                            selectProfileDropdown(occupation, doc.getString("occupation"));
                            experience.setText(doc.getString("experience"));
                            city.setText(doc.getString("city"));
                            bio.setText(doc.getString("bio"));

                            String photoUrl = doc.getString("photoUrl");
                            if (photoUrl != null && !photoUrl.isEmpty()) {
                                photoLabel.setText(tr("प्रोफाइल फोटो", "Profile Photo"));
                                loadSavedProfilePhoto(photoUrl);
                            }
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    tr("प्रोफाइल लोड नहीं हुई: ", "Could not load profile: ") + e.getMessage(),
                                    Toast.LENGTH_LONG).show());
        }

        button(tr("डैशबोर्ड पर वापस जाएँ", "Back to Dashboard"), () -> panditDashboard());
    }

    private void panditBookings() {
        if (firestore == null || firebaseAuth == null
                || firebaseAuth.getCurrentUser() == null) {
            Toast.makeText(this, tr("पंडित लॉगिन उपलब्ध नहीं है।", "Pandit login is not available."), Toast.LENGTH_LONG).show();
            return;
        }

        String uid = firebaseAuth.getCurrentUser().getUid();
        setup();
        logo();
        heading(tr("मेरी पूजा बुकिंग", "My Puja Bookings"));
        button(tr("डैशबोर्ड पर वापस जाएँ", "Back to Dashboard"), () -> panditDashboard());

        firestore.collection("bookings")
                .whereEqualTo("assignedPanditUid", uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        addParagraph(tr("अभी कोई बुकिंग नहीं", "No bookings yet"),
                                tr("Admin द्वारा काम देने के बाद यहाँ दिखाई देगा।", "Bookings will appear here after the admin assigns work."));
                        return;
                    }

                    for (com.google.firebase.firestore.DocumentSnapshot doc
                            : snapshot.getDocuments()) {
                        String id = doc.getId();
                        String puja = doc.getString("puja");
                        String date = doc.getString("date");
                        String time = doc.getString("time");
                        String address = doc.getString("address");
                        String status = doc.getString("status");

                        String details = tr("तारीख: ", "Date: ") + (date == null ? "-" : date)
                                + "\n" + tr("समय: ", "Time: ") + (time == null ? "-" : time)
                                + "\n" + tr("पता: ", "Address: ") + (address == null ? "-" : address)
                                + "\n" + tr("स्थिति: ", "Status: ") + (status == null ? "-" : status);
                        addParagraph(puja == null ? tr("पूजा बुकिंग", "Puja Booking") : puja, details);

                        if ("पंडित को भेजी गई".equals(status)) {
                            button(tr("काम स्वीकार करें", "Accept Work"),
                                    () -> updatePanditBookingStatus(id, "स्वीकृत"));
                            button(tr("काम अस्वीकार करें", "Reject Work"),
                                    () -> updatePanditBookingStatus(id, "पंडित ने अस्वीकार किया"));
                        } else if ("स्वीकृत".equals(status)) {
                            button(tr("काम पूरा हुआ", "Mark as Completed"),
                                    () -> updatePanditBookingStatus(id, "कार्य पूर्ण"));
                        }
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        tr("बुकिंग नहीं खुलीं: ", "Could not load bookings: ") + e.getMessage(),
                        Toast.LENGTH_LONG).show());
    }

    private void updatePanditBookingStatus(String bookingId, String newStatus) {
        if (firestore == null || firebaseAuth == null
                || firebaseAuth.getCurrentUser() == null) {
            Toast.makeText(this,
                    tr("पंडित लॉगिन उपलब्ध नहीं है.", "Pandit login is not available."),
                    Toast.LENGTH_LONG).show();
            return;
        }

        String uid = firebaseAuth.getCurrentUser().getUid();
        com.google.firebase.firestore.DocumentReference bookingRef =
                firestore.collection("bookings").document(bookingId);

        Map<String, Object> changes = new HashMap<>();
        changes.put("status", newStatus);
        changes.put("statusUpdatedAt",
                com.google.firebase.firestore.FieldValue.serverTimestamp());

        if ("कार्य पूर्ण".equals(newStatus)) {
            changes.put("completedAt",
                    com.google.firebase.firestore.FieldValue.serverTimestamp());
        }

        com.google.android.gms.tasks.Task<Void> updateTask;

        if ("पंडित ने अस्वीकार किया".equals(newStatus)) {
            updateTask = firestore.runTransaction(
                    (com.google.firebase.firestore.Transaction.Function<Void>) transaction -> {
                com.google.firebase.firestore.DocumentSnapshot booking =
                        transaction.get(bookingRef);

                if (!booking.exists()
                        || !uid.equals(booking.getString("assignedPanditUid"))
                        || !"पंडित को भेजी गई".equals(booking.getString("status"))) {
                    throw new IllegalStateException("Booking is not assigned to this pandit.");
                }

                String slotId = booking.getString("availabilitySlotId");
                if (slotId == null || slotId.trim().isEmpty()) {
                    throw new IllegalStateException("Availability slot is missing.");
                }

                com.google.firebase.firestore.DocumentReference slotRef =
                        firestore.collection("availability").document(slotId);
                com.google.firebase.firestore.DocumentSnapshot slot =
                        transaction.get(slotRef);

                if (!slot.exists()
                        || !"booked".equals(slot.getString("status"))
                        || !bookingId.equals(slot.getString("bookingId"))
                        || !uid.equals(slot.getString("panditUid"))) {
                    throw new IllegalStateException("Booked slot does not match this booking.");
                }

                transaction.update(bookingRef, changes);

                Map<String, Object> releaseSlot = new HashMap<>();
                releaseSlot.put("status", "open");
                releaseSlot.put("bookingId",
                        com.google.firebase.firestore.FieldValue.delete());
                releaseSlot.put("bookedBy",
                        com.google.firebase.firestore.FieldValue.delete());
                releaseSlot.put("bookedAt",
                        com.google.firebase.firestore.FieldValue.delete());
                transaction.update(slotRef, releaseSlot);

                return null;
            });
        } else {
            updateTask = bookingRef.update(changes);
        }

        updateTask.addOnSuccessListener(v -> {
            Toast.makeText(this,
                    tr("बुकिंग स्थिति अपडेट हो गई।", "Booking status updated."),
                    Toast.LENGTH_SHORT).show();
            panditBookings();
        }).addOnFailureListener(e -> Toast.makeText(this,
                tr("स्थिति अपडेट नहीं हुई: ", "Could not update status: ") + e.getMessage(),
                Toast.LENGTH_LONG).show());
    }

    private void adminDashboard() {
        setup();
        logo();
        heading(tr("एडमिन डैशबोर्ड", "Admin Dashboard"));
        addParagraph("Shandilya Group", tr("पंडितों की मंजूरी और पूजा बुकिंग प्रबंधन", "Pandit approvals and puja booking management"));

        button(tr("लंबित पंडितों की सूची देखें", "View Pending Pandits"), () -> pendingPandits());
        button(tr("नई बुकिंग देखें और पंडित को दें", "View New Bookings and Assign Pandits"), () -> adminBookings());
        button(tr("पंडित कमाई और कंपनी हिसाब", "Pandit Earnings and Company Accounts"), () -> financeDashboard());
        button(tr("रिफ्रेश करें", "Refresh"), () -> adminDashboard());
        button(tr("लॉगआउट", "Logout"), () -> {
            firebaseAuth.signOut();
            home();
        });
    }

    private void financeDashboard() {
        if (firestore == null || firebaseAuth == null
                || firebaseAuth.getCurrentUser() == null) {
            Toast.makeText(this, tr("एडमिन लॉगिन उपलब्ध नहीं है।", "Admin login is not available."), Toast.LENGTH_LONG).show();
            return;
        }

        setup();
        logo();
        heading(tr("पंडित कमाई और कंपनी हिसाब", "Pandit Earnings and Company Accounts"));
        addParagraph(tr("वित्तीय प्रबंधन", "Financial Management"),
                tr("पूरी हुई बुकिंग की दक्षिणा और कंपनी कमीशन यहाँ दर्ज करें।", "Record dakshina and company commission for completed bookings here."));
        addParagraph(tr("कमीशन नियम", "Commission Rules"), tr("डिफॉल्ट कंपनी कमीशन 20% है। हर बुकिंग में Admin इसे बदल सकता है।", "The default company commission is 20%. Admin can change it for each booking."));
        button(tr("वापस डैशबोर्ड पर", "Back to Dashboard"), () -> adminDashboard());
        button(tr("पंडित सैलरी / एडवांस प्रबंधन", "Pandit Salary / Advance Management"), () -> panditAccounts());

        firestore.collection("bookings")
                .whereEqualTo("status", "कार्य पूर्ण")
                .get()
                .addOnSuccessListener(snapshot -> {
                    long totalDakshina = 0;
                    long totalCompanyCommission = 0;
                    long totalPanditNet = 0;
                    int pendingDakshina = 0;

                    if (snapshot.isEmpty()) {
                        addParagraph(
                                tr("अभी पूरी हुई बुकिंग नहीं है", "No completed bookings yet"),
                                tr("पंडित द्वारा काम पूरा करने के बाद बुकिंग यहाँ दिखाई देगी।",
                                        "Bookings will appear here after the pandit completes the work."));

                        addParagraph(
                                tr("कुल वित्तीय सारांश", "Total Financial Summary"),
                                tr("कुल दक्षिणा: ₹", "Total Dakshina: ₹") + totalDakshina
                                        + "\n" + tr("कुल कंपनी कमीशन: ₹", "Total Company Commission: ₹")
                                        + totalCompanyCommission
                                        + "\n" + tr("पंडितों की कुल शुद्ध कमाई: ₹",
                                        "Total Pandit Net Earnings: ₹") + totalPanditNet
                                        + "\n" + tr("दक्षिणा दर्ज होना बाकी: ", "Dakshina pending: ")
                                        + pendingDakshina);
                        return;
                    }

                    for (com.google.firebase.firestore.DocumentSnapshot doc
                            : snapshot.getDocuments()) {
                        String id = doc.getId();
                        String puja = doc.getString("puja");
                        String panditUid = doc.getString("assignedPanditUid");
                        Long dakshina = doc.getLong("panditDakshina");
                        Long company = doc.getLong("companyCommission");
                        Long net = doc.getLong("panditNet");

                        if (dakshina != null) {
                            totalDakshina += dakshina;
                        } else {
                            pendingDakshina++;
                        }

                        if (company != null) {
                            totalCompanyCommission += company;
                        }
                        if (net != null) {
                            totalPanditNet += net;
                        }

                        String details = tr("दक्षिणा: ₹", "Dakshina: ₹")
                                + (dakshina == null
                                ? tr("अभी दर्ज नहीं", "Not recorded yet") : dakshina)
                                + "\n" + tr("कंपनी कमीशन: ₹", "Company Commission: ₹")
                                + (company == null ? "-" : company)
                                + "\n" + tr("पंडित की कमाई: ₹", "Pandit Earnings: ₹")
                                + (net == null ? "-" : net);

                        addParagraph(
                                puja == null ? tr("पूरी हुई पूजा", "Completed Puja") : puja,
                                details);

                        button(
                                tr("दक्षिणा और कमीशन दर्ज / बदलें",
                                        "Add / Edit Dakshina and Commission"),
                                () -> openBookingFinanceIfCommission(id, panditUid, dakshina));
                    }

                    addParagraph(
                            tr("कुल वित्तीय सारांश", "Total Financial Summary"),
                            tr("कुल दक्षिणा: ₹", "Total Dakshina: ₹") + totalDakshina
                                    + "\n" + tr("कुल कंपनी कमीशन: ₹", "Total Company Commission: ₹")
                                    + totalCompanyCommission
                                    + "\n" + tr("पंडितों की कुल शुद्ध कमाई: ₹",
                                    "Total Pandit Net Earnings: ₹") + totalPanditNet
                                    + "\n" + tr("दक्षिणा दर्ज होना बाकी: ", "Dakshina pending: ")
                                    + pendingDakshina);
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        tr("वित्तीय सूची नहीं मिली: ", "Could not load financial records: ") + e.getMessage(),
                        Toast.LENGTH_LONG).show());
    }

    private void panditAccounts() {
        if (firestore == null || firebaseAuth == null
                || firebaseAuth.getCurrentUser() == null) {
            Toast.makeText(this, "एडमिन लॉगिन उपलब्ध नहीं है।",
                    Toast.LENGTH_LONG).show();
            return;
        }

        setup();
        logo();
        heading(tr("पंडित सैलरी / एडवांस प्रबंधन", "Pandit Salary / Advance Management"));
        addParagraph(tr("पंडितों का भुगतान मॉडल", "Pandit Payment Model"),
                tr("हर पंडित के लिए मासिक सैलरी या कमीशन मॉडल चुनें।", "Choose a monthly salary or commission model for each pandit."));
        button(tr("वापस वित्तीय डैशबोर्ड", "Back to Financial Dashboard"), () -> financeDashboard());

        firestore.collection("users")
                .whereEqualTo("role", "pandit")
                .whereEqualTo("approvalStatus", "approved")
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        addParagraph(tr("कोई स्वीकृत पंडित नहीं", "No approved pandits"),
                                tr("पहले पंडित का रजिस्ट्रेशन और Admin approval पूरा करें।", "Complete pandit registration and admin approval first."));
                        return;
                    }

                    for (com.google.firebase.firestore.DocumentSnapshot doc
                            : snapshot.getDocuments()) {
                        String uid = doc.getId();
                        String phone = doc.getString("phone");

                        firestore.collection("panditProfiles").document(uid).get()
                                .addOnCompleteListener(task -> {
                                    String panditName = phone == null ? uid : phone;
                                    if (task.isSuccessful() && task.getResult() != null
                                            && task.getResult().exists()) {
                                        String savedName = task.getResult().getString("name");
                                        if (savedName != null && !savedName.trim().isEmpty()) {
                                            panditName = savedName.trim();
                                        }
                                    }

                                    addParagraph(
                                            tr("पंडित: ", "Pandit: ") + panditName,
                                            tr("भुगतान का मॉडल चुनें।", "Choose a payment model."));

                                    button(tr("मासिक सैलरी मॉडल सेट करें", "Set Monthly Salary Model"),
                                            () -> editPanditAccount(uid, phone, "salary"));
                                    button(tr("कमीशन मॉडल सेट करें", "Set Commission Model"),
                                            () -> editPanditAccount(uid, phone, "commission"));
                                    button(tr("सैलरी / भुगतान हिसाब देखें", "View Salary / Payment Records"),
                                            () -> showPanditFinance(uid, phone));
                                });
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        tr("पंडितों की सूची नहीं मिली: ", "Could not load pandit list: ") + e.getMessage(),
                        Toast.LENGTH_LONG).show());
    }

    private void editPanditAccount(String uid, String phone, String employmentType) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(40, 12, 40, 4);

        EditText salaryField = new EditText(this);
        salaryField.setHint(tr("मासिक सैलरी (₹)", "Monthly Salary (₹)"));
        salaryField.setInputType(2);
        form.addView(salaryField);

        EditText percentField = new EditText(this);
        percentField.setHint(tr("कंपनी कमीशन प्रतिशत", "Company Commission Percentage"));
        percentField.setInputType(2);
        percentField.setText("20");
        form.addView(percentField);

        firestore.collection("panditAccounts").document(uid).get()
                .addOnSuccessListener(oldDoc -> {
                    Long oldSalary = oldDoc.getLong("monthlySalary");
                    Long oldPercent = oldDoc.getLong("commissionPercent");
                    if (oldSalary != null) salaryField.setText(String.valueOf(oldSalary));
                    if (oldPercent != null) percentField.setText(String.valueOf(oldPercent));

                    new AlertDialog.Builder(this)
                            .setTitle(employmentType.equals("salary")
                                    ? tr("मासिक सैलरी सेट करें", "Set Monthly Salary") : tr("कमीशन मॉडल सेट करें", "Set Commission Model"))
                            .setMessage(tr("सैलरी मॉडल में मासिक वेतन भरें। कमीशन मॉडल में प्रतिशत भरें।", "Enter monthly pay for salary model or percentage for commission model."))
                            .setView(form)
                            .setPositiveButton(tr("सेव करें", "Save"), (dialog, which) -> {
                                try {
                                    String salaryText = salaryField.getText().toString().trim();
                                    String percentText = percentField.getText().toString().trim();
                                    long salary = salaryText.isEmpty() ? 0
                                            : Long.parseLong(salaryText);
                                    int percent = Integer.parseInt(percentText);

                                    if (salary < 0 || percent < 0 || percent > 100) {
                                        Toast.makeText(this, tr("राशि और प्रतिशत सही भरें।", "Enter a valid salary and percentage."),
                                                Toast.LENGTH_LONG).show();
                                        return;
                                    }

                                    Map<String, Object> account = new HashMap<>();
                                    account.put("uid", uid);
                                    account.put("phone", phone == null ? "" : phone);
                                    account.put("employmentType", employmentType);
                                    account.put("monthlySalary", salary);
                                    account.put("commissionPercent", percent);
                                    account.put("updatedAt",
                                            com.google.firebase.firestore.FieldValue.serverTimestamp());
                                    account.put("updatedBy",
                                            firebaseAuth.getCurrentUser().getUid());

                                    firestore.collection("panditAccounts").document(uid)
                                            .set(account,
                                                    com.google.firebase.firestore.SetOptions.merge())
                                            .addOnSuccessListener(v -> {
                                                Toast.makeText(this, tr("पंडित का भुगतान मॉडल सेव हो गया।", "Pandit payment model saved."),
                                                        Toast.LENGTH_LONG).show();
                                                panditAccounts();
                                            })
                                            .addOnFailureListener(e -> Toast.makeText(this,
                                                    tr("सेव नहीं हुआ: ", "Could not save: ") + e.getMessage(),
                                                    Toast.LENGTH_LONG).show());
                                } catch (NumberFormatException e) {
                                    Toast.makeText(this, tr("सही संख्या भरें।", "Enter a valid number."),
                                            Toast.LENGTH_LONG).show();
                                }
                            })
                            .setNegativeButton(tr("रद्द करें", "Cancel"), null)
                            .show();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        tr("पुराना हिसाब नहीं पढ़ सके: ", "Could not load previous account: ") + e.getMessage(),
                        Toast.LENGTH_LONG).show());
    }

    private void showPanditFinance(String uid, String phone) {
        setup();
        logo();
        heading("पंडित भुगतान हिसाब");
        button("वापस पंडित सूची", () -> panditAccounts());

        firestore.collection("panditAccounts").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        addParagraph("भुगतान मॉडल सेट नहीं है",
                                "पहले इस पंडित का सैलरी या कमीशन मॉडल सेट करें।");
                        return;
                    }

                    String type = doc.getString("employmentType");
                    Long salary = doc.getLong("monthlySalary");
                    Long paid = doc.getLong("salaryPaidTotal");
                    Long advance = doc.getLong("advanceOutstanding");
                    Long advanceReturned = doc.getLong("advanceReturnedTotal");
                    Long salaryAdvanceDeducted = doc.getLong("salaryAdvanceDeductedTotal");
                    Long panditNetTotal = doc.getLong("panditNetEarnedTotal");
                    Long companyCommissionTotal = doc.getLong("companyCommissionTotal");

                    String model = "salary".equals(type) ? "मासिक सैलरी" : "कमीशन";
                    addParagraph("भुगतान मॉडल: " + model,
                            "मासिक सैलरी: ₹" + (salary == null ? 0 : salary)
                                    + "\nअब तक सैलरी भुगतान: ₹" + (paid == null ? 0 : paid)
                                    + "\nबाकी एडवांस: ₹" + (advance == null ? 0 : advance)
                                    + "\nकुल एडवांस वापसी: ₹" + (advanceReturned == null ? 0 : advanceReturned)
                                    + "\nसैलरी से कुल एडवांस कटौती: ₹" + (salaryAdvanceDeducted == null ? 0 : salaryAdvanceDeducted)
                                    + "\nपंडित की कुल शुद्ध कमाई: ₹"
                                    + (panditNetTotal == null ? 0 : panditNetTotal)
                                    + "\nकंपनी का कुल कमीशन: ₹"
                                    + (companyCommissionTotal == null ? 0 : companyCommissionTotal));

                    if ("salary".equals(type)) {
                        button("सैलरी भुगतान दर्ज करें",
                                () -> addPanditTransaction(uid, phone, "salary"));
                        button("एडवांस दर्ज करें",
                                () -> addPanditTransaction(uid, phone, "advance"));
                        button("एडवांस वापस प्राप्त करें",
                                () -> recordAdvanceAdjustment(uid, phone, "advance_return"));
                        button("सैलरी से एडवांस काटें",
                                () -> recordAdvanceAdjustment(uid, phone, "advance_deduction"));

                    }

                    firestore.collection("panditAccounts").document(uid)
                            .collection("transactions")
                            .orderBy("createdAt",
                                    com.google.firebase.firestore.Query.Direction.DESCENDING)
                            .get()
                            .addOnSuccessListener(history -> {
                                addParagraph(tr("भुगतान का इतिहास", "Payment History"),
                                        history.isEmpty() ? tr("अभी कोई लेन-देन दर्ज नहीं है।", "No transactions recorded yet.")
                                                : tr("कुल रिकॉर्ड: ", "Total Records: ") + history.size());

                                for (com.google.firebase.firestore.DocumentSnapshot item
                                        : history.getDocuments()) {
                                    String transactionType = item.getString("type");
                                    Long amount = item.getLong("amount");
                                    String month = item.getString("month");
                                    String note = item.getString("note");

                                    addParagraph(
                                            "salary".equals(transactionType) ? tr("सैलरी भुगतान", "Salary Payment")
                                                    : "advance_return".equals(transactionType) ? tr("एडवांस वापसी", "Advance Returned")
                                                    : "advance_deduction".equals(transactionType) ? tr("सैलरी से एडवांस कटौती", "Advance Deducted from Salary")
                                                    : tr("एडवांस", "Advance"),
                                            tr("राशि: ₹", "Amount: ₹") + (amount == null ? 0 : amount)
                                                    + tr("\nमहीना: ", "\nMonth: ") + (month == null ? "-" : month)
                                                    + tr("\nविवरण: ", "\nDetails: ") + (note == null ? "-" : note));
                                }
                            })
                            .addOnFailureListener(e -> Toast.makeText(this,
                                    tr("भुगतान इतिहास नहीं मिला: ", "Payment history not found: ") + e.getMessage(),
                                    Toast.LENGTH_LONG).show());
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        tr("पंडित का हिसाब नहीं मिला: ", "Pandit account not found: ") + e.getMessage(),
                        Toast.LENGTH_LONG).show());
    }

    private void addPanditTransaction(String uid, String phone, String type) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(40, 12, 40, 4);

        EditText amountField = new EditText(this);
        amountField.setHint(tr("रकम (₹)", "Amount (₹)"));
        amountField.setInputType(2);
        form.addView(amountField);

        EditText monthField = new EditText(this);
        monthField.setHint(tr("महीना (जैसे December 2026)", "Month (e.g. December 2026)"));
        form.addView(monthField);

        EditText noteField = new EditText(this);
        noteField.setHint(tr("विवरण / भुगतान का तरीका", "Details / Payment Method"));
        form.addView(noteField);

        new AlertDialog.Builder(this)
                .setTitle("salary".equals(type)
                        ? tr("सैलरी भुगतान दर्ज करें", "Record Salary Payment") : tr("एडवांस दर्ज करें", "Record Advance"))
                .setView(form)
                .setPositiveButton(tr("रिकॉर्ड सेव करें", "Save Record"), (dialog, which) -> {
                    try {
                        long amount = Long.parseLong(
                                amountField.getText().toString().trim());

                        if (amount <= 0) {
                            Toast.makeText(this, tr("रकम शून्य से अधिक भरें।", "Amount must be greater than zero."),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        String month = monthField.getText().toString().trim();
                        String note = noteField.getText().toString().trim();

                        com.google.firebase.firestore.DocumentReference accountRef =
                                firestore.collection("panditAccounts").document(uid);
                        com.google.firebase.firestore.DocumentReference transactionRef =
                                accountRef.collection("transactions").document();

                        Map<String, Object> transaction = new HashMap<>();
                        transaction.put("uid", uid);
                        transaction.put("phone", phone == null ? "" : phone);
                        transaction.put("type", type);
                        transaction.put("amount", amount);
                        transaction.put("month", month);
                        transaction.put("note", note);
                        transaction.put("createdAt",
                                com.google.firebase.firestore.FieldValue.serverTimestamp());
                        transaction.put("createdBy",
                                firebaseAuth.getCurrentUser().getUid());

                        Map<String, Object> accountUpdate = new HashMap<>();
                        if ("salary".equals(type)) {
                            accountUpdate.put("salaryPaidTotal",
                                    com.google.firebase.firestore.FieldValue.increment(amount));
                        } else {
                            accountUpdate.put("advanceOutstanding",
                                    com.google.firebase.firestore.FieldValue.increment(amount));
                        }
                        accountUpdate.put("updatedAt",
                                com.google.firebase.firestore.FieldValue.serverTimestamp());

                        com.google.firebase.firestore.WriteBatch batch =
                                firestore.batch();
                        batch.set(transactionRef, transaction);
                        batch.update(accountRef, accountUpdate);

                        batch.commit()
                                .addOnSuccessListener(v -> {
                                    Toast.makeText(this, tr("भुगतान रिकॉर्ड सेव हो गया।", "Payment record saved."),
                                            Toast.LENGTH_LONG).show();
                                    showPanditFinance(uid, phone);
                                })
                                .addOnFailureListener(e -> Toast.makeText(this,
                                        tr("रिकॉर्ड सेव नहीं हुआ: ", "Could not save record: ") + e.getMessage(),
                                        Toast.LENGTH_LONG).show());

                    } catch (NumberFormatException e) {
                        Toast.makeText(this, tr("रकम सही अंकों में भरें।", "Enter a valid amount."),
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(tr("रद्द करें", "Cancel"), null)
                .show();
    }


    private void recordAdvanceAdjustment(String uid, String phone, String type) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(40, 12, 40, 4);

        EditText amountField = new EditText(this);
        amountField.setHint(tr("रकम (₹)", "Amount (₹)"));
        amountField.setInputType(2);
        form.addView(amountField);

        EditText monthField = new EditText(this);
        monthField.setHint(tr("महीना (जैसे December 2026)", "Month (e.g. December 2026)"));
        form.addView(monthField);

        EditText noteField = new EditText(this);
        noteField.setHint(tr("विवरण / भुगतान का तरीका", "Details / Payment Method"));
        form.addView(noteField);

        boolean isReturn = "advance_return".equals(type);

        new AlertDialog.Builder(this)
                .setTitle(isReturn ? tr("एडवांस वापसी दर्ज करें", "Record Advance Repayment")
                        : tr("सैलरी से एडवांस कटौती", "Deduct Advance from Salary"))
                .setView(form)
                .setPositiveButton(tr("रिकॉर्ड सेव करें", "Save Record"), (dialog, which) -> {
                    try {
                        long amount = Long.parseLong(
                                amountField.getText().toString().trim());

                        if (amount <= 0) {
                            Toast.makeText(this, tr("रकम शून्य से अधिक भरें।", "Amount must be greater than zero."),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        String month = monthField.getText().toString().trim();
                        String note = noteField.getText().toString().trim();

                        com.google.firebase.firestore.DocumentReference accountRef =
                                firestore.collection("panditAccounts").document(uid);
                        com.google.firebase.firestore.DocumentReference transactionRef =
                                accountRef.collection("transactions").document();

                        String adminUid = firebaseAuth.getCurrentUser().getUid();

                        firestore.runTransaction(
                                (com.google.firebase.firestore.Transaction.Function<Void>) transaction -> {
                                    com.google.firebase.firestore.DocumentSnapshot account =
                                            transaction.get(accountRef);

                                    if (!account.exists()) {
                                        throw new IllegalStateException(
                                                tr("पंडित का खाता नहीं मिला।", "Pandit account not found."));
                                    }

                                    Long oldValue = account.getLong("advanceOutstanding");
                                    long outstanding = oldValue == null ? 0 : oldValue;

                                    if (amount > outstanding) {
                                        throw new IllegalStateException(
                                                tr("कटौती या वापसी बकाया एडवांस से अधिक नहीं हो सकती। बाकी: ₹", "Repayment or deduction cannot exceed outstanding advance. Remaining: ₹")
                                                        + outstanding);
                                    }

                                    Map<String, Object> transactionData = new HashMap<>();
                                    transactionData.put("uid", uid);
                                    transactionData.put("phone", phone == null ? "" : phone);
                                    transactionData.put("type", type);
                                    transactionData.put("amount", amount);
                                    transactionData.put("month", month);
                                    transactionData.put("note", note);
                                    transactionData.put("createdAt",
                                            com.google.firebase.firestore.FieldValue.serverTimestamp());
                                    transactionData.put("createdBy", adminUid);

                                    Map<String, Object> accountUpdate = new HashMap<>();
                                    accountUpdate.put("advanceOutstanding",
                                            outstanding - amount);

                                    if (isReturn) {
                                        Long oldReturned = account.getLong("advanceReturnedTotal");
                                        accountUpdate.put("advanceReturnedTotal",
                                                (oldReturned == null ? 0 : oldReturned) + amount);
                                    } else {
                                        Long oldDeducted = account.getLong("salaryAdvanceDeductedTotal");
                                        accountUpdate.put("salaryAdvanceDeductedTotal",
                                                (oldDeducted == null ? 0 : oldDeducted) + amount);
                                    }

                                    accountUpdate.put("updatedAt",
                                            com.google.firebase.firestore.FieldValue.serverTimestamp());

                                    transaction.set(transactionRef, transactionData);
                                    transaction.update(accountRef, accountUpdate);
                                    return null;
                                })
                                .addOnSuccessListener(v -> {
                                    Toast.makeText(this, tr("एडवांस का हिसाब सेव हो गया।", "Advance adjustment saved."),
                                            Toast.LENGTH_LONG).show();
                                    showPanditFinance(uid, phone);
                                })
                                .addOnFailureListener(e -> Toast.makeText(this,
                                        tr("हिसाब सेव नहीं हुआ: ", "Could not save adjustment: ") + e.getMessage(),
                                        Toast.LENGTH_LONG).show());

                    } catch (NumberFormatException e) {
                        Toast.makeText(this, tr("रकम सही अंकों में भरें।", "Enter a valid amount."),
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(tr("रद्द करें", "Cancel"), null)
                .show();
    }

    private void openBookingFinanceIfCommission(
            String bookingId, String panditUid, Long dakshina) {
        if (panditUid == null || panditUid.trim().isEmpty()) {
            Toast.makeText(this, tr("इस बुकिंग में पंडित नियुक्त नहीं है।", "No pandit is assigned to this booking."),
                    Toast.LENGTH_LONG).show();
            return;
        }

        firestore.collection("panditAccounts").document(panditUid).get()
                .addOnSuccessListener(account -> {
                    if (!account.exists()) {
                        Toast.makeText(this,
                                tr("पहले इस पंडित का भुगतान मॉडल सेट करें।", "Set this pandit’s payment model first."),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    String type = account.getString("employmentType");
                    if ("salary".equals(type)) {
                        Toast.makeText(this,
                                tr("यह पंडित मासिक सैलरी मॉडल पर है। इस बुकिंग पर कमीशन नहीं लगेगा।", "This pandit is on a monthly salary model. No commission applies to this booking."),
                                Toast.LENGTH_LONG).show();
                    } else if ("commission".equals(type)) {
                        Long savedPercent = account.getLong("commissionPercent");
                        editBookingFinance(bookingId, panditUid, dakshina,
                                savedPercent == null ? 20 : savedPercent.intValue());
                    } else {
                        Toast.makeText(this,
                                tr("पंडित का भुगतान मॉडल सही सेट नहीं है।", "Pandit payment model is not configured correctly."),
                                Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        tr("भुगतान मॉडल जाँच नहीं सके: ", "Could not check payment model: ") + e.getMessage(),
                        Toast.LENGTH_LONG).show());
    }

    private void editBookingFinance(
            String bookingId, String panditUid, Long oldDakshina, int defaultPercent) {

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(40, 12, 40, 4);

        EditText dakshinaField = new EditText(this);
        dakshinaField.setHint(tr("पंडित की कुल दक्षिणा (₹)", "Pandit Total Dakshina (₹)"));
        dakshinaField.setInputType(2);
        if (oldDakshina != null) {
            dakshinaField.setText(String.valueOf(oldDakshina));
        }
        form.addView(dakshinaField);

        EditText percentField = new EditText(this);
        percentField.setHint(tr("कंपनी कमीशन प्रतिशत", "Company Commission Percentage"));
        percentField.setInputType(2);
        percentField.setText(String.valueOf(defaultPercent));
        form.addView(percentField);

        new AlertDialog.Builder(this)
                .setTitle(tr("दक्षिणा और कमीशन", "Dakshina and Commission"))
                .setMessage(tr("दक्षिणा और कमीशन प्रतिशत भरें।", "Enter dakshina and commission percentage."))
                .setView(form)
                .setPositiveButton(tr("हिसाब सेव करें", "Save Calculation"), (dialog, which) -> {
                    try {
                        long dakshina = Long.parseLong(
                                dakshinaField.getText().toString().trim());
                        int percent = Integer.parseInt(
                                percentField.getText().toString().trim());

                        if (dakshina <= 0 || percent < 0 || percent > 100) {
                            Toast.makeText(this,
                                    tr("दक्षिणा 0 से अधिक रखें और कमीशन 0 से 100 के बीच रखें।",
                                            "Dakshina must be greater than 0 and commission must be between 0 and 100."),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        Map<String, Object> payload = new HashMap<>();
                        payload.put("bookingId", bookingId);
                        payload.put("panditUid", panditUid);
                        payload.put("dakshina", dakshina);
                        payload.put("commissionPercent", percent);

                        com.google.firebase.functions.FirebaseFunctions.getInstance()
                                .getHttpsCallable("saveBookingFinance")
                                .call(payload)
                                .addOnSuccessListener(result -> {
                                    Toast.makeText(this,
                                            tr("पंडित की कमाई और कंपनी कमीशन सुरक्षित रूप से सेव हो गया।",
                                                    "Pandit earnings and company commission saved securely."),
                                            Toast.LENGTH_LONG).show();
                                    financeDashboard();
                                })
                                .addOnFailureListener(e -> Toast.makeText(this,
                                        tr("हिसाब सेव नहीं हुआ: ", "Could not save calculation: ")
                                                + e.getMessage(),
                                        Toast.LENGTH_LONG).show());

                    } catch (NumberFormatException e) {
                        Toast.makeText(this,
                                tr("दक्षिणा और कमीशन सही अंकों में भरें।",
                                        "Enter valid numbers for dakshina and commission."),
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(tr("रद्द करें", "Cancel"), null)
                .show();
    }

    private void adminBookings() {
        if (firestore == null || firebaseAuth == null
                || firebaseAuth.getCurrentUser() == null) {
            Toast.makeText(this, tr("एडमिन लॉगिन उपलब्ध नहीं है।", "Admin login is unavailable."), Toast.LENGTH_LONG).show();
            return;
        }

        setup();
        logo();
        heading(tr("नई पूजा बुकिंग", "New Puja Bookings"));
        addParagraph(tr("बुकिंग प्रबंधन", "Booking Management"), tr("नई बुकिंग चुनें और उसके लिए मंजूर पंडित आवंटित करें।", "Select a new booking and assign an approved pandit."));
        button(tr("वापस डैशबोर्ड पर", "Back to Dashboard"), () -> adminDashboard());

        firestore.collection("bookings")
                .whereEqualTo("status", "नई बुकिंग")
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        addParagraph(tr("नई बुकिंग नहीं है", "No New Bookings"),
                                tr("अभी कोई ऐसी बुकिंग नहीं है जिसे पंडित को देना हो।", "There are no bookings waiting for pandit assignment."));
                        return;
                    }

                    for (com.google.firebase.firestore.DocumentSnapshot doc
                            : snapshot.getDocuments()) {
                        String id = doc.getId();
                        String puja = doc.getString("puja");
                        String customer = doc.getString("customerName");
                        String date = doc.getString("date");
                        String time = doc.getString("time");
                        String address = doc.getString("address");

                        String details = tr("ग्राहक: ", "Customer: ") + (customer == null ? "-" : customer)
                                + "\n" + tr("तारीख: ", "Date: ") + (date == null ? "-" : date)
                                + "\n" + tr("समय: ", "Time: ") + (time == null ? "-" : time)
                                + "\n" + tr("पता: ", "Address: ") + (address == null ? "-" : address);

                        addParagraph(puja == null ? tr("पूजा बुकिंग", "Puja Booking") : pujaLabel(puja), details);
                        button(tr("इस बुकिंग के लिए पंडित चुनें", "Choose Pandit for This Booking"),
                                () -> selectPanditForBooking(id));
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        tr("बुकिंग सूची नहीं मिली: ", "Could not load bookings: ") + e.getMessage(),
                        Toast.LENGTH_LONG).show());
    }

    private void selectPanditForBooking(String bookingId) {
        firestore.collection("users")
                .whereEqualTo("role", "pandit")
                .whereEqualTo("approvalStatus", "approved")
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        new AlertDialog.Builder(this)
                                .setMessage(tr("अभी कोई मंजूर पंडित उपलब्ध नहीं है।", "No approved pandits are available right now."))
                                .setPositiveButton(tr("ठीक है", "OK"), null)
                                .show();
                        return;
                    }

                    List<com.google.firebase.firestore.DocumentSnapshot> pandits =
                            snapshot.getDocuments();
                    String[] names = new String[pandits.size()];

                    for (int i = 0; i < pandits.size(); i++) {
                        String phone = pandits.get(i).getString("phone");
                        names[i] = phone == null ? tr("पंडित ", "Pandit ") + (i + 1) : phone;
                    }

                    new AlertDialog.Builder(this)
                            .setTitle(tr("मंजूर पंडित चुनें", "Select an Approved Pandit"))
                            .setItems(names, (dialog, which) -> {
                                com.google.firebase.firestore.DocumentSnapshot selected =
                                        pandits.get(which);
                                String phone = selected.getString("phone");
                                assignBookingToPandit(
                                        bookingId, selected.getId(), phone);
                            })
                            .setNegativeButton(tr("रद्द करें", "Cancel"), null)
                            .show();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        tr("पंडित सूची नहीं मिली: ", "Could not load pandits: ") + e.getMessage(),
                        Toast.LENGTH_LONG).show());
    }

    private void assignBookingToPandit(
            String bookingId, String panditUid, String panditPhone) {
        if (firestore == null || firebaseAuth == null
                || firebaseAuth.getCurrentUser() == null) {
            Toast.makeText(this, tr("एडमिन लॉगिन उपलब्ध नहीं है।", "Admin login is unavailable."), Toast.LENGTH_LONG).show();
            return;
        }

        Map<String, Object> changes = new HashMap<>();
        changes.put("assignedPanditUid", panditUid);
        changes.put("assignedPanditPhone", panditPhone == null ? "" : panditPhone);
        changes.put("status", "पंडित को भेजी गई");
        changes.put("assignedAt",
                com.google.firebase.firestore.FieldValue.serverTimestamp());
        changes.put("assignedBy", firebaseAuth.getCurrentUser().getUid());

        firestore.collection("bookings").document(bookingId).update(changes)
                .addOnSuccessListener(v -> {
                    Toast.makeText(this, tr("बुकिंग पंडित को भेज दी गई।", "Booking assigned to pandit."),
                            Toast.LENGTH_LONG).show();
                    adminBookings();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        tr("बुकिंग आवंटित नहीं हुई: ", "Could not assign booking: ") + e.getMessage(),
                        Toast.LENGTH_LONG).show());
    }

    private void pendingPandits() {
        if (firestore == null || firebaseAuth == null
                || firebaseAuth.getCurrentUser() == null) {
            Toast.makeText(this, tr("एडमिन लॉगिन उपलब्ध नहीं है।", "Admin login is unavailable."), Toast.LENGTH_LONG).show();
            return;
        }

        setup();
        logo();
        heading(tr("पंडित अप्रूवल", "Pandit Approval"));
        addParagraph(tr("Pending पंडित", "Pending Pandits"), tr("जिन पंडितों का अकाउंट अभी मंजूरी की प्रतीक्षा में है।", "Pandits whose accounts are waiting for approval."));

        button(tr("वापस डैशबोर्ड पर", "Back to Dashboard"), () -> adminDashboard());

        firestore.collection("users")
                .whereEqualTo("role", "pandit")
                .whereEqualTo("approvalStatus", "pending")
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        addParagraph(tr("कोई पेंडिंग आवेदन नहीं", "No Pending Applications"),
                                tr("अभी मंजूरी के लिए कोई नया पंडित उपलब्ध नहीं है।", "There are no new pandit applications awaiting approval."));
                        return;
                    }

                    for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                        String uid = doc.getId();
                        String phone = doc.getString("phone");
                        if (phone == null) phone = tr("मोबाइल नंबर उपलब्ध नहीं", "Mobile number unavailable");

                        addParagraph(tr("पंडित: ", "Pandit: ") + phone, tr("अकाउंट स्थिति: Pending", "Account Status: Pending"));

                        button(tr("मंजूर करें", "Approve"), () -> reviewPandit(uid, true));
                        button(tr("अस्वीकार करें", "Reject"), () -> reviewPandit(uid, false));
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        tr("पंडित सूची नहीं मिली: ", "Could not load pandit list: ") + e.getMessage(),
                        Toast.LENGTH_LONG).show());
    }

    private void reviewPandit(String panditUid, boolean approve) {
        if (firebaseAuth == null || firebaseAuth.getCurrentUser() == null || firestore == null) {
            Toast.makeText(this, tr("एडमिन लॉगिन उपलब्ध नहीं है।", "Admin login is unavailable."), Toast.LENGTH_LONG).show();
            return;
        }

        Map<String, Object> changes = new HashMap<>();
        changes.put("approvalStatus", approve ? "approved" : "rejected");
        changes.put("reviewedAt",
                com.google.firebase.firestore.FieldValue.serverTimestamp());
        changes.put("reviewedBy", firebaseAuth.getCurrentUser().getUid());

        firestore.collection("users").document(panditUid).update(changes)
                .addOnSuccessListener(v -> {
                    Toast.makeText(this,
                            approve ? tr("पंडित अकाउंट मंजूर हो गया।", "Pandit account approved.") : tr("पंडित आवेदन अस्वीकार हुआ।", "Pandit application rejected."),
                            Toast.LENGTH_LONG).show();
                    pendingPandits();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        tr("स्थिति अपडेट नहीं हुई: ", "Could not update status: ") + e.getMessage(),
                        Toast.LENGTH_LONG).show());
    }

    private void customerDashboard() {
        if (firebaseAuth == null || firebaseAuth.getCurrentUser() == null) {
            startPhoneLogin("ग्राहक");
            return;
        }

        setup();
        logo();
        heading(tr("ग्राहक डैशबोर्ड", "Customer Dashboard"));
        addParagraph(tr("स्वागत है", "Welcome"), tr("Shandilya Group में आपका स्वागत है। यहाँ से अपनी पूजा बुकिंग और जानकारी देख सकते हैं।", "Welcome to Shandilya Group. You can view your puja bookings and information here."));
        button(tr("नई पूजा बुक करें", "Book a Puja"), () -> allPujas());
        button(tr("मेरी बुकिंग देखें", "My Bookings"), () -> myBookings());
        button(tr("मेरी प्रोफाइल", "My Profile"), () -> customerProfile());
        button(tr("लॉगआउट", "Logout"), () -> {
            firebaseAuth.signOut();
            home();
            Toast.makeText(this, tr("आप लॉगआउट हो गए हैं।", "You have been logged out."), Toast.LENGTH_SHORT).show();
        });
    }

    private void myBookings() {
        if (firebaseAuth == null || firebaseAuth.getCurrentUser() == null) {
            startPhoneLogin("ग्राहक");
            return;
        }
        if (firestore == null) {
            Toast.makeText(this, tr("Firebase उपलब्ध नहीं है।", "Firebase is unavailable."), Toast.LENGTH_LONG).show();
            return;
        }

        String uid = firebaseAuth.getCurrentUser().getUid();
        setup();
        heading(tr("मेरी पूजा बुकिंग", "My Puja Bookings"));
        addParagraph(tr("बुकिंग", "Bookings"), tr("आपकी बुकिंग लोड हो रही हैं...", "Loading your bookings..."));

        firestore.collection("bookings")
                .whereEqualTo("customerUid", uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    layout.removeAllViews();
                    heading(tr("मेरी पूजा बुकिंग", "My Puja Bookings"));

                    if (snapshot.isEmpty()) {
                        addParagraph(tr("अभी कोई बुकिंग नहीं", "No Bookings Yet"), tr("नई पूजा बुक करने के लिए नीचे बटन दबाएँ।", "Tap the button below to book a new puja."));
                    } else {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                            String puja = doc.getString("puja");
                            String date = doc.getString("date");
                            String time = doc.getString("time");
                            String status = doc.getString("status");

                            String details = tr("तारीख: ", "Date: ") + (date == null ? "-" : date)
                                    + "\n" + tr("समय: ", "Time: ") + (time == null ? "-" : time)
                                    + "\n" + tr("स्थिति: ", "Status: ") + (status == null ? tr("जानकारी उपलब्ध नहीं", "Information unavailable") : status);
                            addParagraph(puja == null ? tr("पूजा बुकिंग", "Puja Booking") : pujaLabel(puja), details);
                        }
                    }
                    button(tr("नई पूजा बुक करें", "Book a Puja"), () -> allPujas());
                    button(tr("डैशबोर्ड पर वापस जाएँ", "Back to Dashboard"), () -> customerDashboard());
                })
                .addOnFailureListener(error ->
                        Toast.makeText(this, tr("बुकिंग नहीं खुलीं: ", "Could not load bookings: ") + error.getMessage(), Toast.LENGTH_LONG).show());
    }



    private void customerProfile() {
        if (firebaseAuth == null || firebaseAuth.getCurrentUser() == null) {
            startPhoneLogin("ग्राहक");
            return;
        }

        FirebaseUser user = firebaseAuth.getCurrentUser();
        String uid = user.getUid();
        selectedProfileImage = null;

        setup();
        layout.setBackgroundColor(Color.rgb(8, 8, 10));

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER);
        hero.setPadding(dp(18), dp(22), dp(18), dp(22));
        hero.setBackground(bg(Color.rgb(250, 247, 239), 22));
        hero.setElevation(dp(4));

        TextView emblem = txt("🙏", 36, gold, true);
        emblem.setGravity(Gravity.CENTER);
        hero.addView(emblem);

        TextView title = txt(tr("आपकी ग्राहक प्रोफाइल", "Your Customer Profile"), 23, navy, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(8), 0, dp(5));
        hero.addView(title);

        TextView subtitle = txt("SHANDILYA GROUP • CUSTOMER PROFILE",
                11, gold, true);
        subtitle.setGravity(Gravity.CENTER);
        hero.addView(subtitle);

        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.setMargins(0, 0, 0, dp(18));
        layout.addView(hero, hp);

        LinearLayout photoCard = new LinearLayout(this);
        photoCard.setOrientation(LinearLayout.VERTICAL);
        photoCard.setGravity(Gravity.CENTER);
        photoCard.setPadding(dp(12), dp(15), dp(12), dp(15));
        photoCard.setBackground(bg(Color.rgb(250, 247, 239), 18));
        photoCard.setElevation(dp(2));

        profilePhotoPreview = new ImageView(this);
        profilePhotoPreview.setImageResource(android.R.drawable.ic_menu_camera);
        profilePhotoPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        profilePhotoPreview.setBackground(bg(Color.rgb(245, 232, 199), 100));
        profilePhotoPreview.setPadding(dp(8), dp(8), dp(8), dp(8));

        LinearLayout.LayoutParams photoParams =
                new LinearLayout.LayoutParams(dp(116), dp(116));
        photoParams.gravity = Gravity.CENTER;
        photoCard.addView(profilePhotoPreview, photoParams);

        TextView photoLabel = txt(tr("अपनी प्रोफाइल फोटो लगाएँ", "Add Your Profile Photo"), 14, navy, true);
        photoLabel.setGravity(Gravity.CENTER);
        photoLabel.setPadding(0, dp(10), 0, dp(3));
        photoCard.addView(photoLabel);

        String phone = user.getPhoneNumber() == null
                ? tr("मोबाइल नंबर उपलब्ध नहीं", "Mobile number unavailable")
                : user.getPhoneNumber();

        TextView phoneLabel = txt(tr("✓ OTP सत्यापित मोबाइल: ", "✓ OTP Verified Mobile: ") + phone,
                13, Color.rgb(40, 115, 75), true);
        phoneLabel.setGravity(Gravity.CENTER);
        photoCard.addView(phoneLabel);

        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, -2);
        pp.setMargins(0, 0, 0, dp(14));
        layout.addView(photoCard, pp);

        button(tr("गैलरी से फोटो चुनें", "Choose Photo from Gallery"), () -> chooseProfilePhoto("customer"));

        profileHeading(tr("01  •  व्यक्तिगत जानकारी", "01  •  Personal Information"));
        profileParagraph(tr("पूरा नाम", "Full Name"), tr("अपना सही नाम लिखें।", "Enter your full name."));
        EditText name = profileField(tr("आपका पूरा नाम", "Your Full Name"), 1);

        profileParagraph(tr("ईमेल पता", "Email Address"), tr("ईमेल देना वैकल्पिक है।", "Email is optional."));
        EditText email = profileField(tr("ईमेल (वैकल्पिक)", "Email (Optional)"), 33);

        profileParagraph(tr("वैवाहिक स्थिति", "Marital Status"),
                tr("अपनी वैवाहिक स्थिति चुनें।", "Select your marital status."));
        Spinner maritalStatus = profileDropdown(
                tr("चुनें", "Select"), tr("अविवाहित", "Single"),
                tr("विवाहित", "Married"), tr("तलाकशुदा", "Divorced"),
                tr("विधवा/विधुर", "Widowed"), tr("अन्य", "Other"));

        profileParagraph(tr("व्यवसाय / पेशा", "Occupation / Profession"),
                tr("अपना कार्यक्षेत्र चुनें।", "Select your profession."));
        Spinner occupation = profileDropdown(
                tr("चुनें", "Select"), tr("नौकरी", "Job"),
                tr("व्यवसाय", "Business"), tr("स्वरोजगार", "Self-employed"),
                tr("गृहिणी", "Homemaker"), tr("विद्यार्थी", "Student"),
                tr("अन्य", "Other"));

        profileHeading(tr("02  •  पता और स्थान", "02  •  Address and Location"));
        profileParagraph(tr("पूरा पता", "Full Address"), tr("मकान नंबर, गली और क्षेत्र लिखें।", "Enter house number, street and area."));
        EditText address = profileField(tr("मकान नंबर, गली, क्षेत्र", "House Number, Street, Area"), 1);
        address.setMinLines(2);
        address.setGravity(Gravity.TOP | Gravity.START);

        EditText city = profileField(tr("शहर का नाम", "City"), 1);
        EditText pincode = profileField(tr("6 अंकों का पिन कोड", "6-digit PIN Code"), 2);
        pincode.setFilters(new android.text.InputFilter[]{
                new android.text.InputFilter.LengthFilter(6)
        });

        LinearLayout saveCard = new LinearLayout(this);
        saveCard.setOrientation(LinearLayout.VERTICAL);
        saveCard.setPadding(dp(12), dp(12), dp(12), dp(12));
        saveCard.setBackground(bg(Color.rgb(22, 22, 25), 18));
        saveCard.setElevation(dp(2));

        TextView note = txt(
                tr("आपकी जानकारी सुरक्षित रूप से Shandilya Group में सेव होगी।", "Your information will be saved securely with Shandilya Group."),
                12, Color.LTGRAY, false);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, dp(4), 0, dp(10));
        saveCard.addView(note);

        Button save = new Button(this);
        save.setText(tr("प्रोफाइल सेव करें", "Save Profile"));
        save.setTextSize(16);
        save.setAllCaps(false);
        save.setTypeface(null, Typeface.BOLD);
        save.setTextColor(navy);
        save.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(gold));
        saveCard.addView(save, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(0, dp(16), 0, dp(12));
        layout.addView(saveCard, sp);

        save.setOnClickListener(v -> {
            String fullName = name.getText().toString().trim();
            if (fullName.length() < 2) {
                name.setError(tr("कम से कम 2 अक्षर का नाम लिखें", "Enter a name with at least 2 characters"));
                return;
            }

            String pin = pincode.getText().toString().trim();
            if (!pin.isEmpty() && pin.length() != 6) {
                pincode.setError(tr("6 अंकों का पिन कोड लिखें", "Enter a 6-digit PIN code"));
                return;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("name", fullName);
            data.put("email", email.getText().toString().trim());
            data.put("maritalStatus", maritalStatus.getSelectedItem().toString());
            data.put("occupation", occupation.getSelectedItem().toString());
            data.put("address", address.getText().toString().trim());
            data.put("city", city.getText().toString().trim());
            data.put("pincode", pin);

            save.setEnabled(false);
            uploadProfilePhoto("customerProfiles", uid, data, () -> save.setEnabled(true));
        });

        if (firestore != null) {
            firestore.collection("customerProfiles").document(uid)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            name.setText(doc.getString("name"));
                            email.setText(doc.getString("email"));
                            selectProfileDropdown(maritalStatus, doc.getString("maritalStatus"));
                            selectProfileDropdown(occupation, doc.getString("occupation"));
                            address.setText(doc.getString("address"));
                            city.setText(doc.getString("city"));
                            pincode.setText(doc.getString("pincode"));

                            String photoUrl = doc.getString("photoUrl");
                            if (photoUrl != null && !photoUrl.isEmpty()) {
                                photoLabel.setText(tr("प्रोफाइल फोटो", "Profile Photo"));
                                loadSavedProfilePhoto(photoUrl);
                            }
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    tr("प्रोफाइल लोड नहीं हुई: ", "Could not load profile: ") + e.getMessage(),
                                    Toast.LENGTH_LONG).show());
        }

        button(tr("डैशबोर्ड पर वापस जाएँ", "Back to Dashboard"), () -> customerDashboard());
        button(tr("लॉगआउट", "Logout"), () -> {
            firebaseAuth.signOut();
            home();
        });
    }

    private void infoPage(String title, String message) {
        setup();
        heading(title);
        addParagraph(tr("जानकारी", "Information"), message);
        button(tr("होम पर वापस जाएँ", "Back to Home"), () -> home());
    }




    private void saveProfileRecord(String collection, String uid,
                                   Map<String, Object> data, Runnable onComplete) {
        if (firestore == null) {
            Toast.makeText(this, tr("Firebase उपलब्ध नहीं है।", "Firebase is not available."),
                    Toast.LENGTH_LONG).show();
            onComplete.run();
            return;
        }

        com.google.firebase.firestore.DocumentReference doc =
                firestore.collection(collection).document(uid);

        doc.get().addOnSuccessListener(snapshot -> {
            if (!snapshot.exists()) {
                data.put("uid", uid);
                data.put("createdAt",
                        com.google.firebase.firestore.FieldValue.serverTimestamp());
            }

            data.put("updatedAt",
                    com.google.firebase.firestore.FieldValue.serverTimestamp());

            doc.set(data, com.google.firebase.firestore.SetOptions.merge())
                    .addOnSuccessListener(v -> {
                        if (!"panditProfiles".equals(collection)) {
                            Toast.makeText(this,
                                    tr("प्रोफाइल सेव हो गई।", "Profile saved successfully."),
                                    Toast.LENGTH_LONG).show();
                            onComplete.run();
                            return;
                        }

                        Map<String, Object> publicData = new java.util.HashMap<>();
                        publicData.put("uid", uid);
                        publicData.put("name", data.get("name"));

                        Object experience = data.get("experience");
                        Object city = data.get("city");
                        Object photoUrl = data.containsKey("photoUrl")
                                ? data.get("photoUrl") : snapshot.get("photoUrl");

                        if (experience != null) publicData.put("experience", experience);
                        if (city != null) publicData.put("city", city);
                        if (photoUrl != null) publicData.put("photoUrl", photoUrl);

                        publicData.put("updatedAt",
                                com.google.firebase.firestore.FieldValue.serverTimestamp());

                        firestore.collection("publicPanditProfiles").document(uid)
                                .set(publicData,
                                        com.google.firebase.firestore.SetOptions.merge())
                                .addOnSuccessListener(publicResult -> {
                                    Toast.makeText(this,
                                            tr("प्रोफाइल सेव हो गई।",
                                               "Profile saved successfully."),
                                            Toast.LENGTH_LONG).show();
                                    onComplete.run();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(this,
                                            tr("निजी प्रोफ़ाइल सेव हुई, लेकिन सार्वजनिक प्रोफ़ाइल अपडेट नहीं हुई: ",
                                               "Private profile saved, but public profile update failed: ")
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                    onComplete.run();
                                });
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this,
                                tr("सेव नहीं हुई: ", "Could not save: ") + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                        onComplete.run();
                    });
        }).addOnFailureListener(e -> {
            Toast.makeText(this,
                    tr("प्रोफाइल नहीं खुली: ", "Could not load profile: ") + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            onComplete.run();
        });
    }

    private void uploadProfilePhoto(String collection, String uid,
                                    Map<String, Object> data, Runnable onComplete) {
        if (selectedProfileImage == null) {
            saveProfileRecord(collection, uid, data, onComplete);
            return;
        }

        if (firebaseStorage == null) {
            Toast.makeText(this, tr("Firebase Storage उपलब्ध नहीं है।", "Firebase Storage is not available."),
                    Toast.LENGTH_LONG).show();
            onComplete.run();
            return;
        }

        String roleFolder = collection.equals("panditProfiles")
                ? "panditProfiles" : "customerProfiles";

        com.google.firebase.storage.StorageReference photoRef =
                firebaseStorage.getReference()
                        .child(roleFolder + "/" + uid + "/profile.jpg");

        photoRef.putFile(selectedProfileImage)
                .addOnSuccessListener(task ->
                        photoRef.getDownloadUrl()
                                .addOnSuccessListener(url -> {
                                    data.put("photoUrl", url.toString());
                                    selectedProfileImage = null;
                                    saveProfileRecord(collection, uid, data, onComplete);
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(this, tr("फोटो लिंक नहीं मिला: ", "Photo link not found: ")
                                            + e.getMessage(), Toast.LENGTH_LONG).show();
                                    onComplete.run();
                                }))
                .addOnFailureListener(e -> {
                    Toast.makeText(this, tr("फोटो अपलोड नहीं हुई: ", "Photo upload failed: ")
                            + e.getMessage(), Toast.LENGTH_LONG).show();
                    onComplete.run();
                });
    }

    private void loadSavedProfilePhoto(String photoUrl) {
        if (firebaseStorage == null || profilePhotoPreview == null) return;

        firebaseStorage.getReferenceFromUrl(photoUrl)
                .getBytes(5 * 1024 * 1024)
                .addOnSuccessListener(bytes -> {
                    if (profilePhotoPreview != null) {
                        android.graphics.Bitmap bitmap =
                                android.graphics.BitmapFactory.decodeByteArray(
                                        bytes, 0, bytes.length);
                        if (bitmap != null) {
                            profilePhotoPreview.setImageBitmap(bitmap);
                            profilePhotoPreview.setPadding(0, 0, 0, 0);
                        }
                    }
                })
                .addOnFailureListener(e ->
                        android.util.Log.e("ProfilePhoto",
                                "Saved profile photo load failed", e));
    }

    private void chooseProfilePhoto(String role) {
        profilePhotoRole = role;
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, tr("प्रोफाइल फोटो चुनें", "Choose Profile Photo")), 501);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 501 && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            selectedProfileImage = data.getData();
            if (profilePhotoPreview != null) {
                profilePhotoPreview.setImageURI(selectedProfileImage);
            }
            Toast.makeText(this, tr("फोटो चुन ली गई है। सेव करने पर अपलोड होगी।", "Photo selected. It will upload when you save."),
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        headerHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        home();
    }
}
