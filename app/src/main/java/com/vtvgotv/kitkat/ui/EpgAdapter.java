package com.vtvgotv.kitkat.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.vtvgotv.kitkat.R;
import com.vtvgotv.kitkat.data.EpgRepository;
import com.vtvgotv.kitkat.model.Channel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EpgAdapter extends RecyclerView.Adapter<EpgAdapter.ViewHolder> {

    public interface OnEpgClickListener {
        void onEpgChannelClicked(Channel channel, int position);
    }

    private List<Channel> channels = new ArrayList<>();
    private Map<String, EpgRepository.EpgSlot> schedules = new HashMap<>();
    private final OnEpgClickListener listener;

    public EpgAdapter(OnEpgClickListener listener) {
        this.listener = listener;
    }

    public void setChannels(List<Channel> list) {
        this.channels = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setSchedules(Map<String, EpgRepository.EpgSlot> map) {
        this.schedules = map != null ? map : new HashMap<>();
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

        EpgRepository.EpgSlot slot = findSlot(ch.name);
        if (slot != null) {
            holder.tvNow.setText(slot.nowProgram);
            holder.tvNext.setText(slot.nextProgram);
        } else {
            holder.tvNow.setText(ch.category + " • Đang phát trực tiếp");
            holder.tvNext.setText("Nhấn OK để xem kênh này");
        }

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onEpgChannelClicked(channels.get(pos), pos);
            }
        });
    }

    private EpgRepository.EpgSlot findSlot(String channelName) {
        if (channelName == null) return null;
        String lower = channelName.toLowerCase(Locale.ROOT).trim();
        if (schedules.containsKey(lower)) return schedules.get(lower);
        for (Map.Entry<String, EpgRepository.EpgSlot> entry : schedules.entrySet()) {
            if (lower.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    @Override
    public int getItemCount() {
        return channels.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvChannel, tvNow, tvNext;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvChannel = itemView.findViewById(R.id.tvEpgChannel);
            tvNow = itemView.findViewById(R.id.tvEpgNow);
            tvNext = itemView.findViewById(R.id.tvEpgNext);
        }
    }
}
