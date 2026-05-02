package com.pakistan.loan.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CallLog;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

public class CallLogHelper {

    // 获取所有通话记录
    public static List<CallLogInfo> getAllCallLogs(Context context) {
        List<CallLogInfo> callLogList = new ArrayList<>();
        ContentResolver cr = context.getContentResolver();
        Uri uri = CallLog.Calls.CONTENT_URI;

        // 查询的列
        String[] projection = {
                CallLog.Calls.NUMBER,          // 号码
                CallLog.Calls.CACHED_NAME,     // 联系人姓名
                CallLog.Calls.DATE,            // 日期
                CallLog.Calls.DURATION,        // 通话时长
                CallLog.Calls.TYPE,            // 类型
                CallLog.Calls.NEW           // 是否新记录
        };

        // 按时间倒序排序
        String sortOrder = CallLog.Calls.DATE + " DESC";

        Cursor cursor = cr.query(uri, projection, null, null, sortOrder);

        if (cursor != null) {
            int idxNumber = cursor.getColumnIndex(CallLog.Calls.NUMBER);
            int idxName = cursor.getColumnIndex(CallLog.Calls.CACHED_NAME);
            int idxDate = cursor.getColumnIndex(CallLog.Calls.DATE);
            int idxDuration = cursor.getColumnIndex(CallLog.Calls.DURATION);
            int idxType = cursor.getColumnIndex(CallLog.Calls.TYPE);
            int idxIsNew = cursor.getColumnIndex(CallLog.Calls.NEW);

            while (cursor.moveToNext()) {
                String number = idxNumber >= 0 ? cursor.getString(idxNumber) : "";
                String name = idxName >= 0 ? cursor.getString(idxName) : "";
                long date = idxDate >= 0 ? cursor.getLong(idxDate) : 0;
                int duration = idxDuration >= 0 ? cursor.getInt(idxDuration) : 0;
                int type = idxType >= 0 ? cursor.getInt(idxType) : 0;
                int isNew = idxIsNew >= 0 ? cursor.getInt(idxIsNew) : 0;

                CallLogInfo callLog = new CallLogInfo(number, name, date, duration, type, isNew);
                callLogList.add(callLog);
                System.out.println("每一条通话记录: " + new Gson().toJson(callLog));
            }
            cursor.close();
        }

        System.out.println("通话记录总数: " + callLogList.size());
        return callLogList;
    }

    // 获取最近N条通话记录
    public static List<CallLogInfo> getRecentCallLogs(Context context, int limit) {
        List<CallLogInfo> callLogList = new ArrayList<>();
        ContentResolver cr = context.getContentResolver();
        Uri uri = CallLog.Calls.CONTENT_URI;

        String[] projection = {
                CallLog.Calls.NUMBER,
                CallLog.Calls.CACHED_NAME,
                CallLog.Calls.DATE,
                CallLog.Calls.DURATION,
                CallLog.Calls.TYPE,
                CallLog.Calls.NEW
        };

        String sortOrder = CallLog.Calls.DATE + " DESC";

        Cursor cursor = cr.query(uri, projection, null, null, sortOrder);

        if (cursor != null) {
            int idxNumber = cursor.getColumnIndex(CallLog.Calls.NUMBER);
            int idxName = cursor.getColumnIndex(CallLog.Calls.CACHED_NAME);
            int idxDate = cursor.getColumnIndex(CallLog.Calls.DATE);
            int idxDuration = cursor.getColumnIndex(CallLog.Calls.DURATION);
            int idxType = cursor.getColumnIndex(CallLog.Calls.TYPE);
            int idxIsNew = cursor.getColumnIndex(CallLog.Calls.NEW);

            int count = 0;
            while (cursor.moveToNext() && count < limit) {
                String number = idxNumber >= 0 ? cursor.getString(idxNumber) : "";
                String name = idxName >= 0 ? cursor.getString(idxName) : "";
                long date = idxDate >= 0 ? cursor.getLong(idxDate) : 0;
                int duration = idxDuration >= 0 ? cursor.getInt(idxDuration) : 0;
                int type = idxType >= 0 ? cursor.getInt(idxType) : 0;
                int isNew = idxIsNew >= 0 ? cursor.getInt(idxIsNew) : 0;

                callLogList.add(new CallLogInfo(number, name, date, duration, type, isNew));
                count++;
            }
            cursor.close();
        }

        return callLogList;
    }

    // 获取通话记录统计
    public static CallLogStatistics getCallLogStatistics(Context context) {
        CallLogStatistics stats = new CallLogStatistics();
        ContentResolver cr = context.getContentResolver();
        Uri uri = CallLog.Calls.CONTENT_URI;

        String[] projection = {CallLog.Calls.TYPE, CallLog.Calls.DURATION};
        Cursor cursor = cr.query(uri, projection, null, null, null);

        if (cursor != null) {
            int idxType = cursor.getColumnIndex(CallLog.Calls.TYPE);
            int idxDuration = cursor.getColumnIndex(CallLog.Calls.DURATION);

            while (cursor.moveToNext()) {
                int type = cursor.getInt(idxType);
                int duration = cursor.getInt(idxDuration);

                stats.totalCount++;
                stats.totalDuration += duration;

                if (type == 1) {
                    stats.incomingCount++;
                } else if (type == 2) {
                    stats.outgoingCount++;
                } else if (type == 3) {
                    stats.missedCount++;
                }
            }
            cursor.close();
        }

        return stats;
    }

    // 统计类
    public static class CallLogStatistics {
        public int totalCount = 0;
        public int incomingCount = 0;
        public int outgoingCount = 0;
        public int missedCount = 0;
        public int totalDuration = 0;
    }
}