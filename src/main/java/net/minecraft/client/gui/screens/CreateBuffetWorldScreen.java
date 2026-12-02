package net.minecraft.client.gui.screens;

import com.ibm.icu.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CreateBuffetWorldScreen extends Screen {
   private static final Component BIOME_SELECT_INFO = Component.translatable("createWorld.customize.buffet.biome").withColor(-8355712);
   private static final int SPACING = 8;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private final Screen parent;
   private final Consumer<Holder<Biome>> applySettings;
   final Registry<Biome> biomes;
   private CreateBuffetWorldScreen.BiomeList list;
   Holder<Biome> biome;
   private Button doneButton;

   void updateButtonValidity() {
      this.doneButton.active = this.list.getSelected() != null;
   }

   @Override
   protected void init() {
      LinearLayout var1 = this.layout.addToHeader(LinearLayout.vertical().spacing(8));
      var1.defaultCellSetting().alignHorizontallyCenter();
      var1.addChild(new StringWidget(this.getTitle(), this.font));
      var1.addChild(new StringWidget(BIOME_SELECT_INFO, this.font));
      this.list = this.layout.addToContents(new CreateBuffetWorldScreen.BiomeList());
      LinearLayout var2 = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      this.doneButton = var2.addChild(Button.builder(CommonComponents.GUI_DONE, var1x -> {
         this.applySettings.accept(this.biome);
         this.onClose();
      }).build());
      var2.addChild(Button.builder(CommonComponents.GUI_CANCEL, var1x -> this.onClose()).build());
      this.list.setSelected(this.list.children().stream().filter(var1x -> Objects.equals(var1x.biome, this.biome)).findFirst().orElse(null));
      this.layout.visitWidgets(this::addRenderableWidget);
      this.repositionElements();
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      this.list.updateSize(this.width, this.layout);
   }

   public CreateBuffetWorldScreen(Screen var1, WorldCreationContext var2, Consumer<Holder<Biome>> var3) {
      super(Component.translatable("createWorld.customize.buffet.title"));
      this.parent = var1;
      this.applySettings = var3;
      this.biomes = var2.worldgenLoadContext().lookupOrThrow(Registries.BIOME);
      net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> var4 = this.biomes.get(Biomes.PLAINS).or(() -> this.biomes.listElements().findAny()).orElseThrow();
      this.biome = var2.selectedDimensions().overworld().getBiomeSource().possibleBiomes().stream().findFirst().orElse(var4);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   @OnlyIn(Dist.CLIENT)
   class BiomeList extends ObjectSelectionList<CreateBuffetWorldScreen.BiomeList.Entry> {
      BiomeList() {
         super(CreateBuffetWorldScreen.this.minecraft, CreateBuffetWorldScreen.this.width, CreateBuffetWorldScreen.this.height - 77, 40, 16);
         Collator var2 = Collator.getInstance(Locale.getDefault());
         CreateBuffetWorldScreen.this.biomes
            .listElements()
            .map(var1x -> new CreateBuffetWorldScreen.BiomeList.Entry((Holder.Reference<Biome>)var1x))
            .sorted(Comparator.comparing(var0 -> var0.name.getString(), var2))
            .forEach(var1x -> this.addEntry(var1x));
      }

      public void setSelected(@Nullable CreateBuffetWorldScreen.BiomeList.Entry var1) {
         super.setSelected(var1);
         if (var1 != null) {
            CreateBuffetWorldScreen.this.biome = var1.biome;
         }

         CreateBuffetWorldScreen.this.updateButtonValidity();
      }

      @OnlyIn(Dist.CLIENT)
      class Entry extends ObjectSelectionList.Entry<CreateBuffetWorldScreen.BiomeList.Entry> {
         final Holder.Reference<Biome> biome;
         final Component name;

         @Override
         public void render(
            GuiGraphics arg0_mbf5efd6dae75832b,
            int arg1_mbf5efd6dae75832b,
            int arg2_mbf5efd6dae75832b,
            int arg3_mbf5efd6dae75832b,
            int arg4_mbf5efd6dae75832b,
            int arg5_mbf5efd6dae75832b,
            int arg6_mbf5efd6dae75832b,
            int arg7_mbf5efd6dae75832b,
            boolean arg8_mbf5efd6dae75832b,
            float arg9_mbf5efd6dae75832b
         ) {
            arg0_mbf5efd6dae75832b.drawString(CreateBuffetWorldScreen.this.font, this.name, arg3_mbf5efd6dae75832b + 5, arg2_mbf5efd6dae75832b + 2, 16777215);
         }

         @Override
         public Component getNarration() {
            return Component.translatable("narrator.select", this.name);
         }

         @Override
         public boolean mouseClicked(double arg0_md598abd3ae6d247a, double arg1_md598abd3ae6d247a, int arg2_md598abd3ae6d247a) {
            BiomeList.this.setSelected(this);
            return super.mouseClicked(arg0_md598abd3ae6d247a, arg1_md598abd3ae6d247a, arg2_md598abd3ae6d247a);
         }

         public Entry(Holder.Reference<Biome> arg1_m42f2f45891c357e9) {
            this.biome = arg1_m42f2f45891c357e9;
            ResourceLocation local3_1_m42f2f45891c357e9 = arg1_m42f2f45891c357e9.key().location();
            String local4_2_m42f2f45891c357e9 = local3_1_m42f2f45891c357e9.toLanguageKey("biome");
            if (Language.getInstance().has(local4_2_m42f2f45891c357e9)) {
               this.name = Component.translatable(local4_2_m42f2f45891c357e9);
            } else {
               this.name = Component.literal(local3_1_m42f2f45891c357e9.toString());
            }
         }
      }
   }
}
