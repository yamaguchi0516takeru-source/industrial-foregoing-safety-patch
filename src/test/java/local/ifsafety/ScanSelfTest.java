package local.ifsafety;

import java.util.*;
import static local.ifsafety.BoundedTreeScan.*;

public final class ScanSelfTest {
    private static void require(boolean b,String message) { if(!b) throw new AssertionError(message); }
    public static void main(String[] args) throws Exception {
        Pos root=new Pos(0,64,0), top=root.offset(0,1,0), leaf=root.offset(1,1,0);
        Map<Pos,Kind> tree=Map.of(root,Kind.WOOD,top,Kind.WOOD,leaf,Kind.LEAF);
        Set<Pos> inspected=new HashSet<>();
        Result result=new BoundedTreeScan(p->{
            require(inspected.add(p),"duplicate read");
            return tree.getOrDefault(p,Kind.OTHER);
        },4096).scan(root);
        require(new HashSet<>(result.wood()).equals(Set.of(root,top)),"wood mismatch");
        require(result.leaves().equals(List.of(leaf)),"leaf mismatch");
        require(result.reads()==inspected.size(),"read count mismatch");
        int[] reads={0};
        try {
            new BoundedTreeScan(p->{reads[0]++;return Kind.WOOD;},4096).scan(root);
            throw new AssertionError("expected budget failure");
        } catch(Deferred expected) {
            require(reads[0]==4096,"budget exceeded");
        }
        try {
            new BoundedTreeScan(p->{
                if(p.x()<0) throw new Deferred("unloaded chunk");
                return tree.getOrDefault(p,Kind.OTHER);
            },4096).scan(root);
            throw new AssertionError("expected unloaded chunk deferral");
        } catch(Deferred expected) { require(expected.getMessage().contains("unloaded"),"wrong reason"); }
        require(new BoundedTreeScan(p->Kind.OTHER,4096).scan(root).wood().isEmpty(),"empty scan");
        System.out.println("ScanSelfTest passed: normal tree, deduplication, budget, missing chunk, empty scan");
    }
}
