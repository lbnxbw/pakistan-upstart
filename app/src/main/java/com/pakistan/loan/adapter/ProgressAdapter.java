package com.pakistan.loan.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pakistan.loan.R;

import java.util.ArrayList;
import java.util.List;

// ProgressAdapter.java
public class ProgressAdapter extends RecyclerView.Adapter<ProgressAdapter.ViewHolder> {

    private Context context;
    private List<ProgressItem> progressList;
    private OnItemClickListener listener;

    // ========== 数据模型内部类 ==========
    public static class ProgressItem {
        private String progressText;  // 进度文本
        private boolean isAchieved;   // 是否已完成
        private String iconType;      // 图标类型 (achieved/lock)

        public ProgressItem(String progressText, boolean isAchieved, String iconType) {
            this.progressText = progressText;
            this.isAchieved = isAchieved;
            this.iconType = iconType;
        }

        // 简化构造方法
        public ProgressItem(String progressText, boolean isAchieved) {
            this(progressText, isAchieved, isAchieved ? "achieved" : "lock");
        }

        // Getter 和 Setter
        public String getProgressText() {
            return progressText;
        }

        public void setProgressText(String progressText) {
            this.progressText = progressText;
        }

        public boolean isAchieved() {
            return isAchieved;
        }

        public void setAchieved(boolean achieved) {
            isAchieved = achieved;
        }

        public String getIconType() {
            return iconType;
        }

        public void setIconType(String iconType) {
            this.iconType = iconType;
        }
    }

    // ========== Adapter 构造方法 ==========
    public ProgressAdapter(Context context, List<ProgressItem> progressList) {
        this.context = context;
        this.progressList = progressList == null ? new ArrayList<>() : progressList;
    }

    public ProgressAdapter(Context context) {
        this(context, new ArrayList<>());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_progress, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProgressItem item = progressList.get(position);

        // 设置进度文本
        if (item.getProgressText() != null && !item.getProgressText().isEmpty()) {
            holder.progressText.setText(item.getProgressText());
        } else {
            holder.progressText.setText("");
        }

        // 根据是否完成设置图标
        if (item.isAchieved()) {
            holder.greenIcon.setImageResource(R.drawable.ic_achieved);
            holder.greenBar.setVisibility(View.VISIBLE);
        } else {
            holder.greenIcon.setImageResource(R.drawable.ic_barlock);
            holder.greenBar.setVisibility(View.GONE);
        }
        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position, item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return progressList == null ? 0 : progressList.size();
    }

    // ========== 数据操作方法 ==========

    // 更新全部数据
    public void updateData(List<ProgressItem> newList) {
        this.progressList = newList;
        notifyDataSetChanged();
    }

    // 添加数据
    public void addItem(ProgressItem item) {
        if (progressList == null) {
            progressList = new ArrayList<>();
        }
        progressList.add(item);
        notifyItemInserted(progressList.size() - 1);
    }

    // 在指定位置添加数据
    public void addItem(int position, ProgressItem item) {
        if (progressList == null) {
            progressList = new ArrayList<>();
        }
        progressList.add(position, item);
        notifyItemInserted(position);
    }

    // 删除数据
    public void removeItem(int position) {
        if (progressList != null && position < progressList.size()) {
            progressList.remove(position);
            notifyItemRemoved(position);
        }
    }

    // 更新单个数据
    public void updateItem(int position, ProgressItem newItem) {
        if (progressList != null && position < progressList.size()) {
            progressList.set(position, newItem);
            notifyItemChanged(position);
        }
    }

    // 获取数据
    public ProgressItem getItem(int position) {
        if (progressList != null && position < progressList.size()) {
            return progressList.get(position);
        }
        return null;
    }

    // 获取所有数据
    public List<ProgressItem> getDataList() {
        return progressList;
    }

    // 清空数据
    public void clearData() {
        if (progressList != null) {
            progressList.clear();
            notifyDataSetChanged();
        }
    }

    // ========== ViewHolder 内部类 ==========
    public static class ViewHolder extends RecyclerView.ViewHolder {
        View greenBar;
        ImageView greenIcon;
        TextView progressText;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            greenBar = itemView.findViewById(R.id.green_bar4);
            greenIcon = itemView.findViewById(R.id.green_icon4);
            progressText = itemView.findViewById(R.id.progress4);
        }
    }

    // ========== 点击事件接口 ==========
    public interface OnItemClickListener {
        void onItemClick(int position, ProgressItem item);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }
}