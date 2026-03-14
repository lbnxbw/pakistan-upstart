package com.pakistan.loan.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pakistan.loan.R;
import com.pakistan.loan.model.OrderListQo;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private Context context;
    private List<OrderListQo> orderList;
    private OnItemClickListener listener;  // 添加监听器变量

    // 订单状态常量
    private static final int STATUS_PENDING = 0;      // 待处理
    private static final int STATUS_APPROVED = 1;     // 已批准
    private static final int STATUS_REPAYING = 2;     // 还款中
    private static final int STATUS_COMPLETED = 3;    // 已完成
    private static final int STATUS_OVERDUE = 4;      // 已逾期
    private static final int STATUS_REJECTED = 5;     // 已拒绝

    // 定义点击事件接口
    public interface OnItemClickListener {
        void onItemClick(OrderListQo order);
        void onRepayClick(OrderListQo order);
    }

    // 构造函数
    public OrderAdapter(Context context, List<OrderListQo> orderList) {
        this.context = context;
        this.orderList = orderList != null ? orderList : new ArrayList<>();
    }

    // 添加 setOnItemClickListener 方法
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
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

    // 更新数据
    public void updateData(List<OrderListQo> newList) {
        this.orderList.clear();
        if (newList != null) {
            this.orderList.addAll(newList);
        }
        notifyDataSetChanged();
    }

    // 添加更多数据（用于分页）
    public void addData(List<OrderListQo> newList) {
        if (newList != null) {
            int startPos = orderList.size();
            this.orderList.addAll(newList);
            notifyItemRangeInserted(startPos, newList.size());
        }
    }

    // 清除数据
    public void clearData() {
        this.orderList.clear();
        notifyDataSetChanged();
    }

    // ViewHolder 类
    static class OrderViewHolder extends RecyclerView.ViewHolder {

        private TextView tvLoanAmount;        // 贷款金额 (loanAmount)
        private TextView tvLoanAmountUnit;     // 金额单位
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
            tvLoanAmountUnit = itemView.findViewById(R.id.tv_loan_amount_unit);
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
            System.out.println("zzzzzzzzzllll" + order);
            // 1. 设置贷款金额
            String loanAmountStr = String.format(Locale.getDefault(), "%.0f", order.getLoanAmount());
            tvLoanAmount.setText(loanAmountStr);

            // 2. 设置利息
            String interestStr = String.format(Locale.getDefault(), "Rs.%.2f%", order.getInterest());
            tvInterest.setText(interestStr);

            // 3. 设置税费
            String taxStr = String.format(Locale.getDefault(), "Rs.%.2f%", order.getTax());
            tvTax.setText(taxStr);

            // 4. 设置还款金额
            String paymentStr = String.format(Locale.getDefault(), "Rs. %.2f", order.getSettlementAmount());
            tvRepaymentAmount.setText(paymentStr);

            // 5. 设置日期
            if (order.getCreateTime() != null && !order.getCreateTime().isEmpty()) {
                tvLoanDate.setText(formatDate(order.getCreateTime()));
            } else {
                tvLoanDate.setText("--");
            }

            if (order.getPaymentTime() != null && !order.getPaymentTime().isEmpty()) {
                tvRepaymentDate.setText(formatDate(order.getPaymentTime()));
            } else if (order.getOverdueTime() != null && !order.getOverdueTime().isEmpty()) {
                tvRepaymentDate.setText(formatDate(order.getOverdueTime()));
            } else {
                tvRepaymentDate.setText("--");
            }

            // 6. 设置状态
            setupStatusDisplay(order);

            // 7. 设置逾期天数
            if (order.getOverdueDay() > 0) {
                tvOverdueDays.setVisibility(View.VISIBLE);
                tvOverdueDays.setText("逾期 " + order.getOverdueDay() + " 天");
                tvOverdueDays.setTextColor(0xFFFF0000);
            } else {
                tvOverdueDays.setVisibility(View.GONE);
            }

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

            switch (order.getStatus()) {
                case STATUS_PENDING:
                    statusText = "待审核";
                    statusColor = 0xFFFFA500; // 橙色
                    break;
                case STATUS_APPROVED:
                    statusText = "已批准";
                    statusColor = 0xFF1C7A4D; // 绿色
                    break;
                case STATUS_REPAYING:
                    statusText = "还款中";
                    statusColor = 0xFF1C7A4D; // 绿色
                    break;
                case STATUS_COMPLETED:
                    statusText = "已完成";
                    statusColor = 0xFF808080; // 灰色
                    break;
                case STATUS_OVERDUE:
                    statusText = "已逾期";
                    statusColor = 0xFFFF0000; // 红色
                    break;
                case STATUS_REJECTED:
                    statusText = "已拒绝";
                    statusColor = 0xFFFF0000; // 红色
                    break;
                default:
                    statusText = "未知";
                    statusColor = 0xFF808080; // 灰色
                    break;
            }

            tvStatus.setText(statusText);
            tvStatus.setTextColor(statusColor);

            // 设置背景（可选）
            if (order.getStatus() == STATUS_OVERDUE) {
                tvStatus.setBackgroundResource(R.drawable.daysremaining); // 使用原有的背景
            }
        }

        private void setupRepayButton(OrderListQo order) {
            if (repayButton == null) return;

            // 只有特定状态显示还款按钮
            if (order.getStatus() == STATUS_APPROVED ||
                    order.getStatus() == STATUS_REPAYING ||
                    order.getStatus() == STATUS_OVERDUE) {
                repayButton.setVisibility(View.VISIBLE);

                // 逾期时改变按钮文字
                if (order.getStatus() == STATUS_OVERDUE) {
                    ((TextView) repayButton).setText("逾期还款");
                } else {
                    ((TextView) repayButton).setText("还款");
                }
            } else {
                repayButton.setVisibility(View.GONE);
            }
        }

        private String formatDate(String dateTimeStr) {
            try {
                // 尝试多种日期格式
                String[] patterns = {
                        "yyyy-MM-dd HH:mm:ss",
                        "yyyy-MM-dd",
                        "dd-MM-yyyy",
                        "yyyy/MM/dd"
                };

                for (String pattern : patterns) {
                    try {
                        SimpleDateFormat originalFormat = new SimpleDateFormat(pattern, Locale.getDefault());
                        Date date = originalFormat.parse(dateTimeStr);
                        SimpleDateFormat targetFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                        return targetFormat.format(date);
                    } catch (Exception e) {
                        // 继续尝试下一个格式
                    }
                }

                // 如果都失败，返回原字符串的前10个字符
                return dateTimeStr.length() > 10 ? dateTimeStr.substring(0, 10) : dateTimeStr;
            } catch (Exception e) {
                e.printStackTrace();
                return dateTimeStr;
            }
        }
    }
}