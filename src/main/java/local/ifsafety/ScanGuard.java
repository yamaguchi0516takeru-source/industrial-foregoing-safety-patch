package local.ifsafety;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
public final class ScanGuard {
 private ScanGuard() {}
 private static final java.util.Map<ServerLevel, java.util.LinkedHashMap<Long,Integer>> RETRY = new java.util.WeakHashMap<>();
 private static final int RETRY_TICKS=200;
 private static final int MAX_ENTRIES=4096;
 public static boolean mayScan(Level level, BlockPos origin) {
  if (!(level instanceof ServerLevel server) || origin == null) return false;
  // IF checks distance after reading a neighbor. Include the extra block.
  if (server.getServer().getTickCount() < 200) return false;
  int tick=server.getServer().getTickCount();
  var pending=RETRY.computeIfAbsent(server,k->new java.util.LinkedHashMap<>());
  long key=origin.asLong();
  Integer until=pending.get(key);
  if(until!=null && tick-until<0) return false;
  pending.remove(key);
  int minX=(origin.getX()-101)>>4, maxX=(origin.getX()+101)>>4;
  int minZ=(origin.getZ()-101)>>4, maxZ=(origin.getZ()+101)>>4;
  for(int x=minX;x<=maxX;x++) for(int z=minZ;z<=maxZ;z++)
   if(server.getChunkSource().getChunkNow(x,z)==null) {
    if(pending.size()>=MAX_ENTRIES) pending.remove(pending.keySet().iterator().next());
    pending.put(key,tick+RETRY_TICKS);
    return false;
   }
  return true;
 }
}
