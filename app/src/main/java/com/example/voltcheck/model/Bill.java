package com.example.voltcheck.model;

/**
 * One saved electricity bill. Mirrors one row of the SQLite table `bill`:
 * id, month, unit, rebate, total_charges, final_cost.
 */
public class Bill {

    /** Used for a bill that has not been saved yet. */
    public static final long NO_ID = 0;

    private final long id;
    private final String month;
    private final int unit;
    private final int rebate;
    private final double totalCharges;
    private final double finalCost;

    public Bill(long id, String month, int unit, int rebate, double totalCharges, double finalCost) {
        this.id = id;
        this.month = month;
        this.unit = unit;
        this.rebate = rebate;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }

    public long getId() {
        return id;
    }

    public String getMonth() {
        return month;
    }

    public int getUnit() {
        return unit;
    }

    /** Rebate percentage, 0 to 5. */
    public int getRebate() {
        return rebate;
    }

    public double getTotalCharges() {
        return totalCharges;
    }

    public double getFinalCost() {
        return finalCost;
    }

    /** Rebate in RM, taken from the stored (rounded) values so the numbers always add up. */
    public double getRebateAmount() {
        return totalCharges - finalCost;
    }
}
