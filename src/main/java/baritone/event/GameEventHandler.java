package baritone.event;

import baritone.Baritone;
import baritone.api.event.events.BlockChangeEvent;
import baritone.api.event.events.BlockInteractEvent;
import baritone.api.event.events.ChatEvent;
import baritone.api.event.events.ChunkEvent;
import baritone.api.event.events.PacketEvent;
import baritone.api.event.events.PathEvent;
import baritone.api.event.events.PlayerUpdateEvent;
import baritone.api.event.events.RenderEvent;
import baritone.api.event.events.RotationMoveEvent;
import baritone.api.event.events.SprintStateEvent;
import baritone.api.event.events.TabCompleteEvent;
import baritone.api.event.events.TickEvent;
import baritone.api.event.events.WorldEvent;
import baritone.api.event.events.type.EventState;
import baritone.api.event.listener.IEventBus;
import baritone.api.event.listener.IGameEventListener;
import baritone.api.utils.Helper;
import baritone.api.utils.Pair;
import baritone.cache.CachedChunk;
import baritone.cache.WorldProvider;
import baritone.utils.BlockStateInterface;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.chunk.LevelChunk;

public final class GameEventHandler implements Helper, IEventBus {
   private final Baritone baritone;
   private final List<IGameEventListener> listeners = new CopyOnWriteArrayList<>();

   @Override
   public void onPlayerDeath() {
      this.listeners.forEach(IGameEventListener::onPlayerDeath);
   }

   @Override
   public void onPlayerRotationMove(RotationMoveEvent arg0_m8984174c75b52dbb) {
      this.listeners.forEach(arg1_m5ae24c972cc0fed4 -> arg1_m5ae24c972cc0fed4.onPlayerRotationMove(arg0_m8984174c75b52dbb));
   }

   @Override
   public final void onWorldEvent(WorldEvent arg0_md52c9e6bc0b15117) {
      WorldProvider local2_1_md52c9e6bc0b15117 = this.baritone.getWorldProvider();
      if (arg0_md52c9e6bc0b15117.getState() == EventState.POST) {
         local2_1_md52c9e6bc0b15117.closeWorld();
         if (arg0_md52c9e6bc0b15117.getWorld() != null) {
            local2_1_md52c9e6bc0b15117.initWorld(arg0_md52c9e6bc0b15117.getWorld());
         }
      }

      this.listeners.forEach(arg1_mdac4cd3929dfe34d -> arg1_mdac4cd3929dfe34d.onWorldEvent(arg0_md52c9e6bc0b15117));
   }

   @Override
   public void onBlockChange(BlockChangeEvent arg0_mcd7732e6ff4d1302) {
      if (Baritone.settings().repackOnAnyBlockChange.value) {
         boolean local2_1_mcd7732e6ff4d1302 = arg0_mcd7732e6ff4d1302.getBlocks()
            .stream()
            .map(Pair::second)
            .map(BlockBehaviour.BlockStateBase::getBlock)
            .anyMatch(CachedChunk.BLOCKS_TO_KEEP_TRACK_OF::contains);
         if (local2_1_mcd7732e6ff4d1302) {
            this.baritone
               .getWorldProvider()
               .ifWorldLoaded(
                  arg1_ma98e018335613045 -> {
                     Level local3_1_ma98e018335613045 = this.baritone.getPlayerContext().world();
                     if (local3_1_ma98e018335613045 != null) {
                        ChunkPos local4_3_ma98e018335613045 = arg0_mcd7732e6ff4d1302.getChunkPos();
                        arg1_ma98e018335613045.getCachedWorld()
                           .queueForPacking(local3_1_ma98e018335613045.getChunk(local4_3_ma98e018335613045.x, local4_3_ma98e018335613045.z));
                     }
                  }
               );
         }
      }

      this.listeners.forEach(arg1_mf4a30113e72c2e8c -> arg1_mf4a30113e72c2e8c.onBlockChange(arg0_mcd7732e6ff4d1302));
   }

   @Override
   public void onPlayerSprintState(SprintStateEvent arg0_m807c42511000e174) {
      this.listeners.forEach(arg1_m6e18fc8a63643257 -> arg1_m6e18fc8a63643257.onPlayerSprintState(arg0_m807c42511000e174));
   }

   @Override
   public void onChunkEvent(ChunkEvent arg0_m336b1ec402f14593) {
      EventState local2_1_m336b1ec402f14593 = arg0_m336b1ec402f14593.getState();
      ChunkEvent.Type local3_2_m336b1ec402f14593 = arg0_m336b1ec402f14593.getType();
      Level local4_3_m336b1ec402f14593 = this.baritone.getPlayerContext().world();
      if (local4_3_m336b1ec402f14593 != null) {
         boolean local5_7_m336b1ec402f14593 = local2_1_m336b1ec402f14593 == EventState.PRE
            && local3_2_m336b1ec402f14593 == ChunkEvent.Type.UNLOAD
            && local4_3_m336b1ec402f14593.getChunkSource().getChunk(arg0_m336b1ec402f14593.getX(), arg0_m336b1ec402f14593.getZ(), null, false) != null;
         if (arg0_m336b1ec402f14593.isPostPopulate() || local5_7_m336b1ec402f14593) {
            this.baritone.getWorldProvider().ifWorldLoaded(arg2_m9d51a8bdb3f990f9 -> {
               LevelChunk local3_1_m9d51a8bdb3f990f9 = local4_3_m336b1ec402f14593.getChunk(arg0_m336b1ec402f14593.getX(), arg0_m336b1ec402f14593.getZ());
               arg2_m9d51a8bdb3f990f9.getCachedWorld().queueForPacking(local3_1_m9d51a8bdb3f990f9);
            });
         }

         this.listeners.forEach(arg1_m9d7648cb879d77d4 -> arg1_m9d7648cb879d77d4.onChunkEvent(arg0_m336b1ec402f14593));
      }
   }

   @Override
   public final void onSendPacket(PacketEvent arg0_m53e17a645c0444cf) {
      this.listeners.forEach(arg1_me53b55cd9fd64034 -> arg1_me53b55cd9fd64034.onSendPacket(arg0_m53e17a645c0444cf));
   }

   @Override
   public void onPostTick(TickEvent arg0_m79a2b67de01f2869) {
      this.listeners.forEach(arg1_m83fb8179bb7023b9 -> arg1_m83fb8179bb7023b9.onPostTick(arg0_m79a2b67de01f2869));
   }

   public GameEventHandler(Baritone arg0_m83ecb9c83f16786c) {
      this.baritone = arg0_m83ecb9c83f16786c;
   }

   @Override
   public void onPreTabComplete(TabCompleteEvent arg0_mc07f097ef8eb398b) {
      this.listeners.forEach(arg1_m45633f0d8cbf4bb2 -> arg1_m45633f0d8cbf4bb2.onPreTabComplete(arg0_mc07f097ef8eb398b));
   }

   @Override
   public final void registerEventListener(IGameEventListener arg0_mb0f0309dd637785a) {
      this.listeners.add(arg0_mb0f0309dd637785a);
   }

   @Override
   public final void onSendChatMessage(ChatEvent arg0_m8d2a934e02de7a97) {
      this.listeners.forEach(arg1_med32ef0b56b7e256 -> arg1_med32ef0b56b7e256.onSendChatMessage(arg0_m8d2a934e02de7a97));
   }

   @Override
   public final void onRenderPass(RenderEvent arg0_mbd6fabe8a143f6c5) {
      this.listeners.forEach(arg1_me53f9669e1d0c7d3 -> arg1_me53f9669e1d0c7d3.onRenderPass(arg0_mbd6fabe8a143f6c5));
   }

   @Override
   public final void onTick(TickEvent arg0_m546dccdfcf28a990) {
      if (arg0_m546dccdfcf28a990.getType() == TickEvent.Type.IN) {
         try {
            this.baritone.bsi = new BlockStateInterface(this.baritone.getPlayerContext(), true);
         } catch (Exception local2_4_m546dccdfcf28a990) {
            local2_4_m546dccdfcf28a990.printStackTrace();
            this.baritone.bsi = null;
         }
      } else {
         this.baritone.bsi = null;
      }

      this.listeners.forEach(arg1_md440d6c956ff45e0 -> arg1_md440d6c956ff45e0.onTick(arg0_m546dccdfcf28a990));
   }

   @Override
   public void onPathEvent(PathEvent arg0_m48f5628471422cbe) {
      this.listeners.forEach(arg1_m16c721c43b7e7540 -> arg1_m16c721c43b7e7540.onPathEvent(arg0_m48f5628471422cbe));
   }

   @Override
   public void onBlockInteract(BlockInteractEvent arg0_me4e0f737217f03f4) {
      this.listeners.forEach(arg1_m79fa0b6e537b90b3 -> arg1_m79fa0b6e537b90b3.onBlockInteract(arg0_me4e0f737217f03f4));
   }

   @Override
   public final void onPlayerUpdate(PlayerUpdateEvent arg0_m12976a3ecba1ac06) {
      this.listeners.forEach(arg1_m4b0f887735530e50 -> arg1_m4b0f887735530e50.onPlayerUpdate(arg0_m12976a3ecba1ac06));
   }

   @Override
   public final void onReceivePacket(PacketEvent arg0_mb2ae9693f1d2b520) {
      this.listeners.forEach(arg1_ma7521fd694d2123d -> arg1_ma7521fd694d2123d.onReceivePacket(arg0_mb2ae9693f1d2b520));
   }
}
