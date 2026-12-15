package pl.yfree.hud;
final class Speed {
    static int kmh(float metersPerSecond, float error, long ageMs) {
        if (!Float.isFinite(metersPerSecond) || metersPerSecond < 0 ||
            !Float.isFinite(error) || error < 0 || error > 2 || ageMs < 0 || ageMs > 4000) return -1;
        return Math.round(3.6f * metersPerSecond);
    }
}

final class TripSpeed {
    private long previousMs=-1, durationMs;
    private double weighted;
    private float previous;
    private int peak=-1;
    void gap(){previousMs=-1;}
    void sample(long ms, float metersPerSecond){
        if(!Float.isFinite(metersPerSecond)||metersPerSecond<0){gap();return;}
        long delta=ms-previousMs;
        if(previousMs>=0 && delta<=0)return;
        if(previousMs>=0 && delta<=4000){
            weighted+=(previous+metersPerSecond)*0.5*delta;
            durationMs+=delta;
        }
        previousMs=ms;
        previous=metersPerSecond;
        peak=Math.max(peak,Math.round(3.6f*metersPerSecond));
    }
    int maximum(){return peak;}
    int average(){return durationMs==0?-1:(int)Math.round(3.6*weighted/durationMs);}
}
