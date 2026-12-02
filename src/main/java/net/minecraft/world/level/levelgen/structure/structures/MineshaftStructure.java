package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.IntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class MineshaftStructure extends Structure {
   public static final MapCodec<MineshaftStructure> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m3b396c326e44fa98 -> arg0_m3b396c326e44fa98.group(
            settingsCodec(arg0_m3b396c326e44fa98),
            MineshaftStructure.Type.CODEC.fieldOf("mineshaft_type").forGetter(arg0_mb32fae8cb1202032 -> arg0_mb32fae8cb1202032.type)
         )
         .apply(arg0_m3b396c326e44fa98, MineshaftStructure::new)
   );
   private final MineshaftStructure.Type type;

   private int generatePiecesAndAdjust(StructurePiecesBuilder arg0_m15fd44298589270b, Structure.GenerationContext arg1_m15fd44298589270b) {
      ChunkPos local3_1_m15fd44298589270b = arg1_m15fd44298589270b.chunkPos();
      WorldgenRandom local4_2_m15fd44298589270b = arg1_m15fd44298589270b.random();
      ChunkGenerator local5_3_m15fd44298589270b = arg1_m15fd44298589270b.chunkGenerator();
      MineshaftPieces.MineShaftRoom local6_4_m15fd44298589270b = new MineshaftPieces.MineShaftRoom(
         0, local4_2_m15fd44298589270b, local3_1_m15fd44298589270b.getBlockX(2), local3_1_m15fd44298589270b.getBlockZ(2), this.type
      );
      arg0_m15fd44298589270b.addPiece(local6_4_m15fd44298589270b);
      local6_4_m15fd44298589270b.addChildren(local6_4_m15fd44298589270b, arg0_m15fd44298589270b, local4_2_m15fd44298589270b);
      int local7_5_m15fd44298589270b = local5_3_m15fd44298589270b.getSeaLevel();
      if (this.type == MineshaftStructure.Type.MESA) {
         BlockPos local8_6_m15fd44298589270b = arg0_m15fd44298589270b.getBoundingBox().getCenter();
         int local9_7_m15fd44298589270b = local5_3_m15fd44298589270b.getBaseHeight(
            local8_6_m15fd44298589270b.getX(),
            local8_6_m15fd44298589270b.getZ(),
            Heightmap.Types.WORLD_SURFACE_WG,
            arg1_m15fd44298589270b.heightAccessor(),
            arg1_m15fd44298589270b.randomState()
         );
         int local10_10_m15fd44298589270b = local9_7_m15fd44298589270b <= local7_5_m15fd44298589270b
            ? local7_5_m15fd44298589270b
            : Mth.randomBetweenInclusive(local4_2_m15fd44298589270b, local7_5_m15fd44298589270b, local9_7_m15fd44298589270b);
         int local11_11_m15fd44298589270b = local10_10_m15fd44298589270b - local8_6_m15fd44298589270b.getY();
         arg0_m15fd44298589270b.offsetPiecesVertically(local11_11_m15fd44298589270b);
         return local11_11_m15fd44298589270b;
      } else {
         return arg0_m15fd44298589270b.moveBelowSeaLevel(local7_5_m15fd44298589270b, local5_3_m15fd44298589270b.getMinY(), local4_2_m15fd44298589270b, 10);
      }
   }

   @Override
   public StructureType<?> type() {
      return StructureType.MINESHAFT;
   }

   public MineshaftStructure(Structure.StructureSettings arg0_md75d5c1eda43693f, MineshaftStructure.Type arg1_md75d5c1eda43693f) {
      super(arg0_md75d5c1eda43693f);
      this.type = arg1_md75d5c1eda43693f;
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext arg0_m02192318d1c654ac) {
      arg0_m02192318d1c654ac.random().nextDouble();
      ChunkPos local2_1_m02192318d1c654ac = arg0_m02192318d1c654ac.chunkPos();
      BlockPos local3_2_m02192318d1c654ac = new BlockPos(local2_1_m02192318d1c654ac.getMiddleBlockX(), 50, local2_1_m02192318d1c654ac.getMinBlockZ());
      StructurePiecesBuilder local4_3_m02192318d1c654ac = new StructurePiecesBuilder();
      int local5_4_m02192318d1c654ac = this.generatePiecesAndAdjust(local4_3_m02192318d1c654ac, arg0_m02192318d1c654ac);
      return Optional.of(
         new Structure.GenerationStub(local3_2_m02192318d1c654ac.offset(0, local5_4_m02192318d1c654ac, 0), Either.right(local4_3_m02192318d1c654ac))
      );
   }

   public enum Type implements StringRepresentable {
      NORMAL("normal", Blocks.OAK_LOG, Blocks.OAK_PLANKS, Blocks.OAK_FENCE),
      MESA("mesa", Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_FENCE);

      public static final Codec<MineshaftStructure.Type> CODEC = StringRepresentable.fromEnum(MineshaftStructure.Type::values);
      private static final IntFunction<MineshaftStructure.Type> BY_ID = ByIdMap.continuous(Enum::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
      private final String name;
      private final BlockState woodState;
      private final BlockState planksState;
      private final BlockState fenceState;

      Type(String arg2_mc34c771d35494a67, Block arg3_mc34c771d35494a67, Block arg4_mc34c771d35494a67, Block arg5_mc34c771d35494a67) {
         this.name = arg2_mc34c771d35494a67;
         this.woodState = arg3_mc34c771d35494a67.defaultBlockState();
         this.planksState = arg4_mc34c771d35494a67.defaultBlockState();
         this.fenceState = arg5_mc34c771d35494a67.defaultBlockState();
      }

      public String getName() {
         return this.name;
      }

      public static MineshaftStructure.Type byId(int arg0_mee0591feb6cd010c) {
         return BY_ID.apply(arg0_mee0591feb6cd010c);
      }

      public BlockState getWoodState() {
         return this.woodState;
      }

      public BlockState getPlanksState() {
         return this.planksState;
      }

      public BlockState getFenceState() {
         return this.fenceState;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
