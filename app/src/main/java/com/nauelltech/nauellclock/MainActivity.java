package com.nauelltech.nauellclock;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        TextView version = findViewById(R.id.version_text);
        version.setText(getString(R.string.version_label, BuildConfig.VERSION_NAME));
    }
}
