package com.example.voltcheck.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Formats money as Malaysian Ringgit, always with 2 decimal places: "RM 202.39". */
public final class Money {

    private Money() {
    }

    public static String rm(BigDecimal value) {
        return "RM " + value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public static String rm(double value) {
        return rm(BigDecimal.valueOf(value));
    }
}
