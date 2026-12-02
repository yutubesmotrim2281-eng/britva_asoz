package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EditGameRulesScreen extends Screen {
   private static final Component TITLE = Component.translatable("editGamerule.title");
   private static final int SPACING = 8;
   final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private final Consumer<Optional<GameRules>> exitCallback;
   private final Set<EditGameRulesScreen.RuleEntry> invalidEntries = Sets.newHashSet();
   private final GameRules gameRules;
   @Nullable
   private EditGameRulesScreen.RuleList ruleList;
   @Nullable
   private Button doneButton;

   void markInvalid(EditGameRulesScreen.RuleEntry var1) {
      this.invalidEntries.add(var1);
      this.updateDoneButton();
   }

   private void updateDoneButton() {
      if (this.doneButton != null) {
         this.doneButton.active = this.invalidEntries.isEmpty();
      }
   }

   void clearInvalid(EditGameRulesScreen.RuleEntry var1) {
      this.invalidEntries.remove(var1);
      this.updateDoneButton();
   }

   public EditGameRulesScreen(GameRules var1, Consumer<Optional<GameRules>> var2) {
      super(TITLE);
      this.gameRules = var1;
      this.exitCallback = var2;
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      if (this.ruleList != null) {
         this.ruleList.updateSize(this.width, this.layout);
      }
   }

   @Override
   protected void init() {
      this.layout.addTitleHeader(TITLE, this.font);
      this.ruleList = this.layout.addToContents(new EditGameRulesScreen.RuleList(this.gameRules));
      LinearLayout var1 = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      this.doneButton = var1.addChild(Button.builder(CommonComponents.GUI_DONE, var1x -> this.exitCallback.accept(Optional.of(this.gameRules))).build());
      var1.addChild(Button.builder(CommonComponents.GUI_CANCEL, var1x -> this.onClose()).build());
      this.layout.visitWidgets(var1x -> {
         AbstractWidget var2 = this.addRenderableWidget(var1x);
      });
      this.repositionElements();
   }

   @Override
   public void onClose() {
      this.exitCallback.accept(Optional.empty());
   }

   @OnlyIn(Dist.CLIENT)
   public class BooleanRuleEntry extends EditGameRulesScreen.GameRuleEntry {
      private final CycleButton<Boolean> checkbox;

      public BooleanRuleEntry(
         Component arg1_mbe061f07df3bf4f3,
         List<FormattedCharSequence> arg2_mbe061f07df3bf4f3,
         String arg3_mbe061f07df3bf4f3,
         GameRules.BooleanValue arg4_mbe061f07df3bf4f3
      ) {
         super(arg2_mbe061f07df3bf4f3, arg1_mbe061f07df3bf4f3);
         this.checkbox = CycleButton.onOffBuilder(arg4_mbe061f07df3bf4f3.get())
            .displayOnlyValue()
            .withCustomNarration(arg1_m0ea590b870727db4 -> arg1_m0ea590b870727db4.createDefaultNarrationMessage().append("\n").append(arg3_mbe061f07df3bf4f3))
            .create(
               10,
               5,
               44,
               20,
               arg1_mbe061f07df3bf4f3,
               (arg1_m73cba2e036bab977, arg2_m73cba2e036bab977) -> arg4_mbe061f07df3bf4f3.set(arg2_m73cba2e036bab977, null)
            );
         this.children.add(this.checkbox);
      }

      @Override
      public void render(
         GuiGraphics arg0_m3c19c9bc6c85d5aa,
         int arg1_m3c19c9bc6c85d5aa,
         int arg2_m3c19c9bc6c85d5aa,
         int arg3_m3c19c9bc6c85d5aa,
         int arg4_m3c19c9bc6c85d5aa,
         int arg5_m3c19c9bc6c85d5aa,
         int arg6_m3c19c9bc6c85d5aa,
         int arg7_m3c19c9bc6c85d5aa,
         boolean arg8_m3c19c9bc6c85d5aa,
         float arg9_m3c19c9bc6c85d5aa
      ) {
         this.renderLabel(arg0_m3c19c9bc6c85d5aa, arg2_m3c19c9bc6c85d5aa, arg3_m3c19c9bc6c85d5aa);
         this.checkbox.setX(arg3_m3c19c9bc6c85d5aa + arg4_m3c19c9bc6c85d5aa - 45);
         this.checkbox.setY(arg2_m3c19c9bc6c85d5aa);
         this.checkbox.render(arg0_m3c19c9bc6c85d5aa, arg6_m3c19c9bc6c85d5aa, arg7_m3c19c9bc6c85d5aa, arg9_m3c19c9bc6c85d5aa);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public class CategoryRuleEntry extends EditGameRulesScreen.RuleEntry {
      final Component label;

      public CategoryRuleEntry(Component arg1_m6608378f537485bb) {
         super(null);
         this.label = arg1_m6608378f537485bb;
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return ImmutableList.of(new NarratableEntry() {
            @Override
            public NarratableEntry.NarrationPriority narrationPriority() {
               return NarratableEntry.NarrationPriority.HOVERED;
            }

            @Override
            public void updateNarration(NarrationElementOutput var1) {
               var1.add(NarratedElementType.TITLE, CategoryRuleEntry.this.label);
            }
         });
      }

      @Override
      public void render(
         GuiGraphics arg0_mb87aef4434ddbaca,
         int arg1_mb87aef4434ddbaca,
         int arg2_mb87aef4434ddbaca,
         int arg3_mb87aef4434ddbaca,
         int arg4_mb87aef4434ddbaca,
         int arg5_mb87aef4434ddbaca,
         int arg6_mb87aef4434ddbaca,
         int arg7_mb87aef4434ddbaca,
         boolean arg8_mb87aef4434ddbaca,
         float arg9_mb87aef4434ddbaca
      ) {
         arg0_mb87aef4434ddbaca.drawCenteredString(
            EditGameRulesScreen.this.minecraft.font, this.label, arg3_mb87aef4434ddbaca + arg4_mb87aef4434ddbaca / 2, arg2_mb87aef4434ddbaca + 5, -1
         );
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return ImmutableList.of();
      }
   }

   @FunctionalInterface
   @OnlyIn(Dist.CLIENT)
   interface EntryFactory<T extends GameRules.Value<T>> {
      EditGameRulesScreen.RuleEntry create(Component var1, List<FormattedCharSequence> var2, String var3, T var4);
   }

   @OnlyIn(Dist.CLIENT)
   public abstract class GameRuleEntry extends EditGameRulesScreen.RuleEntry {
      private final List<FormattedCharSequence> label;
      protected final List<AbstractWidget> children = Lists.newArrayList();

      @Override
      public List<? extends GuiEventListener> children() {
         return this.children;
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return this.children;
      }

      public GameRuleEntry(@Nullable List<FormattedCharSequence> arg1_mcd1e2101e8f4afe1, Component arg2_mcd1e2101e8f4afe1) {
         super(arg1_mcd1e2101e8f4afe1);
         this.label = EditGameRulesScreen.this.minecraft.font.split(arg2_mcd1e2101e8f4afe1, 175);
      }

      protected void renderLabel(GuiGraphics arg0_maf6c7caab0c729d5, int arg1_maf6c7caab0c729d5, int arg2_maf6c7caab0c729d5) {
         if (this.label.size() == 1) {
            arg0_maf6c7caab0c729d5.drawString(
               EditGameRulesScreen.this.minecraft.font, this.label.get(0), arg2_maf6c7caab0c729d5, arg1_maf6c7caab0c729d5 + 5, -1
            );
         } else if (this.label.size() >= 2) {
            arg0_maf6c7caab0c729d5.drawString(EditGameRulesScreen.this.minecraft.font, this.label.get(0), arg2_maf6c7caab0c729d5, arg1_maf6c7caab0c729d5, -1);
            arg0_maf6c7caab0c729d5.drawString(
               EditGameRulesScreen.this.minecraft.font, this.label.get(1), arg2_maf6c7caab0c729d5, arg1_maf6c7caab0c729d5 + 10, -1
            );
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public class IntegerRuleEntry extends EditGameRulesScreen.GameRuleEntry {
      private final EditBox input;

      @Override
      public void render(
         GuiGraphics arg0_mbc24671b06b4aeb5,
         int arg1_mbc24671b06b4aeb5,
         int arg2_mbc24671b06b4aeb5,
         int arg3_mbc24671b06b4aeb5,
         int arg4_mbc24671b06b4aeb5,
         int arg5_mbc24671b06b4aeb5,
         int arg6_mbc24671b06b4aeb5,
         int arg7_mbc24671b06b4aeb5,
         boolean arg8_mbc24671b06b4aeb5,
         float arg9_mbc24671b06b4aeb5
      ) {
         this.renderLabel(arg0_mbc24671b06b4aeb5, arg2_mbc24671b06b4aeb5, arg3_mbc24671b06b4aeb5);
         this.input.setX(arg3_mbc24671b06b4aeb5 + arg4_mbc24671b06b4aeb5 - 45);
         this.input.setY(arg2_mbc24671b06b4aeb5);
         this.input.render(arg0_mbc24671b06b4aeb5, arg6_mbc24671b06b4aeb5, arg7_mbc24671b06b4aeb5, arg9_mbc24671b06b4aeb5);
      }

      public IntegerRuleEntry(
         Component arg1_m19796a61a43e618d,
         List<FormattedCharSequence> arg2_m19796a61a43e618d,
         String arg3_m19796a61a43e618d,
         GameRules.IntegerValue arg4_m19796a61a43e618d
      ) {
         super(arg2_m19796a61a43e618d, arg1_m19796a61a43e618d);
         this.input = new EditBox(
            EditGameRulesScreen.this.minecraft.font, 10, 5, 44, 20, arg1_m19796a61a43e618d.copy().append("\n").append(arg3_m19796a61a43e618d).append("\n")
         );
         this.input.setValue(Integer.toString(arg4_m19796a61a43e618d.get()));
         this.input.setResponder(arg1_m1d00656425d77d62 -> {
            if (arg4_m19796a61a43e618d.tryDeserialize(arg1_m1d00656425d77d62)) {
               this.input.setTextColor(14737632);
               EditGameRulesScreen.this.clearInvalid(this);
            } else {
               this.input.setTextColor(-65536);
               EditGameRulesScreen.this.markInvalid(this);
            }
         });
         this.children.add(this.input);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public abstract static class RuleEntry extends ContainerObjectSelectionList.Entry<EditGameRulesScreen.RuleEntry> {
      @Nullable
      final List<FormattedCharSequence> tooltip;

      public RuleEntry(@Nullable List<FormattedCharSequence> var1) {
         this.tooltip = var1;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public class RuleList extends ContainerObjectSelectionList<EditGameRulesScreen.RuleEntry> {
      private static final int ITEM_HEIGHT = 24;

      @Override
      public void renderWidget(GuiGraphics arg0_me5f55ae88d2e31b1, int arg1_me5f55ae88d2e31b1, int arg2_me5f55ae88d2e31b1, float arg3_me5f55ae88d2e31b1) {
         super.renderWidget(arg0_me5f55ae88d2e31b1, arg1_me5f55ae88d2e31b1, arg2_me5f55ae88d2e31b1, arg3_me5f55ae88d2e31b1);
         EditGameRulesScreen.RuleEntry local5_1_me5f55ae88d2e31b1 = this.getHovered();
         if (local5_1_me5f55ae88d2e31b1 != null && local5_1_me5f55ae88d2e31b1.tooltip != null) {
            EditGameRulesScreen.this.setTooltipForNextRenderPass(local5_1_me5f55ae88d2e31b1.tooltip);
         }
      }

      public RuleList(final GameRules arg1_m3fd9a5c397bc1ebb) {
         super(
            Minecraft.getInstance(),
            EditGameRulesScreen.this.width,
            EditGameRulesScreen.this.layout.getContentHeight(),
            EditGameRulesScreen.this.layout.getHeaderHeight(),
            24
         );
         final Map<GameRules.Category, Map<GameRules.Key<?>, EditGameRulesScreen.RuleEntry>> local3_1_m3fd9a5c397bc1ebb = Maps.newHashMap();
         arg1_m3fd9a5c397bc1ebb.visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
            @Override
            public void visitBoolean(GameRules.Key<GameRules.BooleanValue> var1, GameRules.Type<GameRules.BooleanValue> var2) {
               this.addEntry(var1, (var1x, var2x, var3, var4) -> EditGameRulesScreen.this.new BooleanRuleEntry(var1x, var2x, var3, var4));
            }

            @Override
            public void visitInteger(GameRules.Key<GameRules.IntegerValue> var1, GameRules.Type<GameRules.IntegerValue> var2) {
               this.addEntry(var1, (var1x, var2x, var3, var4) -> EditGameRulesScreen.this.new IntegerRuleEntry(var1x, var2x, var3, var4));
            }

            private <T extends GameRules.Value<T>> void addEntry(GameRules.Key<T> var1, EditGameRulesScreen.EntryFactory<T> var2) {
               MutableComponent var3 = Component.translatable(var1.getDescriptionId());
               MutableComponent var4 = Component.literal(var1.getId()).withStyle(ChatFormatting.YELLOW);
               T var5 = arg1_m3fd9a5c397bc1ebb.getRule(var1);
               String var6 = var5.serialize();
               MutableComponent var7 = Component.translatable("editGamerule.default", Component.literal(var6)).withStyle(ChatFormatting.GRAY);
               String var8 = var1.getDescriptionId() + ".description";
               ImmutableList var9;
               String var10;
               if (I18n.exists(var8)) {
                  com.google.common.collect.ImmutableList.Builder<net.minecraft.util.FormattedCharSequence> var11 = ImmutableList.<FormattedCharSequence>builder().add(var4.getVisualOrderText());
                  MutableComponent var12 = Component.translatable(var8);
                  EditGameRulesScreen.this.font.split(var12, 150).forEach(var11::add);
                  var9 = var11.add(var7.getVisualOrderText()).build();
                  var10 = var12.getString() + "\n" + var7.getString();
               } else {
                  var9 = ImmutableList.of(var4.getVisualOrderText(), var7.getVisualOrderText());
                  var10 = var7.getString();
               }

               local3_1_m3fd9a5c397bc1ebb.computeIfAbsent(var1.getCategory(), var0 -> Maps.newHashMap()).put(var1, var2.create(var3, var9, var10, (T)var5));
            }
         });
         local3_1_m3fd9a5c397bc1ebb.entrySet()
            .stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(
               arg0_mcdc3726738bf625d -> {
                  this.addEntry(
                     EditGameRulesScreen.this.new CategoryRuleEntry(
                        Component.translatable(arg0_mcdc3726738bf625d.getKey().getDescriptionId()).withStyle(ChatFormatting.BOLD, ChatFormatting.YELLOW)
                     )
                  );
                  arg0_mcdc3726738bf625d.getValue()
                     .entrySet()
                     .stream()
                     .sorted(Map.Entry.comparingByKey(Comparator.comparing(GameRules.Key::getId)))
                     .forEach(arg0_mb4287f0d99a8c010 -> this.addEntry(arg0_mb4287f0d99a8c010.getValue()));
               }
            );
      }
   }
}
