package com.vtvgotv.kitkat.ui;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.vtvgotv.kitkat.R;
import com.vtvgotv.kitkat.model.Channel;
import java.util.ArrayList;
import java.util.List;

public class ChannelAdapter extends RecyclerView.Adapter<ChannelAdapter.ViewHolder> {

    public interface OnChannelActionListener {
        void onChannelClicked(Channel channel, int position);
        void onChannelFocused(Channel channel);
    }

    private List<Channel> channels = new ArrayList<>();
    private final OnChannelActionListener listener;

    public ChannelAdapter(OnChannelActionListener listener) {
        this.listener = listener;
    }

    public void setChannels(List<Channel> newChannels) {
        this.channels = newChannels != null ? newChannels : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_channel_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Channel channel = channels.get(position);
        Context ctx = holder.itemView.getContext();
        boolean reduceMotion = ctx.getSharedPreferences("vtvgo_lite_prefs", Context.MODE_PRIVATE)
                .getBoolean("reduce_motion", false);

        holder.tvName.setText(channel.name);
        holder.ivLogo.animate().cancel();

        if (channel.logoUrl != null && !channel.logoUrl.isEmpty()) {
            holder.logoLoading.setVisibility(View.VISIBLE);
            holder.ivLogo.setVisibility(View.VISIBLE);
            holder.ivLogo.setAlpha(0f);
            holder.tvName.setVisibility(View.GONE);

            Glide.with(ctx)
                    .load(channel.logoUrl)
                    .override(220, 100)
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                            holder.logoLoading.setVisibility(View.GONE);
                            holder.ivLogo.setVisibility(View.GONE);
                            holder.tvName.setVisibility(View.VISIBLE);
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                            holder.logoLoading.setVisibility(View.GONE);
                            holder.ivLogo.setVisibility(View.VISIBLE);
                            holder.tvName.setVisibility(View.GONE);
                            if (reduceMotion) {
                                holder.ivLogo.setAlpha(1f);
                            } else {
                                holder.ivLogo.animate().alpha(1f).setDuration(180).start();
                            }
                            return false;
                        }
                    })
                    .into(holder.ivLogo);
        } else {
            holder.logoLoading.setVisibility(View.GONE);
            holder.ivLogo.setVisibility(View.GONE);
            holder.tvName.setVisibility(View.VISIBLE);
        }

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onChannelClicked(channels.get(pos), pos);
            }
        });

        holder.itemView.setOnFocusChangeListener((v, hasFocus) -> {
            if (reduceMotion) {
                v.setScaleX(hasFocus ? 1.06f : 1.0f);
                v.setScaleY(hasFocus ? 1.06f : 1.0f);
            } else {
                v.animate().scaleX(hasFocus ? 1.06f : 1.0f).scaleY(hasFocus ? 1.06f : 1.0f).setDuration(120).start();
            }
            if (hasFocus && listener != null) {
                listener.onChannelFocused(channel);
            }
        });
    }

    @Override
    public void onViewRecycled(@NonNull ViewHolder holder) {
        super.onViewRecycled(holder);
        Glide.with(holder.itemView.getContext()).clear(holder.ivLogo);
    }

    @Override
    public int getItemCount() {
        return channels.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final View logoLoading;
        final ImageView ivLogo;
        final TextView tvName;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            logoLoading = itemView.findViewById(R.id.logoLoading);
            ivLogo = itemView.findViewById(R.id.ivChannelLogo);
            tvName = itemView.findViewById(R.id.tvChannelName);
        }
    }
}
