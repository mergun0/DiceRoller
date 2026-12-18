package com.merg.diceroller.locale;

import java.util.Locale;

public final class LocaleRefreshPolicy {
    private LocaleRefreshPolicy() {}

    public static boolean needsRefresh(String requestedTag, String activeTag, String systemTag) {
        if (requestedTag.isEmpty() && !LocaleSupport.isSupported(systemTag)) return false;
        String expectedLanguage = language(requestedTag.isEmpty() ? systemTag : requestedTag);
        return !expectedLanguage.equals(language(activeTag));
    }

    private static String language(String tag) {
        return tag == null || tag.isEmpty() ? "" : Locale.forLanguageTag(tag).getLanguage();
    }
}
