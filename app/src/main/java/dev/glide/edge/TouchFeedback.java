package dev.glide.edge;

import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.View;

// Only successful user adjustments produce ticks. External level updates stay silent.
final class TouchFeedback {
    private long last;
    private int step=-1;

    void tick(View view,boolean brightness,int value,int max) {
        long now=SystemClock.uptimeMillis();
        boolean end=value==0 || value==max;
        int bucket=brightness?value/5:value;
        if(now-last<45 || (!end && bucket==step && now-last<160)) return;
        step=bucket;
        last=now;
        view.performHapticFeedback(end?HapticFeedbackConstants.VIRTUAL_KEY:HapticFeedbackConstants.CLOCK_TICK);
    }
}
