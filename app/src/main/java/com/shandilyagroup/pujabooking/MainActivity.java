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
