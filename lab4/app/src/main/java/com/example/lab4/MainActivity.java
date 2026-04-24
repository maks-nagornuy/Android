package com.example.lab4;

import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.webkit.URLUtil;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

public class MainActivity extends AppCompatActivity {

    private PlayerView playerView;
    private TextView tvSelectedFile;
    private TextView tvStatus;
    private EditText etUrl;
    private RadioButton rbAudio;
    private RadioButton rbVideo;
    private ExoPlayer player;
    private Uri currentMediaUri;
    private boolean isVideo = false;
    private DownloadManager downloadManager;
    private long currentDownloadId = -1L;

    private final ActivityResultLauncher<String[]> openDocumentLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    getContentResolver().takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    currentMediaUri = uri;
                    tvSelectedFile.setText("Вибрано: " + uri.toString());
                    prepareAndPlay(uri, isVideo, false);
                }
            });
    private final BroadcastReceiver downloadReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            long downloadId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L);
            if (downloadId == currentDownloadId) {
                Uri downloadedUri = getDownloadedFileUri(downloadId);
                if (downloadedUri != null) {
                    currentMediaUri = downloadedUri;
                    tvStatus.setText("Статус: завантаження завершено");
                    tvSelectedFile.setText("Завантажено: " + downloadedUri.toString());
                    prepareAndPlay(downloadedUri, isVideo, true);
                } else {
                    tvStatus.setText("Статус: не вдалося отримати URL завантаженого файлу");
                }
            }
        }
    };
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        playerView = findViewById(R.id.playerView);
        tvSelectedFile = findViewById(R.id.tvSelectedFile);
        tvStatus = findViewById(R.id.tvStatus);
        etUrl = findViewById(R.id.etUrl);
        rbAudio = findViewById(R.id.rbAudio);
        rbVideo = findViewById(R.id.rbVideo);

        Button btnPickFile = findViewById(R.id.btnPickFile);
        Button btnPlay = findViewById(R.id.btnPlay);
        Button btnPause = findViewById(R.id.btnPause);
        Button btnStop = findViewById(R.id.btnStop);
        Button btnDownload = findViewById(R.id.btnDownload);
        downloadManager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        initPlayer();
        btnPickFile.setOnClickListener(v -> {
            isVideo = rbVideo.isChecked();
            if (isVideo) {
                openDocumentLauncher.launch(new String[]{"video/*"});
            } else {
                openDocumentLauncher.launch(new String[]{"audio/*"});
            }
        });
        btnPlay.setOnClickListener(v -> {
            if (player != null) {
                if (currentMediaUri != null) {
                    player.play();
                    tvStatus.setText("Статус: відтворення");
                } else {
                    Toast.makeText(this, "Спочатку виберіть або завантажте файл", Toast.LENGTH_SHORT).show();
                }
            }
        });
        btnPause.setOnClickListener(v -> {
            if (player != null) {
                player.pause();
                tvStatus.setText("Статус: пауза");
            }
        });
        btnStop.setOnClickListener(v -> {
            if (player != null) {
                player.pause();
                player.seekTo(0);
                tvStatus.setText("Статус: зупинено");
            }
        });
        btnDownload.setOnClickListener(v -> {
            String url = etUrl.getText().toString().trim();
            isVideo = rbVideo.isChecked();
            if (url.isEmpty()) {
                Toast.makeText(this, "Введіть URL файлу", Toast.LENGTH_SHORT).show();
                return;
            }
            startDownload(url);
        });
        registerReceiverCompat();
    }
    private void initPlayer() {
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);
        player.addListener(new Player.Listener() {
            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                if (isPlaying) {
                    tvStatus.setText("Статус: відтворення");
                }
            }
        });
    }
    private void prepareAndPlay(Uri uri, boolean isVideoFile, boolean autoPlay) {
        if (player == null) return;
        MediaItem mediaItem = MediaItem.fromUri(uri);
        player.setMediaItem(mediaItem);
        player.prepare();
        playerView.setUseController(true);
        playerView.setVisibility(android.view.View.VISIBLE);
        if (autoPlay) {
            player.play();
        }
    }
    private void startDownload(String url) {
        try {
            Uri uri = Uri.parse(url);
            String fileName = URLUtil.guessFileName(url, null, null);
            if (fileName == null || fileName.isEmpty()) {
                fileName = isVideo ? "downloaded_video.mp4" : "downloaded_audio.mp3";
            }
            DownloadManager.Request request = new DownloadManager.Request(uri);
            request.setTitle("Media download");
            request.setDescription(fileName);
            request.setNotificationVisibility(
                    DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setAllowedOverMetered(true);
            request.setAllowedOverRoaming(true);

            request.setDestinationInExternalFilesDir(
                    this,
                    Environment.DIRECTORY_DOWNLOADS, fileName);
            currentDownloadId = downloadManager.enqueue(request);
            tvStatus.setText("Статус: завантаження розпочато");
            Toast.makeText(this, "Файл завантажується...", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            tvStatus.setText("Статус: помилка завантаження");
            Toast.makeText(this, "Помилка: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    @Nullable
    private Uri getDownloadedFileUri(long downloadId) {
        DownloadManager.Query query = new DownloadManager.Query();
        query.setFilterById(downloadId);
        Cursor cursor = null;
        try {
            cursor = downloadManager.query(query);
            if (cursor != null && cursor.moveToFirst()) {
                int statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS);
                int uriIndex = cursor.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI);
                int status = cursor.getInt(statusIndex);
                if (status == DownloadManager.STATUS_SUCCESSFUL) {
                    String localUri = cursor.getString(uriIndex);
                    if (localUri != null) {
                        return Uri.parse(localUri);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }
    private void registerReceiverCompat() {
        IntentFilter filter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        ContextCompat.registerReceiver(
                this,
                downloadReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED);
    }
    @Override
    protected void onStop() {
        super.onStop();
        if (player != null) {
            player.pause();
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(downloadReceiver);
        } catch (Exception ignored) {
        }
        if (player != null) {
            player.release();
            player = null;
        }
    }
}