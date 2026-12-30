import {mkdir,writeFile} from 'node:fs/promises';
import {fileURLToPath} from 'node:url';
const dir=fileURLToPath(new URL('../app/src/main/assets/',import.meta.url));await mkdir(dir,{recursive:true});
const ids=['spec','schema','model','ui','integration','test'];
const points=[[-.7,.25,0],[-.35,.5,0],[0,.5,-.12],[-.2,0,.2],[.35,.25,0],[.7,.25,0]];
const edges=[[0,1],[1,2],[0,3],[2,4],[3,4],[4,5]];
let critical=new Set([0,1,2,4,5]);
const cube=[[-1,-1,-1],[1,-1,-1],[1,1,-1],[-1,1,-1],[-1,-1,1],[1,-1,1],[1,1,1],[-1,1,1]];
const triangles=[0,2,1,0,3,2,4,5,6,4,6,7,0,1,5,0,5,4,3,7,6,3,6,2,0,4,7,0,7,3,1,2,6,1,6,5];
function make(selected,onlyCritical){
 const vertices=[],meshes=[],nodes=[],views=[],accessors=[];
 const materials=[[.24,.45,.5,1],[1,.65,.1,1],[.3,.75,.4,1],[.5,.56,.56,1]].map(baseColorFactor=>({pbrMetallicRoughness:{baseColorFactor,metallicFactor:0,roughnessFactor:.8},doubleSided:true}));
 function box(center,scale,material,name){
  const values=triangles.flatMap(i=>cube[i].map((v,k)=>center[k]+v*scale[k]));
  const byteOffset=vertices.length*4;vertices.push(...values);
  const index=accessors.length;views.push({buffer:0,byteOffset,byteLength:values.length*4,target:34962});
  accessors.push({bufferView:index,componentType:5126,count:36,type:'VEC3',min:[0,1,2].map(k=>Math.min(...values.filter((_,i)=>i%3===k))),max:[0,1,2].map(k=>Math.max(...values.filter((_,i)=>i%3===k)))});
  meshes.push({primitives:[{attributes:{POSITION:index},material}]});nodes.push({name,mesh:meshes.length-1});
 }
 ids.forEach((id,i)=>box(points[i],[.07,.07,.07],onlyCritical?(critical.has(i)?2:3):(id===selected?1:0),id));
 // Links are axis-aligned elbow segments; they encode dependency, not travel distance.
 for(const [from,to] of edges){const a=points[from],b=points[to],middle=[b[0],a[1],a[2]];
  const pairs=[[a,middle],[middle,[b[0],b[1],a[2]]],[[b[0],b[1],a[2]],b]];
  pairs.forEach(([p,q],j)=>{const extent=p.map((v,k)=>Math.abs(v-q[k])/2);if(Math.max(...extent)>.001)box(p.map((v,k)=>(v+q[k])/2),extent.map(v=>Math.max(.006,v)),onlyCritical&&critical.has(from)&&critical.has(to)?2:3,`${ids[from]}-${ids[to]}-${j}`);});
 }
 const binary=Buffer.alloc(vertices.length*4);vertices.forEach((v,i)=>binary.writeFloatLE(v,i*4));
 const doc={asset:{version:'2.0',generator:'DependencyAtlas original geometry'},scene:0,scenes:[{nodes:nodes.map((_,i)=>i)}],nodes,meshes,materials,buffers:[{byteLength:binary.length}],bufferViews:views,accessors};
 const json=Buffer.from(JSON.stringify(doc));const padded=Buffer.alloc(Math.ceil(json.length/4)*4,32);json.copy(padded);
 const file=Buffer.alloc(12+8+padded.length+8+binary.length);file.writeUInt32LE(0x46546c67,0);file.writeUInt32LE(2,4);file.writeUInt32LE(file.length,8);file.writeUInt32LE(padded.length,12);file.writeUInt32LE(0x4e4f534a,16);padded.copy(file,20);const start=20+padded.length;file.writeUInt32LE(binary.length,start);file.writeUInt32LE(0x004e4942,start+4);binary.copy(file,start+8);return file;
}
for(const id of ids)await writeFile(dir+`node-${id}.glb`,make(id,false));await writeFile(dir+'critical.glb',make(null,true));
critical=new Set([0,3,4,5]);await writeFile(dir+'critical-ui.glb',make(null,true));
critical=new Set([0,1,2,3,4,5]);await writeFile(dir+'critical-all.glb',make(null,true));
console.log('Generated nine original GLB graph variants. No external assets.');
