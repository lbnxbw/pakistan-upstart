package com.pakistan.loan.adapter;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pakistan.loan.R;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.model.OrderListQo;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private Context context;
    public List<OrderListQo> orderList = new ArrayList<>();
    private OnItemClickListener listener;

    // SharedPreferences 常量
    private static final String PREFS_NAME = "order_countdown";
    private static final String KEY_COUNTDOWN_VALUE = "countdown_value";
    private static final long DEFAULT_COUNTDOWN = 30 * 60 * 1000; // 默认30分钟

    // 定义点击事件接口
    public interface OnItemClickListener {
        void onItemClick(OrderListQo order);
        void onRepayClick(OrderListQo order);
    }

    // 构造函数
    public OrderAdapter(Context context) {
        this.context = context;
        // 初始化时检查缓存中是否有值，如果没有则存入默认值
        initCountdownValue();
    }

    /**
     * 初始化倒计时值到缓存
     */
    private void initCountdownValue() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        long savedValue = prefs.getLong(KEY_COUNTDOWN_VALUE, 0);

        // 如果缓存中没有值，存入默认的30分钟
        if (savedValue == 0) {
            prefs.edit().putLong(KEY_COUNTDOWN_VALUE, DEFAULT_COUNTDOWN).apply();
        }
    }

    /**
     * 获取倒计时值（从缓存读取）
     */
    private long getCountdownValue() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getLong(KEY_COUNTDOWN_VALUE, DEFAULT_COUNTDOWN);
    }

    /**
     * 更新倒计时值（如果需要动态修改）
     */
    public void updateCountdownValue(long newValue) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putLong(KEY_COUNTDOWN_VALUE, newValue).apply();
        notifyDataSetChanged(); // 刷新列表
    }

    // 添加 setOnItemClickListener 方法
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }


    public void addData(List<OrderListQo> list) {
        this.orderList.addAll(list);
        notifyDataSetChanged();
    }

    public void clearData() {
        this.orderList.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.activity_item_repayment, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderListQo order = orderList.get(position);
        holder.bind(order, listener);
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    // ViewHolder 类
    static class OrderViewHolder extends RecyclerView.ViewHolder {

        private final Context context;
        private TextView tvDueInterest, tvDueDay, tvDueNext;       // 逾期
        private View  dueInterest, dueDay, dueNext;  // 逾期
        private TextView tvLoanAmountUnit; // 货币符号
        private TextView tvLoanAmount, tvDurationTitle;        // 贷款金额
        private TextView tvInterest;           // 利息
        private TextView tvTax;                // 税费
        private TextView tvReview;                // 审核费
        private TextView tvRepaymentAmount;    // 还款金额
        private TextView tvLoanDate;           // 放款日期
        private TextView tvRepaymentDate;      // 还款日期
        private TextView tvStatus;              // 状态显示
        private TextView tvOverdueDays;         // 逾期天数
        private View repayButton;                // 还款按钮
        private View itemView;                    // 整个item
        private CountDownTimer countDownTimer;
        private SharedPreferences prefs;
        private OrderListQo currentOrder;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            this.itemView = itemView;
            this.context = itemView.getContext();
            this.prefs = itemView.getContext().getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

            // 初始化所有视图
            dueNext = itemView.findViewById(R.id.due_next);
            tvDueNext = itemView.findViewById(R.id.tv_due_next);
            dueInterest = itemView.findViewById(R.id.due_interest);
            dueDay = itemView.findViewById(R.id.due_day);
            tvDueInterest = itemView.findViewById(R.id.tv_due_interest);
            tvDueDay = itemView.findViewById(R.id.tv_due_day);
            tvLoanAmount = itemView.findViewById(R.id.tv_duration);
            tvInterest = itemView.findViewById(R.id.tv_interest);
            tvTax = itemView.findViewById(R.id.tv_value);
            tvReview = itemView.findViewById(R.id.tv_review);
            tvRepaymentAmount = itemView.findViewById(R.id.iv_selected);
            tvLoanDate = itemView.findViewById(R.id.tv_loan_date);
            tvRepaymentDate = itemView.findViewById(R.id.tv_paymentTime);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvOverdueDays = itemView.findViewById(R.id.tv_overdue_days);
            repayButton = itemView.findViewById(R.id.repay_button);
            tvDurationTitle = itemView.findViewById(R.id.tv_duration_title);
        }

        void bind(final OrderListQo order, final OnItemClickListener listener) {
            this.currentOrder = order;
            // 货币后缀
            tvLoanAmountUnit = itemView.findViewById(R.id.tv_loan_amount_unit);
            tvLoanAmountUnit.setText(AppConfig.CURRENCY_CODE);
            // 1. 设置贷款金额
            String loanAmountStr = String.format(Locale.getDefault(), "%.2f", order.getAmountDue());
            tvLoanAmount.setText(loanAmountStr);

            // 2. 设置利息
            String interestStr = String.format(Locale.getDefault(), AppConfig.CURRENCY_SYMBOL + "%.2f", order.getAudit());
            tvInterest.setText(interestStr);

            // 3. 设置税费
            String taxStr = String.format(Locale.getDefault(), AppConfig.CURRENCY_SYMBOL + "%.2f", order.getTax());
            tvTax.setText(taxStr);

            // 4. 设置审核费
            String reviewStr = String.format(Locale.getDefault(), AppConfig.CURRENCY_SYMBOL + "%.2f", order.getInterest());
            tvReview.setText(reviewStr);

            // 逾期利息
            if (order.getStatus() == 4 || order.getStatus() == 5 || order.getStatus() == 6 || order.getStatus() == 7) {
                dueInterest.setVisibility(View.VISIBLE);
                dueDay.setVisibility(View.VISIBLE);
                String dueInterestStr = String.format(Locale.getDefault(), "%.2f%%", order.getOverdueInterest() * 10000 / 100);
                tvDueInterest.setText(dueInterestStr);
                tvDueDay.setText( context.getString(R.string.overdue_days_format, Integer.parseInt(order.getOverdueDay())));

                if (!(order.getStatus() == 4 || order.getStatus() == 5 || order.getStatus() == 6)) {
                    dueNext.setVisibility(View.VISIBLE);
                    tvDueNext.setText(addTwoDaysToRepayTime(order.getRepayTime(), Integer.parseInt(order.getOverdueDay()) + 1));
                }
            }

            // 4. 设置还款金额
            String paymentStr = String.format(Locale.getDefault(), AppConfig.CURRENCY_SYMBOL + "%.2f", order.getLoanAmount());
            tvRepaymentAmount.setText(paymentStr);

            // 5. 设置日期
            if (order.getCreateTime() != null && !order.getCreateTime().isEmpty()) {
                tvLoanDate.setText(order.getCreateTime());
            } else {
                tvLoanDate.setText("--");
            }

            // 还款日期
            if (order.getRepayTime() != null && !order.getRepayTime().isEmpty()) {
                tvRepaymentDate.setText(order.getRepayTime());
            } else {
                tvRepaymentDate.setText("--");
            }

            // 6. 设置状态和倒计时
            setupStatusAndCountdown(order);

            // 7. 设置还款按钮
            setupRepayButton(order);

            // 8. 点击事件 - 整个item点击
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(order);
                }
            });

            // 9. 点击事件 - 还款按钮点击
//            if (repayButton != null) {
//                repayButton.setOnClickListener(v -> {
//                    if (listener != null) {
//                        listener.onRepayClick(order);
//                    }
//                });
//            }
        }
        public static String addTwoDaysToRepayTime(String repayTime,Integer day) {
            if (repayTime == null || repayTime.isEmpty()) {
                return repayTime;
            }

            try {
                // 解析时间
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                Date date = sdf.parse(repayTime);

                // 使用Calendar加2天
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(date);
                calendar.add(Calendar.DAY_OF_MONTH, day);

                // 格式化返回
                return sdf.format(calendar.getTime());
            } catch (Exception e) {
                e.printStackTrace();
                return repayTime;
            }
        }
        private void setupStatusAndCountdown(OrderListQo order) {
            tvStatus.setVisibility(View.VISIBLE);

            // 取消之前的倒计时
            if (countDownTimer != null) {
                countDownTimer.cancel();
                countDownTimer = null;
            }
            System.out.println("ssszzzz" + order.getStatus());
            switch (order.getStatus()) {
                case 0:
                case 1:
                    // 放款中状态 - 显示倒计时
                    tvStatus.setBackgroundResource(R.drawable.repayment_btn2);
                    tvStatus.setTextColor(0xFFB40134);
                    startCountDownForOrder();
                    tvDurationTitle.setText(R.string.loan_disbursed_amount);
                    String loanAmountStr = String.format(Locale.getDefault(), "%.2f", order.getLoanAmount());
                    tvLoanAmount.setText(loanAmountStr);
                    break;
                case 8:
                    if (order.getIsResubmit() == 0) {
                        tvStatus.setBackgroundResource(R.drawable.repayment_btn2);
                        tvStatus.setTextColor(0xFFB40134);
                        startCountDownForOrder();
                        tvDurationTitle.setText(R.string.loan_disbursed_amount);
                        String loanAmountStrs = String.format(Locale.getDefault(), "%.2f", order.getLoanAmount());
                        tvLoanAmount.setText(loanAmountStrs);
                    }
                    break;
                case 2:
                    // 待还款状态 - 显示剩余天数
                    long days = calculateDaysRemaining(order.getRepayTime());
                    if (days == 0) {
                        tvStatus.setText(R.string.due_today);
                        tvStatus.setBackgroundResource(R.drawable.repayment_btn0);
                        tvStatus.setTextColor(0xFF1C7A4D);
                    } else if (days > 0) {
                        tvStatus.setText(context.getString(R.string.overdue_days_format,
                                Integer.parseInt(order.getOverdueDay())));
                        tvStatus.setBackgroundResource(R.drawable.repayment_btn0);
                        tvStatus.setTextColor(0xFF1C7A4D);
                    } else {
                        tvStatus.setText(R.string.overdue_status);
                        tvStatus.setBackgroundResource(R.drawable.repayment_btn2);
                        tvStatus.setTextColor(0xFFB40134);
                    }
                    break;

                case 7:
                    // 逾期状态
                    tvStatus.setText(R.string.overdue);
                    tvStatus.setBackgroundResource(R.drawable.repayment_btn2);
                    tvStatus.setTextColor(0xFFB40134);
                    break;

                default:
                    tvStatus.setVisibility(View.GONE);
                    break;
            }

            tvOverdueDays.setVisibility(View.GONE);
        }

        private void setupRepayButton(OrderListQo order) {
            if (repayButton == null) return;
            repayButton.setVisibility(View.VISIBLE);

            TextView btnText = (TextView) repayButton;
            switch (order.getStatus()) {
                case 0:
                case 1:
                    btnText.setText(R.string.lending_status);
                    btnText.setBackgroundResource(R.drawable.repayment_btn2);
                    btnText.setTextColor(0xFFB40134);
                    break;
                case 8:
                    if (order.getIsResubmit() == 0) {
                        btnText.setText(R.string.lending_status);
                        btnText.setBackgroundResource(R.drawable.repayment_btn2);
                        btnText.setTextColor(0xFFB40134);
                    } else {
                        btnText.setText(R.string.information_error);
                        btnText.setBackgroundResource(R.drawable.repayment_btn2);
                        btnText.setTextColor(0xFFB40134);
                    }
                    break;
                case 2:
                case 7:
                    btnText.setText(R.string.repay);
                    btnText.setBackgroundResource(R.drawable.repayment_btn1);
                    btnText.setTextColor(0xFFFFFFFF);
                    break;

                case 3:
                case 4:
                case 5:
                case 6:
                    btnText.setText(R.string.settled_status);
                    btnText.setBackgroundResource(R.drawable.repayment_btn0);
                    btnText.setTextColor(0xFF016839);
                    break;
                case 9:
                    // 逾期状态
                    btnText.setText(R.string.order_cancelled);
                    btnText.setBackgroundResource(R.drawable.repayment_btn2);
                    btnText.setTextColor(0xFFB40134);
                    break;
                case 10:
                    // 逾期状态
                    btnText.setText(R.string.order_rejected);
                    btnText.setBackgroundResource(R.drawable.repayment_btn2);
                    btnText.setTextColor(0xFFB40134);
                    break;
                default:
                    repayButton.setVisibility(View.GONE);
                    break;
            }
        }

        /**
         * 开始倒计时（从缓存读取时长），归零后自动重置
         */
        private void startCountDownForOrder() {
            // 从缓存获取倒计时值
            long countdownValue = prefs.getLong(KEY_COUNTDOWN_VALUE, DEFAULT_COUNTDOWN);

            // 检查是否有保存的剩余时间（用于恢复）
            long savedRemaining = getSavedRemainingTime(getAdapterPosition());

            System.out.println("savedRemaining-------"+savedRemaining);

            long startValue = savedRemaining > 0 ? savedRemaining : countdownValue;

            countDownTimer = new CountDownTimer(startValue, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {

                    int totalSeconds = (int) (millisUntilFinished / 1000);
                    int minutes = totalSeconds / 60;
                    int seconds = totalSeconds % 60;

                    String str = seconds < 10 ? "0" + seconds : seconds + "";
                    String minutesStr = minutes < 10 ? "0" + minutes : minutes + "";

                    if (minutes > 0) {
                        tvStatus.setText(minutesStr + context.getString(R.string.divide) + str + context.getString(R.string.second));
                    } else {
                        tvStatus.setText(str + context.getString(R.string.second));
                    }

                    // 保存当前剩余时间
                    saveRemainingTime(getAdapterPosition(), millisUntilFinished);
                }

                @Override
                public void onFinish() {
                    // 倒计时结束，自动重置为30分钟重新开始
                    resetCountdown();
                }
            }.start();
        }

        /**
         * 重置倒计时（归零后重新开始）
         */
        public void resetCountdown() {
            // 获取缓存的倒计时值
            long countdownValue = prefs.getLong(KEY_COUNTDOWN_VALUE, DEFAULT_COUNTDOWN);

            // 清除保存的剩余时间
            clearSavedRemainingTime(getAdapterPosition());

            // 重新开始倒计时
            if (countDownTimer != null) {
                countDownTimer.cancel();
            }

            countDownTimer = new CountDownTimer(countdownValue, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    int totalSeconds = (int) (millisUntilFinished / 1000);
                    int minutes = totalSeconds / 60;
                    int seconds = totalSeconds % 60;
                    if (minutes > 0) {
                        tvStatus.setText(minutes + context.getString(R.string.divide) + seconds + context.getString(R.string.second));
                    } else {
                        tvStatus.setText(seconds + context.getString(R.string.second));
                    }
                    // 保存当前剩余时间
                    saveRemainingTime(getAdapterPosition(), millisUntilFinished);
                }

                @Override
                public void onFinish() {
                    // 再次重置，形成循环
                    resetCountdown();
                }
            }.start();
        }

        /**
         * 保存当前item的剩余时间
         */
        private void saveRemainingTime(int position, long remainingTime) {
            if (position < 0) return;
            prefs.edit().putLong("remaining_" + position, remainingTime).apply();
        }

        /**
         * 获取保存的剩余时间
         */
        private long getSavedRemainingTime(int position) {
            if (position < 0) return 0;
            return prefs.getLong("remaining_" + position, 0);
        }

        /**
         * 清除保存的剩余时间
         */
        private void clearSavedRemainingTime(int position) {
            if (position < 0) return;
            prefs.edit().remove("remaining_" + position).apply();
        }

        /**
         * 计算剩余天数
         */
        public static long calculateDaysRemaining(String targetTimeStr) {
            if (targetTimeStr == null || targetTimeStr.isEmpty()) return 0;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    LocalDateTime targetTime = LocalDateTime.parse(targetTimeStr, formatter);
                    LocalDateTime now = LocalDateTime.now();
                    return ChronoUnit.DAYS.between(now, targetTime);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return 0;
        }

        /**
         * 清理资源（在RecyclerView销毁时调用）
         */
        public void cleanup() {
            if (countDownTimer != null) {
                countDownTimer.cancel();
                countDownTimer = null;
            }
        }
    }

    /**
     * 清理所有ViewHolder的资源（在Fragment/Activity销毁时调用）
     */
    public void cleanupAll() {
        // 这个方法需要在外部调用，遍历RecyclerView的child来清理
    }
}