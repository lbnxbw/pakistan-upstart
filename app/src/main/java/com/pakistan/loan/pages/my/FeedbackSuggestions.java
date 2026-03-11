package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Context;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityFeedbackSuggestionsBinding;
import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.feedbackSubmitQo;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FeedbackSuggestions extends AppCompatActivity {
    private ActivityFeedbackSuggestionsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        binding = ActivityFeedbackSuggestionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );
        binding.btnSubmit.setOnClickListener(view -> {
            feedbackSubmit();
        });
    }
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if (v != null && (v instanceof EditText)) {
                int[] location = new int[2];
                v.getLocationOnScreen(location);
                int x = location[0], y = location[1];
                // 判断点击位置是否在 EditText 外部
                if (!(ev.getRawX() > x && ev.getRawX() < x + v.getWidth()
                        && ev.getRawY() > y && ev.getRawY() < y + v.getHeight())) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    v.clearFocus();
                }
            }
        }
        return super.dispatchTouchEvent(ev);
    }
    private void feedbackSubmit() {
        System.out.println("549595959");
        String textarea = binding.etTextarea.getText().toString().trim();
        feedbackSubmitQo data = feedbackSubmitQo.builder().message(textarea).image("").appId(AppConfig.APP_ID).build();
        apiService.feedbackSubmit(data).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    MyToast.showCustom(FeedbackSuggestions.this, "提交成功");
                } else {
                    MyToast.showCustom(FeedbackSuggestions.this, response.body().getMsg());
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                MyToast.showCustom(FeedbackSuggestions.this, "网路超时");
            }
        });
    }
}