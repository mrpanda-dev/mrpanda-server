package com.zynn.mrpanda.common.util;



import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class DateUtil {
    /**
     * 将YYYYMM格式字符串转换为月份开始和结束时间
     */
    public static LocalDateTime[] convertToMonthRange(String yearMonth) {
        if (yearMonth == null || yearMonth.length() != 6) {
            throw new IllegalArgumentException("年月格式错误，应为YYYYMM格式");
        }

        // 使用YearMonth解析
        YearMonth ym = YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyyMM"));

        // 该月第一天 00:00:00
        LocalDateTime startTime = ym.atDay(1).atStartOfDay();

        // 该月最后一天 23:59:59
        LocalDateTime endTime = ym.atEndOfMonth().atTime(23, 59, 59);

        return new LocalDateTime[]{startTime, endTime};
    }

    /**
     * 获取月初时间
     */
    public static LocalDateTime getMonthStart(String yearMonth) {
        YearMonth ym = YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyyMM"));
        return ym.atDay(1).atStartOfDay();
    }

    /**
     * 获取月末时间
     */
    public static LocalDateTime getMonthEnd(String yearMonth) {
        YearMonth ym = YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyyMM"));
        return ym.atEndOfMonth().atTime(23, 59, 59);
    }

    /**
     * 字符串格式返回
     */
    public static String[] convertToMonthRangeStr(String yearMonth) {
        LocalDateTime[] range = convertToMonthRange(yearMonth);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        return new String[]{
                range[0].format(formatter),
                range[1].format(formatter)
        };
    }
    public static void main(String[] args) {
//        String yearMonth = "202505";
//        LocalDateTime[] localDateTimes = convertToMonthRange(yearMonth);
//        System.out.println(localDateTimes[0]);
//        System.out.println(localDateTimes[1]);
//        LocalDateTime monthStart = getMonthStart(yearMonth);
//        System.out.println(monthStart);
//        LocalDateTime monthEnd = getMonthEnd(yearMonth);
//        System.out.println(monthEnd);
//        String[] strings = convertToMonthRangeStr(yearMonth);
//        System.out.println(strings[0]);
//        System.out.println(strings[1]);
        System.out.println(formatRemainingTime(0));

    }
    /**
     * 格式化剩余时间
     */
    public static String formatRemainingTime(long seconds) {

        long days = seconds / (24 * 3600);
        long hours = (seconds % (24 * 3600)) / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;

        if (days > 0) {
            return String.format("%dD/%dh/%dmin", days, hours, minutes);
        } else if (hours > 0) {
            return String.format("0D/%dh/%dmin", hours, minutes);
        } else {
            return String.format("0D/00h/%dmin", hours, minutes);
        }
    }

}
