package net.minecraft.world.level.levelgen.structure.pools;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class FeaturePoolElement extends StructurePoolElement {
   public static final MapCodec<FeaturePoolElement> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m30190dbf6dfe4dfe -> arg0_m30190dbf6dfe4dfe.group(
            PlacedFeature.CODEC.fieldOf("feature").forGetter(arg0_m518979547aba4619 -> arg0_m518979547aba4619.feature), projectionCodec()
         )
         .apply(arg0_m30190dbf6dfe4dfe, FeaturePoolElement::new)
   );
   private final Holder<PlacedFeature> feature;
   private final CompoundTag defaultJigsawNBT;

   @Override
   public BoundingBox getBoundingBox(StructureTemplateManager arg0_ma9e5693e83682a65, BlockPos arg1_ma9e5693e83682a65, Rotation arg2_ma9e5693e83682a65) {
      Vec3i local4_1_ma9e5693e83682a65 = this.getSize(arg0_ma9e5693e83682a65, arg2_ma9e5693e83682a65);
      return new BoundingBox(
         arg1_ma9e5693e83682a65.getX(),
         arg1_ma9e5693e83682a65.getY(),
         arg1_ma9e5693e83682a65.getZ(),
         arg1_ma9e5693e83682a65.getX() + local4_1_ma9e5693e83682a65.getX(),
         arg1_ma9e5693e83682a65.getY() + local4_1_ma9e5693e83682a65.getY(),
         arg1_ma9e5693e83682a65.getZ() + local4_1_ma9e5693e83682a65.getZ()
      );
   }

   protected FeaturePoolElement(Holder<PlacedFeature> arg0_m176781104e7da616, StructureTemplatePool.Projection arg1_m176781104e7da616) {
      super(arg1_m176781104e7da616);
      this.feature = arg0_m176781104e7da616;
      this.defaultJigsawNBT = this.fillDefaultJigsawNBT();
   }

   @Override
   public boolean place(
      StructureTemplateManager arg0_m801f8956410ccfe2,
      WorldGenLevel arg1_m801f8956410ccfe2,
      StructureManager arg2_m801f8956410ccfe2,
      ChunkGenerator arg3_m801f8956410ccfe2,
      BlockPos arg4_m801f8956410ccfe2,
      BlockPos arg5_m801f8956410ccfe2,
      Rotation arg6_m801f8956410ccfe2,
      BoundingBox arg7_m801f8956410ccfe2,
      RandomSource arg8_m801f8956410ccfe2,
      LiquidSettings arg9_m801f8956410ccfe2,
      boolean arg10_m801f8956410ccfe2
   ) {
      return this.feature.value().place(arg1_m801f8956410ccfe2, arg3_m801f8956410ccfe2, arg8_m801f8956410ccfe2, arg4_m801f8956410ccfe2);
   }

   @Override
   public String toString() {
      return "Feature[" + this.feature + "]";
   }

   @Override
   public Vec3i getSize(StructureTemplateManager arg0_mf45f66929ae10d18, Rotation arg1_mf45f66929ae10d18) {
      return Vec3i.ZERO;
   }

   @Override
   public StructurePoolElementType<?> getType() {
      return StructurePoolElementType.FEATURE;
   }

   @Override
   public List<StructureTemplate.JigsawBlockInfo> getShuffledJigsawBlocks(
      StructureTemplateManager arg0_m4e224cc84fbed8c9, BlockPos arg1_m4e224cc84fbed8c9, Rotation arg2_m4e224cc84fbed8c9, RandomSource arg3_m4e224cc84fbed8c9
   ) {
      return List.of(
         StructureTemplate.JigsawBlockInfo.of(
            new StructureTemplate.StructureBlockInfo(
               arg1_m4e224cc84fbed8c9,
               Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.fromFrontAndTop(Direction.DOWN, Direction.SOUTH)),
               this.defaultJigsawNBT
            )
         )
      );
   }

   private CompoundTag fillDefaultJigsawNBT() {
      CompoundTag local1_1_m1bde3577dc262706 = new CompoundTag();
      local1_1_m1bde3577dc262706.putString("name", "minecraft:bottom");
      local1_1_m1bde3577dc262706.putString("final_state", "minecraft:air");
      local1_1_m1bde3577dc262706.putString("pool", "minecraft:empty");
      local1_1_m1bde3577dc262706.putString("target", "minecraft:empty");
      local1_1_m1bde3577dc262706.putString("joint", JigsawBlockEntity.JointType.ROLLABLE.getSerializedName());
      return local1_1_m1bde3577dc262706;
   }
}
