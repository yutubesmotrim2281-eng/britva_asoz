package net.minecraft.client.renderer.entity.layers;

import britva.client.module.impl.render.ChinaHat;
import britva.client.module.impl.render.SeeInvisible;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import sg.MenuWorldManager;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class CustomHeadLayer<S extends LivingEntityRenderState, M extends EntityModel<S> & HeadedModel> extends RenderLayer<S, M> {
   private static final float ITEM_SCALE = 0.625F;
   private static final float SKULL_SCALE = 1.1875F;
   private final CustomHeadLayer.Transforms transforms;
   private final Function<SkullBlock.Type, SkullModelBase> skullModels;
   private final Minecraft mc = Minecraft.getInstance();

   public CustomHeadLayer(
      RenderLayerParent<S, M> arg0_m5bb325cde1eed5e8, EntityModelSet arg1_m5bb325cde1eed5e8, CustomHeadLayer.Transforms arg2_m5bb325cde1eed5e8
   ) {
      super(arg0_m5bb325cde1eed5e8);
      this.transforms = arg2_m5bb325cde1eed5e8;
      this.skullModels = Util.memoize(arg1_me7847ccfeebe52d6 -> SkullBlockRenderer.createModel(arg1_m5bb325cde1eed5e8, arg1_me7847ccfeebe52d6));
   }

   public CustomHeadLayer(RenderLayerParent<S, M> arg0_m1b5ebc449c43f053, EntityModelSet arg1_m1b5ebc449c43f053) {
      this(arg0_m1b5ebc449c43f053, arg1_m1b5ebc449c43f053, CustomHeadLayer.Transforms.DEFAULT);
   }

   public static void translateToHead(PoseStack arg0_m2f43c73c71e7196b, CustomHeadLayer.Transforms arg1_m2f43c73c71e7196b) {
      arg0_m2f43c73c71e7196b.translate(0.0F, -0.25F + arg1_m2f43c73c71e7196b.yOffset(), 0.0F);
      arg0_m2f43c73c71e7196b.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F));
      arg0_m2f43c73c71e7196b.scale(0.625F, -0.625F, -0.625F);
   }

   public void render(
      PoseStack arg0_mb923e5a4f590a093,
      MultiBufferSource arg1_mb923e5a4f590a093,
      int arg2_mb923e5a4f590a093,
      S arg3_mb923e5a4f590a093,
      float arg4_mb923e5a4f590a093,
      float arg5_mb923e5a4f590a093
   ) {
      if (!arg3_mb923e5a4f590a093.headItem.isEmpty() || arg3_mb923e5a4f590a093.wornHeadType != null) {
         arg0_mb923e5a4f590a093.pushPose();
         arg0_mb923e5a4f590a093.scale(this.transforms.horizontalScale(), 1.0F, this.transforms.horizontalScale());
         M local7_2_mb923e5a4f590a093 = this.getParentModel();
         local7_2_mb923e5a4f590a093.root().translateAndRotate(arg0_mb923e5a4f590a093);
         local7_2_mb923e5a4f590a093.getHead().translateAndRotate(arg0_mb923e5a4f590a093);
         if (arg3_mb923e5a4f590a093.wornHeadType != null) {
            arg0_mb923e5a4f590a093.translate(0.0F, this.transforms.skullYOffset(), 0.0F);
            arg0_mb923e5a4f590a093.scale(1.1875F, -1.1875F, -1.1875F);
            arg0_mb923e5a4f590a093.translate(-0.5, 0.0, -0.5);
            SkullBlock.Type local8_3_mb923e5a4f590a093 = arg3_mb923e5a4f590a093.wornHeadType;
            SkullModelBase local9_4_mb923e5a4f590a093 = this.skullModels.apply(local8_3_mb923e5a4f590a093);
            RenderType local10_5_mb923e5a4f590a093 = SkullBlockRenderer.getRenderType(local8_3_mb923e5a4f590a093, arg3_mb923e5a4f590a093.wornHeadProfile);
            SkullBlockRenderer.renderSkull(
               null,
               180.0F,
               arg3_mb923e5a4f590a093.wornHeadAnimationPos,
               arg0_mb923e5a4f590a093,
               arg1_mb923e5a4f590a093,
               arg2_mb923e5a4f590a093,
               local9_4_mb923e5a4f590a093,
               local10_5_mb923e5a4f590a093
            );
         } else {
            translateToHead(arg0_mb923e5a4f590a093, this.transforms);
            arg3_mb923e5a4f590a093.headItem.render(arg0_mb923e5a4f590a093, arg1_mb923e5a4f590a093, arg2_mb923e5a4f590a093, OverlayTexture.NO_OVERLAY);
         }

         arg0_mb923e5a4f590a093.popPose();
      }

      this.computeChinaHat(arg0_mb923e5a4f590a093, arg3_mb923e5a4f590a093);
   }

   private void computeChinaHat(PoseStack arg0_m0a542cba896b016e, S arg1_m0a542cba896b016e) {
      if (ChinaHat.INSTANCE.get().isActiveForPrimarySession()) {
         boolean local3_5_m0a542cba896b016e = sg.MenuWorldManager.isRenderingMenuWorld()
            && arg1_m0a542cba896b016e instanceof PlayerRenderState local4_2_m0a542cba896b016e
            && sg.MenuWorldManager.isPreviewUsername(local4_2_m0a542cba896b016e.name);
         float local4_6_m0a542cba896b016e = 1.0F;
         if (local3_5_m0a542cba896b016e) {
            local4_6_m0a542cba896b016e = sg.MenuWorldManager.previewAlpha();
            if (local4_6_m0a542cba896b016e <= 0.004F) {
               return;
            }
         } else {
            if (this.mc.player == null) {
               return;
            }

            if (this.mc.screen instanceof InventoryScreen) {
               return;
            }

            if (!(arg1_m0a542cba896b016e instanceof PlayerRenderState local5_10_m0a542cba896b016e)) {
               return;
            }

            if (local5_10_m0a542cba896b016e.name == null || !local5_10_m0a542cba896b016e.name.equals(this.mc.player.getGameProfile().getName())) {
               return;
            }
         }

         float local5_14_m0a542cba896b016e = local4_6_m0a542cba896b016e;
         float local6_15_m0a542cba896b016e = arg1_m0a542cba896b016e.boundingBoxWidth;
         if (local3_5_m0a542cba896b016e || !this.mc.player.hasEffect(MobEffects.INVISIBILITY) || SeeInvisible.INSTANCE.get().isActiveForPrimarySession()) {
            ItemStack local7_20_m0a542cba896b016e = local3_5_m0a542cba896b016e ? ItemStack.EMPTY : this.mc.player.getItemBySlot(EquipmentSlot.HEAD);
            if (local7_20_m0a542cba896b016e.getItem() != Items.DRAGON_HEAD) {
               boolean local8_24_m0a542cba896b016e = !local7_20_m0a542cba896b016e.isEmpty();
               float local9_25_m0a542cba896b016e = -0.41F;
               float local10_27_m0a542cba896b016e;
               if (local7_20_m0a542cba896b016e.getItem() == Items.PLAYER_HEAD
                  || local7_20_m0a542cba896b016e.getItem() == Items.CREEPER_HEAD
                  || local7_20_m0a542cba896b016e.getItem() == Items.ZOMBIE_HEAD) {
                  local10_27_m0a542cba896b016e = -0.095F;
               } else if (local7_20_m0a542cba896b016e.getItem() == Items.PIGLIN_HEAD) {
                  local10_27_m0a542cba896b016e = -0.12F;
               } else {
                  local10_27_m0a542cba896b016e = local8_24_m0a542cba896b016e ? -0.074F : -0.02F;
               }

               float local11_34_m0a542cba896b016e = local9_25_m0a542cba896b016e + local10_27_m0a542cba896b016e;
               arg0_m0a542cba896b016e.pushPose();

               try {
                  arg0_m0a542cba896b016e.scale(this.transforms.horizontalScale(), 1.0F, this.transforms.horizontalScale());
                  M local12_36_m0a542cba896b016e = this.getParentModel();
                  local12_36_m0a542cba896b016e.root().translateAndRotate(arg0_m0a542cba896b016e);
                  local12_36_m0a542cba896b016e.getHead().translateAndRotate(arg0_m0a542cba896b016e);
                  arg0_m0a542cba896b016e.translate(0.0F, local11_34_m0a542cba896b016e, 0.0F);
                  arg0_m0a542cba896b016e.mulPose(com.mojang.math.Axis.ZN.rotationDegrees(180.0F));
                  arg0_m0a542cba896b016e.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F));
                  Matrix4f local13_37_m0a542cba896b016e = new Matrix4f(arg0_m0a542cba896b016e.last().pose());
                  if (local3_5_m0a542cba896b016e) {
                     ChinaHat.setMenuHat(local13_37_m0a542cba896b016e, local6_15_m0a542cba896b016e);
                  } else {
                     ChinaHat.queueHat(local13_37_m0a542cba896b016e, local6_15_m0a542cba896b016e, local5_14_m0a542cba896b016e);
                  }
               } finally {
                  arg0_m0a542cba896b016e.popPose();
               }
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record Transforms(float yOffset, float skullYOffset, float horizontalScale) {
      public static final CustomHeadLayer.Transforms DEFAULT = new CustomHeadLayer.Transforms(0.0F, 0.0F, 1.0F);
   }
}
