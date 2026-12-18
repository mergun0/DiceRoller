package com.merg.diceroller;

import com.merg.diceroller.locale.LocaleSupport;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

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
}
