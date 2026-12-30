import test from 'node:test';import assert from 'node:assert/strict';import {readFile} from 'node:fs/promises';
for(const name of ['spec','schema','model','ui','integration','test','critical','critical-ui','critical-all'])test(`GLB ${name} has valid chunks, finite geometry and six named tasks`,async()=>{
 const b=await readFile(new URL('../app/src/main/assets/'+(name.startsWith('critical')?name:`node-${name}`)+'.glb',import.meta.url));
 assert.equal(b.readUInt32LE(0),0x46546c67);assert.equal(b.readUInt32LE(4),2);assert.equal(b.readUInt32LE(8),b.length);
 const len=b.readUInt32LE(12),g=JSON.parse(b.subarray(20,20+len));const offset=20+len;assert.equal(b.readUInt32LE(offset+4),0x004e4942);assert.equal(b.readUInt32LE(offset),g.buffers[0].byteLength);assert.equal(offset+8+g.buffers[0].byteLength,b.length);
 assert.deepEqual(g.nodes.slice(0,6).map(n=>n.name),['spec','schema','model','ui','integration','test']);
 for(const view of g.bufferViews)assert.ok(view.byteOffset+view.byteLength<=g.buffers[0].byteLength);
 for(let i=offset+8;i<b.length;i+=4)assert.ok(Number.isFinite(b.readFloatLE(i)));
 assert.ok(g.accessors.every(a=>a.count===36&&a.min.every((v,i)=>v<=a.max[i])));
});
