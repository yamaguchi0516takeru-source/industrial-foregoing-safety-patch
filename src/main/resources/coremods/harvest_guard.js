function initializeCoreMod() {
 var Opcodes=Java.type('org.objectweb.asm.Opcodes');
 var InsnList=Java.type('org.objectweb.asm.tree.InsnList');
 var VarInsnNode=Java.type('org.objectweb.asm.tree.VarInsnNode');
 var FieldInsnNode=Java.type('org.objectweb.asm.tree.FieldInsnNode');
 var MethodInsnNode=Java.type('org.objectweb.asm.tree.MethodInsnNode');
 var JumpInsnNode=Java.type('org.objectweb.asm.tree.JumpInsnNode');
 var LabelNode=Java.type('org.objectweb.asm.tree.LabelNode');
 var InsnNode=Java.type('org.objectweb.asm.tree.InsnNode');
 return {'guard_chop': {
 target:{type:'METHOD',class:'com.buuz135.industrial.utils.apihandlers.plant.TreeCache',methodName:'chop',methodDesc:'(Ljava/util/Queue;Z)Ljava/util/List;'},
 transformer:function(method) {
 var code=new InsnList(); var proceed=new LabelNode();
 code.add(new VarInsnNode(Opcodes.ALOAD,0));
 code.add(new FieldInsnNode(Opcodes.GETFIELD,'com/buuz135/industrial/utils/apihandlers/plant/TreeCache','world','Lnet/minecraft/world/level/Level;'));
 code.add(new VarInsnNode(Opcodes.ALOAD,1));
 code.add(new MethodInsnNode(Opcodes.INVOKESTATIC,'local/ifsafety/HarvestGuard','mayChop','(Lnet/minecraft/world/level/Level;Ljava/util/Queue;)Z',false));
 code.add(new JumpInsnNode(Opcodes.IFNE,proceed));
 code.add(new MethodInsnNode(Opcodes.INVOKESTATIC,'java/util/Collections','emptyList','()Ljava/util/List;',false));
 code.add(new InsnNode(Opcodes.ARETURN));
 code.add(proceed);
 code.add(new (Java.type('org.objectweb.asm.tree.FrameNode'))(Opcodes.F_SAME,0,null,0,null));
 method.maxStack=Math.max(method.maxStack,2);
 method.instructions.insert(code);
 return method;
 }
 }};
}
