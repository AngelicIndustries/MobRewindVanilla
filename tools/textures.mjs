// Original, deterministic pixel palettes. Run with node tools/textures.mjs.
import fs from 'node:fs';
import {deflateSync, crc32} from 'node:zlib';
const folder = 'src/main/resources/assets/mobrewindvanilla/textures/';
function int(i) {const b=Buffer.alloc(4); b.writeUInt32BE(i);return b;}
function chunk(key,b) {
 const data=Buffer.concat([Buffer.from(key),b]);
 return Buffer.concat([int(b.length),data,int(crc32(data))]);
}
function texture(path,n,paint,height=n) {
 const data=Buffer.alloc(height*(1+n*4));
 for(let y=0;y<height;y++)for(let x=0;x<n;x++){
  const color=paint(x,y);
  if(color!=null)data.writeUInt32BE(color*256+255,y*(n*4+1)+1+x*4);
 }
 fs.mkdirSync(folder+path.split('/')[0],{recursive:true});
 fs.writeFileSync(folder+path+'.png',Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),
  chunk('IHDR',Buffer.concat([int(n),int(height),Buffer.from([8,6,0,0,0])])),
  chunk('IDAT',deflateSync(data,{level:9})),chunk('IEND',Buffer.alloc(0))]));
}
let seed=18075;
const noise=()=>((seed=Math.imul(1664525,seed)+1013904223>>>0)/4294967296)-.5;
function shade(c,k){return [16,8,0].reduce((a,b)=>a*256+Math.round(Math.max(0,Math.min(255,((c>>b)&255)+k))),0)}
// hide, shadow, belly, accent, trim, mouth, eye, highlight
function palette(name,colors) {
 const rgb=(colors+' 16141f fffbdc').split(' ').map(x=>parseInt(x,16));
 texture('entity/'+name,128,(x,y)=>{
  const i=Math.floor(x/64)+Math.floor(y/32)*2;
  const fleck=noise();
  if(i==0&&fleck>.436)return rgb[1];
  return shade(rgb[i],i>5?0:noise()*18+(fleck<-.445?15:0)+5-(y%10));
 });
}
palette('glow_squid','11626b 0c3449 43daba a2ffe6 256b93 8ffcff');
palette('frog','ce7433 b15a24 f5d099 f9a740 80503d f07b86');
palette('frog_1','f0e3ce ccc0a7 fffadb d9854d 937566 f18676');
palette('frog_2','72a953 4e8045 ced485 cddd5b 4b6239 ef94a6');
palette('tadpole','694832 483228 907356 ab9b71 947047 39262e');
// Fallback for packs missing a cow sheet. The vanilla 1.7 ModelCow uses a 64x32 sheet.
texture('entity/moobloom',64,(x,y)=>{
 let c=0xebb632;
 if(y<14 && x<28){
  if(y<6)c=0xd78a27;
  if(y>=6&&x>=6&&x<14){
   const u=x-6,v=y-6;
   if(v===3 && (u<2||u>5))return u===0||u===7?0x2b2023:0xfff9dd;
   if(v>=5 && u>=1&&u<=6)c=v===6&&(u===1||u===5)?0x89513a:0xf5c696;
   if(u>1&&u<5&&v<2)c=0xfff3d7;
  }
  if(x>=22&&y<5)c=0xfbf0be;
 }else if(x<12&&y>=16) {
  c=y>28?0x46342d:y>25?0xffefcb:0xe5a12f;
 }else if(x>=52&&y<9)c=0xe7a488;
 else if(y>=14){
  const spots=[[20,19,3],[25,17,3],[29,26,2],[36,20,3],[44,28,4],[56,18,3],[52,21,3],[61,24,3]];
  if(spots.some(([a,b,r])=>(a-x)**2+(b-y)**2<=r*r)) c=0xfff4ce;
  if(x>=40&&x<52)c=0xf9e6a3;
 }
 return shade(c,noise()*18);
},32);
palette('crab','cf5038 92394a f2af77 ff8d4c 2e3d71 e47a51');
palette('goat','e3ddcc c1b39d fff7e7 6f5646 54463b 8f7773');
['a66a3e 844c2d','e7d5b8 c3b295','775448 493635','b3a49a 8a7770'].forEach((c,i)=>palette('llama'+(i?'_'+i:''),c+' f8e3c2 2e68a1 f1b343 614338'));
['cd3b32 8d2337 ecca52 307ca7','347bba 2d477b 90cce1 e7bc45','5ba14b 437441 9ed455 41b7b9','49aec1 357e9d f0d480 249778','a5a7a3 65656c e7d968 e87751'].forEach((c,i)=>palette('parrot'+(i?'_'+i:''),c+' 494156 d78e44'));
['f4b0b5 e98c9f f35a87','835644 593b38 45252a','edb43e c98024 f46b33','aff4de 7acbc3 e676a8','7471bd 4c4989 f59350'].forEach((c,i)=>palette('axolotl'+(i?'_'+i:''),c+' fff3d0 a95a66 74405b'));
palette('allay','388c79 285e53 fff1a2 a8e0b1 f8ae4a 66473a');
palette('vex','674371 392f59 d4beed a271c6 f58797 b792cc');
['c76c3c 854534','bf784a 8a5b43','70a489 466956','51a585 3c7b6b'].forEach((c,i)=>palette('copper_golem'+(i?'_'+i:''),c+' f8b05f 3d645b 713a26 5be4ce'));
palette('drowned','39766b 2b514e 82b29f 24506a a7bf76 536755');
// Frostbite uses the shared biped layout, with a torn hood and an ice-crusted coat.
texture('entity/frostbite',64,(x,y)=>{
 let c;
 if(y<16){
  const u=x%32;
  if(x>31) {
   if(y>=8 && u>=8 && u<16 && y>8 && y<15 && (y>10||u>8&&u<15))return null;
   c=y===15||y===8?0xc5e2e3:y>12?0x467797:0x2b4666;
  }else {
   c=0x5d9ca9;
   if(u>=8 && u<16 && y>=8){
    const v=u-8;
    if(y===11 && (v===1||v===2||v===5||v===6))return 0x172747;
    if(y===12 && (v===1||v===2||v===5||v===6))return 0xc4fbff;
    if(y===13 && (v===3||v===4)) c=0x396075;
    if(y===14 && v>=2&&v<=5)c=0x233853;
   }
  }
 }else if(y<32 || y>=48){
  const h=y%16;
  if((y<32&&x<16)||(y>=48&&x<32)) c=h>11?0x24364d:h===11?0x98b9ce:0x405676;
  else if(y<32&&x<40) {
   c=h===12?0x442d39:h>12?0x293c55:0x365e83;
   if(x===23||x===24)c=h===12?0xcca46a:0x203651;
   if(h<=5||h===6&&x%3)c=0xb3dce3;
  }else c=h>=12?0x659eab:h===11||h<6?0xadcfdb:0x345379;
 }else return null;
 return shade(c,noise()*27);
});
texture('blocks/buttercup',16,(x,y)=>{
 const d=Math.hypot(x-7.5,y-5);
 if(d<2)return 0xd88a14;
 if(d<4.4&&Math.abs(x-7.5)*Math.abs(y-5)<6)return d<3.5?0xffda35:0xffed75;
 if(y>7&&(x===7||x===8))return x===7?0x619338:0x89b54c;
 if(y>8&&y<14&&Math.abs(Math.abs(x-7.5)-(14-y))<1.5)return 0x80af40;
});
texture('blocks/copper_block',16,(x,y)=>shade((x+y)%8===0?0xb96545:0xd58b68,noise()*23));
['','_slightly_cracked','_very_cracked'].forEach((suffix,stage)=>{
 texture('blocks/crab_egg'+suffix,16,(x,y)=>{
  if(stage && Math.abs(x-(y%4+5))<=stage-1 && y<stage*7)return 0x71362d;
  return shade((x*5+y*9)%13<3?0xbc5736:0xf69b66,noise()*32);
 });
});
texture('items/ice_ball',16,(x,y)=>{
 const d=Math.hypot(x-7.5,y-7.5);
 if(d>6.5)return null;
 if(d>5.5)return 0x355681;
 return shade(x+y>17?0x619ccf:x+y<11?0xf2ffff:0xabebfa,noise()*25);
});
palette('parched','c99857 9e663c fae4ae 7c4334 d7b97e 653e34');
for(const [name,c] of Object.entries({ochre:0xffd583,pearlescent:0xf4c1ef,verdant:0xbbe68e})){
 for(const top of [false,true])texture('blocks/'+name+'_froglight_'+(top?'top':'side'),16,(x,y)=>{
  let edge=top?Math.max(Math.abs(x-7.5),Math.abs(y-7.5)):Math.abs(x-7.5);
  return shade(c,noise()*24+Math.sin(edge*1.7)*10+(7-edge)*9-(edge>6?20:0));
 });
}
texture('blocks/frogspawn',16,(x,y)=>{
 let dx=x%4,dy=y%4;
 if(dx===3||dy===3||Math.hypot(x-8,y-8)>8)return null;
 return dx===1&&dy===1?0x3b2821:shade(0xbca78d,noise()*32);
});
function icon(name,rows,palette){
 texture('items/'+name,16,(x,y)=>{const n=rows[y]?.[x];return n&&n!=='.'?palette[parseInt(n,16)]:null;});
}
const dark=0x242333;
icon('glow_ink_sac',['.........00','.......00120','......011230','.....0112230','....01132230','...012332200','..012332230','..01222230','..01221330','...013230','...001220','..03000030','.020.00.020','.00.020..00','....00'],[dark,0x247e84,0x42d8b2,0xaffdea]);
for(const [name,main,edge] of [['tadpole',0x774431,0xb28653],['axolotl',0xf0acc4,0xe45789]]){
 icon(name+'_bucket',['','...0000000000','..011111111110','.01223333332210','.00233333333200','.01122222222110','..013344444310','..013454464310','..013344444310','..013333333310','...0112222110','...0122222210','...0111111120','....00000000'],[dark,0xe0e4ee,0x878b9d,0x4997de,main,edge,dark]);
}
texture('items/glow_item_frame',16,(x,y)=>{
 const d=Math.min(x,y,15-x,15-y);
 return d===0?null:shade([0,0x3d3134,0xc88549,0x8cffff,0x285e5b,0x8e4f31,0x975736,0x985631][d],noise()*15);
});
icon('goat_horn',['','............00','..........0010','.........01210','........01210','.......012110','......012110','.....0121110','....0221110','...0332110','..0333320','.0333320','.013320','..0120','...00'],[dark,0x654635,0xb69a73,0xf7ddab]);
