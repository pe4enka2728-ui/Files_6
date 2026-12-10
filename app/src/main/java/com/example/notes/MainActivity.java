package com.example.notes;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {
    private static final String FILE_NAME = "document.txt";
    private static final String BOLD = "bold";
    private static final String LARGE_TEXT = "large_text";

    private EditText editor;
    private TextView textView;
    private CheckBox bold;
    private CheckBox largeText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editor = findViewById(R.id.editor);
        textView = findViewById(R.id.text);
        bold = findViewById(R.id.bold);
        largeText = findViewById(R.id.large_text);

        bold.setOnCheckedChangeListener((button, checked) -> {
            int style = checked ? Typeface.BOLD : Typeface.NORMAL;
            editor.setTypeface(Typeface.DEFAULT, style);
            textView.setTypeface(Typeface.DEFAULT, style);
        });
        largeText.setOnCheckedChangeListener((button, checked) -> {
            int size = checked ? 24 : 18;
            editor.setTextSize(size);
            textView.setTextSize(size);
        });
    }

    public void saveText(View view) {
        try (FileOutputStream stream = openFileOutput(FILE_NAME, MODE_PRIVATE)) {
            String text = editor.getText().toString();
            stream.write(text.getBytes(StandardCharsets.UTF_8));
        } catch (IOException ex) {
            Toast.makeText(this, ex.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        getPreferences(MODE_PRIVATE).edit()
                .putBoolean(BOLD, bold.isChecked())
                .putBoolean(LARGE_TEXT, largeText.isChecked())
                .apply();
        Toast.makeText(this, R.string.file_saved, Toast.LENGTH_SHORT).show();
    }

    public void openText(View view) {
        if (!getFileStreamPath(FILE_NAME).exists()) {
            return;
        }

        StringBuilder text = new StringBuilder();
        try (FileInputStream stream = openFileInput(FILE_NAME);
             InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            char[] buffer = new char[1024];
            int count;
            while ((count = reader.read(buffer)) != -1) {
                text.append(buffer, 0, count);
            }
        } catch (IOException ex) {
            Toast.makeText(this, ex.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        editor.setText(text);
        textView.setText(text);
        bold.setChecked(getPreferences(MODE_PRIVATE).getBoolean(BOLD, false));
        largeText.setChecked(getPreferences(MODE_PRIVATE).getBoolean(LARGE_TEXT, false));
    }
}
