package dev.glide.edge;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.hardware.display.DisplayManager;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.view.accessibility.AccessibilityManager;
import android.widget.*;

import static android.view.WindowManager.LayoutParams.*;
import static dev.glide.edge.Art.*;

public final class EdgeService extends Service implements SharedPreferences.OnSharedPreferenceChangeListener {
    static final String PREFS="edge", RIGHT="right", OPACITY="opacity", HEIGHT="height", TIME="time";
    static final String CHANGED="dev.glide.edge.STATUS";
    private static final String STOP="dev.glide.edge.STOP";
    private static boolean running;
    static boolean active() { return running; }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable close = this::collapse;
    private WindowManager wm;
    private WindowManager.LayoutParams params;
    private Context window;
    private FrameLayout root;
    private SharedPreferences prefs;
    private Levels levels;
    private Look look;
    private Panel controls;
    private int available, screenWidth, physicalWidth, rotation, topInset;
    private DisplayCutout cutout;
    private String positionKey=HEIGHT;
    private final DisplayManager.DisplayListener rotations=new DisplayManager.DisplayListener() {
        @Override public void onDisplayAdded(int id) {}
        @Override public void onDisplayRemoved(int id) {}
        @Override public void onDisplayChanged(int id) {
            if (id==Display.DEFAULT_DISPLAY && running && window.getDisplay().getRotation()!=rotation)
                relayout();
        }
    };
    private boolean expanded, moving, holding;
    private float pressX,pressY;
    private final Runnable settingsShortcut=()->{
        if(!holding || !running || !root.isAttachedToWindow()) return;
        if(getSystemService(KeyguardManager.class).isKeyguardLocked()) return;
        // Cancel the child first so lifting a stationary finger cannot also
        // tap a rail, send a playback command or reopen the panel.
        long now=SystemClock.uptimeMillis();
        MotionEvent cancel=MotionEvent.obtain(now,now,MotionEvent.ACTION_CANCEL,0,0,0);
        root.dispatchTouchEvent(cancel);
        cancel.recycle();
        if(look.haptics) root.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        collapse();
        startActivity(new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                |Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP));
    };

    private final BroadcastReceiver sleep = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            levels.cancelLightCheck();
            handler.removeCallbacks(settingsShortcut);
            collapse();
        }
    };

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        window = createWindowContext(getSystemService(android.hardware.display.DisplayManager.class)
                .getDisplay(Display.DEFAULT_DISPLAY), TYPE_APPLICATION_OVERLAY, null);
        wm = window.getSystemService(WindowManager.class);
        getSystemService(DisplayManager.class).registerDisplayListener(rotations,handler);
        levels = new Levels(this);
        prefs = getSharedPreferences(PREFS,MODE_PRIVATE);
        look = new Look(prefs,Look.isDay(prefs,getResources().getConfiguration()));
        prefs.registerOnSharedPreferenceChangeListener(this);
        registerReceiver(sleep,new IntentFilter(Intent.ACTION_SCREEN_OFF));
    }

    // The user selects a physical screen edge, independent of reading direction.
    @android.annotation.SuppressLint("RtlHardcoded")
    @Override public int onStartCommand(Intent intent, int flags, int id) {
        if ((intent != null && STOP.equals(intent.getAction())) || !Settings.canDrawOverlays(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (running) return START_STICKY;
        NotificationChannel channel = new NotificationChannel("edge","Edge controls",NotificationManager.IMPORTANCE_LOW);
        channel.setShowBadge(false);
        getSystemService(NotificationManager.class).createNotificationChannel(channel);
        PendingIntent settings = PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stop = PendingIntent.getService(this,1,new Intent(this,EdgeService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE);
        Notification notification = new Notification.Builder(this,"edge")
                .setSmallIcon(R.drawable.status).setContentTitle("Glide is on")
                .setContentText("Tap for edge settings").setOngoing(true).setContentIntent(settings)
                .addAction(new Notification.Action.Builder(null,"Stop",stop).build()).build();
        startForeground(10,notification);

        params = new WindowManager.LayoutParams(1,1,TYPE_APPLICATION_OVERLAY,
                FLAG_NOT_FOCUSABLE | FLAG_NOT_TOUCH_MODAL | FLAG_WATCH_OUTSIDE_TOUCH,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.LEFT;
        params.setFitInsetsTypes(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
        params.setFitInsetsIgnoringVisibility(true);
        params.layoutInDisplayCutoutMode=LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        params.setTitle("Glide edge controls");
        root = new FrameLayout(window) {
            final int slop=ViewConfiguration.get(window).getScaledTouchSlop();
            @Override public boolean dispatchTouchEvent(MotionEvent e) {
                int action = e.getActionMasked();
                if (action == MotionEvent.ACTION_OUTSIDE) {
                    if (expanded && !holding && !look.pinned) collapse();
                    return false;
                }
                if (action == MotionEvent.ACTION_DOWN) {
                    holding = true;
                    handler.removeCallbacks(close);
                    pressX=e.getRawX(); pressY=e.getRawY();
                    handler.removeCallbacks(settingsShortcut);
                    handler.postDelayed(settingsShortcut,ViewConfiguration.getLongPressTimeout());
                } else if (action!=MotionEvent.ACTION_MOVE || Math.abs(e.getRawX()-pressX)>slop
                        || Math.abs(e.getRawY()-pressY)>slop) {
                    handler.removeCallbacks(settingsShortcut);
                }
                super.dispatchTouchEvent(e);
                if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_UP) {
                    holding = false;
                    if (expanded) scheduleClose();
                }
                return true; // Include the case around the controls.
            }
        };
        measureScreen();
        showHandle();
        try {
            wm.addView(root,params);
        } catch (WindowManager.BadTokenException | SecurityException e) {
            Toast.makeText(this,"Allow Glide to display over other apps",Toast.LENGTH_LONG).show();
            stopSelf();
            return START_NOT_STICKY;
        }
        status(true);
        return START_STICKY;
    }

    private void status(boolean on) {
        running = on;
        sendBroadcast(new Intent(CHANGED).setPackage(getPackageName()));
    }

    private int d(float size) { return dp(window,size); }
    private boolean right() { return prefs.getBoolean(RIGHT,true); }
    private int limit() { return Math.max(1,available-d(look.handleHeight()+16)); }
    private int top() { return d(8)+Math.round(limit()*prefs.getInt(positionKey,prefs.getInt(HEIGHT,60))/100f); }

    private void measureScreen() {
        WindowMetrics metrics = wm.getCurrentWindowMetrics();
        rotation=window.getDisplay().getRotation();
        positionKey=metrics.getBounds().width()>metrics.getBounds().height()?"landHeight":HEIGHT;
        Insets insets = metrics.getWindowInsets().getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
        cutout=metrics.getWindowInsets().getDisplayCutout();
        topInset=insets.top;
        available = metrics.getBounds().height() - topInset - insets.bottom;
        physicalWidth=metrics.getBounds().width();
        screenWidth = physicalWidth - insets.left - insets.right;
    }

    // A landscape punch hole occupies only part of an edge. Move around that
    // rectangle vertically instead of reserving the entire strip on that side.
    private int handleTop(int x,int y,int height) {
        if(cutout==null) return y;
        Rect hole=right()?cutout.getBoundingRectRight():cutout.getBoundingRectLeft();
        if(hole.isEmpty()) return y;
        int center=right()?x+params.width-d(5):x+d(5);
        int gap=d(6);
        if(center+gap<=hole.left || center-gap>=hole.right) return y;
        int above=hole.top-topInset-height-gap,below=hole.bottom-topInset+gap;
        if(y<=above || y>=below) return y;
        if(above<d(8)) return Math.min(below,limit()+d(8));
        return below>limit()+d(8)||y-above<=below-y?above:below;
    }

    private void position(int width, int height, int top, int gap) {
        params.width = width;
        params.height = height;
        params.x = right() ? (expanded?screenWidth:physicalWidth)-width-gap : gap;
        applyPosition(params.x,top);
    }

    private void applyPosition(int x,int top) {
        params.x = x;
        params.y = expanded?top:handleTop(x,top,params.height);
        if (running) {
            try { wm.updateViewLayout(root,params); }
            catch (IllegalArgumentException | SecurityException e) { stopSelf(); }
        }
    }

    private boolean landscape() { return screenWidth>available; }

    private void showHandle() {
        params.setFitInsetsSides(WindowInsets.Side.TOP | WindowInsets.Side.BOTTOM);
        handler.removeCallbacks(settingsShortcut);
        root.removeAllViews();
        int bar=d(22), height=d(look.handleHeight());
        EdgeHandle handle=new EdgeHandle(window,new EdgeHandle.Host() {
            private TextView bubble;
            private int start=top();
            @Override public void open() { expand(); }
            @Override public void slideAcross(int dx,boolean save) {
                int span=Math.max(0,physicalWidth-bar);
                int x=Math.max(0,Math.min(span,(right()?span:0)+dx));
                if(!save) {
                    applyPosition(x,start);
                    return;
                }
                boolean destination=x*2>=span;
                if(destination==right()) position(bar,height,start,0);
                else prefs.edit().putBoolean(RIGHT,destination).apply();
            }
            @Override public void move(int dy,boolean save) {
                position(bar,height,Math.max(d(8),Math.min(limit()+d(8),start+dy)),0);
                if(save) {
                    if(dy==0) return;
                    int percent=Math.round(100f*(params.y-d(8))/limit());
                    moving=true;
                    prefs.edit().putInt(positionKey,percent).apply();
                    moving=false;
                    start=top();
                    position(bar,height,start,0);
                }
            }
            @Override public void readout(boolean light,int value) {
                if(bubble==null) {
                    bubble=new TextView(window);
                    bubble.setGravity(Gravity.CENTER);
                    bubble.setTextSize(14);
                    bubble.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
                    bubble.setTextColor(Look.readable(look.color(light),INK));
                    bubble.setBackground(round(window,0xee10171d,21));
                    bubble.setAlpha(look.opacity);
                    root.addView(bubble,new FrameLayout.LayoutParams(d(134),d(40),
                            Gravity.CENTER_VERTICAL|(right()?Gravity.START:Gravity.END)));
                    position(bar+d(146),height,start,0);
                }
                bubble.setText(getString(light?R.string.light_value:R.string.audio_value,value));
            }
            @Override public void endSwipe() {
                if(bubble!=null) {
                    root.removeView(bubble);
                    bubble=null;
                    position(bar,height,start,0);
                }
            }
        },look,levels,right(),prefs.getInt(OPACITY,40)/100f);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        root.addView(handle,new FrameLayout.LayoutParams(bar,height,right()?Gravity.END:Gravity.START));
        position(bar,height,top(),0);
    }

    private int travel(boolean horizontal) {
        return Math.max(0,(horizontal?screenWidth-controls.width:available-controls.height)-2*d(6));
    }

    private int coordinate(boolean horizontal) {
        int initial=horizontal?(right()?100:0):50;
        int percent=prefs.getInt(Look.axis(landscape(),horizontal),initial);
        return d(6)+Math.round(travel(horizontal)*percent/100f);
    }

    private void enableDragging(View grip) {
        grip.setOnClickListener(v->collapse());
        grip.setOnTouchListener(new View.OnTouchListener() {
            int left,top;
            float x,y;
            boolean dragged;
            final int slop=ViewConfiguration.get(window).getScaledTouchSlop();
            @Override public boolean onTouch(View v,MotionEvent event) {
                switch(event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN -> {
                        left=params.x; top=params.y;
                        x=event.getRawX(); y=event.getRawY(); dragged=false;
                    }
                    case MotionEvent.ACTION_MOVE -> {
                        int dx=Math.round(event.getRawX()-x),dy=Math.round(event.getRawY()-y);
                        if(Math.abs(dx)>slop||Math.abs(dy)>slop) dragged=true;
                        if(dragged) applyPosition(Math.max(d(6),Math.min(d(6)+travel(true),left+dx)),
                                Math.max(d(6),Math.min(d(6)+travel(false),top+dy)));
                    }
                    case MotionEvent.ACTION_UP -> {
                        if(!dragged) v.performClick();
                        else {
                            moving=true;
                            prefs.edit().putInt(Look.axis(landscape(),true),
                                    Math.round(100f*(params.x-d(6))/Math.max(1,travel(true))))
                                .putInt(Look.axis(landscape(),false),
                                    Math.round(100f*(params.y-d(6))/Math.max(1,travel(false)))).apply();
                            moving=false;
                        }
                    }
                    case MotionEvent.ACTION_CANCEL -> applyPosition(left,top);
                }
                return true;
            }
        });
    }

    private void expand() {
        if (expanded || !running) return;
        expanded=true;
        params.setFitInsetsSides(WindowInsets.Side.TOP | WindowInsets.Side.BOTTOM
                | WindowInsets.Side.LEFT | WindowInsets.Side.RIGHT);
        root.removeAllViews();
        controls = new Panel(window,levels,look,right(),available-d(12));
        LinearLayout panel = controls.view;
        if (controls.light!=null && !levels.canAdjustLight()) {
            controls.light.setAlpha(.45f);
            controls.light.setContentDescription("Brightness needs permission in Glide");
        }
        int height = controls.height;
        int width = controls.width;
        root.addView(panel,MATCH_PARENT,MATCH_PARENT);
        if(look.placement==Look.FOLLOW) {
            position(width,height,Math.max(d(6),Math.min(available-height-d(6),
                    top()+d(look.handleHeight()/2f)-height/2)),d(8));
        } else {
            params.width=width;
            params.height=height;
            applyPosition(coordinate(true),coordinate(false));
            if(controls.grip!=null) enableDragging(controls.grip);
        }
        panel.setPivotX(right()?width:0);
        panel.setPivotY(height/2f);
        panel.setScaleX(.86f); panel.setScaleY(.9f); panel.setAlpha(.15f*look.opacity);
        panel.animate().scaleX(1).scaleY(1).alpha(look.opacity).setDuration(145).start();
        scheduleClose();
        handler.postDelayed(sync,380);
    }

    private final Runnable sync = new Runnable() {
        @Override public void run() {
            if (!expanded) return;
            controls.refresh();
            handler.postDelayed(this,240);
        }
    };

    private void scheduleClose() {
        handler.removeCallbacks(close);
        if(look.pinned) return;
        int timeout = getSystemService(AccessibilityManager.class).getRecommendedTimeoutMillis(
                prefs.getInt(TIME,3)*1000,AccessibilityManager.FLAG_CONTENT_CONTROLS);
        handler.postDelayed(close,timeout);
    }

    private void collapse() {
        if (!expanded) return;
        handler.removeCallbacks(close);
        handler.removeCallbacks(sync);
        expanded = holding = false;
        controls = null;
        showHandle();
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences p, String key) {
        look = new Look(p,Look.isDay(p,getResources().getConfiguration()));
        if (running && !moving) {
            if(Look.axis(landscape(),true).equals(key)||Look.axis(landscape(),false).equals(key)) {
                if(expanded && look.placement!=Look.FOLLOW) applyPosition(coordinate(true),coordinate(false));
                return;
            }
            if (expanded) collapse();
            else showHandle();
        }
    }

    @Override public void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        if(prefs==null) return;
        boolean day=Look.isDay(prefs,config);
        boolean reopen=expanded && look.day!=day && window.getDisplay().getRotation()==rotation;
        look=new Look(prefs,day);
        relayout();
        if(reopen && running) expand();
    }

    private void relayout() {
        if (running) {
            moving=holding=false;
            measureScreen();
            if (expanded) collapse();
            else showHandle();
        }
    }

    @Override public void onDestroy() {
        levels.cancelLightCheck();
        getSystemService(DisplayManager.class).unregisterDisplayListener(rotations);
        handler.removeCallbacksAndMessages(null);
        prefs.unregisterOnSharedPreferenceChangeListener(this);
        unregisterReceiver(sleep);
        if (running) {
            wm.removeViewImmediate(root);
            status(false);
        }
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }
}
