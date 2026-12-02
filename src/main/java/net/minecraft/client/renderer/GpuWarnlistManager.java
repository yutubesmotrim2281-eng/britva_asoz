package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.blaze3d.platform.GlUtil;

@OnlyIn(Dist.CLIENT)
public class GpuWarnlistManager extends SimplePreparableReloadListener<GpuWarnlistManager.Preparations> {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation GPU_WARNLIST_LOCATION = ResourceLocation.withDefaultNamespace("gpu_warnlist.json");
   private ImmutableMap<String, String> warnings = ImmutableMap.of();
   private boolean showWarning;
   private boolean warningDismissed;
   private boolean skipFabulous;

   public boolean isShowingWarning() {
      return this.showWarning && !this.warningDismissed;
   }

   public void dismissWarning() {
      this.warningDismissed = true;
   }

   protected void apply(GpuWarnlistManager.Preparations var1, ResourceManager var2, ProfilerFiller var3) {
      this.warnings = var1.apply();
   }

   protected GpuWarnlistManager.Preparations prepare(ResourceManager var1, ProfilerFiller var2) {
      ArrayList var3 = Lists.newArrayList();
      ArrayList var4 = Lists.newArrayList();
      ArrayList var5 = Lists.newArrayList();
      JsonObject var6 = parseJson(var1, var2);
      if (var6 != null) {
         try (Zone var7 = var2.zone("compile_regex")) {
            compilePatterns(var6.getAsJsonArray("renderer"), var3);
            compilePatterns(var6.getAsJsonArray("version"), var4);
            compilePatterns(var6.getAsJsonArray("vendor"), var5);
         }
      }

      return new GpuWarnlistManager.Preparations(var3, var4, var5);
   }

   @Nullable
   private static JsonObject parseJson(ResourceManager var0, ProfilerFiller var1) {
      try (
         Zone var3 = var1.zone("parse_json");
         BufferedReader var4 = var0.openAsReader(GPU_WARNLIST_LOCATION);
      ) {
         return JsonParser.parseReader(var4).getAsJsonObject();
      } catch (JsonSyntaxException | IOException var11) {
         LOGGER.warn("Failed to load GPU warnlist");
         return null;
      }
   }

   public boolean isSkippingFabulous() {
      return this.skipFabulous;
   }

   private static void compilePatterns(JsonArray var0, List<Pattern> var1) {
      var0.forEach(var1x -> var1.add(Pattern.compile(var1x.getAsString(), 2)));
   }

   @Nullable
   public String getVendorWarnings() {
      return this.warnings.get("vendor");
   }

   @Nullable
   public String getRendererWarnings() {
      return this.warnings.get("renderer");
   }

   @Nullable
   public String getVersionWarnings() {
      return this.warnings.get("version");
   }

   public boolean willShowWarning() {
      return this.hasWarnings() && !this.warningDismissed;
   }

   public boolean hasWarnings() {
      return !this.warnings.isEmpty();
   }

   public void dismissWarningAndSkipFabulous() {
      this.warningDismissed = true;
      this.skipFabulous = true;
   }

   public void resetWarnings() {
      this.showWarning = false;
      this.warningDismissed = false;
      this.skipFabulous = false;
   }

   @Nullable
   public String getAllWarnings() {
      StringBuilder var1 = new StringBuilder();
      this.warnings.forEach((var1x, var2) -> var1.append(var1x).append(": ").append(var2));
      return var1.length() == 0 ? null : var1.toString();
   }

   public void showWarning() {
      this.showWarning = true;
   }

   @OnlyIn(Dist.CLIENT)
   protected static final class Preparations {
      private final List<Pattern> rendererPatterns;
      private final List<Pattern> versionPatterns;
      private final List<Pattern> vendorPatterns;

      ImmutableMap<String, String> apply() {
         Builder var1 = new Builder();
         String var2 = matchAny(this.rendererPatterns, com.mojang.blaze3d.platform.GlUtil.getRenderer());
         if (!var2.isEmpty()) {
            var1.put("renderer", var2);
         }

         String var3 = matchAny(this.versionPatterns, com.mojang.blaze3d.platform.GlUtil.getOpenGLVersion());
         if (!var3.isEmpty()) {
            var1.put("version", var3);
         }

         String var4 = matchAny(this.vendorPatterns, com.mojang.blaze3d.platform.GlUtil.getVendor());
         if (!var4.isEmpty()) {
            var1.put("vendor", var4);
         }

         return var1.build();
      }

      Preparations(List<Pattern> var1, List<Pattern> var2, List<Pattern> var3) {
         this.rendererPatterns = var1;
         this.versionPatterns = var2;
         this.vendorPatterns = var3;
      }

      private static String matchAny(List<Pattern> var0, String var1) {
         ArrayList var2 = Lists.newArrayList();

         for (Pattern var4 : var0) {
            Matcher var5 = var4.matcher(var1);

            while (var5.find()) {
               var2.add(var5.group());
            }
         }

         return String.join(", ", var2);
      }
   }
}
