package local.ifsafety;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import java.util.Queue;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
public final class HarvestGuard {
 private static final Logger LOG = LogUtils.getLogger();
 private static long lastLog = Long.MIN_VALUE;
 private static boolean logged;
 public static boolean mayChop(Level level, Queue<?> queue) {
  if(!logged) { logged=true; LOG.info("IF Safety: harvest guard hook active"); }
  return mayProcessQueue(level,queue);
 }
 static boolean mayProcessQueue(Level level, Queue<?> queue) {
  if (!(level instanceof ServerLevel server) || queue == null || !server.getServer().isSameThread()) return false;
  if (server.getServer().getTickCount() < 200) return false;
  if (!(queue.peek() instanceof BlockPos pos)) return false;
  int cx = pos.getX() >> 4, cz = pos.getZ() >> 4;
  for(int x=cx-1;x<=cx+1;x++) for(int z=cz-1;z<=cz+1;z++) {
   if(server.getChunkSource().getChunkNow(x,z)==null) {
    long now=System.nanoTime();
    if(lastLog==Long.MIN_VALUE || now-lastLog>=10_000_000_000L) {
     lastLog=now; LOG.warn("IF Safety: deferred tree harvest at {} (missing chunk {}, {})",pos,x,z);
    }
    return false;
   }
  }
  return true;
 }
}
