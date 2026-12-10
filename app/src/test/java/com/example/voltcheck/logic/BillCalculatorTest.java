package com.example.voltcheck.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;

import org.junit.Test;

/** Checks the calculator against the sample calculations in the assignment brief. */
public class BillCalculatorTest {

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }

    @Test
    public void brief_samples_totalCharges() {
        assertMoney("60.3", BillCalculator.calculate(250, 0).getTotalCharges());
        assertMoney("163.172", BillCalculator.calculate(467, 0).getTotalCharges());
        assertMoney("206.516", BillCalculator.calculate(551, 0).getTotalCharges());
        assertMoney("25.07", BillCalculator.calculate(115, 0).getTotalCharges());
        // The brief writes 150 x 0.218 = 32, but the exact value is 32.70
        assertMoney("32.7", BillCalculator.calculate(150, 0).getTotalCharges());
    }

    @Test
    public void allFourBlocks_at1000kWh() {
        // 200x0.218 + 100x0.334 + 300x0.516 + 400x0.546 = 43.6 + 33.4 + 154.8 + 218.4
        BillCalculator.Result r = BillCalculator.calculate(1000, 0);
        assertMoney("450.2", r.getTotalCharges());
        assertEquals(4, r.getBlocks().size());
        assertEquals(400, r.getBlocks().get(3).getUnits());
    }

    @Test
    public void rebate_isDeducted() {
        // Brief example style: RM 32 - (32 x 0.05) = RM 30.40 ; our exact 150 kWh -> 32.70 - 1.635
        BillCalculator.Result r = BillCalculator.calculate(150, 5);
        assertMoney("31.07", BillCalculator.round(r.getFinalCost()));
        // Mockup: 551 kWh, 2% -> RM 206.52, rebate RM 4.13, final RM 202.39
        BillCalculator.Result may = BillCalculator.calculate(551, 2);
        assertMoney("202.39", BillCalculator.round(may.getFinalCost()));
        assertMoney("4.13", may.getRebateAmountRounded());
    }

    @Test
    public void blockLabels() {
        BillCalculator.Result r = BillCalculator.calculate(551, 0);
        assertEquals("21.8", r.getBlocks().get(0).getRateSen());
        assertEquals(251, r.getBlocks().get(2).getUnits());
        assertTrue(r.getBlocks().get(0).isFirst());
        assertFalse(r.getBlocks().get(1).isFirst());
    }
}
