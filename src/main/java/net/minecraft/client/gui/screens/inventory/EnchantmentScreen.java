package net.minecraft.client.gui.screens.inventory;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class EnchantmentScreen extends AbstractContainerScreen<EnchantmentMenu> {
   private static final ResourceLocation[] ENABLED_LEVEL_SPRITES = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("container/enchanting_table/level_1"),
      ResourceLocation.withDefaultNamespace("container/enchanting_table/level_2"),
      ResourceLocation.withDefaultNamespace("container/enchanting_table/level_3")
   };
   private static final ResourceLocation[] DISABLED_LEVEL_SPRITES = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("container/enchanting_table/level_1_disabled"),
      ResourceLocation.withDefaultNamespace("container/enchanting_table/level_2_disabled"),
      ResourceLocation.withDefaultNamespace("container/enchanting_table/level_3_disabled")
   };
   private static final ResourceLocation ENCHANTMENT_SLOT_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace(
      "container/enchanting_table/enchantment_slot_disabled"
   );
   private static final ResourceLocation ENCHANTMENT_SLOT_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace(
      "container/enchanting_table/enchantment_slot_highlighted"
   );
   private static final ResourceLocation ENCHANTMENT_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/enchanting_table/enchantment_slot");
   private static final ResourceLocation ENCHANTING_TABLE_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/enchanting_table.png");
   private static final ResourceLocation ENCHANTING_BOOK_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enchanting_table_book.png");
   private final RandomSource random = RandomSource.create();
   private BookModel bookModel;
   public float flip;
   public float oFlip;
   public float flipT;
   public float flipA;
   public float open;
   public float oOpen;
   private ItemStack last = ItemStack.EMPTY;

   private void renderBook(GuiGraphics arg0_m56503f6bc735826d, int arg1_m56503f6bc735826d, int arg2_m56503f6bc735826d, float arg3_m56503f6bc735826d) {
      float local5_1_m56503f6bc735826d = Mth.lerp(arg3_m56503f6bc735826d, this.oOpen, this.open);
      float local6_2_m56503f6bc735826d = Mth.lerp(arg3_m56503f6bc735826d, this.oFlip, this.flip);
      arg0_m56503f6bc735826d.flush();
      com.mojang.blaze3d.platform.Lighting.setupForEntityInInventory();
      arg0_m56503f6bc735826d.pose().pushPose();
      arg0_m56503f6bc735826d.pose().translate(arg1_m56503f6bc735826d + 33.0F, arg2_m56503f6bc735826d + 31.0F, 100.0F);
      float local7_3_m56503f6bc735826d = 40.0F;
      arg0_m56503f6bc735826d.pose().scale(-40.0F, 40.0F, 40.0F);
      arg0_m56503f6bc735826d.pose().mulPose(com.mojang.math.Axis.XP.rotationDegrees(25.0F));
      arg0_m56503f6bc735826d.pose()
         .translate((1.0F - local5_1_m56503f6bc735826d) * 0.2F, (1.0F - local5_1_m56503f6bc735826d) * 0.1F, (1.0F - local5_1_m56503f6bc735826d) * 0.25F);
      float local8_4_m56503f6bc735826d = -(1.0F - local5_1_m56503f6bc735826d) * 90.0F - 90.0F;
      arg0_m56503f6bc735826d.pose().mulPose(com.mojang.math.Axis.YP.rotationDegrees(local8_4_m56503f6bc735826d));
      arg0_m56503f6bc735826d.pose().mulPose(com.mojang.math.Axis.XP.rotationDegrees(180.0F));
      float local9_5_m56503f6bc735826d = Mth.clamp(Mth.frac(local6_2_m56503f6bc735826d + 0.25F) * 1.6F - 0.3F, 0.0F, 1.0F);
      float local10_6_m56503f6bc735826d = Mth.clamp(Mth.frac(local6_2_m56503f6bc735826d + 0.75F) * 1.6F - 0.3F, 0.0F, 1.0F);
      this.bookModel.setupAnim(0.0F, local9_5_m56503f6bc735826d, local10_6_m56503f6bc735826d, local5_1_m56503f6bc735826d);
      arg0_m56503f6bc735826d.drawSpecial(arg1_m201d0fb9231c09fd -> {
         VertexConsumer local3_1_m201d0fb9231c09fd = arg1_m201d0fb9231c09fd.getBuffer(this.bookModel.renderType(ENCHANTING_BOOK_LOCATION));
         this.bookModel.renderToBuffer(arg0_m56503f6bc735826d.pose(), local3_1_m201d0fb9231c09fd, 15728880, OverlayTexture.NO_OVERLAY);
      });
      arg0_m56503f6bc735826d.flush();
      arg0_m56503f6bc735826d.pose().popPose();
      com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
   }

   @Override
   protected void renderBg(GuiGraphics arg0_mdf8a419bf81b752a, float arg1_mdf8a419bf81b752a, int arg2_mdf8a419bf81b752a, int arg3_mdf8a419bf81b752a) {
      int local5_1_mdf8a419bf81b752a = (this.width - this.imageWidth) / 2;
      int local6_2_mdf8a419bf81b752a = (this.height - this.imageHeight) / 2;
      arg0_mdf8a419bf81b752a.blit(
         RenderType::guiTextured,
         ENCHANTING_TABLE_LOCATION,
         local5_1_mdf8a419bf81b752a,
         local6_2_mdf8a419bf81b752a,
         0.0F,
         0.0F,
         this.imageWidth,
         this.imageHeight,
         256,
         256
      );
      this.renderBook(arg0_mdf8a419bf81b752a, local5_1_mdf8a419bf81b752a, local6_2_mdf8a419bf81b752a, arg1_mdf8a419bf81b752a);
      EnchantmentNames.getInstance().initSeed(this.menu.getEnchantmentSeed());
      int local7_3_mdf8a419bf81b752a = this.menu.getGoldCount();

      for (int local8_4_mdf8a419bf81b752a = 0; local8_4_mdf8a419bf81b752a < 3; local8_4_mdf8a419bf81b752a++) {
         int local9_5_mdf8a419bf81b752a = local5_1_mdf8a419bf81b752a + 60;
         int local10_6_mdf8a419bf81b752a = local9_5_mdf8a419bf81b752a + 20;
         int local11_7_mdf8a419bf81b752a = this.menu.costs[local8_4_mdf8a419bf81b752a];
         if (local11_7_mdf8a419bf81b752a == 0) {
            arg0_mdf8a419bf81b752a.blitSprite(
               RenderType::guiTextured,
               ENCHANTMENT_SLOT_DISABLED_SPRITE,
               local9_5_mdf8a419bf81b752a,
               local6_2_mdf8a419bf81b752a + 14 + 19 * local8_4_mdf8a419bf81b752a,
               108,
               19
            );
         } else {
            String local12_9_mdf8a419bf81b752a = local11_7_mdf8a419bf81b752a + "";
            int local13_10_mdf8a419bf81b752a = 86 - this.font.width(local12_9_mdf8a419bf81b752a);
            FormattedText local14_11_mdf8a419bf81b752a = EnchantmentNames.getInstance().getRandomName(this.font, local13_10_mdf8a419bf81b752a);
            int local15_12_mdf8a419bf81b752a = 6839882;
            if ((local7_3_mdf8a419bf81b752a < local8_4_mdf8a419bf81b752a + 1 || this.minecraft.player.experienceLevel < local11_7_mdf8a419bf81b752a)
               && !this.minecraft.player.getAbilities().instabuild) {
               arg0_mdf8a419bf81b752a.blitSprite(
                  RenderType::guiTextured,
                  ENCHANTMENT_SLOT_DISABLED_SPRITE,
                  local9_5_mdf8a419bf81b752a,
                  local6_2_mdf8a419bf81b752a + 14 + 19 * local8_4_mdf8a419bf81b752a,
                  108,
                  19
               );
               arg0_mdf8a419bf81b752a.blitSprite(
                  RenderType::guiTextured,
                  DISABLED_LEVEL_SPRITES[local8_4_mdf8a419bf81b752a],
                  local9_5_mdf8a419bf81b752a + 1,
                  local6_2_mdf8a419bf81b752a + 15 + 19 * local8_4_mdf8a419bf81b752a,
                  16,
                  16
               );
               arg0_mdf8a419bf81b752a.drawWordWrap(
                  this.font,
                  local14_11_mdf8a419bf81b752a,
                  local10_6_mdf8a419bf81b752a,
                  local6_2_mdf8a419bf81b752a + 16 + 19 * local8_4_mdf8a419bf81b752a,
                  local13_10_mdf8a419bf81b752a,
                  (local15_12_mdf8a419bf81b752a & 16711422) >> 1,
                  false
               );
               local15_12_mdf8a419bf81b752a = 4226832;
            } else {
               int local16_15_mdf8a419bf81b752a = arg2_mdf8a419bf81b752a - (local5_1_mdf8a419bf81b752a + 60);
               int local17_16_mdf8a419bf81b752a = arg3_mdf8a419bf81b752a - (local6_2_mdf8a419bf81b752a + 14 + 19 * local8_4_mdf8a419bf81b752a);
               if (local16_15_mdf8a419bf81b752a >= 0
                  && local17_16_mdf8a419bf81b752a >= 0
                  && local16_15_mdf8a419bf81b752a < 108
                  && local17_16_mdf8a419bf81b752a < 19) {
                  arg0_mdf8a419bf81b752a.blitSprite(
                     RenderType::guiTextured,
                     ENCHANTMENT_SLOT_HIGHLIGHTED_SPRITE,
                     local9_5_mdf8a419bf81b752a,
                     local6_2_mdf8a419bf81b752a + 14 + 19 * local8_4_mdf8a419bf81b752a,
                     108,
                     19
                  );
                  local15_12_mdf8a419bf81b752a = 16777088;
               } else {
                  arg0_mdf8a419bf81b752a.blitSprite(
                     RenderType::guiTextured,
                     ENCHANTMENT_SLOT_SPRITE,
                     local9_5_mdf8a419bf81b752a,
                     local6_2_mdf8a419bf81b752a + 14 + 19 * local8_4_mdf8a419bf81b752a,
                     108,
                     19
                  );
               }

               arg0_mdf8a419bf81b752a.blitSprite(
                  RenderType::guiTextured,
                  ENABLED_LEVEL_SPRITES[local8_4_mdf8a419bf81b752a],
                  local9_5_mdf8a419bf81b752a + 1,
                  local6_2_mdf8a419bf81b752a + 15 + 19 * local8_4_mdf8a419bf81b752a,
                  16,
                  16
               );
               arg0_mdf8a419bf81b752a.drawWordWrap(
                  this.font,
                  local14_11_mdf8a419bf81b752a,
                  local10_6_mdf8a419bf81b752a,
                  local6_2_mdf8a419bf81b752a + 16 + 19 * local8_4_mdf8a419bf81b752a,
                  local13_10_mdf8a419bf81b752a,
                  local15_12_mdf8a419bf81b752a,
                  false
               );
               local15_12_mdf8a419bf81b752a = 8453920;
            }

            arg0_mdf8a419bf81b752a.drawString(
               this.font,
               local12_9_mdf8a419bf81b752a,
               local10_6_mdf8a419bf81b752a + 86 - this.font.width(local12_9_mdf8a419bf81b752a),
               local6_2_mdf8a419bf81b752a + 16 + 19 * local8_4_mdf8a419bf81b752a + 7,
               local15_12_mdf8a419bf81b752a
            );
         }
      }
   }

   public EnchantmentScreen(EnchantmentMenu arg0_mff7677060aacc694, Inventory arg1_mff7677060aacc694, Component arg2_mff7677060aacc694) {
      super(arg0_mff7677060aacc694, arg1_mff7677060aacc694, arg2_mff7677060aacc694);
   }

   @Override
   public void render(GuiGraphics arg0_mf98e25d812886b87, int arg1_mf98e25d812886b87, int arg2_mf98e25d812886b87, float arg3_mf98e25d812886b87) {
      float local5_1_mf98e25d812886b87 = this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
      super.render(arg0_mf98e25d812886b87, arg1_mf98e25d812886b87, arg2_mf98e25d812886b87, local5_1_mf98e25d812886b87);
      this.renderTooltip(arg0_mf98e25d812886b87, arg1_mf98e25d812886b87, arg2_mf98e25d812886b87);
      boolean local6_2_mf98e25d812886b87 = this.minecraft.player.getAbilities().instabuild;
      int local7_3_mf98e25d812886b87 = this.menu.getGoldCount();

      for (int local8_4_mf98e25d812886b87 = 0; local8_4_mf98e25d812886b87 < 3; local8_4_mf98e25d812886b87++) {
         int local9_5_mf98e25d812886b87 = this.menu.costs[local8_4_mf98e25d812886b87];
         Optional<Holder.Reference<Enchantment>> local10_6_mf98e25d812886b87 = this.minecraft
            .level
            .registryAccess()
            .lookupOrThrow(Registries.ENCHANTMENT)
            .get(this.menu.enchantClue[local8_4_mf98e25d812886b87]);
         if (!local10_6_mf98e25d812886b87.isEmpty()) {
            int local11_7_mf98e25d812886b87 = this.menu.levelClue[local8_4_mf98e25d812886b87];
            int local12_8_mf98e25d812886b87 = local8_4_mf98e25d812886b87 + 1;
            if (this.isHovering(60, 14 + 19 * local8_4_mf98e25d812886b87, 108, 17, arg1_mf98e25d812886b87, arg2_mf98e25d812886b87)
               && local9_5_mf98e25d812886b87 > 0
               && local11_7_mf98e25d812886b87 >= 0
               && local10_6_mf98e25d812886b87 != null) {
               List<Component> local13_9_mf98e25d812886b87 = Lists.newArrayList();
               local13_9_mf98e25d812886b87.add(
                  Component.translatable("container.enchant.clue", Enchantment.getFullname(local10_6_mf98e25d812886b87.get(), local11_7_mf98e25d812886b87))
                     .withStyle(ChatFormatting.WHITE)
               );
               if (!local6_2_mf98e25d812886b87) {
                  local13_9_mf98e25d812886b87.add(CommonComponents.EMPTY);
                  if (this.minecraft.player.experienceLevel < local9_5_mf98e25d812886b87) {
                     local13_9_mf98e25d812886b87.add(
                        Component.translatable("container.enchant.level.requirement", this.menu.costs[local8_4_mf98e25d812886b87])
                           .withStyle(ChatFormatting.RED)
                     );
                  } else {
                     MutableComponent local14_11_mf98e25d812886b87;
                     if (local12_8_mf98e25d812886b87 == 1) {
                        local14_11_mf98e25d812886b87 = Component.translatable("container.enchant.lapis.one");
                     } else {
                        local14_11_mf98e25d812886b87 = Component.translatable("container.enchant.lapis.many", local12_8_mf98e25d812886b87);
                     }

                     local13_9_mf98e25d812886b87.add(
                        local14_11_mf98e25d812886b87.withStyle(
                           local7_3_mf98e25d812886b87 >= local12_8_mf98e25d812886b87 ? ChatFormatting.GRAY : ChatFormatting.RED
                        )
                     );
                     MutableComponent local15_16_mf98e25d812886b87;
                     if (local12_8_mf98e25d812886b87 == 1) {
                        local15_16_mf98e25d812886b87 = Component.translatable("container.enchant.level.one");
                     } else {
                        local15_16_mf98e25d812886b87 = Component.translatable("container.enchant.level.many", local12_8_mf98e25d812886b87);
                     }

                     local13_9_mf98e25d812886b87.add(local15_16_mf98e25d812886b87.withStyle(ChatFormatting.GRAY));
                  }
               }

               arg0_mf98e25d812886b87.renderComponentTooltip(this.font, local13_9_mf98e25d812886b87, arg1_mf98e25d812886b87, arg2_mf98e25d812886b87);
               break;
            }
         }
      }
   }

   @Override
   protected void init() {
      super.init();
      this.bookModel = new BookModel(this.minecraft.getEntityModels().bakeLayer(ModelLayers.BOOK));
   }

   @Override
   public boolean mouseClicked(double arg0_me70ef2424e8cb0d8, double arg1_me70ef2424e8cb0d8, int arg2_me70ef2424e8cb0d8) {
      int local6_1_me70ef2424e8cb0d8 = (this.width - this.imageWidth) / 2;
      int local7_2_me70ef2424e8cb0d8 = (this.height - this.imageHeight) / 2;

      for (int local8_3_me70ef2424e8cb0d8 = 0; local8_3_me70ef2424e8cb0d8 < 3; local8_3_me70ef2424e8cb0d8++) {
         double local9_4_me70ef2424e8cb0d8 = arg0_me70ef2424e8cb0d8 - (local6_1_me70ef2424e8cb0d8 + 60);
         double local11_5_me70ef2424e8cb0d8 = arg1_me70ef2424e8cb0d8 - (local7_2_me70ef2424e8cb0d8 + 14 + 19 * local8_3_me70ef2424e8cb0d8);
         if (local9_4_me70ef2424e8cb0d8 >= 0.0
            && local11_5_me70ef2424e8cb0d8 >= 0.0
            && local9_4_me70ef2424e8cb0d8 < 108.0
            && local11_5_me70ef2424e8cb0d8 < 19.0
            && this.menu.clickMenuButton(this.minecraft.player, local8_3_me70ef2424e8cb0d8)) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, local8_3_me70ef2424e8cb0d8);
            return true;
         }
      }

      return super.mouseClicked(arg0_me70ef2424e8cb0d8, arg1_me70ef2424e8cb0d8, arg2_me70ef2424e8cb0d8);
   }

   public void tickBook() {
      ItemStack local1_1_m2b20125ff86e799b = this.menu.getSlot(0).getItem();
      if (!ItemStack.matches(local1_1_m2b20125ff86e799b, this.last)) {
         this.last = local1_1_m2b20125ff86e799b;

         do {
            this.flipT = this.flipT + (this.random.nextInt(4) - this.random.nextInt(4));
         } while (this.flip <= this.flipT + 1.0F && this.flip >= this.flipT - 1.0F);
      }

      this.oFlip = this.flip;
      this.oOpen = this.open;
      boolean local2_4_m2b20125ff86e799b = false;

      for (int local3_5_m2b20125ff86e799b = 0; local3_5_m2b20125ff86e799b < 3; local3_5_m2b20125ff86e799b++) {
         if (this.menu.costs[local3_5_m2b20125ff86e799b] != 0) {
            local2_4_m2b20125ff86e799b = true;
         }
      }

      if (local2_4_m2b20125ff86e799b) {
         this.open += 0.2F;
      } else {
         this.open -= 0.2F;
      }

      this.open = Mth.clamp(this.open, 0.0F, 1.0F);
      float local3_10_m2b20125ff86e799b = (this.flipT - this.flip) * 0.4F;
      float local4_11_m2b20125ff86e799b = 0.2F;
      local3_10_m2b20125ff86e799b = Mth.clamp(local3_10_m2b20125ff86e799b, -0.2F, 0.2F);
      this.flipA = this.flipA + (local3_10_m2b20125ff86e799b - this.flipA) * 0.9F;
      this.flip = this.flip + this.flipA;
   }

   @Override
   public void containerTick() {
      super.containerTick();
      this.tickBook();
   }
}
