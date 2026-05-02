package com.pakistan.loan.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CalendarContract;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
public class CalendarHelper {

    // 获取所有日历事件
    public static List<CalendarEventInfo> getAllCalendarEvents(Context context) {
        List<CalendarEventInfo> eventList = new ArrayList<>();
        ContentResolver contentResolver = context.getContentResolver();
        Uri uri = CalendarContract.Events.CONTENT_URI;

        // 定义要查询的字段
        String[] projection = {
                CalendarContract.Events.TITLE,          // 标题
                CalendarContract.Events.DESCRIPTION,    // 备注/描述
                CalendarContract.Events.DTSTART,        // 开始时间
                CalendarContract.Events.DTEND,          // 结束时间
                CalendarContract.Events.EVENT_LOCATION  // 地点
        };

        // 执行查询 (这里按时间倒序排列)
        Cursor cursor = contentResolver.query(uri, projection, null, null, CalendarContract.Events.DTSTART + " DESC");

        if (cursor != null) {
            // 获取各列的索引
            int titleIndex = cursor.getColumnIndex(CalendarContract.Events.TITLE);
            int descIndex = cursor.getColumnIndex(CalendarContract.Events.DESCRIPTION);
            int startIndex = cursor.getColumnIndex(CalendarContract.Events.DTSTART);
            int endIndex = cursor.getColumnIndex(CalendarContract.Events.DTEND);
            int locationIndex = cursor.getColumnIndex(CalendarContract.Events.EVENT_LOCATION);

            while (cursor.moveToNext()) {
                String title = titleIndex >= 0 ? cursor.getString(titleIndex) : "";
                String description = descIndex >= 0 ? cursor.getString(descIndex) : "";
                long startTime = startIndex >= 0 ? cursor.getLong(startIndex) : 0;
                long endTime = endIndex >= 0 ? cursor.getLong(endIndex) : 0;
                String location = locationIndex >= 0 ? cursor.getString(locationIndex) : "";

                eventList.add(new CalendarEventInfo(title, description, startTime, endTime, location));
                System.out.println("每一条日历: " + new Gson().toJson(new CalendarEventInfo(title, description, startTime, endTime, location)));
            }
            cursor.close();
        }
        return eventList;
    }

    // 获取最近N条日历事件
    public static List<CalendarEventInfo> getRecentCalendarEvents(Context context, int limit) {
        List<CalendarEventInfo> eventList = new ArrayList<>();
        ContentResolver contentResolver = context.getContentResolver();
        Uri uri = CalendarContract.Events.CONTENT_URI;

        String[] projection = {
                CalendarContract.Events.TITLE,
                CalendarContract.Events.DESCRIPTION,
                CalendarContract.Events.DTSTART,
                CalendarContract.Events.DTEND,
                CalendarContract.Events.EVENT_LOCATION
        };

        // 限制查询数量
        Cursor cursor = contentResolver.query(uri, projection, null, null, CalendarContract.Events.DTSTART + " DESC");

        if (cursor != null) {
            int titleIndex = cursor.getColumnIndex(CalendarContract.Events.TITLE);
            int descIndex = cursor.getColumnIndex(CalendarContract.Events.DESCRIPTION);
            int startIndex = cursor.getColumnIndex(CalendarContract.Events.DTSTART);
            int endIndex = cursor.getColumnIndex(CalendarContract.Events.DTEND);
            int locationIndex = cursor.getColumnIndex(CalendarContract.Events.EVENT_LOCATION);

            int count = 0;
            while (cursor.moveToNext() && count < limit) {
                String title = titleIndex >= 0 ? cursor.getString(titleIndex) : "";
                String description = descIndex >= 0 ? cursor.getString(descIndex) : "";
                long startTime = startIndex >= 0 ? cursor.getLong(startIndex) : 0;
                long endTime = endIndex >= 0 ? cursor.getLong(endIndex) : 0;
                String location = locationIndex >= 0 ? cursor.getString(locationIndex) : "";

                eventList.add(new CalendarEventInfo(title, description, startTime, endTime, location));
                count++;
            }
            cursor.close();
        }
        return eventList;
    }
}