package com.acadhub.app.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;
import androidx.annotation.Nullable;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class GitHubGridView extends View {

    private final Paint paint = new Paint();
    private List<Integer> contributionCounts = new ArrayList<>();
    private final float cellSize;
    private final float gap;

    public GitHubGridView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        DisplayMetrics dm = getResources().getDisplayMetrics();
        cellSize = 14 * dm.density;
        gap = 3 * dm.density;
    }

    public void setContributions(JSONArray contributions) {
        contributionCounts.clear();
        // Get last 70 days
        int start = Math.max(0, contributions.length() - 70);
        for (int i = start; i < contributions.length(); i++) {
            try {
                contributionCounts.add(contributions.getJSONObject(i).getInt("count"));
            } catch (JSONException e) {
                contributionCounts.add(0);
            }
        }
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = (int) (10 * cellSize + 9 * gap);
        int height = (int) (7 * cellSize + 6 * gap);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (contributionCounts.isEmpty()) return;

        for (int i = 0; i < contributionCounts.size(); i++) {
            int col = i / 7;
            int row = i % 7;

            float left = col * (cellSize + gap);
            float top = row * (cellSize + gap);
            float right = left + cellSize;
            float bottom = top + cellSize;

            paint.setColor(getColorForCount(contributionCounts.get(i)));
            canvas.drawRoundRect(left, top, right, bottom, 4, 4, paint);
        }
    }

    private int getColorForCount(int count) {
        if (count == 0) return Color.parseColor("#1a1a1a");
        if (count <= 3) return Color.parseColor("#0e4429");
        if (count <= 6) return Color.parseColor("#006d32");
        if (count <= 9) return Color.parseColor("#26a641");
        return Color.parseColor("#39d353");
    }
}