package com.vtvgotv.kitkat.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.recyclerview.widget.RecyclerView;
import com.vtvgotv.kitkat.R;
import java.util.List;

public class TopPillAdapter extends RecyclerView.Adapter<TopPillAdapter.ViewHolder> {

    public interface OnPillClickListener {
        void onPillClicked(int position, String title);
    }

    private final List<String> pills;
    private final OnPillClickListener listener;
    private int selectedPosition = 0;

    public TopPillAdapter(List<String> pills, OnPillClickListener listener) {
        this.pills = pills;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_top_pill, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String title = pills.get(position);
        holder.tvTitle.setText(title);
        holder.ivIcon.setImageDrawable(AppCompatResources.getDrawable(holder.itemView.getContext(), iconForTitle(title)));
        holder.itemView.setSelected(position == selectedPosition);
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                selectedPosition = pos;
                notifyDataSetChanged();
                listener.onPillClicked(pos, pills.get(pos));
            }
        });
    }

    private int iconForTitle(String title) {
        if (title.contains("Trang chủ")) return R.drawable.ic_nav_home;
        if (title.contains("Truyền hình")) return R.drawable.ic_nav_tv;
        if (title.contains("Thiết yếu")) return R.drawable.ic_nav_essential;
        if (title.contains("Địa phương")) return R.drawable.ic_nav_local;
        if (title.contains("Quốc tế")) return R.drawable.ic_nav_intl;
        if (title.contains("VTVcab") || title.contains("SCTV")) return R.drawable.ic_nav_vtvcab;
        if (title.contains("Giải trí")) return R.drawable.ic_nav_entertainment;
        if (title.contains("Cài đặt")) return R.drawable.ic_nav_settings;
        return R.drawable.ic_nav_tv;
    }

    @Override
    public int getItemCount() {
        return pills.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivIcon;
        final TextView tvTitle;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivPillIcon);
            tvTitle = itemView.findViewById(R.id.tvPillTitle);
        }
    }
}
