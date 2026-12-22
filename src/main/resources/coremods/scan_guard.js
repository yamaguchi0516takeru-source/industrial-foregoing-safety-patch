function initializeCoreMod() {
    var O=Java.type('org.objectweb.asm.Opcodes');
    var Type=Java.type('org.objectweb.asm.Type');
    var InsnList=Java.type('org.objectweb.asm.tree.InsnList');
    var LabelNode=Java.type('org.objectweb.asm.tree.LabelNode');
    var VarInsnNode=Java.type('org.objectweb.asm.tree.VarInsnNode');
    var FieldInsnNode=Java.type('org.objectweb.asm.tree.FieldInsnNode');
    var MethodInsnNode=Java.type('org.objectweb.asm.tree.MethodInsnNode');
    var JumpInsnNode=Java.type('org.objectweb.asm.tree.JumpInsnNode');
    var InsnNode=Java.type('org.objectweb.asm.tree.InsnNode');
    var FrameNode=Java.type('org.objectweb.asm.tree.FrameNode');
    var LdcInsnNode=Java.type('org.objectweb.asm.tree.LdcInsnNode');
    var owner='com/buuz135/industrial/utils/apihandlers/plant/TreeCache';
    var plant='com/buuz135/industrial/utils/apihandlers/plant/TreePlantRecollectable';
    var level='Lnet/minecraft/world/level/Level;';
    var pos='Lnet/minecraft/core/BlockPos;';
    var state='Lnet/minecraft/world/level/block/state/BlockState;';
    var helper='local/ifsafety/ScanGuard';
    function guard(m,booleanResult) {
        var code=new InsnList(), ok=new LabelNode();
        code.add(new VarInsnNode(O.ALOAD,1));
        code.add(new VarInsnNode(O.ALOAD,2));
        code.add(new VarInsnNode(O.ALOAD,0));
        code.add(new FieldInsnNode(O.GETFIELD,plant,'treeCache','Ljava/util/HashMap;'));
        code.add(new MethodInsnNode(O.INVOKESTATIC,helper,'prepare','('+level+pos+'Ljava/util/HashMap;)Z',false));
        code.add(new JumpInsnNode(O.IFNE,ok));
        if(booleanResult) {
            code.add(new InsnNode(O.ICONST_0));
            code.add(new InsnNode(O.IRETURN));
        } else {
            code.add(new MethodInsnNode(O.INVOKESTATIC,'java/util/Collections','emptyList','()Ljava/util/List;',false));
            code.add(new InsnNode(O.ARETURN));
        }
        code.add(ok);
        code.add(new FrameNode(O.F_SAME,0,null,0,null));
        m.instructions.insert(code);
        m.maxStack=Math.max(m.maxStack,3);
        return m;
    }
    function nextOpcode(n) { do { n=n.getNext(); } while(n!=null && n.getOpcode()<0); return n; }
    return {
        scan:{
            target:{type:'METHOD',class:'com.buuz135.industrial.utils.apihandlers.plant.TreeCache',methodName:'scanForTreeBlockSection',methodDesc:'()V'},
            transformer:function(m) {
                var code=new InsnList();
                var fields=[['world',level],['current',pos],['woodCache','Ljava/util/Queue;'],['leavesCache','Ljava/util/Queue;']];
                for(var i=0;i<fields.length;i++) {
                    code.add(new VarInsnNode(O.ALOAD,0));
                    code.add(new FieldInsnNode(O.GETFIELD,owner,fields[i][0],fields[i][1]));
                }
                code.add(new LdcInsnNode(Type.getObjectType('com/buuz135/industrial/utils/BlockUtils')));
                code.add(new MethodInsnNode(O.INVOKESTATIC,helper,'scan','('+level+pos+'Ljava/util/Queue;Ljava/util/Queue;Ljava/lang/Class;)V',false));
                code.add(new InsnNode(O.RETURN));
                m.instructions.clear();
                m.instructions.add(code);
                m.tryCatchBlocks.clear();
                if(m.localVariables!=null) m.localVariables.clear();
                m.visibleLocalVariableAnnotations=null;
                m.invisibleLocalVariableAnnotations=null;
                m.maxLocals=1;
                m.maxStack=5;
                return m;
            }
        },
        eligibility:{
            target:{type:'METHOD',class:'com.buuz135.industrial.utils.apihandlers.plant.TreePlantRecollectable',methodName:'canBeHarvested',methodDesc:'('+level+pos+state+')Z'},
            transformer:function(m) {
                var nodes=m.instructions.toArray(), put=null;
                for(var i=0;i<nodes.length;i++) {
                    var n=nodes[i];
                    if(n.getOpcode()==O.INVOKEVIRTUAL && n.owner=='java/util/HashMap' && n.name=='put' && n.desc=='(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;') {
                        if(put!=null) throw 'IF Safety: unexpected duplicate cache publication';
                        put=n;
                    }
                }
                if(put==null) throw 'IF Safety: cache publication not found';
                var pop=nextOpcode(put), truth=nextOpcode(pop), ret=nextOpcode(truth);
                if(pop.getOpcode()!=O.POP || truth.getOpcode()!=O.ICONST_1 || ret.getOpcode()!=O.IRETURN)
                    throw 'IF Safety: unexpected publication sequence';
                var code=new InsnList();
                code.add(new VarInsnNode(O.ALOAD,1));
                code.add(new VarInsnNode(O.ALOAD,4));
                code.add(new MethodInsnNode(O.INVOKEVIRTUAL,owner,'getWoodCache','()Ljava/util/Queue;',false));
                code.add(new VarInsnNode(O.ALOAD,4));
                code.add(new MethodInsnNode(O.INVOKEVIRTUAL,owner,'getLeavesCache','()Ljava/util/Queue;',false));
                m.instructions.insertBefore(put,code);
                m.instructions.set(put,new MethodInsnNode(O.INVOKESTATIC,helper,'publish','(Ljava/util/HashMap;Ljava/lang/Object;Ljava/lang/Object;'+level+'Ljava/util/Queue;Ljava/util/Queue;)Z',false));
                m.instructions.remove(pop);
                m.instructions.remove(truth);
                m.maxStack=Math.max(m.maxStack,6);
                return guard(m,true);
            }
        },
        harvest:{
            target:{type:'METHOD',class:'com.buuz135.industrial.utils.apihandlers.plant.TreePlantRecollectable',methodName:'doHarvestOperation',methodDesc:'('+level+pos+state+'[Ljava/lang/Object;)Ljava/util/List;'},
            transformer:function(m){return guard(m,false);}
        }
    };
}
