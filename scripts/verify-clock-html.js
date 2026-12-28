#!/usr/bin/env node
"use strict";
const assert=require("node:assert/strict"),fs=require("node:fs"),path=require("node:path"),vm=require("node:vm");
const html=fs.readFileSync(path.join(__dirname,"..","app","src","main","assets","clock-screensaver.html"),"utf8");
const script=html.slice(html.indexOf("<script>")+8,html.lastIndexOf("</script>"));
new vm.Script(script);
const line=script.split("\n").find(x=>x.startsWith("var HUES=")),parts=line.slice(9).split(",PN=");
assert.equal(Function("return "+parts[0])().length,28);assert.equal(Function("return "+parts[1].replace(/;$/,""))().length,28);
assert.equal([...html.matchAll(/(?:^|[,{])\s*(\d+):\s*\['[^']+','[^']+','[^']+'\]/gm)].length,28);
assert.equal(Number(script.match(/N=(\d+)/)[1]),56);
const ps=script.indexOf("var FACE_PROFILES="),pe=script.indexOf("];",ps)+2,profileText=script.slice(ps,pe);
const profiles=Function(profileText.replace("var FACE_PROFILES=","return ")+";")();assert.equal(profiles.length,56);
const ms=script.indexOf("function clockMetrics("),me=script.indexOf("\n}",ms)+2;
const metric=Function(profileText+"\n"+script.slice(ms,me)+"\nreturn clockMetrics;")();
const viewports=[[360,800],[320,568],[320,480],[800,360],[640,240],[854,480],[1280,800],[480,400],[320,160],[240,320],[360,360],[1080,2400],[1920,1080]];
for(const [w,h] of viewports)for(let p=0;p<56;p++){const m=metric(w,h,p),x=m.extentX*m.unit,y=m.extentY*m.unit;assert.ok(m.centerX-x>=m.margin-.1&&m.centerX+x<=w-m.margin+.1&&m.centerY-y>=m.top-.1&&m.centerY+y<=m.dateY-m.bottom+.1,"face "+p+" at "+w+"x"+h)}
assert.match(script,/var v=q0-18/);assert.match(script,/function showUpdateDialog\(/);
assert.ok(html.includes("Update Now")&&html.includes(">Later<"));
assert.ok(html.includes("M12 3a6.36 6.36 0 0 0 9 9"));
console.log("ORYN responsive validation passed: 56 faces across 13 viewports, 28 palettes and update dialog.");
