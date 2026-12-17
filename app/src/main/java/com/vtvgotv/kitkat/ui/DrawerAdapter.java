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

public class DrawerAdapter extends RecyclerView.Adapter<DrawerAdapter.ViewHolder> {

    public interface OnDrawerClickListener {
        void onDrawerItemClicked(int position, String title);
    }

    private final List<String> items;
    private final OnDrawerClickListener listener;
    private int selectedPos = 0;

    public DrawerAdapter(List<String> items, OnDrawerClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_drawer_menu, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String title = items.get(position);
        holder.tvTitle.setText(title);
        holder.ivIcon.setImageDrawable(AppCompatResources.getDrawable(holder.itemView.getContext(), iconForTitle(title)));
        holder.itemView.setSelected(position == selectedPos);
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                selectedPos = pos;
                notifyDataSetChanged();
                listener.onDrawerItemClicked(pos, items.get(pos));
            }
        });
    }

    private int iconForTitle(String title) {
        if (title.contains("Trang chủ")) return R.drawable.ic_nav_home;
        if (title.contains("Truyền hình")) return R.drawable.ic_nav_tv;
        if (title.contains("Lịch phát sóng")) return R.drawable.ic_nav_epg;
        if (title.contains("thiết yếu")) return R.drawable.ic_nav_essential;
        if (title.contains("Địa phương")) return R.drawable.ic_nav_local;
        if (title.contains("Quốc tế")) return R.drawable.ic_nav_intl;
        if (title.contains("VTVcab") || title.contains("SCTV")) return R.drawable.ic_nav_vtvcab;
        if (title.contains("Giải trí")) return R.drawable.ic_nav_entertainment;
        if (title.contains("Cài đặt")) return R.drawable.ic_nav_settings;
        return R.drawable.ic_nav_tv;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivIcon;
        final TextView tvTitle;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivDrawerIcon);
            tvTitle = itemView.findViewById(R.id.tvDrawerItem);
        }
    }
}
