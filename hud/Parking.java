package pl.yfree.hud;
import java.util.*;

final class Parking {
    static final int CAPACITY=10;
    static final class Entry {
        final long start, elapsedStart;
        final int before;
        long end, duration;
        int after;
        boolean estimated;
        Entry(long wall,long elapsed,int level,boolean partial){
            start=wall; elapsedStart=elapsed; before=level;after=level;estimated=partial;
        }
        long length(long elapsed){
            return end==0 ? Math.max(0,elapsed-elapsedStart) : duration;
        }
        int drop(){return before-after;}
        String delta(){
            int d=drop();
            return d==0?"Bez spadku":(d>0?"Spadek ":"Wzrost ")+Math.abs(d)+" p.p.";
        }
        String encode(){
            return start+","+elapsedStart+","+before+","+end+","+duration+","+after+","+estimated;
        }
        static Entry decode(String row){
            String[] v=row.split(",");
            Entry e=new Entry(Long.parseLong(v[0]),Long.parseLong(v[1]),Integer.parseInt(v[2]),Boolean.parseBoolean(v[6]));
            e.end=Long.parseLong(v[3]);e.duration=Long.parseLong(v[4]);e.after=Integer.parseInt(v[5]);
            return e;
        }
    }
    final ArrayList<Entry> entries=new ArrayList<>();
    boolean first=true;
    Parking(String data){
        if(!data.isEmpty())for(String row:data.split(";"))entries.add(Entry.decode(row));
    }
    String save(){
        StringBuilder s=new StringBuilder();
        for(Entry e:entries)s.append(e.encode()).append(";");
        return s.toString();
    }
    boolean active(){return !entries.isEmpty() && entries.get(0).end==0;}
    boolean observe(boolean plugged,int level,long wall,long elapsed){
        if(level<0 || level>100)return false;
        boolean initial=first;first=false;
        if(!active()){
            if(plugged)return false;
            entries.add(0,new Entry(wall,elapsed,level,initial));
            if(entries.size()>CAPACITY)entries.remove(CAPACITY);
            return true;
        }
        Entry e=entries.get(0);
        if(initial && (elapsed<e.elapsedStart || Math.abs((wall-e.start)-(elapsed-e.elapsedStart))>60000)){
            Entry replacement=new Entry(e.start,elapsed-Math.max(0,wall-e.start),e.before,true);
            entries.set(0,replacement);e=replacement;
        }
        e.after=level;
        if(!plugged)return initial;
        e.estimated|=initial;
        e.duration=e.length(elapsed);e.end=wall;
        return true;
    }
    static String time(long millis){
        long s=millis/1000;
        return String.format(Locale.ROOT,"%02d:%02d:%02d",s/3600,(s/60)%60,s%60);
    }
}
