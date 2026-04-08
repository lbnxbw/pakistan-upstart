package com.pakistan.loan.adapter;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.pakistan.loan.R;
import com.pakistan.loan.model.FeedbackListQo;

import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.ViewHolder> {

    private List<FeedbackListQo> dataList;

    public MessageAdapter(List<FeedbackListQo> dataList) {
        this.dataList = dataList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.feed_message, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FeedbackListQo item = dataList.get(position);

        // 获取数据
        String message = item.getMessage() != null ? item.getMessage() : "";
        String replyContent = item.getReplyContent() != null ? item.getReplyContent() : "";
        String imageStr = item.getImage() != null ? item.getImage() : "";

        // 设置文本
        holder.tvMessage.setText(message);
        holder.tvReply.setText(replyContent);

        // 处理用户图片（逗号分隔，最多3张）
        if (!TextUtils.isEmpty(imageStr)) {
            String[] imageUrls = imageStr.split(",");
            int imageCount = Math.min(imageUrls.length, 3); // 最多3张

            holder.imageContainer.setVisibility(View.VISIBLE);
            holder.imageList.removeAllViews();

            Context context = holder.itemView.getContext();
            int size = dpToPx(context, 100);
            int margin = dpToPx(context, 8);

            for (int i = 0; i < imageCount; i++) {
                String url = imageUrls[i].trim();
                if (!TextUtils.isEmpty(url)) {
                    ImageView imageView = new ImageView(context);

                    // 设置布局参数
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
                    params.setMarginEnd(margin);
                    imageView.setLayoutParams(params);
                    imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

                    // 加载图片
                    Glide.with(context)
                            .load(url)
                            .placeholder(R.drawable.ic_image_placeholder)
                            .error(R.drawable.ic_image_error)
                            .into(imageView);

                    holder.imageList.addView(imageView);
                }
            }
        } else {
            holder.imageContainer.setVisibility(View.GONE);
        }
    }

    private int dpToPx(Context context, int dp) {
        return (int) (dp * context.getResources().getDisplayMetrics().density);
    }

    @Override
    public int getItemCount() {
        return dataList != null ? dataList.size() : 0;
    }

    public void updateData(List<FeedbackListQo> newData) {
        this.dataList = newData;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvReply;
        LinearLayout imageContainer, imageList;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tv_message);
            tvReply = itemView.findViewById(R.id.tv_reply);
            imageContainer = itemView.findViewById(R.id.image_container);
            imageList = itemView.findViewById(R.id.image_list);
        }
    }
}