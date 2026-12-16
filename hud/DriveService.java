package pl.yfree.hud;

import android.accessibilityservice.AccessibilityService;
import android.app.*;
import android.content.*;
import android.hardware.*;
import android.os.*;
import android.provider.Settings;
import android.view.accessibility.*;
import android.widget.Toast;

public final class DriveService extends AccessibilityService {
    private static final String YAN="pl.neptis.yanosik.mobi.android";
    private static DriveService active;
    private static final String[] KEYS={"motion","map","lock"};
    private final Handler h=new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;
    private SensorManager sensors;
    private Sensor motion;
    private PowerManager power;
    private DriveState state;
    private boolean armed,starting,registered;
    private long mapUntil;
    private static long now(){return SystemClock.elapsedRealtime();}
    private boolean option(int i){return prefs.getBoolean(KEYS[i],i!=0);}
    private final TriggerEventListener travel=new TriggerEventListener(){
        public void onTrigger(TriggerEvent e){
            h.post(()->{
                armed=false;
                if(active==DriveService.this && option(0) && !power.isInteractive())begin(false);
            });
        }
    };
    private void arm(){
        if(motion==null)return;
        boolean want=option(0) && !power.isInteractive() && !starting;
        if(!want && armed){sensors.cancelTriggerSensor(travel,motion);armed=false;}
        if(want && !armed)armed=sensors.requestTriggerSensor(travel,motion);
    }
    private final BroadcastReceiver screen=new BroadcastReceiver(){
        public void onReceive(Context c,Intent i){
            if(Intent.ACTION_SCREEN_OFF.equals(i.getAction())){
                cancelStart();
            }
            arm();
        }
    };
    protected void onServiceConnected(){
        if(active==this)return;
        prefs=getSharedPreferences("drive",MODE_PRIVATE);
        power=getSystemService(PowerManager.class);
        sensors=getSystemService(SensorManager.class);
        motion=sensors.getDefaultSensor(Sensor.TYPE_SIGNIFICANT_MOTION);
        int count=Settings.Global.getInt(getContentResolver(),Settings.Global.BOOT_COUNT,-1);
        boolean reboot=DriveState.reboot(prefs.getInt("boot",-1),count);
        prefs.edit().putInt("boot",count).apply();
        boolean plugged=((PowerMonitor)getApplication()).plugged;
        state=new DriveState(plugged,reboot?0:prefs.getLong("due",0),now());
        IntentFilter filter=new IntentFilter(Intent.ACTION_SCREEN_OFF);
        filter.addAction(Intent.ACTION_SCREEN_ON);
        registerReceiver(screen,filter);
        registered=true;
        active=this;
        if(reboot)begin(true);
        else {schedule();arm();}
    }
    static void battery(boolean plugged){
        DriveService s=active;
        if(s==null)return;
        long before=s.state.deadline;
        if(s.state.change(plugged,now())==DriveState.NORMAL)s.begin(false);
        else if(before!=s.state.deadline)s.schedule();
    }
    private final Runnable sleep=()->{
        if(!state.expire(now()))return;
        schedule();
        if(option(2) && Hud.foreground && power.isInteractive() &&
                !((PowerMonitor)getApplication()).plugged)
            performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
    };
    private void schedule(){
        h.removeCallbacks(sleep);
        prefs.edit().putLong("due",state.deadline).apply();
        if(state.deadline!=0 && option(2))h.postDelayed(sleep,Math.max(0,state.deadline-now()));
    }
    private void showHud(){
        try{
            startActivity(new Intent(this,Hud.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }catch(ActivityNotFoundException|SecurityException ex){
            Toast.makeText(this,"Nie można otworzyć HUD",Toast.LENGTH_SHORT).show();
        }
    }
    static boolean waking(){return active!=null && active.starting;}
    private final Runnable launch=()->{
        Intent intent=getPackageManager().getLaunchIntentForPackage(YAN);
        if(intent==null)return;
        try{
            if(option(1))mapUntil=now()+20000;
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            if(option(1) && !h.hasCallbacks(this.scan))h.postDelayed(this.scan,600);
        }catch(ActivityNotFoundException|SecurityException ex){mapUntil=0;}
    };
    private final Runnable finishStart=()->{
        showHud();
        starting=false;
        mapUntil=0;
        arm();
    };
    private void cancelStart(){
        h.removeCallbacks(scan);
        h.removeCallbacks(launch);
        h.removeCallbacks(finishStart);
        starting=false;
        mapUntil=0;
    }
    private void begin(boolean boot){
        int delay=state.start(boot,now());
        schedule();
        if(starting)return;
        starting=true;
        arm();
        showHud();
        h.postDelayed(launch,800);
        h.postDelayed(finishStart,800+delay*1000L);
    }
    public void onAccessibilityEvent(AccessibilityEvent event){
        if(starting && mapUntil!=0 && YAN.equals(String.valueOf(event.getPackageName())) && !h.hasCallbacks(scan))
            h.postDelayed(scan,150);
    }
    private final Runnable scan=new Runnable(){
        public void run(){
            if(!starting || now()>=mapUntil || !option(1))return;
            tryMap();
            if(mapUntil!=0)h.postDelayed(this,500);
        }
    };
    private void tryMap(){
        if(!starting || now()>=mapUntil || !option(1))return;
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null || !YAN.equals(String.valueOf(root.getPackageName())))return;
        // Virtual nodes in Compose may be absent from findAccessibilityNodeInfosByText.
        java.util.ArrayDeque<AccessibilityNodeInfo> queue=new java.util.ArrayDeque<>();
        queue.add(root);
        int remaining=400;
        while(!queue.isEmpty() && remaining-->0){
            AccessibilityNodeInfo node=queue.remove();
            for(int i=0;i<node.getChildCount() && queue.size()<400;i++){
                AccessibilityNodeInfo child=node.getChild(i);
                if(child!=null)queue.add(child);
            }
            if(!"Mapa".equalsIgnoreCase(String.valueOf(node.getText()).trim()) || !node.isVisibleToUser())continue;
            for(int i=0;i<4 && node!=null;i++,node=node.getParent()){
                if(!YAN.equals(String.valueOf(node.getPackageName())))break;
                if(node.isClickable() && node.isEnabled() && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)){
                    mapUntil=0;
                    return;
                }
            }
        }
    }
    public void onInterrupt(){cancelStart();}
    private void clear(){
        if(active==this)active=null;
        if(registered){unregisterReceiver(screen);registered=false;}
        if(armed){sensors.cancelTriggerSensor(travel,motion);armed=false;}
        cancelStart();
        h.removeCallbacksAndMessages(null);
    }
    public boolean onUnbind(Intent intent){
        clear();
        return super.onUnbind(intent);
    }
    public void onDestroy(){clear();super.onDestroy();}

    static void settings(Hud hud){
        SharedPreferences p=hud.getSharedPreferences("drive",MODE_PRIVATE);
        boolean supported=hud.getSystemService(SensorManager.class).getDefaultSensor(Sensor.TYPE_SIGNIFICANT_MOTION)!=null;
        String[] options={supported?"Wybudzaj przy przemieszczaniu":"Ruch niedostępny na tym urządzeniu",
            "Klikaj „Mapa” w Yanosiku przy starcie","Blokuj ekran HUD po 5 min bez zasilania"};
        boolean[] checked={supported && p.getBoolean(KEYS[0],false),p.getBoolean(KEYS[1],true),p.getBoolean(KEYS[2],true)};
        new AlertDialog.Builder(hud).setTitle("Automatyzacja  •  "+(active==null?"wyłączona":"aktywna"))
            .setMultiChoiceItems(options,checked,(d,i,on)->{
                if(i==0 && !supported){((AlertDialog)d).getListView().setItemChecked(0,false);return;}
                p.edit().putBoolean(KEYS[i],on).apply();
                if(active!=null){active.arm();active.schedule();}
            })
            .setNeutralButton("Usługa Androida",(d,i)->new AlertDialog.Builder(hud)
                .setTitle("YF HUD – automatyzacja")
                .setMessage("Wyłącz makra YF w MacroDroid. W Ułatwieniach dostępu włącz usługę YF HUD. Po podłączeniu zasilania lub restarcie otworzy Yanosika i HUD. Może blokować ekran oraz odczytywać widok Yanosika, by kliknąć „Mapa”. Treść ekranu nie jest zapisywana ani wysyłana.")
                .setPositiveButton("Ustawienia",(dialog,id)->hud.startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)))
                .setNegativeButton("Wróć",null).show())
            .setNegativeButton("Test startu",(d,i)->{
                if(active!=null)active.begin(false);
                else hud.message("Włącz usługę YF HUD w Ułatwieniach dostępu");
            }).setPositiveButton("Gotowe",null).show();
    }
}
