package com.iykyk.jeevansignal;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final String PREFS = "jeevansignal.settings.v1";
    private static final String PREF_LANGUAGE = "language";

    private static final int INK = Color.rgb(24, 49, 58);
    private static final int MUTED = Color.rgb(104, 124, 130);
    private static final int PAPER = Color.rgb(244, 247, 246);
    private static final int TEAL = Color.rgb(29, 119, 117);
    private static final int TEAL_DARK = Color.rgb(20, 91, 91);
    private static final int LINE = Color.rgb(224, 233, 230);
    private static final int WHITE = Color.WHITE;

    private enum Screen { HOME, REPORT, REPORTS, NEARBY }

    private Screen screen = Screen.HOME;
    private LocalReportStore reportStore;
    private LinearLayout page;
    private LinearLayout navigation;
    private Spinner languageSpinner;
    private boolean settingLanguageSelection;

    @Override protected void attachBaseContext(Context base) {
        String language = base.getSharedPreferences(PREFS, MODE_PRIVATE)
                .getString(PREF_LANGUAGE, "en");
        Locale locale = Locale.forLanguageTag(language);
        Locale.setDefault(locale);
        Configuration configuration = new Configuration(base.getResources().getConfiguration());
        configuration.setLocale(locale);
        super.attachBaseContext(base.createConfigurationContext(configuration));
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(PAPER);
        getWindow().setNavigationBarColor(WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        reportStore = new LocalReportStore(this);
        buildShell();
        renderScreen();
    }

    @Override protected void onDestroy() {
        if (reportStore != null) reportStore.close();
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        if (screen != Screen.HOME) {
            screen = Screen.HOME;
            renderScreen();
        } else {
            super.onBackPressed();
        }
    }

    private void buildShell() {
        LinearLayout shell = vertical();
        shell.setBackgroundColor(PAPER);

        LinearLayout header = horizontal();
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(20), dp(14), dp(16), dp(12));
        header.setBackgroundColor(WHITE);

        LinearLayout brand = vertical();
        TextView name = text(getString(R.string.app_name), 19, INK, true);
        TextView tagline = text(getString(R.string.tagline), 11, MUTED, false);
        brand.addView(name);
        brand.addView(tagline);
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));

        languageSpinner = new Spinner(this);
        ArrayAdapter<CharSequence> languageAdapter = ArrayAdapter.createFromResource(
                this, R.array.languages, android.R.layout.simple_spinner_item);
        languageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        languageSpinner.setAdapter(languageAdapter);
        String language = getSharedPreferences(PREFS, MODE_PRIVATE)
                .getString(PREF_LANGUAGE, "en");
        languageSpinner.setSelection(languageIndex(language), false);
        settingLanguageSelection = true;
        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (settingLanguageSelection) {
                    settingLanguageSelection = false;
                    return;
                }
                String selected = position == 1 ? "hi" : position == 2 ? "te" : "en";
                String current = getSharedPreferences(PREFS, MODE_PRIVATE)
                        .getString(PREF_LANGUAGE, "en");
                if (!selected.equals(current)) {
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                            .putString(PREF_LANGUAGE, selected).apply();
                    recreate();
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        header.addView(languageSpinner, new LinearLayout.LayoutParams(dp(108), dp(46)));
        shell.addView(header);

        ScrollView scroller = new ScrollView(this);
        scroller.setFillViewport(true);
        page = vertical();
        page.setPadding(dp(20), dp(22), dp(20), dp(24));
        scroller.addView(page);
        shell.addView(scroller, new LinearLayout.LayoutParams(-1, 0, 1));

        navigation = horizontal();
        navigation.setGravity(Gravity.CENTER);
        navigation.setPadding(dp(8), dp(7), dp(8), dp(8));
        navigation.setBackgroundColor(WHITE);
        shell.addView(navigation);
        setContentView(shell);
    }

    private int languageIndex(String language) {
        if ("hi".equals(language)) return 1;
        if ("te".equals(language)) return 2;
        return 0;
    }

    private void renderScreen() {
        page.removeAllViews();
        switch (screen) {
            case REPORT: renderReportForm(); break;
            case REPORTS: renderReports(); break;
            case NEARBY: renderNearby(); break;
            default: renderHome(); break;
        }
        renderNavigation();
    }

    private void renderHome() {
        addEyebrow(page, getString(R.string.home_eyebrow));
        addText(page, getString(R.string.home_title), 29, INK, true, 0, 0, 0, 10);
        addText(page, getString(R.string.home_body), 15, MUTED, false, 0, 0, 0, 18);
        Button create = primaryButton(getString(R.string.home_cta));
        create.setOnClickListener(view -> {
            screen = Screen.REPORT;
            renderScreen();
        });
        page.addView(create, matchWrap());

        addSpace(page, 18);
        LinearLayout localCard = card();
        addText(localCard, getString(R.string.home_local_title), 16, INK, true, 0, 0, 0, 7);
        addText(localCard, getString(R.string.home_local_body), 13, MUTED, false, 0, 0, 0, 0);
        page.addView(localCard, matchWrap());

        addSpace(page, 12);
        LinearLayout emergencyCard = card();
        addText(emergencyCard, getString(R.string.home_emergency_title), 15, INK, true, 0, 0, 0, 6);
        addText(emergencyCard, getString(R.string.home_emergency_body), 13, MUTED, false, 0, 0, 0, 0);
        page.addView(emergencyCard, matchWrap());
    }

    private void renderReportForm() {
        addEyebrow(page, getString(R.string.report_title));
        addText(page, getString(R.string.report_intro), 14, MUTED, false, 0, 0, 0, 14);

        String[] typeLabels = getResources().getStringArray(R.array.type_labels);
        String[] typeKeys = getResources().getStringArray(R.array.type_keys);
        Spinner typeSpinner = new Spinner(this);
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, typeLabels);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(typeAdapter);
        addLabeledView(page, getString(R.string.field_type), typeSpinner);

        EditText description = editText(getString(R.string.hint_description),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        description.setMinLines(3);
        description.setGravity(Gravity.TOP | Gravity.START);
        addLabeledView(page, getString(R.string.field_description), description);

        EditText people = editText(getString(R.string.hint_people), InputType.TYPE_CLASS_NUMBER);
        addLabeledView(page, getString(R.string.field_people), people);

        EditText injuries = editText(getString(R.string.hint_injuries),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        addLabeledView(page, getString(R.string.field_injuries), injuries);

        EditText location = editText(getString(R.string.hint_location),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        addLabeledView(page, getString(R.string.field_location), location);

        Button review = primaryButton(getString(R.string.review_button));
        review.setOnClickListener(view -> reviewReport(typeSpinner, typeKeys, description, people, injuries, location));
        page.addView(review, matchWrap());
        addSpace(page, 10);
        addText(page, getString(R.string.home_local_body), 12, MUTED, false, 0, 0, 0, 0);
    }

    private void reviewReport(Spinner typeSpinner, String[] typeKeys, EditText description,
                              EditText people, EditText injuries, EditText location) {
        String summary = description.getText().toString().trim();
        if (summary.isEmpty()) {
            description.setError(getString(R.string.description_required));
            description.requestFocus();
            return;
        }

        int peopleCount;
        try {
            peopleCount = Integer.parseInt(people.getText().toString().trim());
            if (peopleCount < 1) throw new NumberFormatException();
        } catch (NumberFormatException error) {
            people.setError(getString(R.string.people_required));
            people.requestFocus();
            return;
        }

        String injuryText = injuries.getText().toString().trim();
        String locationText = location.getText().toString().trim();
        String unknown = getString(R.string.review_unknown);
        String typeKey = typeKeys[typeSpinner.getSelectedItemPosition()];
        String typeLabel = typeLabelFor(typeKey);
        String message = getString(R.string.field_type) + ": " + typeLabel
                + "\n\n" + getString(R.string.field_description) + ": " + summary
                + "\n\n" + getString(R.string.field_people) + ": " + peopleCount
                + "\n\n" + getString(R.string.field_injuries) + ": " + (injuryText.isEmpty() ? unknown : injuryText)
                + "\n\n" + getString(R.string.field_location) + ": " + (locationText.isEmpty() ? unknown : locationText)
                + "\n\n" + getString(R.string.review_local_note);

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.review_title))
                .setMessage(message)
                .setNegativeButton(getString(R.string.cancel), (dialog, which) -> dialog.dismiss())
                .setPositiveButton(getString(R.string.confirm_save), (dialog, which) -> {
                    EmergencyReport report = new EmergencyReport(
                            getSharedPreferences(PREFS, MODE_PRIVATE).getString(PREF_LANGUAGE, "en"),
                            typeKey,
                            summary,
                            peopleCount,
                            injuryText,
                            locationText);
                    saveReport(report);
                })
                .show();
    }

    private void saveReport(EmergencyReport report) {
        try {
            reportStore.save(report);
            Toast.makeText(this, getString(R.string.saved_title), Toast.LENGTH_SHORT).show();
            screen = Screen.REPORTS;
            renderScreen();
        } catch (Exception error) {
            Toast.makeText(this, getString(R.string.save_error), Toast.LENGTH_LONG).show();
        }
    }

    private void renderReports() {
        addEyebrow(page, getString(R.string.local_only_note));
        addText(page, getString(R.string.reports_title), 25, INK, true, 0, 0, 0, 14);
        List<EmergencyReport> reports;
        try {
            reports = reportStore.getAll();
        } catch (IllegalStateException error) {
            addErrorCard(page, getString(R.string.read_error));
            return;
        }

        if (reports.isEmpty()) {
            LinearLayout empty = card();
            addText(empty, getString(R.string.reports_empty_title), 17, INK, true, 0, 0, 0, 8);
            addText(empty, getString(R.string.reports_empty_body), 13, MUTED, false, 0, 0, 0, 0);
            page.addView(empty, matchWrap());
            return;
        }

        for (EmergencyReport report : reports) {
            LinearLayout entry = card();
            LinearLayout heading = horizontal();
            TextView type = text(typeLabelFor(report.emergencyType), 15, INK, true);
            heading.addView(type, new LinearLayout.LayoutParams(0, -2, 1));
            TextView status = text(getString(R.string.status_saved_offline), 11, TEAL_DARK, true);
            heading.addView(status);
            entry.addView(heading);
            addSpace(entry, 8);
            addText(entry, report.shortId() + " · " + DateFormat.getDateTimeInstance(
                    DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault()).format(new Date(report.createdAt)),
                    11, MUTED, false, 0, 0, 0, 6);
            addText(entry, report.description, 14, INK, false, 0, 0, 0, 8);
            addText(entry, getString(R.string.field_people) + ": " + report.people,
                    12, MUTED, false, 0, 0, 0, 4);
            addText(entry, getString(R.string.field_injuries) + ": "
                            + (report.injuries.isEmpty() ? getString(R.string.review_unknown) : report.injuries),
                    12, MUTED, false, 0, 0, 0, 4);
            addText(entry, getString(R.string.field_location) + ": "
                            + (report.location.isEmpty() ? getString(R.string.review_unknown) : report.location),
                    12, MUTED, false, 0, 0, 0, 0);
            LinearLayout.LayoutParams params = matchWrap();
            params.bottomMargin = dp(10);
            page.addView(entry, params);
        }
    }

    private void renderNearby() {
        addEyebrow(page, getString(R.string.nearby_title));
        addText(page, getString(R.string.nearby_not_ready_title), 24, INK, true, 0, 0, 0, 12);
        LinearLayout card = card();
        addText(card, getString(R.string.nearby_not_ready_body), 14, MUTED, false, 0, 0, 0, 14);
        addText(card, getString(R.string.nearby_next_step), 13, TEAL_DARK, true, 0, 0, 0, 0);
        page.addView(card, matchWrap());
    }

    private void renderNavigation() {
        navigation.removeAllViews();
        addNavigationButton(R.string.nav_home, Screen.HOME);
        addNavigationButton(R.string.nav_new_report, Screen.REPORT);
        addNavigationButton(R.string.nav_reports, Screen.REPORTS);
        addNavigationButton(R.string.nav_nearby, Screen.NEARBY);
    }

    private void addNavigationButton(int labelId, Screen destination) {
        Button button = new Button(this);
        button.setText(getString(labelId));
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        button.setAllCaps(false);
        button.setTextColor(screen == destination ? TEAL_DARK : MUTED);
        button.setBackgroundColor(WHITE);
        button.setMinHeight(dp(46));
        button.setPadding(dp(4), 0, dp(4), 0);
        button.setOnClickListener(view -> {
            screen = destination;
            renderScreen();
        });
        navigation.addView(button, new LinearLayout.LayoutParams(0, dp(46), 1));
    }

    private void addLabeledView(LinearLayout parent, String label, View field) {
        addText(parent, label, 13, INK, true, 0, 12, 0, 5);
        parent.addView(field, matchWrap());
    }

    private EditText editText(String hint, int inputType) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        input.setTextColor(INK);
        input.setHintTextColor(MUTED);
        input.setInputType(inputType);
        input.setPadding(dp(12), dp(11), dp(12), dp(11));
        input.setBackground(background(WHITE, LINE, 9));
        return input;
    }

    private Button primaryButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setTextColor(WHITE);
        button.setPadding(dp(14), dp(9), dp(14), dp(9));
        button.setBackground(background(TEAL, TEAL, 12));
        button.setMinHeight(dp(54));
        return button;
    }

    private LinearLayout card() {
        LinearLayout card = vertical();
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(background(WHITE, LINE, 12));
        card.setElevation(dp(1));
        return card;
    }

    private void addErrorCard(LinearLayout parent, String message) {
        LinearLayout error = card();
        error.setBackground(background(Color.rgb(255, 247, 237), Color.rgb(244, 222, 192), 12));
        addText(error, message, 14, INK, false, 0, 0, 0, 0);
        parent.addView(error, matchWrap());
    }

    private void addEyebrow(LinearLayout parent, String label) {
        addText(parent, label.toUpperCase(getResources().getConfiguration().getLocales().get(0)),
                10, TEAL, true, 0, 0, 0, 8);
    }

    private TextView addText(LinearLayout parent, String value, int size, int color,
                             boolean bold, int left, int top, int right, int bottom) {
        TextView view = text(value, size, color, bold);
        LinearLayout.LayoutParams params = matchWrap();
        params.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        parent.addView(view, params);
        return view;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setLineSpacing(dp(2), 1f);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private LinearLayout vertical() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout horizontal() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        return layout;
    }

    private void addSpace(LinearLayout parent, int height) {
        View space = new View(this);
        parent.addView(space, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private GradientDrawable background(int color, int stroke, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        if (stroke != color) drawable.setStroke(dp(1), stroke);
        return drawable;
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    private String typeLabelFor(String key) {
        String[] keys = getResources().getStringArray(R.array.type_keys);
        String[] labels = getResources().getStringArray(R.array.type_labels);
        for (int i = 0; i < Math.min(keys.length, labels.length); i++) {
            if (keys[i].equals(key)) return labels[i];
        }
        return key;
    }
}
