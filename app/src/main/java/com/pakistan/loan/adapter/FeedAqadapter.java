package com.pakistan.loan.adapter;

import android.animation.ValueAnimator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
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

    public FeedAqadapter(List<FeedAqItem> dataList, OnItemClickListener listener) {
        this.dataList = dataList;
        this.listener = listener;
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

        // 设置标题和内容
        holder.tvTitle.setText(item.getTitle());
        holder.tvContent.setText(item.getContent());

        // 根据展开状态设置箭头旋转和内容显示
        if (item.isExpanded()) {
            holder.ivArrow.setRotation(180);
            expandContent(holder.contentLayout, holder.itemView);
        } else {
            holder.ivArrow.setRotation(0);
            collapseContent(holder.contentLayout);
        }

        // 标题栏点击事件
        holder.titleContainer.setOnClickListener(v -> {
            // 切换展开状态
            item.setExpanded(!item.isExpanded());

            // 带动画更新当前项
            notifyItemChanged(position);

            // 回调点击事件
            if (listener != null) {
                listener.onItemClick(position, item);
            }
        });
    }

    /**
     * 展开内容（带动画）
     */
    private void expandContent(final LinearLayout contentLayout, View itemView) {
        contentLayout.setVisibility(View.VISIBLE);

        // 测量内容高度
        contentLayout.measure(
                View.MeasureSpec.makeMeasureSpec(contentLayout.getWidth(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        );
        final int targetHeight = contentLayout.getMeasuredHeight();

        // 高度从0到目标值
        contentLayout.getLayoutParams().height = 0;
        contentLayout.setAlpha(0f);

        ValueAnimator heightAnimator = ValueAnimator.ofInt(0, targetHeight);
        heightAnimator.addUpdateListener(animation -> {
            contentLayout.getLayoutParams().height = (int) animation.getAnimatedValue();
            contentLayout.requestLayout();
        });

        ValueAnimator alphaAnimator = ValueAnimator.ofFloat(0f, 1f);
        alphaAnimator.addUpdateListener(animation -> {
            contentLayout.setAlpha((float) animation.getAnimatedValue());
        });

        android.animation.AnimatorSet animatorSet = new android.animation.AnimatorSet();
        animatorSet.playTogether(heightAnimator, alphaAnimator);
        animatorSet.setDuration(300);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
        animatorSet.start();
    }

    /**
     * 收起内容（带动画）
     */
    private void collapseContent(final LinearLayout contentLayout) {
        final int startHeight = contentLayout.getHeight();

        ValueAnimator heightAnimator = ValueAnimator.ofInt(startHeight, 0);
        heightAnimator.addUpdateListener(animation -> {
            contentLayout.getLayoutParams().height = (int) animation.getAnimatedValue();
            contentLayout.requestLayout();
        });

        ValueAnimator alphaAnimator = ValueAnimator.ofFloat(1f, 0f);
        alphaAnimator.addUpdateListener(animation -> {
            contentLayout.setAlpha((float) animation.getAnimatedValue());
        });

        heightAnimator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                contentLayout.setVisibility(View.GONE);
                contentLayout.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
                contentLayout.setAlpha(1f);
            }
        });

        android.animation.AnimatorSet animatorSet = new android.animation.AnimatorSet();
        animatorSet.playTogether(heightAnimator, alphaAnimator);
        animatorSet.setDuration(300);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
        animatorSet.start();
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

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            titleContainer = itemView.findViewById(R.id.title_container);
            contentLayout = itemView.findViewById(R.id.contentLayout);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvContent = itemView.findViewById(R.id.tv_content);
            ivArrow = itemView.findViewById(R.id.iv_arrow);
        }
    }

    public interface OnItemClickListener {
        void onItemClick(int position, FeedAqItem item);
    }
}