package net.minecraft.world.level.levelgen.structure.pools;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class ListPoolElement extends StructurePoolElement {
   public static final MapCodec<ListPoolElement> CODEC = RecordCodecBuilder.mapCodec(
      arg0_md9e29d74615ca6a8 -> arg0_md9e29d74615ca6a8.group(
            StructurePoolElement.CODEC.listOf().fieldOf("elements").forGetter(arg0_m24e2511bfffb2e97 -> arg0_m24e2511bfffb2e97.elements), projectionCodec()
         )
         .apply(arg0_md9e29d74615ca6a8, ListPoolElement::new)
   );
   private final List<StructurePoolElement> elements;

   @Override
   public boolean place(
      StructureTemplateManager arg0_m9113261ee1d4c5b8,
      WorldGenLevel arg1_m9113261ee1d4c5b8,
      StructureManager arg2_m9113261ee1d4c5b8,
      ChunkGenerator arg3_m9113261ee1d4c5b8,
      BlockPos arg4_m9113261ee1d4c5b8,
      BlockPos arg5_m9113261ee1d4c5b8,
      Rotation arg6_m9113261ee1d4c5b8,
      BoundingBox arg7_m9113261ee1d4c5b8,
      RandomSource arg8_m9113261ee1d4c5b8,
      LiquidSettings arg9_m9113261ee1d4c5b8,
      boolean arg10_m9113261ee1d4c5b8
   ) {
      for (StructurePoolElement local13_2_m9113261ee1d4c5b8 : this.elements) {
         if (!local13_2_m9113261ee1d4c5b8.place(
            arg0_m9113261ee1d4c5b8,
            arg1_m9113261ee1d4c5b8,
            arg2_m9113261ee1d4c5b8,
            arg3_m9113261ee1d4c5b8,
            arg4_m9113261ee1d4c5b8,
            arg5_m9113261ee1d4c5b8,
            arg6_m9113261ee1d4c5b8,
            arg7_m9113261ee1d4c5b8,
            arg8_m9113261ee1d4c5b8,
            arg9_m9113261ee1d4c5b8,
            arg10_m9113261ee1d4c5b8
         )) {
            return false;
         }
      }

      return true;
   }

   @Override
   public List<StructureTemplate.JigsawBlockInfo> getShuffledJigsawBlocks(
      StructureTemplateManager arg0_m1a9c6f0fc6b96151, BlockPos arg1_m1a9c6f0fc6b96151, Rotation arg2_m1a9c6f0fc6b96151, RandomSource arg3_m1a9c6f0fc6b96151
   ) {
      return this.elements.get(0).getShuffledJigsawBlocks(arg0_m1a9c6f0fc6b96151, arg1_m1a9c6f0fc6b96151, arg2_m1a9c6f0fc6b96151, arg3_m1a9c6f0fc6b96151);
   }

   @Override
   public StructurePoolElement setProjection(StructureTemplatePool.Projection arg0_m80e9e1fada71e9f3) {
      super.setProjection(arg0_m80e9e1fada71e9f3);
      this.setProjectionOnEachElement(arg0_m80e9e1fada71e9f3);
      return this;
   }

   @Override
   public String toString() {
      return "List[" + this.elements.stream().map(Object::toString).collect(Collectors.joining(", ")) + "]";
   }

   @Override
   public StructurePoolElementType<?> getType() {
      return StructurePoolElementType.LIST;
   }

   private void setProjectionOnEachElement(StructureTemplatePool.Projection arg0_m73d7d7c313b824b9) {
      this.elements.forEach(arg1_m4ea37ef0cea3828e -> arg1_m4ea37ef0cea3828e.setProjection(arg0_m73d7d7c313b824b9));
   }

   @Override
   public Vec3i getSize(StructureTemplateManager arg0_mf6592bf2b6566cb6, Rotation arg1_mf6592bf2b6566cb6) {
      int local3_1_mf6592bf2b6566cb6 = 0;
      int local4_2_mf6592bf2b6566cb6 = 0;
      int local5_3_mf6592bf2b6566cb6 = 0;

      for (StructurePoolElement local7_5_mf6592bf2b6566cb6 : this.elements) {
         Vec3i local8_6_mf6592bf2b6566cb6 = local7_5_mf6592bf2b6566cb6.getSize(arg0_mf6592bf2b6566cb6, arg1_mf6592bf2b6566cb6);
         local3_1_mf6592bf2b6566cb6 = Math.max(local3_1_mf6592bf2b6566cb6, local8_6_mf6592bf2b6566cb6.getX());
         local4_2_mf6592bf2b6566cb6 = Math.max(local4_2_mf6592bf2b6566cb6, local8_6_mf6592bf2b6566cb6.getY());
         local5_3_mf6592bf2b6566cb6 = Math.max(local5_3_mf6592bf2b6566cb6, local8_6_mf6592bf2b6566cb6.getZ());
      }

      return new Vec3i(local3_1_mf6592bf2b6566cb6, local4_2_mf6592bf2b6566cb6, local5_3_mf6592bf2b6566cb6);
   }

   public ListPoolElement(List<StructurePoolElement> arg0_ma78a5a90624dc959, StructureTemplatePool.Projection arg1_ma78a5a90624dc959) {
      super(arg1_ma78a5a90624dc959);
      if (arg0_ma78a5a90624dc959.isEmpty()) {
         throw new IllegalArgumentException("Elements are empty");
      }

      this.elements = arg0_ma78a5a90624dc959;
      this.setProjectionOnEachElement(arg1_ma78a5a90624dc959);
   }

   @Override
   public BoundingBox getBoundingBox(StructureTemplateManager arg0_me3f1c751d7469dfd, BlockPos arg1_me3f1c751d7469dfd, Rotation arg2_me3f1c751d7469dfd) {
      Stream<BoundingBox> local4_1_me3f1c751d7469dfd = this.elements
         .stream()
         .filter(arg0_mdddd235b40e98451 -> arg0_mdddd235b40e98451 != EmptyPoolElement.INSTANCE)
         .map(arg3_m0cf8bd211108c6a7 -> arg3_m0cf8bd211108c6a7.getBoundingBox(arg0_me3f1c751d7469dfd, arg1_me3f1c751d7469dfd, arg2_me3f1c751d7469dfd));
      return BoundingBox.encapsulatingBoxes(local4_1_me3f1c751d7469dfd::iterator)
         .orElseThrow(() -> new IllegalStateException("Unable to calculate boundingbox for ListPoolElement"));
   }
}
