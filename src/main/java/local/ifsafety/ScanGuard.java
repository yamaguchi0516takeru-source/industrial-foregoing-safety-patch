package local.ifsafety;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.*;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

public final class ScanGuard {
    private ScanGuard() {}
    private static final Logger LOG=LogUtils.getLogger();
    private static final int RETRY_TICKS=200, MAX_ENTRIES=4096, MAX_READS=4096;
    private static final Map<ServerLevel,LinkedHashMap<Long,Integer>> RETRY=new WeakHashMap<>();
    private record CacheOwner(WeakReference<Level> level, WeakReference<Queue<?>> wood, WeakReference<Queue<?>> leaves) {}
    private static final Map<Object,CacheOwner> CACHE_WORLDS=new WeakHashMap<>();
    private static long lastLog=Long.MIN_VALUE;
    private static boolean logged;
    private record Classifier(Method leaves,Method logs) {}
    private static final ClassValue<Classifier> CLASSIFIERS=new ClassValue<>() {
        @Override protected Classifier computeValue(Class<?> cls) {
            try {
                return new Classifier(cls.getMethod("isLeaves",Level.class,BlockPos.class),
                                      cls.getMethod("isLog",Level.class,BlockPos.class));
            } catch(ReflectiveOperationException e) {
                throw new IllegalStateException("IF classifier unavailable",e);
            }
        }
    };

    private static void defer(ServerLevel server,BlockPos pos,String reason) {
        int tick=server.getServer().getTickCount();
        var pending=RETRY.computeIfAbsent(server,k->new LinkedHashMap<>());
        if(pending.size()>=MAX_ENTRIES && !pending.containsKey(pos.asLong()))
            pending.remove(pending.keySet().iterator().next());
        pending.put(pos.asLong(),tick+RETRY_TICKS);
        long now=System.nanoTime();
        if(lastLog==Long.MIN_VALUE || now-lastLog>=10_000_000_000L) {
            lastLog=now;
            LOG.warn("IF Safety: deferred tree scan at {} in {}: {}",pos,server.dimension().location(),reason);
        }
    }

    public static boolean mayScan(Level level,BlockPos origin) {
        if(!(level instanceof ServerLevel server) || origin==null ||
           !server.getServer().isSameThread() || server.getServer().getTickCount()<200) return false;
        var pending=RETRY.computeIfAbsent(server,k->new LinkedHashMap<>());
        Integer until=pending.get(origin.asLong());
        if(until!=null && server.getServer().getTickCount()-until<0) return false;
        pending.remove(origin.asLong());
        if(server.getChunkSource().getChunkNow(origin.getX()>>4,origin.getZ()>>4)==null) {
            defer(server,origin,"origin chunk unavailable");
            return false;
        }
        return true;
    }

    // Original IF cache keys are positions, not dimension IDs. Discard stale cross-world entries.
    public static boolean prepare(Level level,BlockPos origin,HashMap<?,?> cache) {
        if(!mayScan(level,origin)) return false;
        Object previous=cache.get(origin);
        if(previous!=null) {
            CacheOwner owner=CACHE_WORLDS.get(previous);
            if(owner==null || owner.level().get()!=level || owner.wood().get()==null || owner.leaves().get()==null) {
                cache.remove(origin);
            } else if(!headReady(level,owner.wood().get(),owner.leaves().get())) {
                return false;
            }
        }
        return true;
    }

    private static boolean headReady(Level level,Queue<?> wood,Queue<?> leaves) {
        if(!leaves.isEmpty()) return HarvestGuard.mayProcessQueue(level,leaves);
        return wood.isEmpty() || HarvestGuard.mayProcessQueue(level,wood);
    }

    @SuppressWarnings({"rawtypes","unchecked"})
    public static boolean publish(HashMap map,Object key,Object cache,Level level,Queue<?> wood,Queue<?> leaves) {
        if(wood.isEmpty() && leaves.isEmpty()) return false;
        CACHE_WORLDS.put(cache,new CacheOwner(new WeakReference<>(level),new WeakReference<>(wood),new WeakReference<>(leaves)));
        map.put(key,cache);
        return headReady(level,wood,leaves);
    }

    private static BoundedTreeScan.Kind read(ServerLevel server,BlockPos pos,Classifier cls) throws BoundedTreeScan.Deferred {
        if(pos.getY()<server.getMinBuildHeight() || pos.getY()>=server.getMaxBuildHeight())
            return BoundedTreeScan.Kind.OTHER;
        if(server.getChunkSource().getChunkNow(pos.getX()>>4,pos.getZ()>>4)==null)
            throw new BoundedTreeScan.Deferred("missing chunk at "+pos);
        try {
            // Use the actual IF predicates, preserving its special and modded block recognition.
            if(Boolean.TRUE.equals(cls.leaves().invoke(null,server,pos))) return BoundedTreeScan.Kind.LEAF;
            if(Boolean.TRUE.equals(cls.logs().invoke(null,server,pos))) return BoundedTreeScan.Kind.WOOD;
            return BoundedTreeScan.Kind.OTHER;
        } catch(ReflectiveOperationException e) {
            throw new BoundedTreeScan.Deferred("IF classifier failed: "+e.getClass().getSimpleName());
        }
    }

    private static BlockPos convert(BoundedTreeScan.Pos p) { return new BlockPos(p.x(),p.y(),p.z()); }

    public static void scan(Level level,BlockPos origin,Queue<BlockPos> wood,Queue<BlockPos> leaves,Class<?> blockUtils) {
        if(!wood.isEmpty() || !leaves.isEmpty() || !mayScan(level,origin)) return;
        ServerLevel server=(ServerLevel)level;
        if(!logged) { logged=true; LOG.info("IF Safety: bounded tree scan hook active (4096-position limit)"); }
        try {
            Classifier cls=CLASSIFIERS.get(blockUtils);
            var scanner=new BoundedTreeScan(p->read(server,convert(p),cls),MAX_READS);
            var result=scanner.scan(new BoundedTreeScan.Pos(origin.getX(),origin.getY(),origin.getZ()));
            // No world mutations during scan; only publish complete results to existing priority queues.
            result.wood().forEach(p->wood.add(convert(p)));
            result.leaves().forEach(p->leaves.add(convert(p)));
        } catch(BoundedTreeScan.Deferred | IllegalStateException e) {
            wood.clear();
            leaves.clear();
            defer(server,origin,e.getMessage());
        }
    }
}
