// Short, unpitched animal calls. No external samples. Requires ffmpeg with libvorbis.
import {spawnSync} from 'node:child_process';
import fs from 'node:fs';
const root='src/main/resources/assets/mobrewindvanilla/';
fs.mkdirSync(root+'sounds',{recursive:true});
const rate=44100, {sin,cos,PI}=Math, tau=2*PI;
let noise=17;
const events={};
function call(name,length,voice){
 const bytes=Buffer.alloc(2*Math.floor(rate*length));
 let phi=0;
 for(let i=0;i<bytes.length/2;i++){
   const t=i/rate, x=t/length;
   noise=(Math.imul(1664525,noise)+1013904223)>>>0;
   const [freq,amplitude,timbre]=voice(t,x);
   phi+=tau*freq/rate;
   const signal=(sin(phi)+timbre*(.45*sin(2*phi)+.31*sin(3*phi)+.17*sin(5*phi)))+.05*(noise/2147483648-1);
   bytes.writeInt16LE(Math.round(12500*signal*amplitude*Math.min(1,60*x,25*(1-x))),i*2);
 }
 const result=spawnSync('ffmpeg',['-v','error','-y','-ar',String(rate),'-f','s16le','-ac','1','-i','pipe:0','-c:a','libvorbis','-q:a','5',root+'sounds/'+name+'.ogg'],{input:bytes});
 if(result.status)throw Error(result.stderr.toString());
 (events[name.slice(0,-1)]??={category:'neutral',sounds:[]}).sounds.push(name);
}
for(let i=0;i<3;i++){
 call('croak'+i,.39+i*.051,(t,x)=>[190+i*16+48*sin(PI*x)-63*x+10*sin(87*t),Math.pow(sin(PI*x),.48)*(.6+.4*cos(tau*(25-6*x)*t)),1.1]);
 call('chirp'+i,.18+i*.036,(t,x)=>[1480-160*i+680*sin(PI*x)-310*x+78*sin(129*t),.52*sin(PI*x)*(.81+.19*cos(88*t)),.45]);
 call('hum'+i,.61+i*.04,(t,x)=>[175+i*8+31*sin(PI*x)-40*x+4*cos(46*t),.52*sin(PI*x)*(.93+.07*sin(53*t)),.84]);
}
fs.writeFileSync(root+'sounds.json',JSON.stringify(events,null,2)+'\n');
