#!/usr/bin/env node
"use strict";
const assert=require("node:assert/strict"),fs=require("node:fs"),path=require("node:path"),vm=require("node:vm");
const html=fs.readFileSync(path.join(__dirname,"..","app","src","main","assets","clock-screensaver.html"),"utf8"),script=html.slice(html.indexOf("<script>")+8,html.lastIndexOf("</script>"));new vm.Script(script);
const gradle=fs.readFileSync(path.join(__dirname,"..","app","build.gradle"),"utf8");
const version=(gradle.match(/versionName\s+"([^"]+)"/)||[])[1];
assert.ok(version,"Gradle versionName must exist");
assert.ok(script.includes("var VER="+String.fromCharCode(39)+version+String.fromCharCode(39)),"HTML release version must match Gradle");
assert.ok(html.includes("Current version "+version),"Visible updater version must match Gradle");
const line=script.split("\n").find(x=>x.startsWith("var HUES=")),parts=line.slice(9).split(",PN=");
assert.equal(Function("return "+parts[0])().length,28);assert.equal(Function("return "+parts[1].replace(/;$/,""))().length,28);
assert.equal([...html.matchAll(/(?:^|[,{])\s*(\d+):\s*\['[^']+','[^']+','[^']+'\]/gm)].length,28);assert.equal(Number(script.match(/N=(\d+)/)[1]),56);
function extract(s,name){const a=s.indexOf(name),o=s.indexOf("{",a);if(a<0)throw Error("Missing "+name);let d=0;for(let i=o;i<s.length;i++){if(s[i]=="{")d++;else if(s[i]=="}"&&--d===0)return s.slice(a,i+1)}throw Error("Unclosed "+name)}
const bs=script.indexOf("var FACE_BOXES="),be=script.indexOf("];",bs)+2,ptext=script.slice(bs,be),boxes=Function(ptext.replace("var FACE_BOXES=","return ")+";")();assert.equal(boxes.length,56);
const metric=Function(ptext+"\n"+extract(script,"function clockMetrics(")+"\nreturn clockMetrics;")();
const viewports=[[360,800],[320,568],[320,480],[800,360],[640,240],[854,480],[1280,800],[480,400],[320,160],[240,320],[360,360],[1080,2400],[1920,1080]];
for(const [w,h] of viewports)for(let p=0;p<56;p++){const m=metric(w,h,p),b=boxes[p][m.landscape?1:0],u=m.unit,l=m.centerX+b[0]*u,r=m.centerX+b[2]*u,t=m.centerY+b[1]*u,d=m.centerY+b[3]*u,id="face "+p+" at "+w+"x"+h;assert.ok(l>=0&&r<=w&&t>=0&&d<=h,id+" clipping");assert.ok(m.beside?r<m.dateX-m.dateWidth/2:d<m.dateY-m.dateSize/2,id+" date overlap");assert.ok(r<=w-56||t>=56,id+" Settings hotspot");assert.ok(m.dateY+m.dateSize*(m.beside?2.6:.6)<=h,id+" date clipped")}
assert.match(script,/var v=q0-18/);assert.match(script,/function showUpdateDialog\(/);assert.ok(html.includes("Update Now")&&html.includes(">Later<"));assert.ok(html.includes("M12 3a6.36 6.36 0 0 0 9 9"));
console.log("ORYN responsive validation passed: 56 faces x 13 viewports, 28 palettes and update dialog.");
