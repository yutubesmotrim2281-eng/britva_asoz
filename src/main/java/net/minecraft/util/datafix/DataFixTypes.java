package net.minecraft.util.datafix;

import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.datafix.fixes.References;

public enum DataFixTypes {
   LEVEL(References.LEVEL),
   PLAYER(References.PLAYER),
   CHUNK(References.CHUNK),
   HOTBAR(References.HOTBAR),
   OPTIONS(References.OPTIONS),
   STRUCTURE(References.STRUCTURE),
   STATS(References.STATS),
   SAVED_DATA_COMMAND_STORAGE(References.SAVED_DATA_COMMAND_STORAGE),
   SAVED_DATA_FORCED_CHUNKS(References.SAVED_DATA_FORCED_CHUNKS),
   SAVED_DATA_MAP_DATA(References.SAVED_DATA_MAP_DATA),
   SAVED_DATA_MAP_INDEX(References.SAVED_DATA_MAP_INDEX),
   SAVED_DATA_RAIDS(References.SAVED_DATA_RAIDS),
   SAVED_DATA_RANDOM_SEQUENCES(References.SAVED_DATA_RANDOM_SEQUENCES),
   SAVED_DATA_SCOREBOARD(References.SAVED_DATA_SCOREBOARD),
   SAVED_DATA_STRUCTURE_FEATURE_INDICES(References.SAVED_DATA_STRUCTURE_FEATURE_INDICES),
   ADVANCEMENTS(References.ADVANCEMENTS),
   POI_CHUNK(References.POI_CHUNK),
   WORLD_GEN_SETTINGS(References.WORLD_GEN_SETTINGS),
   ENTITY_CHUNK(References.ENTITY_CHUNK);

   public static final Set<TypeReference> TYPES_FOR_LEVEL_LIST;
   private final TypeReference type;

   DataFixTypes(TypeReference arg2_mf4f39a78ddef97fb) {
      this.type = arg2_mf4f39a78ddef97fb;
   }

   static int currentVersion() {
      return SharedConstants.getCurrentVersion().getDataVersion().getVersion();
   }

   public <A> Codec<A> wrapCodec(final Codec<A> arg0_m7d70c280902db2c0, final DataFixer arg1_m7d70c280902db2c0, final int arg2_m7d70c280902db2c0) {
      return new Codec<A>() {
         @Override
         public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> arg0_ma345556f345bd4f6, T arg1_ma345556f345bd4f6) {
            int local3_1_ma345556f345bd4f6 = arg0_ma345556f345bd4f6.get(arg1_ma345556f345bd4f6, "DataVersion")
               .flatMap(arg0_ma345556f345bd4f6::getNumberValue)
               .map(Number::intValue)
               .result()
               .orElse(arg2_m7d70c280902db2c0);
            Dynamic<T> local4_2_ma345556f345bd4f6 = new Dynamic<>(arg0_ma345556f345bd4f6, arg0_ma345556f345bd4f6.remove(arg1_ma345556f345bd4f6, "DataVersion"));
            Dynamic<T> local5_3_ma345556f345bd4f6 = DataFixTypes.this.updateToCurrentVersion(
               arg1_m7d70c280902db2c0, local4_2_ma345556f345bd4f6, local3_1_ma345556f345bd4f6
            );
            return arg0_m7d70c280902db2c0.decode(local5_3_ma345556f345bd4f6);
         }

         @Override
         public <T> DataResult<T> encode(A arg0_m5b13eaa910d0c99a, DynamicOps<T> arg1_m5b13eaa910d0c99a, T arg2_m5b13eaa910d0c99a) {
            return arg0_m7d70c280902db2c0.encode(arg0_m5b13eaa910d0c99a, arg1_m5b13eaa910d0c99a, arg2_m5b13eaa910d0c99a)
               .flatMap(
                  arg1_mf5b4aad96b9dcf3c -> arg1_m5b13eaa910d0c99a.mergeToMap(
                     (T)arg1_mf5b4aad96b9dcf3c,
                     arg1_m5b13eaa910d0c99a.createString("DataVersion"),
                     arg1_m5b13eaa910d0c99a.createInt(DataFixTypes.currentVersion())
                  )
               );
         }
      };
   }

   public <T> Dynamic<T> update(DataFixer arg0_m515baaaf9f2cebb1, Dynamic<T> arg1_m515baaaf9f2cebb1, int arg2_m515baaaf9f2cebb1, int arg3_m515baaaf9f2cebb1) {
      return arg0_m515baaaf9f2cebb1.update(this.type, arg1_m515baaaf9f2cebb1, arg2_m515baaaf9f2cebb1, arg3_m515baaaf9f2cebb1);
   }

   public <T> Dynamic<T> updateToCurrentVersion(DataFixer arg0_md4be342559e80bba, Dynamic<T> arg1_md4be342559e80bba, int arg2_md4be342559e80bba) {
      return this.update(arg0_md4be342559e80bba, arg1_md4be342559e80bba, arg2_md4be342559e80bba, currentVersion());
   }

   public CompoundTag update(DataFixer arg0_m4121dd81166b8115, CompoundTag arg1_m4121dd81166b8115, int arg2_m4121dd81166b8115, int arg3_m4121dd81166b8115) {
      return (CompoundTag)this.update(
            arg0_m4121dd81166b8115, new Dynamic<>(NbtOps.INSTANCE, arg1_m4121dd81166b8115), arg2_m4121dd81166b8115, arg3_m4121dd81166b8115
         )
         .getValue();
   }

   public CompoundTag updateToCurrentVersion(DataFixer arg0_m8913f0d4b52a69d4, CompoundTag arg1_m8913f0d4b52a69d4, int arg2_m8913f0d4b52a69d4) {
      return this.update(arg0_m8913f0d4b52a69d4, arg1_m8913f0d4b52a69d4, arg2_m8913f0d4b52a69d4, currentVersion());
   }

   static {
      TYPES_FOR_LEVEL_LIST = Set.of(LEVEL.type);
   }
}
