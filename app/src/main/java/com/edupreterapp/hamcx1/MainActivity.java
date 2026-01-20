package com.edupreterapp.hamcx1;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextFatigue, editTextTime;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextFatigue = findViewById(R.id.editTextFatigue);
        editTextTime = findViewById(R.id.editTextTime);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateRestWindow();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateRestWindow() {
        String fatigueStr = editTextFatigue.getText().toString().trim();
        String timeStr = editTextTime.getText().toString().trim();

        if (fatigueStr.isEmpty() || timeStr.isEmpty()) {
            Toast.makeText(this, "Enter both fatigue score and time of day.", Toast.LENGTH_SHORT).show();
            return;
        }

        int fatigue;
        try {
            fatigue = Integer.parseInt(fatigueStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter a valid fatigue score (1–10).", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fatigue < 1 || fatigue > 10) {
            resultText = "Fatigue must be 1–10.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
        Date now;
        try {
            now = sdf.parse(timeStr);
            if (now == null) throw new ParseException("Invalid",0);
        } catch (ParseException e) {
            Toast.makeText(this, "Time format: HH:mm (e.g. 15:30)", Toast.LENGTH_SHORT).show();
            resultText = "Invalid time format. Use HH:mm";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        // Model: fatigue 9–10: strong nap (50–70m); 7–8: 30–40m; 5–6: 15–25m; 3–4: microbreak (5–12m); 1–2: no rest needed
        int minM = 0, maxM = 0;
        String label = "";
        if (fatigue >= 9) { minM = 50; maxM = 70; label = "Long nap"; }
        else if (fatigue >= 7) { minM = 30; maxM = 40; label = "Power nap"; }
        else if (fatigue >= 5) { minM = 15; maxM = 25; label = "Short rest"; }
        else if (fatigue >= 3) { minM = 5; maxM = 12; label = "Microbreak"; }
        else { minM = 0; maxM = 0; label = "No rest needed"; }

        if (minM == 0) {
            resultText = "Optimal rest window: " + label;
        } else {
            // Compute optimal finish time
            Calendar cal = Calendar.getInstance();
            cal.setTime(now);
            cal.add(Calendar.MINUTE, maxM);

            String end = String.format(Locale.US, "%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE));
            resultText = "Optimal rest window: " + minM + "–" + maxM + " min (" + label + ")\nEnd by ~" + end;
        }
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("RestWindowX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextFatigue.setText("");
        editTextTime.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}