// GlobalApplication.java
package com.pakistan.loan.utils;
import android.app.Application;

import com.adjust.sdk.Adjust;
import com.adjust.sdk.AdjustConfig;
import com.adjust.sdk.LogLevel;
import com.liveness.dflivenesslibrary.DFProductResult;
import com.liveness.dflivenesslibrary.DFTransferResultInterface;

public class GlobalApplication extends Application implements DFTransferResultInterface {

    private DFProductResult mResult;  // ✅ 存储活体检测结果
    @Override
    public void onCreate() {
        super.onCreate();
        initAdjustSdk();
    }

    private void initAdjustSdk() {
        String appToken = "e6kj3c2uc0zk";
        String environment = AdjustConfig.ENVIRONMENT_PRODUCTION;

        AdjustConfig config = new AdjustConfig(this, appToken, environment);
        config.setLogLevel(LogLevel.VERBOSE);

        Adjust.initSdk(config);
        System.out.println("==== Adjust 初始化完成111");
    }

    // ✅ 实现 DFTransferResultInterface 接口方法
    @Override
    public void setResult(DFProductResult result) {
        this.mResult = result;
    }

    @Override
    public DFProductResult getResult() {
        return mResult;
    }
}