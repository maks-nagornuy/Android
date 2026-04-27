package com.example.lab6;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;
import java.util.Random;

public class Tetris extends View {

    private static final int ROWS = 20;
    private static final int COLS = 10;
    private int[][] board = new int[ROWS][COLS];
    private Paint paint = new Paint();
    private Random random = new Random();
    private Handler handler = new Handler();
    private int score = 0;
    private ScoreListener scoreListener;
    private int currentX = 3;
    private int currentY = 0;
    private int[][] currentPiece;
    private int currentColor;
    private boolean gameOver = false;
    private final int[] colors = {
            Color.CYAN,
            Color.YELLOW,
            Color.MAGENTA,
            Color.GREEN,
            Color.RED,
            Color.BLUE,
            Color.rgb(255, 165, 0)
    };
    private final int[][][] pieces = {
            {{1, 1, 1, 1}},
            {{1, 1}, {1, 1}},
            {{0, 1, 0},{1, 1, 1}},
            {{1, 1, 0}, {0, 1, 1}},
            {{0, 1, 1}, {1, 1, 0}},
            {{1, 0, 0},{1, 1, 1}},
            {{0, 0, 1}, {1, 1, 1}}
    };
    private final Runnable gameLoop = new Runnable() {
        @Override
        public void run() {
            if (!gameOver) {
                if (canMove(currentPiece, currentX, currentY + 1)) {
                    currentY++;
                } else {
                    fixPiece();
                    clearLines();
                    spawnPiece();
                }
                invalidate();
                handler.postDelayed(this, 600);}
        }
    };
    public Tetris(Context context) {
        super(context);
        init();}
    public Tetris(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();}
    public Tetris(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();}
    private void init() {
        paint.setStyle(Paint.Style.FILL);
        spawnPiece();
        handler.postDelayed(gameLoop, 600);
    }
    private void spawnPiece() {
        int index = random.nextInt(pieces.length);
        currentPiece = copyPiece(pieces[index]);
        currentColor = colors[index];
        currentX = 3;
        currentY = 0;
        if (!canMove(currentPiece, currentX, currentY)) {
            gameOver = true;}
    }
    private int[][] copyPiece(int[][] piece) {
        int[][] copy = new int[piece.length][piece[0].length];
        for (int i = 0; i < piece.length; i++) {
            for (int j = 0; j < piece[i].length; j++) {
                copy[i][j] = piece[i][j];}
        }
        return copy;}
    private boolean canMove(int[][] piece, int newX, int newY) {
        for (int i = 0; i < piece.length; i++) {
            for (int j = 0; j < piece[i].length; j++) {
                if (piece[i][j] == 1) {
                    int x = newX + j;
                    int y = newY + i;
                    if (x < 0 || x >= COLS || y < 0 || y >= ROWS) {
                        return false;
                    }
                    if (board[y][x] != 0) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    private void fixPiece() {
        for (int i = 0; i < currentPiece.length; i++) {
            for (int j = 0; j < currentPiece[i].length; j++) {
                if (currentPiece[i][j] == 1) {
                    int x = currentX + j;
                    int y = currentY + i;
                    if (y >= 0 && y < ROWS && x >= 0 && x < COLS) {
                        board[y][x] = currentColor;}}
            }
        }
    }
    private void clearLines() {
        int cleared = 0;
        for (int i = ROWS - 1; i >= 0; i--) {
            boolean full = true;
            for (int j = 0; j < COLS; j++) {
                if (board[i][j] == 0) {
                    full = false;
                    break;}
            }
            if (full) {
                cleared++;
                for (int row = i; row > 0; row--) {
                    for (int col = 0; col < COLS; col++) {
                        board[row][col] = board[row - 1][col];}
                }
                for (int col = 0; col < COLS; col++) {
                    board[0][col] = 0;}
                i++;
            }
        }
        if (cleared > 0) {
            score += cleared * 100;
            if (scoreListener != null) {
                scoreListener.onScoreChanged(score);}
        }
    }
    public void moveLeft() {
        if (!gameOver && canMove(currentPiece, currentX - 1, currentY)) {
            currentX--;
            invalidate();}
    }
    public void moveRight() {
        if (!gameOver && canMove(currentPiece, currentX + 1, currentY)) {
            currentX++;
            invalidate();}
    }
    public void moveDownFast() {
        if (!gameOver && canMove(currentPiece, currentX, currentY + 1)) {
            currentY++;
            invalidate();}
    }
    public void rotate() {
        if (gameOver) return;
        int[][] rotated = rotateMatrix(currentPiece);
        if (canMove(rotated, currentX, currentY)) {
            currentPiece = rotated;
            invalidate();}
    }
    private int[][] rotateMatrix(int[][] matrix) {
        int rows = matrix.length;
        int cols = matrix[0].length;
        int[][] rotated = new int[cols][rows];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                rotated[j][rows - 1 - i] = matrix[i][j];
            }
        }
        return rotated;
    }
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int cellSize = Math.min(getWidth() / COLS, getHeight() / ROWS);
        int offsetX = (getWidth() - cellSize * COLS) / 2;
        int offsetY = (getHeight() - cellSize * ROWS) / 2;
        paint.setColor(Color.DKGRAY);
        canvas.drawRect(offsetX, offsetY, offsetX + COLS * cellSize, offsetY + ROWS * cellSize, paint);
        drawBoard(canvas, cellSize, offsetX, offsetY);
        drawPiece(canvas, cellSize, offsetX, offsetY);
        drawGrid(canvas, cellSize, offsetX, offsetY);
        if (gameOver) {
            paint.setColor(Color.WHITE);
            paint.setTextSize(60);
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("GAME OVER", getWidth() / 2f, getHeight() / 2f, paint);
        }
    }
    private void drawBoard(Canvas canvas, int cellSize, int offsetX, int offsetY) {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (board[i][j] != 0) {
                    paint.setColor(board[i][j]);
                    canvas.drawRect(offsetX + j * cellSize, offsetY + i * cellSize, offsetX + (j + 1) * cellSize, offsetY + (i + 1) * cellSize, paint);
                }
            }
        }
    }
    private void drawPiece(Canvas canvas, int cellSize, int offsetX, int offsetY) {
        paint.setColor(currentColor);
        for (int i = 0; i < currentPiece.length; i++) {
            for (int j = 0; j < currentPiece[i].length; j++) {
                if (currentPiece[i][j] == 1) {
                    canvas.drawRect(offsetX + (currentX + j) * cellSize, offsetY + (currentY + i) * cellSize, offsetX + (currentX + j + 1) * cellSize, offsetY + (currentY + i + 1) * cellSize, paint);
                }
            }
        }
    }

    private void drawGrid(Canvas canvas, int cellSize, int offsetX, int offsetY) {
        paint.setColor(Color.BLACK);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        for (int i = 0; i <= ROWS; i++) {
            canvas.drawLine(offsetX, offsetY + i * cellSize, offsetX + COLS * cellSize, offsetY + i * cellSize, paint);
        }
        for (int j = 0; j <= COLS; j++) {
            canvas.drawLine(offsetX + j * cellSize, offsetY, offsetX + j * cellSize, offsetY + ROWS * cellSize, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }
    public void setScoreListener(ScoreListener listener) {
        this.scoreListener = listener;}
    public interface ScoreListener {
        void onScoreChanged(int score);}
}