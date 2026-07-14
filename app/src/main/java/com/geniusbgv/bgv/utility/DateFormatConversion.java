package com.geniusbgv.bgv.utility;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateFormatConversion {
    public static String convert_dd_MMM_yyy_To_yyyy_MM_dd(String inputDate){
        // Define the input and output date formats
        SimpleDateFormat inputFormat = new SimpleDateFormat("dd MMM yyyy");
        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd");

        try {
            // Parse the input date string into a Date object
            Date date = inputFormat.parse(inputDate);

            // Format the Date object into the desired output format
            String outputDate = outputFormat.format(date);

            // Print the converted date
            System.out.println("Converted Date: " + outputDate);
            return outputDate;
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return inputDate;
    }

    //1/20/2026 12:00:00 AM  // yyyy-MM-dd

    public static String convert_M_d_yyyy_Time_To_yyyy_MM_dd(String inputDate){
        // Define the input and output date formats
        SimpleDateFormat inputFormat = new SimpleDateFormat("M/d/yyyy h:mm:ss a");
        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-M-d");

        try {
            // Parse the input date string into a Date object
            Date date = inputFormat.parse(inputDate);

            // Format the Date object into the desired output format
            String outputDate = outputFormat.format(date);

            // Print the converted date
            System.out.println("Converted Date: " + outputDate);
            return outputDate;
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return inputDate;
    }
}
