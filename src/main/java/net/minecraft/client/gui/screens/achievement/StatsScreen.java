package net.minecraft.client.gui.screens.achievement;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.LoadingDotsWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.stats.Stats;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StatsScreen extends Screen {
   private static final Component TITLE = Component.translatable("gui.stats");
   static final ResourceLocation SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot");
   static final ResourceLocation HEADER_SPRITE = ResourceLocation.withDefaultNamespace("statistics/header");
   static final ResourceLocation SORT_UP_SPRITE = ResourceLocation.withDefaultNamespace("statistics/sort_up");
   static final ResourceLocation SORT_DOWN_SPRITE = ResourceLocation.withDefaultNamespace("statistics/sort_down");
   private static final Component PENDING_TEXT = Component.translatable("multiplayer.downloadingStats");
   static final Component NO_VALUE_DISPLAY = Component.translatable("stats.none");
   private static final Component GENERAL_BUTTON = Component.translatable("stat.generalButton");
   private static final Component ITEMS_BUTTON = Component.translatable("stat.itemsButton");
   private static final Component MOBS_BUTTON = Component.translatable("stat.mobsButton");
   protected final Screen lastScreen;
   private static final int LIST_WIDTH = 280;
   private static final int PADDING = 5;
   private static final int FOOTER_HEIGHT = 58;
   private HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 33, 58);
   @Nullable
   private StatsScreen.GeneralStatisticsList statsList;
   @Nullable
   StatsScreen.ItemStatisticsList itemStatsList;
   @Nullable
   private StatsScreen.MobsStatisticsList mobsStatsList;
   final StatsCounter stats;
   @Nullable
   private ObjectSelectionList<?> activeList;
   private boolean isLoading = true;

   static String getTranslationKey(Stat<ResourceLocation> var0) {
      return "stat." + ((ResourceLocation)var0.getValue()).toString().replace(':', '.');
   }

   public void setActiveList(@Nullable ObjectSelectionList<?> var1) {
      if (this.activeList != null) {
         this.removeWidget(this.activeList);
      }

      if (var1 != null) {
         this.addRenderableWidget(var1);
         this.activeList = var1;
         this.repositionElements();
      }
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   public void onStatsUpdated() {
      if (this.isLoading) {
         this.initLists();
         this.setActiveList(this.statsList);
         this.initButtons();
         this.setInitialFocus();
         this.isLoading = false;
      }
   }

   public StatsScreen(Screen var1, StatsCounter var2) {
      super(TITLE);
      this.lastScreen = var1;
      this.stats = var2;
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      if (this.activeList != null) {
         this.activeList.updateSize(this.width, this.layout);
      }
   }

   public void initButtons() {
      HeaderAndFooterLayout var1 = new HeaderAndFooterLayout(this, 33, 58);
      var1.addTitleHeader(TITLE, this.font);
      LinearLayout var2 = var1.addToFooter(LinearLayout.vertical()).spacing(5);
      var2.defaultCellSetting().alignHorizontallyCenter();
      LinearLayout var3 = var2.addChild(LinearLayout.horizontal()).spacing(5);
      var3.addChild(Button.builder(GENERAL_BUTTON, var1x -> this.setActiveList(this.statsList)).width(120).build());
      Button var4 = var3.addChild(Button.builder(ITEMS_BUTTON, var1x -> this.setActiveList(this.itemStatsList)).width(120).build());
      Button var5 = var3.addChild(Button.builder(MOBS_BUTTON, var1x -> this.setActiveList(this.mobsStatsList)).width(120).build());
      var2.addChild(Button.builder(CommonComponents.GUI_DONE, var1x -> this.onClose()).width(200).build());
      if (this.itemStatsList != null && this.itemStatsList.children().isEmpty()) {
         var4.active = false;
      }

      if (this.mobsStatsList != null && this.mobsStatsList.children().isEmpty()) {
         var5.active = false;
      }

      this.layout = var1;
      this.layout.visitWidgets(var1x -> {
         AbstractWidget var2x = this.addRenderableWidget(var1x);
      });
      this.repositionElements();
   }

   @Override
   protected void init() {
      this.layout.addToContents(new LoadingDotsWidget(this.font, PENDING_TEXT));
      this.minecraft.getConnection().send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.REQUEST_STATS));
   }

   public void initLists() {
      this.statsList = new StatsScreen.GeneralStatisticsList(this.minecraft);
      this.itemStatsList = new StatsScreen.ItemStatisticsList(this.minecraft);
      this.mobsStatsList = new StatsScreen.MobsStatisticsList(this.minecraft);
   }

   @Override
   public boolean isPauseScreen() {
      return !this.isLoading;
   }

   @OnlyIn(Dist.CLIENT)
   class GeneralStatisticsList extends ObjectSelectionList<StatsScreen.GeneralStatisticsList.Entry> {
      @Override
      public int getRowWidth() {
         return 280;
      }

      public GeneralStatisticsList(Minecraft var2) {
         super(var2, StatsScreen.this.width, StatsScreen.this.height - 33 - 58, 33, 14);
         it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.stats.Stat<net.minecraft.resources.ResourceLocation>> var3 = new ObjectArrayList<>(Stats.CUSTOM.iterator());
         var3.sort(Comparator.comparing(var0 -> I18n.get(StatsScreen.getTranslationKey((Stat<ResourceLocation>)var0))));

         for (Stat var5 : var3) {
            this.addEntry(new StatsScreen.GeneralStatisticsList.Entry(var5));
         }
      }

      @OnlyIn(Dist.CLIENT)
      class Entry extends ObjectSelectionList.Entry<StatsScreen.GeneralStatisticsList.Entry> {
         private final Stat<ResourceLocation> stat;
         private final Component statDisplay;

         @Override
         public void render(
            GuiGraphics arg0_m0b51ea51fa9df424,
            int arg1_m0b51ea51fa9df424,
            int arg2_m0b51ea51fa9df424,
            int arg3_m0b51ea51fa9df424,
            int arg4_m0b51ea51fa9df424,
            int arg5_m0b51ea51fa9df424,
            int arg6_m0b51ea51fa9df424,
            int arg7_m0b51ea51fa9df424,
            boolean arg8_m0b51ea51fa9df424,
            float arg9_m0b51ea51fa9df424
         ) {
            int local11_1_m0b51ea51fa9df424 = arg2_m0b51ea51fa9df424 + arg5_m0b51ea51fa9df424 / 2 - 4;
            int local12_4_m0b51ea51fa9df424 = arg1_m0b51ea51fa9df424 % 2 == 0 ? -1 : -4539718;
            arg0_m0b51ea51fa9df424.drawString(
               StatsScreen.this.font, this.statDisplay, arg3_m0b51ea51fa9df424 + 2, local11_1_m0b51ea51fa9df424, local12_4_m0b51ea51fa9df424
            );
            String local13_5_m0b51ea51fa9df424 = this.getValueText();
            arg0_m0b51ea51fa9df424.drawString(
               StatsScreen.this.font,
               local13_5_m0b51ea51fa9df424,
               arg3_m0b51ea51fa9df424 + arg4_m0b51ea51fa9df424 - StatsScreen.this.font.width(local13_5_m0b51ea51fa9df424) - 4,
               local11_1_m0b51ea51fa9df424,
               local12_4_m0b51ea51fa9df424
            );
         }

         Entry(Stat<ResourceLocation> arg1_m001855d26084b625) {
            this.stat = arg1_m001855d26084b625;
            this.statDisplay = Component.translatable(StatsScreen.getTranslationKey(arg1_m001855d26084b625));
         }

         private String getValueText() {
            return this.stat.format(StatsScreen.this.stats.getValue(this.stat));
         }

         @Override
         public Component getNarration() {
            return Component.translatable(
               "narrator.select", Component.empty().append(this.statDisplay).append(CommonComponents.SPACE).append(this.getValueText())
            );
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   class ItemStatisticsList extends ObjectSelectionList<StatsScreen.ItemStatisticsList.ItemRow> {
      private static final int SLOT_BG_SIZE = 18;
      private static final int SLOT_STAT_HEIGHT = 22;
      private static final int SLOT_BG_Y = 1;
      private static final int SORT_NONE = 0;
      private static final int SORT_DOWN = -1;
      private static final int SORT_UP = 1;
      private final ResourceLocation[] iconSprites = new ResourceLocation[]{
         ResourceLocation.withDefaultNamespace("statistics/block_mined"),
         ResourceLocation.withDefaultNamespace("statistics/item_broken"),
         ResourceLocation.withDefaultNamespace("statistics/item_crafted"),
         ResourceLocation.withDefaultNamespace("statistics/item_used"),
         ResourceLocation.withDefaultNamespace("statistics/item_picked_up"),
         ResourceLocation.withDefaultNamespace("statistics/item_dropped")
      };
      protected final List<StatType<Block>> blockColumns;
      protected final List<StatType<Item>> itemColumns;
      protected final Comparator<StatsScreen.ItemStatisticsList.ItemRow> itemStatSorter = new StatsScreen.ItemStatisticsList.ItemRowComparator();
      @Nullable
      protected StatType<?> sortColumn;
      protected int headerPressed = -1;
      protected int sortOrder;

      protected void sortByColumn(StatType<?> arg0_mfec521ee9dac347d) {
         if (arg0_mfec521ee9dac347d != this.sortColumn) {
            this.sortColumn = arg0_mfec521ee9dac347d;
            this.sortOrder = -1;
         } else if (this.sortOrder == -1) {
            this.sortOrder = 1;
         } else {
            this.sortColumn = null;
            this.sortOrder = 0;
         }

         this.children().sort(this.itemStatSorter);
      }

      private StatType<?> getColumn(int arg0_m4c6c16548836ca38) {
         return arg0_m4c6c16548836ca38 < this.blockColumns.size()
            ? this.blockColumns.get(arg0_m4c6c16548836ca38)
            : this.itemColumns.get(arg0_m4c6c16548836ca38 - this.blockColumns.size());
      }

      public ItemStatisticsList(Minecraft arg1_m4ff05246968c798e) {
         super(arg1_m4ff05246968c798e, StatsScreen.this.width, StatsScreen.this.height - 33 - 58, 33, 22, 22);
         this.blockColumns = Lists.newArrayList();
         this.blockColumns.add(Stats.BLOCK_MINED);
         this.itemColumns = Lists.newArrayList(Stats.ITEM_BROKEN, Stats.ITEM_CRAFTED, Stats.ITEM_USED, Stats.ITEM_PICKED_UP, Stats.ITEM_DROPPED);
         Set<Item> local3_1_m4ff05246968c798e = Sets.newIdentityHashSet();

         for (Item local5_3_m4ff05246968c798e : BuiltInRegistries.ITEM) {
            boolean local6_4_m4ff05246968c798e = false;

            for (StatType<Item> local8_6_m4ff05246968c798e : this.itemColumns) {
               if (local8_6_m4ff05246968c798e.contains(local5_3_m4ff05246968c798e)
                  && StatsScreen.this.stats.getValue(local8_6_m4ff05246968c798e.get(local5_3_m4ff05246968c798e)) > 0) {
                  local6_4_m4ff05246968c798e = true;
               }
            }

            if (local6_4_m4ff05246968c798e) {
               local3_1_m4ff05246968c798e.add(local5_3_m4ff05246968c798e);
            }
         }

         for (Block local5_12_m4ff05246968c798e : BuiltInRegistries.BLOCK) {
            boolean local6_13_m4ff05246968c798e = false;

            for (StatType<Block> local8_15_m4ff05246968c798e : this.blockColumns) {
               if (local8_15_m4ff05246968c798e.contains(local5_12_m4ff05246968c798e)
                  && StatsScreen.this.stats.getValue(local8_15_m4ff05246968c798e.get(local5_12_m4ff05246968c798e)) > 0) {
                  local6_13_m4ff05246968c798e = true;
               }
            }

            if (local6_13_m4ff05246968c798e) {
               local3_1_m4ff05246968c798e.add(local5_12_m4ff05246968c798e.asItem());
            }
         }

         local3_1_m4ff05246968c798e.remove(Items.AIR);

         for (Item local5_21_m4ff05246968c798e : local3_1_m4ff05246968c798e) {
            this.addEntry(new StatsScreen.ItemStatisticsList.ItemRow(local5_21_m4ff05246968c798e));
         }
      }

      @Override
      public int getRowWidth() {
         return 280;
      }

      @Override
      protected void renderHeader(GuiGraphics arg0_m5ffe3894b69f591c, int arg1_m5ffe3894b69f591c, int arg2_m5ffe3894b69f591c) {
         if (!this.minecraft.mouseHandler.isLeftPressed()) {
            this.headerPressed = -1;
         }

         for (int local4_2_m5ffe3894b69f591c = 0; local4_2_m5ffe3894b69f591c < this.iconSprites.length; local4_2_m5ffe3894b69f591c++) {
            ResourceLocation local5_5_m5ffe3894b69f591c = this.headerPressed == local4_2_m5ffe3894b69f591c
               ? StatsScreen.SLOT_SPRITE
               : StatsScreen.HEADER_SPRITE;
            arg0_m5ffe3894b69f591c.blitSprite(
               RenderType::guiTextured,
               local5_5_m5ffe3894b69f591c,
               arg1_m5ffe3894b69f591c + this.getColumnX(local4_2_m5ffe3894b69f591c) - 18,
               arg2_m5ffe3894b69f591c + 1,
               18,
               18
            );
         }

         if (this.sortColumn != null) {
            int local4_8_m5ffe3894b69f591c = this.getColumnX(this.getColumnIndex(this.sortColumn)) - 36;
            ResourceLocation local5_11_m5ffe3894b69f591c = this.sortOrder == 1 ? StatsScreen.SORT_UP_SPRITE : StatsScreen.SORT_DOWN_SPRITE;
            arg0_m5ffe3894b69f591c.blitSprite(
               RenderType::guiTextured, local5_11_m5ffe3894b69f591c, arg1_m5ffe3894b69f591c + local4_8_m5ffe3894b69f591c, arg2_m5ffe3894b69f591c + 1, 18, 18
            );
         }

         for (int local4_13_m5ffe3894b69f591c = 0; local4_13_m5ffe3894b69f591c < this.iconSprites.length; local4_13_m5ffe3894b69f591c++) {
            int local5_16_m5ffe3894b69f591c = this.headerPressed == local4_13_m5ffe3894b69f591c ? 1 : 0;
            arg0_m5ffe3894b69f591c.blitSprite(
               RenderType::guiTextured,
               this.iconSprites[local4_13_m5ffe3894b69f591c],
               arg1_m5ffe3894b69f591c + this.getColumnX(local4_13_m5ffe3894b69f591c) - 18 + local5_16_m5ffe3894b69f591c,
               arg2_m5ffe3894b69f591c + 1 + local5_16_m5ffe3894b69f591c,
               18,
               18
            );
         }
      }

      private int getColumnIndex(StatType<?> arg0_m321e0403bb651f07) {
         int local2_1_m321e0403bb651f07 = this.blockColumns.indexOf(arg0_m321e0403bb651f07);
         if (local2_1_m321e0403bb651f07 >= 0) {
            return local2_1_m321e0403bb651f07;
         }

         int local3_3_m321e0403bb651f07 = this.itemColumns.indexOf(arg0_m321e0403bb651f07);
         return local3_3_m321e0403bb651f07 >= 0 ? local3_3_m321e0403bb651f07 + this.blockColumns.size() : -1;
      }

      @Override
      protected void renderDecorations(GuiGraphics arg0_m4a851aeb81d46fc3, int arg1_m4a851aeb81d46fc3, int arg2_m4a851aeb81d46fc3) {
         if (arg2_m4a851aeb81d46fc3 >= this.getY() && arg2_m4a851aeb81d46fc3 <= this.getBottom()) {
            StatsScreen.ItemStatisticsList.ItemRow local4_1_m4a851aeb81d46fc3 = this.getHovered();
            int local5_2_m4a851aeb81d46fc3 = this.getRowLeft();
            if (local4_1_m4a851aeb81d46fc3 != null) {
               if (arg1_m4a851aeb81d46fc3 < local5_2_m4a851aeb81d46fc3 || arg1_m4a851aeb81d46fc3 > local5_2_m4a851aeb81d46fc3 + 18) {
                  return;
               }

               Item local6_5_m4a851aeb81d46fc3 = local4_1_m4a851aeb81d46fc3.getItem();
               arg0_m4a851aeb81d46fc3.renderTooltip(
                  StatsScreen.this.font,
                  local6_5_m4a851aeb81d46fc3.getName(),
                  arg1_m4a851aeb81d46fc3,
                  arg2_m4a851aeb81d46fc3,
                  local6_5_m4a851aeb81d46fc3.components().get(DataComponents.TOOLTIP_STYLE)
               );
            } else {
               Component local6_8_m4a851aeb81d46fc3 = null;
               int local7_9_m4a851aeb81d46fc3 = arg1_m4a851aeb81d46fc3 - local5_2_m4a851aeb81d46fc3;

               for (int local8_10_m4a851aeb81d46fc3 = 0; local8_10_m4a851aeb81d46fc3 < this.iconSprites.length; local8_10_m4a851aeb81d46fc3++) {
                  int local9_11_m4a851aeb81d46fc3 = this.getColumnX(local8_10_m4a851aeb81d46fc3);
                  if (local7_9_m4a851aeb81d46fc3 >= local9_11_m4a851aeb81d46fc3 - 18 && local7_9_m4a851aeb81d46fc3 <= local9_11_m4a851aeb81d46fc3) {
                     local6_8_m4a851aeb81d46fc3 = this.getColumn(local8_10_m4a851aeb81d46fc3).getDisplayName();
                     break;
                  }
               }

               if (local6_8_m4a851aeb81d46fc3 != null) {
                  arg0_m4a851aeb81d46fc3.renderTooltip(StatsScreen.this.font, local6_8_m4a851aeb81d46fc3, arg1_m4a851aeb81d46fc3, arg2_m4a851aeb81d46fc3);
               }
            }
         }
      }

      int getColumnX(int arg0_m7964f09bbe62235b) {
         return 75 + 40 * arg0_m7964f09bbe62235b;
      }

      protected boolean clickedHeader(int arg0_mea333ff9f354576c, int arg1_mea333ff9f354576c) {
         this.headerPressed = -1;

         for (int local3_1_mea333ff9f354576c = 0; local3_1_mea333ff9f354576c < this.iconSprites.length; local3_1_mea333ff9f354576c++) {
            int local4_2_mea333ff9f354576c = arg0_mea333ff9f354576c - this.getColumnX(local3_1_mea333ff9f354576c);
            if (local4_2_mea333ff9f354576c >= -36 && local4_2_mea333ff9f354576c <= 0) {
               this.headerPressed = local3_1_mea333ff9f354576c;
               break;
            }
         }

         if (this.headerPressed >= 0) {
            this.sortByColumn(this.getColumn(this.headerPressed));
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean mouseClicked(double arg0_m81f2bd83ff40e8c4, double arg1_m81f2bd83ff40e8c4, int arg2_m81f2bd83ff40e8c4) {
         boolean local6_1_m81f2bd83ff40e8c4 = super.mouseClicked(arg0_m81f2bd83ff40e8c4, arg1_m81f2bd83ff40e8c4, arg2_m81f2bd83ff40e8c4);
         return !local6_1_m81f2bd83ff40e8c4
               && this.clickedHeader(
                  (int)(arg0_m81f2bd83ff40e8c4 - (this.getX() + this.width / 2.0 - this.getRowWidth() / 2.0)),
                  (int)(arg1_m81f2bd83ff40e8c4 - this.getY()) + (int)this.scrollAmount() - 4
               )
            ? true
            : local6_1_m81f2bd83ff40e8c4;
      }

      @OnlyIn(Dist.CLIENT)
      class ItemRow extends ObjectSelectionList.Entry<StatsScreen.ItemStatisticsList.ItemRow> {
         private final Item item;

         protected void renderStat(
            GuiGraphics arg0_m08b98d1d6c50ece7,
            @Nullable Stat<?> arg1_m08b98d1d6c50ece7,
            int arg2_m08b98d1d6c50ece7,
            int arg3_m08b98d1d6c50ece7,
            boolean arg4_m08b98d1d6c50ece7
         ) {
            Component local6_3_m08b98d1d6c50ece7 = arg1_m08b98d1d6c50ece7 == null
               ? StatsScreen.NO_VALUE_DISPLAY
               : Component.literal(arg1_m08b98d1d6c50ece7.format(StatsScreen.this.stats.getValue(arg1_m08b98d1d6c50ece7)));
            arg0_m08b98d1d6c50ece7.drawString(
               StatsScreen.this.font,
               local6_3_m08b98d1d6c50ece7,
               arg2_m08b98d1d6c50ece7 - StatsScreen.this.font.width(local6_3_m08b98d1d6c50ece7),
               arg3_m08b98d1d6c50ece7,
               arg4_m08b98d1d6c50ece7 ? -1 : -4539718
            );
         }

         @Override
         public Component getNarration() {
            return Component.translatable("narrator.select", this.item.getName());
         }

         @Override
         public void render(
            GuiGraphics arg0_m70121a87865b44ac,
            int arg1_m70121a87865b44ac,
            int arg2_m70121a87865b44ac,
            int arg3_m70121a87865b44ac,
            int arg4_m70121a87865b44ac,
            int arg5_m70121a87865b44ac,
            int arg6_m70121a87865b44ac,
            int arg7_m70121a87865b44ac,
            boolean arg8_m70121a87865b44ac,
            float arg9_m70121a87865b44ac
         ) {
            arg0_m70121a87865b44ac.blitSprite(RenderType::guiTextured, StatsScreen.SLOT_SPRITE, arg3_m70121a87865b44ac, arg2_m70121a87865b44ac, 18, 18);
            arg0_m70121a87865b44ac.renderFakeItem(this.item.getDefaultInstance(), arg3_m70121a87865b44ac + 1, arg2_m70121a87865b44ac + 1);
            if (StatsScreen.this.itemStatsList != null) {
               for (int local11_1_m70121a87865b44ac = 0;
                  local11_1_m70121a87865b44ac < StatsScreen.this.itemStatsList.blockColumns.size();
                  local11_1_m70121a87865b44ac++
               ) {
                  Stat<Block> local12_3_m70121a87865b44ac;
                  if (this.item instanceof BlockItem local13_2_m70121a87865b44ac) {
                     local12_3_m70121a87865b44ac = StatsScreen.this.itemStatsList
                        .blockColumns
                        .get(local11_1_m70121a87865b44ac)
                        .get(local13_2_m70121a87865b44ac.getBlock());
                  } else {
                     local12_3_m70121a87865b44ac = null;
                  }

                  this.renderStat(
                     arg0_m70121a87865b44ac,
                     local12_3_m70121a87865b44ac,
                     arg3_m70121a87865b44ac + ItemStatisticsList.this.getColumnX(local11_1_m70121a87865b44ac),
                     arg2_m70121a87865b44ac + arg5_m70121a87865b44ac / 2 - 4,
                     arg1_m70121a87865b44ac % 2 == 0
                  );
               }

               for (int local11_10_m70121a87865b44ac = 0;
                  local11_10_m70121a87865b44ac < StatsScreen.this.itemStatsList.itemColumns.size();
                  local11_10_m70121a87865b44ac++
               ) {
                  this.renderStat(
                     arg0_m70121a87865b44ac,
                     StatsScreen.this.itemStatsList.itemColumns.get(local11_10_m70121a87865b44ac).get(this.item),
                     arg3_m70121a87865b44ac
                        + ItemStatisticsList.this.getColumnX(local11_10_m70121a87865b44ac + StatsScreen.this.itemStatsList.blockColumns.size()),
                     arg2_m70121a87865b44ac + arg5_m70121a87865b44ac / 2 - 4,
                     arg1_m70121a87865b44ac % 2 == 0
                  );
               }
            }
         }

         public Item getItem() {
            return this.item;
         }

         ItemRow(Item arg1_m7d7d54b9f26c314e) {
            this.item = arg1_m7d7d54b9f26c314e;
         }
      }

      @OnlyIn(Dist.CLIENT)
      class ItemRowComparator implements Comparator<StatsScreen.ItemStatisticsList.ItemRow> {
         public int compare(StatsScreen.ItemStatisticsList.ItemRow arg0_m1dacdcfe0f740323, StatsScreen.ItemStatisticsList.ItemRow arg1_m1dacdcfe0f740323) {
            Item local3_1_m1dacdcfe0f740323 = arg0_m1dacdcfe0f740323.getItem();
            Item local4_2_m1dacdcfe0f740323 = arg1_m1dacdcfe0f740323.getItem();
            int local5_3_m1dacdcfe0f740323;
            int local6_4_m1dacdcfe0f740323;
            if (ItemStatisticsList.this.sortColumn == null) {
               local5_3_m1dacdcfe0f740323 = 0;
               local6_4_m1dacdcfe0f740323 = 0;
            } else if (ItemStatisticsList.this.blockColumns.contains(ItemStatisticsList.this.sortColumn)) {
               StatType<Block> local7_6_m1dacdcfe0f740323 = (StatType<Block>)ItemStatisticsList.this.sortColumn;
               local5_3_m1dacdcfe0f740323 = local3_1_m1dacdcfe0f740323 instanceof BlockItem
                  ? StatsScreen.this.stats.getValue(local7_6_m1dacdcfe0f740323, ((BlockItem)local3_1_m1dacdcfe0f740323).getBlock())
                  : -1;
               local6_4_m1dacdcfe0f740323 = local4_2_m1dacdcfe0f740323 instanceof BlockItem
                  ? StatsScreen.this.stats.getValue(local7_6_m1dacdcfe0f740323, ((BlockItem)local4_2_m1dacdcfe0f740323).getBlock())
                  : -1;
            } else {
               StatType<Item> local7_14_m1dacdcfe0f740323 = (StatType<Item>)ItemStatisticsList.this.sortColumn;
               local5_3_m1dacdcfe0f740323 = StatsScreen.this.stats.getValue(local7_14_m1dacdcfe0f740323, local3_1_m1dacdcfe0f740323);
               local6_4_m1dacdcfe0f740323 = StatsScreen.this.stats.getValue(local7_14_m1dacdcfe0f740323, local4_2_m1dacdcfe0f740323);
            }

            return local5_3_m1dacdcfe0f740323 == local6_4_m1dacdcfe0f740323
               ? ItemStatisticsList.this.sortOrder * Integer.compare(Item.getId(local3_1_m1dacdcfe0f740323), Item.getId(local4_2_m1dacdcfe0f740323))
               : ItemStatisticsList.this.sortOrder * Integer.compare(local5_3_m1dacdcfe0f740323, local6_4_m1dacdcfe0f740323);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   class MobsStatisticsList extends ObjectSelectionList<StatsScreen.MobsStatisticsList.MobRow> {
      public MobsStatisticsList(Minecraft var2) {
         super(var2, StatsScreen.this.width, StatsScreen.this.height - 33 - 58, 33, 36);

         for (net.minecraft.world.entity.EntityType<?> var4 : BuiltInRegistries.ENTITY_TYPE) {
            if (StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED.get(var4)) > 0 || StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED_BY.get(var4)) > 0) {
               this.addEntry(new StatsScreen.MobsStatisticsList.MobRow(var4));
            }
         }
      }

      @Override
      public int getRowWidth() {
         return 280;
      }

      @OnlyIn(Dist.CLIENT)
      class MobRow extends ObjectSelectionList.Entry<StatsScreen.MobsStatisticsList.MobRow> {
         private final Component mobName;
         private final Component kills;
         private final Component killedBy;
         private final boolean hasKills;
         private final boolean wasKilledBy;

         @Override
         public void render(
            GuiGraphics arg0_m04fee2745942a453,
            int arg1_m04fee2745942a453,
            int arg2_m04fee2745942a453,
            int arg3_m04fee2745942a453,
            int arg4_m04fee2745942a453,
            int arg5_m04fee2745942a453,
            int arg6_m04fee2745942a453,
            int arg7_m04fee2745942a453,
            boolean arg8_m04fee2745942a453,
            float arg9_m04fee2745942a453
         ) {
            arg0_m04fee2745942a453.drawString(StatsScreen.this.font, this.mobName, arg3_m04fee2745942a453 + 2, arg2_m04fee2745942a453 + 1, -1);
            arg0_m04fee2745942a453.drawString(
               StatsScreen.this.font, this.kills, arg3_m04fee2745942a453 + 2 + 10, arg2_m04fee2745942a453 + 1 + 9, this.hasKills ? -4539718 : -8355712
            );
            arg0_m04fee2745942a453.drawString(
               StatsScreen.this.font, this.killedBy, arg3_m04fee2745942a453 + 2 + 10, arg2_m04fee2745942a453 + 1 + 18, this.wasKilledBy ? -4539718 : -8355712
            );
         }

         public MobRow(EntityType<?> arg1_mf9e50fa48fa3dfa2) {
            this.mobName = arg1_mf9e50fa48fa3dfa2.getDescription();
            int local3_1_mf9e50fa48fa3dfa2 = StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED.get(arg1_mf9e50fa48fa3dfa2));
            if (local3_1_mf9e50fa48fa3dfa2 == 0) {
               this.kills = Component.translatable("stat_type.minecraft.killed.none", this.mobName);
               this.hasKills = false;
            } else {
               this.kills = Component.translatable("stat_type.minecraft.killed", local3_1_mf9e50fa48fa3dfa2, this.mobName);
               this.hasKills = true;
            }

            int local4_4_mf9e50fa48fa3dfa2 = StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED_BY.get(arg1_mf9e50fa48fa3dfa2));
            if (local4_4_mf9e50fa48fa3dfa2 == 0) {
               this.killedBy = Component.translatable("stat_type.minecraft.killed_by.none", this.mobName);
               this.wasKilledBy = false;
            } else {
               this.killedBy = Component.translatable("stat_type.minecraft.killed_by", this.mobName, local4_4_mf9e50fa48fa3dfa2);
               this.wasKilledBy = true;
            }
         }

         @Override
         public Component getNarration() {
            return Component.translatable("narrator.select", CommonComponents.joinForNarration(this.kills, this.killedBy));
         }
      }
   }
}
