package com.merg.diceroller;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckedTextView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.merg.diceroller.locale.LocaleSupport;
import com.merg.diceroller.repository.DiceRepository;

public final class SettingsActivity extends LocalizedActivity {
    private DiceRepository repository;
    private TextView languageValue;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);
        repository = new DiceRepository(this);
        setupInsets();
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        languageValue = findViewById(R.id.languageValue);
        findViewById(R.id.languageRow).setOnClickListener(v -> showLanguageDialog());
        setupSwitches();
        findViewById(R.id.clearHistoryButton).setOnClickListener(v -> confirmClearHistory());
        updateLanguageValue();
    }

    private void setupInsets() {
        View root = findViewById(R.id.settingsRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, bars.top, 0, bars.bottom);
            return insets;
        });
    }

    private void setupSwitches() {
        MaterialSwitch soundSwitch = findViewById(R.id.soundSwitch);
        MaterialSwitch vibrationSwitch = findViewById(R.id.vibrationSwitch);
        soundSwitch.setChecked(repository.soundEnabled());
        vibrationSwitch.setChecked(repository.vibrationEnabled());
        soundSwitch.setOnCheckedChangeListener((button, checked) -> repository.setSoundEnabled(checked));
        vibrationSwitch.setOnCheckedChangeListener((button, checked) -> repository.setVibrationEnabled(checked));
    }

    private void showLanguageDialog() {
        CharSequence[] names = languageNames();
        int selected = selectedLanguageIndex();
        ArrayAdapter<CharSequence> adapter = new ArrayAdapter<CharSequence>(
                this, android.R.layout.select_dialog_singlechoice, names) {
            @Override public View getView(int position, View convertView, ViewGroup parent) {
                CheckedTextView row = (CheckedTextView) super.getView(position, convertView, parent);
                boolean checked = position == selected;
                row.setChecked(checked);
                row.setMinHeight(dp(56));
                row.setTextColor(ContextCompat.getColor(SettingsActivity.this, R.color.dialog_text_primary));
                row.setTypeface(Typeface.DEFAULT, checked ? Typeface.BOLD : Typeface.NORMAL);
                row.setBackgroundResource(R.drawable.language_dialog_item_background);
                row.setCheckMarkTintList(new ColorStateList(
                        new int[][] { new int[] { android.R.attr.state_checked }, new int[] {} },
                        new int[] {
                                ContextCompat.getColor(SettingsActivity.this, R.color.dialog_action),
                                ContextCompat.getColor(SettingsActivity.this, R.color.dialog_radio_unselected)
                        }));
                return row;
            }
        };
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.language)
                .setSingleChoiceItems(adapter, selected, (choiceDialog, which) -> {
                    String tag = LocaleSupport.tagAt(which);
                    LocaleListCompat locales = tag.isEmpty()
                            ? LocaleListCompat.getEmptyLocaleList()
                            : LocaleListCompat.forLanguageTags(tag);
                    AppCompatDelegate.setApplicationLocales(locales);
                    choiceDialog.dismiss();
                    getWindow().getDecorView().post(this::refreshLocaleIfNeeded);
                })
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.setOnShowListener(ignored -> {
            dialog.getListView().setDividerHeight(0);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(ContextCompat.getColor(this, R.color.dialog_action));
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTypeface(Typeface.DEFAULT_BOLD);
        });
        dialog.show();
    }

    private void updateLanguageValue() {
        languageValue.setText(languageNames()[selectedLanguageIndex()]);
    }

    private int selectedLanguageIndex() {
        LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();
        String tag = locales.isEmpty() || locales.get(0) == null ? "" : locales.get(0).toLanguageTag();
        return LocaleSupport.selectionIndex(tag);
    }

    private CharSequence[] languageNames() {
        return new CharSequence[] {
                getString(R.string.language_system),
                getString(R.string.language_turkish),
                getString(R.string.language_english),
                getString(R.string.language_german),
                getString(R.string.language_french),
                getString(R.string.language_spanish),
                getString(R.string.language_italian),
                getString(R.string.language_portuguese),
                getString(R.string.language_arabic)
        };
    }

    private void confirmClearHistory() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.clear_history)
                .setMessage(R.string.clear_history_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.clear, (dialog, which) -> repository.clearHistory())
                .show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
