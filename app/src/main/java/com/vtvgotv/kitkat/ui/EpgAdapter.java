package com.vtvgotv.kitkat.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.vtvgotv.kitkat.R;
import com.vtvgotv.kitkat.model.Channel;
import java.util.ArrayList;
import java.util.List;

public class EpgAdapter extends RecyclerView.Adapter<EpgAdapter.ViewHolder> {

    public interface OnEpgClickListener {
        void onEpgChannelClicked(Channel channel, int position);
    }

    private List<Channel> channels = new ArrayList<>();
    private final OnEpgClickListener listener;

    public EpgAdapter(OnEpgClickListener listener) {
        this.listener = listener;
    }

    public void setChannels(List<Channel> list) {
        this.channels = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_epg_card, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Channel ch = channels.get(position);
        holder.tvChannel.setText(ch.name);
        holder.tvNow.setText(ch.category + " • Đang phát");
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onEpgChannelClicked(channels.get(pos), pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return channels.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvChannel, tvNow;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvChannel = itemView.findViewById(R.id.tvEpgChannel);
            tvNow = itemView.findViewById(R.id.tvEpgNow);
        }
    }
}
