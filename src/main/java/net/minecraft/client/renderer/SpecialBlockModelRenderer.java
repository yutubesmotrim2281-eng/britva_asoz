package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpecialBlockModelRenderer {
   public static final SpecialBlockModelRenderer EMPTY = new SpecialBlockModelRenderer(Map.of());
   private final Map<Block, SpecialModelRenderer<?>> renderers;

   public void renderByBlock(
      Block arg0_mf00d65e744c842f8,
      ItemDisplayContext arg1_mf00d65e744c842f8,
      PoseStack arg2_mf00d65e744c842f8,
      MultiBufferSource arg3_mf00d65e744c842f8,
      int arg4_mf00d65e744c842f8,
      int arg5_mf00d65e744c842f8
   ) {
      SpecialModelRenderer<?> local7_1_mf00d65e744c842f8 = this.renderers.get(arg0_mf00d65e744c842f8);
      if (local7_1_mf00d65e744c842f8 != null) {
         local7_1_mf00d65e744c842f8.render(
            null, arg1_mf00d65e744c842f8, arg2_mf00d65e744c842f8, arg3_mf00d65e744c842f8, arg4_mf00d65e744c842f8, arg5_mf00d65e744c842f8, false
         );
      }
   }

   public SpecialBlockModelRenderer(Map<Block, SpecialModelRenderer<?>> arg0_m57ac0ae7681d237b) {
      this.renderers = arg0_m57ac0ae7681d237b;
   }

   public static SpecialBlockModelRenderer vanilla(EntityModelSet arg0_m10e57ae6d30be28e) {
      return new SpecialBlockModelRenderer(SpecialModelRenderers.createBlockRenderers(arg0_m10e57ae6d30be28e));
   }
}
