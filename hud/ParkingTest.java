package pl.yfree.hud;
class ParkingTest {
    static int checks;
    static void check(boolean ok){if(!ok)throw new AssertionError("case "+(checks+1));checks++;}
    public static void main(String[] args) {
        Parking p=new Parking("");
        long start=1750000000000L;
        check(!p.observe(true,80,start,50));
        check(p.observe(false,80,start,100));
        check(p.active());
        check(!p.observe(false,76,start+1000,1100));
        check(p.entries.get(0).drop()==4);
        check(!p.observe(true,-1,start+2000,2100));
        check(p.observe(true,74,start+3600000,3600100));
        check(!p.active());
        check(p.entries.get(0).duration==3600000);
        check(p.entries.get(0).drop()==6);
        check(!p.observe(true,75,start+3601000,3601100));
        check(p.entries.size()==1);
        p.observe(false,74,start+4000000,4000100);
        Parking q=new Parking(p.save());
        check(q.active() && q.entries.size()==2);
        q.observe(true,74,start+5800000,3000);
        check(q.entries.get(0).estimated && q.entries.get(0).duration==1800000);
        check(q.entries.get(0).drop()==0);
        check(q.entries.get(1).drop()==6);
        check(Parking.time(90061000).equals("25:01:01"));
        for(int i=1;i<=13;i++){
            q.observe(false,50,start+i*10000,i*10000);
            q.observe(true,51,start+i*10000+2000,i*10000+2000);
        }
        check(q.entries.size()==10 && q.entries.get(0).drop()==-1);
        Parking r=new Parking("");
        r.observe(false,66,start,1000);
        check(r.entries.get(0).estimated);
        check(new Parking(q.save()).save().equals(q.save()));
        System.out.println(checks+" parking checks passed");
    }
}
