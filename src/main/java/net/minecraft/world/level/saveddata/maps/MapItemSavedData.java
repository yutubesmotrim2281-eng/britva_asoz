package net.minecraft.world.level.saveddata.maps;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import io.netty.buffer.ByteBuf;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.MapDecorations;
import net.minecraft.world.item.component.MapItemColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.saveddata.SavedData;
import org.slf4j.Logger;

public class MapItemSavedData extends SavedData {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int MAP_SIZE = 128;
   private static final int HALF_MAP_SIZE = 64;
   public static final int MAX_SCALE = 4;
   public static final int TRACKED_DECORATION_LIMIT = 256;
   private static final String FRAME_PREFIX = "frame-";
   public final int centerX;
   public final int centerZ;
   public final ResourceKey<Level> dimension;
   private final boolean trackingPosition;
   private final boolean unlimitedTracking;
   public final byte scale;
   public byte[] colors = new byte[16384];
   public final boolean locked;
   private final List<MapItemSavedData.HoldingPlayer> carriedBy = Lists.newArrayList();
   private final Map<Player, MapItemSavedData.HoldingPlayer> carriedByPlayers = Maps.newHashMap();
   private final Map<String, MapBanner> bannerMarkers = Maps.newHashMap();
   final Map<String, MapDecoration> decorations = Maps.newLinkedHashMap();
   private final Map<String, MapFrame> frameMarkers = Maps.newHashMap();
   private int trackedDecorationCount;

   public boolean toggleBanner(LevelAccessor arg0_m81b8cce67c5ee6bc, BlockPos arg1_m81b8cce67c5ee6bc) {
      double local3_1_m81b8cce67c5ee6bc = arg1_m81b8cce67c5ee6bc.getX() + 0.5;
      double local5_2_m81b8cce67c5ee6bc = arg1_m81b8cce67c5ee6bc.getZ() + 0.5;
      int local7_3_m81b8cce67c5ee6bc = 1 << this.scale;
      double local8_4_m81b8cce67c5ee6bc = (local3_1_m81b8cce67c5ee6bc - this.centerX) / local7_3_m81b8cce67c5ee6bc;
      double local10_5_m81b8cce67c5ee6bc = (local5_2_m81b8cce67c5ee6bc - this.centerZ) / local7_3_m81b8cce67c5ee6bc;
      int local12_6_m81b8cce67c5ee6bc = 63;
      if (local8_4_m81b8cce67c5ee6bc >= -63.0
         && local10_5_m81b8cce67c5ee6bc >= -63.0
         && local8_4_m81b8cce67c5ee6bc <= 63.0
         && local10_5_m81b8cce67c5ee6bc <= 63.0) {
         MapBanner local13_7_m81b8cce67c5ee6bc = MapBanner.fromWorld(arg0_m81b8cce67c5ee6bc, arg1_m81b8cce67c5ee6bc);
         if (local13_7_m81b8cce67c5ee6bc == null) {
            return false;
         }

         if (this.bannerMarkers.remove(local13_7_m81b8cce67c5ee6bc.getId(), local13_7_m81b8cce67c5ee6bc)) {
            this.removeDecoration(local13_7_m81b8cce67c5ee6bc.getId());
            return true;
         }

         if (!this.isTrackedCountOverLimit(256)) {
            this.bannerMarkers.put(local13_7_m81b8cce67c5ee6bc.getId(), local13_7_m81b8cce67c5ee6bc);
            this.addDecoration(
               local13_7_m81b8cce67c5ee6bc.getDecoration(),
               arg0_m81b8cce67c5ee6bc,
               local13_7_m81b8cce67c5ee6bc.getId(),
               local3_1_m81b8cce67c5ee6bc,
               local5_2_m81b8cce67c5ee6bc,
               180.0,
               local13_7_m81b8cce67c5ee6bc.name().orElse(null)
            );
            return true;
         }
      }

      return false;
   }

   @Nullable
   private MapItemSavedData.MapDecorationLocation calculateDecorationLocationAndType(
      Holder<MapDecorationType> arg0_m7159b85f4e0c0810,
      @Nullable LevelAccessor arg1_m7159b85f4e0c0810,
      double arg2_m7159b85f4e0c0810,
      float arg3_m7159b85f4e0c0810,
      float arg4_m7159b85f4e0c0810
   ) {
      byte local7_1_m7159b85f4e0c0810 = clampMapCoordinate(arg3_m7159b85f4e0c0810);
      byte local8_2_m7159b85f4e0c0810 = clampMapCoordinate(arg4_m7159b85f4e0c0810);
      if (arg0_m7159b85f4e0c0810.is(MapDecorationTypes.PLAYER)) {
         Pair<Holder<MapDecorationType>, Byte> local9_3_m7159b85f4e0c0810 = this.playerDecorationTypeAndRotation(
            arg0_m7159b85f4e0c0810, arg1_m7159b85f4e0c0810, arg2_m7159b85f4e0c0810, arg3_m7159b85f4e0c0810, arg4_m7159b85f4e0c0810
         );
         return local9_3_m7159b85f4e0c0810 == null
            ? null
            : new MapItemSavedData.MapDecorationLocation(
               local9_3_m7159b85f4e0c0810.getFirst(), local7_1_m7159b85f4e0c0810, local8_2_m7159b85f4e0c0810, local9_3_m7159b85f4e0c0810.getSecond()
            );
      } else {
         return !isInsideMap(arg3_m7159b85f4e0c0810, arg4_m7159b85f4e0c0810) && !this.unlimitedTracking
            ? null
            : new MapItemSavedData.MapDecorationLocation(
               arg0_m7159b85f4e0c0810,
               local7_1_m7159b85f4e0c0810,
               local8_2_m7159b85f4e0c0810,
               this.calculateRotation(arg1_m7159b85f4e0c0810, arg2_m7159b85f4e0c0810)
            );
      }
   }

   public void removedFromFrame(BlockPos arg0_m5100cf4e0d700d9b, int arg1_m5100cf4e0d700d9b) {
      this.removeDecoration(getFrameKey(arg1_m5100cf4e0d700d9b));
      this.frameMarkers.remove(MapFrame.frameId(arg0_m5100cf4e0d700d9b));
      this.setDirty();
   }

   @Nullable
   public Packet<?> getUpdatePacket(MapId arg0_mf9f4db312f7910f8, Player arg1_mf9f4db312f7910f8) {
      MapItemSavedData.HoldingPlayer local3_1_mf9f4db312f7910f8 = this.carriedByPlayers.get(arg1_mf9f4db312f7910f8);
      return local3_1_mf9f4db312f7910f8 == null ? null : local3_1_mf9f4db312f7910f8.nextUpdatePacket(arg0_mf9f4db312f7910f8);
   }

   private static byte clampMapCoordinate(float arg0_mb14f05d0577c15e5) {
      int local1_1_mb14f05d0577c15e5 = 63;
      if (arg0_mb14f05d0577c15e5 <= -63.0F) {
         return -128;
      } else {
         return arg0_mb14f05d0577c15e5 >= 63.0F ? 127 : (byte)(arg0_mb14f05d0577c15e5 * 2.0F + 0.5);
      }
   }

   public Collection<MapBanner> getBanners() {
      return this.bannerMarkers.values();
   }

   private MapItemSavedData(
      int arg0_ma684f2d531772a5b,
      int arg1_ma684f2d531772a5b,
      byte arg2_ma684f2d531772a5b,
      boolean arg3_ma684f2d531772a5b,
      boolean arg4_ma684f2d531772a5b,
      boolean arg5_ma684f2d531772a5b,
      ResourceKey<Level> arg6_ma684f2d531772a5b
   ) {
      this.scale = arg2_ma684f2d531772a5b;
      this.centerX = arg0_ma684f2d531772a5b;
      this.centerZ = arg1_ma684f2d531772a5b;
      this.dimension = arg6_ma684f2d531772a5b;
      this.trackingPosition = arg3_ma684f2d531772a5b;
      this.unlimitedTracking = arg4_ma684f2d531772a5b;
      this.locked = arg5_ma684f2d531772a5b;
   }

   public Iterable<MapDecoration> getDecorations() {
      return this.decorations.values();
   }

   public static MapItemSavedData createFresh(
      double arg0_m02fedfd64b766a1f,
      double arg1_m02fedfd64b766a1f,
      byte arg2_m02fedfd64b766a1f,
      boolean arg3_m02fedfd64b766a1f,
      boolean arg4_m02fedfd64b766a1f,
      ResourceKey<Level> arg5_m02fedfd64b766a1f
   ) {
      int local8_1_m02fedfd64b766a1f = 128 * (1 << arg2_m02fedfd64b766a1f);
      int local9_2_m02fedfd64b766a1f = Mth.floor((arg0_m02fedfd64b766a1f + 64.0) / local8_1_m02fedfd64b766a1f);
      int local10_3_m02fedfd64b766a1f = Mth.floor((arg1_m02fedfd64b766a1f + 64.0) / local8_1_m02fedfd64b766a1f);
      int local11_4_m02fedfd64b766a1f = local9_2_m02fedfd64b766a1f * local8_1_m02fedfd64b766a1f + local8_1_m02fedfd64b766a1f / 2 - 64;
      int local12_5_m02fedfd64b766a1f = local10_3_m02fedfd64b766a1f * local8_1_m02fedfd64b766a1f + local8_1_m02fedfd64b766a1f / 2 - 64;
      return new MapItemSavedData(
         local11_4_m02fedfd64b766a1f,
         local12_5_m02fedfd64b766a1f,
         arg2_m02fedfd64b766a1f,
         arg3_m02fedfd64b766a1f,
         arg4_m02fedfd64b766a1f,
         false,
         arg5_m02fedfd64b766a1f
      );
   }

   public void tickCarriedBy(Player arg0_mbb3ae512703dad80, ItemStack arg1_mbb3ae512703dad80) {
      if (!this.carriedByPlayers.containsKey(arg0_mbb3ae512703dad80)) {
         MapItemSavedData.HoldingPlayer local3_1_mbb3ae512703dad80 = new MapItemSavedData.HoldingPlayer(arg0_mbb3ae512703dad80);
         this.carriedByPlayers.put(arg0_mbb3ae512703dad80, local3_1_mbb3ae512703dad80);
         this.carriedBy.add(local3_1_mbb3ae512703dad80);
      }

      Predicate<ItemStack> local3_3_mbb3ae512703dad80 = mapMatcher(arg1_mbb3ae512703dad80);
      if (!arg0_mbb3ae512703dad80.getInventory().contains(local3_3_mbb3ae512703dad80)) {
         this.removeDecoration(arg0_mbb3ae512703dad80.getName().getString());
      }

      for (int local4_5_mbb3ae512703dad80 = 0; local4_5_mbb3ae512703dad80 < this.carriedBy.size(); local4_5_mbb3ae512703dad80++) {
         MapItemSavedData.HoldingPlayer local5_6_mbb3ae512703dad80 = this.carriedBy.get(local4_5_mbb3ae512703dad80);
         Player local6_7_mbb3ae512703dad80 = local5_6_mbb3ae512703dad80.player;
         String local7_8_mbb3ae512703dad80 = local6_7_mbb3ae512703dad80.getName().getString();
         if (!local6_7_mbb3ae512703dad80.isRemoved()
            && (local6_7_mbb3ae512703dad80.getInventory().contains(local3_3_mbb3ae512703dad80) || arg1_mbb3ae512703dad80.isFramed())) {
            if (!arg1_mbb3ae512703dad80.isFramed() && local6_7_mbb3ae512703dad80.level().dimension() == this.dimension && this.trackingPosition) {
               this.addDecoration(
                  MapDecorationTypes.PLAYER,
                  local6_7_mbb3ae512703dad80.level(),
                  local7_8_mbb3ae512703dad80,
                  local6_7_mbb3ae512703dad80.getX(),
                  local6_7_mbb3ae512703dad80.getZ(),
                  local6_7_mbb3ae512703dad80.getYRot(),
                  null
               );
            }
         } else {
            this.carriedByPlayers.remove(local6_7_mbb3ae512703dad80);
            this.carriedBy.remove(local5_6_mbb3ae512703dad80);
            this.removeDecoration(local7_8_mbb3ae512703dad80);
         }

         if (!local6_7_mbb3ae512703dad80.equals(arg0_mbb3ae512703dad80) && hasMapInvisibilityItemEquipped(local6_7_mbb3ae512703dad80)) {
            this.removeDecoration(local7_8_mbb3ae512703dad80);
         }
      }

      if (arg1_mbb3ae512703dad80.isFramed() && this.trackingPosition) {
         ItemFrame local4_14_mbb3ae512703dad80 = arg1_mbb3ae512703dad80.getFrame();
         BlockPos local5_15_mbb3ae512703dad80 = local4_14_mbb3ae512703dad80.getPos();
         MapFrame local6_16_mbb3ae512703dad80 = this.frameMarkers.get(MapFrame.frameId(local5_15_mbb3ae512703dad80));
         if (local6_16_mbb3ae512703dad80 != null
            && local4_14_mbb3ae512703dad80.getId() != local6_16_mbb3ae512703dad80.getEntityId()
            && this.frameMarkers.containsKey(local6_16_mbb3ae512703dad80.getId())) {
            this.removeDecoration(getFrameKey(local6_16_mbb3ae512703dad80.getEntityId()));
         }

         MapFrame local7_18_mbb3ae512703dad80 = new MapFrame(
            local5_15_mbb3ae512703dad80, local4_14_mbb3ae512703dad80.getDirection().get2DDataValue() * 90, local4_14_mbb3ae512703dad80.getId()
         );
         this.addDecoration(
            MapDecorationTypes.FRAME,
            arg0_mbb3ae512703dad80.level(),
            getFrameKey(local4_14_mbb3ae512703dad80.getId()),
            local5_15_mbb3ae512703dad80.getX(),
            local5_15_mbb3ae512703dad80.getZ(),
            local4_14_mbb3ae512703dad80.getDirection().get2DDataValue() * 90,
            null
         );
         this.frameMarkers.put(local7_18_mbb3ae512703dad80.getId(), local7_18_mbb3ae512703dad80);
      }

      MapDecorations local4_20_mbb3ae512703dad80 = arg1_mbb3ae512703dad80.getOrDefault(DataComponents.MAP_DECORATIONS, MapDecorations.EMPTY);
      if (!this.decorations.keySet().containsAll(local4_20_mbb3ae512703dad80.decorations().keySet())) {
         local4_20_mbb3ae512703dad80.decorations()
            .forEach(
               (arg1_m58c2d005a22917d6, arg2_m58c2d005a22917d6) -> {
                  if (!this.decorations.containsKey(arg1_m58c2d005a22917d6)) {
                     this.addDecoration(
                        arg2_m58c2d005a22917d6.type(),
                        arg0_mbb3ae512703dad80.level(),
                        arg1_m58c2d005a22917d6,
                        arg2_m58c2d005a22917d6.x(),
                        arg2_m58c2d005a22917d6.z(),
                        arg2_m58c2d005a22917d6.rotation(),
                        null
                     );
                  }
               }
            );
      }
   }

   private static boolean isInsideMap(float arg0_m7362e5a3da15d019, float arg1_m7362e5a3da15d019) {
      int local2_1_m7362e5a3da15d019 = 63;
      return arg0_m7362e5a3da15d019 >= -63.0F && arg1_m7362e5a3da15d019 >= -63.0F && arg0_m7362e5a3da15d019 <= 63.0F && arg1_m7362e5a3da15d019 <= 63.0F;
   }

   public void addClientSideDecorations(List<MapDecoration> arg0_m4cbf4210d984f124) {
      this.decorations.clear();
      this.trackedDecorationCount = 0;

      for (int local2_1_m4cbf4210d984f124 = 0; local2_1_m4cbf4210d984f124 < arg0_m4cbf4210d984f124.size(); local2_1_m4cbf4210d984f124++) {
         MapDecoration local3_2_m4cbf4210d984f124 = arg0_m4cbf4210d984f124.get(local2_1_m4cbf4210d984f124);
         this.decorations.put("icon-" + local2_1_m4cbf4210d984f124, local3_2_m4cbf4210d984f124);
         if (local3_2_m4cbf4210d984f124.type().value().trackCount()) {
            this.trackedDecorationCount++;
         }
      }
   }

   private void removeDecoration(String arg0_md72bf4cad635ec8e) {
      MapDecoration local2_1_md72bf4cad635ec8e = this.decorations.remove(arg0_md72bf4cad635ec8e);
      if (local2_1_md72bf4cad635ec8e != null && local2_1_md72bf4cad635ec8e.type().value().trackCount()) {
         this.trackedDecorationCount--;
      }

      this.setDecorationsDirty();
   }

   public boolean isTrackedCountOverLimit(int arg0_m9cc277d688337175) {
      return this.trackedDecorationCount >= arg0_m9cc277d688337175;
   }

   private static String getFrameKey(int arg0_m4404dc60fc5d28c6) {
      return "frame-" + arg0_m4404dc60fc5d28c6;
   }

   public MapItemSavedData locked() {
      MapItemSavedData local1_1_m520eefa1f0256b8e = new MapItemSavedData(
         this.centerX, this.centerZ, this.scale, this.trackingPosition, this.unlimitedTracking, true, this.dimension
      );
      local1_1_m520eefa1f0256b8e.bannerMarkers.putAll(this.bannerMarkers);
      local1_1_m520eefa1f0256b8e.decorations.putAll(this.decorations);
      local1_1_m520eefa1f0256b8e.trackedDecorationCount = this.trackedDecorationCount;
      System.arraycopy(this.colors, 0, local1_1_m520eefa1f0256b8e.colors, 0, this.colors.length);
      return local1_1_m520eefa1f0256b8e;
   }

   public void checkBanners(BlockGetter arg0_m2afe2acc8fc63906, int arg1_m2afe2acc8fc63906, int arg2_m2afe2acc8fc63906) {
      Iterator<MapBanner> local4_1_m2afe2acc8fc63906 = this.bannerMarkers.values().iterator();

      while (local4_1_m2afe2acc8fc63906.hasNext()) {
         MapBanner local5_2_m2afe2acc8fc63906 = local4_1_m2afe2acc8fc63906.next();
         if (local5_2_m2afe2acc8fc63906.pos().getX() == arg1_m2afe2acc8fc63906 && local5_2_m2afe2acc8fc63906.pos().getZ() == arg2_m2afe2acc8fc63906) {
            MapBanner local6_3_m2afe2acc8fc63906 = MapBanner.fromWorld(arg0_m2afe2acc8fc63906, local5_2_m2afe2acc8fc63906.pos());
            if (!local5_2_m2afe2acc8fc63906.equals(local6_3_m2afe2acc8fc63906)) {
               local4_1_m2afe2acc8fc63906.remove();
               this.removeDecoration(local5_2_m2afe2acc8fc63906.getId());
            }
         }
      }
   }

   public static MapItemSavedData load(CompoundTag arg0_mad29fafa26e272a7, HolderLookup.Provider arg1_mad29fafa26e272a7) {
      ResourceKey<Level> local2_1_mad29fafa26e272a7 = DimensionType.parseLegacy(new Dynamic<>(NbtOps.INSTANCE, arg0_mad29fafa26e272a7.get("dimension")))
         .resultOrPartial(LOGGER::error)
         .orElseThrow(() -> new IllegalArgumentException("Invalid map dimension: " + arg0_mad29fafa26e272a7.get("dimension")));
      int local3_2_mad29fafa26e272a7 = arg0_mad29fafa26e272a7.getInt("xCenter");
      int local4_3_mad29fafa26e272a7 = arg0_mad29fafa26e272a7.getInt("zCenter");
      byte local5_4_mad29fafa26e272a7 = (byte)Mth.clamp(arg0_mad29fafa26e272a7.getByte("scale"), 0, 4);
      boolean local6_8_mad29fafa26e272a7 = !arg0_mad29fafa26e272a7.contains("trackingPosition", 1) || arg0_mad29fafa26e272a7.getBoolean("trackingPosition");
      boolean local7_9_mad29fafa26e272a7 = arg0_mad29fafa26e272a7.getBoolean("unlimitedTracking");
      boolean local8_10_mad29fafa26e272a7 = arg0_mad29fafa26e272a7.getBoolean("locked");
      MapItemSavedData local9_11_mad29fafa26e272a7 = new MapItemSavedData(
         local3_2_mad29fafa26e272a7,
         local4_3_mad29fafa26e272a7,
         local5_4_mad29fafa26e272a7,
         local6_8_mad29fafa26e272a7,
         local7_9_mad29fafa26e272a7,
         local8_10_mad29fafa26e272a7,
         local2_1_mad29fafa26e272a7
      );
      byte[] local10_12_mad29fafa26e272a7 = arg0_mad29fafa26e272a7.getByteArray("colors");
      if (local10_12_mad29fafa26e272a7.length == 16384) {
         local9_11_mad29fafa26e272a7.colors = local10_12_mad29fafa26e272a7;
      }

      RegistryOps<Tag> local11_14_mad29fafa26e272a7 = arg1_mad29fafa26e272a7.createSerializationContext(NbtOps.INSTANCE);

      for (MapBanner local13_16_mad29fafa26e272a7 : MapBanner.LIST_CODEC
         .parse(local11_14_mad29fafa26e272a7, arg0_mad29fafa26e272a7.get("banners"))
         .resultOrPartial(arg0_m8d95d0fa8176ab00 -> LOGGER.warn("Failed to parse map banner: '{}'", arg0_m8d95d0fa8176ab00))
         .orElse(List.of())) {
         local9_11_mad29fafa26e272a7.bannerMarkers.put(local13_16_mad29fafa26e272a7.getId(), local13_16_mad29fafa26e272a7);
         local9_11_mad29fafa26e272a7.addDecoration(
            local13_16_mad29fafa26e272a7.getDecoration(),
            null,
            local13_16_mad29fafa26e272a7.getId(),
            local13_16_mad29fafa26e272a7.pos().getX(),
            local13_16_mad29fafa26e272a7.pos().getZ(),
            180.0,
            local13_16_mad29fafa26e272a7.name().orElse(null)
         );
      }

      ListTag local12_19_mad29fafa26e272a7 = arg0_mad29fafa26e272a7.getList("frames", 10);

      for (int local13_20_mad29fafa26e272a7 = 0; local13_20_mad29fafa26e272a7 < local12_19_mad29fafa26e272a7.size(); local13_20_mad29fafa26e272a7++) {
         MapFrame local14_21_mad29fafa26e272a7 = MapFrame.load(local12_19_mad29fafa26e272a7.getCompound(local13_20_mad29fafa26e272a7));
         if (local14_21_mad29fafa26e272a7 != null) {
            local9_11_mad29fafa26e272a7.frameMarkers.put(local14_21_mad29fafa26e272a7.getId(), local14_21_mad29fafa26e272a7);
            local9_11_mad29fafa26e272a7.addDecoration(
               MapDecorationTypes.FRAME,
               null,
               getFrameKey(local14_21_mad29fafa26e272a7.getEntityId()),
               local14_21_mad29fafa26e272a7.getPos().getX(),
               local14_21_mad29fafa26e272a7.getPos().getZ(),
               local14_21_mad29fafa26e272a7.getRotation(),
               null
            );
         }
      }

      return local9_11_mad29fafa26e272a7;
   }

   public static MapItemSavedData createForClient(byte arg0_mc4d20434ac9e6f8e, boolean arg1_mc4d20434ac9e6f8e, ResourceKey<Level> arg2_mc4d20434ac9e6f8e) {
      return new MapItemSavedData(0, 0, arg0_mc4d20434ac9e6f8e, false, false, arg1_mc4d20434ac9e6f8e, arg2_mc4d20434ac9e6f8e);
   }

   private static boolean hasMapInvisibilityItemEquipped(Player arg0_m3f47e99373bcad7f) {
      for (EquipmentSlot local4_2_m3f47e99373bcad7f : EquipmentSlot.values()) {
         if (local4_2_m3f47e99373bcad7f != EquipmentSlot.MAINHAND
            && local4_2_m3f47e99373bcad7f != EquipmentSlot.OFFHAND
            && arg0_m3f47e99373bcad7f.getItemBySlot(local4_2_m3f47e99373bcad7f).is(ItemTags.MAP_INVISIBILITY_EQUIPMENT)) {
            return true;
         }
      }

      return false;
   }

   public static SavedData.Factory<MapItemSavedData> factory() {
      return new SavedData.Factory<>(() -> {
         throw new IllegalStateException("Should never create an empty map saved data");
      }, MapItemSavedData::load, DataFixTypes.SAVED_DATA_MAP_DATA);
   }

   public MapItemSavedData scaled() {
      return createFresh(this.centerX, this.centerZ, (byte)Mth.clamp(this.scale + 1, 0, 4), this.trackingPosition, this.unlimitedTracking, this.dimension);
   }

   public void setColor(int arg0_mbf4c75362ced9ff2, int arg1_mbf4c75362ced9ff2, byte arg2_mbf4c75362ced9ff2) {
      this.colors[arg0_mbf4c75362ced9ff2 + arg1_mbf4c75362ced9ff2 * 128] = arg2_mbf4c75362ced9ff2;
      this.setColorsDirty(arg0_mbf4c75362ced9ff2, arg1_mbf4c75362ced9ff2);
   }

   @Nullable
   private Pair<Holder<MapDecorationType>, Byte> playerDecorationTypeAndRotation(
      Holder<MapDecorationType> arg0_mc0616124185c7b15,
      @Nullable LevelAccessor arg1_mc0616124185c7b15,
      double arg2_mc0616124185c7b15,
      float arg3_mc0616124185c7b15,
      float arg4_mc0616124185c7b15
   ) {
      if (isInsideMap(arg3_mc0616124185c7b15, arg4_mc0616124185c7b15)) {
         return Pair.of(arg0_mc0616124185c7b15, this.calculateRotation(arg1_mc0616124185c7b15, arg2_mc0616124185c7b15));
      }

      Holder<MapDecorationType> local7_2_mc0616124185c7b15 = this.decorationTypeForPlayerOutsideMap(arg3_mc0616124185c7b15, arg4_mc0616124185c7b15);
      return local7_2_mc0616124185c7b15 == null ? null : Pair.of(local7_2_mc0616124185c7b15, (byte)0);
   }

   private void addDecoration(
      Holder<MapDecorationType> arg0_m65f5948930c0e65a,
      @Nullable LevelAccessor arg1_m65f5948930c0e65a,
      String arg2_m65f5948930c0e65a,
      double arg3_m65f5948930c0e65a,
      double arg4_m65f5948930c0e65a,
      double arg5_m65f5948930c0e65a,
      @Nullable Component arg6_m65f5948930c0e65a
   ) {
      int local11_1_m65f5948930c0e65a = 1 << this.scale;
      float local12_2_m65f5948930c0e65a = (float)(arg3_m65f5948930c0e65a - this.centerX) / local11_1_m65f5948930c0e65a;
      float local13_3_m65f5948930c0e65a = (float)(arg4_m65f5948930c0e65a - this.centerZ) / local11_1_m65f5948930c0e65a;
      MapItemSavedData.MapDecorationLocation local14_4_m65f5948930c0e65a = this.calculateDecorationLocationAndType(
         arg0_m65f5948930c0e65a, arg1_m65f5948930c0e65a, arg5_m65f5948930c0e65a, local12_2_m65f5948930c0e65a, local13_3_m65f5948930c0e65a
      );
      if (local14_4_m65f5948930c0e65a == null) {
         this.removeDecoration(arg2_m65f5948930c0e65a);
      } else {
         MapDecoration local15_6_m65f5948930c0e65a = new MapDecoration(
            local14_4_m65f5948930c0e65a.type(),
            local14_4_m65f5948930c0e65a.x(),
            local14_4_m65f5948930c0e65a.y(),
            local14_4_m65f5948930c0e65a.rot(),
            Optional.ofNullable(arg6_m65f5948930c0e65a)
         );
         MapDecoration local16_7_m65f5948930c0e65a = this.decorations.put(arg2_m65f5948930c0e65a, local15_6_m65f5948930c0e65a);
         if (!local15_6_m65f5948930c0e65a.equals(local16_7_m65f5948930c0e65a)) {
            if (local16_7_m65f5948930c0e65a != null && local16_7_m65f5948930c0e65a.type().value().trackCount()) {
               this.trackedDecorationCount--;
            }

            if (local14_4_m65f5948930c0e65a.type().value().trackCount()) {
               this.trackedDecorationCount++;
            }

            this.setDecorationsDirty();
         }
      }
   }

   public boolean isExplorationMap() {
      for (MapDecoration local2_2_meac0131633fc9edc : this.decorations.values()) {
         if (local2_2_meac0131633fc9edc.type().value().explorationMapElement()) {
            return true;
         }
      }

      return false;
   }

   @Nullable
   private Holder<MapDecorationType> decorationTypeForPlayerOutsideMap(float arg0_mdc9214cee942376c, float arg1_mdc9214cee942376c) {
      int local3_1_mdc9214cee942376c = 320;
      boolean local4_4_mdc9214cee942376c = Math.abs(arg0_mdc9214cee942376c) < 320.0F && Math.abs(arg1_mdc9214cee942376c) < 320.0F;
      if (local4_4_mdc9214cee942376c) {
         return MapDecorationTypes.PLAYER_OFF_MAP;
      } else {
         return this.unlimitedTracking ? MapDecorationTypes.PLAYER_OFF_LIMITS : null;
      }
   }

   public MapItemSavedData.HoldingPlayer getHoldingPlayer(Player arg0_m0faf03d573c798c5) {
      MapItemSavedData.HoldingPlayer local2_1_m0faf03d573c798c5 = this.carriedByPlayers.get(arg0_m0faf03d573c798c5);
      if (local2_1_m0faf03d573c798c5 == null) {
         local2_1_m0faf03d573c798c5 = new MapItemSavedData.HoldingPlayer(arg0_m0faf03d573c798c5);
         this.carriedByPlayers.put(arg0_m0faf03d573c798c5, local2_1_m0faf03d573c798c5);
         this.carriedBy.add(local2_1_m0faf03d573c798c5);
      }

      return local2_1_m0faf03d573c798c5;
   }

   public boolean updateColor(int arg0_m04b1a1f7d58fdb36, int arg1_m04b1a1f7d58fdb36, byte arg2_m04b1a1f7d58fdb36) {
      byte local4_1_m04b1a1f7d58fdb36 = this.colors[arg0_m04b1a1f7d58fdb36 + arg1_m04b1a1f7d58fdb36 * 128];
      if (local4_1_m04b1a1f7d58fdb36 != arg2_m04b1a1f7d58fdb36) {
         this.setColor(arg0_m04b1a1f7d58fdb36, arg1_m04b1a1f7d58fdb36, arg2_m04b1a1f7d58fdb36);
         return true;
      } else {
         return false;
      }
   }

   private byte calculateRotation(@Nullable LevelAccessor arg0_me87678c6c5e5122b, double arg1_me87678c6c5e5122b) {
      if (this.dimension == Level.NETHER && arg0_me87678c6c5e5122b != null) {
         int local4_1_me87678c6c5e5122b = (int)(arg0_me87678c6c5e5122b.getLevelData().getDayTime() / 10L);
         return (byte)(local4_1_me87678c6c5e5122b * local4_1_me87678c6c5e5122b * 34187121 + local4_1_me87678c6c5e5122b * 121 >> 15 & 15);
      } else {
         double local4_5_me87678c6c5e5122b = arg1_me87678c6c5e5122b < 0.0 ? arg1_me87678c6c5e5122b - 8.0 : arg1_me87678c6c5e5122b + 8.0;
         return (byte)(local4_5_me87678c6c5e5122b * 16.0 / 360.0);
      }
   }

   public static void addTargetDecoration(
      ItemStack arg0_m168726e554c3de56, BlockPos arg1_m168726e554c3de56, String arg2_m168726e554c3de56, Holder<MapDecorationType> arg3_m168726e554c3de56
   ) {
      MapDecorations.Entry local4_1_m168726e554c3de56 = new MapDecorations.Entry(
         arg3_m168726e554c3de56, arg1_m168726e554c3de56.getX(), arg1_m168726e554c3de56.getZ(), 180.0F
      );
      arg0_m168726e554c3de56.update(
         DataComponents.MAP_DECORATIONS,
         MapDecorations.EMPTY,
         arg2_m0f58dbfefc28a1c1 -> arg2_m0f58dbfefc28a1c1.withDecoration(arg2_m168726e554c3de56, local4_1_m168726e554c3de56)
      );
      if (arg3_m168726e554c3de56.value().hasMapColor()) {
         arg0_m168726e554c3de56.set(DataComponents.MAP_COLOR, new MapItemColor(arg3_m168726e554c3de56.value().mapColor()));
      }
   }

   @Override
   public CompoundTag save(CompoundTag arg0_m77ad2d83ca6cf690, HolderLookup.Provider arg1_m77ad2d83ca6cf690) {
      ResourceLocation.CODEC
         .encodeStart(NbtOps.INSTANCE, this.dimension.location())
         .resultOrPartial(LOGGER::error)
         .ifPresent(arg1_m72ea77717a93411b -> arg0_m77ad2d83ca6cf690.put("dimension", arg1_m72ea77717a93411b));
      arg0_m77ad2d83ca6cf690.putInt("xCenter", this.centerX);
      arg0_m77ad2d83ca6cf690.putInt("zCenter", this.centerZ);
      arg0_m77ad2d83ca6cf690.putByte("scale", this.scale);
      arg0_m77ad2d83ca6cf690.putByteArray("colors", this.colors);
      arg0_m77ad2d83ca6cf690.putBoolean("trackingPosition", this.trackingPosition);
      arg0_m77ad2d83ca6cf690.putBoolean("unlimitedTracking", this.unlimitedTracking);
      arg0_m77ad2d83ca6cf690.putBoolean("locked", this.locked);
      RegistryOps<Tag> local3_1_m77ad2d83ca6cf690 = arg1_m77ad2d83ca6cf690.createSerializationContext(NbtOps.INSTANCE);
      arg0_m77ad2d83ca6cf690.put("banners", MapBanner.LIST_CODEC.encodeStart(local3_1_m77ad2d83ca6cf690, List.copyOf(this.bannerMarkers.values())).getOrThrow());
      ListTag local4_2_m77ad2d83ca6cf690 = new ListTag();

      for (MapFrame local6_4_m77ad2d83ca6cf690 : this.frameMarkers.values()) {
         local4_2_m77ad2d83ca6cf690.add(local6_4_m77ad2d83ca6cf690.save());
      }

      arg0_m77ad2d83ca6cf690.put("frames", local4_2_m77ad2d83ca6cf690);
      return arg0_m77ad2d83ca6cf690;
   }

   private void setColorsDirty(int arg0_m2d0f3aa91f70205c, int arg1_m2d0f3aa91f70205c) {
      this.setDirty();

      for (MapItemSavedData.HoldingPlayer local4_2_m2d0f3aa91f70205c : this.carriedBy) {
         local4_2_m2d0f3aa91f70205c.markColorsDirty(arg0_m2d0f3aa91f70205c, arg1_m2d0f3aa91f70205c);
      }
   }

   private void setDecorationsDirty() {
      this.setDirty();
      this.carriedBy.forEach(MapItemSavedData.HoldingPlayer::markDecorationsDirty);
   }

   private static Predicate<ItemStack> mapMatcher(ItemStack arg0_m92a194d7d29635bd) {
      MapId local1_1_m92a194d7d29635bd = arg0_m92a194d7d29635bd.get(DataComponents.MAP_ID);
      return arg2_m13075651ceee63d9 -> arg2_m13075651ceee63d9 == arg0_m92a194d7d29635bd
         ? true
         : arg2_m13075651ceee63d9.is(arg0_m92a194d7d29635bd.getItem())
            && Objects.equals(local1_1_m92a194d7d29635bd, arg2_m13075651ceee63d9.get(DataComponents.MAP_ID));
   }

   public class HoldingPlayer {
      public final Player player;
      private boolean dirtyData = true;
      private int minDirtyX;
      private int minDirtyY;
      private int maxDirtyX = 127;
      private int maxDirtyY = 127;
      private boolean dirtyDecorations = true;
      private int tick;
      public int step;

      HoldingPlayer(Player arg1_mf4237a00c2e2f044) {
         this.player = arg1_mf4237a00c2e2f044;
      }

      private void markDecorationsDirty() {
         this.dirtyDecorations = true;
      }

      @Nullable
      Packet<?> nextUpdatePacket(MapId arg0_m568f990a6b266601) {
         MapItemSavedData.MapPatch local2_1_m568f990a6b266601;
         if (this.dirtyData) {
            this.dirtyData = false;
            local2_1_m568f990a6b266601 = this.createPatch();
         } else {
            local2_1_m568f990a6b266601 = null;
         }

         Collection<MapDecoration> local3_4_m568f990a6b266601;
         if (this.dirtyDecorations && this.tick++ % 5 == 0) {
            this.dirtyDecorations = false;
            local3_4_m568f990a6b266601 = MapItemSavedData.this.decorations.values();
         } else {
            local3_4_m568f990a6b266601 = null;
         }

         return local3_4_m568f990a6b266601 == null && local2_1_m568f990a6b266601 == null
            ? null
            : new ClientboundMapItemDataPacket(
               arg0_m568f990a6b266601, MapItemSavedData.this.scale, MapItemSavedData.this.locked, local3_4_m568f990a6b266601, local2_1_m568f990a6b266601
            );
      }

      private MapItemSavedData.MapPatch createPatch() {
         int local1_1_m9ca340e54fa15885 = this.minDirtyX;
         int local2_2_m9ca340e54fa15885 = this.minDirtyY;
         int local3_3_m9ca340e54fa15885 = this.maxDirtyX + 1 - this.minDirtyX;
         int local4_4_m9ca340e54fa15885 = this.maxDirtyY + 1 - this.minDirtyY;
         byte[] local5_5_m9ca340e54fa15885 = new byte[local3_3_m9ca340e54fa15885 * local4_4_m9ca340e54fa15885];

         for (int local6_6_m9ca340e54fa15885 = 0; local6_6_m9ca340e54fa15885 < local3_3_m9ca340e54fa15885; local6_6_m9ca340e54fa15885++) {
            for (int local7_7_m9ca340e54fa15885 = 0; local7_7_m9ca340e54fa15885 < local4_4_m9ca340e54fa15885; local7_7_m9ca340e54fa15885++) {
               local5_5_m9ca340e54fa15885[local6_6_m9ca340e54fa15885 + local7_7_m9ca340e54fa15885 * local3_3_m9ca340e54fa15885] = MapItemSavedData.this.colors[local1_1_m9ca340e54fa15885
                  + local6_6_m9ca340e54fa15885
                  + (local2_2_m9ca340e54fa15885 + local7_7_m9ca340e54fa15885) * 128];
            }
         }

         return new MapItemSavedData.MapPatch(
            local1_1_m9ca340e54fa15885, local2_2_m9ca340e54fa15885, local3_3_m9ca340e54fa15885, local4_4_m9ca340e54fa15885, local5_5_m9ca340e54fa15885
         );
      }

      void markColorsDirty(int arg0_m40ad0c3771869daa, int arg1_m40ad0c3771869daa) {
         if (this.dirtyData) {
            this.minDirtyX = Math.min(this.minDirtyX, arg0_m40ad0c3771869daa);
            this.minDirtyY = Math.min(this.minDirtyY, arg1_m40ad0c3771869daa);
            this.maxDirtyX = Math.max(this.maxDirtyX, arg0_m40ad0c3771869daa);
            this.maxDirtyY = Math.max(this.maxDirtyY, arg1_m40ad0c3771869daa);
         } else {
            this.dirtyData = true;
            this.minDirtyX = arg0_m40ad0c3771869daa;
            this.minDirtyY = arg1_m40ad0c3771869daa;
            this.maxDirtyX = arg0_m40ad0c3771869daa;
            this.maxDirtyY = arg1_m40ad0c3771869daa;
         }
      }
   }

   record MapDecorationLocation(Holder<MapDecorationType> type, byte x, byte y, byte rot) {
   }

   public record MapPatch(int startX, int startY, int width, int height, byte[] mapColors) {
      public static final StreamCodec<ByteBuf, Optional<MapItemSavedData.MapPatch>> STREAM_CODEC = StreamCodec.of(
         MapItemSavedData.MapPatch::write, MapItemSavedData.MapPatch::read
      );

      public void applyToMap(MapItemSavedData arg0_m656d9f13257d17a9) {
         for (int local2_1_m656d9f13257d17a9 = 0; local2_1_m656d9f13257d17a9 < this.width; local2_1_m656d9f13257d17a9++) {
            for (int local3_2_m656d9f13257d17a9 = 0; local3_2_m656d9f13257d17a9 < this.height; local3_2_m656d9f13257d17a9++) {
               arg0_m656d9f13257d17a9.setColor(
                  this.startX + local2_1_m656d9f13257d17a9,
                  this.startY + local3_2_m656d9f13257d17a9,
                  this.mapColors[local2_1_m656d9f13257d17a9 + local3_2_m656d9f13257d17a9 * this.width]
               );
            }
         }
      }

      private static Optional<MapItemSavedData.MapPatch> read(ByteBuf arg0_m32d068d1b741536c) {
         int local1_1_m32d068d1b741536c = arg0_m32d068d1b741536c.readUnsignedByte();
         if (local1_1_m32d068d1b741536c > 0) {
            int local2_2_m32d068d1b741536c = arg0_m32d068d1b741536c.readUnsignedByte();
            int local3_3_m32d068d1b741536c = arg0_m32d068d1b741536c.readUnsignedByte();
            int local4_4_m32d068d1b741536c = arg0_m32d068d1b741536c.readUnsignedByte();
            byte[] local5_5_m32d068d1b741536c = FriendlyByteBuf.readByteArray(arg0_m32d068d1b741536c);
            return Optional.of(
               new MapItemSavedData.MapPatch(
                  local3_3_m32d068d1b741536c, local4_4_m32d068d1b741536c, local1_1_m32d068d1b741536c, local2_2_m32d068d1b741536c, local5_5_m32d068d1b741536c
               )
            );
         } else {
            return Optional.empty();
         }
      }

      private static void write(ByteBuf arg0_m211f7881a985498a, Optional<MapItemSavedData.MapPatch> arg1_m211f7881a985498a) {
         if (arg1_m211f7881a985498a.isPresent()) {
            MapItemSavedData.MapPatch local2_1_m211f7881a985498a = arg1_m211f7881a985498a.get();
            arg0_m211f7881a985498a.writeByte(local2_1_m211f7881a985498a.width);
            arg0_m211f7881a985498a.writeByte(local2_1_m211f7881a985498a.height);
            arg0_m211f7881a985498a.writeByte(local2_1_m211f7881a985498a.startX);
            arg0_m211f7881a985498a.writeByte(local2_1_m211f7881a985498a.startY);
            FriendlyByteBuf.writeByteArray(arg0_m211f7881a985498a, local2_1_m211f7881a985498a.mapColors);
         } else {
            arg0_m211f7881a985498a.writeByte(0);
         }
      }
   }
}
