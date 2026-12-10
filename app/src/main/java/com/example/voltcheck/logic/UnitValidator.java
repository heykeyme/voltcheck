package com.example.voltcheck.logic;

import androidx.annotation.StringRes;

import com.example.voltcheck.R;

/**
 * Checks the "electricity used" input: it must be a whole number from 1 to 1000.
 * Returns a string resource for the error so the message lives in strings.xml.
 */
public final class UnitValidator {

    private UnitValidator() {
    }

    public static Check check(CharSequence raw) {
        String text = raw == null ? "" : raw.toString().trim();
        if (text.isEmpty()) {
            return Check.error(R.string.error_units_empty);
        }

        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return Check.error(R.string.error_units_whole);
        }

        if (value < BillCalculator.MIN_UNIT) {
            return Check.error(R.string.error_units_low);
        }
        if (value > BillCalculator.MAX_UNIT) {
            return Check.error(R.string.error_units_high);
        }
        return Check.valid(value);
    }

    /** Result of a check: either a valid value, or an error message resource. */
    public static final class Check {
        private final int value;
        @StringRes
        private final int errorRes;

        private Check(int value, @StringRes int errorRes) {
            this.value = value;
            this.errorRes = errorRes;
        }

        static Check valid(int value) {
            return new Check(value, 0);
        }

        static Check error(@StringRes int errorRes) {
            return new Check(0, errorRes);
        }

        public boolean isValid() {
            return errorRes == 0;
        }

        public int getValue() {
            return value;
        }

        @StringRes
        public int getErrorRes() {
            return errorRes;
        }
    }
}
