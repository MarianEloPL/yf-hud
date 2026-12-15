package pl.yfree.hud;
class SpeedTest {
    static void check(int expected,float v,float error,long age){
        if(Speed.kmh(v,error,age)!=expected) throw new AssertionError("Invalid speed for "+v+" "+error+" "+age);
    }
    public static void main(String[] args){
        check(0,0,0.2f,50);
        check(36,10,1,1000);
        check(50,13.89f,0.1f,4000);
        check(90,25,2,0);
        check(-1,25,2,4001);
        check(-1,25,2.1f,50);
        check(-1,-1,1,50);
        check(-1,Float.NaN,1,50);
        check(-1,25,1,-1);
        TripSpeed t=new TripSpeed();
        t.sample(0,0);
        if(t.average()!=-1)throw new AssertionError();
        t.sample(1000,10);
        if(t.average()!=18 || t.maximum()!=36)throw new AssertionError();
        t.sample(4000,10);
        if(t.average()!=32)throw new AssertionError();
        t.sample(10000,0);
        if(t.average()!=32)throw new AssertionError();
        t.sample(13000,0);
        if(t.average()!=18)throw new AssertionError();
        t.gap();t.sample(14000,25);
        if(t.average()!=18 || t.maximum()!=90)throw new AssertionError();
        t.sample(14000,45);
        if(t.maximum()!=90)throw new AssertionError();
        System.out.println("16 checks passed");
    }
}
