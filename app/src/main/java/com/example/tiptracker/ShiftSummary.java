package com.example.tiptracker;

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
    public String bestDay = "—";

    public double avgPerShift() {
        return shiftCount > 0 ? totalEarnings / shiftCount : 0;
    }

    public double avgPerHour() {
        return totalHours > 0 ? totalEarnings / totalHours : 0;
    }

    public static ShiftSummary from(List<Shift> shifts) {
        ShiftSummary sum = new ShiftSummary();
        Map<String, Double> earningsByDay = new HashMap<>();

        for (Shift s : shifts) {
            sum.shiftCount++;
            sum.totalHours += s.hours;
            sum.totalNetTips += s.getNetTips();
            sum.totalEarnings += s.getTotalEarnings();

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
}
