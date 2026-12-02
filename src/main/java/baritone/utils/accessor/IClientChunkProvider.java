package baritone.utils.accessor;

import net.minecraft.client.multiplayer.ClientChunkCache;

public interface IClientChunkProvider {
   IChunkArray extractReferenceArray();

   ClientChunkCache createThreadSafeCopy();
}
