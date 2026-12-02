package net.minecraft.client.gui.screens.inventory;

import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class SmithingScreen extends ItemCombinerScreen<SmithingMenu> {
   private static final ResourceLocation ERROR_SPRITE = ResourceLocation.withDefaultNamespace("container/smithing/error");
   private static final ResourceLocation EMPTY_SLOT_SMITHING_TEMPLATE_ARMOR_TRIM = ResourceLocation.withDefaultNamespace(
      "container/slot/smithing_template_armor_trim"
   );
   private static final ResourceLocation EMPTY_SLOT_SMITHING_TEMPLATE_NETHERITE_UPGRADE = ResourceLocation.withDefaultNamespace(
      "container/slot/smithing_template_netherite_upgrade"
   );
   private static final Component MISSING_TEMPLATE_TOOLTIP = Component.translatable("container.upgrade.missing_template_tooltip");
   private static final Component ERROR_TOOLTIP = Component.translatable("container.upgrade.error_tooltip");
   private static final List<ResourceLocation> EMPTY_SLOT_SMITHING_TEMPLATES = List.of(
      EMPTY_SLOT_SMITHING_TEMPLATE_ARMOR_TRIM, EMPTY_SLOT_SMITHING_TEMPLATE_NETHERITE_UPGRADE
   );
   private static final int TITLE_LABEL_X = 44;
   private static final int TITLE_LABEL_Y = 15;
   private static final int ERROR_ICON_WIDTH = 28;
   private static final int ERROR_ICON_HEIGHT = 21;
   private static final int ERROR_ICON_X = 65;
   private static final int ERROR_ICON_Y = 46;
   private static final int TOOLTIP_WIDTH = 115;
   private static final int ARMOR_STAND_Y_ROT = 210;
   private static final int ARMOR_STAND_X_ROT = 25;
   private static final Vector3f ARMOR_STAND_TRANSLATION = new Vector3f();
   private static final Quaternionf ARMOR_STAND_ANGLE = new Quaternionf().rotationXYZ(0.43633232F, 0.0F, (float) Math.PI);
   private static final int ARMOR_STAND_SCALE = 25;
   private static final int ARMOR_STAND_OFFSET_Y = 75;
   private static final int ARMOR_STAND_OFFSET_X = 141;
   private final CyclingSlotBackground templateIcon = new CyclingSlotBackground(0);
   private final CyclingSlotBackground baseIcon = new CyclingSlotBackground(1);
   private final CyclingSlotBackground additionalIcon = new CyclingSlotBackground(2);
   @Nullable
   private ArmorStand armorStandPreview;

   @Override
   public void slotChanged(AbstractContainerMenu arg0_m6f22b7134d204706, int arg1_m6f22b7134d204706, ItemStack arg2_m6f22b7134d204706) {
      if (arg1_m6f22b7134d204706 == 3) {
         this.updateArmorStandPreview(arg2_m6f22b7134d204706);
      }
   }

   @Override
   protected void renderBg(GuiGraphics arg0_m52191fe0779f9741, float arg1_m52191fe0779f9741, int arg2_m52191fe0779f9741, int arg3_m52191fe0779f9741) {
      super.renderBg(arg0_m52191fe0779f9741, arg1_m52191fe0779f9741, arg2_m52191fe0779f9741, arg3_m52191fe0779f9741);
      this.templateIcon.render(this.menu, arg0_m52191fe0779f9741, arg1_m52191fe0779f9741, this.leftPos, this.topPos);
      this.baseIcon.render(this.menu, arg0_m52191fe0779f9741, arg1_m52191fe0779f9741, this.leftPos, this.topPos);
      this.additionalIcon.render(this.menu, arg0_m52191fe0779f9741, arg1_m52191fe0779f9741, this.leftPos, this.topPos);
      InventoryScreen.renderEntityInInventory(
         arg0_m52191fe0779f9741, this.leftPos + 141, this.topPos + 75, 25.0F, ARMOR_STAND_TRANSLATION, ARMOR_STAND_ANGLE, null, this.armorStandPreview
      );
   }

   private boolean hasRecipeError() {
      return this.menu.hasRecipeError();
   }

   private Optional<SmithingTemplateItem> getTemplateItem() {
      ItemStack local1_1_md077b2cb1abaffc3 = this.menu.getSlot(0).getItem();
      return !local1_1_md077b2cb1abaffc3.isEmpty() && local1_1_md077b2cb1abaffc3.getItem() instanceof SmithingTemplateItem local2_2_md077b2cb1abaffc3
         ? Optional.of(local2_2_md077b2cb1abaffc3)
         : Optional.empty();
   }

   @Override
   public void render(GuiGraphics arg0_me6e6bd4438f7eee2, int arg1_me6e6bd4438f7eee2, int arg2_me6e6bd4438f7eee2, float arg3_me6e6bd4438f7eee2) {
      super.render(arg0_me6e6bd4438f7eee2, arg1_me6e6bd4438f7eee2, arg2_me6e6bd4438f7eee2, arg3_me6e6bd4438f7eee2);
      this.renderOnboardingTooltips(arg0_me6e6bd4438f7eee2, arg1_me6e6bd4438f7eee2, arg2_me6e6bd4438f7eee2);
   }

   @Override
   protected void renderErrorIcon(GuiGraphics arg0_m5e3ca28a04b6b84e, int arg1_m5e3ca28a04b6b84e, int arg2_m5e3ca28a04b6b84e) {
      if (this.hasRecipeError()) {
         arg0_m5e3ca28a04b6b84e.blitSprite(RenderType::guiTextured, ERROR_SPRITE, arg1_m5e3ca28a04b6b84e + 65, arg2_m5e3ca28a04b6b84e + 46, 28, 21);
      }
   }

   @Override
   public void containerTick() {
      super.containerTick();
      Optional<SmithingTemplateItem> local1_1_mc3cc2d3368795a41 = this.getTemplateItem();
      this.templateIcon.tick(EMPTY_SLOT_SMITHING_TEMPLATES);
      this.baseIcon.tick(local1_1_mc3cc2d3368795a41.map(SmithingTemplateItem::getBaseSlotEmptyIcons).orElse(List.of()));
      this.additionalIcon.tick(local1_1_mc3cc2d3368795a41.map(SmithingTemplateItem::getAdditionalSlotEmptyIcons).orElse(List.of()));
   }

   @Override
   protected void subInit() {
      this.armorStandPreview = new ArmorStand(this.minecraft.level, 0.0, 0.0, 0.0);
      this.armorStandPreview.setNoBasePlate(true);
      this.armorStandPreview.setShowArms(true);
      this.armorStandPreview.yBodyRot = 210.0F;
      this.armorStandPreview.setXRot(25.0F);
      this.armorStandPreview.yHeadRot = this.armorStandPreview.getYRot();
      this.armorStandPreview.yHeadRotO = this.armorStandPreview.getYRot();
      this.updateArmorStandPreview(this.menu.getSlot(3).getItem());
   }

   private void updateArmorStandPreview(ItemStack arg0_mb8b23031b3705f0a) {
      if (this.armorStandPreview != null) {
         for (EquipmentSlot local3_2_mb8b23031b3705f0a : EquipmentSlot.VALUES) {
            this.armorStandPreview.setItemSlot(local3_2_mb8b23031b3705f0a, ItemStack.EMPTY);
         }

         if (!arg0_mb8b23031b3705f0a.isEmpty()) {
            Equippable local2_5_mb8b23031b3705f0a = arg0_mb8b23031b3705f0a.get(DataComponents.EQUIPPABLE);
            EquipmentSlot local3_8_mb8b23031b3705f0a = local2_5_mb8b23031b3705f0a != null ? local2_5_mb8b23031b3705f0a.slot() : EquipmentSlot.OFFHAND;
            this.armorStandPreview.setItemSlot(local3_8_mb8b23031b3705f0a, arg0_mb8b23031b3705f0a.copy());
         }
      }
   }

   public SmithingScreen(SmithingMenu arg0_m92837352916c17ad, Inventory arg1_m92837352916c17ad, Component arg2_m92837352916c17ad) {
      super(
         arg0_m92837352916c17ad, arg1_m92837352916c17ad, arg2_m92837352916c17ad, ResourceLocation.withDefaultNamespace("textures/gui/container/smithing.png")
      );
      this.titleLabelX = 44;
      this.titleLabelY = 15;
   }

   private void renderOnboardingTooltips(GuiGraphics arg0_m12f053d2b25b1188, int arg1_m12f053d2b25b1188, int arg2_m12f053d2b25b1188) {
      Optional<Component> local4_1_m12f053d2b25b1188 = Optional.empty();
      if (this.hasRecipeError() && this.isHovering(65, 46, 28, 21, arg1_m12f053d2b25b1188, arg2_m12f053d2b25b1188)) {
         local4_1_m12f053d2b25b1188 = Optional.of(ERROR_TOOLTIP);
      }

      if (this.hoveredSlot != null) {
         ItemStack local5_3_m12f053d2b25b1188 = this.menu.getSlot(0).getItem();
         ItemStack local6_4_m12f053d2b25b1188 = this.hoveredSlot.getItem();
         if (local5_3_m12f053d2b25b1188.isEmpty()) {
            if (this.hoveredSlot.index == 0) {
               local4_1_m12f053d2b25b1188 = Optional.of(MISSING_TEMPLATE_TOOLTIP);
            }
         } else if (local5_3_m12f053d2b25b1188.getItem() instanceof SmithingTemplateItem local7_6_m12f053d2b25b1188 && local6_4_m12f053d2b25b1188.isEmpty()) {
            if (this.hoveredSlot.index == 1) {
               local4_1_m12f053d2b25b1188 = Optional.of(local7_6_m12f053d2b25b1188.getBaseSlotDescription());
            } else if (this.hoveredSlot.index == 2) {
               local4_1_m12f053d2b25b1188 = Optional.of(local7_6_m12f053d2b25b1188.getAdditionSlotDescription());
            }
         }
      }

      local4_1_m12f053d2b25b1188.ifPresent(
         arg3_m02ff9ed746fcb9e0 -> arg0_m12f053d2b25b1188.renderTooltip(
            this.font, this.font.split(arg3_m02ff9ed746fcb9e0, 115), arg1_m12f053d2b25b1188, arg2_m12f053d2b25b1188
         )
      );
   }
}
