package com.pakistan.loan.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pakistan.loan.R;
import com.pakistan.loan.model.RepaymentItem;

import java.util.List;

public class RepaymentAdapter extends RecyclerView.Adapter<RepaymentAdapter.ViewHolder> {

    private List<RepaymentItem> dataList;

    public RepaymentAdapter(List<RepaymentItem> dataList) {
        this.dataList = dataList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_item_calculation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RepaymentItem item = dataList.get(position);

        holder.tvPeriod.setText(String.valueOf(item.getPeriod()));
        holder.tvTotal.setText(item.getTotalAmount());
        holder.tvPrincipal.setText(item.getPrincipal());
        holder.tvInterest.setText(item.getInterest());

        // 奇偶行交替颜色
        if (position % 2 == 0) {
            holder.itemView.setBackgroundColor(0xFFF5F5F5);
        } else {
            holder.itemView.setBackgroundColor(0xFFFFFFFF);
        }
    }

    @Override
    public int getItemCount() {
        return dataList == null ? 0 : dataList.size();
    }
    public void clearData() {
        if (dataList != null) {
            dataList.clear();
            notifyDataSetChanged();
        }
    }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPeriod, tvTotal, tvPrincipal, tvInterest;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPeriod = itemView.findViewById(R.id.tv_period);
            tvTotal = itemView.findViewById(R.id.tv_total);
            tvPrincipal = itemView.findViewById(R.id.tv_principal);
            tvInterest = itemView.findViewById(R.id.tv_interest);
        }
    }
}
