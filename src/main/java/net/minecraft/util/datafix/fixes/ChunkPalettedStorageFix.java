package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.datafix.PackedBitStorage;
import org.slf4j.Logger;

public class ChunkPalettedStorageFix extends DataFix {
   private static final int NORTH_WEST_MASK = 128;
   private static final int WEST_MASK = 64;
   private static final int SOUTH_WEST_MASK = 32;
   private static final int SOUTH_MASK = 16;
   private static final int SOUTH_EAST_MASK = 8;
   private static final int EAST_MASK = 4;
   private static final int NORTH_EAST_MASK = 2;
   private static final int NORTH_MASK = 1;
   static final Logger LOGGER = LogUtils.getLogger();
   private static final int SIZE = 4096;

   public static String getProperty(Dynamic<?> arg0_mcdb29358cd729699, String arg1_mcdb29358cd729699) {
      return arg0_mcdb29358cd729699.get("Properties").get(arg1_mcdb29358cd729699).asString("");
   }

   public static int getSideMask(boolean arg0_m643035bbb73e0038, boolean arg1_m643035bbb73e0038, boolean arg2_m643035bbb73e0038, boolean arg3_m643035bbb73e0038) {
      int local4_1_m643035bbb73e0038 = 0;
      if (arg2_m643035bbb73e0038) {
         if (arg1_m643035bbb73e0038) {
            local4_1_m643035bbb73e0038 |= 2;
         } else if (arg0_m643035bbb73e0038) {
            local4_1_m643035bbb73e0038 |= 128;
         } else {
            local4_1_m643035bbb73e0038 |= 1;
         }
      } else if (arg3_m643035bbb73e0038) {
         if (arg0_m643035bbb73e0038) {
            local4_1_m643035bbb73e0038 |= 32;
         } else if (arg1_m643035bbb73e0038) {
            local4_1_m643035bbb73e0038 |= 8;
         } else {
            local4_1_m643035bbb73e0038 |= 16;
         }
      } else if (arg1_m643035bbb73e0038) {
         local4_1_m643035bbb73e0038 |= 4;
      } else if (arg0_m643035bbb73e0038) {
         local4_1_m643035bbb73e0038 |= 64;
      }

      return local4_1_m643035bbb73e0038;
   }

   public static String getName(Dynamic<?> arg0_m4b41723dd190c737) {
      return arg0_m4b41723dd190c737.get("Name").asString("");
   }

   public static int idFor(CrudeIncrementalIntIdentityHashBiMap<Dynamic<?>> arg0_mf680d9d103032f48, Dynamic<?> arg1_mf680d9d103032f48) {
      int local2_1_mf680d9d103032f48 = arg0_mf680d9d103032f48.getId(arg1_mf680d9d103032f48);
      if (local2_1_mf680d9d103032f48 == -1) {
         local2_1_mf680d9d103032f48 = arg0_mf680d9d103032f48.add(arg1_mf680d9d103032f48);
      }

      return local2_1_mf680d9d103032f48;
   }

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m7293afbba212d207 = this.getInputSchema().getType(References.CHUNK);
      Type<?> local2_2_m7293afbba212d207 = this.getOutputSchema().getType(References.CHUNK);
      return this.writeFixAndRead("ChunkPalettedStorageFix", local1_1_m7293afbba212d207, local2_2_m7293afbba212d207, this::fix);
   }

   public ChunkPalettedStorageFix(Schema arg0_m7eb74b13b68ff636, boolean arg1_m7eb74b13b68ff636) {
      super(arg0_m7eb74b13b68ff636, arg1_m7eb74b13b68ff636);
   }

   private Dynamic<?> fix(Dynamic<?> arg0_m006bc41e46e730ce) {
      Optional<? extends Dynamic<?>> local2_1_m006bc41e46e730ce = arg0_m006bc41e46e730ce.get("Level").result();
      return local2_1_m006bc41e46e730ce.isPresent() && local2_1_m006bc41e46e730ce.get().get("Sections").asStreamOpt().result().isPresent()
         ? arg0_m006bc41e46e730ce.set("Level", new ChunkPalettedStorageFix.UpgradeChunk((Dynamic<?>)local2_1_m006bc41e46e730ce.get()).write())
         : arg0_m006bc41e46e730ce;
   }

   static class DataLayer {
      private static final int SIZE = 2048;
      private static final int NIBBLE_SIZE = 4;
      private final byte[] data;

      public int get(int arg0_m9c7e3a1ea9dc4d01, int arg1_m9c7e3a1ea9dc4d01, int arg2_m9c7e3a1ea9dc4d01) {
         int local4_1_m9c7e3a1ea9dc4d01 = this.getPosition(arg1_m9c7e3a1ea9dc4d01 << 8 | arg2_m9c7e3a1ea9dc4d01 << 4 | arg0_m9c7e3a1ea9dc4d01);
         return this.isFirst(arg1_m9c7e3a1ea9dc4d01 << 8 | arg2_m9c7e3a1ea9dc4d01 << 4 | arg0_m9c7e3a1ea9dc4d01)
            ? this.data[local4_1_m9c7e3a1ea9dc4d01] & 15
            : this.data[local4_1_m9c7e3a1ea9dc4d01] >> 4 & 15;
      }

      public DataLayer() {
         this.data = new byte[2048];
      }

      public DataLayer(byte[] arg0_mea4db0d0c628b0d7) {
         this.data = arg0_mea4db0d0c628b0d7;
         if (arg0_mea4db0d0c628b0d7.length != 2048) {
            throw new IllegalArgumentException("ChunkNibbleArrays should be 2048 bytes not: " + arg0_mea4db0d0c628b0d7.length);
         }
      }

      private boolean isFirst(int arg0_ma435445020cbbf4f) {
         return (arg0_ma435445020cbbf4f & 1) == 0;
      }

      private int getPosition(int arg0_mf830eb7326ab344b) {
         return arg0_mf830eb7326ab344b >> 1;
      }
   }

   public enum Direction {
      DOWN(ChunkPalettedStorageFix.Direction.AxisDirection.NEGATIVE, ChunkPalettedStorageFix.Direction.Axis.Y),
      UP(ChunkPalettedStorageFix.Direction.AxisDirection.POSITIVE, ChunkPalettedStorageFix.Direction.Axis.Y),
      NORTH(ChunkPalettedStorageFix.Direction.AxisDirection.NEGATIVE, ChunkPalettedStorageFix.Direction.Axis.Z),
      SOUTH(ChunkPalettedStorageFix.Direction.AxisDirection.POSITIVE, ChunkPalettedStorageFix.Direction.Axis.Z),
      WEST(ChunkPalettedStorageFix.Direction.AxisDirection.NEGATIVE, ChunkPalettedStorageFix.Direction.Axis.X),
      EAST(ChunkPalettedStorageFix.Direction.AxisDirection.POSITIVE, ChunkPalettedStorageFix.Direction.Axis.X);

      private final ChunkPalettedStorageFix.Direction.Axis axis;
      private final ChunkPalettedStorageFix.Direction.AxisDirection axisDirection;

      Direction(ChunkPalettedStorageFix.Direction.AxisDirection var3, ChunkPalettedStorageFix.Direction.Axis var4) {
         this.axis = var4;
         this.axisDirection = var3;
      }

      public ChunkPalettedStorageFix.Direction.AxisDirection getAxisDirection() {
         return this.axisDirection;
      }

      public ChunkPalettedStorageFix.Direction.Axis getAxis() {
         return this.axis;
      }

      public enum Axis {
         X,
         Y,
         Z;
      }

      public enum AxisDirection {
         POSITIVE(1),
         NEGATIVE(-1);

         private final int step;

         AxisDirection(int arg2_m5531da3ae7bb4bf4) {
            this.step = arg2_m5531da3ae7bb4bf4;
         }

         public int getStep() {
            return this.step;
         }
      }
   }

   static class MappingConstants {
      static final BitSet VIRTUAL = new BitSet(256);
      static final BitSet FIX = new BitSet(256);
      static final Dynamic<?> PUMPKIN = ExtraDataFixUtils.blockState("minecraft:pumpkin");
      static final Dynamic<?> SNOWY_PODZOL = ExtraDataFixUtils.blockState("minecraft:podzol", Map.of("snowy", "true"));
      static final Dynamic<?> SNOWY_GRASS = ExtraDataFixUtils.blockState("minecraft:grass_block", Map.of("snowy", "true"));
      static final Dynamic<?> SNOWY_MYCELIUM = ExtraDataFixUtils.blockState("minecraft:mycelium", Map.of("snowy", "true"));
      static final Dynamic<?> UPPER_SUNFLOWER = ExtraDataFixUtils.blockState("minecraft:sunflower", Map.of("half", "upper"));
      static final Dynamic<?> UPPER_LILAC = ExtraDataFixUtils.blockState("minecraft:lilac", Map.of("half", "upper"));
      static final Dynamic<?> UPPER_TALL_GRASS = ExtraDataFixUtils.blockState("minecraft:tall_grass", Map.of("half", "upper"));
      static final Dynamic<?> UPPER_LARGE_FERN = ExtraDataFixUtils.blockState("minecraft:large_fern", Map.of("half", "upper"));
      static final Dynamic<?> UPPER_ROSE_BUSH = ExtraDataFixUtils.blockState("minecraft:rose_bush", Map.of("half", "upper"));
      static final Dynamic<?> UPPER_PEONY = ExtraDataFixUtils.blockState("minecraft:peony", Map.of("half", "upper"));
      static final Map<String, Dynamic<?>> FLOWER_POT_MAP = DataFixUtils.make(Maps.newHashMap(), arg0_mfba2dee838f3bb55 -> {
         arg0_mfba2dee838f3bb55.put("minecraft:air0", ExtraDataFixUtils.blockState("minecraft:flower_pot"));
         arg0_mfba2dee838f3bb55.put("minecraft:red_flower0", ExtraDataFixUtils.blockState("minecraft:potted_poppy"));
         arg0_mfba2dee838f3bb55.put("minecraft:red_flower1", ExtraDataFixUtils.blockState("minecraft:potted_blue_orchid"));
         arg0_mfba2dee838f3bb55.put("minecraft:red_flower2", ExtraDataFixUtils.blockState("minecraft:potted_allium"));
         arg0_mfba2dee838f3bb55.put("minecraft:red_flower3", ExtraDataFixUtils.blockState("minecraft:potted_azure_bluet"));
         arg0_mfba2dee838f3bb55.put("minecraft:red_flower4", ExtraDataFixUtils.blockState("minecraft:potted_red_tulip"));
         arg0_mfba2dee838f3bb55.put("minecraft:red_flower5", ExtraDataFixUtils.blockState("minecraft:potted_orange_tulip"));
         arg0_mfba2dee838f3bb55.put("minecraft:red_flower6", ExtraDataFixUtils.blockState("minecraft:potted_white_tulip"));
         arg0_mfba2dee838f3bb55.put("minecraft:red_flower7", ExtraDataFixUtils.blockState("minecraft:potted_pink_tulip"));
         arg0_mfba2dee838f3bb55.put("minecraft:red_flower8", ExtraDataFixUtils.blockState("minecraft:potted_oxeye_daisy"));
         arg0_mfba2dee838f3bb55.put("minecraft:yellow_flower0", ExtraDataFixUtils.blockState("minecraft:potted_dandelion"));
         arg0_mfba2dee838f3bb55.put("minecraft:sapling0", ExtraDataFixUtils.blockState("minecraft:potted_oak_sapling"));
         arg0_mfba2dee838f3bb55.put("minecraft:sapling1", ExtraDataFixUtils.blockState("minecraft:potted_spruce_sapling"));
         arg0_mfba2dee838f3bb55.put("minecraft:sapling2", ExtraDataFixUtils.blockState("minecraft:potted_birch_sapling"));
         arg0_mfba2dee838f3bb55.put("minecraft:sapling3", ExtraDataFixUtils.blockState("minecraft:potted_jungle_sapling"));
         arg0_mfba2dee838f3bb55.put("minecraft:sapling4", ExtraDataFixUtils.blockState("minecraft:potted_acacia_sapling"));
         arg0_mfba2dee838f3bb55.put("minecraft:sapling5", ExtraDataFixUtils.blockState("minecraft:potted_dark_oak_sapling"));
         arg0_mfba2dee838f3bb55.put("minecraft:red_mushroom0", ExtraDataFixUtils.blockState("minecraft:potted_red_mushroom"));
         arg0_mfba2dee838f3bb55.put("minecraft:brown_mushroom0", ExtraDataFixUtils.blockState("minecraft:potted_brown_mushroom"));
         arg0_mfba2dee838f3bb55.put("minecraft:deadbush0", ExtraDataFixUtils.blockState("minecraft:potted_dead_bush"));
         arg0_mfba2dee838f3bb55.put("minecraft:tallgrass2", ExtraDataFixUtils.blockState("minecraft:potted_fern"));
         arg0_mfba2dee838f3bb55.put("minecraft:cactus0", ExtraDataFixUtils.blockState("minecraft:potted_cactus"));
      });
      static final Map<String, Dynamic<?>> SKULL_MAP = DataFixUtils.make(Maps.newHashMap(), arg0_m1ab050f0164fae91 -> {
         mapSkull(arg0_m1ab050f0164fae91, 0, "skeleton", "skull");
         mapSkull(arg0_m1ab050f0164fae91, 1, "wither_skeleton", "skull");
         mapSkull(arg0_m1ab050f0164fae91, 2, "zombie", "head");
         mapSkull(arg0_m1ab050f0164fae91, 3, "player", "head");
         mapSkull(arg0_m1ab050f0164fae91, 4, "creeper", "head");
         mapSkull(arg0_m1ab050f0164fae91, 5, "dragon", "head");
      });
      static final Map<String, Dynamic<?>> DOOR_MAP = DataFixUtils.make(Maps.newHashMap(), arg0_m00b77a65e03c815f -> {
         mapDoor(arg0_m00b77a65e03c815f, "oak_door");
         mapDoor(arg0_m00b77a65e03c815f, "iron_door");
         mapDoor(arg0_m00b77a65e03c815f, "spruce_door");
         mapDoor(arg0_m00b77a65e03c815f, "birch_door");
         mapDoor(arg0_m00b77a65e03c815f, "jungle_door");
         mapDoor(arg0_m00b77a65e03c815f, "acacia_door");
         mapDoor(arg0_m00b77a65e03c815f, "dark_oak_door");
      });
      static final Map<String, Dynamic<?>> NOTE_BLOCK_MAP = DataFixUtils.make(
         Maps.newHashMap(),
         arg0_m70aebd1c1a2a814d -> {
            for (int local1_1_m70aebd1c1a2a814d = 0; local1_1_m70aebd1c1a2a814d < 26; local1_1_m70aebd1c1a2a814d++) {
               arg0_m70aebd1c1a2a814d.put(
                  "true" + local1_1_m70aebd1c1a2a814d,
                  ExtraDataFixUtils.blockState("minecraft:note_block", Map.of("powered", "true", "note", String.valueOf(local1_1_m70aebd1c1a2a814d)))
               );
               arg0_m70aebd1c1a2a814d.put(
                  "false" + local1_1_m70aebd1c1a2a814d,
                  ExtraDataFixUtils.blockState("minecraft:note_block", Map.of("powered", "false", "note", String.valueOf(local1_1_m70aebd1c1a2a814d)))
               );
            }
         }
      );
      private static final Int2ObjectMap<String> DYE_COLOR_MAP = DataFixUtils.make(new Int2ObjectOpenHashMap<>(), arg0_ma2acc9ae5b0ad83b -> {
         arg0_ma2acc9ae5b0ad83b.put(0, "white");
         arg0_ma2acc9ae5b0ad83b.put(1, "orange");
         arg0_ma2acc9ae5b0ad83b.put(2, "magenta");
         arg0_ma2acc9ae5b0ad83b.put(3, "light_blue");
         arg0_ma2acc9ae5b0ad83b.put(4, "yellow");
         arg0_ma2acc9ae5b0ad83b.put(5, "lime");
         arg0_ma2acc9ae5b0ad83b.put(6, "pink");
         arg0_ma2acc9ae5b0ad83b.put(7, "gray");
         arg0_ma2acc9ae5b0ad83b.put(8, "light_gray");
         arg0_ma2acc9ae5b0ad83b.put(9, "cyan");
         arg0_ma2acc9ae5b0ad83b.put(10, "purple");
         arg0_ma2acc9ae5b0ad83b.put(11, "blue");
         arg0_ma2acc9ae5b0ad83b.put(12, "brown");
         arg0_ma2acc9ae5b0ad83b.put(13, "green");
         arg0_ma2acc9ae5b0ad83b.put(14, "red");
         arg0_ma2acc9ae5b0ad83b.put(15, "black");
      });
      static final Map<String, Dynamic<?>> BED_BLOCK_MAP = DataFixUtils.make(Maps.newHashMap(), arg0_m5b6afdc00e3d0101 -> {
         for (Entry<String> local2_2_m5b6afdc00e3d0101 : DYE_COLOR_MAP.int2ObjectEntrySet()) {
            if (!Objects.equals(local2_2_m5b6afdc00e3d0101.getValue(), "red")) {
               addBeds(arg0_m5b6afdc00e3d0101, local2_2_m5b6afdc00e3d0101.getIntKey(), local2_2_m5b6afdc00e3d0101.getValue());
            }
         }
      });
      static final Map<String, Dynamic<?>> BANNER_BLOCK_MAP = DataFixUtils.make(Maps.newHashMap(), arg0_m1a6cfac6871c64df -> {
         for (Entry<String> local2_2_m1a6cfac6871c64df : DYE_COLOR_MAP.int2ObjectEntrySet()) {
            if (!Objects.equals(local2_2_m1a6cfac6871c64df.getValue(), "white")) {
               addBanners(arg0_m1a6cfac6871c64df, 15 - local2_2_m1a6cfac6871c64df.getIntKey(), local2_2_m1a6cfac6871c64df.getValue());
            }
         }
      });
      static final Dynamic<?> AIR = ExtraDataFixUtils.blockState("minecraft:air");

      private static void mapDoor(Map<String, Dynamic<?>> arg0_m3ceab1ef5f5df52f, String arg1_m3ceab1ef5f5df52f) {
         String local2_1_m3ceab1ef5f5df52f = "minecraft:" + arg1_m3ceab1ef5f5df52f;
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastlowerleftfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastlowerleftfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastlowerlefttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastlowerlefttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastlowerrightfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastlowerrightfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastlowerrighttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastlowerrighttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastupperleftfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastupperleftfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastupperlefttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastupperlefttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastupperrightfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastupperrightfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastupperrighttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "eastupperrighttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northlowerleftfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northlowerleftfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northlowerlefttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northlowerlefttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northlowerrightfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northlowerrightfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northlowerrighttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northlowerrighttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northupperleftfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northupperleftfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northupperlefttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northupperlefttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northupperrightfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northupperrightfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northupperrighttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "northupperrighttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southlowerleftfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southlowerleftfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southlowerlefttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southlowerlefttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southlowerrightfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southlowerrightfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southlowerrighttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southlowerrighttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southupperleftfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southupperleftfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southupperlefttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southupperlefttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southupperrightfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southupperrightfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southupperrighttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "southupperrighttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westlowerleftfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westlowerleftfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westlowerlefttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westlowerlefttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westlowerrightfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westlowerrightfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westlowerrighttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westlowerrighttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westupperleftfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westupperleftfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westupperlefttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westupperlefttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "true", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westupperrightfalsefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "false", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westupperrightfalsetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "false", "powered", "true")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westupperrighttruefalse",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "true", "powered", "false")
            )
         );
         arg0_m3ceab1ef5f5df52f.put(
            "minecraft:" + arg1_m3ceab1ef5f5df52f + "westupperrighttruetrue",
            ExtraDataFixUtils.blockState(
               local2_1_m3ceab1ef5f5df52f, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "true", "powered", "true")
            )
         );
      }

      private MappingConstants() {
      }

      private static void addBanners(Map<String, Dynamic<?>> arg0_m548427310bffeb33, int arg1_m548427310bffeb33, String arg2_m548427310bffeb33) {
         for (int local3_1_m548427310bffeb33 = 0; local3_1_m548427310bffeb33 < 16; local3_1_m548427310bffeb33++) {
            arg0_m548427310bffeb33.put(
               local3_1_m548427310bffeb33 + "_" + arg1_m548427310bffeb33,
               ExtraDataFixUtils.blockState("minecraft:" + arg2_m548427310bffeb33 + "_banner", Map.of("rotation", String.valueOf(local3_1_m548427310bffeb33)))
            );
         }

         arg0_m548427310bffeb33.put(
            "north_" + arg1_m548427310bffeb33, ExtraDataFixUtils.blockState("minecraft:" + arg2_m548427310bffeb33 + "_wall_banner", Map.of("facing", "north"))
         );
         arg0_m548427310bffeb33.put(
            "south_" + arg1_m548427310bffeb33, ExtraDataFixUtils.blockState("minecraft:" + arg2_m548427310bffeb33 + "_wall_banner", Map.of("facing", "south"))
         );
         arg0_m548427310bffeb33.put(
            "west_" + arg1_m548427310bffeb33, ExtraDataFixUtils.blockState("minecraft:" + arg2_m548427310bffeb33 + "_wall_banner", Map.of("facing", "west"))
         );
         arg0_m548427310bffeb33.put(
            "east_" + arg1_m548427310bffeb33, ExtraDataFixUtils.blockState("minecraft:" + arg2_m548427310bffeb33 + "_wall_banner", Map.of("facing", "east"))
         );
      }

      static {
         FIX.set(2);
         FIX.set(3);
         FIX.set(110);
         FIX.set(140);
         FIX.set(144);
         FIX.set(25);
         FIX.set(86);
         FIX.set(26);
         FIX.set(176);
         FIX.set(177);
         FIX.set(175);
         FIX.set(64);
         FIX.set(71);
         FIX.set(193);
         FIX.set(194);
         FIX.set(195);
         FIX.set(196);
         FIX.set(197);
         VIRTUAL.set(54);
         VIRTUAL.set(146);
         VIRTUAL.set(25);
         VIRTUAL.set(26);
         VIRTUAL.set(51);
         VIRTUAL.set(53);
         VIRTUAL.set(67);
         VIRTUAL.set(108);
         VIRTUAL.set(109);
         VIRTUAL.set(114);
         VIRTUAL.set(128);
         VIRTUAL.set(134);
         VIRTUAL.set(135);
         VIRTUAL.set(136);
         VIRTUAL.set(156);
         VIRTUAL.set(163);
         VIRTUAL.set(164);
         VIRTUAL.set(180);
         VIRTUAL.set(203);
         VIRTUAL.set(55);
         VIRTUAL.set(85);
         VIRTUAL.set(113);
         VIRTUAL.set(188);
         VIRTUAL.set(189);
         VIRTUAL.set(190);
         VIRTUAL.set(191);
         VIRTUAL.set(192);
         VIRTUAL.set(93);
         VIRTUAL.set(94);
         VIRTUAL.set(101);
         VIRTUAL.set(102);
         VIRTUAL.set(160);
         VIRTUAL.set(106);
         VIRTUAL.set(107);
         VIRTUAL.set(183);
         VIRTUAL.set(184);
         VIRTUAL.set(185);
         VIRTUAL.set(186);
         VIRTUAL.set(187);
         VIRTUAL.set(132);
         VIRTUAL.set(139);
         VIRTUAL.set(199);
      }

      private static void mapSkull(
         Map<String, Dynamic<?>> arg0_m7321d47006256809, int arg1_m7321d47006256809, String arg2_m7321d47006256809, String arg3_m7321d47006256809
      ) {
         arg0_m7321d47006256809.put(
            arg1_m7321d47006256809 + "north",
            ExtraDataFixUtils.blockState("minecraft:" + arg2_m7321d47006256809 + "_wall_" + arg3_m7321d47006256809, Map.of("facing", "north"))
         );
         arg0_m7321d47006256809.put(
            arg1_m7321d47006256809 + "east",
            ExtraDataFixUtils.blockState("minecraft:" + arg2_m7321d47006256809 + "_wall_" + arg3_m7321d47006256809, Map.of("facing", "east"))
         );
         arg0_m7321d47006256809.put(
            arg1_m7321d47006256809 + "south",
            ExtraDataFixUtils.blockState("minecraft:" + arg2_m7321d47006256809 + "_wall_" + arg3_m7321d47006256809, Map.of("facing", "south"))
         );
         arg0_m7321d47006256809.put(
            arg1_m7321d47006256809 + "west",
            ExtraDataFixUtils.blockState("minecraft:" + arg2_m7321d47006256809 + "_wall_" + arg3_m7321d47006256809, Map.of("facing", "west"))
         );

         for (int local4_1_m7321d47006256809 = 0; local4_1_m7321d47006256809 < 16; local4_1_m7321d47006256809++) {
            arg0_m7321d47006256809.put(
               "" + arg1_m7321d47006256809 + local4_1_m7321d47006256809,
               ExtraDataFixUtils.blockState(
                  "minecraft:" + arg2_m7321d47006256809 + "_" + arg3_m7321d47006256809, Map.of("rotation", String.valueOf(local4_1_m7321d47006256809))
               )
            );
         }
      }

      private static void addBeds(Map<String, Dynamic<?>> arg0_mef41c0c6028cc1be, int arg1_mef41c0c6028cc1be, String arg2_mef41c0c6028cc1be) {
         arg0_mef41c0c6028cc1be.put(
            "southfalsefoot" + arg1_mef41c0c6028cc1be,
            ExtraDataFixUtils.blockState("minecraft:" + arg2_mef41c0c6028cc1be + "_bed", Map.of("facing", "south", "occupied", "false", "part", "foot"))
         );
         arg0_mef41c0c6028cc1be.put(
            "westfalsefoot" + arg1_mef41c0c6028cc1be,
            ExtraDataFixUtils.blockState("minecraft:" + arg2_mef41c0c6028cc1be + "_bed", Map.of("facing", "west", "occupied", "false", "part", "foot"))
         );
         arg0_mef41c0c6028cc1be.put(
            "northfalsefoot" + arg1_mef41c0c6028cc1be,
            ExtraDataFixUtils.blockState("minecraft:" + arg2_mef41c0c6028cc1be + "_bed", Map.of("facing", "north", "occupied", "false", "part", "foot"))
         );
         arg0_mef41c0c6028cc1be.put(
            "eastfalsefoot" + arg1_mef41c0c6028cc1be,
            ExtraDataFixUtils.blockState("minecraft:" + arg2_mef41c0c6028cc1be + "_bed", Map.of("facing", "east", "occupied", "false", "part", "foot"))
         );
         arg0_mef41c0c6028cc1be.put(
            "southfalsehead" + arg1_mef41c0c6028cc1be,
            ExtraDataFixUtils.blockState("minecraft:" + arg2_mef41c0c6028cc1be + "_bed", Map.of("facing", "south", "occupied", "false", "part", "head"))
         );
         arg0_mef41c0c6028cc1be.put(
            "westfalsehead" + arg1_mef41c0c6028cc1be,
            ExtraDataFixUtils.blockState("minecraft:" + arg2_mef41c0c6028cc1be + "_bed", Map.of("facing", "west", "occupied", "false", "part", "head"))
         );
         arg0_mef41c0c6028cc1be.put(
            "northfalsehead" + arg1_mef41c0c6028cc1be,
            ExtraDataFixUtils.blockState("minecraft:" + arg2_mef41c0c6028cc1be + "_bed", Map.of("facing", "north", "occupied", "false", "part", "head"))
         );
         arg0_mef41c0c6028cc1be.put(
            "eastfalsehead" + arg1_mef41c0c6028cc1be,
            ExtraDataFixUtils.blockState("minecraft:" + arg2_mef41c0c6028cc1be + "_bed", Map.of("facing", "east", "occupied", "false", "part", "head"))
         );
         arg0_mef41c0c6028cc1be.put(
            "southtruehead" + arg1_mef41c0c6028cc1be,
            ExtraDataFixUtils.blockState("minecraft:" + arg2_mef41c0c6028cc1be + "_bed", Map.of("facing", "south", "occupied", "true", "part", "head"))
         );
         arg0_mef41c0c6028cc1be.put(
            "westtruehead" + arg1_mef41c0c6028cc1be,
            ExtraDataFixUtils.blockState("minecraft:" + arg2_mef41c0c6028cc1be + "_bed", Map.of("facing", "west", "occupied", "true", "part", "head"))
         );
         arg0_mef41c0c6028cc1be.put(
            "northtruehead" + arg1_mef41c0c6028cc1be,
            ExtraDataFixUtils.blockState("minecraft:" + arg2_mef41c0c6028cc1be + "_bed", Map.of("facing", "north", "occupied", "true", "part", "head"))
         );
         arg0_mef41c0c6028cc1be.put(
            "easttruehead" + arg1_mef41c0c6028cc1be,
            ExtraDataFixUtils.blockState("minecraft:" + arg2_mef41c0c6028cc1be + "_bed", Map.of("facing", "east", "occupied", "true", "part", "head"))
         );
      }
   }

   static class Section {
      private final CrudeIncrementalIntIdentityHashBiMap<Dynamic<?>> palette = CrudeIncrementalIntIdentityHashBiMap.create(32);
      private final List<Dynamic<?>> listTag;
      private final Dynamic<?> section;
      private final boolean hasData;
      final Int2ObjectMap<IntList> toFix = new Int2ObjectLinkedOpenHashMap<>();
      final IntList update = new IntArrayList();
      public final int y;
      private final Set<Dynamic<?>> seen = Sets.newIdentityHashSet();
      private final int[] buffer = new int[4096];

      public void setBlock(int arg0_m7aad6e082420e273, Dynamic<?> arg1_m7aad6e082420e273) {
         if (this.seen.add(arg1_m7aad6e082420e273)) {
            this.listTag
               .add(
                  "%%FILTER_ME%%".equals(ChunkPalettedStorageFix.getName(arg1_m7aad6e082420e273))
                     ? ChunkPalettedStorageFix.MappingConstants.AIR
                     : arg1_m7aad6e082420e273
               );
         }

         this.buffer[arg0_m7aad6e082420e273] = ChunkPalettedStorageFix.idFor(this.palette, arg1_m7aad6e082420e273);
      }

      public Dynamic<?> write() {
         Dynamic<?> local1_1_m517fa16d03ccaa9a = this.section;
         if (!this.hasData) {
            return local1_1_m517fa16d03ccaa9a;
         }

         local1_1_m517fa16d03ccaa9a = local1_1_m517fa16d03ccaa9a.set("Palette", local1_1_m517fa16d03ccaa9a.createList(this.listTag.stream()));
         int local2_3_m517fa16d03ccaa9a = Math.max(4, DataFixUtils.ceillog2(this.seen.size()));
         PackedBitStorage local3_4_m517fa16d03ccaa9a = new PackedBitStorage(local2_3_m517fa16d03ccaa9a, 4096);

         for (int local4_5_m517fa16d03ccaa9a = 0; local4_5_m517fa16d03ccaa9a < this.buffer.length; local4_5_m517fa16d03ccaa9a++) {
            local3_4_m517fa16d03ccaa9a.set(local4_5_m517fa16d03ccaa9a, this.buffer[local4_5_m517fa16d03ccaa9a]);
         }

         local1_1_m517fa16d03ccaa9a = local1_1_m517fa16d03ccaa9a.set(
            "BlockStates", local1_1_m517fa16d03ccaa9a.createLongList(Arrays.stream(local3_4_m517fa16d03ccaa9a.getRaw()))
         );
         local1_1_m517fa16d03ccaa9a = local1_1_m517fa16d03ccaa9a.remove("Blocks");
         local1_1_m517fa16d03ccaa9a = local1_1_m517fa16d03ccaa9a.remove("Data");
         return local1_1_m517fa16d03ccaa9a.remove("Add");
      }

      public Section(Dynamic<?> arg0_mab1c24e5e6b25f49) {
         this.listTag = Lists.newArrayList();
         this.section = arg0_mab1c24e5e6b25f49;
         this.y = arg0_mab1c24e5e6b25f49.get("Y").asInt(0);
         this.hasData = arg0_mab1c24e5e6b25f49.get("Blocks").result().isPresent();
      }

      public int upgrade(int arg0_mb89ce8dd9c49b1c4) {
         if (!this.hasData) {
            return arg0_mb89ce8dd9c49b1c4;
         }

         ByteBuffer local2_2_mb89ce8dd9c49b1c4 = this.section.get("Blocks").asByteBufferOpt().result().get();
         ChunkPalettedStorageFix.DataLayer local3_3_mb89ce8dd9c49b1c4 = this.section
            .get("Data")
            .asByteBufferOpt()
            .map(arg0_ma0a3934d1599c627 -> new ChunkPalettedStorageFix.DataLayer(DataFixUtils.toArray(arg0_ma0a3934d1599c627)))
            .result()
            .orElseGet(ChunkPalettedStorageFix.DataLayer::new);
         ChunkPalettedStorageFix.DataLayer local4_4_mb89ce8dd9c49b1c4 = this.section
            .get("Add")
            .asByteBufferOpt()
            .map(arg0_m1412741c5c4a7881 -> new ChunkPalettedStorageFix.DataLayer(DataFixUtils.toArray(arg0_m1412741c5c4a7881)))
            .result()
            .orElseGet(ChunkPalettedStorageFix.DataLayer::new);
         this.seen.add(ChunkPalettedStorageFix.MappingConstants.AIR);
         ChunkPalettedStorageFix.idFor(this.palette, ChunkPalettedStorageFix.MappingConstants.AIR);
         this.listTag.add(ChunkPalettedStorageFix.MappingConstants.AIR);

         for (int local5_5_mb89ce8dd9c49b1c4 = 0; local5_5_mb89ce8dd9c49b1c4 < 4096; local5_5_mb89ce8dd9c49b1c4++) {
            int local6_6_mb89ce8dd9c49b1c4 = local5_5_mb89ce8dd9c49b1c4 & 15;
            int local7_7_mb89ce8dd9c49b1c4 = local5_5_mb89ce8dd9c49b1c4 >> 8 & 15;
            int local8_8_mb89ce8dd9c49b1c4 = local5_5_mb89ce8dd9c49b1c4 >> 4 & 15;
            int local9_9_mb89ce8dd9c49b1c4 = local4_4_mb89ce8dd9c49b1c4.get(local6_6_mb89ce8dd9c49b1c4, local7_7_mb89ce8dd9c49b1c4, local8_8_mb89ce8dd9c49b1c4)
                  << 12
               | (local2_2_mb89ce8dd9c49b1c4.get(local5_5_mb89ce8dd9c49b1c4) & 255) << 4
               | local3_3_mb89ce8dd9c49b1c4.get(local6_6_mb89ce8dd9c49b1c4, local7_7_mb89ce8dd9c49b1c4, local8_8_mb89ce8dd9c49b1c4);
            if (ChunkPalettedStorageFix.MappingConstants.FIX.get(local9_9_mb89ce8dd9c49b1c4 >> 4)) {
               this.addFix(local9_9_mb89ce8dd9c49b1c4 >> 4, local5_5_mb89ce8dd9c49b1c4);
            }

            if (ChunkPalettedStorageFix.MappingConstants.VIRTUAL.get(local9_9_mb89ce8dd9c49b1c4 >> 4)) {
               int local10_19_mb89ce8dd9c49b1c4 = ChunkPalettedStorageFix.getSideMask(
                  local6_6_mb89ce8dd9c49b1c4 == 0, local6_6_mb89ce8dd9c49b1c4 == 15, local8_8_mb89ce8dd9c49b1c4 == 0, local8_8_mb89ce8dd9c49b1c4 == 15
               );
               if (local10_19_mb89ce8dd9c49b1c4 == 0) {
                  this.update.add(local5_5_mb89ce8dd9c49b1c4);
               } else {
                  arg0_mb89ce8dd9c49b1c4 |= local10_19_mb89ce8dd9c49b1c4;
               }
            }

            this.setBlock(local5_5_mb89ce8dd9c49b1c4, BlockStateData.getTag(local9_9_mb89ce8dd9c49b1c4));
         }

         return arg0_mb89ce8dd9c49b1c4;
      }

      private void addFix(int arg0_mdb9c433c15edac0b, int arg1_mdb9c433c15edac0b) {
         IntList local3_1_mdb9c433c15edac0b = this.toFix.get(arg0_mdb9c433c15edac0b);
         if (local3_1_mdb9c433c15edac0b == null) {
            local3_1_mdb9c433c15edac0b = new IntArrayList();
            this.toFix.put(arg0_mdb9c433c15edac0b, local3_1_mdb9c433c15edac0b);
         }

         local3_1_mdb9c433c15edac0b.add(arg1_mdb9c433c15edac0b);
      }

      public Dynamic<?> getBlock(int arg0_m764419162fbb0a78) {
         if (arg0_m764419162fbb0a78 >= 0 && arg0_m764419162fbb0a78 <= 4095) {
            Dynamic<?> local2_1_m764419162fbb0a78 = this.palette.byId(this.buffer[arg0_m764419162fbb0a78]);
            return local2_1_m764419162fbb0a78 == null ? ChunkPalettedStorageFix.MappingConstants.AIR : local2_1_m764419162fbb0a78;
         } else {
            return ChunkPalettedStorageFix.MappingConstants.AIR;
         }
      }
   }

   static final class UpgradeChunk {
      private int sides;
      private final ChunkPalettedStorageFix.Section[] sections = new ChunkPalettedStorageFix.Section[16];
      private final Dynamic<?> level;
      private final int x;
      private final int z;
      private final Int2ObjectMap<Dynamic<?>> blockEntities = new Int2ObjectLinkedOpenHashMap<>(16);

      @Nullable
      private Dynamic<?> getBlockEntity(int arg0_m1a521a5917a5c717) {
         return this.blockEntities.get(arg0_m1a521a5917a5c717);
      }

      public Dynamic<?> getBlock(int arg0_m3dcf5e7bbf108920) {
         if (arg0_m3dcf5e7bbf108920 >= 0 && arg0_m3dcf5e7bbf108920 <= 65535) {
            ChunkPalettedStorageFix.Section local2_1_m3dcf5e7bbf108920 = this.getSection(arg0_m3dcf5e7bbf108920);
            return local2_1_m3dcf5e7bbf108920 == null
               ? ChunkPalettedStorageFix.MappingConstants.AIR
               : local2_1_m3dcf5e7bbf108920.getBlock(arg0_m3dcf5e7bbf108920 & 4095);
         } else {
            return ChunkPalettedStorageFix.MappingConstants.AIR;
         }
      }

      public static int relative(int arg0_md7f22f80ad707cfa, ChunkPalettedStorageFix.Direction arg1_md7f22f80ad707cfa) {
         int local2_15_md7f22f80ad707cfa;
         switch (arg1_md7f22f80ad707cfa.getAxis()) {
            case X:
               int local3_2_md7f22f80ad707cfa = (arg0_md7f22f80ad707cfa & 15) + arg1_md7f22f80ad707cfa.getAxisDirection().getStep();
               local2_15_md7f22f80ad707cfa = local3_2_md7f22f80ad707cfa >= 0 && local3_2_md7f22f80ad707cfa <= 15
                  ? arg0_md7f22f80ad707cfa & -16 | local3_2_md7f22f80ad707cfa
                  : -1;
               break;
            case Y:
               int local4_7_md7f22f80ad707cfa = (arg0_md7f22f80ad707cfa >> 8) + arg1_md7f22f80ad707cfa.getAxisDirection().getStep();
               local2_15_md7f22f80ad707cfa = local4_7_md7f22f80ad707cfa >= 0 && local4_7_md7f22f80ad707cfa <= 255
                  ? arg0_md7f22f80ad707cfa & 0xFF | local4_7_md7f22f80ad707cfa << 8
                  : -1;
               break;
            case Z:
               int local5_12_md7f22f80ad707cfa = (arg0_md7f22f80ad707cfa >> 4 & 15) + arg1_md7f22f80ad707cfa.getAxisDirection().getStep();
               local2_15_md7f22f80ad707cfa = local5_12_md7f22f80ad707cfa >= 0 && local5_12_md7f22f80ad707cfa <= 15
                  ? arg0_md7f22f80ad707cfa & -241 | local5_12_md7f22f80ad707cfa << 4
                  : -1;
               break;
            default:
               throw new MatchException(null, null);
         }

         return local2_15_md7f22f80ad707cfa;
      }

      public UpgradeChunk(Dynamic<?> arg0_m4e2132f59900b3c9) {
         this.level = arg0_m4e2132f59900b3c9;
         this.x = arg0_m4e2132f59900b3c9.get("xPos").asInt(0) << 4;
         this.z = arg0_m4e2132f59900b3c9.get("zPos").asInt(0) << 4;
         arg0_m4e2132f59900b3c9.get("TileEntities")
            .asStreamOpt()
            .ifSuccess(
               arg0_mb2f278c0b1d24a98 -> arg0_mb2f278c0b1d24a98.forEach(
                  arg0_maad02a993eda2835 -> {
                     int local2_1_maad02a993eda2835 = arg0_maad02a993eda2835.get("x").asInt(0) - this.x & 15;
                     int local3_2_maad02a993eda2835 = arg0_maad02a993eda2835.get("y").asInt(0);
                     int local4_3_maad02a993eda2835 = arg0_maad02a993eda2835.get("z").asInt(0) - this.z & 15;
                     int local5_4_maad02a993eda2835 = local3_2_maad02a993eda2835 << 8 | local4_3_maad02a993eda2835 << 4 | local2_1_maad02a993eda2835;
                     if (this.blockEntities.put(local5_4_maad02a993eda2835, (Dynamic<?>)arg0_maad02a993eda2835) != null) {
                        ChunkPalettedStorageFix.LOGGER
                           .warn(
                              "In chunk: {}x{} found a duplicate block entity at position: [{}, {}, {}]",
                              this.x,
                              this.z,
                              local2_1_maad02a993eda2835,
                              local3_2_maad02a993eda2835,
                              local4_3_maad02a993eda2835
                           );
                     }
                  }
               )
            );
         boolean local2_1_m4e2132f59900b3c9 = arg0_m4e2132f59900b3c9.get("convertedFromAlphaFormat").asBoolean(false);
         arg0_m4e2132f59900b3c9.get("Sections").asStreamOpt().ifSuccess(arg0_m6610862d6ac54810 -> arg0_m6610862d6ac54810.forEach(arg0_m93d60b545cb622a8 -> {
            ChunkPalettedStorageFix.Section local2_1_m93d60b545cb622a8 = new ChunkPalettedStorageFix.Section((Dynamic<?>)arg0_m93d60b545cb622a8);
            this.sides = local2_1_m93d60b545cb622a8.upgrade(this.sides);
            this.sections[local2_1_m93d60b545cb622a8.y] = local2_1_m93d60b545cb622a8;
         }));

         for (ChunkPalettedStorageFix.Section local6_3_m4e2132f59900b3c9 : this.sections) {
            if (local6_3_m4e2132f59900b3c9 != null) {
               for (Entry<IntList> local8_5_m4e2132f59900b3c9 : local6_3_m4e2132f59900b3c9.toFix.int2ObjectEntrySet()) {
                  int local9_6_m4e2132f59900b3c9 = local6_3_m4e2132f59900b3c9.y << 12;
                  switch (local8_5_m4e2132f59900b3c9.getIntKey()) {
                     case 2:
                        for (int local11_9_m4e2132f59900b3c9 : local8_5_m4e2132f59900b3c9.getValue()) {
                           local11_9_m4e2132f59900b3c9 |= local9_6_m4e2132f59900b3c9;
                           Dynamic<?> local12_10_m4e2132f59900b3c9 = this.getBlock(local11_9_m4e2132f59900b3c9);
                           if ("minecraft:grass_block".equals(ChunkPalettedStorageFix.getName(local12_10_m4e2132f59900b3c9))) {
                              String local13_11_m4e2132f59900b3c9 = ChunkPalettedStorageFix.getName(
                                 this.getBlock(relative(local11_9_m4e2132f59900b3c9, ChunkPalettedStorageFix.Direction.UP))
                              );
                              if ("minecraft:snow".equals(local13_11_m4e2132f59900b3c9) || "minecraft:snow_layer".equals(local13_11_m4e2132f59900b3c9)) {
                                 this.setBlock(local11_9_m4e2132f59900b3c9, ChunkPalettedStorageFix.MappingConstants.SNOWY_GRASS);
                              }
                           }
                        }
                        break;
                     case 3:
                        for (int local11_17_m4e2132f59900b3c9 : local8_5_m4e2132f59900b3c9.getValue()) {
                           local11_17_m4e2132f59900b3c9 |= local9_6_m4e2132f59900b3c9;
                           Dynamic<?> local12_18_m4e2132f59900b3c9 = this.getBlock(local11_17_m4e2132f59900b3c9);
                           if ("minecraft:podzol".equals(ChunkPalettedStorageFix.getName(local12_18_m4e2132f59900b3c9))) {
                              String local13_19_m4e2132f59900b3c9 = ChunkPalettedStorageFix.getName(
                                 this.getBlock(relative(local11_17_m4e2132f59900b3c9, ChunkPalettedStorageFix.Direction.UP))
                              );
                              if ("minecraft:snow".equals(local13_19_m4e2132f59900b3c9) || "minecraft:snow_layer".equals(local13_19_m4e2132f59900b3c9)) {
                                 this.setBlock(local11_17_m4e2132f59900b3c9, ChunkPalettedStorageFix.MappingConstants.SNOWY_PODZOL);
                              }
                           }
                        }
                        break;
                     case 25:
                        for (int local11_25_m4e2132f59900b3c9 : local8_5_m4e2132f59900b3c9.getValue()) {
                           local11_25_m4e2132f59900b3c9 |= local9_6_m4e2132f59900b3c9;
                           Dynamic<?> local12_26_m4e2132f59900b3c9 = this.removeBlockEntity(local11_25_m4e2132f59900b3c9);
                           if (local12_26_m4e2132f59900b3c9 != null) {
                              String local13_27_m4e2132f59900b3c9 = Boolean.toString(local12_26_m4e2132f59900b3c9.get("powered").asBoolean(false))
                                 + (byte)Math.min(Math.max(local12_26_m4e2132f59900b3c9.get("note").asInt(0), 0), 24);
                              this.setBlock(
                                 local11_25_m4e2132f59900b3c9,
                                 ChunkPalettedStorageFix.MappingConstants.NOTE_BLOCK_MAP
                                    .getOrDefault(local13_27_m4e2132f59900b3c9, ChunkPalettedStorageFix.MappingConstants.NOTE_BLOCK_MAP.get("false0"))
                              );
                           }
                        }
                        break;
                     case 26:
                        for (int local11_32_m4e2132f59900b3c9 : local8_5_m4e2132f59900b3c9.getValue()) {
                           local11_32_m4e2132f59900b3c9 |= local9_6_m4e2132f59900b3c9;
                           Dynamic<?> local12_33_m4e2132f59900b3c9 = this.getBlockEntity(local11_32_m4e2132f59900b3c9);
                           Dynamic<?> local13_34_m4e2132f59900b3c9 = this.getBlock(local11_32_m4e2132f59900b3c9);
                           if (local12_33_m4e2132f59900b3c9 != null) {
                              int local14_35_m4e2132f59900b3c9 = local12_33_m4e2132f59900b3c9.get("color").asInt(0);
                              if (local14_35_m4e2132f59900b3c9 != 14 && local14_35_m4e2132f59900b3c9 >= 0 && local14_35_m4e2132f59900b3c9 < 16) {
                                 String local15_36_m4e2132f59900b3c9 = ChunkPalettedStorageFix.getProperty(local13_34_m4e2132f59900b3c9, "facing")
                                    + ChunkPalettedStorageFix.getProperty(local13_34_m4e2132f59900b3c9, "occupied")
                                    + ChunkPalettedStorageFix.getProperty(local13_34_m4e2132f59900b3c9, "part")
                                    + local14_35_m4e2132f59900b3c9;
                                 if (ChunkPalettedStorageFix.MappingConstants.BED_BLOCK_MAP.containsKey(local15_36_m4e2132f59900b3c9)) {
                                    this.setBlock(
                                       local11_32_m4e2132f59900b3c9, ChunkPalettedStorageFix.MappingConstants.BED_BLOCK_MAP.get(local15_36_m4e2132f59900b3c9)
                                    );
                                 }
                              }
                           }
                        }
                        break;
                     case 64:
                     case 71:
                     case 193:
                     case 194:
                     case 195:
                     case 196:
                     case 197:
                        for (int local11_41_m4e2132f59900b3c9 : local8_5_m4e2132f59900b3c9.getValue()) {
                           local11_41_m4e2132f59900b3c9 |= local9_6_m4e2132f59900b3c9;
                           Dynamic<?> local12_42_m4e2132f59900b3c9 = this.getBlock(local11_41_m4e2132f59900b3c9);
                           if (ChunkPalettedStorageFix.getName(local12_42_m4e2132f59900b3c9).endsWith("_door")) {
                              Dynamic<?> local13_43_m4e2132f59900b3c9 = this.getBlock(local11_41_m4e2132f59900b3c9);
                              if ("lower".equals(ChunkPalettedStorageFix.getProperty(local13_43_m4e2132f59900b3c9, "half"))) {
                                 int local14_44_m4e2132f59900b3c9 = relative(local11_41_m4e2132f59900b3c9, ChunkPalettedStorageFix.Direction.UP);
                                 Dynamic<?> local15_45_m4e2132f59900b3c9 = this.getBlock(local14_44_m4e2132f59900b3c9);
                                 String local16_46_m4e2132f59900b3c9 = ChunkPalettedStorageFix.getName(local13_43_m4e2132f59900b3c9);
                                 if (local16_46_m4e2132f59900b3c9.equals(ChunkPalettedStorageFix.getName(local15_45_m4e2132f59900b3c9))) {
                                    String local17_47_m4e2132f59900b3c9 = ChunkPalettedStorageFix.getProperty(local13_43_m4e2132f59900b3c9, "facing");
                                    String local18_48_m4e2132f59900b3c9 = ChunkPalettedStorageFix.getProperty(local13_43_m4e2132f59900b3c9, "open");
                                    String local19_51_m4e2132f59900b3c9 = local2_1_m4e2132f59900b3c9
                                       ? "left"
                                       : ChunkPalettedStorageFix.getProperty(local15_45_m4e2132f59900b3c9, "hinge");
                                    String local20_54_m4e2132f59900b3c9 = local2_1_m4e2132f59900b3c9
                                       ? "false"
                                       : ChunkPalettedStorageFix.getProperty(local15_45_m4e2132f59900b3c9, "powered");
                                    this.setBlock(
                                       local11_41_m4e2132f59900b3c9,
                                       ChunkPalettedStorageFix.MappingConstants.DOOR_MAP
                                          .get(
                                             local16_46_m4e2132f59900b3c9
                                                + local17_47_m4e2132f59900b3c9
                                                + "lower"
                                                + local19_51_m4e2132f59900b3c9
                                                + local18_48_m4e2132f59900b3c9
                                                + local20_54_m4e2132f59900b3c9
                                          )
                                    );
                                    this.setBlock(
                                       local14_44_m4e2132f59900b3c9,
                                       ChunkPalettedStorageFix.MappingConstants.DOOR_MAP
                                          .get(
                                             local16_46_m4e2132f59900b3c9
                                                + local17_47_m4e2132f59900b3c9
                                                + "upper"
                                                + local19_51_m4e2132f59900b3c9
                                                + local18_48_m4e2132f59900b3c9
                                                + local20_54_m4e2132f59900b3c9
                                          )
                                    );
                                 }
                              }
                           }
                        }
                        break;
                     case 86:
                        for (int local11_59_m4e2132f59900b3c9 : local8_5_m4e2132f59900b3c9.getValue()) {
                           local11_59_m4e2132f59900b3c9 |= local9_6_m4e2132f59900b3c9;
                           Dynamic<?> local12_60_m4e2132f59900b3c9 = this.getBlock(local11_59_m4e2132f59900b3c9);
                           if ("minecraft:carved_pumpkin".equals(ChunkPalettedStorageFix.getName(local12_60_m4e2132f59900b3c9))) {
                              String local13_61_m4e2132f59900b3c9 = ChunkPalettedStorageFix.getName(
                                 this.getBlock(relative(local11_59_m4e2132f59900b3c9, ChunkPalettedStorageFix.Direction.DOWN))
                              );
                              if ("minecraft:grass_block".equals(local13_61_m4e2132f59900b3c9) || "minecraft:dirt".equals(local13_61_m4e2132f59900b3c9)) {
                                 this.setBlock(local11_59_m4e2132f59900b3c9, ChunkPalettedStorageFix.MappingConstants.PUMPKIN);
                              }
                           }
                        }
                        break;
                     case 110:
                        for (int local11_67_m4e2132f59900b3c9 : local8_5_m4e2132f59900b3c9.getValue()) {
                           local11_67_m4e2132f59900b3c9 |= local9_6_m4e2132f59900b3c9;
                           Dynamic<?> local12_68_m4e2132f59900b3c9 = this.getBlock(local11_67_m4e2132f59900b3c9);
                           if ("minecraft:mycelium".equals(ChunkPalettedStorageFix.getName(local12_68_m4e2132f59900b3c9))) {
                              String local13_69_m4e2132f59900b3c9 = ChunkPalettedStorageFix.getName(
                                 this.getBlock(relative(local11_67_m4e2132f59900b3c9, ChunkPalettedStorageFix.Direction.UP))
                              );
                              if ("minecraft:snow".equals(local13_69_m4e2132f59900b3c9) || "minecraft:snow_layer".equals(local13_69_m4e2132f59900b3c9)) {
                                 this.setBlock(local11_67_m4e2132f59900b3c9, ChunkPalettedStorageFix.MappingConstants.SNOWY_MYCELIUM);
                              }
                           }
                        }
                        break;
                     case 140:
                        for (int local11_75_m4e2132f59900b3c9 : local8_5_m4e2132f59900b3c9.getValue()) {
                           local11_75_m4e2132f59900b3c9 |= local9_6_m4e2132f59900b3c9;
                           Dynamic<?> local12_76_m4e2132f59900b3c9 = this.removeBlockEntity(local11_75_m4e2132f59900b3c9);
                           if (local12_76_m4e2132f59900b3c9 != null) {
                              String local13_77_m4e2132f59900b3c9 = local12_76_m4e2132f59900b3c9.get("Item").asString("")
                                 + local12_76_m4e2132f59900b3c9.get("Data").asInt(0);
                              this.setBlock(
                                 local11_75_m4e2132f59900b3c9,
                                 ChunkPalettedStorageFix.MappingConstants.FLOWER_POT_MAP
                                    .getOrDefault(local13_77_m4e2132f59900b3c9, ChunkPalettedStorageFix.MappingConstants.FLOWER_POT_MAP.get("minecraft:air0"))
                              );
                           }
                        }
                        break;
                     case 144:
                        for (int local11_82_m4e2132f59900b3c9 : local8_5_m4e2132f59900b3c9.getValue()) {
                           local11_82_m4e2132f59900b3c9 |= local9_6_m4e2132f59900b3c9;
                           Dynamic<?> local12_83_m4e2132f59900b3c9 = this.getBlockEntity(local11_82_m4e2132f59900b3c9);
                           if (local12_83_m4e2132f59900b3c9 != null) {
                              String local13_84_m4e2132f59900b3c9 = String.valueOf(local12_83_m4e2132f59900b3c9.get("SkullType").asInt(0));
                              String local14_85_m4e2132f59900b3c9 = ChunkPalettedStorageFix.getProperty(this.getBlock(local11_82_m4e2132f59900b3c9), "facing");
                              String local15_86_m4e2132f59900b3c9;
                              if (!"up".equals(local14_85_m4e2132f59900b3c9) && !"down".equals(local14_85_m4e2132f59900b3c9)) {
                                 local15_86_m4e2132f59900b3c9 = local13_84_m4e2132f59900b3c9 + local14_85_m4e2132f59900b3c9;
                              } else {
                                 local15_86_m4e2132f59900b3c9 = local13_84_m4e2132f59900b3c9 + local12_83_m4e2132f59900b3c9.get("Rot").asInt(0);
                              }

                              local12_83_m4e2132f59900b3c9.remove("SkullType");
                              local12_83_m4e2132f59900b3c9.remove("facing");
                              local12_83_m4e2132f59900b3c9.remove("Rot");
                              this.setBlock(
                                 local11_82_m4e2132f59900b3c9,
                                 ChunkPalettedStorageFix.MappingConstants.SKULL_MAP
                                    .getOrDefault(local15_86_m4e2132f59900b3c9, ChunkPalettedStorageFix.MappingConstants.SKULL_MAP.get("0north"))
                              );
                           }
                        }
                        break;
                     case 175:
                        for (int local11_93_m4e2132f59900b3c9 : local8_5_m4e2132f59900b3c9.getValue()) {
                           local11_93_m4e2132f59900b3c9 |= local9_6_m4e2132f59900b3c9;
                           Dynamic<?> local12_94_m4e2132f59900b3c9 = this.getBlock(local11_93_m4e2132f59900b3c9);
                           if ("upper".equals(ChunkPalettedStorageFix.getProperty(local12_94_m4e2132f59900b3c9, "half"))) {
                              Dynamic<?> local13_95_m4e2132f59900b3c9 = this.getBlock(
                                 relative(local11_93_m4e2132f59900b3c9, ChunkPalettedStorageFix.Direction.DOWN)
                              );
                              String local14_96_m4e2132f59900b3c9 = ChunkPalettedStorageFix.getName(local13_95_m4e2132f59900b3c9);
                              switch (local14_96_m4e2132f59900b3c9) {
                                 case "minecraft:sunflower":
                                    this.setBlock(local11_93_m4e2132f59900b3c9, ChunkPalettedStorageFix.MappingConstants.UPPER_SUNFLOWER);
                                    break;
                                 case "minecraft:lilac":
                                    this.setBlock(local11_93_m4e2132f59900b3c9, ChunkPalettedStorageFix.MappingConstants.UPPER_LILAC);
                                    break;
                                 case "minecraft:tall_grass":
                                    this.setBlock(local11_93_m4e2132f59900b3c9, ChunkPalettedStorageFix.MappingConstants.UPPER_TALL_GRASS);
                                    break;
                                 case "minecraft:large_fern":
                                    this.setBlock(local11_93_m4e2132f59900b3c9, ChunkPalettedStorageFix.MappingConstants.UPPER_LARGE_FERN);
                                    break;
                                 case "minecraft:rose_bush":
                                    this.setBlock(local11_93_m4e2132f59900b3c9, ChunkPalettedStorageFix.MappingConstants.UPPER_ROSE_BUSH);
                                    break;
                                 case "minecraft:peony":
                                    this.setBlock(local11_93_m4e2132f59900b3c9, ChunkPalettedStorageFix.MappingConstants.UPPER_PEONY);
                              }
                           }
                        }
                        break;
                     case 176:
                     case 177:
                        for (int local11_114_m4e2132f59900b3c9 : local8_5_m4e2132f59900b3c9.getValue()) {
                           local11_114_m4e2132f59900b3c9 |= local9_6_m4e2132f59900b3c9;
                           Dynamic<?> local12_115_m4e2132f59900b3c9 = this.getBlockEntity(local11_114_m4e2132f59900b3c9);
                           Dynamic<?> local13_116_m4e2132f59900b3c9 = this.getBlock(local11_114_m4e2132f59900b3c9);
                           if (local12_115_m4e2132f59900b3c9 != null) {
                              int local14_117_m4e2132f59900b3c9 = local12_115_m4e2132f59900b3c9.get("Base").asInt(0);
                              if (local14_117_m4e2132f59900b3c9 != 15 && local14_117_m4e2132f59900b3c9 >= 0 && local14_117_m4e2132f59900b3c9 < 16) {
                                 String local15_120_m4e2132f59900b3c9 = ChunkPalettedStorageFix.getProperty(
                                       local13_116_m4e2132f59900b3c9, local8_5_m4e2132f59900b3c9.getIntKey() == 176 ? "rotation" : "facing"
                                    )
                                    + "_"
                                    + local14_117_m4e2132f59900b3c9;
                                 if (ChunkPalettedStorageFix.MappingConstants.BANNER_BLOCK_MAP.containsKey(local15_120_m4e2132f59900b3c9)) {
                                    this.setBlock(
                                       local11_114_m4e2132f59900b3c9,
                                       ChunkPalettedStorageFix.MappingConstants.BANNER_BLOCK_MAP.get(local15_120_m4e2132f59900b3c9)
                                    );
                                 }
                              }
                           }
                        }
                  }
               }
            }
         }
      }

      private void setBlock(int arg0_m290adf0f78e6b34c, Dynamic<?> arg1_m290adf0f78e6b34c) {
         if (arg0_m290adf0f78e6b34c >= 0 && arg0_m290adf0f78e6b34c <= 65535) {
            ChunkPalettedStorageFix.Section local3_1_m290adf0f78e6b34c = this.getSection(arg0_m290adf0f78e6b34c);
            if (local3_1_m290adf0f78e6b34c != null) {
               local3_1_m290adf0f78e6b34c.setBlock(arg0_m290adf0f78e6b34c & 4095, arg1_m290adf0f78e6b34c);
            }
         }
      }

      @Nullable
      private ChunkPalettedStorageFix.Section getSection(int arg0_mc087d9443bfeb18e) {
         int local2_1_mc087d9443bfeb18e = arg0_mc087d9443bfeb18e >> 12;
         return local2_1_mc087d9443bfeb18e < this.sections.length ? this.sections[local2_1_mc087d9443bfeb18e] : null;
      }

      @Nullable
      private Dynamic<?> removeBlockEntity(int arg0_m24bc2f3a2cf2c5db) {
         return this.blockEntities.remove(arg0_m24bc2f3a2cf2c5db);
      }

      public Dynamic<?> write() {
         Dynamic<?> local1_1_m16073afa6da2078c = this.level;
         if (this.blockEntities.isEmpty()) {
            local1_1_m16073afa6da2078c = local1_1_m16073afa6da2078c.remove("TileEntities");
         } else {
            local1_1_m16073afa6da2078c = local1_1_m16073afa6da2078c.set(
               "TileEntities", local1_1_m16073afa6da2078c.createList(this.blockEntities.values().stream())
            );
         }

         Dynamic<?> local2_4_m16073afa6da2078c = local1_1_m16073afa6da2078c.emptyMap();
         List<Dynamic<?>> local3_5_m16073afa6da2078c = Lists.newArrayList();

         for (ChunkPalettedStorageFix.Section local7_7_m16073afa6da2078c : this.sections) {
            if (local7_7_m16073afa6da2078c != null) {
               local3_5_m16073afa6da2078c.add(local7_7_m16073afa6da2078c.write());
               local2_4_m16073afa6da2078c = local2_4_m16073afa6da2078c.set(
                  String.valueOf(local7_7_m16073afa6da2078c.y),
                  local2_4_m16073afa6da2078c.createIntList(Arrays.stream(local7_7_m16073afa6da2078c.update.toIntArray()))
               );
            }
         }

         Dynamic<?> local4_10_m16073afa6da2078c = local1_1_m16073afa6da2078c.emptyMap();
         local4_10_m16073afa6da2078c = local4_10_m16073afa6da2078c.set("Sides", local4_10_m16073afa6da2078c.createByte((byte)this.sides));
         local4_10_m16073afa6da2078c = local4_10_m16073afa6da2078c.set("Indices", local2_4_m16073afa6da2078c);
         return local1_1_m16073afa6da2078c.set("UpgradeData", local4_10_m16073afa6da2078c)
            .set("Sections", local4_10_m16073afa6da2078c.createList(local3_5_m16073afa6da2078c.stream()));
      }
   }
}
