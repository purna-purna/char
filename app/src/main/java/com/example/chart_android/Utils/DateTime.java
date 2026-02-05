package com.example.chart_android.Utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class DateTime {

    public static long getStringDateToLong(String dateString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
            Date date = sdf.parse(dateString);

            return date.getTime();

        } catch (ParseException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static String getDate(String date){
        return "";
    }

    public static String getFormattedDate(String dateString){
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        Date newDate = null;
        try {
            newDate = df.parse(dateString);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        df = new SimpleDateFormat("dd MMM yyyy");
        return df.format(newDate);
    }

    public static String getFormattedDate2(String dateString){
        SimpleDateFormat df = new SimpleDateFormat("dd MMMM yyyy");

        Date newDate = null;
        try {
            newDate = df.parse(dateString);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        df = new SimpleDateFormat("yyyy-MM-dd");
        return df.format(newDate);
    }

    public static String getMonthName(int month){
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.MONTH, month);

        Date newDate = calendar.getTime();
        SimpleDateFormat df = new SimpleDateFormat("MMMM");
        return df.format(newDate);
    }

}

