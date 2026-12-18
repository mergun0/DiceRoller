package com.merg.diceroller;

import com.merg.diceroller.locale.LocaleSupport;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LocaleSupportTest {
    @Test public void supportedDeviceLanguageIsPreserved() {
        assertEquals("de", LocaleSupport.supportedOrEnglish("de-DE"));
        assertEquals("pt", LocaleSupport.supportedOrEnglish("pt-BR"));
        assertEquals("ar", LocaleSupport.supportedOrEnglish("ar-SA"));
    }

    @Test public void unsupportedDeviceLanguageFallsBackToEnglish() {
        assertEquals("en", LocaleSupport.supportedOrEnglish("ja-JP"));
        assertEquals("en", LocaleSupport.supportedOrEnglish(""));
    }

    @Test public void emptyApplicationLocaleMeansSystemDefault() {
        assertEquals(0, LocaleSupport.selectionIndex(""));
        assertEquals("", LocaleSupport.tagAt(0));
    }

    @Test public void supportedLanguageDetectionRejectsFallbackOnlyLanguages() {
        assertTrue(LocaleSupport.isSupported("fr-CA"));
        assertFalse(LocaleSupport.isSupported("ja-JP"));
        assertFalse(LocaleSupport.isSupported(""));
    }
}
