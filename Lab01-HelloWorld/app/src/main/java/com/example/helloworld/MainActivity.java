package com.example.helloworld;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * HelloWorld - Counter
 *
 * 3 cách bắt sự kiện click được dùng trong bài:
 *   Cách 1: setOnClickListener + anonymous inner class  -> nút Count Up (đã làm trong video)
 *   Cách 2: thuộc tính android:onClick trong XML         -> nút Count Down
 *   Cách 3: Activity implements View.OnClickListener      -> nút Reset
 *   (Bonus) Cách 4: lambda expression                     -> bấm vào TextView để x2
 */
public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView tvCount;
    private int count = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvCount = findViewById(R.id.tvCount);
        FloatingActionButton fabUp = findViewById(R.id.fabUp);
        FloatingActionButton fabReset = findViewById(R.id.fabReset);

        // ===== Cách 1: Anonymous inner class (Count Up) =====
        fabUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                count++;
                updateCount();
            }
        });

        // ===== Cách 3: Activity implements View.OnClickListener (Reset) =====
        fabReset.setOnClickListener(this);

        // ===== Bonus - Cách 4: Lambda (bấm vào số để nhân đôi) =====
        tvCount.setOnClickListener(v -> {
            count *= 2;
            updateCount();
        });

        updateCount();
    }

    // ===== Cách 2: android:onClick="onCountDown" trong activity_main.xml (Count Down) =====
    // Yêu cầu: phải là public, trả về void, có đúng 1 tham số kiểu View.
    public void onCountDown(View view) {
        count--;
        updateCount();
    }

    // Được gọi bởi cách 3
    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.fabReset) {
            count = 0;
            updateCount();
        }
    }

    private void updateCount() {
        tvCount.setText(String.valueOf(count));
    }

    // Giữ giá trị khi xoay màn hình
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("count", count);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        count = savedInstanceState.getInt("count", 0);
        updateCount();
    }
}