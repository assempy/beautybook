package app.util;

public final class PhoneUtil {

    private PhoneUtil() {
    }

    // "+7 701 234 56 78", "87012345678", "7012345678" -> "+77012345678"; null if the number is not valid
    public static String normalize(String raw) {
        if (raw == null) {
            return null;
        }
        String digits = raw.replaceAll("[^0-9]", "");
        if (digits.length() == 11 && (digits.startsWith("7") || digits.startsWith("8"))) {
            digits = digits.substring(1);
        }
        if (digits.length() != 10) {
            return null;
        }
        return "+7" + digits;
    }
}
