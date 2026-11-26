package com.amsyarlky.wattwise;

import org.junit.Test;
import static org.junit.Assert.*;

public class BillCalculatorTest {
    @Test public void assignmentExamplesUseActualRates() {
        assertEquals(32700,BillCalculator.totalMills(150));
        assertEquals(60300,BillCalculator.totalMills(250));
        assertEquals(163172,BillCalculator.totalMills(467));
        assertEquals(206516,BillCalculator.totalMills(551));
        assertEquals(25070,BillCalculator.totalMills(115));
    }
    @Test public void tariffBoundaries() {
        int[][] cases={{1,218},{199,43382},{200,43600},{201,43934},{299,76666},
            {300,77000},{301,77516},{599,231284},{600,231800},{601,232346},{999,449654},{1000,450200}};
        for(int[] example:cases) assertEquals("kWh="+example[0],example[1],BillCalculator.totalMills(example[0]));
    }
    @Test public void rebateUsesUnroundedTotalAndHalfUpRounding() {
        assertEquals(3107,BillCalculator.finalCents(150,5));
        assertEquals(15501,BillCalculator.finalCents(467,5));
        assertEquals(19619,BillCalculator.finalCents(551,5));
        assertEquals(42769,BillCalculator.finalCents(1000,5));
        assertEquals("RM 0.22",BillCalculator.money(BillCalculator.total(1)));
        assertEquals("RM 163.17",BillCalculator.money(BillCalculator.total(467)));
    }
    @Test public void rejectsBadInput() {
        for(String invalid:new String[]{""," ","0","1001","-2","2.5","abc","99999999999999"}) {
            try { BillCalculator.parseUnits(invalid); fail("Accepted "+invalid); } catch(IllegalArgumentException expected) { }
        }
        assertEquals(467,BillCalculator.parseUnits(" 467 "));
        for(int[] invalid:new int[][]{{0,100,0},{13,100,0},{1,100,-1},{1,100,6},{1,0,0},{1,1001,0}}) {
            try { BillCalculator.validate(invalid[0],invalid[1],invalid[2]); fail(); } catch(IllegalArgumentException expected) { }
        }
    }
    @Test public void everyAllowedInputIsMonotonicAndRebateNeverIncreasesBill() {
        long previous=0;
        for(int units=1;units<=1000;units++) {
            assertTrue(BillCalculator.totalMills(units)>previous); previous=BillCalculator.totalMills(units);
            long last=BillCalculator.finalCents(units,0);
            for(int rebate=1;rebate<=5;rebate++) {
                long next=BillCalculator.finalCents(units,rebate); assertTrue(next<=last); assertTrue(next>=0); last=next;
            }
        }
    }
}
