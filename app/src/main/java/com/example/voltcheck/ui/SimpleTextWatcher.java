package com.example.voltcheck.ui;

import android.text.Editable;
import android.text.TextWatcher;

/** TextWatcher that only needs one method: called after the text changes. */
public class SimpleTextWatcher implements TextWatcher {

    public interface OnTextChanged {
        void onTextChanged(String text);
    }

    private final OnTextChanged listener;

    public SimpleTextWatcher(OnTextChanged listener) {
        this.listener = listener;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        // not needed
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        // not needed
    }

    @Override
    public void afterTextChanged(Editable s) {
        listener.onTextChanged(s.toString());
    }
}
