package com.pakistan.loan.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SmsHelper {

    // 获取所有短信（从多个表中查询）
    public static List<SmsInfo> getAllSms(Context context) {
        List<SmsInfo> smsList = new ArrayList<>();
        ContentResolver cr = context.getContentResolver();

        // 查询多个 URI 以获取更完整的短信记录
        Uri[] uris = {
                Uri.parse("content://sms/"),           // 所有短信
                Uri.parse("content://sms/inbox"),      // 收件箱
                Uri.parse("content://sms/sent"),       // 已发送
                Uri.parse("content://sms/outbox"),     // 待发送
                Uri.parse("content://sms/draft"),      // 草稿箱
                Uri.parse("content://sms/failed"),     // 发送失败
                Uri.parse("content://sms/queued")      // 排队中
        };

        // 用于去重的集合（避免重复添加同一条短信）
        List<Long> addedIds = new ArrayList<>();

        for (Uri uri : uris) {
            try {
                smsList.addAll(getSmsFromUri(context, uri, addedIds));
            } catch (Exception e) {
                System.out.println("查询失败: " + uri.toString() + ", " + e.getMessage());
            }
        }

        // 按时间倒序排序
        smsList.sort((a, b) -> Long.compare(b.getDate(), a.getDate()));
        System.out.println("总共查询到短信: " + smsList.size() + " 条");
        return smsList;
    }

    // 从指定 URI 查询短信
    private static List<SmsInfo> getSmsFromUri(Context context, Uri uri, List<Long> addedIds) {
        List<SmsInfo> smsList = new ArrayList<>();
        ContentResolver cr = context.getContentResolver();

        String[] projection = {
                "_id",
                "address",
                "body",
                "date",
                "type",          // 类型：1=接收，2=发送
                "read",           // 是否已读：0=未读，1=已读
                "protocol",       // 协议：0=短信，1=彩信
        };

        Cursor cursor = null;
        try {
            cursor = cr.query(uri, projection, null, null, "date DESC");
            System.out.println(uri.toString() + " cursor = " + (cursor == null ? "null" : "不为空"));
            if (cursor != null) {
                System.out.println(uri.toString() + " cursor = 记录数 = " + cursor.getCount());
                String[] columnNames = cursor.getColumnNames();
                System.out.println("列名: " + Arrays.toString(columnNames));

                int idxId = cursor.getColumnIndex("_id");
                int idxAddress = cursor.getColumnIndex("address");
                int idxBody = cursor.getColumnIndex("body");
                int idxDate = cursor.getColumnIndex("date");
                int idxType = cursor.getColumnIndex("type");
                int idxRead = cursor.getColumnIndex("read");
                int idxProtocol = cursor.getColumnIndex("protocol");
                while (cursor.moveToNext()) {
                    long id = idxId >= 0 ? cursor.getLong(idxId) : -1;

                    // 去重：避免同一条短信被多次添加
                    if (id != -1 && addedIds.contains(id)) {
                        continue;
                    }
                    if (id != -1) {
                        addedIds.add(id);
                    }

                    String address = idxAddress >= 0 ? cursor.getString(idxAddress) : "";
                    String body = idxBody >= 0 ? cursor.getString(idxBody) : "";
                    long date = idxDate >= 0 ? cursor.getLong(idxDate) : 0;
                    int type = idxType >= 0 ? cursor.getInt(idxType) : 0;
                    int read = idxRead >= 0 ? cursor.getInt(idxRead) : 0;
                    int protocol = idxProtocol >= 0 ? cursor.getInt(idxProtocol) : 0;

                    SmsInfo sms = new SmsInfo(address, body, date, type, read, protocol);
                    smsList.add(sms);
                    System.out.println("每一条: " + new Gson().toJson(sms));
                }
                System.out.println(uri.toString() + " 查询到: " + smsList.size() + " 条");
            }
        } catch (Exception e) {
            System.out.println("查询异常: " + uri.toString() + ", " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return smsList;
    }

    // 获取所有短信（原有方法，保持兼容）
    public static List<SmsInfo> getAllSmsOriginal(Context context) {
        List<SmsInfo> smsList = new ArrayList<>();
        ContentResolver cr = context.getContentResolver();
        Uri uri = Uri.parse("content://sms/");

        String[] projection = {
                "address",
                "body",
                "date",
                "type"
        };

        Cursor cursor = cr.query(uri, projection, null, null, "date DESC");

        if (cursor != null) {
            int idxAddress = cursor.getColumnIndex("address");
            int idxBody = cursor.getColumnIndex("body");
            int idxDate = cursor.getColumnIndex("date");
            int idxType = cursor.getColumnIndex("type");
            int idxRead = cursor.getColumnIndex("read");
            int idxProtocol = cursor.getColumnIndex("protocol");

            while (cursor.moveToNext()) {
                String address = cursor.getString(idxAddress);
                String body = cursor.getString(idxBody);
                long date = cursor.getLong(idxDate);
                int type = cursor.getInt(idxType);
                int read = cursor.getInt(idxRead);
                int protocol = cursor.getInt(idxProtocol);

                SmsInfo sms = new SmsInfo(address, body, date, type, read, protocol);
                smsList.add(sms);
                System.out.println("xxxxxxxxxxxxnmxmx" + new Gson().toJson(sms));
            }
            cursor.close();
        }

        System.out.println("原有方法查询到: " + smsList.size() + " 条");
        return smsList;
    }
    // 获取最近N条短信（从完整数据中取）
    public static List<SmsInfo> getRecentSms(Context context, int limit) {
        List<SmsInfo> allSms = getAllSms(context);
        if (allSms.size() > limit) {
            return allSms.subList(0, limit);
        }
        return allSms;
    }

    // 获取短信总数（从多个表统计）
    public static int getSmsCount(Context context) {
        int totalCount = 0;
        ContentResolver cr = context.getContentResolver();

        Uri[] uris = {
                Uri.parse("content://sms/"),
                Uri.parse("content://sms/inbox"),
                Uri.parse("content://sms/sent"),
                Uri.parse("content://sms/outbox"),
                Uri.parse("content://sms/draft")
        };

        for (Uri uri : uris) {
            try {
                Cursor cursor = cr.query(uri, new String[]{"_id"}, null, null, null);
                if (cursor != null) {
                    totalCount += cursor.getCount();
                    cursor.close();
                }
            } catch (Exception e) {
                System.out.println("统计失败: " + uri.toString());
            }
        }

        System.out.println("短信总数统计: " + totalCount + " 条");
        return totalCount;
    }

    // 获取短信统计信息
    public static SmsStatistics getSmsStatistics(Context context) {
        SmsStatistics stats = new SmsStatistics();
        ContentResolver cr = context.getContentResolver();
        Uri uri = Uri.parse("content://sms/");

        String[] projection = {"type"};
        Cursor cursor = cr.query(uri, projection, null, null, null);

        if (cursor != null) {
            int idxType = cursor.getColumnIndex("type");
            while (cursor.moveToNext()) {
                int type = cursor.getInt(idxType);
                stats.totalCount++;
                if (type == 1) {
                    stats.inboxCount++;
                } else if (type == 2) {
                    stats.sentCount++;
                }
            }
            cursor.close();
        }

        System.out.println("统计: 总数=" + stats.totalCount +
                ", 收件箱=" + stats.inboxCount +
                ", 已发送=" + stats.sentCount);
        return stats;
    }

    // 统计信息类
    public static class SmsStatistics {
        public int totalCount = 0;
        public int inboxCount = 0;
        public int sentCount = 0;
    }
}