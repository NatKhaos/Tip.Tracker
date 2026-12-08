package com.example.tiptracker;

/**
 * Model class for one work shift.
 * Holds the data the user enters and calculates earnings from it.
 */
public class Shift {

    public long id = -1;          // database id (-1 means not saved yet)
    public String date;           // stored as yyyy-MM-dd so it sorts correctly
    public String job;            // restaurant / job name (for people with more than one job)
    public String shiftType;      // Lunch, Dinner, Double, etc.
    public double hours;
    public double wage;           // hourly wage
    public double grossSales;     // total sales before discounts/comps
    public double netSales;       // sales after discounts/comps
    public double cashTips;
    public double cardTips;
    public double tipOut;         // money tipped out to bussers, bar, kitchen
    public String notes;

    /** All tips received = cash + card (before tip-out) */
    public double getTotalTips() {
        return cashTips + cardTips;
    }

    /** Net tips = cash tips + card tips - tip-out */
    public double getNetTips() {
        return getTotalTips() - tipOut;
    }

    /** Pay from hourly wage = hours x wage */
    public double getWagePay() {
        return hours * wage;
    }

    /** Total earnings = wage pay + net tips */
    public double getTotalEarnings() {
        return getWagePay() + getNetTips();
    }

    /** Effective hourly rate = total earnings / hours */
    public double getHourlyRate() {
        return hours > 0 ? getTotalEarnings() / hours : 0;
    }

    /** Sales used for tip %: net sales if entered, otherwise gross sales. */
    public double getSalesForTipPercent() {
        return netSales > 0 ? netSales : grossSales;
    }

    public boolean hasSales() {
        return getSalesForTipPercent() > 0;
    }

    /** Tip % = total tips / sales x 100 */
    public double getTipPercent() {
        return hasSales() ? getTotalTips() / getSalesForTipPercent() * 100 : 0;
    }
}