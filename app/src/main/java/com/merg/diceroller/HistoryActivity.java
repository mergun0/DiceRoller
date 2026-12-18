package com.merg.diceroller;

import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.merg.diceroller.model.DiceMode;
import com.merg.diceroller.model.DiceRoll;
import com.merg.diceroller.repository.DiceRepository;
import java.util.Date;
import java.util.List;

public final class HistoryActivity extends AppCompatActivity {
    private DiceRepository repository;
    private LinearLayout historyList;
    private ScrollView historyScroll;
    private TextView emptyText;
    private TextView clearButton;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);
        repository = new DiceRepository(this);
        historyList = findViewById(R.id.historyList);
        historyScroll = findViewById(R.id.historyScroll);
        emptyText = findViewById(R.id.emptyText);
        clearButton = findViewById(R.id.clearButton);
        setupInsets();
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        clearButton.setOnClickListener(v -> confirmClearHistory());
    }

    @Override protected void onResume() {
        super.onResume();
        renderHistory();
    }

    private void setupInsets() {
        View root = findViewById(R.id.historyRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), bars.top, v.getPaddingRight(), bars.bottom);
            return insets;
        });
    }

    private void renderHistory() {
        List<DiceRoll> rolls = repository.history();
        historyList.removeAllViews();
        boolean empty = rolls.isEmpty();
        emptyText.setVisibility(empty ? View.VISIBLE : View.GONE);
        historyScroll.setVisibility(empty ? View.GONE : View.VISIBLE);
        clearButton.setEnabled(!empty);
        clearButton.setAlpha(empty ? 0.45f : 1f);
        for (DiceRoll roll : rolls) historyList.addView(createHistoryRow(roll));
    }

    private View createHistoryRow(DiceRoll roll) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(10);
        card.setLayoutParams(cardParams);
        card.setCardBackgroundColor(getColor(R.color.surface_card));
        card.setCardElevation(0f);
        card.setRadius(dp(8));
        card.setStrokeColor(getColor(R.color.outline_soft));
        card.setStrokeWidth(dp(1));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(14), dp(18), dp(14));

        String result = roll.mode == DiceMode.DOUBLE
                ? getString(R.string.double_roll_format, roll.first, roll.second, roll.total())
                : getString(R.string.single_roll_format, roll.first);
        String time = DateFormat.getTimeFormat(this).format(new Date(roll.timestamp));

        TextView resultText = new TextView(this);
        resultText.setText(result);
        resultText.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleMedium);
        resultText.setTextColor(getColor(R.color.text_primary));

        TextView timeText = new TextView(this);
        timeText.setText(time);
        timeText.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodySmall);
        timeText.setTextColor(getColor(R.color.text_secondary));
        timeText.setPadding(0, dp(3), 0, 0);

        content.addView(resultText);
        content.addView(timeText);
        card.addView(content);
        card.setContentDescription(result + ", " + time);
        return card;
    }

    private void confirmClearHistory() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.clear_history)
                .setMessage(R.string.clear_history_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.clear, (dialog, which) -> {
                    repository.clearHistory();
                    renderHistory();
                })
                .show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
