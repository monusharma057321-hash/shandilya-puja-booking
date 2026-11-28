
package com.shandilyagroup.pujabooking;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.view.ViewGroup;
import android.graphics.Typeface;

public class MainActivity extends Activity {

    LinearLayout layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(7, 27, 73));
        getWindow().setNavigationBarColor(Color.BLACK);

        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 35, 30, 30);
        layout.setBackgroundColor(Color.WHITE);

        scroll.addView(layout);
        setContentView(scroll);

        TextView heading = new TextView(this);
        heading.setText("॥ श्री गणेशाय नमः ॥\nShandilya Group");
        heading.setTextSize(27);
        heading.setTextColor(Color.rgb(7, 27, 73));
        heading.setTypeface(null, Typeface.BOLD);
        heading.setGravity(Gravity.CENTER);
        layout.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("\nपूजा बुकिंग सेवा\n");
        subtitle.setTextSize(20);
        subtitle.setTextColor(Color.rgb(180, 130, 35));
        subtitle.setGravity(Gravity.CENTER);
        layout.addView(subtitle);

        addButton("गृह प्रवेश पूजा");
        addButton("सत्यनारायण कथा");
        addButton("विवाह पूजा");
        addButton("सुंदरकांड पाठ");
        addButton("जन्मदिन पूजा");
        addButton("अन्य पूजा");

        TextView info = new TextView(this);
        info.setText("\nअपनी पूजा बुक करने के लिए नीचे जानकारी भरें।");
        info.setTextSize(16);
        info.setTextColor(Color.DKGRAY);
        layout.addView(info);

        EditText name = addInput("अपना नाम");
        EditText phone = addInput("मोबाइल नंबर");
        EditText address = addInput("पूजा का पूरा पता");

        Button book = new Button(this);
        book.setText("पूजा बुक करें");
        layout.addView(book);

        book.setOnClickListener(v -> {
            if (name.getText().toString().trim().isEmpty()
                    || phone.getText().toString().trim().isEmpty()
                    || address.getText().toString().trim().isEmpty()) {
                Toast.makeText(this, "कृपया सभी जानकारी भरें", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "बुकिंग फॉर्म तैयार है। सर्वर जोड़ना बाकी है।", Toast.LENGTH_LONG).show();
            }
        });
    }

    void addButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        layout.addView(button);
    }

    EditText addInput(String hint) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setTextSize(16);
        layout.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return input;
    }
}
