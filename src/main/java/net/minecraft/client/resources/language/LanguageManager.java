package net.minecraft.client.resources.language;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.client.resources.metadata.language.LanguageMetadataSection;
import net.minecraft.locale.Language;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class LanguageManager implements ResourceManagerReloadListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final LanguageInfo DEFAULT_LANGUAGE = new LanguageInfo("US", "English", false);
   private Map<String, LanguageInfo> languages = ImmutableMap.of("en_us", DEFAULT_LANGUAGE);
   private String currentCode;
   private final Consumer<ClientLanguage> reloadCallback;

   @Nullable
   public LanguageInfo getLanguage(String arg0_m56d17aed6ecd29cb) {
      return this.languages.get(arg0_m56d17aed6ecd29cb);
   }

   private static Map<String, LanguageInfo> extractLanguages(Stream<PackResources> arg0_md0e5f8ce4eca63fe) {
      Map<String, LanguageInfo> local1_1_md0e5f8ce4eca63fe = Maps.newHashMap();
      arg0_md0e5f8ce4eca63fe.forEach(arg1_mcd9d18a42960a89b -> {
         try {
            LanguageMetadataSection local2_1_mcd9d18a42960a89b = arg1_mcd9d18a42960a89b.getMetadataSection(LanguageMetadataSection.TYPE);
            if (local2_1_mcd9d18a42960a89b != null) {
               local2_1_mcd9d18a42960a89b.languages().forEach(local1_1_md0e5f8ce4eca63fe::putIfAbsent);
            }
         } catch (IOException | RuntimeException local2_4_mcd9d18a42960a89b) {
            LOGGER.warn("Unable to parse language metadata section of resourcepack: {}", arg1_mcd9d18a42960a89b.packId(), local2_4_mcd9d18a42960a89b);
         }
      });
      return ImmutableMap.copyOf(local1_1_md0e5f8ce4eca63fe);
   }

   public String getSelected() {
      return this.currentCode;
   }

   public SortedMap<String, LanguageInfo> getLanguages() {
      return new TreeMap<>(this.languages);
   }

   @Override
   public void onResourceManagerReload(ResourceManager arg0_m8c0c3b92f9b7ff95) {
      this.languages = extractLanguages(arg0_m8c0c3b92f9b7ff95.listPacks());
      List<String> local2_1_m8c0c3b92f9b7ff95 = new ArrayList<>(2);
      boolean local3_2_m8c0c3b92f9b7ff95 = DEFAULT_LANGUAGE.bidirectional();
      local2_1_m8c0c3b92f9b7ff95.add("en_us");
      if (!this.currentCode.equals("en_us")) {
         LanguageInfo local4_3_m8c0c3b92f9b7ff95 = this.languages.get(this.currentCode);
         if (local4_3_m8c0c3b92f9b7ff95 != null) {
            local2_1_m8c0c3b92f9b7ff95.add(this.currentCode);
            local3_2_m8c0c3b92f9b7ff95 = local4_3_m8c0c3b92f9b7ff95.bidirectional();
         }
      }

      ClientLanguage local4_5_m8c0c3b92f9b7ff95 = ClientLanguage.loadFrom(arg0_m8c0c3b92f9b7ff95, local2_1_m8c0c3b92f9b7ff95, local3_2_m8c0c3b92f9b7ff95);
      I18n.setLanguage(local4_5_m8c0c3b92f9b7ff95);
      Language.inject(local4_5_m8c0c3b92f9b7ff95);
      this.reloadCallback.accept(local4_5_m8c0c3b92f9b7ff95);
   }

   public LanguageManager(String arg0_m2b2d5d1b34a02f79, Consumer<ClientLanguage> arg1_m2b2d5d1b34a02f79) {
      this.currentCode = arg0_m2b2d5d1b34a02f79;
      this.reloadCallback = arg1_m2b2d5d1b34a02f79;
   }

   public void setSelected(String arg0_m545c9bbc5b904c93) {
      this.currentCode = arg0_m545c9bbc5b904c93;
   }
}
