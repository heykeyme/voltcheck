package com.example.voltcheck.activity;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.voltcheck.R;
import com.example.voltcheck.ui.BottomNav;
import com.example.voltcheck.ui.WindowInsetsHelper;

/**
 * Screen 08: ABOUT. Student info, how-to-use instructions, tariff table and copyright.
 * The GitHub link is clickable through android:autoLink="web" in the layout.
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
    }
}
