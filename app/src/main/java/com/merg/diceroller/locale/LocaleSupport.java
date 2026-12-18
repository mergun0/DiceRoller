package com.merg.diceroller.locale;

import java.util.Locale;

public final class LocaleSupport {
    private static final String[] LANGUAGE_TAGS = { "", "tr", "en", "de", "fr", "es", "it", "pt", "ar" };

    private LocaleSupport() {}

    public static String tagAt(int index) {
        return index >= 0 && index < LANGUAGE_TAGS.length ? LANGUAGE_TAGS[index] : "";
    }

    public static int selectionIndex(String languageTag) {
        if (languageTag == null || languageTag.isEmpty()) return 0;
        String language = Locale.forLanguageTag(languageTag).getLanguage();
        for (int i = 1; i < LANGUAGE_TAGS.length; i++) {
            if (LANGUAGE_TAGS[i].equals(language)) return i;
        }
        return 2;
    }

    public static String supportedOrEnglish(String languageTag) {
        int index = selectionIndex(languageTag);
        return index == 0 ? "en" : LANGUAGE_TAGS[index];
    }

    public static boolean isSupported(String languageTag) {
        if (languageTag == null || languageTag.isEmpty()) return false;
        String language = Locale.forLanguageTag(languageTag).getLanguage();
        for (int i = 1; i < LANGUAGE_TAGS.length; i++) {
            if (LANGUAGE_TAGS[i].equals(language)) return true;
        }
        return false;
    }
}
