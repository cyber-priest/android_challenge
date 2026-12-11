package com.example.androidchallenge;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.androidchallenge.data.GrpcGreeterRepository;
import com.example.androidchallenge.databinding.ActivityMainBinding;
import com.example.androidchallenge.ui.GreetingUiState;
import com.example.androidchallenge.ui.MainViewModel;
import com.example.androidchallenge.ui.MainViewModelFactory;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private MainViewModel viewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(
                this,
                new MainViewModelFactory(
                        new GrpcGreeterRepository(BuildConfig.GRPC_HOST, BuildConfig.GRPC_PORT)
                )
        ).get(MainViewModel.class);

        bindInteractions();
        viewModel.getUiState().observe(this, this::render);
    }

    private void bindInteractions() {
        binding.greetButton.setOnClickListener(v -> requestGreeting());
        binding.nameInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                requestGreeting();
                return true;
            }
            return false;
        });
        binding.nameInput.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                binding.nameLayout.setError(null);
            }
        });
    }

    private void requestGreeting() {
        hideKeyboard();
        binding.nameLayout.setError(null);
        CharSequence raw = binding.nameInput.getText();
        String name = raw == null ? "" : raw.toString().trim();
        viewModel.fetchGreeting(name);
    }

    private void render(GreetingUiState state) {
        boolean loading = state.isLoading();
        binding.greetButton.setEnabled(!loading);
        binding.nameInput.setEnabled(!loading);
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);

        switch (state.getStatus()) {
            case IDLE:
            case LOADING:
                binding.resultCard.setVisibility(View.GONE);
                break;
            case SUCCESS:
                binding.resultCard.setVisibility(View.VISIBLE);
                binding.resultLabel.setText(R.string.greeting_result_label);
                binding.resultMessage.setText(state.getMessage());
                binding.resultMessage.setTextColor(
                        ContextCompat.getColor(this, R.color.on_background)
                );
                binding.resultCard.setCardBackgroundColor(
                        ContextCompat.getColor(this, R.color.success_container)
                );
                break;
            case ERROR:
                binding.resultCard.setVisibility(View.VISIBLE);
                binding.resultLabel.setText(R.string.greeting_error_label);
                binding.resultMessage.setText(state.getErrorMessage());
                binding.resultMessage.setTextColor(
                        ContextCompat.getColor(this, R.color.error)
                );
                binding.resultCard.setCardBackgroundColor(
                        ContextCompat.getColor(this, R.color.error_container)
                );
                break;
            default:
                break;
        }
    }

    private void hideKeyboard() {
        View focus = getCurrentFocus();
        if (focus == null) {
            return;
        }
        InputMethodManager imm = ContextCompat.getSystemService(this, InputMethodManager.class);
        if (imm != null) {
            imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
        }
    }

    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }
    }
}
