"""mostra onde estao o jogador, a etapa e os cachorros de um mundo salvo (so le): python ver_mundo.py pasta_do_mundo"""
import glob,zlib,gzip,struct,io,time,os,sys
def rd(b):
    f=io.BytesIO(b); u=f.read
    def s(): return u(struct.unpack(">H",u(2))[0]).decode("utf8","replace")
    def v(t):
        if t<7:
            c,n={1:("b",1),2:("h",2),3:("i",4),4:("q",8),5:("f",4),6:("d",8)}[t]; return struct.unpack(">"+c,u(n))[0]
        if t==7: return u(v(3))
        if t==8: return s()
        if t==9:
            k=v(1); return [v(k) for _ in range(v(3))]
        if t==10:
            d={}
            while (k:=v(1)): n=s(); d[n]=v(k)
            return d
        return [v(3 if t==11 else 4) for _ in range(v(3))]
    t=v(1); s(); return v(t)
W=sys.argv[1]+"/"; d=rd(gzip.open(W+"level.dat").read())["Data"]; p=d["Player"]
print("jogador",[round(x,1) for x in p["Pos"]],"modo",p["playerGameType"],rd(gzip.open(W+"data/quemsonha.dat").read())["data"])
for f in glob.glob(W+"entities/*.mca"):
    b=open(f,"rb").read()
    for i in range(1024 if len(b)>8191 else 0):
        o=int.from_bytes(b[i*4:i*4+3],"big")*4096
        if o:
            n=int.from_bytes(b[o:o+4],"big"); c=rd(zlib.decompress(b[o+5:o+4+n]))
            print(os.path.basename(f),time.ctime(int.from_bytes(b[4096+i*4:4100+i*4],"big"))[11:19],c["Position"],[(e["id"],[round(x,1) for x in e["Pos"]]) for e in c["Entities"]])
