package com.example.splashactivity;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {

    public static class LeaderboardEntry {
        String username;
        int score;
        int kills;

        public LeaderboardEntry(String username, int score, int kills) {
            this.username = username;
            this.score = score;
            this.kills = kills;
        }
    }

    private final List<LeaderboardEntry> entries;

    public LeaderboardAdapter(List<LeaderboardEntry> entries) {
        this.entries = entries;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_leaderboard, parent, false);
        return new ViewHolder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LeaderboardEntry entry = entries.get(position);
        
        holder.tvRank.setText(String.valueOf(position + 1));
        holder.tvUsername.setText(entry.username);
        holder.tvKills.setText("Total Kills: " + entry.kills);
        holder.tvScore.setText(entry.score + " pts");

        // Style for top 3
        if (position == 0) {
            holder.tvRank.setTextColor(Color.parseColor("#FFD700")); // Gold
            holder.tvRank.setTextSize(28);
        } else if (position == 1) {
            holder.tvRank.setTextColor(Color.parseColor("#C0C0C0")); // Silver
        } else if (position == 2) {
            holder.tvRank.setTextColor(Color.parseColor("#CD7F32")); // Bronze
        } else {
            holder.tvRank.setTextColor(Color.WHITE);
        }
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public final TextView tvRank, tvUsername, tvKills, tvScore;

        public ViewHolder(View view) {
            super(view);
            tvRank = view.findViewById(R.id.tvRank);
            tvUsername = view.findViewById(R.id.tvUsername);
            tvKills = view.findViewById(R.id.tvKills);
            tvScore = view.findViewById(R.id.tvScore);
        }
    }
}
