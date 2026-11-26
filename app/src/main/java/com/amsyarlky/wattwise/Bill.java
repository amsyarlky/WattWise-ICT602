package com.amsyarlky.wattwise;

public final class Bill {
    public final long id;
    public final int month, units, rebate, totalMills;
    public final long finalCents;
    public Bill(long id, int month, int units, int rebate, int totalMills, long finalCents) {
        this.id=id; this.month=month; this.units=units; this.rebate=rebate;
        this.totalMills=totalMills; this.finalCents=finalCents;
    }
}
