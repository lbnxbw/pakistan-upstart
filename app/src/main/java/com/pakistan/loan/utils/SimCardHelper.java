package com.pakistan.loan.utils;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.telephony.TelephonyManager;
import android.text.TextUtils;

import androidx.core.app.ActivityCompat;

import java.util.ArrayList;
import java.util.List;

/**
 * SIM 卡信息工具类（获取 SIM 卡相关信息）
 */
public class SimCardHelper {

    // SIM 卡状态常量
    public static final int SIM_STATE_UNKNOWN = TelephonyManager.SIM_STATE_UNKNOWN;
    public static final int SIM_STATE_ABSENT = TelephonyManager.SIM_STATE_ABSENT;
    public static final int SIM_STATE_PIN_REQUIRED = TelephonyManager.SIM_STATE_PIN_REQUIRED;
    public static final int SIM_STATE_PUK_REQUIRED = TelephonyManager.SIM_STATE_PUK_REQUIRED;
    public static final int SIM_STATE_NETWORK_LOCKED = TelephonyManager.SIM_STATE_NETWORK_LOCKED;
    public static final int SIM_STATE_READY = TelephonyManager.SIM_STATE_READY;
    public static final int SIM_STATE_NOT_READY = TelephonyManager.SIM_STATE_NOT_READY;

    // ==================== 基础 SIM 卡状态 ====================

    public static int getSimState(Context context) {
        TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (tm == null) return SIM_STATE_UNKNOWN;
        return tm.getSimState();
    }

    public static boolean isSimCardReady(Context context) {
        return getSimState(context) == SIM_STATE_READY;
    }

    public static boolean isSimCardAbsent(Context context) {
        return getSimState(context) == SIM_STATE_ABSENT;
    }

    public static String getSimStateDescription(Context context) {
        int simState = getSimState(context);
        switch (simState) {
            case SIM_STATE_ABSENT: return "SIM卡未插入";
            case SIM_STATE_READY: return "SIM卡已就绪";
            case SIM_STATE_PIN_REQUIRED: return "SIM卡需要PIN码解锁";
            case SIM_STATE_PUK_REQUIRED: return "SIM卡需要PUK码解锁";
            case SIM_STATE_NETWORK_LOCKED: return "SIM卡被网络锁定";
            case SIM_STATE_NOT_READY: return "SIM卡未就绪";
            default: return "SIM卡状态未知";
        }
    }

    // ==================== SIM 卡信息获取 ====================

    public static String getSimOperatorName(Context context) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            return "";
        }
        TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (tm == null) return "";
        String name = tm.getSimOperatorName();
        return name != null ? name : "";
    }

    public static String getSimOperator(Context context) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            return "";
        }
        TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (tm == null) return "";
        String operator = tm.getSimOperator();
        return operator != null ? operator : "";
    }

    public static String getSimCountryIso(Context context) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            return "";
        }
        TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (tm == null) return "";
        String iso = tm.getSimCountryIso();
        return iso != null ? iso : "";
    }

    /**
     * 获取本机号码 - 多种方式尝试
     */
    public static String getLine1Number(Context context) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            return "";
        }

        TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (tm == null) return "";

        // 方法1：TelephonyManager.getLine1Number()
        try {
            String number = tm.getLine1Number();
            if (number != null && !number.isEmpty()) {
                return number;
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        }

        // 方法2：通过 SubscriptionManager（Android 5.1+，双卡场景）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            try {
                android.telephony.SubscriptionManager sm = (android.telephony.SubscriptionManager)
                        context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE);
                if (sm != null) {
                    List<android.telephony.SubscriptionInfo> infos = sm.getActiveSubscriptionInfoList();
                    if (infos != null && !infos.isEmpty()) {
                        String number = infos.get(0).getNumber();
                        if (number != null && !number.isEmpty()) {
                            return number;
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 方法3：从联系人数据库获取
        String numberFromContact = getPhoneNumberFromContact(context);
        if (numberFromContact != null && !numberFromContact.isEmpty()) {
            return numberFromContact;
        }

        return "";
    }

    /**
     * 从联系人数据库获取本机号码（部分手机有效）
     */
    private static String getPhoneNumberFromContact(Context context) {
        try {
            ContentResolver cr = context.getContentResolver();
            Uri uri = Uri.parse("content://com.android.contacts/profile/data");
            Cursor cursor = cr.query(uri, null, null, null, null);
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    int mimeTypeIndex = cursor.getColumnIndex("mime_type");
                    if (mimeTypeIndex != -1) {
                        String mimeType = cursor.getString(mimeTypeIndex);
                        if ("vnd.android.cursor.item/phone_v2".equals(mimeType)) {
                            int dataIndex = cursor.getColumnIndex("data1");
                            if (dataIndex != -1) {
                                String number = cursor.getString(dataIndex);
                                cursor.close();
                                return number;
                            }
                        }
                    }
                }
                cursor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    // ==================== 获取所有 SIM 卡信息 ====================

    public static List<SimCardInfo> getAllSimCards(Context context) {
        List<SimCardInfo> simCards = new ArrayList<>();

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            return simCards;
        }

        SimCardInfo singleCard = getSingleSimInfo(context);
        if (singleCard != null) {
            simCards.add(singleCard);
        }

        return simCards;
    }

    private static SimCardInfo getSingleSimInfo(Context context) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            return null;
        }

        TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (tm == null) return null;

        SimCardInfo cardInfo = new SimCardInfo();
        cardInfo.setSlotIndex(0);
        cardInfo.setSubscriptionId(0);

        // 运营商名称
        try {
            String name = tm.getSimOperatorName();
            cardInfo.setCarrierName(name != null ? name : "");
            cardInfo.setDisplayName(name != null ? name : "");
        } catch (Exception e) {
            cardInfo.setCarrierName("");
            cardInfo.setDisplayName("");
        }

        // 国家代码
        try {
            String iso = tm.getSimCountryIso();
            cardInfo.setCountryIso(iso != null ? iso : "");
        } catch (Exception e) {
            cardInfo.setCountryIso("");
        }

        // 本机号码 - 使用增强版方法
        String number = getLine1Number(context);
        cardInfo.setNumber(number);

        // SIM 卡状态
        try {
            cardInfo.setSimState(tm.getSimState());
        } catch (Exception e) {
            cardInfo.setSimState(SIM_STATE_UNKNOWN);
        }

        cardInfo.setDataRoaming(false);

        return cardInfo;
    }

    public static int getSimCardCount(Context context) {
        List<SimCardInfo> simCards = getAllSimCards(context);
        return simCards.size();
    }

    public static String getSimStatusSummary(Context context) {
        StringBuilder sb = new StringBuilder();

        List<SimCardInfo> simCards = getAllSimCards(context);
        sb.append("SIM卡数量: ").append(simCards.size()).append("\n");

        for (int i = 0; i < simCards.size(); i++) {
            SimCardInfo card = simCards.get(i);
            sb.append("卡槽").append(i + 1).append(": ");
            sb.append("运营商: ").append(card.getCarrierName());
            if (!TextUtils.isEmpty(card.getCountryIso())) {
                sb.append(", 国家: ").append(card.getCountryIso());
            }
            if (!TextUtils.isEmpty(card.getNumber())) {
                sb.append(", 手机号: ").append(maskNumber(card.getNumber()));
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    private static String maskNumber(String number) {
        if (TextUtils.isEmpty(number)) return "未获取";
        if (number.length() < 7) return "****";
        return number.substring(0, 3) + "****" + number.substring(number.length() - 4);
    }

    // ==================== 数据类 ====================

    public static class SimCardInfo {
        private int slotIndex;
        private int subscriptionId;
        private String displayName;
        private String carrierName;
        private String countryIso;
        private String number;
        private int simState;
        private boolean dataRoaming;

        public int getSlotIndex() { return slotIndex; }
        public int getSubscriptionId() { return subscriptionId; }
        public String getDisplayName() { return displayName; }
        public String getCarrierName() { return carrierName; }
        public String getCountryIso() { return countryIso; }
        public String getNumber() { return number; }
        public int getSimState() { return simState; }
        public boolean isDataRoaming() { return dataRoaming; }

        public void setSlotIndex(int slotIndex) { this.slotIndex = slotIndex; }
        public void setSubscriptionId(int subscriptionId) { this.subscriptionId = subscriptionId; }
        public void setDisplayName(String displayName) { this.displayName = displayName; }
        public void setCarrierName(String carrierName) { this.carrierName = carrierName; }
        public void setCountryIso(String countryIso) { this.countryIso = countryIso; }
        public void setNumber(String number) { this.number = number; }
        public void setSimState(int simState) { this.simState = simState; }
        public void setDataRoaming(boolean dataRoaming) { this.dataRoaming = dataRoaming; }

        public String getMaskedNumber() {
            if (number == null || number.length() < 7) {
                return "****";
            }
            return number.substring(0, 3) + "****" + number.substring(number.length() - 4);
        }
    }
}