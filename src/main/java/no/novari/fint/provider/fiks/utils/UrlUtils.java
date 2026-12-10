package no.novari.fint.provider.fiks.utils;

import org.apache.commons.lang3.StringUtils;

public class UrlUtils {

    private UrlUtils() {
    }

    public static String getFileIdFromUri(String uri) {
        return StringUtils.substringAfterLast(uri, "/");
    }
}
