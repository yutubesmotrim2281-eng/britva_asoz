package net.minecraft.client.resources.language;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.locale.DeprecatedTranslationsInfo;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class ClientLanguage extends Language {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Map<String, String> storage;
   private final boolean defaultRightToLeft;

   public static ClientLanguage loadFrom(ResourceManager arg0_m6fc08b1f36c26d35, List<String> arg1_m6fc08b1f36c26d35, boolean arg2_m6fc08b1f36c26d35) {
      Map<String, String> local3_1_m6fc08b1f36c26d35 = new HashMap<>();

      for (String local5_3_m6fc08b1f36c26d35 : arg1_m6fc08b1f36c26d35) {
         String local6_4_m6fc08b1f36c26d35 = String.format(Locale.ROOT, "lang/%s.json", local5_3_m6fc08b1f36c26d35);

         for (String local8_6_m6fc08b1f36c26d35 : arg0_m6fc08b1f36c26d35.getNamespaces()) {
            try {
               ResourceLocation local9_7_m6fc08b1f36c26d35 = ResourceLocation.fromNamespaceAndPath(local8_6_m6fc08b1f36c26d35, local6_4_m6fc08b1f36c26d35);
               appendFrom(local5_3_m6fc08b1f36c26d35, arg0_m6fc08b1f36c26d35.getResourceStack(local9_7_m6fc08b1f36c26d35), local3_1_m6fc08b1f36c26d35);
            } catch (Exception local9_10_m6fc08b1f36c26d35) {
               LOGGER.warn("Skipped language file: {}:{} ({})", local8_6_m6fc08b1f36c26d35, local6_4_m6fc08b1f36c26d35, local9_10_m6fc08b1f36c26d35.toString());
            }
         }
      }

      DeprecatedTranslationsInfo.loadFromDefaultResource().applyToMap(local3_1_m6fc08b1f36c26d35);
      return new ClientLanguage(Map.copyOf(local3_1_m6fc08b1f36c26d35), arg2_m6fc08b1f36c26d35);
   }

   @Override
   public boolean has(String arg0_mb7de506055656236) {
      return this.storage.containsKey(arg0_mb7de506055656236);
   }

   private static void appendFrom(String arg0_mb3562822c32e9b2e, List<Resource> arg1_mb3562822c32e9b2e, Map<String, String> arg2_mb3562822c32e9b2e) {
      for (Resource local4_2_mb3562822c32e9b2e : arg1_mb3562822c32e9b2e) {
         try (InputStream local5_3_mb3562822c32e9b2e = local4_2_mb3562822c32e9b2e.open()) {
            Language.loadFromJson(local5_3_mb3562822c32e9b2e, arg2_mb3562822c32e9b2e::put);
         } catch (IOException local5_12_mb3562822c32e9b2e) {
            LOGGER.warn(
               "Failed to load translations for {} from pack {}",
               arg0_mb3562822c32e9b2e,
               local4_2_mb3562822c32e9b2e.sourcePackId(),
               local5_12_mb3562822c32e9b2e
            );
         }
      }
   }

   private ClientLanguage(Map<String, String> arg0_mabb971fc5d5603f6, boolean arg1_mabb971fc5d5603f6) {
      this.storage = arg0_mabb971fc5d5603f6;
      this.defaultRightToLeft = arg1_mabb971fc5d5603f6;
   }

   @Override
   public boolean isDefaultRightToLeft() {
      return this.defaultRightToLeft;
   }

   @Override
   public String getOrDefault(String arg0_m3b1d094f7b1100e1, String arg1_m3b1d094f7b1100e1) {
      return this.storage.getOrDefault(arg0_m3b1d094f7b1100e1, arg1_m3b1d094f7b1100e1);
   }

   @Override
   public FormattedCharSequence getVisualOrder(FormattedText arg0_md3a67379b137d27c) {
      return FormattedBidiReorder.reorder(arg0_md3a67379b137d27c, this.defaultRightToLeft);
   }
}
