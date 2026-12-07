package com.example.tiptracker;

/**
 * Model class for one work shift.
 * Holds the data the user enters and calculates earnings from it.
 */
public class Shift {

    public long id = -1;          // database id (-1 means not saved yet)
    public String date;           // stored as yyyy-MM-dd so it sorts correctly
    public String shiftType;      // Lunch, Dinner, Double, etc.
    public double hours;
    public double wage;           // hourly wage
    public double cashTips;
    public double cardTips;
    public double tipOut;         // money tipped out to bussers, bar, kitchen
    public String notes;

    /** Net tips = cash tips + card tips - tip-out */
    public double getNetTips() {
        return cashTips + cardTips - tipOut;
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
}
