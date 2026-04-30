package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.pakistan.loan.R;
import com.pakistan.loan.adapter.MessageAdapter;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityFeedListBinding;
import com.pakistan.loan.model.FeedbackListQo;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FeedList extends AppCompatActivity {

    private ActivityFeedListBinding binding;
    private MessageAdapter adapter;
    private List<FeedbackListQo> dataList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFeedListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 设置工具栏返回按钮
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        // 设置状态栏
        setupStatusBar();

        // 初始化 RecyclerView
        initRecyclerView();

        // 获取反馈列表
        getFeedbackList();
    }

    private void setupStatusBar() {
        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );
    }

    private void initRecyclerView() {
        binding.listView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MessageAdapter(dataList);
        binding.listView.setAdapter(adapter);
    }

    private void getFeedbackList() {
        apiService.getFeedbackList().enqueue(new Callback<ResultData<List<FeedbackListQo>>>() {
            @Override
            public void onResponse(Call<ResultData<List<FeedbackListQo>>> call,
                                   Response<ResultData<List<FeedbackListQo>>> response) {
                if (Common.isValidReq(response) && response.body() != null) {
                    System.out.println("999999666666666" + response.body().getData());
                    List<FeedbackListQo> list = response.body().getData();
                    if (list != null && !list.isEmpty()) {
                        dataList.clear();
                        dataList.addAll(list);
                        adapter.notifyDataSetChanged();
                    } else {
                        System.out.println("9999xxxxzzz");
                        binding.liveDurationNone.setVisibility(View.VISIBLE);
                    }
                } else {
                    MyToast.showCustom(FeedList.this, getString(R.string.network_timeout));
                }
            }

            @Override
            public void onFailure(Call<ResultData<List<FeedbackListQo>>> call, Throwable t) {
                MyToast.showCustom(FeedList.this, getString(R.string.network_timeout));
            }
        });
    }
}