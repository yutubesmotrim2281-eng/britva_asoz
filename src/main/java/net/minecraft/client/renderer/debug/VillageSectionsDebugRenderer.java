package net.minecraft.client.renderer.debug;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VillageSectionsDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final int MAX_RENDER_DIST_FOR_VILLAGE_SECTIONS = 60;
   private final Set<SectionPos> villageSections = Sets.newHashSet();

   public void setVillageSection(SectionPos arg0_m8942d8e4fb9ceb6c) {
      this.villageSections.add(arg0_m8942d8e4fb9ceb6c);
   }

   VillageSectionsDebugRenderer() {
   }

   private static void highlightVillageSection(PoseStack arg0_m679ecb9f7625a22c, MultiBufferSource arg1_m679ecb9f7625a22c, SectionPos arg2_m679ecb9f7625a22c) {
      DebugRenderer.renderFilledUnitCube(arg0_m679ecb9f7625a22c, arg1_m679ecb9f7625a22c, arg2_m679ecb9f7625a22c.center(), 0.2F, 1.0F, 0.2F, 0.15F);
   }

   @Override
   public void clear() {
      this.villageSections.clear();
   }

   @Override
   public void render(
      PoseStack arg0_m93fb8d59ba99e9b6,
      MultiBufferSource arg1_m93fb8d59ba99e9b6,
      double arg2_m93fb8d59ba99e9b6,
      double arg3_m93fb8d59ba99e9b6,
      double arg4_m93fb8d59ba99e9b6
   ) {
      BlockPos local9_1_m93fb8d59ba99e9b6 = BlockPos.containing(arg2_m93fb8d59ba99e9b6, arg3_m93fb8d59ba99e9b6, arg4_m93fb8d59ba99e9b6);
      this.villageSections.forEach(arg3_m84e80e30ae75aff4 -> {
         if (local9_1_m93fb8d59ba99e9b6.closerThan(arg3_m84e80e30ae75aff4.center(), 60.0)) {
            highlightVillageSection(arg0_m93fb8d59ba99e9b6, arg1_m93fb8d59ba99e9b6, arg3_m84e80e30ae75aff4);
         }
      });
   }

   public void setNotVillageSection(SectionPos arg0_m2b36be86fbf4be25) {
      this.villageSections.remove(arg0_m2b36be86fbf4be25);
   }
}
