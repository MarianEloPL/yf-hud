package pl.yfree.hud;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.location.*;
import android.os.*;
import android.util.Rational;
import android.view.*;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.*;
import static android.Manifest.permission.*;

public class Hud extends Activity implements LocationListener {
    static boolean foreground;
    protected void onNewIntent(Intent i){
        super.onNewIntent(i);
        setTurnScreenOn(DriveService.waking());
    }
    protected void onPause(){
        foreground=false;
        setTurnScreenOn(false);
        super.onPause();
    }
    LocationManager gps;
    Panel panel;
    Location fix;
    boolean listening, started;
    int used, visible;
    PowerMonitor power;
    RoadLimits roads;
    void openMap(){
        try(android.content.res.AssetFileDescriptor asset=getAssets().openFd("roads.bin");
            java.io.FileInputStream in=new java.io.FileInputStream(asset.getFileDescriptor())){
            roads=new RoadLimits(in.getChannel().map(java.nio.channels.FileChannel.MapMode.READ_ONLY,
                asset.getStartOffset(),asset.getLength()));
        }catch(java.io.IOException|IllegalArgumentException ex){
            android.util.Log.e("YFMap","Offline map unavailable",ex);
        }
    }
    final TripSpeed trip=new TripSpeed();
    final GnssStatus.Callback satellites=new GnssStatus.Callback(){
        public void onSatelliteStatusChanged(GnssStatus st){
            visible=st.getSatelliteCount();used=0;
            for(int i=0;i<visible;i++)if(st.usedInFix(i))used++;
        }
    };
    final SimpleDateFormat clock=new SimpleDateFormat("HH:mm",Locale.ROOT);
    final Handler timer=new Handler(Looper.getMainLooper());
    final Runnable tick=new Runnable() {
        public void run(){ sync(); panel.invalidate(); timer.postDelayed(this,500); }
    };
    public void onCreate(Bundle b){
        super.onCreate(b);
        setTurnScreenOn(DriveService.waking());
        gps=getSystemService(LocationManager.class);
        power=(PowerMonitor)getApplication();
        openMap();
        panel=new Panel();
        setContentView(panel);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if(!allowed()) requestPermissions(new String[]{ACCESS_FINE_LOCATION,ACCESS_COARSE_LOCATION},1);
    }
    boolean allowed(){return checkSelfPermission(ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED;}
    public void onStart(){super.onStart();started=true;timer.post(tick);}
    public void onStop(){panel.page=-1;started=false;timer.removeCallbacks(tick);sync();super.onStop();}
    void sync(){
        boolean want=started && allowed() && getSystemService(PowerManager.class).isInteractive()
            && gps.isProviderEnabled(LocationManager.GPS_PROVIDER);
        if(want==listening)return;
        if(want){
            try {gps.requestLocationUpdates(LocationManager.GPS_PROVIDER,500,0,this);listening=true;
                gps.registerGnssStatusCallback(satellites,timer);}
            catch(SecurityException ignored){listening=false;}
        }else{if(roads!=null)roads.reset();trip.gap();gps.removeUpdates(this);gps.unregisterGnssStatusCallback(satellites);visible=used=0;fix=null;listening=false;}
    }
    public void onLocationChanged(Location l){
        if(!listening)return;
        fix=l;
        if(roads!=null){
            int kmh=speed();
            if(kmh<0)roads.reset();
            else{
                double bearing=l.hasBearing() && l.hasBearingAccuracy() && l.getBearingAccuracyDegrees()<=25 ?
                    l.getBearing():Double.NaN;
                roads.update(l.getLatitude(),l.getLongitude(),l.getAccuracy(),bearing,kmh,l.getElapsedRealtimeNanos()/1000000L);
            }
        }
        if(!l.isFromMockProvider() && speed()>=0)trip.sample(l.getElapsedRealtimeNanos()/1000000L,l.getSpeed());
        else trip.gap();
        panel.invalidate();
    }
    int speed(){
        if(fix==null || !fix.hasSpeed() || !fix.hasSpeedAccuracy() || !fix.hasAccuracy() || fix.getAccuracy()>40)return -1;
        return Speed.kmh(fix.getSpeed(),fix.getSpeedAccuracyMetersPerSecond(),
            (SystemClock.elapsedRealtimeNanos()-fix.getElapsedRealtimeNanos())/1000000L);
    }
    public void onProviderDisabled(String provider){if(roads!=null)roads.reset();fix=null;trip.gap();}
    public void onProviderEnabled(String provider){}
    public void onStatusChanged(String p,int s,Bundle b){}
    public void onWindowFocusChanged(boolean f){
        super.onWindowFocusChanged(f);
        if(f && !isInPictureInPictureMode())getWindow().getDecorView().setSystemUiVisibility(5894);
    }
    void map(){
        Intent i=getPackageManager().getLaunchIntentForPackage("pl.neptis.yanosik.mobi.android");
        if(i==null){message("Nie znaleziono Yanosika");return;}
        try {
            PictureInPictureParams.Builder params=new PictureInPictureParams.Builder().setAspectRatio(new Rational(16,9));
            if(Build.VERSION.SDK_INT>=31){
                setPictureInPictureParams(params.setAutoEnterEnabled(true).build());
                startActivity(i);
            }else if(enterPictureInPictureMode(params.build()))
                startActivity(i);
            else message("Włącz obraz w obrazie dla YF HUD");
        }catch(RuntimeException e){message("Nie udało się otworzyć małego okna");}
    }
    public void onResume(){
        super.onResume();
        foreground=true;
        if(Build.VERSION.SDK_INT>=31 && !isInPictureInPictureMode())
            setPictureInPictureParams(new PictureInPictureParams.Builder().setAutoEnterEnabled(false).build());
    }
    void message(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}

    class Panel extends View {
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        final int bg=0xff05090e, card=0xff111c27,white=0xfff5faff,grey=0xffa4bacd,
            mint=0xff50efd2,amber=0xffffc269,muted=0xff243545;
        final Typeface face=Typeface.create("sans-serif-medium",0),bold=Typeface.create("sans-serif",1);
        boolean night,details,showAverage;

        float scale,ox,oy;
        final RectF gpsKey=new RectF(374,87,511,201),statsKey=new RectF(523,87,660,201);
        final RectF dimKey=new RectF(374,213,511,332),mapKey=new RectF(523,213,660,332);
        void tile(Canvas c,RectF r,int color){box(c,r.left,r.top,r.right,r.bottom,18,color);}
        void dim(boolean value){
            night=value;
            invalidate();
        }
        Panel(){super(Hud.this);setClickable(true);}
        void box(Canvas c,float l,float t,float r,float b,float radius,int color){
            p.setColor(color);c.drawRoundRect(l,t,r,b,radius,radius,p);
        }
        void label(Canvas c,String s,float x,float y,float size,int color,boolean heavy){
            p.setTypeface(heavy?bold:face);p.setTextAlign(Paint.Align.CENTER);p.setColor(color);p.setTextSize(size);
            c.drawText(s,x,y-(p.descent()+p.ascent())/2,p);
        }
        void line(Canvas c,float x,float y,float a,float b,float width,int color){
            p.setColor(color);p.setStrokeWidth(width);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y,a,b,p);
        }
        void circle(Canvas c,float x,float y,float radius,int color){
            p.setColor(color);c.drawCircle(x,y,radius,p);
        }
        int limitFor(int v){
            return v<0 || roads==null?0:roads.current(SystemClock.elapsedRealtime());
        }
        int warningColor(int v,int limit){
            int level=RoadLimits.warning(v,limit);
            return level==2?0xffff3b42:level==1?0xffffdb23:mint;
        }
        void gauge(Canvas c,int v){
            int limit=limitFor(v),ring=warningColor(v,limit);
            circle(c,400,188,144,0xff0a131d);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(10);p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(ring==mint?muted:ring);c.drawArc(255,43,545,333,140,260,false,p);
            p.setColor(ring);
            if(v>=0)c.drawArc(255,43,545,333,140,Math.max(1,Math.min(v,180)*260f/180),false,p);
            p.setStyle(Paint.Style.FILL);
            for(int i=0;i<=36;i++){
                double a=Math.toRadians(140+i*260f/36);
                float x=(float)Math.cos(a),y=(float)Math.sin(a);
                int r=i%6==0?169:161;
                line(c,400+155*x,188+155*y,400+r*x,188+r*y,i%6==0?3:1.5f,
                    v>=i*5?ring:(i%6==0?grey:muted));
            }
            boolean simulated=v>=0 && fix!=null && fix.isFromMockProvider();
            label(c,simulated?"SYMULACJA GPS":"PRĘDKOŚĆ",400,95,14,simulated?amber:grey,true);
            if(v<0){
                box(c,324,169,386,187,4,white);box(c,414,169,476,187,4,white);
            }else label(c,Integer.toString(v),400,174,v>99?137:158,white,true);
            label(c,"km/h",400,253,24,ring,true);
            label(c,"0",300,320,15,grey,true);label(c,"180",500,320,15,grey,true);
            if(limit>0){
                circle(c,400,311,39,0xffed2637);
                circle(c,400,311,32,0xffffffff);
                label(c,Integer.toString(limit),400,310,limit>=100?30:39,0xff080808,true);
            }else{
                label(c,"LIMIT  —",400,311,16,grey,true);
            }
        }
        void nav(Canvas c,float x,float y){
            Path arrow=new Path();
            arrow.moveTo(x+21,y-22);arrow.lineTo(x+5,y+22);arrow.lineTo(x-3,y+4);
            arrow.lineTo(x-23,y-5);arrow.close();p.setColor(bg);c.drawPath(arrow,p);
        }
        int page=-1;
        final SimpleDateFormat date=new SimpleDateFormat("dd.MM  HH:mm",Locale.ROOT);
        final RectF batteryKey=new RectF(507,6,669,84);
        final RectF previous=new RectF(16,261,116,331),close=new RectF(124,261,236,331),older=new RectF(244,261,344,331);
        void report(Canvas c){
            Parking history=power.parking;
            int n=history.entries.size();
            page=Math.min(page,Math.max(0,n-1));
            box(c,16,24,344,251,20,card);
            if(n==0){
                label(c,"POSTOJE",180,76,23,mint,true);
                label(c,"Pomiar rozpocznie się",180,132,21,white,true);
                label(c,"po odłączeniu zasilania",180,161,21,white,true);
                label(c,"Wynik znajdziesz tutaj",180,206,17,grey,false);
            }else{
                Parking.Entry e=history.entries.get(page);
                String title=e.end==0?"POSTÓJ TRWA":page==0?"OSTATNI POSTÓJ":"POSTÓJ";
                label(c,title+"    "+(page+1)+"/"+n,180,51,17,mint,true);
                label(c,Parking.time(e.length(SystemClock.elapsedRealtime())),180,98,51,white,true);
                label(c,e.before+"%   →   "+e.after+"%",180,146,26,white,true);
                label(c,e.delta(),180,181,22,e.drop()>0?amber:mint,true);
                String range=date.format(new Date(e.start))+"  –  "+(e.end==0?"teraz":date.format(new Date(e.end)));
                label(c,range,180,e.estimated?210:220,16,grey,false);
                if(e.estimated)label(c,"Pomiar przybliżony",180,233,14,amber,true);
            }
            tile(c,previous,card);tile(c,close,mint);tile(c,older,card);
            label(c,"Nowszy",66,296,18,page>0?white:grey,true);
            label(c,"Zamknij",180,296,20,bg,true);
            label(c,"Starszy",294,296,18,page+1<n?white:grey,true);
        }
        void controls(Canvas c,int v){
            boolean recent=fix!=null && SystemClock.elapsedRealtimeNanos()-fix.getElapsedRealtimeNanos()<=4000000000L;
            boolean sim=recent && fix.isFromMockProvider();
            String gpsLabel=!allowed()?"Zezwól GPS":!gps.isProviderEnabled("gps")?"Włącz GPS":
                sim?"Test GPS":v>=0?"GPS aktywny":recent?"Pozycja GPS":"Szukam GPS";
            int signal=v>=0&&!sim?mint:amber;
            label(c,clock.format(new Date()),436,48,42,white,true);
            box(c,507,8,669,81,13,page>=0?muted:card);
            int level=power.level,chargeStatus=power.status;
            boolean plugged=power.plugged;
            if(level>=0 && level<=100){
                boolean charging=plugged && chargeStatus==BatteryManager.BATTERY_STATUS_CHARGING;
                boolean full=plugged && chargeStatus==BatteryManager.BATTERY_STATUS_FULL;
                int col=level<16&&!charging?amber:mint;
                label(c,level+"%",576,36,24,white,true);
                box(c,613,25,654,47,5,charging?mint:grey);box(c,615,27,652,45,3,bg);
                box(c,656,31,660,41,2,grey);
                box(c,618,30,618+31*level/100f,42,2,col);
                if(charging){
                    Path bolt=new Path();
                    bolt.moveTo(533,19);bolt.lineTo(518,38);bolt.lineTo(527,38);
                    bolt.lineTo(524,52);bolt.lineTo(540,32);bolt.lineTo(531,32);
                    bolt.close();p.setColor(mint);c.drawPath(bolt,p);
                }
                String power=charging?"ŁADOWANIE":full?"NAŁADOWANO":plugged?"PODŁĄCZONO":"NA BATERII";
                label(c,power,593,66,15,charging||full?mint:plugged?amber:grey,true);
            }
            if(details){
                tile(c,new RectF(374,87,660,201),card);
                label(c,"GPS   /   SZCZEGÓŁY",517,110,15,signal,true);
                label(c,"Użyte satelity: "+used+" z "+visible,517,144,20,white,true);
                String acc=recent && fix.hasAccuracy()?"Dokładność: ±"+Math.round(fix.getAccuracy())+" m":"Brak aktualnej pozycji";
                label(c,acc,517,169,15,grey,false);
                label(c,roads==null?"Brak mapy OSM":"© OpenStreetMap contributors",517,190,12,grey,false);
            }else{
                tile(c,gpsKey,card);tile(c,statsKey,card);
                for(int j=0;j<4;j++)box(c,417+j*14,139-8*j,426+j*14,149,2,
                    used>j*3?mint:(visible>j*3?amber:muted));
                label(c,gpsLabel,442,175,18,signal,true);
                int stat=showAverage?trip.average():trip.maximum();
                label(c,showAverage?"ŚREDNIA":"MAKSYMALNA",592,109,15,showAverage?mint:grey,true);
                label(c,stat<0?"–":String.valueOf(stat),592,148,49,white,true);
                label(c,"km/h",592,184,15,grey,false);
            }
            int blue=night?amber:0xff3357d7;
            tile(c,dimKey,blue);
            if(night){
                circle(c,442,256,12,bg);
                for(int k=0;k<8;k++){
                    float a=(float)Math.cos(k*Math.PI/4),b=(float)Math.sin(k*Math.PI/4);
                    line(c,442+a*18,256+b*18,442+a*23,256+b*23,3,bg);
                }
            }else{
                circle(c,442,256,21,white);circle(c,451,248,18,blue);
            }
            label(c,night?"Rozjaśnij":"Przyciemnij",442,300,19,night?bg:white,true);
            tile(c,mapKey,mint);nav(c,592,256);
            label(c,"Yanosik",592,300,21,bg,true);
        }
        protected void onDraw(Canvas c){
            c.drawColor(bg);
            float w=getWidth(),h=getHeight(),u=Math.min(h,w/1.76f);
            int v=speed(), accent=v>=0?mint:amber;
            if(isInPictureInPictureMode()){
                int limit=limitFor(v);
                if(limit>0)accent=warningColor(v,limit);
                label(c,v<0?"– –":Integer.toString(v),w*.5f,h*.39f,u*.78f,white,true);
                label(c,v<0?"BRAK GPS":limit>0?"km/h  ·  "+limit:"km/h",w*.5f,h*.84f,u*.19f,accent,true);
                return;
            }
            scale=Math.min(w/800,h/360);ox=(w-800*scale)/2;oy=(h-360*scale)/2;
            c.save();c.translate(ox,oy);c.scale(scale,scale);
            if(v>3)page=-1;
            if(page>=0)report(c);
            else {c.save();c.translate(-220,0);gauge(c,v);c.restore();}
            controls(c,v);
            if(page<0 && limitFor(v)>0)label(c,"© OpenStreetMap contributors",517,346,11,grey,false);
            c.restore();
            if(night)c.drawColor(0x82000000);
        }
        public boolean onTouchEvent(MotionEvent e){
            if(e.getAction()==MotionEvent.ACTION_UP && !isInPictureInPictureMode() && scale>0){
                float x=(e.getX()-ox)/scale,y=(e.getY()-oy)/scale;
                if(x>=374 && x<505 && y>=8 && y<=81){
                    if(speed()>3)message("Ustawienia dostępne na postoju");
                    else DriveService.settings(Hud.this);
                }
                else if(batteryKey.contains(x,y)){
                    if(speed()>3)message("Sprawdź postoje po zatrzymaniu");
                    else page=page<0?0:-1;
                }
                else if(page>=0 && close.contains(x,y))page=-1;
                else if(page>=0 && previous.contains(x,y))page=Math.max(0,page-1);
                else if(page>=0 && older.contains(x,y) && page+1<power.parking.entries.size())page++;
                else if(mapKey.contains(x,y)){if(night)dim(false);map();}
                else if(dimKey.contains(x,y))dim(!night);
                else if(details && x>=374 && x<=660 && y>=87 && y<=201)details=false;
                else if(statsKey.contains(x,y))showAverage=!showAverage;
                else if(gpsKey.contains(x,y)){
                    if(!allowed())startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+getPackageName())));
                    else if(!gps.isProviderEnabled("gps"))startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                    else details=true;
                }
                invalidate();
            }
            return true;
        }
    }
}
