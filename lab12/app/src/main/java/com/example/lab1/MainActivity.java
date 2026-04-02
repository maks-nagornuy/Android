package com.example.lab1;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        EditText input1 = findViewById(R.id.editNum1);
        EditText input2 = findViewById(R.id.editNum2);
        RadioGroup ops = findViewById(R.id.radioGroupOps);
        Button okButton = findViewById(R.id.btnCalculate);
        TextView resultView = findViewById(R.id.tvResultDisplay);
        okButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String str1 = input1.getText().toString();
                String str2 = input2.getText().toString();
                int selectedId = ops.getCheckedRadioButtonId();
                if (str1.isEmpty() || str2.isEmpty() || selectedId == -1) {
                    Toast.makeText(MainActivity.this, "Введіть коректно дані", Toast.LENGTH_LONG).show();
                    return;
                }
                double n1 = Double.parseDouble(str1);
                double n2 = Double.parseDouble(str2);
                double res = 0;
                if (selectedId == R.id.rbAdd) {
                    res = n1 + n2;
                } else if (selectedId == R.id.rbSub) {
                    res = n1 - n2;
                } else if (selectedId == R.id.rbMul) {
                    res = n1 * n2;
                } else if (selectedId == R.id.rbDiv) {
                    if (n2 == 0) {
                        resultView.setText("На 0 ділити не можна");
                        return;}
                    res = n1 / n2;}
                resultView.setText("Результат: " + res);
                input1.setText("");
                input2.setText("");
                ops.clearCheck();
            }
        });
    }
}