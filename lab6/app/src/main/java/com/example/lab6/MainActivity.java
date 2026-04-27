package com.example.lab6;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private TextView tvScore;
    private Tetris tetris;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        tvScore = findViewById(R.id.tvScore);
        tetris = findViewById(R.id.tetris);
        tetris.setScoreListener(score ->
                tvScore.setText("Score: " + score));
        Button btnLeft = findViewById(R.id.btnLeft);
        Button btnRight = findViewById(R.id.btnRight);
        Button btnRotate = findViewById(R.id.btnRotate);
        Button btnDown = findViewById(R.id.btnDown);
        btnLeft.setOnClickListener(v -> tetris.moveLeft());
        btnRight.setOnClickListener(v -> tetris.moveRight());
        btnRotate.setOnClickListener(v -> tetris.rotate());
        btnDown.setOnClickListener(v -> tetris.moveDownFast());
    }
}