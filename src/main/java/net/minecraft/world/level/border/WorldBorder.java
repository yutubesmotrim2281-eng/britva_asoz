package net.minecraft.world.level.border;

import com.google.common.collect.Lists;
import com.mojang.serialization.DynamicLike;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WorldBorder {
   public static final double MAX_SIZE = 5.999997E7F;
   public static final double MAX_CENTER_COORDINATE = 2.9999984E7;
   private final List<BorderChangeListener> listeners = Lists.newArrayList();
   private double damagePerBlock = 0.2;
   private double damageSafeZone = 5.0;
   private int warningTime = 15;
   private int warningBlocks = 5;
   private double centerX;
   private double centerZ;
   int absoluteMaxSize = 29999984;
   private WorldBorder.BorderExtent extent = new WorldBorder.StaticBorderExtent(5.999997E7F);
   public static final WorldBorder.Settings DEFAULT_SETTINGS = new WorldBorder.Settings(0.0, 0.0, 0.2, 5.0, 5, 15, 5.999997E7F, 0L, 0.0);

   public void setDamagePerBlock(double arg0_m0d0370a7d1462ce6) {
      this.damagePerBlock = arg0_m0d0370a7d1462ce6;

      for (BorderChangeListener local4_2_m0d0370a7d1462ce6 : this.getListeners()) {
         local4_2_m0d0370a7d1462ce6.onBorderSetDamagePerBlock(this, arg0_m0d0370a7d1462ce6);
      }
   }

   public void lerpSizeBetween(double arg0_m7ffadf1ea99803aa, double arg1_m7ffadf1ea99803aa, long arg2_m7ffadf1ea99803aa) {
      this.extent = arg0_m7ffadf1ea99803aa == arg1_m7ffadf1ea99803aa
         ? new WorldBorder.StaticBorderExtent(arg1_m7ffadf1ea99803aa)
         : new WorldBorder.MovingBorderExtent(arg0_m7ffadf1ea99803aa, arg1_m7ffadf1ea99803aa, arg2_m7ffadf1ea99803aa);

      for (BorderChangeListener local8_4_m7ffadf1ea99803aa : this.getListeners()) {
         local8_4_m7ffadf1ea99803aa.onBorderSizeLerping(this, arg0_m7ffadf1ea99803aa, arg1_m7ffadf1ea99803aa, arg2_m7ffadf1ea99803aa);
      }
   }

   public double getMinZ() {
      return this.extent.getMinZ();
   }

   public double getDamagePerBlock() {
      return this.damagePerBlock;
   }

   public BlockPos clampToBounds(Vec3 arg0_m4fc284f1097f6d60) {
      return this.clampToBounds(arg0_m4fc284f1097f6d60.x(), arg0_m4fc284f1097f6d60.y(), arg0_m4fc284f1097f6d60.z());
   }

   public double getMinX() {
      return this.extent.getMinX();
   }

   public double getCenterX() {
      return this.centerX;
   }

   public VoxelShape getCollisionShape() {
      return this.extent.getCollisionShape();
   }

   public long getLerpRemainingTime() {
      return this.extent.getLerpRemainingTime();
   }

   public void setAbsoluteMaxSize(int arg0_m7bbeba41e2b4d0e0) {
      this.absoluteMaxSize = arg0_m7bbeba41e2b4d0e0;
      this.extent.onAbsoluteMaxSizeChange();
   }

   public BlockPos clampToBounds(BlockPos arg0_m6d259abe32d1e1ca) {
      return this.clampToBounds(arg0_m6d259abe32d1e1ca.getX(), arg0_m6d259abe32d1e1ca.getY(), arg0_m6d259abe32d1e1ca.getZ());
   }

   public WorldBorder.Settings createSettings() {
      return new WorldBorder.Settings(this);
   }

   public double getDistanceToBorder(Entity arg0_m001e6e95bd8fb02b) {
      return this.getDistanceToBorder(arg0_m001e6e95bd8fb02b.getX(), arg0_m001e6e95bd8fb02b.getZ());
   }

   public BorderStatus getStatus() {
      return this.extent.getStatus();
   }

   public Vec3 clampVec3ToBound(double arg0_m71b289736e6ec299, double arg1_m71b289736e6ec299, double arg2_m71b289736e6ec299) {
      return new Vec3(
         Mth.clamp(arg0_m71b289736e6ec299, this.getMinX(), this.getMaxX() - 1.0E-5F),
         arg1_m71b289736e6ec299,
         Mth.clamp(arg2_m71b289736e6ec299, this.getMinZ(), this.getMaxZ() - 1.0E-5F)
      );
   }

   public void setWarningBlocks(int arg0_m60c4e2ee69a17bb9) {
      this.warningBlocks = arg0_m60c4e2ee69a17bb9;

      for (BorderChangeListener local3_2_m60c4e2ee69a17bb9 : this.getListeners()) {
         local3_2_m60c4e2ee69a17bb9.onBorderSetWarningBlocks(this, arg0_m60c4e2ee69a17bb9);
      }
   }

   protected List<BorderChangeListener> getListeners() {
      return Lists.newArrayList(this.listeners);
   }

   public int getWarningBlocks() {
      return this.warningBlocks;
   }

   public void removeListener(BorderChangeListener arg0_m8effc5beb948863f) {
      this.listeners.remove(arg0_m8effc5beb948863f);
   }

   public int getAbsoluteMaxSize() {
      return this.absoluteMaxSize;
   }

   public BlockPos clampToBounds(double arg0_md67807d092a77eb1, double arg1_md67807d092a77eb1, double arg2_md67807d092a77eb1) {
      return BlockPos.containing(this.clampVec3ToBound(arg0_md67807d092a77eb1, arg1_md67807d092a77eb1, arg2_md67807d092a77eb1));
   }

   public double getMaxZ() {
      return this.extent.getMaxZ();
   }

   public boolean isWithinBounds(Vec3 arg0_m3f565959b9a11a60) {
      return this.isWithinBounds(arg0_m3f565959b9a11a60.x, arg0_m3f565959b9a11a60.z);
   }

   public boolean isWithinBounds(ChunkPos arg0_m6cb097ac8683129f) {
      return this.isWithinBounds(arg0_m6cb097ac8683129f.getMinBlockX(), arg0_m6cb097ac8683129f.getMinBlockZ())
         && this.isWithinBounds(arg0_m6cb097ac8683129f.getMaxBlockX(), arg0_m6cb097ac8683129f.getMaxBlockZ());
   }

   public boolean isWithinBounds(AABB arg0_me466038d52936757) {
      return this.isWithinBounds(
         arg0_me466038d52936757.minX, arg0_me466038d52936757.minZ, arg0_me466038d52936757.maxX - 1.0E-5F, arg0_me466038d52936757.maxZ - 1.0E-5F
      );
   }

   public int getWarningTime() {
      return this.warningTime;
   }

   public void tick() {
      this.extent = this.extent.update();
   }

   public boolean isWithinBounds(double arg0_m86b1a0a3f2f45b40, double arg1_m86b1a0a3f2f45b40) {
      return this.isWithinBounds(arg0_m86b1a0a3f2f45b40, arg1_m86b1a0a3f2f45b40, 0.0);
   }

   public double getMaxX() {
      return this.extent.getMaxX();
   }

   public void setCenter(double arg0_m0eb6d9497c49aef0, double arg1_m0eb6d9497c49aef0) {
      this.centerX = arg0_m0eb6d9497c49aef0;
      this.centerZ = arg1_m0eb6d9497c49aef0;
      this.extent.onCenterChange();

      for (BorderChangeListener local6_2_m0eb6d9497c49aef0 : this.getListeners()) {
         local6_2_m0eb6d9497c49aef0.onBorderCenterSet(this, arg0_m0eb6d9497c49aef0, arg1_m0eb6d9497c49aef0);
      }
   }

   public boolean isWithinBounds(double arg0_m657339dd94cf35d5, double arg1_m657339dd94cf35d5, double arg2_m657339dd94cf35d5) {
      return arg0_m657339dd94cf35d5 >= this.getMinX() - arg2_m657339dd94cf35d5
         && arg0_m657339dd94cf35d5 < this.getMaxX() + arg2_m657339dd94cf35d5
         && arg1_m657339dd94cf35d5 >= this.getMinZ() - arg2_m657339dd94cf35d5
         && arg1_m657339dd94cf35d5 < this.getMaxZ() + arg2_m657339dd94cf35d5;
   }

   public boolean isInsideCloseToBorder(Entity arg0_m2c5348a9879b0712, AABB arg1_m2c5348a9879b0712) {
      double local3_1_m2c5348a9879b0712 = Math.max(Mth.absMax(arg1_m2c5348a9879b0712.getXsize(), arg1_m2c5348a9879b0712.getZsize()), 1.0);
      return this.getDistanceToBorder(arg0_m2c5348a9879b0712) < local3_1_m2c5348a9879b0712 * 2.0
         && this.isWithinBounds(arg0_m2c5348a9879b0712.getX(), arg0_m2c5348a9879b0712.getZ(), local3_1_m2c5348a9879b0712);
   }

   public void setWarningTime(int arg0_m1d4937e3a1fc4b45) {
      this.warningTime = arg0_m1d4937e3a1fc4b45;

      for (BorderChangeListener local3_2_m1d4937e3a1fc4b45 : this.getListeners()) {
         local3_2_m1d4937e3a1fc4b45.onBorderSetWarningTime(this, arg0_m1d4937e3a1fc4b45);
      }
   }

   public boolean isWithinBounds(BlockPos arg0_ma4d3b997d77cd672) {
      return this.isWithinBounds(arg0_ma4d3b997d77cd672.getX(), arg0_ma4d3b997d77cd672.getZ());
   }

   public double getLerpSpeed() {
      return this.extent.getLerpSpeed();
   }

   public double getDistanceToBorder(double arg0_m79f9586f62500b81, double arg1_m79f9586f62500b81) {
      double local5_1_m79f9586f62500b81 = arg1_m79f9586f62500b81 - this.getMinZ();
      double local7_2_m79f9586f62500b81 = this.getMaxZ() - arg1_m79f9586f62500b81;
      double local9_3_m79f9586f62500b81 = arg0_m79f9586f62500b81 - this.getMinX();
      double local11_4_m79f9586f62500b81 = this.getMaxX() - arg0_m79f9586f62500b81;
      double local13_5_m79f9586f62500b81 = Math.min(local9_3_m79f9586f62500b81, local11_4_m79f9586f62500b81);
      local13_5_m79f9586f62500b81 = Math.min(local13_5_m79f9586f62500b81, local5_1_m79f9586f62500b81);
      return Math.min(local13_5_m79f9586f62500b81, local7_2_m79f9586f62500b81);
   }

   public double getLerpTarget() {
      return this.extent.getLerpTarget();
   }

   public double getCenterZ() {
      return this.centerZ;
   }

   public double getDamageSafeZone() {
      return this.damageSafeZone;
   }

   public void setSize(double arg0_m2e03b8afaefb3851) {
      this.extent = new WorldBorder.StaticBorderExtent(arg0_m2e03b8afaefb3851);

      for (BorderChangeListener local4_2_m2e03b8afaefb3851 : this.getListeners()) {
         local4_2_m2e03b8afaefb3851.onBorderSizeSet(this, arg0_m2e03b8afaefb3851);
      }
   }

   public void applySettings(WorldBorder.Settings arg0_m5ad6be59bf316b73) {
      this.setCenter(arg0_m5ad6be59bf316b73.getCenterX(), arg0_m5ad6be59bf316b73.getCenterZ());
      this.setDamagePerBlock(arg0_m5ad6be59bf316b73.getDamagePerBlock());
      this.setDamageSafeZone(arg0_m5ad6be59bf316b73.getSafeZone());
      this.setWarningBlocks(arg0_m5ad6be59bf316b73.getWarningBlocks());
      this.setWarningTime(arg0_m5ad6be59bf316b73.getWarningTime());
      if (arg0_m5ad6be59bf316b73.getSizeLerpTime() > 0L) {
         this.lerpSizeBetween(arg0_m5ad6be59bf316b73.getSize(), arg0_m5ad6be59bf316b73.getSizeLerpTarget(), arg0_m5ad6be59bf316b73.getSizeLerpTime());
      } else {
         this.setSize(arg0_m5ad6be59bf316b73.getSize());
      }
   }

   public void addListener(BorderChangeListener arg0_mecc26e31381f16da) {
      this.listeners.add(arg0_mecc26e31381f16da);
   }

   public double getSize() {
      return this.extent.getSize();
   }

   public Vec3 clampVec3ToBound(Vec3 arg0_m6191e5c93d2945d9) {
      return this.clampVec3ToBound(arg0_m6191e5c93d2945d9.x, arg0_m6191e5c93d2945d9.y, arg0_m6191e5c93d2945d9.z);
   }

   private boolean isWithinBounds(double arg0_md04b9b990b380b51, double arg1_md04b9b990b380b51, double arg2_md04b9b990b380b51, double arg3_md04b9b990b380b51) {
      return this.isWithinBounds(arg0_md04b9b990b380b51, arg1_md04b9b990b380b51) && this.isWithinBounds(arg2_md04b9b990b380b51, arg3_md04b9b990b380b51);
   }

   public void setDamageSafeZone(double arg0_mc96f812eeb01b9c3) {
      this.damageSafeZone = arg0_mc96f812eeb01b9c3;

      for (BorderChangeListener local4_2_mc96f812eeb01b9c3 : this.getListeners()) {
         local4_2_mc96f812eeb01b9c3.onBorderSetDamageSafeZOne(this, arg0_mc96f812eeb01b9c3);
      }
   }

   interface BorderExtent {
      void onCenterChange();

      double getMinX();

      void onAbsoluteMaxSizeChange();

      BorderStatus getStatus();

      double getLerpSpeed();

      WorldBorder.BorderExtent update();

      VoxelShape getCollisionShape();

      double getMinZ();

      double getMaxZ();

      double getSize();

      double getMaxX();

      long getLerpRemainingTime();

      double getLerpTarget();
   }

   class MovingBorderExtent implements WorldBorder.BorderExtent {
      private final double from;
      private final double to;
      private final long lerpEnd;
      private final long lerpBegin;
      private final double lerpDuration;

      @Override
      public void onAbsoluteMaxSizeChange() {
      }

      @Override
      public long getLerpRemainingTime() {
         return this.lerpEnd - Util.getMillis();
      }

      MovingBorderExtent(double arg1_m3df454e7438f937a, double arg2_m3df454e7438f937a, long arg3_m3df454e7438f937a) {
         this.from = arg1_m3df454e7438f937a;
         this.to = arg2_m3df454e7438f937a;
         this.lerpDuration = arg3_m3df454e7438f937a;
         this.lerpBegin = Util.getMillis();
         this.lerpEnd = this.lerpBegin + arg3_m3df454e7438f937a;
      }

      @Override
      public double getSize() {
         double local1_1_mb133d7a25eecc3a2 = (Util.getMillis() - this.lerpBegin) / this.lerpDuration;
         return local1_1_mb133d7a25eecc3a2 < 1.0 ? Mth.lerp(local1_1_mb133d7a25eecc3a2, this.from, this.to) : this.to;
      }

      @Override
      public WorldBorder.BorderExtent update() {
         return this.getLerpRemainingTime() <= 0L ? WorldBorder.this.new StaticBorderExtent(this.to) : this;
      }

      @Override
      public double getMinZ() {
         return Mth.clamp(WorldBorder.this.getCenterZ() - this.getSize() / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
      }

      @Override
      public BorderStatus getStatus() {
         return this.to < this.from ? BorderStatus.SHRINKING : BorderStatus.GROWING;
      }

      @Override
      public VoxelShape getCollisionShape() {
         return Shapes.join(
            Shapes.INFINITY,
            Shapes.box(
               Math.floor(this.getMinX()),
               Double.NEGATIVE_INFINITY,
               Math.floor(this.getMinZ()),
               Math.ceil(this.getMaxX()),
               Double.POSITIVE_INFINITY,
               Math.ceil(this.getMaxZ())
            ),
            BooleanOp.ONLY_FIRST
         );
      }

      @Override
      public void onCenterChange() {
      }

      @Override
      public double getMaxZ() {
         return Mth.clamp(WorldBorder.this.getCenterZ() + this.getSize() / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
      }

      @Override
      public double getMinX() {
         return Mth.clamp(WorldBorder.this.getCenterX() - this.getSize() / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
      }

      @Override
      public double getLerpSpeed() {
         return Math.abs(this.from - this.to) / (this.lerpEnd - this.lerpBegin);
      }

      @Override
      public double getLerpTarget() {
         return this.to;
      }

      @Override
      public double getMaxX() {
         return Mth.clamp(WorldBorder.this.getCenterX() + this.getSize() / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
      }
   }

   public static class Settings {
      private final double centerX;
      private final double centerZ;
      private final double damagePerBlock;
      private final double safeZone;
      private final int warningBlocks;
      private final int warningTime;
      private final double size;
      private final long sizeLerpTime;
      private final double sizeLerpTarget;

      public double getSize() {
         return this.size;
      }

      public static WorldBorder.Settings read(DynamicLike<?> arg0_m85fd9096b191c792, WorldBorder.Settings arg1_m85fd9096b191c792) {
         double local2_1_m85fd9096b191c792 = Mth.clamp(
            arg0_m85fd9096b191c792.get("BorderCenterX").asDouble(arg1_m85fd9096b191c792.centerX), -2.9999984E7, 2.9999984E7
         );
         double local4_2_m85fd9096b191c792 = Mth.clamp(
            arg0_m85fd9096b191c792.get("BorderCenterZ").asDouble(arg1_m85fd9096b191c792.centerZ), -2.9999984E7, 2.9999984E7
         );
         double local6_3_m85fd9096b191c792 = arg0_m85fd9096b191c792.get("BorderSize").asDouble(arg1_m85fd9096b191c792.size);
         long local8_4_m85fd9096b191c792 = arg0_m85fd9096b191c792.get("BorderSizeLerpTime").asLong(arg1_m85fd9096b191c792.sizeLerpTime);
         double local10_5_m85fd9096b191c792 = arg0_m85fd9096b191c792.get("BorderSizeLerpTarget").asDouble(arg1_m85fd9096b191c792.sizeLerpTarget);
         double local12_6_m85fd9096b191c792 = arg0_m85fd9096b191c792.get("BorderSafeZone").asDouble(arg1_m85fd9096b191c792.safeZone);
         double local14_7_m85fd9096b191c792 = arg0_m85fd9096b191c792.get("BorderDamagePerBlock").asDouble(arg1_m85fd9096b191c792.damagePerBlock);
         int local16_8_m85fd9096b191c792 = arg0_m85fd9096b191c792.get("BorderWarningBlocks").asInt(arg1_m85fd9096b191c792.warningBlocks);
         int local17_9_m85fd9096b191c792 = arg0_m85fd9096b191c792.get("BorderWarningTime").asInt(arg1_m85fd9096b191c792.warningTime);
         return new WorldBorder.Settings(
            local2_1_m85fd9096b191c792,
            local4_2_m85fd9096b191c792,
            local14_7_m85fd9096b191c792,
            local12_6_m85fd9096b191c792,
            local16_8_m85fd9096b191c792,
            local17_9_m85fd9096b191c792,
            local6_3_m85fd9096b191c792,
            local8_4_m85fd9096b191c792,
            local10_5_m85fd9096b191c792
         );
      }

      public double getCenterZ() {
         return this.centerZ;
      }

      public void write(CompoundTag arg0_m81657ad4f7b42f16) {
         arg0_m81657ad4f7b42f16.putDouble("BorderCenterX", this.centerX);
         arg0_m81657ad4f7b42f16.putDouble("BorderCenterZ", this.centerZ);
         arg0_m81657ad4f7b42f16.putDouble("BorderSize", this.size);
         arg0_m81657ad4f7b42f16.putLong("BorderSizeLerpTime", this.sizeLerpTime);
         arg0_m81657ad4f7b42f16.putDouble("BorderSafeZone", this.safeZone);
         arg0_m81657ad4f7b42f16.putDouble("BorderDamagePerBlock", this.damagePerBlock);
         arg0_m81657ad4f7b42f16.putDouble("BorderSizeLerpTarget", this.sizeLerpTarget);
         arg0_m81657ad4f7b42f16.putDouble("BorderWarningBlocks", this.warningBlocks);
         arg0_m81657ad4f7b42f16.putDouble("BorderWarningTime", this.warningTime);
      }

      public double getDamagePerBlock() {
         return this.damagePerBlock;
      }

      Settings(
         double arg0_m335bb1218a30ae02,
         double arg1_m335bb1218a30ae02,
         double arg2_m335bb1218a30ae02,
         double arg3_m335bb1218a30ae02,
         int arg4_m335bb1218a30ae02,
         int arg5_m335bb1218a30ae02,
         double arg6_m335bb1218a30ae02,
         long arg7_m335bb1218a30ae02,
         double arg8_m335bb1218a30ae02
      ) {
         this.centerX = arg0_m335bb1218a30ae02;
         this.centerZ = arg1_m335bb1218a30ae02;
         this.damagePerBlock = arg2_m335bb1218a30ae02;
         this.safeZone = arg3_m335bb1218a30ae02;
         this.warningBlocks = arg4_m335bb1218a30ae02;
         this.warningTime = arg5_m335bb1218a30ae02;
         this.size = arg6_m335bb1218a30ae02;
         this.sizeLerpTime = arg7_m335bb1218a30ae02;
         this.sizeLerpTarget = arg8_m335bb1218a30ae02;
      }

      public long getSizeLerpTime() {
         return this.sizeLerpTime;
      }

      public double getSafeZone() {
         return this.safeZone;
      }

      Settings(WorldBorder arg0_m04665f5c74001df5) {
         this.centerX = arg0_m04665f5c74001df5.getCenterX();
         this.centerZ = arg0_m04665f5c74001df5.getCenterZ();
         this.damagePerBlock = arg0_m04665f5c74001df5.getDamagePerBlock();
         this.safeZone = arg0_m04665f5c74001df5.getDamageSafeZone();
         this.warningBlocks = arg0_m04665f5c74001df5.getWarningBlocks();
         this.warningTime = arg0_m04665f5c74001df5.getWarningTime();
         this.size = arg0_m04665f5c74001df5.getSize();
         this.sizeLerpTime = arg0_m04665f5c74001df5.getLerpRemainingTime();
         this.sizeLerpTarget = arg0_m04665f5c74001df5.getLerpTarget();
      }

      public int getWarningBlocks() {
         return this.warningBlocks;
      }

      public int getWarningTime() {
         return this.warningTime;
      }

      public double getSizeLerpTarget() {
         return this.sizeLerpTarget;
      }

      public double getCenterX() {
         return this.centerX;
      }
   }

   class StaticBorderExtent implements WorldBorder.BorderExtent {
      private final double size;
      private double minX;
      private double minZ;
      private double maxX;
      private double maxZ;
      private VoxelShape shape;

      @Override
      public double getMinZ() {
         return this.minZ;
      }

      @Override
      public double getMinX() {
         return this.minX;
      }

      public StaticBorderExtent(double arg1_m7c87576911952d16) {
         this.size = arg1_m7c87576911952d16;
         this.updateBox();
      }

      @Override
      public double getMaxX() {
         return this.maxX;
      }

      @Override
      public double getLerpTarget() {
         return this.size;
      }

      @Override
      public long getLerpRemainingTime() {
         return 0L;
      }

      @Override
      public VoxelShape getCollisionShape() {
         return this.shape;
      }

      @Override
      public double getLerpSpeed() {
         return 0.0;
      }

      @Override
      public double getMaxZ() {
         return this.maxZ;
      }

      @Override
      public double getSize() {
         return this.size;
      }

      @Override
      public BorderStatus getStatus() {
         return BorderStatus.STATIONARY;
      }

      @Override
      public void onAbsoluteMaxSizeChange() {
         this.updateBox();
      }

      @Override
      public void onCenterChange() {
         this.updateBox();
      }

      @Override
      public WorldBorder.BorderExtent update() {
         return this;
      }

      private void updateBox() {
         this.minX = Mth.clamp(WorldBorder.this.getCenterX() - this.size / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
         this.minZ = Mth.clamp(WorldBorder.this.getCenterZ() - this.size / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
         this.maxX = Mth.clamp(WorldBorder.this.getCenterX() + this.size / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
         this.maxZ = Mth.clamp(WorldBorder.this.getCenterZ() + this.size / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
         this.shape = Shapes.join(
            Shapes.INFINITY,
            Shapes.box(
               Math.floor(this.getMinX()),
               Double.NEGATIVE_INFINITY,
               Math.floor(this.getMinZ()),
               Math.ceil(this.getMaxX()),
               Double.POSITIVE_INFINITY,
               Math.ceil(this.getMaxZ())
            ),
            BooleanOp.ONLY_FIRST
         );
      }
   }
}
