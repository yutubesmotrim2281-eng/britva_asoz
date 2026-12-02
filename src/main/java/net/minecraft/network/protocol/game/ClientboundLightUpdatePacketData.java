package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import io.netty.buffer.ByteBuf;
import java.util.BitSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.lighting.LevelLightEngine;

public class ClientboundLightUpdatePacketData {
   private static final StreamCodec<ByteBuf, byte[]> DATA_LAYER_STREAM_CODEC = ByteBufCodecs.byteArray(2048);
   private final BitSet skyYMask;
   private final BitSet blockYMask;
   private final BitSet emptySkyYMask;
   private final BitSet emptyBlockYMask;
   private final List<byte[]> skyUpdates;
   private final List<byte[]> blockUpdates;

   public BitSet getEmptyBlockYMask() {
      return this.emptyBlockYMask;
   }

   private void prepareSectionData(
      ChunkPos arg0_m4d43984877cfd3d5,
      LevelLightEngine arg1_m4d43984877cfd3d5,
      LightLayer arg2_m4d43984877cfd3d5,
      int arg3_m4d43984877cfd3d5,
      BitSet arg4_m4d43984877cfd3d5,
      BitSet arg5_m4d43984877cfd3d5,
      List<byte[]> arg6_m4d43984877cfd3d5
   ) {
      DataLayer local8_1_m4d43984877cfd3d5 = arg1_m4d43984877cfd3d5.getLayerListener(arg2_m4d43984877cfd3d5)
         .getDataLayerData(SectionPos.of(arg0_m4d43984877cfd3d5, arg1_m4d43984877cfd3d5.getMinLightSection() + arg3_m4d43984877cfd3d5));
      if (local8_1_m4d43984877cfd3d5 != null) {
         if (local8_1_m4d43984877cfd3d5.isEmpty()) {
            arg5_m4d43984877cfd3d5.set(arg3_m4d43984877cfd3d5);
         } else {
            arg4_m4d43984877cfd3d5.set(arg3_m4d43984877cfd3d5);
            arg6_m4d43984877cfd3d5.add(local8_1_m4d43984877cfd3d5.copy().getData());
         }
      }
   }

   public BitSet getSkyYMask() {
      return this.skyYMask;
   }

   public ClientboundLightUpdatePacketData(FriendlyByteBuf arg0_mb1b3e8f5ed9301d9, int arg1_mb1b3e8f5ed9301d9, int arg2_mb1b3e8f5ed9301d9) {
      this.skyYMask = arg0_mb1b3e8f5ed9301d9.readBitSet();
      this.blockYMask = arg0_mb1b3e8f5ed9301d9.readBitSet();
      this.emptySkyYMask = arg0_mb1b3e8f5ed9301d9.readBitSet();
      this.emptyBlockYMask = arg0_mb1b3e8f5ed9301d9.readBitSet();
      this.skyUpdates = arg0_mb1b3e8f5ed9301d9.readList(DATA_LAYER_STREAM_CODEC);
      this.blockUpdates = arg0_mb1b3e8f5ed9301d9.readList(DATA_LAYER_STREAM_CODEC);
   }

   public void write(FriendlyByteBuf arg0_ma93dd9d661b89c7c) {
      arg0_ma93dd9d661b89c7c.writeBitSet(this.skyYMask);
      arg0_ma93dd9d661b89c7c.writeBitSet(this.blockYMask);
      arg0_ma93dd9d661b89c7c.writeBitSet(this.emptySkyYMask);
      arg0_ma93dd9d661b89c7c.writeBitSet(this.emptyBlockYMask);
      arg0_ma93dd9d661b89c7c.writeCollection(this.skyUpdates, DATA_LAYER_STREAM_CODEC);
      arg0_ma93dd9d661b89c7c.writeCollection(this.blockUpdates, DATA_LAYER_STREAM_CODEC);
   }

   public ClientboundLightUpdatePacketData(
      ChunkPos arg0_mb13a5caff478ad81,
      LevelLightEngine arg1_mb13a5caff478ad81,
      @Nullable BitSet arg2_mb13a5caff478ad81,
      @Nullable BitSet arg3_mb13a5caff478ad81
   ) {
      this.skyYMask = new BitSet();
      this.blockYMask = new BitSet();
      this.emptySkyYMask = new BitSet();
      this.emptyBlockYMask = new BitSet();
      this.skyUpdates = Lists.newArrayList();
      this.blockUpdates = Lists.newArrayList();

      for (int local5_1_mb13a5caff478ad81 = 0; local5_1_mb13a5caff478ad81 < arg1_mb13a5caff478ad81.getLightSectionCount(); local5_1_mb13a5caff478ad81++) {
         if (arg2_mb13a5caff478ad81 == null || arg2_mb13a5caff478ad81.get(local5_1_mb13a5caff478ad81)) {
            this.prepareSectionData(
               arg0_mb13a5caff478ad81, arg1_mb13a5caff478ad81, LightLayer.SKY, local5_1_mb13a5caff478ad81, this.skyYMask, this.emptySkyYMask, this.skyUpdates
            );
         }

         if (arg3_mb13a5caff478ad81 == null || arg3_mb13a5caff478ad81.get(local5_1_mb13a5caff478ad81)) {
            this.prepareSectionData(
               arg0_mb13a5caff478ad81,
               arg1_mb13a5caff478ad81,
               LightLayer.BLOCK,
               local5_1_mb13a5caff478ad81,
               this.blockYMask,
               this.emptyBlockYMask,
               this.blockUpdates
            );
         }
      }
   }

   public List<byte[]> getBlockUpdates() {
      return this.blockUpdates;
   }

   public BitSet getEmptySkyYMask() {
      return this.emptySkyYMask;
   }

   public List<byte[]> getSkyUpdates() {
      return this.skyUpdates;
   }

   public BitSet getBlockYMask() {
      return this.blockYMask;
   }
}
