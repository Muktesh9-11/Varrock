package com.example.miniproject;

import android.content.Context;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.util.Log;
import android.widget.VideoView;
import java.io.File;
import java.io.IOException;

public class MultimediaManager {

    private Context context;
    private MediaPlayer mediaPlayer;
    private MediaRecorder mediaRecorder;
    private String audioFilePath;

    public MultimediaManager(Context context) {
        this.context = context;
        audioFilePath = context.getExternalCacheDir().getAbsolutePath() + "/audio_record.3gp";
    }

    // Audio playback methods
    public void playAudioFromResource(int resourceId) {
        try {
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }

            mediaPlayer = MediaPlayer.create(context, resourceId);
            mediaPlayer.setOnCompletionListener(mp -> {
                mp.release();
                mediaPlayer = null;
                Log.d("Multimedia", "Audio playback completed");
            });

            mediaPlayer.start();
            Log.d("Multimedia", "Audio playback started");

        } catch (Exception e) {
            Log.e("Multimedia", "Error playing audio: " + e.getMessage());
        }
    }

    public void playAudioFromUrl(String audioUrl) {
        try {
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }

            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(audioUrl);
            mediaPlayer.prepareAsync();

            mediaPlayer.setOnPreparedListener(mp -> {
                mp.start();
                Log.d("Multimedia", "Streaming audio started");
            });

            mediaPlayer.setOnCompletionListener(mp -> {
                mp.release();
                mediaPlayer = null;
                Log.d("Multimedia", "Streaming audio completed");
            });

        } catch (IOException e) {
            Log.e("Multimedia", "Error streaming audio: " + e.getMessage());
        }
    }

    public void stopAudio() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
            Log.d("Multimedia", "Audio stopped");
        }
    }

    // Audio recording methods
    public void startRecording() {
        try {
            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mediaRecorder.setOutputFile(audioFilePath);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);

            mediaRecorder.prepare();
            mediaRecorder.start();

            Log.d("Multimedia", "Recording started: " + audioFilePath);

        } catch (IOException e) {
            Log.e("Multimedia", "Error starting recording: " + e.getMessage());
        }
    }

    public void stopRecording() {
        if (mediaRecorder != null) {
            mediaRecorder.stop();
            mediaRecorder.release();
            mediaRecorder = null;
            Log.d("Multimedia", "Recording stopped");
        }
    }

    public void playRecordedAudio() {
        playAudioFromUrl("file://" + audioFilePath);
    }

    // Video playback methods
    public void playVideo(VideoView videoView, String videoUrl) {
        try {
            Uri videoUri = Uri.parse(videoUrl);
            videoView.setVideoURI(videoUri);
            videoView.start();
            Log.d("Multimedia", "Video playback started");

        } catch (Exception e) {
            Log.e("Multimedia", "Error playing video: " + e.getMessage());
        }
    }

    public void playVideoFromResource(VideoView videoView, int resourceId) {
        try {
            String videoPath = "android.resource://" + context.getPackageName() + "/" + resourceId;
            Uri videoUri = Uri.parse(videoPath);
            videoView.setVideoURI(videoUri);
            videoView.start();
            Log.d("Multimedia", "Video playback from resource started");

        } catch (Exception e) {
            Log.e("Multimedia", "Error playing video from resource: " + e.getMessage());
        }
    }

    // Utility methods
    public boolean isPlayingAudio() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }

    public boolean isRecording() {
        return mediaRecorder != null;
    }

    public void releaseResources() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }

        if (mediaRecorder != null) {
            mediaRecorder.release();
            mediaRecorder = null;
        }
    }
}
