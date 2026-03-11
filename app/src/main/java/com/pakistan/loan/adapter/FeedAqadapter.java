package com.pakistan.loan.adapter;

import android.animation.ValueAnimator;
import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pakistan.loan.R;
import com.pakistan.loan.model.FeedAqItem;

import java.util.List;

public class FeedAqadapter extends RecyclerView.Adapter<FeedAqadapter.ViewHolder> {

    private List<FeedAqItem> dataList;
    private OnItemClickListener listener;
    private int[] itemHeights;
    private ValueAnimator currentAnimator;

    public FeedAqadapter(List<FeedAqItem> dataList, OnItemClickListener listener) {
        this.dataList = dataList;
        this.listener = listener;
        this.itemHeights = new int[dataList.size()];
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_feed_aq, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FeedAqItem item = dataList.get(position);

        holder.tvTitle.setText(item.getTitle());
        holder.tvContent.setText(item.getContent());

        // 测量并缓存高度
        if (itemHeights[position] == 0) {
            measureContentHeight(holder, position);
        }

        // 重置状态（不带动画）
        resetViewState(holder, item.isExpanded());

        // 清除之前的点击监听
        holder.titleContainer.setOnClickListener(null);

        // 设置新的点击监听
        holder.titleContainer.setOnClickListener(v -> {
            if (holder.isLocked) return;
            holder.isLocked = true;
            v.postDelayed(() -> holder.isLocked = false, 500);

            // 取消正在进行的动画
            if (holder.currentAnimator != null && holder.currentAnimator.isRunning()) {
                holder.currentAnimator.cancel();
            }

            boolean newState = !item.isExpanded();
            item.setExpanded(newState);

            if (newState) {
                expandItem(holder, position);
            } else {
                collapseItem(holder);
            }

            if (listener != null) {
                listener.onItemClick(position, item);
            }
        });
    }

    /**
     * 测量内容高度
     */
    private void measureContentHeight(ViewHolder holder, int position) {
        holder.contentLayout.post(() -> {
            if (holder.getAdapterPosition() == position) {
                holder.contentLayout.measure(
                        View.MeasureSpec.makeMeasureSpec(holder.itemView.getWidth(), View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                );
                int height = holder.contentLayout.getMeasuredHeight();
                itemHeights[position] = height > 0 ? height : dpToPx(200);
            }
        });
    }

    /**
     * 重置视图状态
     */
    private void resetViewState(ViewHolder holder, boolean expanded) {
        if (expanded) {
            holder.ivArrow.setRotation(180);
            holder.contentLayout.setVisibility(View.VISIBLE);
            holder.contentLayout.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
            holder.contentLayout.setAlpha(1f);
        } else {
            holder.ivArrow.setRotation(0);
            holder.contentLayout.setVisibility(View.GONE);
            holder.contentLayout.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
            holder.contentLayout.setAlpha(1f);
        }
        holder.contentLayout.requestLayout();
    }

    /**
     * 展开项 - 修复lambda变量问题
     */
    private void expandItem(ViewHolder holder, int position) {
        int targetHeight = itemHeights[position];
        if (targetHeight <= 0) {
            targetHeight = dpToPx(200);
        }

        // 保存targetHeight的副本，因为要在lambda中使用
        final int finalTargetHeight = targetHeight;

        // 确保内容可见并设置初始状态
        holder.contentLayout.setVisibility(View.VISIBLE);
        holder.contentLayout.getLayoutParams().height = 1;
        holder.contentLayout.setAlpha(0f);
        holder.contentLayout.requestLayout();

        // 箭头旋转
        holder.ivArrow.animate()
                .rotation(180)
                .setDuration(250)
                .start();

        // 高度动画
        ValueAnimator animator = ValueAnimator.ofInt(1, finalTargetHeight);
        animator.setDuration(250);
        animator.setInterpolator(new DecelerateInterpolator());

        animator.addUpdateListener(animation -> {
            int value = (int) animation.getAnimatedValue();
            ViewGroup.LayoutParams params = holder.contentLayout.getLayoutParams();
            params.height = value;
            holder.contentLayout.setLayoutParams(params);

            // 使用finalTargetHeight计算透明度
            float alpha = (float) value / finalTargetHeight;
            holder.contentLayout.setAlpha(alpha);
        });

        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                ViewGroup.LayoutParams params = holder.contentLayout.getLayoutParams();
                params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                holder.contentLayout.setLayoutParams(params);
                holder.contentLayout.setAlpha(1f);
                holder.currentAnimator = null;
            }
        });

        holder.currentAnimator = animator;
        animator.start();
    }

    /**
     * 收起项 - 修复lambda变量问题
     */
    private void collapseItem(ViewHolder holder) {
        int startHeight = holder.contentLayout.getHeight();

        if (startHeight <= 0 || holder.contentLayout.getVisibility() != View.VISIBLE) {
            holder.contentLayout.setVisibility(View.GONE);
            holder.contentLayout.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
            holder.contentLayout.setAlpha(1f);
            holder.contentLayout.requestLayout();
            return;
        }

        // 保存startHeight的副本
        final int finalStartHeight = startHeight;

        // 箭头旋转
        holder.ivArrow.animate()
                .rotation(0)
                .setDuration(200)
                .start();

        // 高度动画
        ValueAnimator animator = ValueAnimator.ofInt(finalStartHeight, 0);
        animator.setDuration(200);
        animator.setInterpolator(new LinearInterpolator());

        animator.addUpdateListener(animation -> {
            int value = (int) animation.getAnimatedValue();
            ViewGroup.LayoutParams params = holder.contentLayout.getLayoutParams();
            params.height = value;
            holder.contentLayout.setLayoutParams(params);

            // 使用finalStartHeight计算透明度
            float alpha = finalStartHeight > 0 ? (float) value / finalStartHeight : 0;
            holder.contentLayout.setAlpha(alpha);
        });

        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                holder.contentLayout.setVisibility(View.GONE);

                ViewGroup.LayoutParams params = holder.contentLayout.getLayoutParams();
                params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                holder.contentLayout.setLayoutParams(params);

                holder.contentLayout.setAlpha(1f);
                holder.contentLayout.requestLayout();
                holder.currentAnimator = null;
            }
        });

        holder.currentAnimator = animator;
        animator.start();
    }

    private int dpToPx(int dp) {
        return (int) (dp * Resources.getSystem().getDisplayMetrics().density);
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        RelativeLayout titleContainer;
        LinearLayout contentLayout;
        TextView tvTitle, tvContent;
        ImageView ivArrow;
        boolean isLocked;
        ValueAnimator currentAnimator;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            titleContainer = itemView.findViewById(R.id.title_container);
            contentLayout = itemView.findViewById(R.id.contentLayout);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvContent = itemView.findViewById(R.id.tv_content);
            ivArrow = itemView.findViewById(R.id.iv_arrow);
            isLocked = false;
            currentAnimator = null;
        }
    }

    public interface OnItemClickListener {
        void onItemClick(int position, FeedAqItem item);
    }
}