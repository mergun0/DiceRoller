package com.merg.diceroller;

import android.content.res.Resources;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import com.merg.diceroller.locale.LocaleRefreshPolicy;
import java.util.Locale;

public abstract class LocalizedActivity extends AppCompatActivity {
    private boolean localeRefreshPending;

    @Override protected void onResume() {
        super.onResume();
        refreshLocaleIfNeeded();
    }

    protected final void refreshLocaleIfNeeded() {
        if (localeRefreshPending || isFinishing() || isDestroyed()) return;
        LocaleListCompat requested = AppCompatDelegate.getApplicationLocales();
        String requestedTag = requested.isEmpty() || requested.get(0) == null
                ? ""
                : requested.get(0).toLanguageTag();
        Locale active = getResources().getConfiguration().getLocales().get(0);
        Locale system = Resources.getSystem().getConfiguration().getLocales().get(0);
        if (LocaleRefreshPolicy.needsRefresh(
                requestedTag, active.toLanguageTag(), system.toLanguageTag())) {
            localeRefreshPending = true;
            recreate();
        }
    }
}
