package com.vtvgotv.kitkat.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.vtvgotv.kitkat.R;
import java.util.List;

public class HeroBannerAdapter extends RecyclerView.Adapter<HeroBannerAdapter.ViewHolder> {

    public interface OnBannerClickListener {
        void onBannerClicked(int position);
    }

    private final List<Integer> bannerResIds;
    private final OnBannerClickListener listener;

    public HeroBannerAdapter(List<Integer> bannerResIds, OnBannerClickListener listener) {
        this.bannerResIds = bannerResIds;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hero_banner, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.ivBanner.setImageResource(bannerResIds.get(position));
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onBannerClicked(pos);
            }
        });
        holder.itemView.setOnFocusChangeListener((v, hasFocus) ->
                v.animate().scaleX(hasFocus ? 1.03f : 0.96f).scaleY(hasFocus ? 1.03f : 0.96f).setDuration(150).start());
    }

    @Override
    public int getItemCount() {
        return bannerResIds.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivBanner;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivBanner = itemView.findViewById(R.id.ivHeroBanner);
        }
    }
}
