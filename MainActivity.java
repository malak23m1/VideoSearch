package com.example.videosearch;

import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.videosearch.databinding.ActivityMainBinding;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private FetchVideos task;
    private final String[] orders = {"relevance", "viewCount", "rating"};
    private ArrayList<Video> results;
    private int message = R.string.start_search;

    @Override
    @SuppressWarnings("unchecked")
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.searchButton.setOnClickListener(v -> search());
        binding.editText.setOnEditorActionListener((v, action, event) -> {
            if (action != EditorInfo.IME_ACTION_SEARCH) return false;
            search();
            return true;
        });

        if (state != null) {
            showResults((ArrayList<Video>) state.getSerializable("videos"),
                    state.getInt("message", R.string.start_search));
        }
    }

    private void search() {
        if (task != null) return;
        String query = binding.editText.getText().toString().trim();
        if (query.isEmpty()) {
            binding.editText.requestFocus();
            binding.editText.setError(getString(R.string.empty_query));
            return;
        }
        InputMethodManager keyboard = getSystemService(InputMethodManager.class);
        keyboard.hideSoftInputFromWindow(binding.editText.getWindowToken(), 0);
        binding.editText.clearFocus();

        if (BuildConfig.YOUTUBE_API_KEY.isEmpty()) {
            showResults(null, R.string.missing_key);
        } else if (!isNetworkConnected()) {
            showResults(null, R.string.network_error);
        } else {
            String order = orders[binding.sortSpinner.getSelectedItemPosition()];
            task = new FetchVideos(this);
            task.execute(query, order);
        }
    }

    private boolean isNetworkConnected() {
        ConnectivityManager manager = getSystemService(ConnectivityManager.class);
        NetworkCapabilities network = manager.getNetworkCapabilities(manager.getActiveNetwork());
        return network != null && network.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    void showLoading() {
        binding.searchButton.setEnabled(false);
        binding.sortSpinner.setEnabled(false);
        binding.editText.setEnabled(false);
        binding.recyclerView.setVisibility(View.GONE);
        binding.message.setVisibility(View.GONE);
        binding.progressBar.setVisibility(View.VISIBLE);
    }

    void showResults(ArrayList<Video> videos, int errorMessage) {
        task = null;
        results = videos;
        binding.progressBar.setVisibility(View.GONE);
        binding.searchButton.setEnabled(true);
        binding.sortSpinner.setEnabled(true);
        binding.editText.setEnabled(true);

        if (videos == null || videos.isEmpty()) {
            message = errorMessage == 0 ? R.string.no_results : errorMessage;
            binding.message.setText(message);
            binding.message.setVisibility(View.VISIBLE);
            binding.recyclerView.setVisibility(View.GONE);
        } else {
            binding.message.setVisibility(View.GONE);
            binding.recyclerView.setAdapter(new VideoListAdapter(videos));
            binding.recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putSerializable("videos", task == null ? results : null);
        state.putInt("message", task == null ? message : R.string.search_again);
    }

    @Override
    protected void onDestroy() {
        if (task != null) task.stopSearch();
        super.onDestroy();
    }
}
