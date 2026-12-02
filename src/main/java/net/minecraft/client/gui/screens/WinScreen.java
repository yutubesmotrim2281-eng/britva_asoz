package net.minecraft.client.gui.screens;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class WinScreen extends Screen {
   private static final ResourceLocation VIGNETTE_LOCATION = ResourceLocation.withDefaultNamespace("textures/misc/credits_vignette.png");
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component SECTION_HEADING = Component.literal("============").withStyle(ChatFormatting.WHITE);
   private static final String NAME_PREFIX = "           ";
   private static final String OBFUSCATE_TOKEN = "" + ChatFormatting.WHITE + ChatFormatting.OBFUSCATED + ChatFormatting.GREEN + ChatFormatting.AQUA;
   private static final float SPEEDUP_FACTOR = 5.0F;
   private static final float SPEEDUP_FACTOR_FAST = 15.0F;
   private static final ResourceLocation END_POEM_LOCATION = ResourceLocation.withDefaultNamespace("texts/end.txt");
   private static final ResourceLocation CREDITS_LOCATION = ResourceLocation.withDefaultNamespace("texts/credits.json");
   private static final ResourceLocation POSTCREDITS_LOCATION = ResourceLocation.withDefaultNamespace("texts/postcredits.txt");
   private final boolean poem;
   private final Runnable onFinished;
   private float scroll;
   private List<FormattedCharSequence> lines;
   private IntSet centeredLines;
   private int totalScrollLength;
   private boolean speedupActive;
   private final IntSet speedupModifiers = new IntOpenHashSet();
   private float scrollSpeed;
   private final float unmodifiedScrollSpeed;
   private int direction;
   private final LogoRenderer logoRenderer = new LogoRenderer(false);

   @Override
   public void removed() {
      this.minecraft.getMusicManager().stopPlaying(Musics.CREDITS);
   }

   @Override
   protected void renderMenuBackground(
      GuiGraphics arg0_mbf876effa4136071, int arg1_mbf876effa4136071, int arg2_mbf876effa4136071, int arg3_mbf876effa4136071, int arg4_mbf876effa4136071
   ) {
      float local6_1_mbf876effa4136071 = this.scroll * 0.5F;
      Screen.renderMenuBackgroundTexture(
         arg0_mbf876effa4136071, Screen.MENU_BACKGROUND, 0, 0, 0.0F, local6_1_mbf876effa4136071, arg3_mbf876effa4136071, arg4_mbf876effa4136071
      );
   }

   private void addEmptyLine() {
      this.lines.add(FormattedCharSequence.EMPTY);
   }

   private float calculateScrollSpeed() {
      return this.speedupActive
         ? this.unmodifiedScrollSpeed * (5.0F + this.speedupModifiers.size() * 15.0F) * this.direction
         : this.unmodifiedScrollSpeed * this.direction;
   }

   public WinScreen(boolean arg0_me4c158d41480b1c5, Runnable arg1_me4c158d41480b1c5) {
      super(GameNarrator.NO_TITLE);
      this.poem = arg0_me4c158d41480b1c5;
      this.onFinished = arg1_me4c158d41480b1c5;
      if (!arg0_me4c158d41480b1c5) {
         this.unmodifiedScrollSpeed = 0.75F;
      } else {
         this.unmodifiedScrollSpeed = 0.5F;
      }

      this.direction = 1;
      this.scrollSpeed = this.unmodifiedScrollSpeed;
   }

   @Override
   protected void init() {
      if (this.lines == null) {
         this.lines = Lists.newArrayList();
         this.centeredLines = new IntOpenHashSet();
         if (this.poem) {
            this.wrapCreditsIO(END_POEM_LOCATION, this::addPoemFile);
         }

         this.wrapCreditsIO(CREDITS_LOCATION, this::addCreditsFile);
         if (this.poem) {
            this.wrapCreditsIO(POSTCREDITS_LOCATION, this::addPoemFile);
         }

         this.totalScrollLength = this.lines.size() * 12;
      }
   }

   private void addCreditsLine(Component arg0_md8ef67353b9d2cfc, boolean arg1_md8ef67353b9d2cfc) {
      if (arg1_md8ef67353b9d2cfc) {
         this.centeredLines.add(this.lines.size());
      }

      this.lines.add(arg0_md8ef67353b9d2cfc.getVisualOrderText());
   }

   private void addPoemFile(Reader arg0_ma72e3ba228fbad94) throws IOException {
      BufferedReader local2_1_ma72e3ba228fbad94 = new BufferedReader(arg0_ma72e3ba228fbad94);
      RandomSource local3_2_ma72e3ba228fbad94 = RandomSource.create(8124371L);

      String local4_3_ma72e3ba228fbad94;
      while ((local4_3_ma72e3ba228fbad94 = local2_1_ma72e3ba228fbad94.readLine()) != null) {
         local4_3_ma72e3ba228fbad94 = local4_3_ma72e3ba228fbad94.replaceAll("PLAYERNAME", this.minecraft.getUser().getName());

         int local5_5_ma72e3ba228fbad94;
         while ((local5_5_ma72e3ba228fbad94 = local4_3_ma72e3ba228fbad94.indexOf(OBFUSCATE_TOKEN)) != -1) {
            String local6_6_ma72e3ba228fbad94 = local4_3_ma72e3ba228fbad94.substring(0, local5_5_ma72e3ba228fbad94);
            String local7_7_ma72e3ba228fbad94 = local4_3_ma72e3ba228fbad94.substring(local5_5_ma72e3ba228fbad94 + OBFUSCATE_TOKEN.length());
            local4_3_ma72e3ba228fbad94 = local6_6_ma72e3ba228fbad94
               + ChatFormatting.WHITE
               + ChatFormatting.OBFUSCATED
               + "XXXXXXXX".substring(0, local3_2_ma72e3ba228fbad94.nextInt(4) + 3)
               + local7_7_ma72e3ba228fbad94;
         }

         this.addPoemLines(local4_3_ma72e3ba228fbad94);
         this.addEmptyLine();
      }

      for (int local5_12_ma72e3ba228fbad94 = 0; local5_12_ma72e3ba228fbad94 < 8; local5_12_ma72e3ba228fbad94++) {
         this.addEmptyLine();
      }
   }

   @Override
   public boolean isPauseScreen() {
      return !this.poem;
   }

   @Override
   public void tick() {
      this.minecraft.getMusicManager().tick();
      this.minecraft.getSoundManager().tick(false);
      float local1_1_m7f8064db9c7bd6dd = this.totalScrollLength + this.height + this.height + 24;
      if (this.scroll > local1_1_m7f8064db9c7bd6dd) {
         this.respawn();
      }
   }

   @Override
   public void render(GuiGraphics arg0_meb741ed4902e56aa, int arg1_meb741ed4902e56aa, int arg2_meb741ed4902e56aa, float arg3_meb741ed4902e56aa) {
      super.render(arg0_meb741ed4902e56aa, arg1_meb741ed4902e56aa, arg2_meb741ed4902e56aa, arg3_meb741ed4902e56aa);
      this.renderVignette(arg0_meb741ed4902e56aa);
      this.scroll = Math.max(0.0F, this.scroll + arg3_meb741ed4902e56aa * this.scrollSpeed);
      int local5_1_meb741ed4902e56aa = this.width / 2 - 128;
      int local6_2_meb741ed4902e56aa = this.height + 50;
      float local7_3_meb741ed4902e56aa = -this.scroll;
      arg0_meb741ed4902e56aa.pose().pushPose();
      arg0_meb741ed4902e56aa.pose().translate(0.0F, local7_3_meb741ed4902e56aa, 0.0F);
      this.logoRenderer.renderLogo(arg0_meb741ed4902e56aa, this.width, 1.0F, local6_2_meb741ed4902e56aa);
      int local8_4_meb741ed4902e56aa = local6_2_meb741ed4902e56aa + 100;

      for (int local9_5_meb741ed4902e56aa = 0; local9_5_meb741ed4902e56aa < this.lines.size(); local9_5_meb741ed4902e56aa++) {
         if (local9_5_meb741ed4902e56aa == this.lines.size() - 1) {
            float local10_6_meb741ed4902e56aa = local8_4_meb741ed4902e56aa + local7_3_meb741ed4902e56aa - (this.height / 2 - 6);
            if (local10_6_meb741ed4902e56aa < 0.0F) {
               arg0_meb741ed4902e56aa.pose().translate(0.0F, -local10_6_meb741ed4902e56aa, 0.0F);
            }
         }

         if (local8_4_meb741ed4902e56aa + local7_3_meb741ed4902e56aa + 12.0F + 8.0F > 0.0F
            && local8_4_meb741ed4902e56aa + local7_3_meb741ed4902e56aa < this.height) {
            FormattedCharSequence local10_8_meb741ed4902e56aa = this.lines.get(local9_5_meb741ed4902e56aa);
            if (this.centeredLines.contains(local9_5_meb741ed4902e56aa)) {
               arg0_meb741ed4902e56aa.drawCenteredString(
                  this.font, local10_8_meb741ed4902e56aa, local5_1_meb741ed4902e56aa + 128, local8_4_meb741ed4902e56aa, -1
               );
            } else {
               arg0_meb741ed4902e56aa.drawString(this.font, local10_8_meb741ed4902e56aa, local5_1_meb741ed4902e56aa, local8_4_meb741ed4902e56aa, -1);
            }
         }

         local8_4_meb741ed4902e56aa += 12;
      }

      arg0_meb741ed4902e56aa.pose().popPose();
   }

   private void renderVignette(GuiGraphics arg0_m84a65605d32345f3) {
      arg0_m84a65605d32345f3.blit(RenderType::vignette, VIGNETTE_LOCATION, 0, 0, 0.0F, 0.0F, this.width, this.height, this.width, this.height);
   }

   @Override
   public void renderBackground(GuiGraphics arg0_md5fd452521577964, int arg1_md5fd452521577964, int arg2_md5fd452521577964, float arg3_md5fd452521577964) {
      if (this.poem) {
         arg0_md5fd452521577964.fillRenderType(RenderType.endPortal(), 0, 0, this.width, this.height, 0);
      } else {
         super.renderBackground(arg0_md5fd452521577964, arg1_md5fd452521577964, arg2_md5fd452521577964, arg3_md5fd452521577964);
      }
   }

   @Override
   public boolean keyReleased(int arg0_m5ccefe85786e3f72, int arg1_m5ccefe85786e3f72, int arg2_m5ccefe85786e3f72) {
      if (arg0_m5ccefe85786e3f72 == 265) {
         this.direction = 1;
      }

      if (arg0_m5ccefe85786e3f72 == 32) {
         this.speedupActive = false;
      } else if (arg0_m5ccefe85786e3f72 == 341 || arg0_m5ccefe85786e3f72 == 345) {
         this.speedupModifiers.remove(arg0_m5ccefe85786e3f72);
      }

      this.scrollSpeed = this.calculateScrollSpeed();
      return super.keyReleased(arg0_m5ccefe85786e3f72, arg1_m5ccefe85786e3f72, arg2_m5ccefe85786e3f72);
   }

   @Override
   public boolean keyPressed(int arg0_mc7936ca49cad85ea, int arg1_mc7936ca49cad85ea, int arg2_mc7936ca49cad85ea) {
      if (arg0_mc7936ca49cad85ea == 265) {
         this.direction = -1;
      } else if (arg0_mc7936ca49cad85ea == 341 || arg0_mc7936ca49cad85ea == 345) {
         this.speedupModifiers.add(arg0_mc7936ca49cad85ea);
      } else if (arg0_mc7936ca49cad85ea == 32) {
         this.speedupActive = true;
      }

      this.scrollSpeed = this.calculateScrollSpeed();
      return super.keyPressed(arg0_mc7936ca49cad85ea, arg1_mc7936ca49cad85ea, arg2_mc7936ca49cad85ea);
   }

   private void addPoemLines(String arg0_m1b1ffca9a8d44229) {
      this.lines.addAll(this.minecraft.font.split(Component.literal(arg0_m1b1ffca9a8d44229), 256));
   }

   private void respawn() {
      this.onFinished.run();
   }

   private void wrapCreditsIO(ResourceLocation arg0_m633f6d02ffe465c6, WinScreen.CreditsReader arg1_m633f6d02ffe465c6) {
      try (Reader local3_1_m633f6d02ffe465c6 = this.minecraft.getResourceManager().openAsReader(arg0_m633f6d02ffe465c6)) {
         arg1_m633f6d02ffe465c6.read(local3_1_m633f6d02ffe465c6);
      } catch (Exception local3_10_m633f6d02ffe465c6) {
         LOGGER.error("Couldn't load credits from file {}", arg0_m633f6d02ffe465c6, local3_10_m633f6d02ffe465c6);
      }
   }

   @Override
   public void onClose() {
      this.respawn();
   }

   private void addCreditsFile(Reader arg0_m619bcfb56be0a1ae) {
      for (JsonElement local3_2_m619bcfb56be0a1ae : GsonHelper.parseArray(arg0_m619bcfb56be0a1ae)) {
         JsonObject local4_3_m619bcfb56be0a1ae = local3_2_m619bcfb56be0a1ae.getAsJsonObject();
         String local5_4_m619bcfb56be0a1ae = local4_3_m619bcfb56be0a1ae.get("section").getAsString();
         this.addCreditsLine(SECTION_HEADING, true);
         this.addCreditsLine(Component.literal(local5_4_m619bcfb56be0a1ae).withStyle(ChatFormatting.YELLOW), true);
         this.addCreditsLine(SECTION_HEADING, true);
         this.addEmptyLine();
         this.addEmptyLine();

         for (JsonElement local7_6_m619bcfb56be0a1ae : local4_3_m619bcfb56be0a1ae.getAsJsonArray("disciplines")) {
            JsonObject local8_7_m619bcfb56be0a1ae = local7_6_m619bcfb56be0a1ae.getAsJsonObject();
            String local9_8_m619bcfb56be0a1ae = local8_7_m619bcfb56be0a1ae.get("discipline").getAsString();
            if (StringUtils.isNotEmpty(local9_8_m619bcfb56be0a1ae)) {
               this.addCreditsLine(Component.literal(local9_8_m619bcfb56be0a1ae).withStyle(ChatFormatting.YELLOW), true);
               this.addEmptyLine();
               this.addEmptyLine();
            }

            for (JsonElement local11_11_m619bcfb56be0a1ae : local8_7_m619bcfb56be0a1ae.getAsJsonArray("titles")) {
               JsonObject local12_12_m619bcfb56be0a1ae = local11_11_m619bcfb56be0a1ae.getAsJsonObject();
               String local13_13_m619bcfb56be0a1ae = local12_12_m619bcfb56be0a1ae.get("title").getAsString();
               JsonArray local14_14_m619bcfb56be0a1ae = local12_12_m619bcfb56be0a1ae.getAsJsonArray("names");
               this.addCreditsLine(Component.literal(local13_13_m619bcfb56be0a1ae).withStyle(ChatFormatting.GRAY), false);

               for (JsonElement local16_16_m619bcfb56be0a1ae : local14_14_m619bcfb56be0a1ae) {
                  String local17_17_m619bcfb56be0a1ae = local16_16_m619bcfb56be0a1ae.getAsString();
                  this.addCreditsLine(Component.literal("           ").append(local17_17_m619bcfb56be0a1ae).withStyle(ChatFormatting.WHITE), false);
               }

               this.addEmptyLine();
               this.addEmptyLine();
            }
         }
      }
   }

   @Override
   public Music getBackgroundMusic() {
      return Musics.CREDITS;
   }

   @OnlyIn(Dist.CLIENT)
   @FunctionalInterface
   interface CreditsReader {
      void read(Reader var1) throws IOException;
   }
}
