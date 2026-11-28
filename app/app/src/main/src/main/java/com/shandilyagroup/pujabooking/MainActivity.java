
package com.shandilyagroup.pujabooking;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Typeface;

public class MainActivity extends Activity {

    LinearLayout layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(7,27,73));
        getWindow().setNavigationBarColor(Color.BLACK);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24,35,24,24);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("॥ श्री गणेशाय नमः ॥\n\nSHANDILYA GROUP");
        title.setTextSize(27);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(7,27,73));
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("पूजा बुकिंग एवं पंडित सेवा");
        subtitle.setTextSize(18);
        subtitle.setGravity(Gravity.CENTER);
        layout.addView(subtitle);

        addButton("ग्राहक लॉगिन", "ग्राहक");
        addButton("पंडित जी लॉगिन", "पंडित");
        addButton("Admin लॉगिन", "Admin");

        setContentView(layout);
    }

    void addButton(String text, String role) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(7,27,73)
            )
        );

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                -1, -2
            );
        params.setMargins(0,25,0,0);

        layout.addView(button, params);

        button.setOnClickListener(v -> {
            Toast.makeText(
                this,
                role + " लॉगिन चुना गया",
                Toast.LENGTH_SHORT
            ).show();
        });
    }
}
