package net.minecraft.client.gui.screens.recipebook;

import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GhostSlots {
   private final Reference2ObjectMap<Slot, GhostSlots.GhostSlot> ingredients = new Reference2ObjectArrayMap<>();
   private final SlotSelectTime slotSelectTime;

   public void clear() {
      this.ingredients.clear();
   }

   public GhostSlots(SlotSelectTime arg0_m7e343434502edba3) {
      this.slotSelectTime = arg0_m7e343434502edba3;
   }

   protected void setInput(Slot arg0_me321330f03245509, ContextMap arg1_me321330f03245509, SlotDisplay arg2_me321330f03245509) {
      this.setSlot(arg0_me321330f03245509, arg1_me321330f03245509, arg2_me321330f03245509, false);
   }

   public void renderTooltip(
      GuiGraphics arg0_ma1da1a974ffd55f4,
      Minecraft arg1_ma1da1a974ffd55f4,
      int arg2_ma1da1a974ffd55f4,
      int arg3_ma1da1a974ffd55f4,
      @Nullable Slot arg4_ma1da1a974ffd55f4
   ) {
      if (arg4_ma1da1a974ffd55f4 != null) {
         GhostSlots.GhostSlot local6_1_ma1da1a974ffd55f4 = this.ingredients.get(arg4_ma1da1a974ffd55f4);
         if (local6_1_ma1da1a974ffd55f4 != null) {
            ItemStack local7_2_ma1da1a974ffd55f4 = local6_1_ma1da1a974ffd55f4.getItem(this.slotSelectTime.currentIndex());
            arg0_ma1da1a974ffd55f4.renderComponentTooltip(
               arg1_ma1da1a974ffd55f4.font,
               Screen.getTooltipFromItem(arg1_ma1da1a974ffd55f4, local7_2_ma1da1a974ffd55f4),
               arg2_ma1da1a974ffd55f4,
               arg3_ma1da1a974ffd55f4,
               local7_2_ma1da1a974ffd55f4.get(DataComponents.TOOLTIP_STYLE)
            );
         }
      }
   }

   private void setSlot(Slot arg0_m2f4515b72792077a, ContextMap arg1_m2f4515b72792077a, SlotDisplay arg2_m2f4515b72792077a, boolean arg3_m2f4515b72792077a) {
      List<ItemStack> local5_1_m2f4515b72792077a = arg2_m2f4515b72792077a.resolveForStacks(arg1_m2f4515b72792077a);
      if (!local5_1_m2f4515b72792077a.isEmpty()) {
         this.ingredients.put(arg0_m2f4515b72792077a, new GhostSlots.GhostSlot(local5_1_m2f4515b72792077a, arg3_m2f4515b72792077a));
      }
   }

   public void render(GuiGraphics arg0_mbdd7dc15fc60f213, Minecraft arg1_mbdd7dc15fc60f213, boolean arg2_mbdd7dc15fc60f213) {
      this.ingredients
         .forEach(
            (arg3_m7a064e2a6b715b09, arg4_m7a064e2a6b715b09) -> {
               int local6_1_m7a064e2a6b715b09 = arg3_m7a064e2a6b715b09.x;
               int local7_2_m7a064e2a6b715b09 = arg3_m7a064e2a6b715b09.y;
               if (arg4_m7a064e2a6b715b09.isResultSlot && arg2_mbdd7dc15fc60f213) {
                  arg0_mbdd7dc15fc60f213.fill(
                     local6_1_m7a064e2a6b715b09 - 4,
                     local7_2_m7a064e2a6b715b09 - 4,
                     local6_1_m7a064e2a6b715b09 + 20,
                     local7_2_m7a064e2a6b715b09 + 20,
                     822018048
                  );
               } else {
                  arg0_mbdd7dc15fc60f213.fill(
                     local6_1_m7a064e2a6b715b09, local7_2_m7a064e2a6b715b09, local6_1_m7a064e2a6b715b09 + 16, local7_2_m7a064e2a6b715b09 + 16, 822018048
                  );
               }

               ItemStack local8_5_m7a064e2a6b715b09 = arg4_m7a064e2a6b715b09.getItem(this.slotSelectTime.currentIndex());
               arg0_mbdd7dc15fc60f213.renderFakeItem(local8_5_m7a064e2a6b715b09, local6_1_m7a064e2a6b715b09, local7_2_m7a064e2a6b715b09);
               arg0_mbdd7dc15fc60f213.fill(
                  RenderType.guiGhostRecipeOverlay(),
                  local6_1_m7a064e2a6b715b09,
                  local7_2_m7a064e2a6b715b09,
                  local6_1_m7a064e2a6b715b09 + 16,
                  local7_2_m7a064e2a6b715b09 + 16,
                  822083583
               );
               if (arg4_m7a064e2a6b715b09.isResultSlot) {
                  arg0_mbdd7dc15fc60f213.renderItemDecorations(
                     arg1_mbdd7dc15fc60f213.font, local8_5_m7a064e2a6b715b09, local6_1_m7a064e2a6b715b09, local7_2_m7a064e2a6b715b09
                  );
               }
            }
         );
   }

   protected void setResult(Slot arg0_m6499f1844feb7bfc, ContextMap arg1_m6499f1844feb7bfc, SlotDisplay arg2_m6499f1844feb7bfc) {
      this.setSlot(arg0_m6499f1844feb7bfc, arg1_m6499f1844feb7bfc, arg2_m6499f1844feb7bfc, true);
   }

   @OnlyIn(Dist.CLIENT)
   record GhostSlot(List<ItemStack> items, boolean isResultSlot) {
      public ItemStack getItem(int arg0_me5790d154f34256a) {
         int local2_1_me5790d154f34256a = this.items.size();
         return local2_1_me5790d154f34256a == 0 ? ItemStack.EMPTY : this.items.get(arg0_me5790d154f34256a % local2_1_me5790d154f34256a);
      }
   }
}
