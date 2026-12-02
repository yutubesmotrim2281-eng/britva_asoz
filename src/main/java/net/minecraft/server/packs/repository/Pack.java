package net.minecraft.server.packs.repository;

import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.FeatureFlagsMetadataSection;
import net.minecraft.server.packs.OverlayMetadataSection;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.flag.FeatureFlagSet;
import org.slf4j.Logger;

public class Pack {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final PackLocationInfo location;
   private final Pack.ResourcesSupplier resources;
   private final Pack.Metadata metadata;
   private final PackSelectionConfig selectionConfig;

   @Override
   public int hashCode() {
      return this.location.hashCode();
   }

   public Pack.Position getDefaultPosition() {
      return this.selectionConfig.defaultPosition();
   }

   private static InclusiveRange<Integer> getDeclaredPackVersions(String arg0_m5b1c195a0ca39b61, PackMetadataSection arg1_m5b1c195a0ca39b61) {
      int local2_1_m5b1c195a0ca39b61 = arg1_m5b1c195a0ca39b61.packFormat();
      if (arg1_m5b1c195a0ca39b61.supportedFormats().isEmpty()) {
         return new InclusiveRange<>(local2_1_m5b1c195a0ca39b61);
      } else {
         InclusiveRange<Integer> local3_3_m5b1c195a0ca39b61 = arg1_m5b1c195a0ca39b61.supportedFormats().get();
         if (!local3_3_m5b1c195a0ca39b61.isValueInRange(local2_1_m5b1c195a0ca39b61)) {
            LOGGER.warn(
               "Pack {} declared support for versions {} but declared main format is {}, defaulting to {}",
               arg0_m5b1c195a0ca39b61,
               local3_3_m5b1c195a0ca39b61,
               local2_1_m5b1c195a0ca39b61,
               local2_1_m5b1c195a0ca39b61
            );
            return new InclusiveRange<>(local2_1_m5b1c195a0ca39b61);
         } else {
            return local3_3_m5b1c195a0ca39b61;
         }
      }
   }

   public Component getChatLink(boolean arg0_mf166c2ce024e86cb) {
      return this.location.createChatLink(arg0_mf166c2ce024e86cb, this.metadata.description);
   }

   public PackSource getPackSource() {
      return this.location.source();
   }

   public FeatureFlagSet getRequestedFeatures() {
      return this.metadata.requestedFeatures();
   }

   public PackLocationInfo location() {
      return this.location;
   }

   public Component getTitle() {
      return this.location.title();
   }

   public Pack(
      PackLocationInfo arg0_ma1d2d9b35610b2a2,
      Pack.ResourcesSupplier arg1_ma1d2d9b35610b2a2,
      Pack.Metadata arg2_ma1d2d9b35610b2a2,
      PackSelectionConfig arg3_ma1d2d9b35610b2a2
   ) {
      this.location = arg0_ma1d2d9b35610b2a2;
      this.resources = arg1_ma1d2d9b35610b2a2;
      this.metadata = arg2_ma1d2d9b35610b2a2;
      this.selectionConfig = arg3_ma1d2d9b35610b2a2;
   }

   @Nullable
   public static Pack readMetaAndCreate(
      PackLocationInfo arg0_m5da9afb67661e870,
      Pack.ResourcesSupplier arg1_m5da9afb67661e870,
      PackType arg2_m5da9afb67661e870,
      PackSelectionConfig arg3_m5da9afb67661e870
   ) {
      int local4_1_m5da9afb67661e870 = SharedConstants.getCurrentVersion().getPackVersion(arg2_m5da9afb67661e870);
      Pack.Metadata local5_2_m5da9afb67661e870 = readPackMetadata(arg0_m5da9afb67661e870, arg1_m5da9afb67661e870, local4_1_m5da9afb67661e870);
      return local5_2_m5da9afb67661e870 != null
         ? new Pack(arg0_m5da9afb67661e870, arg1_m5da9afb67661e870, local5_2_m5da9afb67661e870, arg3_m5da9afb67661e870)
         : null;
   }

   public PackSelectionConfig selectionConfig() {
      return this.selectionConfig;
   }

   public Component getDescription() {
      return this.metadata.description();
   }

   public PackCompatibility getCompatibility() {
      return this.metadata.compatibility();
   }

   public String getId() {
      return this.location.id();
   }

   @Override
   public boolean equals(Object arg0_mfeb51224ff1df2ae) {
      if (this == arg0_mfeb51224ff1df2ae) {
         return true;
      } else {
         return arg0_mfeb51224ff1df2ae instanceof Pack local2_2_mfeb51224ff1df2ae ? this.location.equals(local2_2_mfeb51224ff1df2ae.location) : false;
      }
   }

   public boolean isRequired() {
      return this.selectionConfig.required();
   }

   public PackResources open() {
      return this.resources.openFull(this.location, this.metadata);
   }

   public boolean isFixedPosition() {
      return this.selectionConfig.fixedPosition();
   }

   @Nullable
   public static Pack.Metadata readPackMetadata(
      PackLocationInfo arg0_m0bdf6e5a68e25110, Pack.ResourcesSupplier arg1_m0bdf6e5a68e25110, int arg2_m0bdf6e5a68e25110
   ) {
      try (PackResources local4_1_m0bdf6e5a68e25110 = arg1_m0bdf6e5a68e25110.openPrimary(arg0_m0bdf6e5a68e25110)) {
         PackMetadataSection local5_2_m0bdf6e5a68e25110 = local4_1_m0bdf6e5a68e25110.getMetadataSection(PackMetadataSection.TYPE);
         if (local5_2_m0bdf6e5a68e25110 == null) {
            LOGGER.warn("Missing metadata in pack {}", arg0_m0bdf6e5a68e25110.id());
            return null;
         } else {
            FeatureFlagsMetadataSection local6_6_m0bdf6e5a68e25110 = local4_1_m0bdf6e5a68e25110.getMetadataSection(FeatureFlagsMetadataSection.TYPE);
            FeatureFlagSet local7_9_m0bdf6e5a68e25110 = local6_6_m0bdf6e5a68e25110 != null ? local6_6_m0bdf6e5a68e25110.flags() : FeatureFlagSet.of();
            InclusiveRange<Integer> local8_10_m0bdf6e5a68e25110 = getDeclaredPackVersions(arg0_m0bdf6e5a68e25110.id(), local5_2_m0bdf6e5a68e25110);
            PackCompatibility local9_11_m0bdf6e5a68e25110 = PackCompatibility.forVersion(local8_10_m0bdf6e5a68e25110, arg2_m0bdf6e5a68e25110);
            OverlayMetadataSection local10_12_m0bdf6e5a68e25110 = local4_1_m0bdf6e5a68e25110.getMetadataSection(OverlayMetadataSection.TYPE);
            List<String> local11_15_m0bdf6e5a68e25110 = local10_12_m0bdf6e5a68e25110 != null
               ? local10_12_m0bdf6e5a68e25110.overlaysForVersion(arg2_m0bdf6e5a68e25110)
               : List.of();
            return new Pack.Metadata(
               local5_2_m0bdf6e5a68e25110.description(), local9_11_m0bdf6e5a68e25110, local7_9_m0bdf6e5a68e25110, local11_15_m0bdf6e5a68e25110
            );
         }
      } catch (Exception local3_25_m0bdf6e5a68e25110) {
         LOGGER.warn("Failed to read pack {} metadata", arg0_m0bdf6e5a68e25110.id(), local3_25_m0bdf6e5a68e25110);
         return null;
      }
   }

   public record Metadata(Component description, PackCompatibility compatibility, FeatureFlagSet requestedFeatures, List<String> overlays) {
   }

   public enum Position {
      TOP,
      BOTTOM;

      public <T> int insert(
         List<T> arg0_mc32bef8a066b39d5, T arg1_mc32bef8a066b39d5, Function<T, PackSelectionConfig> arg2_mc32bef8a066b39d5, boolean arg3_mc32bef8a066b39d5
      ) {
         Pack.Position local5_3_mc32bef8a066b39d5 = arg3_mc32bef8a066b39d5 ? this.opposite() : this;
         if (local5_3_mc32bef8a066b39d5 == BOTTOM) {
            int local6_4_mc32bef8a066b39d5;
            for (local6_4_mc32bef8a066b39d5 = 0; local6_4_mc32bef8a066b39d5 < arg0_mc32bef8a066b39d5.size(); local6_4_mc32bef8a066b39d5++) {
               PackSelectionConfig local7_5_mc32bef8a066b39d5 = arg2_mc32bef8a066b39d5.apply(arg0_mc32bef8a066b39d5.get(local6_4_mc32bef8a066b39d5));
               if (!local7_5_mc32bef8a066b39d5.fixedPosition() || local7_5_mc32bef8a066b39d5.defaultPosition() != this) {
                  break;
               }
            }

            arg0_mc32bef8a066b39d5.add(local6_4_mc32bef8a066b39d5, arg1_mc32bef8a066b39d5);
            return local6_4_mc32bef8a066b39d5;
         } else {
            int local6_9_mc32bef8a066b39d5;
            for (local6_9_mc32bef8a066b39d5 = arg0_mc32bef8a066b39d5.size() - 1; local6_9_mc32bef8a066b39d5 >= 0; local6_9_mc32bef8a066b39d5--) {
               PackSelectionConfig local7_10_mc32bef8a066b39d5 = arg2_mc32bef8a066b39d5.apply(arg0_mc32bef8a066b39d5.get(local6_9_mc32bef8a066b39d5));
               if (!local7_10_mc32bef8a066b39d5.fixedPosition() || local7_10_mc32bef8a066b39d5.defaultPosition() != this) {
                  break;
               }
            }

            arg0_mc32bef8a066b39d5.add(local6_9_mc32bef8a066b39d5 + 1, arg1_mc32bef8a066b39d5);
            return local6_9_mc32bef8a066b39d5 + 1;
         }
      }

      public Pack.Position opposite() {
         return this == TOP ? BOTTOM : TOP;
      }
   }

   public interface ResourcesSupplier {
      PackResources openFull(PackLocationInfo var1, Pack.Metadata var2);

      PackResources openPrimary(PackLocationInfo var1);
   }
}
