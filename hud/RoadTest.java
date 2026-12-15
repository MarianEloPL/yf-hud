package pl.yfree.hud;
import java.nio.*;
import java.nio.channels.*;
import java.io.*;
class RoadTest {
    static int checks;
    static void test(boolean ok){if(!ok)throw new AssertionError("case "+(checks+1));checks++;}
    static RoadLimits fake(int f,int b,int rival){
        ByteBuffer data=ByteBuffer.allocate(56);
        data.putInt(0x59465231).putInt(1).putInt(2).putInt(270004000).putInt(0);
        data.putInt(54000000).putInt(16000000).putInt(54000900).putInt(16000000).put((byte)f).put((byte)b);
        data.putInt(54000000).putInt(16000100).putInt(54000900).putInt(16000100).put((byte)rival).put((byte)rival);
        return new RoadLimits(data);
    }
    public static void main(String[] args)throws Exception{
        for(int limit:new int[]{30,50,70,90,120,140}){
            test(RoadLimits.warning(limit+4,limit)==0);
            test(RoadLimits.warning(limit+5,limit)==1);
            test(RoadLimits.warning(limit+9,limit)==1);
            test(RoadLimits.warning(limit+10,limit)==2);
        }
        test(RoadLimits.warning(90,0)==0);
        RoadLimits m=fake(50,70,30);
        double y=54.00045;
        test(m.lookup(y,16,3,0)==50);
        test(m.lookup(y,16,3,180)==70);
        test(m.lookup(y,16,3,90)==0);
        test(m.lookup(y,16,3,Double.NaN)==0);
        test(m.lookup(y,16,16,0)==0);
        test(m.lookup(y,16.00005,3,0)==0);
        test(m.lookup(y,16.0001,3,0)==30);
        test(m.lookup(y,16.1,3,0)==0);
        test(fake(50,50,0).lookup(y,16.00005,3,0)==0);
        test(fake(50,255,255).lookup(y,16,3,180)==0);
        m.update(y,16,3,0,55,1000);test(m.current(1000)==0);
        m.update(y,16,3,0,56,2000);test(m.current(2000)==50);
        test(m.current(6001)==0);
        m.update(y,16,3,0,60,7000);test(m.current(7000)==0);
        m.update(y,16,3,0,60,8000);test(m.current(8000)==50);
        m.update(y,16,3,180,60,9000);test(m.current(9000)==0);
        m.update(y,16,3,180,60,10000);test(m.current(10000)==70);
        m.update(y,16.00005,3,180,60,11000);test(m.current(11000)==0);
        if(!new java.io.File("assets/roads.bin").isFile()){
            System.out.println(checks+" road checks passed. No roads.bin, skipping map integration test.");
            return;
        }
        try(FileInputStream in=new FileInputStream("assets/roads.bin")){
            FileChannel channel=in.getChannel();
            ByteBuffer data=channel.map(FileChannel.MapMode.READ_ONLY,0,channel.size());
            RoadLimits osm=new RoadLimits(data);
            int base=12+8*data.getInt(4),n=data.getInt(8),ok=0,all=0;
            for(int i=0;i<n;i+=79){
                int pos=base+18*i;
                int f=data.get(pos+16)&255;
                if(f==0||f==255)continue;
                double lat=(data.getInt(pos)+data.getInt(pos+8))/2e6,lon=(data.getInt(pos+4)+data.getInt(pos+12))/2e6;
                double course=Math.toDegrees(Math.atan2((data.getInt(pos+12)-data.getInt(pos+4))*Math.cos(Math.toRadians(lat)),data.getInt(pos+8)-data.getInt(pos)));
                int hit=osm.lookup(lat,lon,3,course);
                if(hit!=0 && hit!=f)throw new AssertionError("mismatch at "+i);
                if(hit==f)ok++;
                all++;
            }
            System.out.println("Map samples: "+ok+" matched, "+(all-ok)+" skipped, "+n+" segments");
            test(ok>1000);
        }
        System.out.println(checks+" road checks passed");
    }
}
