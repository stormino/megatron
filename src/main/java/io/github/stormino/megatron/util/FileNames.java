package io.github.stormino.megatron.util;

import java.util.Locale;
import java.util.Set;

/**
 * Turns names coming from Mega (attacker-controlled) into names that are safe on every
 * filesystem, Windows included: no path separators or traversal, no reserved characters,
 * no device names, bounded length with the extension preserved.
 */
public final class FileNames {

    public static final int MAX_FILE_NAME_LENGTH = 200;
    public static final int MAX_FOLDER_NAME_LENGTH = 120;

    private static final Set<String> RESERVED = Set.of(
            "CON", "PRN", "AUX", "NUL",
            "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9",
            "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9");

    private FileNames() {
    }

    public static String sanitizeFileName(String name, String fallback) {
        return sanitize(name, fallback, MAX_FILE_NAME_LENGTH, true);
    }

    public static String sanitizeFolderName(String name, String fallback) {
        return sanitize(name, fallback, MAX_FOLDER_NAME_LENGTH, false);
    }

    private static String sanitize(String name, String fallback, int max, boolean keepExtension) {
        // Fit first: cutting can expose a device name ("PRN   ...x" becomes "PRN"), so the guard runs
        // on the cut name. Its "_" prefix can push the name over the limit, so fit again; the
        // prefixed stem can no longer be a device name.
        String fitted = fit(clean(name), max, keepExtension);
        String guarded = guardReserved(fitted);
        if (guarded.length() > max) {
            guarded = fit(guarded, max, keepExtension);
        }
        return guarded.isEmpty() ? fallback : guarded;
    }

    /** Cuts to {@code max} chars, keeping a short extension, without trailing dots or spaces. */
    private static String fit(String name, int max, boolean keepExtension) {
        if (name.length() <= max) {
            return name;
        }
        int dot = name.lastIndexOf('.');
        String ext = keepExtension && dot > 0 && name.length() - dot <= 16 ? name.substring(dot) : "";
        String stem = trimTrailing(truncate(name, max - ext.length()).strip());
        return stem.isEmpty() ? "" : stem + ext;
    }

    /** Cuts to at most {@code max} chars without splitting a surrogate pair. */
    private static String truncate(String s, int max) {
        int end = Math.min(max, s.length());
        if (end > 0 && end < s.length() && Character.isHighSurrogate(s.charAt(end - 1))) {
            end--;
        }
        return s.substring(0, end);
    }

    private static String clean(String name) {
        if (name == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(name.length());
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c < 32 || c == 127 || "<>:\"/\\|?*".indexOf(c) >= 0) {
                sb.append('_');
            } else {
                sb.append(c);
            }
        }
        String out = trimTrailing(sb.toString().strip());
        if (out.equals(".") || out.equals("..") || out.chars().allMatch(ch -> ch == '.')) {
            return "";
        }
        return out;
    }

    private static String trimTrailing(String s) {
        int end = s.length();
        while (end > 0 && (s.charAt(end - 1) == '.' || s.charAt(end - 1) == ' ')) {
            end--;
        }
        return s.substring(0, end);
    }

    private static String guardReserved(String name) {
        if (name.isEmpty()) {
            return name;
        }
        int dot = name.indexOf('.');
        String stem = (dot >= 0 ? name.substring(0, dot) : name).toUpperCase(Locale.ROOT);
        return RESERVED.contains(stem) ? "_" + name : name;
    }
}
