package com.amsyarlky.wattwise;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/** The tariff from the assignment brief. Prices here are for the exercise, not real utility rates. */
public final class BillCalculator {
    private BillCalculator() {}
    public static final String[] MONTHS = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};
    public static void validate(int month, int units, int rebate) {
        if (month < 1 || month > 12) throw new IllegalArgumentException("Choose a month.");
        if (units < 1 || units > 1000) throw new IllegalArgumentException("Enter a whole number from 1 to 1000 kWh.");
        if (rebate < 0 || rebate > 5) throw new IllegalArgumentException("Rebate must be from 0% to 5%.");
    }
    public static int parseUnits(String input) {
        String trimmed = input.trim();
        if (!trimmed.matches("[0-9]{1,4}"))
            throw new IllegalArgumentException("Enter a whole number from 1 to 1000 kWh.");
        int units = Integer.parseInt(trimmed);
        validate(1, units, 0);
        return units;
    }
    public static int totalMills(int units) {
        validate(1, units, 0);
        return Math.min(units, 200) * 218
                + Math.min(Math.max(units - 200, 0), 100) * 334
                + Math.min(Math.max(units - 300, 0), 300) * 516
                + Math.max(units - 600, 0) * 546;
    }
    public static BigDecimal total(int units) { return BigDecimal.valueOf(totalMills(units), 3); }
    public static BigDecimal finalExact(int units, int rebate) {
        validate(1, units, rebate);
        return total(units).multiply(BigDecimal.valueOf(100 - rebate, 2));
    }
    public static long finalCents(int units, int rebate) {
        return finalExact(units, rebate).movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }
    public static String money(BigDecimal amount) {
        return "RM " + amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
    public static String moneyCents(long cents) { return money(BigDecimal.valueOf(cents, 2)); }
    public static String breakdown(int units) {
        validate(1, units, 0);
        int[] blocks = { Math.min(units,200), Math.min(Math.max(units-200,0),100),
                Math.min(Math.max(units-300,0),300), Math.max(units-600,0) };
        int[] rates = {218,334,516,546};
        String[] labels = {"1-200", "201-300", "301-600", "601-1000"};
        StringBuilder text = new StringBuilder();
        for (int i=0; i<4; i++) if (blocks[i] > 0) {
            if (text.length()>0) text.append("\n");
            text.append(String.format(Locale.US, "%s: %d kWh x RM %.3f = RM %s",
                    labels[i], blocks[i], rates[i]/1000.0,
                    BigDecimal.valueOf((long)blocks[i]*rates[i],3).toPlainString()));
        }
        return text.toString();
    }
}
