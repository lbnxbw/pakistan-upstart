package com.pakistan.loan.model;

import android.content.Context;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CalculatorAppConfig {

    public static List<CalculatorApp> loadAppsFromAssets(Context context) {
        try {
            InputStream is = context.getAssets().open("calculatorapp.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, StandardCharsets.UTF_8);
            System.out.println("===原始 JSON: " + json);
            Gson gson = new Gson();
            Type listType = new TypeToken<AppListResponse>() {}.getType();
            AppListResponse response = gson.fromJson(json, listType);
            return response.getApps();

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("===原始 JSON: 6666" + new Gson().toJson(e));
            return new ArrayList<>();
        }
    }
}