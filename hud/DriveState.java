package pl.yfree.hud;

// All deadlines use elapsed realtime. Reconnecting invalidates the old parking timer.
final class DriveState {
    static final long PARK=300000;
    static final int NONE=0, NORMAL=10, BOOT=20;
    private boolean powered;
    long deadline;
    DriveState(boolean plugged,long saved,long now){
        powered=plugged;
        deadline=plugged || saved<=0 || saved>now+PARK ? 0:saved;
    }
    int start(boolean boot,long now){
        deadline=powered?0:now+PARK;
        return boot?BOOT:NORMAL;
    }
    int change(boolean plugged,long now){
        if(powered==plugged)return NONE;
        powered=plugged;
        deadline=plugged?0:now+PARK;
        return plugged?NORMAL:NONE;
    }
    boolean expire(long now){
        if(powered || deadline==0 || now<deadline)return false;
        deadline=0;
        return true;
    }
    static boolean reboot(int last,int current){
        return last>=0 && current>=0 && last!=current;
    }
}
