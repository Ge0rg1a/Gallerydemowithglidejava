package com.example.gallerydemowithglidejava;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class FastScroller extends View {

    private static final int SCROLLBAR_WIDTH = 24;
    private static final int MIN_THUMB_HEIGHT = 80;
    private static final int HIDE_DELAY = 1500;

    private RecyclerView recyclerView;
    private Paint thumbPaint;
    private Paint trackPaint;
    private int thumbHeight;
    private float thumbY;
    private boolean isDragging = false;
    private float lastY;
    private boolean isVisible = false;
    private Handler handler = new Handler(Looper.getMainLooper());

    private Runnable hideRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isDragging) {
                isVisible = false;
                invalidate();
            }
        }
    };

    public FastScroller(Context context) {
        super(context);
        init();
    }

    public FastScroller(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public FastScroller(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        thumbPaint = new Paint();
        thumbPaint.setAntiAlias(true);
        thumbPaint.setColor(0x80000000);

        trackPaint = new Paint();
        trackPaint.setAntiAlias(true);
        trackPaint.setColor(0x20000000);
    }

    public void setRecyclerView(RecyclerView recyclerView) {
        this.recyclerView = recyclerView;
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (!isDragging) {
                    showScrollbar();
                }
                invalidate();
            }

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == RecyclerView.SCROLL_STATE_IDLE && !isDragging) {
                    scheduleHide();
                }
            }
        });
    }

    private void showScrollbar() {
        isVisible = true;
        handler.removeCallbacks(hideRunnable);
    }

    private void scheduleHide() {
        handler.removeCallbacks(hideRunnable);
        handler.postDelayed(hideRunnable, HIDE_DELAY);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (recyclerView == null || getHeight() == 0 || !isVisible) {
            return;
        }

        int range = recyclerView.computeVerticalScrollRange();
        int extent = recyclerView.computeVerticalScrollExtent();

        if (range <= extent) {
            return;
        }

        int availableHeight = getHeight();
        float ratio = (float) extent / range;
        thumbHeight = Math.max(MIN_THUMB_HEIGHT, (int) (availableHeight * ratio));

        if (!isDragging) {
            int offset = recyclerView.computeVerticalScrollOffset();
            float maxOffset = range - extent;
            if (maxOffset > 0) {
                thumbY = (float) offset / maxOffset * (availableHeight - thumbHeight);
            }
        }

        float left = getWidth() - dpToPx(SCROLLBAR_WIDTH);
        float right = getWidth();

        canvas.drawRoundRect(left, 0, right, getHeight(), dpToPx(6), dpToPx(6), trackPaint);
        canvas.drawRoundRect(left, thumbY, right, thumbY + thumbHeight, dpToPx(6), dpToPx(6), thumbPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (recyclerView == null) {
            return false;
        }

        float x = event.getX();
        float y = event.getY();
        float thumbLeft = getWidth() - dpToPx(SCROLLBAR_WIDTH);

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (x >= thumbLeft) {
                    isDragging = true;
                    lastY = y;
                    showScrollbar();
                    return true;
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (isDragging) {
                    float deltaY = y - lastY;
                    thumbY += deltaY;
                    thumbY = Math.max(0, Math.min(thumbY, getHeight() - thumbHeight));

                    int range = recyclerView.computeVerticalScrollRange();
                    int extent = recyclerView.computeVerticalScrollExtent();
                    int availableHeight = getHeight();

                    if (range > extent && availableHeight > thumbHeight) {
                        float scrollRatio = (float) (range - extent) / (availableHeight - thumbHeight);
                        recyclerView.scrollBy(0, (int) (deltaY * scrollRatio));
                    }

                    lastY = y;
                    invalidate();
                    return true;
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                isDragging = false;
                scheduleHide();
                invalidate();
                break;
        }

        return super.onTouchEvent(event);
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}