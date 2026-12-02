package britva.client.module.impl.render;

import britva.client.event.Subscribe;
import britva.client.event.impl.SlotTooltipEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;

public class ShulkerPreview extends Module {
   private static final ResourceLocation BACKGROUND_TEXTURE = ResourceLocation.withDefaultNamespace(ShulkerPreview.BACKGROUND_TEXTURE_PATH);
   private static final String MODULE_NAME = "ShulkerPreview";
   private static final String DESCRIPTION = "Превью шалкеров";
   private static final float PREVIEW_Z_OFFSET = 400.0F;
   private static final String BACKGROUND_TEXTURE_PATH = "textures/gui/container/shulker_box.png";

   public ShulkerPreview() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
   }

   private List<ItemStack> nonEmptyContents(ItemStack stack) {
      List<ItemStack> items = new ArrayList<>();
      ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
      if (contents != null) {
         contents.nonEmptyStream().forEach(items::add);
      }

      return items;
   }

   @Subscribe
   public void onSlotTooltip(SlotTooltipEvent event) {
      Slot slot = event.getSlot();
      if (slot != null && slot.hasItem()) {
         ItemStack stack = slot.getItem();
         if (Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock) {
            GuiGraphics graphics = event.getGraphics();
            int screenWidth = graphics.guiWidth();
            int screenHeight = graphics.guiHeight();
            int layoutWidth = 176;
            int layoutHeight = 67;
            int x = screenWidth - layoutWidth - 10;
            int y = screenHeight - layoutHeight - 10;
            this.renderPreview(graphics, stack, x, y);
         }
      }
   }

   private void renderPreview(GuiGraphics graphics, ItemStack stack, int x, int y) {
      List<ItemStack> items = this.nonEmptyContents(stack);
      if (!items.isEmpty()) {
         int backgroundWidth = 176;
         int backgroundHeight = 88;
         graphics.pose().pushPose();
         graphics.pose().translate(0.0F, 0.0F, PREVIEW_Z_OFFSET);
         graphics.blit(
            RenderType::guiTextured,
            BACKGROUND_TEXTURE,
            x,
            y,
            0.0F,
            0.0F,
            backgroundWidth,
            backgroundHeight,
            256,
            256
         );
         int itemsX = x + 8;
         int itemsY = y + 18;
         int itemIndex = 0;

         for (int row = 0;
            row < 3 && itemIndex < items.size();
            row++
         ) {
            for (int column = 0;
               column < 9 && itemIndex < items.size();
               column++
            ) {
               ItemStack item = items.get(itemIndex++);
               if (!item.isEmpty()) {
                  int itemX = itemsX + column * 18;
                  int itemY = itemsY + row * 18;
                  graphics.renderItem(item, itemX, itemY);
                  graphics.renderItemDecorations(
                     mc.font, item, itemX, itemY
                  );
               }
            }
         }

         graphics.pose().popPose();
      }
   }
}
