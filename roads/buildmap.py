"""Build YF offline map from Geofabrik OSM PBFs. Data © OpenStreetMap contributors, ODbL 1.0."""
from collections import Counter
import math, osmium as osm, numpy as np, struct, sys, os, re
from pathlib import Path
highways="motorway motorway_link trunk trunk_link primary primary_link secondary secondary_link tertiary tertiary_link unclassified residential living_street service road".split()
main=set(highways[:10])
def speed(s):
    if not s or not re.fullmatch(r"[0-9]{1,3}(?: km/h)?",s):return 0
    v=int(s.split()[0])
    return v if 5<=v<=140 else 0
def limits(t):
    base=t.get("maxspeed")
    f=speed(t.get("maxspeed:forward",base))
    b=speed(t.get("maxspeed:backward",base))
    if any(k.startswith("maxspeed:") and not k.startswith(("maxspeed:trailer","maxspeed:hgv:","maxspeed:bus:")) and k not in ("maxspeed:forward","maxspeed:backward","maxspeed:type","maxspeed:source","maxspeed:advisory","maxspeed:hgv","maxspeed:bus","maxspeed:physical","maxspeed:practical","maxspeed:type:forward","maxspeed:type:backward","maxspeed:sign") for k in t):
        f=b=0
    if t.get("maxspeed") in ("signals","variable") or t.get("maxspeed:variable") or t.get("oneway") in ("reversible","alternating"):f=b=0
    direction=t.get("oneway","yes" if t.get("junction")=="roundabout" or t.get("highway")=="motorway" else "no")
    if direction in ("yes","1","true"):b=255
    if direction=="-1":f=255
    return f,b
def build(region):
    src=region+".osm.pbf"
    fp=osm.FileProcessor(src).with_locations("sparse_mem_array").with_filter(osm.filter.EntityFilter(osm.osm.WAY)).with_filter(osm.filter.KeyFilter("highway"))
    stats=Counter()
    print(region,fp.header.get("osmosis_replication_timestamp"),flush=True)
    pack=struct.Struct(">iiiiBB").pack
    with open(region+".raw.tmp","wb") as out:
        for w in fp:
            h=w.tags.get("highway")
            if h not in highways or w.tags.get("area")=="yes":continue
            t=dict(w.tags)
            f,b=limits(t)
            count=(f!=255)+(b!=255)
            known=((0<f<255)+(0<b<255))/count
            prev=None
            for n in w.nodes:
                if not n.location.valid():prev=None;continue
                lat,lon=round(n.lat*1e6),round(n.lon*1e6)
                if prev:
                    y,x=prev
                    length=math.hypot((lat-y)*.1112,(lon-x)*.1112*math.cos(math.radians(lat/1e6)))
                    if length>0.25:
                        category="main" if h in main else ("service" if h=="service" else "other")
                        stats[h+"D"]+=length
                        stats[h+"K"]+=known*length
                        stats[category]+=length
                        stats[category+"Known"]+=known*length
                        steps=math.ceil(length/120)
                        a,c=y,x
                        for i in range(1,steps+1):
                            d,e=round(y+(lat-y)*i/steps),round(x+(lon-x)*i/steps)
                            out.write(pack(a,c,d,e,f,b))
                            a,c=d,e
                prev=lat,lon
    for h in highways:
        print(h, round(stats[h+"D"]/1000),round(100*stats[h+"K"]/max(1,stats[h+"D"]),2))
    for cat in ("main","other","service"):
        print(region,cat,round(stats[cat]/1000),"km",round(100*stats[cat+"Known"]/max(1,stats[cat]),2),"%",flush=True)
    print("non-service",round((stats["main"]+stats["other"])/1000),"km",round(100*(stats["mainKnown"]+stats["otherKnown"])/(stats["main"]+stats["other"]),2),"%",flush=True)
    os.replace(region+".raw.tmp",region+".raw")
def combine(names):
    raw=np.concatenate([np.fromfile(n+".raw",dtype="V18") for n in names])
    raw=np.unique(raw)
    xy=raw.view(np.dtype([("lat",">i4"),("lon",">i4"),("lat2",">i4"),("lon2",">i4"),("f","u1"),("b","u1")]))
    key=((xy["lat"]+xy["lat2"])//4000)*10000+(xy["lon"]+xy["lon2"])//8000
    order=np.argsort(key,kind="stable")
    cells,idx=np.unique(key[order],return_index=True)
    dest=Path("../hud/assets")
    dest.mkdir(exist_ok=True)
    with (dest/"roads.bin").open("wb") as out:
        out.write(struct.pack(">iii",0x59465231,len(cells),len(raw)))
        np.column_stack((cells,idx)).astype(">i4").tofile(out)
        raw[order].tofile(out)
    print(len(raw),"segments",len(cells),"cells",flush=True)
if __name__=="__main__":
    if sys.argv[1]=="combine":combine(sys.argv[2:])
    else:build(sys.argv[1])
