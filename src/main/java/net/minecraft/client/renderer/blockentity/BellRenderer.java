package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.BellModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BellRenderer implements BlockEntityRenderer<BellBlockEntity> {
   public static final Material BELL_RESOURCE_LOCATION = new Material(
      TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("entity/bell/bell_body")
   );
   private final BellModel model;

   public void render(
      BellBlockEntity arg0_mb4eb6e2749c63fc2,
      float arg1_mb4eb6e2749c63fc2,
      PoseStack arg2_mb4eb6e2749c63fc2,
      MultiBufferSource arg3_mb4eb6e2749c63fc2,
      int arg4_mb4eb6e2749c63fc2,
      int arg5_mb4eb6e2749c63fc2
   ) {
      VertexConsumer local7_1_mb4eb6e2749c63fc2 = BELL_RESOURCE_LOCATION.buffer(arg3_mb4eb6e2749c63fc2, RenderType::entitySolid);
      this.model.setupAnim(arg0_mb4eb6e2749c63fc2, arg1_mb4eb6e2749c63fc2);
      this.model.renderToBuffer(arg2_mb4eb6e2749c63fc2, local7_1_mb4eb6e2749c63fc2, arg4_mb4eb6e2749c63fc2, arg5_mb4eb6e2749c63fc2);
   }

   public BellRenderer(BlockEntityRendererProvider.Context arg0_m6820614493de2566) {
      this.model = new BellModel(arg0_m6820614493de2566.bakeLayer(ModelLayers.BELL));
   }
}
