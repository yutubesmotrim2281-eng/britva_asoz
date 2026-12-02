package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

public class ExplorationMapFunction extends LootItemConditionalFunction {
   public static final TagKey<Structure> DEFAULT_DESTINATION = StructureTags.ON_TREASURE_MAPS;
   public static final Holder<MapDecorationType> DEFAULT_DECORATION = MapDecorationTypes.WOODLAND_MANSION;
   public static final byte DEFAULT_ZOOM = 2;
   public static final int DEFAULT_SEARCH_RADIUS = 50;
   public static final boolean DEFAULT_SKIP_EXISTING = true;
   public static final MapCodec<ExplorationMapFunction> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mcea2100907fb19f5 -> commonFields(arg0_mcea2100907fb19f5)
         .and(
            arg0_mcea2100907fb19f5.group(
               TagKey.codec(Registries.STRUCTURE)
                  .optionalFieldOf("destination", DEFAULT_DESTINATION)
                  .forGetter(arg0_m94bd993a2efc7cd7 -> arg0_m94bd993a2efc7cd7.destination),
               MapDecorationType.CODEC
                  .optionalFieldOf("decoration", DEFAULT_DECORATION)
                  .forGetter(arg0_m124197f45dd305fb -> arg0_m124197f45dd305fb.mapDecoration),
               Codec.BYTE.optionalFieldOf("zoom", (byte)2).forGetter(arg0_m2ab04c92ca83dc37 -> arg0_m2ab04c92ca83dc37.zoom),
               Codec.INT.optionalFieldOf("search_radius", 50).forGetter(arg0_mefdeb0c739cd222f -> arg0_mefdeb0c739cd222f.searchRadius),
               Codec.BOOL.optionalFieldOf("skip_existing_chunks", true).forGetter(arg0_m8dd1b7842fd8dc09 -> arg0_m8dd1b7842fd8dc09.skipKnownStructures)
            )
         )
         .apply(arg0_mcea2100907fb19f5, ExplorationMapFunction::new)
   );
   private final TagKey<Structure> destination;
   private final Holder<MapDecorationType> mapDecoration;
   private final byte zoom;
   private final int searchRadius;
   private final boolean skipKnownStructures;

   @Override
   public ItemStack run(ItemStack arg0_m995ddf4fdd4c9219, LootContext arg1_m995ddf4fdd4c9219) {
      if (!arg0_m995ddf4fdd4c9219.is(Items.MAP)) {
         return arg0_m995ddf4fdd4c9219;
      }

      Vec3 local3_2_m995ddf4fdd4c9219 = arg1_m995ddf4fdd4c9219.getOptionalParameter(LootContextParams.ORIGIN);
      if (local3_2_m995ddf4fdd4c9219 != null) {
         ServerLevel local4_3_m995ddf4fdd4c9219 = arg1_m995ddf4fdd4c9219.getLevel();
         BlockPos local5_4_m995ddf4fdd4c9219 = local4_3_m995ddf4fdd4c9219.findNearestMapStructure(
            this.destination, BlockPos.containing(local3_2_m995ddf4fdd4c9219), this.searchRadius, this.skipKnownStructures
         );
         if (local5_4_m995ddf4fdd4c9219 != null) {
            ItemStack local6_5_m995ddf4fdd4c9219 = MapItem.create(
               local4_3_m995ddf4fdd4c9219, local5_4_m995ddf4fdd4c9219.getX(), local5_4_m995ddf4fdd4c9219.getZ(), this.zoom, true, true
            );
            MapItem.renderBiomePreviewMap(local4_3_m995ddf4fdd4c9219, local6_5_m995ddf4fdd4c9219);
            MapItemSavedData.addTargetDecoration(local6_5_m995ddf4fdd4c9219, local5_4_m995ddf4fdd4c9219, "+", this.mapDecoration);
            return local6_5_m995ddf4fdd4c9219;
         }
      }

      return arg0_m995ddf4fdd4c9219;
   }

   ExplorationMapFunction(
      List<LootItemCondition> arg0_m7cbb1725663f690f,
      TagKey<Structure> arg1_m7cbb1725663f690f,
      Holder<MapDecorationType> arg2_m7cbb1725663f690f,
      byte arg3_m7cbb1725663f690f,
      int arg4_m7cbb1725663f690f,
      boolean arg5_m7cbb1725663f690f
   ) {
      super(arg0_m7cbb1725663f690f);
      this.destination = arg1_m7cbb1725663f690f;
      this.mapDecoration = arg2_m7cbb1725663f690f;
      this.zoom = arg3_m7cbb1725663f690f;
      this.searchRadius = arg4_m7cbb1725663f690f;
      this.skipKnownStructures = arg5_m7cbb1725663f690f;
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return Set.of(LootContextParams.ORIGIN);
   }

   public static ExplorationMapFunction.Builder makeExplorationMap() {
      return new ExplorationMapFunction.Builder();
   }

   @Override
   public LootItemFunctionType<ExplorationMapFunction> getType() {
      return LootItemFunctions.EXPLORATION_MAP;
   }

   public static class Builder extends LootItemConditionalFunction.Builder<ExplorationMapFunction.Builder> {
      private TagKey<Structure> destination = ExplorationMapFunction.DEFAULT_DESTINATION;
      private Holder<MapDecorationType> mapDecoration = ExplorationMapFunction.DEFAULT_DECORATION;
      private byte zoom = 2;
      private int searchRadius = 50;
      private boolean skipKnownStructures = true;

      public ExplorationMapFunction.Builder setZoom(byte arg0_mc7cc193bcc4b39fe) {
         this.zoom = arg0_mc7cc193bcc4b39fe;
         return this;
      }

      public ExplorationMapFunction.Builder setMapDecoration(Holder<MapDecorationType> arg0_m5785c93f7b78f6c2) {
         this.mapDecoration = arg0_m5785c93f7b78f6c2;
         return this;
      }

      public ExplorationMapFunction.Builder setSkipKnownStructures(boolean arg0_mfa1c86723ea30a0d) {
         this.skipKnownStructures = arg0_mfa1c86723ea30a0d;
         return this;
      }

      public ExplorationMapFunction.Builder setDestination(TagKey<Structure> arg0_m8a950c6a70991a4f) {
         this.destination = arg0_m8a950c6a70991a4f;
         return this;
      }

      public ExplorationMapFunction.Builder setSearchRadius(int arg0_mf804855cef30f11b) {
         this.searchRadius = arg0_mf804855cef30f11b;
         return this;
      }

      @Override
      public LootItemFunction build() {
         return new ExplorationMapFunction(this.getConditions(), this.destination, this.mapDecoration, this.zoom, this.searchRadius, this.skipKnownStructures);
      }

      protected ExplorationMapFunction.Builder getThis() {
         return this;
      }
   }
}
