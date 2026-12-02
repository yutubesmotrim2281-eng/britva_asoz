package net.minecraft.client.gui.screens.worldselection;

import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.function.ToIntFunction;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.WorldStem;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.util.Mth;
import net.minecraft.util.worldupdate.WorldUpgrader;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.WorldData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class OptimizeWorldScreen extends Screen {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ToIntFunction<ResourceKey<Level>> DIMENSION_COLORS = Util.make(new Reference2IntOpenHashMap<>(), arg0_m0b6806a83d82217f -> {
      arg0_m0b6806a83d82217f.put(Level.OVERWORLD, -13408734);
      arg0_m0b6806a83d82217f.put(Level.NETHER, -10075085);
      arg0_m0b6806a83d82217f.put(Level.END, -8943531);
      arg0_m0b6806a83d82217f.defaultReturnValue(-2236963);
   });
   private final BooleanConsumer callback;
   private final WorldUpgrader upgrader;

   @Override
   protected void init() {
      super.init();
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, arg0_m2d9e80f86fb39430 -> {
         this.upgrader.cancel();
         this.callback.accept(false);
      }).bounds(this.width / 2 - 100, this.height / 4 + 150, 200, 20).build());
   }

   @Override
   public void removed() {
      this.upgrader.cancel();
      this.upgrader.close();
   }

   @Override
   public void onClose() {
      this.callback.accept(false);
   }

   private OptimizeWorldScreen(
      BooleanConsumer arg0_md61190c626b595ab,
      DataFixer arg1_md61190c626b595ab,
      LevelStorageSource.LevelStorageAccess arg2_md61190c626b595ab,
      LevelSettings arg3_md61190c626b595ab,
      boolean arg4_md61190c626b595ab,
      RegistryAccess arg5_md61190c626b595ab
   ) {
      super(Component.translatable("optimizeWorld.title", arg3_md61190c626b595ab.levelName()));
      this.callback = arg0_md61190c626b595ab;
      this.upgrader = new WorldUpgrader(arg2_md61190c626b595ab, arg1_md61190c626b595ab, arg5_md61190c626b595ab, arg4_md61190c626b595ab, false);
   }

   @Override
   public void tick() {
      if (this.upgrader.isFinished()) {
         this.callback.accept(true);
      }
   }

   @Nullable
   public static OptimizeWorldScreen create(
      Minecraft arg0_mbda00376598476e6,
      BooleanConsumer arg1_mbda00376598476e6,
      DataFixer arg2_mbda00376598476e6,
      LevelStorageSource.LevelStorageAccess arg3_mbda00376598476e6,
      boolean arg4_mbda00376598476e6
   ) {
      try {
         WorldOpenFlows local5_1_mbda00376598476e6 = arg0_mbda00376598476e6.createWorldOpenFlows();
         PackRepository local6_2_mbda00376598476e6 = ServerPacksSource.createPackRepository(arg3_mbda00376598476e6);

         try (WorldStem local8_3_mbda00376598476e6 = local5_1_mbda00376598476e6.loadWorldStem(
               arg3_mbda00376598476e6.getDataTag(), false, local6_2_mbda00376598476e6
            )) {
            WorldData local9_4_mbda00376598476e6 = local8_3_mbda00376598476e6.worldData();
            RegistryAccess.Frozen local10_5_mbda00376598476e6 = local8_3_mbda00376598476e6.registries().compositeAccess();
            arg3_mbda00376598476e6.saveDataTag(local10_5_mbda00376598476e6, local9_4_mbda00376598476e6);
            return new OptimizeWorldScreen(
               arg1_mbda00376598476e6,
               arg2_mbda00376598476e6,
               arg3_mbda00376598476e6,
               local9_4_mbda00376598476e6.getLevelSettings(),
               arg4_mbda00376598476e6,
               local10_5_mbda00376598476e6
            );
         }
      } catch (Exception local5_15_mbda00376598476e6) {
         LOGGER.warn("Failed to load datapacks, can't optimize world", local5_15_mbda00376598476e6);
         return null;
      }
   }

   @Override
   public void render(GuiGraphics arg0_m6730ce18ed5c8462, int arg1_m6730ce18ed5c8462, int arg2_m6730ce18ed5c8462, float arg3_m6730ce18ed5c8462) {
      super.render(arg0_m6730ce18ed5c8462, arg1_m6730ce18ed5c8462, arg2_m6730ce18ed5c8462, arg3_m6730ce18ed5c8462);
      arg0_m6730ce18ed5c8462.drawCenteredString(this.font, this.title, this.width / 2, 20, 16777215);
      int local5_1_m6730ce18ed5c8462 = this.width / 2 - 150;
      int local6_2_m6730ce18ed5c8462 = this.width / 2 + 150;
      int local7_3_m6730ce18ed5c8462 = this.height / 4 + 100;
      int local8_4_m6730ce18ed5c8462 = local7_3_m6730ce18ed5c8462 + 10;
      arg0_m6730ce18ed5c8462.drawCenteredString(this.font, this.upgrader.getStatus(), this.width / 2, local7_3_m6730ce18ed5c8462 - 9 - 2, 10526880);
      if (this.upgrader.getTotalChunks() > 0) {
         arg0_m6730ce18ed5c8462.fill(
            local5_1_m6730ce18ed5c8462 - 1, local7_3_m6730ce18ed5c8462 - 1, local6_2_m6730ce18ed5c8462 + 1, local8_4_m6730ce18ed5c8462 + 1, -16777216
         );
         arg0_m6730ce18ed5c8462.drawString(
            this.font, Component.translatable("optimizeWorld.info.converted", this.upgrader.getConverted()), local5_1_m6730ce18ed5c8462, 40, 10526880
         );
         arg0_m6730ce18ed5c8462.drawString(
            this.font, Component.translatable("optimizeWorld.info.skipped", this.upgrader.getSkipped()), local5_1_m6730ce18ed5c8462, 52, 10526880
         );
         arg0_m6730ce18ed5c8462.drawString(
            this.font, Component.translatable("optimizeWorld.info.total", this.upgrader.getTotalChunks()), local5_1_m6730ce18ed5c8462, 64, 10526880
         );
         int local9_5_m6730ce18ed5c8462 = 0;

         for (ResourceKey<Level> local11_7_m6730ce18ed5c8462 : this.upgrader.levels()) {
            int local12_8_m6730ce18ed5c8462 = Mth.floor(
               this.upgrader.dimensionProgress(local11_7_m6730ce18ed5c8462) * (local6_2_m6730ce18ed5c8462 - local5_1_m6730ce18ed5c8462)
            );
            arg0_m6730ce18ed5c8462.fill(
               local5_1_m6730ce18ed5c8462 + local9_5_m6730ce18ed5c8462,
               local7_3_m6730ce18ed5c8462,
               local5_1_m6730ce18ed5c8462 + local9_5_m6730ce18ed5c8462 + local12_8_m6730ce18ed5c8462,
               local8_4_m6730ce18ed5c8462,
               DIMENSION_COLORS.applyAsInt(local11_7_m6730ce18ed5c8462)
            );
            local9_5_m6730ce18ed5c8462 += local12_8_m6730ce18ed5c8462;
         }

         int local10_11_m6730ce18ed5c8462 = this.upgrader.getConverted() + this.upgrader.getSkipped();
         Component local11_12_m6730ce18ed5c8462 = Component.translatable(
            "optimizeWorld.progress.counter", local10_11_m6730ce18ed5c8462, this.upgrader.getTotalChunks()
         );
         Component local12_13_m6730ce18ed5c8462 = Component.translatable("optimizeWorld.progress.percentage", Mth.floor(this.upgrader.getProgress() * 100.0F));
         arg0_m6730ce18ed5c8462.drawCenteredString(this.font, local11_12_m6730ce18ed5c8462, this.width / 2, local7_3_m6730ce18ed5c8462 + 18 + 2, 10526880);
         arg0_m6730ce18ed5c8462.drawCenteredString(
            this.font,
            local12_13_m6730ce18ed5c8462,
            this.width / 2,
            local7_3_m6730ce18ed5c8462 + (local8_4_m6730ce18ed5c8462 - local7_3_m6730ce18ed5c8462) / 2 - 4,
            10526880
         );
      }
   }
}
