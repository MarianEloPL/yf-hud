package pl.yfree.hud;
import android.app.Application;
import android.os.*;
import android.content.*;

public final class PowerMonitor extends Application {
    Parking parking;
    int level=-1,status=BatteryManager.BATTERY_STATUS_UNKNOWN;
    boolean plugged;
    private SharedPreferences prefs;
    private final BroadcastReceiver receiver=new BroadcastReceiver(){
        public void onReceive(Context c,Intent i){ update(i); }
    };
    public void onCreate(){
        super.onCreate();
        prefs=getSharedPreferences("parking",MODE_PRIVATE);
        parking=new Parking(prefs.getString("history",""));
        update(registerReceiver(receiver,new IntentFilter(Intent.ACTION_BATTERY_CHANGED)));
    }
    void update(Intent state){
        if(state==null || !state.hasExtra(BatteryManager.EXTRA_PLUGGED))return;
        int raw=state.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);
        int scale=state.getIntExtra(BatteryManager.EXTRA_SCALE,100);
        level=scale>0 && raw>=0?Math.round(raw*100f/scale):-1;
        status=state.getIntExtra(BatteryManager.EXTRA_STATUS,BatteryManager.BATTERY_STATUS_UNKNOWN);
        plugged=state.getIntExtra(BatteryManager.EXTRA_PLUGGED,0)!=0;
        DriveService.battery(plugged);
        if(parking.observe(plugged,level,System.currentTimeMillis(),SystemClock.elapsedRealtime()))
            prefs.edit().putString("history",parking.save()).apply();
    }
}
