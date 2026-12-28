#!/usr/bin/env node
"use strict";
const assert=require("node:assert/strict"),fs=require("node:fs"),path=require("node:path"),vm=require("node:vm");
const file=path.join(__dirname,"..","app","src","main","assets","clock-screensaver.html");
const html=fs.readFileSync(file,"utf8"),start=html.indexOf("<script>")+8,end=html.lastIndexOf("</script>");
assert.ok(start>=8&&end>start);
const script=html.slice(start,end);
new vm.Script(script,{filename:file});
const pl=html.split("\n").find(line=>line.startsWith("var HUES="));
const parts=pl.slice("var HUES=".length).split(",PN=");
const hues=Function("return "+parts[0])(),names=Function("return "+parts[1].replace(/;$/,""))();
assert.equal(hues.length,28);assert.equal(names.length,28);
const swatches=html.split("\n").map(line=>line.trim().split(":")[0]).filter(key=>key.length&&key.split("").every(c=>c>="0"&&c<="9")).map(Number);
assert.deepEqual(swatches,Array.from({length:28},(_,i)=>i));
const list=html.split("\n").find(line=>line.includes("QUICK_PALETTES="));
const quick=list.split("QUICK_PALETTES=[")[1].split("],EXTRA_PALETTES=")[0];
const extra=list.split("EXTRA_PALETTES=[")[1].split("]")[0];
assert.deepEqual(quick.split(",").concat(extra.split(",")).map(Number).sort((a,b)=>a-b),Array.from({length:28},(_,i)=>i));
assert.equal(Number(html.match(/N=(\d+)/)[1]),56);
const metricsLine=script.split("\n").find(line=>line.startsWith("function clockMetrics("));
const clockMetrics=Function(metricsLine+";return clockMetrics;")();
for(const [w,h] of [[360,800],[320,568],[320,480],[800,360],[640,240],[854,480],[1280,800],[480,400]]){
 const m=clockMetrics(w,h),extent=62*m.unit;
 assert.ok(m.unit>0);assert.ok(m.centerY-extent>=0);
 assert.ok(m.centerY+extent+6*m.unit<m.dateY);assert.ok(m.dateY+9*m.unit<=h);
}
assert.ok(html.includes("M12 3a6.36 6.36 0 0 0 9 9"));
console.log("ORYN clock validation passed: 56 faces, 28 palettes and viewport safe areas.");
