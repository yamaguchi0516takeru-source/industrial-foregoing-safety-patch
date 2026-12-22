package local.ifsafety;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
public final class ScanGuard {
 private ScanGuard() {}
 public static boolean mayScan(Level level, BlockPos origin) {
  if (!(level instanceof ServerLevel server) || origin == null) return false;
  // IF checks distance after reading a neighbor. Include the extra block.
  if (server.getServer().getTickCount() < 200) return false;
  int minX=(origin.getX()-101)>>4, maxX=(origin.getX()+101)>>4;
  int minZ=(origin.getZ()-101)>>4, maxZ=(origin.getZ()+101)>>4;
  for(int x=minX;x<=maxX;x++) for(int z=minZ;z<=maxZ;z++)
   if(server.getChunkSource().getChunkNow(x,z)==null) return false;
  return true;
 }
}
