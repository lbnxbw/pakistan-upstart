package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.pakistan.loan.R;
import com.pakistan.loan.adapter.FeedAqadapter;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityFeedAQBinding;
import com.pakistan.loan.model.FeedAqItem;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FeedAQ extends AppCompatActivity {
    private ActivityFeedAQBinding binding;
    private List<FeedAqItem> dataList = new ArrayList<>();
    private FeedAqadapter adapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFeedAQBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );

        // 准备数据（传入标题和内容）
        feedbackSubmit();

        // 设置布局管理器
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        binding.liveDurationList.setLayoutManager(layoutManager);

        binding.toolbar.setOnClickListener(view -> {
            finish();
        });
        // 创建适配器
        adapter = new FeedAqadapter(dataList, (position, item) -> {
            // 点击时的回调
//            Toast.makeText(this, "点击了: " + item.getTitle(), Toast.LENGTH_SHORT).show();
        });

        binding.liveDurationList.setAdapter(adapter);
    }

    private void feedbackSubmit() {
        apiService.getQAList("en").enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    Object data = response.body().getData();
                    List<FeedAqItem> newDataList = new ArrayList<>();

                    if (data instanceof ArrayList) {
                        ArrayList<?> arrayList = (ArrayList<?>) data;

                        // 判断长度是否为0
                        if (arrayList.size() == 0) {
                            runOnUiThread(() -> {
                                if (adapter != null) {
                                    adapter.updateData(new ArrayList<>()); // 清空适配器数据
                                }
                                binding.liveDurationList.setVisibility(View.GONE);
                                 binding.liveDurationNone.setVisibility(View.VISIBLE);
                            });
                            return; // 提前返回，不再执行后续逻辑
                        }

                        binding.liveDurationList.setVisibility(View.VISIBLE);
                        for (Object item : arrayList) {
                            if (item instanceof Map) {
                                Map<?, ?> map = (Map<?, ?>) item;

                                String title = map.containsKey("title") && map.get("title") != null ?
                                        map.get("title").toString() : "";
                                String message = map.containsKey("message") && map.get("message") != null ?
                                        map.get("message").toString() : "";

                                newDataList.add(new FeedAqItem(title, message));
                            }
                        }
                    }

                    // 更新适配器
                    final List<FeedAqItem> finalDataList = newDataList;
                    runOnUiThread(() -> {
                        if (adapter != null) {
                            adapter.updateData(finalDataList);
                        }

                        // 根据数据量显示不同视图
                        if (finalDataList.isEmpty()) {
                            binding.liveDurationList.setVisibility(View.GONE);
                            // binding.emptyView.setVisibility(View.VISIBLE);
                        } else {
                            binding.liveDurationList.setVisibility(View.VISIBLE);
                            // binding.emptyView.setVisibility(View.GONE);
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                runOnUiThread(() -> {
                    MyToast.showCustom(FeedAQ.this,  getString(R.string.error_network_failed));
                });
            }
        });
    }
    /**
     * 初始化数据 - 在这里传入你的标题和内容
     */
//    private void initData() {
//        dataList.add(new FeedAqItem(
//                "如何注册账号？",
//                "1. 打开APP点击注册按钮\n2. 输入手机号\n3. 获取验证码\n4. 设置密码\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册\n5. 完成注册"
//        ));
//
//        dataList.add(new FeedAqItem(
//                "忘记密码怎么办？",
//                "点击登录页的'忘记密码'，通过手机号验证码重置密码。"
//        ));
//
//        dataList.add(new FeedAqItem(
//                "如何充值？",
//                "进入'我的'页面，点击'充值'，选择充值金额和支付方式完成支付。"
//        ));
//
//        dataList.add(new FeedAqItem(
//                "提现多久到账？",
//                "提现申请提交后，我们会在24小时内处理，一般1-3个工作日到账，具体以银行处理时间为准。"
//        ));
//
//        dataList.add(new FeedAqItem(
//                "客服联系方式？",
//                "在线客服：APP内点击'联系客服'\n客服电话：400-123-4567\n服务时间：9:00-21:00"
//        ));
//    }
}