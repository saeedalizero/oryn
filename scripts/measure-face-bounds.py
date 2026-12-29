#!/usr/bin/env python3
"""Measure face bounds and atomically update FACE_BOXES."""
import argparse,asyncio,json,math,os,re,shutil,tempfile
from pathlib import Path
from playwright.async_api import async_playwright
ROOT=Path(__file__).resolve().parent.parent
ASSET=ROOT/"app"/"src"/"main"/"assets"/"clock-screensaver.html"
PLACEHOLDER="var FACE_BOXES=Array.apply(null,Array(56)).map(function(){return[[-50,-50,50,50],[-50,-50,50,50]]});"
BOX_RE=re.compile(r"var FACE_BOXES=.*?;\n",re.S)
JS=r"""() => {clearTimeout(timer);timer=null;var c=document.createElement('canvas');c.width=c.height=1000;var g=c.getContext('2d',{willReadFrequently:true}),od=Date,ow=W,oh=H;W=H=1000;BLEED=false;var all=[],times=[[11,17],[23,57],[0,0],[10,8],[22,38],[12,44]];
try{for(var p=0;p<56;p++){var pair=[];for(var L=0;L<2;L++){var b=[Infinity,Infinity,-Infinity,-Infinity];times.forEach(function(t){window.Date=function(){return new od(2026,8,30,t[0],t[1],45)};last='';tick();for(var k=0;k<4;k++)slots[k].t=0;g.setTransform(1,0,0,1,0,0);g.clearRect(0,0,1000,1000);g.save();scene(g,p,new Date(),500,500,U,!!L,colors(p));g.restore();var a=g.getImageData(0,0,1000,1000).data;for(var y=0;y<1000;y++)for(var x=0,o=y*4000+3;x<1000;x++,o+=4)if(a[o]>8){if(x<b[0])b[0]=x;if(y<b[1])b[1]=y;if(x>b[2])b[2]=x;if(y>b[3])b[3]=y}});if(!isFinite(b[0]))throw Error('No pixels for face '+p);pair.push(b.map(function(v){return Math.round((v-500)/U*10)/10}))}all.push(pair)}return all}finally{window.Date=od;W=ow;H=oh}}
"""
def validate(boxes):
 if not isinstance(boxes,list) or len(boxes)!=56:raise ValueError("Expected 56 faces")
 maximum=0.0
 for i,pair in enumerate(boxes):
  if not isinstance(pair,list) or len(pair)!=2:raise ValueError("Face %d needs portrait and landscape"%i)
  for j,b in enumerate(pair):
   if not isinstance(b,list) or len(b)!=4 or not all(isinstance(v,(int,float)) and math.isfinite(v) for v in b):raise ValueError("Invalid bounds for face %d orientation %d"%(i,j))
   if b[0]>b[2] or b[1]>b[3]:raise ValueError("Inverted bounds for face %d"%i)
   maximum=max(maximum,*(abs(v) for v in b))
 if maximum>200:raise ValueError("Implausible extent %.1f"%maximum)
 return maximum
async def measure(source):
 if len(BOX_RE.findall(source))!=1:raise ValueError("Expected one FACE_BOXES declaration")
 prepared,n=BOX_RE.subn(PLACEHOLDER+"\n",source,count=1)
 if n!=1:raise ValueError("Could not prepare temporary page")
 with tempfile.TemporaryDirectory(prefix="oryn-face-bounds-") as td:
  page=Path(td)/ASSET.name;page.write_text(prepared,encoding="utf-8")
  exe=os.environ.get("PLAYWRIGHT_CHROMIUM_EXECUTABLE") or shutil.which("chromium") or shutil.which("chromium-browser")
  opts={}
  if exe:opts["executable_path"]=exe;opts["args"]=["--no-sandbox"]
  async with async_playwright() as p:
   browser=await p.chromium.launch(**opts)
   try:
    tab=await browser.new_page(viewport={"width":360,"height":800});await tab.goto(page.as_uri(),wait_until="load");await tab.wait_for_function("typeof scene==='function'&&typeof clockMetrics==='function'");boxes=await tab.evaluate(JS)
   finally:await browser.close()
 validate(boxes);return boxes
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument("--check",action="store_true");args=ap.parse_args()
 source=ASSET.read_text(encoding="utf-8");boxes=asyncio.run(measure(source));maximum=validate(boxes)
 if args.check:print("Measured 56 faces in portrait and landscape; extent %.1f."%maximum);return
 updated,n=BOX_RE.subn("var FACE_BOXES="+json.dumps(boxes,separators=(",",":"))+";\n",source,count=1)
 if n!=1:raise RuntimeError("FACE_BOXES replacement failed")
 fd,tmp=tempfile.mkstemp(prefix="clock-screensaver-",suffix=".html",dir=str(ASSET.parent))
 try:
  with os.fdopen(fd,"w",encoding="utf-8",newline="\n") as f:f.write(updated);f.flush();os.fsync(f.fileno())
  os.replace(tmp,ASSET)
 except Exception:
  try:os.unlink(tmp)
  except FileNotFoundError:pass
  raise
 print("Updated bounds for 56 faces; extent %.1f."%maximum)
if __name__=="__main__":main()
