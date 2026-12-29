import test from 'node:test';import assert from 'node:assert/strict';import {readFile} from 'node:fs/promises';
const source=await readFile(new URL('../app/src/main/java/com/vivaankandhari/dependencyatlas/Graph.kt',import.meta.url),'utf8');
const rows=[...source.matchAll(/Task\("([^"]+)", "([^"]+)", (\d+), (emptyList\(\)|listOf\([^)]*\))\)/g)].map(m=>({id:m[1],label:m[2],duration:Number(m[3]),deps:[...m[4].matchAll(/"([^"]+)"/g)].map(x=>x[1])}));
test('authored graph fixture has six distinct tasks and complete references',()=>{assert.equal(rows.length,6);assert.equal(new Set(rows.map(r=>r.id)).size,6);assert.ok(rows.every(r=>r.deps.every(d=>rows.some(x=>x.id===d))));});
test('independent path enumeration verifies example duration and parallel branch',()=>{
 const paths=[];function walk(id,path,total){assert.ok(!path.includes(id),'cycle');const r=rows.find(r=>r.id===id),next=rows.filter(x=>x.deps.includes(id));const p=[...path,id],n=total+r.duration;if(!next.length)paths.push({path:p,total:n});for(const x of next)walk(x.id,p,n);}
 rows.filter(r=>!r.deps.length).forEach(r=>walk(r.id,[],0));assert.deepEqual(paths.map(p=>p.total).sort((a,b)=>a-b),[65,90]);assert.deepEqual(paths.find(p=>p.total===90).path,['spec','schema','model','integration','test']);
});
test('every authored task has a matching selected GLB variant',async()=>{for(const r of rows){const b=await readFile(new URL('../app/src/main/assets/node-'+r.id+'.glb',import.meta.url));const g=JSON.parse(b.subarray(20,20+b.readUInt32LE(12)));const node=g.nodes.find(n=>n.name===r.id);assert.equal(g.meshes[node.mesh].primitives[0].material,1);}});
