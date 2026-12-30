package com.example.videosearch;

import android.text.Html;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.videosearch.databinding.ItemVideoBinding;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class VideoListAdapter extends RecyclerView.Adapter<VideoListAdapter.ViewHolder> {
    private final List<Video> videos;

    public VideoListAdapter(List<Video> videos) {
        this.videos = videos;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ViewHolder(ItemVideoBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Video video = videos.get(position);
        ItemVideoBinding row = holder.binding;
        row.videoTitle.setText(Html.fromHtml(video.getTitle(), Html.FROM_HTML_MODE_LEGACY).toString());
        row.channel.setText(video.getChannelTitle());
        row.publishTime.setText(formatTime(video.getPublishedAt()));
        if (video.getDescription().trim().isEmpty()) {
            row.description.setText(R.string.no_description);
        } else {
            row.description.setText(video.getDescription());
        }
        Glide.with(holder.itemView)
                .load(video.getThumbnailUrl())
                .timeout(30000)
                .placeholder(R.drawable.ic_thumbnail)
                .error(R.drawable.ic_thumbnail)
                .into(row.thumbnail);
    }

    // YouTube returns UTC. Show the date and time in the phone's time zone.
    private String formatTime(String value) {
        SimpleDateFormat utc = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        utc.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            Date date = utc.parse(value);
            return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(date);
        } catch (ParseException e) {
            return value;
        }
    }

    @Override
    public int getItemCount() {
        return videos.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemVideoBinding binding;

        ViewHolder(ItemVideoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

