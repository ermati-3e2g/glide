package dev.glide.edge;

import android.app.*;
import android.content.*;
import android.os.*;
import android.provider.Settings;

// Run with the overlay permission and Start after restart enabled. Tests receiver
// wiring and service launch, not system delivery or OEM background restrictions.
public final class StartupCheck extends Instrumentation {
    @Override public void onCreate(Bundle args) {
        super.onCreate(args);
        start();
    }

    @Override public void onStart() {
        Bundle result=new Bundle();
        try {
            Context context=getTargetContext();
            Intent event=new Intent(Intent.ACTION_BOOT_COMPLETED).setPackage(context.getPackageName());
            if(context.getPackageManager().queryBroadcastReceivers(event,0).isEmpty())
                throw new AssertionError("Missing boot registration");
            if(!Settings.canDrawOverlays(context)) throw new AssertionError("No overlay access");
            startActivitySync(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            waitForIdleSync();
            runOnMainSync(()->{
                if(EdgeService.active()) throw new AssertionError("Already running");
                new Startup().onReceive(context,event);
            });
            boolean[] ready={false};
            for(int i=0;i<30&&!ready[0];i++) {
                SystemClock.sleep(100);
                runOnMainSync(()->ready[0]=EdgeService.active());
            }
            if(!ready[0]) throw new AssertionError("Service failed to start");
            result.putString("stream","PASS: registered receiver launched the overlay service");
            finish(Activity.RESULT_OK,result);
        } catch(Throwable error) {
            result.putString("stream",error.toString());
            finish(Activity.RESULT_CANCELED,result);
        }
    }
}
