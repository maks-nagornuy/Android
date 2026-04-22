package com.example.lab3;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.FileOutputStream;
import java.io.IOException;

public class InputFragment extends Fragment {
    private static final String FILE_NAME = "results.txt";
    private EditText input1;
    private EditText input2;
    private RadioGroup ops;
    private OnCalculateListener listener;
    public interface OnCalculateListener {
        void onCalculateResult(String resultText);
    }
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnCalculateListener) {
            listener = (OnCalculateListener) context;
        } else {
            throw new RuntimeException(context.toString() + " must implement OnCalculateListener");
        }
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_input, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        input1 = view.findViewById(R.id.editNum1);
        input2 = view.findViewById(R.id.editNum2);
        ops = view.findViewById(R.id.radioGroupOps);
        Button okButton = view.findViewById(R.id.btnCalculate);
        Button openButton = view.findViewById(R.id.btnOpen);
        okButton.setOnClickListener(v -> calculateAndSave());
        openButton.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ViewDataActivity.class);
            startActivity(intent);
        });
    }
    private void calculateAndSave() {
        String str1 = input1.getText().toString().trim();
        String str2 = input2.getText().toString().trim();
        int selectedId = ops.getCheckedRadioButtonId();
        if (TextUtils.isEmpty(str1) || TextUtils.isEmpty(str2) || selectedId == -1) {
            Toast.makeText(getActivity(), "Введіть коректно дані", Toast.LENGTH_LONG).show();
            return;
        }
        double n1;
        double n2;
        try {
            n1 = Double.parseDouble(str1);
            n2 = Double.parseDouble(str2);
        } catch (NumberFormatException e) {
            Toast.makeText(getActivity(), "Некоректний формат числа", Toast.LENGTH_LONG).show();
            return;
        }
        double res = 0;
        String op = "";
        if (selectedId == R.id.rbAdd) {
            res = n1 + n2;
            op = "+";
        } else if (selectedId == R.id.rbSub) {
            res = n1 - n2;
            op = "-";
        } else if (selectedId == R.id.rbMul) {
            res = n1 * n2;
            op = "*";
        } else if (selectedId == R.id.rbDiv) {
            op = "/";
            if (n2 == 0) {
                String errorText = "На 0 ділити не можна";
                listener.onCalculateResult(errorText);
                saveToFile(errorText + "\n");
                return;
            }
            res = n1 / n2;
        }
        String resultText = "Результат: " + res;
        String lineToSave = n1 + " " + op + " " + n2 + " = " + res + "\n";

        listener.onCalculateResult(resultText);
        saveToFile(lineToSave);
    }
    private void saveToFile(String text) {
        try {
            FileOutputStream fos = requireActivity().openFileOutput(FILE_NAME, Context.MODE_APPEND);
            fos.write(text.getBytes());
            fos.close();
            Toast.makeText(getActivity(), "Результат успішно збережено", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(getActivity(), "Помилка збереження", Toast.LENGTH_SHORT).show();
        }
    }
    public void clearFields() {
        if (input1 != null) input1.setText("");
        if (input2 != null) input2.setText("");
        if (ops != null) ops.clearCheck();
    }
}