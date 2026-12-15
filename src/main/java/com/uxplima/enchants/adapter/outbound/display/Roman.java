package com.uxplima.enchants.adapter.outbound.display;

public final class Roman {

    private static final int[] VALUES = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};

    private static final String[] LETTERS = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};

    private static final int READABLE = 40;

    private Roman() {}

    public static String of(int level) {
        if (level < 1 || level > READABLE) {
            return String.valueOf(level);
        }
        StringBuilder written = new StringBuilder();
        int left = level;
        for (int at = 0; at < VALUES.length; at++) {
            while (left >= VALUES[at]) {
                written.append(LETTERS[at]);
                left -= VALUES[at];
            }
        }
        return written.toString();
    }
}
