package pl.yfree.hud;
public class DriveTest {
    static int checks;
    static void check(boolean v){if(!v)throw new AssertionError("Drive "+(checks+1));checks++;}
    public static void main(String[] args){
        DriveState d=new DriveState(true,0,0);
        check(d.change(true,10)==0);
        check(d.change(false,100)==0);
        check(!d.expire(300099));
        check(d.change(true,300099)==10);
        check(!d.expire(300100));
        d.change(false,301000);
        d.change(false,302000);
        check(!d.expire(600999));
        check(d.expire(601000));
        check(!d.expire(601001));
        check(d.start(true,700000)==20);
        check(d.deadline==1000000);
        check(d.start(false,800000)==10);
        check(!d.expire(1000000));
        check(new DriveState(false,d.deadline,900000).expire(1100000));
        check(!new DriveState(true,d.deadline,900000).expire(1100000));
        check(!new DriveState(false,d.deadline,0).expire(1100000));
        check(!DriveState.reboot(-1,5));
        check(!DriveState.reboot(5,5));
        check(DriveState.reboot(5,6));
        System.out.println(checks+" drive checks passed");
    }
}
