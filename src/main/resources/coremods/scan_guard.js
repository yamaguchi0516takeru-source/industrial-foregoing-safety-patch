function initializeCoreMod() {
 var O=Java.type('org.objectweb.asm.Opcodes');
 var A={}; ['InsnList','LabelNode','VarInsnNode','FieldInsnNode','MethodInsnNode','JumpInsnNode','InsnNode','FrameNode'].forEach(function(n){A[n]=Java.type('org.objectweb.asm.tree.'+n);});
 var owner='com/buuz135/industrial/utils/apihandlers/plant/TreeCache';
 return {harvest_preflight:{target:{type:'METHOD',class:'com.buuz135.industrial.utils.apihandlers.plant.TreePlantRecollectable',methodName:'canBeHarvested',methodDesc:'(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z'},transformer:function(m){var code=new A.InsnList(),ok=new A.LabelNode(); code.add(new A.VarInsnNode(O.ALOAD,1));code.add(new A.VarInsnNode(O.ALOAD,2));code.add(new A.MethodInsnNode(O.INVOKESTATIC,'local/ifsafety/ScanGuard','mayScan','(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z',false));code.add(new A.JumpInsnNode(O.IFNE,ok));code.add(new A.InsnNode(O.ICONST_0));code.add(new A.InsnNode(O.IRETURN));code.add(ok);code.add(new A.FrameNode(O.F_SAME,0,null,0,null));m.instructions.insert(code);m.maxStack=Math.max(m.maxStack,2);return m;}},scan_guard:{target:{type:'METHOD',class:owner.replace(/\//g,'.'),methodName:'scanForTreeBlockSection',methodDesc:'()V'},transformer:function(m){
 var code=new A.InsnList(), ok=new A.LabelNode();
 code.add(new A.VarInsnNode(O.ALOAD,0));
 code.add(new A.FieldInsnNode(O.GETFIELD,owner,'world','Lnet/minecraft/world/level/Level;'));
 code.add(new A.VarInsnNode(O.ALOAD,0));
 code.add(new A.FieldInsnNode(O.GETFIELD,owner,'current','Lnet/minecraft/core/BlockPos;'));
 code.add(new A.MethodInsnNode(O.INVOKESTATIC,'local/ifsafety/ScanGuard','mayScan','(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z',false));
 code.add(new A.JumpInsnNode(O.IFNE,ok));
 code.add(new A.InsnNode(O.RETURN));
 code.add(ok);
 code.add(new A.FrameNode(O.F_SAME,0,null,0,null));
 m.instructions.insert(code); m.maxStack=Math.max(m.maxStack,2); return m;
 }}};
}
