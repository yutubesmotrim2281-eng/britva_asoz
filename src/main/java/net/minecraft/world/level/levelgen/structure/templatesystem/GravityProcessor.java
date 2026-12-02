package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.Heightmap;

public class GravityProcessor extends StructureProcessor {
   public static final MapCodec<GravityProcessor> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mf57cd4b5d886b90c -> arg0_mf57cd4b5d886b90c.group(
            Heightmap.Types.CODEC
               .fieldOf("heightmap")
               .orElse(Heightmap.Types.WORLD_SURFACE_WG)
               .forGetter(arg0_m953c74c60cd02cb3 -> arg0_m953c74c60cd02cb3.heightmap),
            Codec.INT.fieldOf("offset").orElse(0).forGetter(arg0_m49e27a0a8f8c8b93 -> arg0_m49e27a0a8f8c8b93.offset)
         )
         .apply(arg0_mf57cd4b5d886b90c, GravityProcessor::new)
   );
   private final Heightmap.Types heightmap;
   private final int offset;

   @Nullable
   @Override
   public StructureTemplate.StructureBlockInfo processBlock(
      LevelReader arg0_ma768113a2bf7e83e,
      BlockPos arg1_ma768113a2bf7e83e,
      BlockPos arg2_ma768113a2bf7e83e,
      StructureTemplate.StructureBlockInfo arg3_ma768113a2bf7e83e,
      StructureTemplate.StructureBlockInfo arg4_ma768113a2bf7e83e,
      StructurePlaceSettings arg5_ma768113a2bf7e83e
   ) {
      Heightmap.Types local7_1_ma768113a2bf7e83e;
      if (arg0_ma768113a2bf7e83e instanceof ServerLevel) {
         if (this.heightmap == Heightmap.Types.WORLD_SURFACE_WG) {
            local7_1_ma768113a2bf7e83e = Heightmap.Types.WORLD_SURFACE;
         } else if (this.heightmap == Heightmap.Types.OCEAN_FLOOR_WG) {
            local7_1_ma768113a2bf7e83e = Heightmap.Types.OCEAN_FLOOR;
         } else {
            local7_1_ma768113a2bf7e83e = this.heightmap;
         }
      } else {
         local7_1_ma768113a2bf7e83e = this.heightmap;
      }

      BlockPos local8_8_ma768113a2bf7e83e = arg4_ma768113a2bf7e83e.pos();
      int local9_9_ma768113a2bf7e83e = arg0_ma768113a2bf7e83e.getHeight(
            local7_1_ma768113a2bf7e83e, local8_8_ma768113a2bf7e83e.getX(), local8_8_ma768113a2bf7e83e.getZ()
         )
         + this.offset;
      int local10_10_ma768113a2bf7e83e = arg3_ma768113a2bf7e83e.pos().getY();
      return new StructureTemplate.StructureBlockInfo(
         new BlockPos(local8_8_ma768113a2bf7e83e.getX(), local9_9_ma768113a2bf7e83e + local10_10_ma768113a2bf7e83e, local8_8_ma768113a2bf7e83e.getZ()),
         arg4_ma768113a2bf7e83e.state(),
         arg4_ma768113a2bf7e83e.nbt()
      );
   }

   @Override
   protected StructureProcessorType<?> getType() {
      return StructureProcessorType.GRAVITY;
   }

   public GravityProcessor(Heightmap.Types arg0_m8a41717d99bc6e01, int arg1_m8a41717d99bc6e01) {
      this.heightmap = arg0_m8a41717d99bc6e01;
      this.offset = arg1_m8a41717d99bc6e01;
   }
}
