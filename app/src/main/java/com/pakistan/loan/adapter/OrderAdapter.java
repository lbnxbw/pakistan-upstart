package com.pakistan.loan.adapter;

import android.content.Context;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pakistan.loan.R;
import com.pakistan.loan.model.OrderListQo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private Context context;
    private List<OrderListQo> orderList = new ArrayList<>();
    private OnItemClickListener listener;  // 添加监听器变量
    // 定义点击事件接口
    public interface OnItemClickListener {
        void onItemClick(OrderListQo order);
        void onRepayClick(OrderListQo order);
    }

    // 构造函数
    public OrderAdapter(Context context) {
        this.context = context;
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
        holder.bind(order, listener);  // 传递 listener 到 ViewHolder
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    // ViewHolder 类
    static class OrderViewHolder extends RecyclerView.ViewHolder {

        private TextView tvLoanAmount;        // 贷款金额 (loanAmount)
        private TextView tvInterest;           // 利息 (interest)
        private TextView tvTax;                // 税费 (tax)
        private TextView tvRepaymentAmount;    // 还款金额 (paymentAmount)
        private TextView tvLoanDate;           // 放款日期 (createTime)
        private TextView tvRepaymentDate;      // 还款日期 (paymentTime)
        private TextView tvStatus;              // 状态显示
        private TextView tvOverdueDays;         // 逾期天数
        private View repayButton;                // 还款按钮
        private View itemView;                    // 整个item

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            this.itemView = itemView;
            // 初始化所有视图
            tvLoanAmount = itemView.findViewById(R.id.tv_duration);
            tvInterest = itemView.findViewById(R.id.tv_interest);
            tvTax = itemView.findViewById(R.id.tv_value);
            tvRepaymentAmount = itemView.findViewById(R.id.iv_selected);
            tvLoanDate = itemView.findViewById(R.id.tv_loan_date);
            tvRepaymentDate = itemView.findViewById(R.id.tv_paymentTime);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvOverdueDays = itemView.findViewById(R.id.tv_overdue_days);
            repayButton = itemView.findViewById(R.id.repay_button);
        }
        void bind(final OrderListQo order, final OnItemClickListener listener) {
            // 1. 设置贷款金额
            String loanAmountStr = String.format(Locale.getDefault(), "%.0f", order.getLoanAmount());
            tvLoanAmount.setText(loanAmountStr);

            // 2. 设置利息
            String interestStr = String.format(Locale.getDefault(), "Rs.%.2f", order.getInterest());
            tvInterest.setText(interestStr);

            // 3. 设置税费
            String taxStr = String.format(Locale.getDefault(), "Rs.%.2f", order.getTax());
            tvTax.setText(taxStr);

            // 4. 设置还款金额
            String paymentStr = String.format(Locale.getDefault(), "Rs. %.2f", order.getSettlementAmount());
            tvRepaymentAmount.setText(paymentStr);

            // 5. 设置日期
            if (order.getCreateTime() != null && !order.getCreateTime().isEmpty()) {
                tvLoanDate.setText(order.getCreateTime());
            } else {
                tvLoanDate.setText("--");
            }

            if (order.getRepayTime() != null && !order.getRepayTime().isEmpty()) {
                tvRepaymentDate.setText(order.getRepayTime());
            } else {
                tvRepaymentDate.setText("--");
            }
            // 6. 设置状态
            setupStatusDisplay(order);

            // 7. 设置逾期天数
//            if (order.getOverdueDay() > 0) {
//                tvOverdueDays.setVisibility(View.VISIBLE);
//                tvOverdueDays.setText("逾期 " + order.getOverdueDay() + " 天");
//                tvOverdueDays.setTextColor(0xFFFF0000);
//            } else {
//
//            }
            tvOverdueDays.setVisibility(View.GONE);
            // 8. 设置还款按钮
            setupRepayButton(order);

            // 9. 点击事件 - 整个item点击
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(order);
                }
            });

            // 10. 点击事件 - 还款按钮点击
            if (repayButton != null) {
                repayButton.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onRepayClick(order);
                    }
                });
            }
        }

        private void setupStatusDisplay(OrderListQo order) {
            String statusText = "";
            int statusColor = 0xFF1C7A4D; // 默认绿色
            int statusBaCK = R.drawable.repayment_btn0;
            tvStatus.setVisibility(View.GONE);
            switch (order.getStatus()) {
                case 2:
                    long daysRemaining = calculateDaysRemaining(order.getRepayTime());
                    if (daysRemaining == 0) {
                        statusText = "今日到期";
                        statusBaCK = R.drawable.repayment_btn0;
                    } else {
                        statusText = "剩余" + daysRemaining + "天";
                        statusBaCK = R.drawable.repayment_btn0;
                    }
                    tvStatus.setVisibility(View.VISIBLE);
                    break;
                case 7:
                    statusColor = 0xFFB40134;
                    statusBaCK = R.drawable.repayment_btn2;
                    statusText = "逾期";
                    tvStatus.setVisibility(View.VISIBLE);
                    break;
            }
            tvStatus.setText(statusText);
            tvStatus.setTextColor(statusColor);
            tvStatus.setBackgroundResource(statusBaCK);
        }

        private void setupRepayButton(OrderListQo order) {
            if (repayButton == null) return;
            repayButton.setVisibility(View.VISIBLE);
           switch (order.getStatus()) {
                case 0:
                case 1:
                case 8:
                    ((TextView) repayButton).setText("放款中");
                    ((TextView) repayButton).setBackgroundResource(R.drawable.repayment_btn2);
                    ((TextView) repayButton).setTextColor(0XFFB40134);
                    break;
               case 2:
                   long daysRemaining = calculateDaysRemaining(order.getRepayTime());
                   if (daysRemaining == 0) {
                       ((TextView) repayButton).setText("还款");
                       ((TextView) repayButton).setBackgroundResource(R.drawable.repayment_btn1);
                   } else {
                       ((TextView) repayButton).setText("还款");
                       ((TextView) repayButton).setBackgroundResource(R.drawable.repayment_btn1);
                   }
                   break;
               case 3:
               case 4:
               case 5:
               case 6:
                   ((TextView) repayButton).setText("已结清");
                   ((TextView) repayButton).setBackgroundResource(R.drawable.repayment_btn0);
                   ((TextView) repayButton).setTextColor(0XFF016839);
                   break;
               case 7:
                   ((TextView) repayButton).setText("还款");
                   ((TextView) repayButton).setBackgroundResource(R.drawable.repayment_btn1);
                   break;
           }
        }
        public static long calculateDaysRemaining(String targetTimeStr) {
            // 定义时间格式
            DateTimeFormatter formatter = null;
            // 解析目标时间
            LocalDateTime targetTime = null;
            // 获取当前时间
            LocalDateTime now = null;
            // 计算天数差
            long daysRemaining = 0;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                targetTime = LocalDateTime.parse(targetTimeStr, formatter);
                now = LocalDateTime.now();
                daysRemaining = ChronoUnit.DAYS.between(now, targetTime);
            }
            return daysRemaining;
        }
    }
}