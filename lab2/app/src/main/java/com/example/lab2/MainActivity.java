package com.example.lab2;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity
        implements InputFragment.OnCalculateListener, ResultFragment.OnCancelListener {
    private InputFragment inputFragment;
    private ResultFragment resultFragment;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputFragment = new InputFragment();

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.inputFragmentContainer, inputFragment)
                .commit();
    }
    @Override
    public void onCalculateResult(String resultText) {
        resultFragment = ResultFragment.newInstance(resultText);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.resultFragmentContainer, resultFragment)
                .commit();
    }
    @Override
    public void onCancelResult() {
        if (inputFragment != null) {
            inputFragment.clearFields();
        }
        if (resultFragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .remove(resultFragment)
                    .commit();

            resultFragment = null;
        }
    }
}