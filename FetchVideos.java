package com.example.videosearch;

import android.os.AsyncTask;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

// Same background task pattern as the BookFinder lab.
@SuppressWarnings("deprecation")
public class FetchVideos extends AsyncTask<String, Void, ArrayList<Video>> {
    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .callTimeout(60, TimeUnit.SECONDS).build();
    private final WeakReference<MainActivity> activity;
    private volatile Call call;
    private int errorMessage;

    public FetchVideos(MainActivity activity) {
        this.activity = new WeakReference<>(activity);
    }

    static HttpUrl buildUrl(String query, String order, String key) {
        return HttpUrl.get("https://www.googleapis.com/youtube/v3/search").newBuilder()
                .addQueryParameter("part", "snippet")
                .addQueryParameter("type", "video")
                .addQueryParameter("q", query)
                .addQueryParameter("maxResults", "10")
                .addQueryParameter("order", order)
                .addQueryParameter("key", key)
                .build();
    }

    @Override
    protected void onPreExecute() {
        MainActivity screen = activity.get();
        if (screen != null) screen.showLoading();
    }

    @Override
    protected ArrayList<Video> doInBackground(String... params) {
        HttpUrl url = buildUrl(params[0], params[1], BuildConfig.YOUTUBE_API_KEY);
        Request request = new Request.Builder().url(url).build();
        call = client.newCall(request);
        if (isCancelled()) return null;

        try (Response response = call.execute()) {
            String body = response.body() == null ? "" : response.body().string();
            if (!response.isSuccessful()) {
                errorMessage = readError(response.code(), body);
                return null;
            }
            return parseVideos(body);
        } catch (java.io.InterruptedIOException e) {
            errorMessage = R.string.request_timeout;
        } catch (IOException e) {
            if (BuildConfig.DEBUG) android.util.Log.w("FetchVideos", e.getClass().getSimpleName());
            errorMessage = R.string.network_error;
        } catch (JSONException e) {
            errorMessage = R.string.response_error;
        }
        return null;
    }

    static ArrayList<Video> parseVideos(String body) throws JSONException {
        JSONArray items = new JSONObject(body).getJSONArray("items");
        ArrayList<Video> videos = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            JSONObject snippet = item.optJSONObject("snippet");
            if (snippet == null || snippet.optString("title").trim().isEmpty()) continue;

            String image = "";
            JSONObject thumbnails = snippet.optJSONObject("thumbnails");
            if (thumbnails != null) {
                for (String size : new String[]{"medium", "high", "default"}) {
                    JSONObject thumb = thumbnails.optJSONObject(size);
                    if (thumb != null) image = thumb.optString("url");
                    if (!image.isEmpty()) break;
                }
            }
            videos.add(new Video(snippet.getString("title"), snippet.optString("description"),
                    snippet.optString("channelTitle"), snippet.optString("publishedAt"), image));
        }
        if (items.length() > 0 && videos.isEmpty()) throw new JSONException("Missing video details");
        return videos;
    }

    static int readError(int code, String body) {
        String error = body.toLowerCase(java.util.Locale.ROOT);
        if (code == 429 || error.contains("quota") || error.contains("dailylimit")
                || error.contains("ratelimit")) return R.string.quota_error;
        if (code == 401 || error.contains("keyinvalid") || error.contains("api_key")
                || error.contains("api key") || error.contains("keyexpired")) {
            return R.string.invalid_key;
        }
        if (code == 403) return R.string.access_error;
        return R.string.response_error;
    }

    @Override
    protected void onPostExecute(ArrayList<Video> videos) {
        MainActivity screen = activity.get();
        if (screen != null) screen.showResults(videos, errorMessage);
    }

    public void stopSearch() {
        cancel(true);
        Call current = call;
        if (current != null) current.cancel();
    }
}
