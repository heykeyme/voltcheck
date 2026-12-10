package com.example.voltcheck.logic;

import com.example.voltcheck.model.Bill;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Electricity bill calculation, following the block tariff in the assignment brief.
 *
 *   Block 1:   1 - 200 kWh  -> 21.8 sen/kWh
 *   Block 2: 201 - 300 kWh  -> 33.4 sen/kWh
 *   Block 3: 301 - 600 kWh  -> 51.6 sen/kWh
 *   Block 4: 601 - 1000 kWh -> 54.6 sen/kWh
 *
 *   Final cost = Total charges - (Total charges x rebate %)
 *
 * BigDecimal is used so the money values are exact (e.g. 467 kWh = RM 163.172).
 */
public final class BillCalculator {

    public static final int MIN_UNIT = 1;
    public static final int MAX_UNIT = 1000;
    public static final int MAX_REBATE = 5;

    /** How many kWh fit in each block. */
    private static final int[] BLOCK_SIZES = {200, 100, 300, 400};

    /** Price per kWh in RM for each block. */
    private static final BigDecimal[] BLOCK_RATES = {
            new BigDecimal("0.218"),
            new BigDecimal("0.334"),
            new BigDecimal("0.516"),
            new BigDecimal("0.546")
    };

    private BillCalculator() {
    }

    /** Calculates the bill for the given units (1-1000) and rebate percentage (0-5). */
    public static Result calculate(int units, int rebatePercent) {
        List<Block> blocks = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int remaining = units;

        for (int i = 0; i < BLOCK_SIZES.length && remaining > 0; i++) {
            int used = Math.min(remaining, BLOCK_SIZES[i]);
            BigDecimal amount = BLOCK_RATES[i].multiply(BigDecimal.valueOf(used));
            blocks.add(new Block(i == 0, used, BLOCK_RATES[i], amount));
            total = total.add(amount);
            remaining -= used;
        }

        BigDecimal rebate = total.multiply(BigDecimal.valueOf(rebatePercent))
                .divide(BigDecimal.valueOf(100));
        return new Result(units, rebatePercent, total, total.subtract(rebate), blocks);
    }

    /** Rounds a money value to 2 decimal places (sen). */
    public static BigDecimal round(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    /** The full result of one calculation. */
    public static final class Result {
        private final int units;
        private final int rebatePercent;
        private final BigDecimal totalCharges;
        private final BigDecimal finalCost;
        private final List<Block> blocks;

        Result(int units, int rebatePercent, BigDecimal totalCharges,
               BigDecimal finalCost, List<Block> blocks) {
            this.units = units;
            this.rebatePercent = rebatePercent;
            this.totalCharges = totalCharges;
            this.finalCost = finalCost;
            this.blocks = Collections.unmodifiableList(blocks);
        }

        public int getUnits() {
            return units;
        }

        public int getRebatePercent() {
            return rebatePercent;
        }

        /** Exact total, e.g. 206.516 */
        public BigDecimal getTotalCharges() {
            return totalCharges;
        }

        /** Exact final cost, e.g. 202.38568 */
        public BigDecimal getFinalCost() {
            return finalCost;
        }

        /** Rebate in RM using rounded values, so total - rebate = final on screen. */
        public BigDecimal getRebateAmountRounded() {
            return round(totalCharges).subtract(round(finalCost));
        }

        public List<Block> getBlocks() {
            return blocks;
        }

        /** Converts this result into a Bill (rounded to sen) ready to be saved. */
        public Bill toBill(long id, String month) {
            return new Bill(id, month, units, rebatePercent,
                    round(totalCharges).doubleValue(), round(finalCost).doubleValue());
        }
    }

    /** One tariff block used by a calculation, e.g. "Next 251 kWh x 51.6 sen = RM 129.52". */
    public static final class Block {
        private final boolean first;
        private final int units;
        private final BigDecimal rate;
        private final BigDecimal amount;

        Block(boolean first, int units, BigDecimal rate, BigDecimal amount) {
            this.first = first;
            this.units = units;
            this.rate = rate;
            this.amount = amount;
        }

        public boolean isFirst() {
            return first;
        }

        public int getUnits() {
            return units;
        }

        /** Rate in sen as text, e.g. "21.8". */
        public String getRateSen() {
            return rate.movePointRight(2).stripTrailingZeros().toPlainString();
        }

        public BigDecimal getAmount() {
            return amount;
        }
    }
}
