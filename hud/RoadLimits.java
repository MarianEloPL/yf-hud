package pl.yfree.hud;
import java.nio.*;
import java.util.*;

final class RoadLimits {
    private final ByteBuffer map;
    private final int cells,segments,base;
    private int candidate, confirmed;
    private long previousMs=-1;
    RoadLimits(ByteBuffer data){
        map=data.asReadOnlyBuffer().order(ByteOrder.BIG_ENDIAN);
        cells=map.getInt(4);segments=map.getInt(8);base=12+8*cells;
        if(map.getInt(0)!=0x59465231 || cells<=0 || segments<=0 ||
            12L+cells*8L+segments*18L!=map.limit())throw new IllegalArgumentException("Invalid road index");
    }
    static int warning(int kmh,int limit){
        if(limit<=0 || kmh<limit+5)return 0;
        return kmh>=limit+10?2:1;
    }
    void reset(){candidate=confirmed=0;previousMs=-1;}
    int current(long elapsed){
        return previousMs>=0 && elapsed>=previousMs && elapsed-previousMs<=4000 ? confirmed:0;
    }
    void update(double lat,double lon,double accuracy,double heading,int speed,long ms){
        if(previousMs<0 || ms<=previousMs || ms-previousMs>4000)reset();
        int match=lookup(lat,lon,accuracy,speed>=10?heading:Double.NaN);
        confirmed=(match==candidate)?match:0;
        candidate=match;previousMs=ms;
    }
    private int find(int key){
        int l=0,h=cells;
        while(l<h){
            int m=(l+h)>>>1;
            if(map.getInt(12+8*m)<key)l=m+1;else h=m;
        }
        return l<cells && map.getInt(12+8*l)==key?l:-1;
    }
    // Project nearby short segments onto a local plane. Retain roads with missing
    // limits as alternatives so they block a false match to another carriageway.
    int lookup(double lat,double lon,double accuracy,double heading){
        if(!(lat>=48 && lat<=56 && lon>=13 && lon<=25 && accuracy>0 && accuracy<=15))return 0;
        double px=lon*1e6,py=lat*1e6,xscale=.1112*Math.cos(Math.toRadians(lat));
        int key=(int)(py/2000)*10000+(int)(px/4000);
        boolean course=Double.isFinite(heading);
        double east=Math.sin(Math.toRadians(heading)),north=Math.cos(Math.toRadians(heading));
        double best=1e6,rival=1e6,closest=1e6;
        int choice=-1;
        for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++){
            int cell=find(key+i*10000+j);
            if(cell<0)continue;
            int first=map.getInt(16+cell*8);
            int last=cell+1==cells?segments:map.getInt(24+cell*8);
            for(int n=first;n<last;n++){
                int k=base+n*18;
                int y0=map.getInt(k),x0=map.getInt(k+4);
                double x=(x0-px)*xscale,y=(y0-py)*.1112;
                double dx=(map.getInt(k+12)-x0)*xscale,dy=(map.getInt(k+8)-y0)*.1112;
                double len2=dx*dx+dy*dy;
                if(len2<.01)continue;
                double t=Math.min(1,Math.max(0,-(x*dx+y*dy)/len2));
                double qx=x+t*dx,qy=y+t*dy;
                double d2=qx*qx+qy*qy;
                if(d2>900)continue;
                double distance=Math.sqrt(d2);
                closest=Math.min(closest,distance);
                int f=map.get(k+16)&255,b=map.get(k+17)&255;
                int value;
                if(course){
                    double dot=(dx*east+dy*north)/Math.sqrt(len2);
                    if(Math.abs(dot)<.819)continue;
                    value=dot>=0?f:b;
                    if(value==255)continue;
                }else value=f==255?b:b==255?f:f==b?f:0;
                if(distance<best){
                    if(value!=choice)rival=best;
                    choice=value;best=distance;
                }else if(value!=choice)rival=Math.min(rival,distance);
            }
        }
        if(best>Math.min(15,accuracy+6) || best>closest+4 || rival-best<=Math.max(4,accuracy))return 0;
        return choice>0 && choice<=140?choice:0;
    }
}
