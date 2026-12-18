package com.merg.diceroller;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.merg.diceroller.locale.LocaleSupport;
import com.merg.diceroller.repository.DiceRepository;

public final class SettingsActivity extends AppCompatActivity {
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
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.language)
                .setSingleChoiceItems(names, selected, (dialog, which) -> {
                    String tag = LocaleSupport.tagAt(which);
                    LocaleListCompat locales = tag.isEmpty()
                            ? LocaleListCompat.getEmptyLocaleList()
                            : LocaleListCompat.forLanguageTags(tag);
                    AppCompatDelegate.setApplicationLocales(locales);
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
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
}
