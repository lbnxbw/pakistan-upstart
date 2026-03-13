package com.pakistan.loan.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pakistan.loan.R;
import com.pakistan.loan.model.LiveDurationModel;

import java.util.List;

public class LiveDurationAdapter extends RecyclerView.Adapter<LiveDurationAdapter.ViewHolder> {

    private List<LiveDurationModel> dataList;
    private OnItemClickListener listener;

    public LiveDurationAdapter(List<LiveDurationModel> dataList, OnItemClickListener listener) {
        this.dataList = dataList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // 这里就是循环创建列表项的地方
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_item_repayment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // 这里就是给每个列表项绑定数据的地方
        LiveDurationModel item = dataList.get(position);

        // 设置显示内容
        holder.tvDuration.setText(item.getDisplayText());
        holder.tvValue.setText(item.getSeconds() + "秒");

        // 设置选中状态
        holder.itemView.setSelected(item.isSelected());
        holder.ivSelected.setVisibility(item.isSelected() ? View.VISIBLE : View.GONE);

        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position, item);
            }
        });
    }

    @Override
    public int getItemCount() {
        // 返回列表项的数量，决定循环多少次
        return dataList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDuration, tvValue;
        ImageView ivSelected;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDuration = itemView.findViewById(R.id.tv_duration);
            tvValue = itemView.findViewById(R.id.tv_value);
            ivSelected = itemView.findViewById(R.id.iv_selected);
        }
    }

    public interface OnItemClickListener {
        void onItemClick(int position, LiveDurationModel item);
    }
}