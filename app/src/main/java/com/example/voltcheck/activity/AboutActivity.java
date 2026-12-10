package com.example.voltcheck.activity;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.voltcheck.R;
import com.example.voltcheck.ui.BottomNav;
import com.example.voltcheck.ui.UiUtils;
import com.example.voltcheck.ui.WindowInsetsHelper;

/**
 * Screen 08: ABOUT. Student info, how-to-use instructions, tariff table and copyright.
 * Tapping anywhere on the GitHub card (icon, text or arrow) opens the repository in a browser.
 * Edit your details in res/values/strings.xml.
 */
public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_about);
        WindowInsetsHelper.apply(this);
        BottomNav.setup(this, AboutActivity.class);

        TextView tvGithubUrl = findViewById(R.id.tvGithubUrl);
        tvGithubUrl.setPaintFlags(tvGithubUrl.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        findViewById(R.id.cardGithub).setOnClickListener(v -> openGithub());
    }

    /** Opens the GitHub repository in the phone's browser. */
    private void openGithub() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.github_url)));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            UiUtils.showError(this, R.string.error_no_browser);
        }
    }
}
