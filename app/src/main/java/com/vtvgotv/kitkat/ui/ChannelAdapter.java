package com.vtvgotv.kitkat.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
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
        holder.tvProgram.setText(channel.currentProgram);

        if (channel.logoUrl != null && !channel.logoUrl.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(channel.logoUrl)
                    .override(320, 180)
                    .placeholder(R.drawable.ic_tv_placeholder)
                    .into(holder.ivLogo);
        } else {
            holder.ivLogo.setImageResource(R.drawable.ic_tv_placeholder);
        }

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onChannelClicked(channels.get(pos), pos);
            }
        });

        holder.itemView.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                v.animate().scaleX(1.05f).scaleY(1.05f).setDuration(120).start();
                listener.onChannelFocused(channel);
            } else {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start();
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
        final TextView tvProgram;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivLogo = itemView.findViewById(R.id.ivChannelLogo);
            tvName = itemView.findViewById(R.id.tvChannelName);
            tvProgram = itemView.findViewById(R.id.tvChannelProgram);
        }
    }
}
