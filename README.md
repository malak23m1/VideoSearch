# YouTube Video Search App

Android application for searching YouTube videos using the YouTube Data API v3.
The user enters a search query, and the app displays video results in a RecyclerView.

Assignment 2 - Mobile App Development 2
Author: Malak Selmi

## Features

- Search YouTube videos by keyword
- Display video title, description, channel title, publish time, and thumbnail
- Sort results by relevance, view count, or rating
- RecyclerView with efficient scrolling
- Thumbnails loaded with Glide
- Loading indicator with ProgressBar
- Search triggered by search button or keyboard search action
- Error handling for empty input, no results, no internet, and API quota exceeded

## Tech Stack

- Language: Java
- Networking: OkHttp
- Background task: AsyncTask
- Image loading: Glide
- UI: RecyclerView, EditText, Spinner, ProgressBar
- API: YouTube Data API v3

## Project Structure

- `MainActivity.java` - Main screen, search input, sorting, handling results and errors
- `Video.java` - Data class for a video
- `VideoListAdapter.java` - RecyclerView Adapter for displaying videos
- `FetchVideos.java` - Sends the request to YouTube API and parses JSON
- `activity_main.xml` - Main layout
- `item_video.xml` - Layout for one video item

## Setup and Run

1. Clone the repository
2. Open the project in Android Studio / A-IDE
3. Make sure the YouTube API key is set in `FetchVideos.java`
4. Sync Gradle and run the app on an emulator or a real device
5. Enter a search query, for example `Android RecyclerView`, and press Search

## Demo Video

https://drive.google.com/file/d/1qAhdSZyzgzpbVtzcB9EoWF-VLCfQJMkD/view?usp=drivesdk

## Notes

- Internet permission is required in `AndroidManifest.xml`
- The YouTube API has a daily quota limit. If the quota is exceeded, the app shows: "Reached the search request limit, please try later."
