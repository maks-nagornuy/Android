package com.example.lab2;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class ResultFragment extends Fragment {
    private static final String ARG_RESULT = "arg_result";
    private OnCancelListener listener;
    public interface OnCancelListener {
        void onCancelResult();
    }
    public static ResultFragment newInstance(String resultText) {
        ResultFragment fragment = new ResultFragment();
        Bundle args = new Bundle();
        args.putString(ARG_RESULT, resultText);
        fragment.setArguments(args);
        return fragment;
    }
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnCancelListener) {
            listener = (OnCancelListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnCancelListener");
        }
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_result, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView resultView = view.findViewById(R.id.tvResultDisplay);
        Button cancelButton = view.findViewById(R.id.btnCancel);
        if (getArguments() != null) {
            String resultText = getArguments().getString(ARG_RESULT);
            resultView.setText(resultText);
        }
        cancelButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCancelResult();
            }
        });
    }
}