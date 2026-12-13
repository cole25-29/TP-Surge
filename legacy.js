function initializeCoreMod(){
 var O=Java.type('org.objectweb.asm.Opcodes'), L=Java.type('org.objectweb.asm.tree.InsnList'), I=Java.type('org.objectweb.asm.tree.InsnNode'), V=Java.type('org.objectweb.asm.tree.VarInsnNode'), M=Java.type('org.objectweb.asm.tree.MethodInsnNode'), J=Java.type('org.objectweb.asm.tree.JumpInsnNode'), B=Java.type('org.objectweb.asm.tree.LabelNode'), F=Java.type('org.objectweb.asm.tree.FrameNode');
 var H='com/example/tpsurge/LegacyRegen';
 function call(n,d){return new M(O.INVOKESTATIC,H,n,d,false);}
 function target(n,f){return {target:{type:'CLASS',name:n},transformer:f};}
 function guard(m,ret){var l=new L(),b=new B();l.add(call('enabled','()Z'));l.add(new J(O.IFEQ,b));if(ret===O.IRETURN)l.add(new I(O.ICONST_0));l.add(new I(ret));l.add(b);l.add(new F(O.F_SAME,0,null,0,null));m.instructions.insert(l);m.maxStack=Math.max(m.maxStack,1);}
 return {
 'legacy_template':target('com.dmzrevamp.revamp.strike.StrikeAttackTemplates',function(c){for(var i=0;i<c.methods.size();i++){var m=c.methods.get(i);if(m.name==='registerRaceExclusiveDefaults'){var a=m.instructions.toArray();for(var j=0;j<a.length;j++)if(a[j].getOpcode()===O.RETURN)m.instructions.insertBefore(a[j],call('register','()V'));}}return c;}),
 'legacy_grant':target('com.dmzrevamp.revamp.strike.RaceExclusiveStrikeEvents',function(c){for(var i=0;i<c.methods.size();i++){var m=c.methods.get(i);if(m.name!=='lambda$grantMissing$0')continue;var a=m.instructions.toArray();for(var j=0;j<a.length;j++){var n=a[j];if(n.getOpcode()===O.LDC && String(n.cst)==='namekian_regeneration')n.cst='tpsurge_unused_regeneration';}

 /* Force the normal path without granting early, then seed its changed flag. */
 for(var j=0;j<a.length;j++){var n=a[j];if(n.getOpcode()===O.INVOKEVIRTUAL&&n.name==='hasAllRequired'){var l=new L();l.add(new I(O.POP));l.add(new I(O.ICONST_0));m.instructions.insert(n,l);}if(n.getOpcode()===O.ISTORE&&n.var===4){var p=n.getPrevious();if(p.getOpcode()===O.ICONST_0){var l=new L();l.add(new V(O.ALOAD,1));l.add(call('reconcile','(Ljava/lang/Object;)Z'));m.instructions.insertBefore(p,l);m.instructions.remove(p);break;}}}m.maxStack=Math.max(m.maxStack,5);}return c;}),
 'legacy_wheel':target('com.dragonminez.client.gui.radial.nodes.NamekRegenNode',function(c){for(var i=0;i<c.methods.size();i++){var m=c.methods.get(i);if(m.name==='visible'&&m.desc.endsWith(')Z'))guard(m,O.IRETURN);}return c;}),
 'legacy_packet':target('com.dragonminez.common.network.C2S.NamekRegenC2S',function(c){for(var i=0;i<c.methods.size();i++){var m=c.methods.get(i);if(m.name==='lambda$handle$0')guard(m,O.RETURN);}return c;})
 };}
