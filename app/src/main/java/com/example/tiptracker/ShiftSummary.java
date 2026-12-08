package com.example.tiptracker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adds up a list of shifts for the dashboard and summary screens.
 */
public class ShiftSummary {

    public int shiftCount;
    public double totalHours;
    public double totalNetTips;
    public double totalEarnings;
    public double totalGrossSales;
    public double totalNetSales;
    public String bestDay = "—";

    // used for average tip %: only shifts where sales were entered
    private double salesForTipPercent;
    private double tipsOnThoseSales;

    public double avgPerShift() {
        return shiftCount > 0 ? totalEarnings / shiftCount : 0;
    }

    public double avgPerHour() {
        return totalHours > 0 ? totalEarnings / totalHours : 0;
    }

    public boolean hasTipPercent() {
        return salesForTipPercent > 0;
    }

    /** Average tip % across all shifts that had sales entered. */
    public double avgTipPercent() {
        return hasTipPercent() ? tipsOnThoseSales / salesForTipPercent * 100 : 0;
    }

    public static ShiftSummary from(List<Shift> shifts) {
        ShiftSummary sum = new ShiftSummary();
        Map<String, Double> earningsByDay = new HashMap<>();

        for (Shift s : shifts) {
            sum.shiftCount++;
            sum.totalHours += s.hours;
            sum.totalNetTips += s.getNetTips();
            sum.totalEarnings += s.getTotalEarnings();
            sum.totalGrossSales += s.grossSales;
            sum.totalNetSales += s.netSales;

            if (s.hasSales()) {
                sum.salesForTipPercent += s.getSalesForTipPercent();
                sum.tipsOnThoseSales += s.getTotalTips();
            }

            String day = Utils.dayName(s.date);
            Double current = earningsByDay.get(day);
            earningsByDay.put(day, (current == null ? 0 : current) + s.getTotalEarnings());
        }

        double best = -1;
        for (Map.Entry<String, Double> e : earningsByDay.entrySet()) {
            if (e.getValue() > best) {
                best = e.getValue();
                sum.bestDay = e.getKey();
            }
        }
        return sum;
    }

    /** Keeps only the shifts for one job. null or "" = all jobs. */
    public static List<Shift> filterByJob(List<Shift> shifts, String job) {
        if (job == null || job.isEmpty()) {
            return shifts;
        }
        List<Shift> result = new ArrayList<>();
        for (Shift s : shifts) {
            if (job.equalsIgnoreCase(s.job == null ? "" : s.job.trim())) {
                result.add(s);
            }
        }
        return result;
    }
}