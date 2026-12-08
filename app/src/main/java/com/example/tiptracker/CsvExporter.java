package com.example.tiptracker;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * Writes shifts to a CSV file that opens in Excel or Google Sheets.
 */
public class CsvExporter {

    private static final String HEADER = "Date,Job,Shift,Hours,Hourly Wage,Gross Sales,Net Sales,"
            + "Cash Tips,Card Tips,Tip-Out,Net Tips,Tip %,Total Earned,Notes\n";

    public static void write(OutputStream out, List<Shift> shifts) throws IOException {
        Writer w = new OutputStreamWriter(out, StandardCharsets.UTF_8);
        w.write(HEADER);
        for (Shift s : shifts) {
            w.write(s.date + ","
                    + esc(s.job) + ","
                    + esc(s.shiftType) + ","
                    + num(s.hours) + ","
                    + num(s.wage) + ","
                    + num(s.grossSales) + ","
                    + num(s.netSales) + ","
                    + num(s.cashTips) + ","
                    + num(s.cardTips) + ","
                    + num(s.tipOut) + ","
                    + num(s.getNetTips()) + ","
                    + (s.hasSales() ? num(s.getTipPercent()) : "") + ","
                    + num(s.getTotalEarnings()) + ","
                    + esc(s.notes) + "\n");
        }
        w.flush();
    }

    private static String num(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    /** Wraps text in quotes if it has a comma, quote or new line. */
    private static String esc(String text) {
        if (text == null) {
            return "";
        }
        if (text.contains(",") || text.contains("\"") || text.contains("\n")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
}