package net.minecraft.world.entity.raid;

import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

public class Raids extends SavedData {
   private static final String RAID_FILE_ID = "raids";
   private final Map<Integer, Raid> raidMap = Maps.newHashMap();
   private final ServerLevel level;
   private int nextAvailableID;
   private int tick;

   public Raid get(int arg0_me65097d68c204e67) {
      return this.raidMap.get(arg0_me65097d68c204e67);
   }

   public void tick() {
      this.tick++;
      Iterator<Raid> local1_1_m884f5b071fd45ea6 = this.raidMap.values().iterator();

      while (local1_1_m884f5b071fd45ea6.hasNext()) {
         Raid local2_2_m884f5b071fd45ea6 = local1_1_m884f5b071fd45ea6.next();
         if (this.level.getGameRules().getBoolean(GameRules.RULE_DISABLE_RAIDS)) {
            local2_2_m884f5b071fd45ea6.stop();
         }

         if (local2_2_m884f5b071fd45ea6.isStopped()) {
            local1_1_m884f5b071fd45ea6.remove();
            this.setDirty();
         } else {
            local2_2_m884f5b071fd45ea6.tick();
         }
      }

      if (this.tick % 200 == 0) {
         this.setDirty();
      }

      DebugPackets.sendRaids(this.level, this.raidMap.values());
   }

   @Nullable
   public Raid getNearbyRaid(BlockPos arg0_maf59350d32b4c478, int arg1_maf59350d32b4c478) {
      Raid local3_1_maf59350d32b4c478 = null;
      double local4_2_maf59350d32b4c478 = arg1_maf59350d32b4c478;

      for (Raid local7_4_maf59350d32b4c478 : this.raidMap.values()) {
         double local8_5_maf59350d32b4c478 = local7_4_maf59350d32b4c478.getCenter().distSqr(arg0_maf59350d32b4c478);
         if (local7_4_maf59350d32b4c478.isActive() && local8_5_maf59350d32b4c478 < local4_2_maf59350d32b4c478) {
            local3_1_maf59350d32b4c478 = local7_4_maf59350d32b4c478;
            local4_2_maf59350d32b4c478 = local8_5_maf59350d32b4c478;
         }
      }

      return local3_1_maf59350d32b4c478;
   }

   public static boolean canJoinRaid(Raider arg0_m7391f52e62d6cb04, Raid arg1_m7391f52e62d6cb04) {
      return arg0_m7391f52e62d6cb04 != null && arg1_m7391f52e62d6cb04 != null && arg1_m7391f52e62d6cb04.getLevel() != null
         ? arg0_m7391f52e62d6cb04.isAlive()
            && arg0_m7391f52e62d6cb04.canJoinRaid()
            && arg0_m7391f52e62d6cb04.getNoActionTime() <= 2400
            && arg0_m7391f52e62d6cb04.level().dimensionType() == arg1_m7391f52e62d6cb04.getLevel().dimensionType()
         : false;
   }

   @Nullable
   public Raid createOrExtendRaid(ServerPlayer arg0_m508525b7a32933c8, BlockPos arg1_m508525b7a32933c8) {
      if (arg0_m508525b7a32933c8.isSpectator()) {
         return null;
      }

      if (this.level.getGameRules().getBoolean(GameRules.RULE_DISABLE_RAIDS)) {
         return null;
      }

      DimensionType local3_3_m508525b7a32933c8 = arg0_m508525b7a32933c8.level().dimensionType();
      if (!local3_3_m508525b7a32933c8.hasRaids()) {
         return null;
      }

      List<PoiRecord> local4_5_m508525b7a32933c8 = this.level
         .getPoiManager()
         .getInRange(arg0_mf9341eb63e3f8b29 -> arg0_mf9341eb63e3f8b29.is(PoiTypeTags.VILLAGE), arg1_m508525b7a32933c8, 64, PoiManager.Occupancy.IS_OCCUPIED)
         .toList();
      int local5_6_m508525b7a32933c8 = 0;
      Vec3 local6_7_m508525b7a32933c8 = Vec3.ZERO;

      for (PoiRecord local8_9_m508525b7a32933c8 : local4_5_m508525b7a32933c8) {
         BlockPos local9_10_m508525b7a32933c8 = local8_9_m508525b7a32933c8.getPos();
         local6_7_m508525b7a32933c8 = local6_7_m508525b7a32933c8.add(
            local9_10_m508525b7a32933c8.getX(), local9_10_m508525b7a32933c8.getY(), local9_10_m508525b7a32933c8.getZ()
         );
         local5_6_m508525b7a32933c8++;
      }

      BlockPos local7_13_m508525b7a32933c8;
      if (local5_6_m508525b7a32933c8 > 0) {
         local6_7_m508525b7a32933c8 = local6_7_m508525b7a32933c8.scale(1.0 / local5_6_m508525b7a32933c8);
         local7_13_m508525b7a32933c8 = BlockPos.containing(local6_7_m508525b7a32933c8);
      } else {
         local7_13_m508525b7a32933c8 = arg1_m508525b7a32933c8;
      }

      Raid local8_16_m508525b7a32933c8 = this.getOrCreateRaid(arg0_m508525b7a32933c8.serverLevel(), local7_13_m508525b7a32933c8);
      if (!local8_16_m508525b7a32933c8.isStarted() && !this.raidMap.containsKey(local8_16_m508525b7a32933c8.getId())) {
         this.raidMap.put(local8_16_m508525b7a32933c8.getId(), local8_16_m508525b7a32933c8);
      }

      if (!local8_16_m508525b7a32933c8.isStarted() || local8_16_m508525b7a32933c8.getRaidOmenLevel() < local8_16_m508525b7a32933c8.getMaxRaidOmenLevel()) {
         local8_16_m508525b7a32933c8.absorbRaidOmen(arg0_m508525b7a32933c8);
      }

      this.setDirty();
      return local8_16_m508525b7a32933c8;
   }

   private Raid getOrCreateRaid(ServerLevel arg0_m1b90160b21aecac7, BlockPos arg1_m1b90160b21aecac7) {
      Raid local3_1_m1b90160b21aecac7 = arg0_m1b90160b21aecac7.getRaidAt(arg1_m1b90160b21aecac7);
      return local3_1_m1b90160b21aecac7 != null ? local3_1_m1b90160b21aecac7 : new Raid(this.getUniqueId(), arg0_m1b90160b21aecac7, arg1_m1b90160b21aecac7);
   }

   public Raids(ServerLevel arg0_m344cd8010973124e) {
      this.level = arg0_m344cd8010973124e;
      this.nextAvailableID = 1;
      this.setDirty();
   }

   public static SavedData.Factory<Raids> factory(ServerLevel arg0_maf327bc0fb3bb597) {
      return new SavedData.Factory<>(
         () -> new Raids(arg0_maf327bc0fb3bb597),
         (arg1_mc0729dee20ee89df, arg2_mc0729dee20ee89df) -> load(arg0_maf327bc0fb3bb597, arg1_mc0729dee20ee89df),
         DataFixTypes.SAVED_DATA_RAIDS
      );
   }

   public static String getFileId(Holder<DimensionType> arg0_mc168f6a63810b590) {
      return arg0_mc168f6a63810b590.is(BuiltinDimensionTypes.END) ? "raids_end" : "raids";
   }

   public static Raids load(ServerLevel arg0_ma34340267ca9a0a7, CompoundTag arg1_ma34340267ca9a0a7) {
      Raids local2_1_ma34340267ca9a0a7 = new Raids(arg0_ma34340267ca9a0a7);
      local2_1_ma34340267ca9a0a7.nextAvailableID = arg1_ma34340267ca9a0a7.getInt("NextAvailableID");
      local2_1_ma34340267ca9a0a7.tick = arg1_ma34340267ca9a0a7.getInt("Tick");
      ListTag local3_2_ma34340267ca9a0a7 = arg1_ma34340267ca9a0a7.getList("Raids", 10);

      for (int local4_3_ma34340267ca9a0a7 = 0; local4_3_ma34340267ca9a0a7 < local3_2_ma34340267ca9a0a7.size(); local4_3_ma34340267ca9a0a7++) {
         CompoundTag local5_4_ma34340267ca9a0a7 = local3_2_ma34340267ca9a0a7.getCompound(local4_3_ma34340267ca9a0a7);
         Raid local6_5_ma34340267ca9a0a7 = new Raid(arg0_ma34340267ca9a0a7, local5_4_ma34340267ca9a0a7);
         local2_1_ma34340267ca9a0a7.raidMap.put(local6_5_ma34340267ca9a0a7.getId(), local6_5_ma34340267ca9a0a7);
      }

      return local2_1_ma34340267ca9a0a7;
   }

   private int getUniqueId() {
      return ++this.nextAvailableID;
   }

   @Override
   public CompoundTag save(CompoundTag arg0_mae1e51010e4554ee, HolderLookup.Provider arg1_mae1e51010e4554ee) {
      arg0_mae1e51010e4554ee.putInt("NextAvailableID", this.nextAvailableID);
      arg0_mae1e51010e4554ee.putInt("Tick", this.tick);
      ListTag local3_1_mae1e51010e4554ee = new ListTag();

      for (Raid local5_3_mae1e51010e4554ee : this.raidMap.values()) {
         CompoundTag local6_4_mae1e51010e4554ee = new CompoundTag();
         local5_3_mae1e51010e4554ee.save(local6_4_mae1e51010e4554ee);
         local3_1_mae1e51010e4554ee.add(local6_4_mae1e51010e4554ee);
      }

      arg0_mae1e51010e4554ee.put("Raids", local3_1_mae1e51010e4554ee);
      return arg0_mae1e51010e4554ee;
   }
}
