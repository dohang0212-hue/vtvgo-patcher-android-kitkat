package com.vtvgotv.kitkat.ui;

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
        holder.tvName.setText(channel.name);

        if (channel.logoUrl != null && !channel.logoUrl.isEmpty()) {
            holder.ivLogo.setVisibility(View.VISIBLE);
            holder.tvName.setVisibility(View.GONE);
            Glide.with(holder.itemView.getContext())
                    .load(channel.logoUrl)
                    .override(220, 100)
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                            holder.ivLogo.setVisibility(View.GONE);
                            holder.tvName.setVisibility(View.VISIBLE);
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                            holder.ivLogo.setVisibility(View.VISIBLE);
                            holder.tvName.setVisibility(View.GONE);
                            return false;
                        }
                    })
                    .into(holder.ivLogo);
        } else {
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
            v.animate().scaleX(hasFocus ? 1.06f : 1.0f).scaleY(hasFocus ? 1.06f : 1.0f).setDuration(120).start();
            if (hasFocus && listener != null) {
                listener.onChannelFocused(channel);
            }
        });
    }

    @Override
    public int getItemCount() {
        return channels.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivLogo;
        final TextView tvName;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivLogo = itemView.findViewById(R.id.ivChannelLogo);
            tvName = itemView.findViewById(R.id.tvChannelName);
        }
    }
}
