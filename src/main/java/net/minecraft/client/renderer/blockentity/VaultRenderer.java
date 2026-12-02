package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultClientData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class VaultRenderer implements BlockEntityRenderer<VaultBlockEntity> {
   private final ItemModelResolver itemModelResolver;
   private final RandomSource random = RandomSource.create();
   private final ItemClusterRenderState renderState = new ItemClusterRenderState();

   public VaultRenderer(BlockEntityRendererProvider.Context arg0_m691fb996cb5ea304) {
      this.itemModelResolver = arg0_m691fb996cb5ea304.getItemModelResolver();
   }

   public void render(
      VaultBlockEntity arg0_ma33c9b1d2835637c,
      float arg1_ma33c9b1d2835637c,
      PoseStack arg2_ma33c9b1d2835637c,
      MultiBufferSource arg3_ma33c9b1d2835637c,
      int arg4_ma33c9b1d2835637c,
      int arg5_ma33c9b1d2835637c
   ) {
      if (VaultBlockEntity.Client.shouldDisplayActiveEffects(arg0_ma33c9b1d2835637c.getSharedData())) {
         Level local7_1_ma33c9b1d2835637c = arg0_ma33c9b1d2835637c.getLevel();
         if (local7_1_ma33c9b1d2835637c != null) {
            ItemStack local8_2_ma33c9b1d2835637c = arg0_ma33c9b1d2835637c.getSharedData().getDisplayItem();
            if (!local8_2_ma33c9b1d2835637c.isEmpty()) {
               this.itemModelResolver
                  .updateForTopItem(this.renderState.item, local8_2_ma33c9b1d2835637c, ItemDisplayContext.GROUND, false, local7_1_ma33c9b1d2835637c, null, 0);
               this.renderState.count = ItemClusterRenderState.getRenderedAmount(local8_2_ma33c9b1d2835637c.getCount());
               this.renderState.seed = ItemClusterRenderState.getSeedForItemStack(local8_2_ma33c9b1d2835637c);
               VaultClientData local9_3_ma33c9b1d2835637c = arg0_ma33c9b1d2835637c.getClientData();
               arg2_ma33c9b1d2835637c.pushPose();
               arg2_ma33c9b1d2835637c.translate(0.5F, 0.4F, 0.5F);
               arg2_ma33c9b1d2835637c.mulPose(
                  com.mojang.math.Axis.YP
                     .rotationDegrees(Mth.rotLerp(arg1_ma33c9b1d2835637c, local9_3_ma33c9b1d2835637c.previousSpin(), local9_3_ma33c9b1d2835637c.currentSpin()))
               );
               ItemEntityRenderer.renderMultipleFromCount(arg2_ma33c9b1d2835637c, arg3_ma33c9b1d2835637c, arg4_ma33c9b1d2835637c, this.renderState, this.random);
               arg2_ma33c9b1d2835637c.popPose();
            }
         }
      }
   }
}
