package com.merg.diceroller.locale;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class LocaleRefreshPolicyTest {
    @Test public void explicitLocaleRefreshesOnlyWhenLanguageDiffers() {
        assertFalse(LocaleRefreshPolicy.needsRefresh("tr", "tr-TR", "en-US"));
        assertTrue(LocaleRefreshPolicy.needsRefresh("de", "en-US", "en-US"));
    }

    @Test public void systemDefaultTracksSystemLanguage() {
        assertFalse(LocaleRefreshPolicy.needsRefresh("", "ar-EG", "ar-EG"));
        assertTrue(LocaleRefreshPolicy.needsRefresh("", "en-US", "fr-FR"));
        assertFalse(LocaleRefreshPolicy.needsRefresh("", "en-US", "ja-JP"));
    }
}
