// Independent exhaustive-path oracle for the authored topology and visual variants.
// Does not execute or validate the Kotlin implementation.
import test from 'node:test';import assert from 'node:assert/strict';import {readFile} from 'node:fs/promises';
const graph=[['spec',10,[]],['schema',15,['spec']],['model',30,['schema']],['ui',20,['spec']],['integration',15,['model','ui']],['test',20,['integration']]];
function enumerate(ui){const rows=graph.map(([id,n,d])=>({id,n:id==='ui'?ui:n,d})),paths=[];function walk(r,p,n){const q=[...p,r.id],t=n+r.n,next=rows.filter(x=>x.d.includes(r.id));if(!next.length)paths.push({p:q,n:t});next.forEach(x=>walk(x,q,t));}rows.filter(x=>!x.d.length).forEach(r=>walk(r,[],0));const span=Math.max(...paths.map(x=>x.n));return {span,critical:graph.map(x=>x[0]).filter(id=>paths.some(p=>p.n===span&&p.p.includes(id))),paths};}
for(const [duration,span,asset] of [[20,90,'critical'],[45,90,'critical-all'],[60,105,'critical-ui']])test(`duration perturbation ${duration} has correct route and highlighted asset`,async()=>{
 const oracle=enumerate(duration);assert.equal(oracle.span,span);const b=await readFile(new URL('../app/src/main/assets/'+asset+'.glb',import.meta.url));const g=JSON.parse(b.subarray(20,20+b.readUInt32LE(12)));const green=g.nodes.slice(0,6).filter(n=>g.meshes[n.mesh].primitives[0].material===2).map(n=>n.name);assert.deepEqual(green,oracle.critical);
});
test('exhaustive route oracle spans all 24 native UI duration increments',()=>{for(let ui=5;ui<=120;ui+=5){const o=enumerate(ui);assert.equal(o.span,Math.max(55,10+ui)+35);assert.equal(o.critical.includes('ui'),ui>=45);assert.equal(o.critical.includes('model'),ui<=45);}});
