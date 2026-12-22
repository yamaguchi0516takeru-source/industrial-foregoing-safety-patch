package local.ifsafety;

import java.util.*;

/** World-independent, read-only tree traversal. Results are published only after completion. */
final class BoundedTreeScan {
    record Pos(int x, int y, int z) {
        Pos offset(int dx,int dy,int dz) { return new Pos(x+dx,y+dy,z+dz); }
        long distance(Pos other) {
            return Math.abs((long)x-other.x)+Math.abs((long)y-other.y)+Math.abs((long)z-other.z);
        }
    }
    enum Kind { OTHER, WOOD, LEAF }
    interface Reader { Kind read(Pos p) throws Deferred; }
    static final class Deferred extends Exception {
        Deferred(String message) { super(message); }
    }
    record Result(List<Pos> wood,List<Pos> leaves,int reads) {}

    private final Reader reader;
    private final int limit;
    private final Map<Pos,Kind> inspected = new HashMap<>();

    BoundedTreeScan(Reader reader,int limit) {
        this.reader=Objects.requireNonNull(reader);
        if(limit<1) throw new IllegalArgumentException("limit");
        this.limit=limit;
    }

    private Kind inspect(Pos p) throws Deferred {
        Kind known=inspected.get(p);
        if(known!=null) return known;
        if(inspected.size()>=limit) throw new Deferred("scan budget exceeded");
        Kind kind=Objects.requireNonNull(reader.read(p));
        inspected.put(p,kind);
        return kind;
    }

    private Pos highest(Pos start) throws Deferred {
        Pos p=start;
        while(inspect(p.offset(0,1,0))!=Kind.OTHER) p=p.offset(0,1,0);
        return p;
    }

    Result scan(Pos origin) throws Deferred {
        // Preserve the original top-section approach and upward/sideways traversal.
        Pos top=highest(origin);
        Pos firstTop=top;
        for(int dx=0;dx<=1;dx++) for(int dz=0;dz<=1;dz++) {
            Pos candidate=highest(firstTop.offset(dx,0,dz));
            if(candidate.y()>top.y()) top=candidate;
        }
        Pos base=new Pos(origin.x(),top.y()-Math.min(20,top.y()-origin.y()),origin.z());
        Deque<Pos> pending=new ArrayDeque<>();
        Set<Pos> scheduled=new HashSet<>();
        List<Pos> wood=new ArrayList<>(), leaves=new ArrayList<>();
        for(int dx=0;dx<=1;dx++) for(int dz=0;dz<=1;dz++) {
            Pos p=base.offset(dx,0,dz);
            if(scheduled.add(p)) pending.addLast(p);
        }
        while(!pending.isEmpty()) {
            Pos p=pending.removeLast();
            if(p.distance(origin)>100) continue;
            Kind kind=inspect(p);
            if(kind==Kind.OTHER) continue;
            if(kind==Kind.LEAF) leaves.add(p); else wood.add(p);
            for(int dx=-1;dx<=1;dx++) for(int dy=0;dy<=1;dy++) for(int dz=-1;dz<=1;dz++) {
                Pos n=p.offset(dx,dy,dz);
                if(n.distance(origin)<=100 && scheduled.add(n)) pending.addLast(n);
            }
        }
        return new Result(List.copyOf(wood),List.copyOf(leaves),inspected.size());
    }
}
