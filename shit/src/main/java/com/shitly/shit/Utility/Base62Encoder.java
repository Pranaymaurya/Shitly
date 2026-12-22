package com.shitly.shit.Utility;

public class Base62Encoder {

    private static final String BASE62 =
        "QWERTYUIOPASDFGHJKLZXCVBNMqwertyuiopasdfghjklzxcvbnm1234567890";

    public static String encode(Long number) {
        if (number == 0) return "Q";

        StringBuilder result = new StringBuilder();

        while (number > 0) {
            int remainder = (int) (number % 62);
            result.append(BASE62.charAt(remainder));
            number /= 62;
        }

        return result.reverse().toString();
    }
}
