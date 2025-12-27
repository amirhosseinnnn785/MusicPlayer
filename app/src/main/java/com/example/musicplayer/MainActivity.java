package com.example.musicplayer;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MusicPlayerDebug";
    private MediaPlayer mediaPlayer;
    private Button btnPlayPause;
    private SeekBar seekBarVolume;
    private boolean isPlaying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnPlayPause = findViewById(R.id.btnPlayPause);
        seekBarVolume = findViewById(R.id.seekBarVolume);

        mediaPlayer = MediaPlayer.create(this, R.raw.my_song);


        if (mediaPlayer == null) {
            Toast.makeText(this, "خطای جدی: فایل song.mp3 پیدا نشد یا خراب است!", Toast.LENGTH_LONG).show();
            Log.e(TAG, "MediaPlayer.create برگرداند null → فایل raw وجود ندارد یا نامش اشتباه است");
            return;
        }

        Log.d(TAG, "فایل آهنگ با موفقیت لود شد. مدت زمان: " + mediaPlayer.getDuration() / 1000 + " ثانیه");


        float volume = 0.7f;
        mediaPlayer.setVolume(volume, volume);
        seekBarVolume.setProgress(70);


        mediaPlayer.setOnCompletionListener(mp -> {
            Log.d(TAG, "آهنگ به پایان رسید");
            btnPlayPause.setText("پخش");
            isPlaying = false;
            mediaPlayer.seekTo(0);
            Toast.makeText(this, "آهنگ تمام شد", Toast.LENGTH_SHORT).show();
        });

        mediaPlayer.setOnErrorListener((mp, what, extra) -> {
            Log.e(TAG, "خطای MediaPlayer: what=" + what + ", extra=" + extra);
            Toast.makeText(this, "خطا در پخش آهنگ!", Toast.LENGTH_LONG).show();
            return true;
        });


        btnPlayPause.setOnClickListener(v -> {
            if (isPlaying) {
                mediaPlayer.pause();
                btnPlayPause.setText("پخش");
                isPlaying = false;
                Log.d(TAG, "مکث شد");
            } else {
                mediaPlayer.start();
                btnPlayPause.setText("مکث");
                isPlaying = true;
                Log.d(TAG, "شروع پخش");
                Toast.makeText(this, "در حال پخش...", Toast.LENGTH_SHORT).show();
            }
        });

        
        seekBarVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float vol = progress / 100.0f;
                mediaPlayer.setVolume(vol, vol);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}