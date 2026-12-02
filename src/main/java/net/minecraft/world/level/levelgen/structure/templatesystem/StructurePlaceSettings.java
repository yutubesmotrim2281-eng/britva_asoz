package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class StructurePlaceSettings {
   private Mirror mirror = Mirror.NONE;
   private Rotation rotation = Rotation.NONE;
   private BlockPos rotationPivot = BlockPos.ZERO;
   private boolean ignoreEntities;
   @Nullable
   private BoundingBox boundingBox;
   private LiquidSettings liquidSettings = LiquidSettings.APPLY_WATERLOGGING;
   @Nullable
   private RandomSource random;
   private int palette;
   private final List<StructureProcessor> processors = Lists.newArrayList();
   private boolean knownShape;
   private boolean finalizeEntities;

   public StructurePlaceSettings popProcessor(StructureProcessor arg0_m3104840a25fe2cb9) {
      this.processors.remove(arg0_m3104840a25fe2cb9);
      return this;
   }

   public StructurePlaceSettings copy() {
      StructurePlaceSettings local1_1_m8428a1e127e9ef4d = new StructurePlaceSettings();
      local1_1_m8428a1e127e9ef4d.mirror = this.mirror;
      local1_1_m8428a1e127e9ef4d.rotation = this.rotation;
      local1_1_m8428a1e127e9ef4d.rotationPivot = this.rotationPivot;
      local1_1_m8428a1e127e9ef4d.ignoreEntities = this.ignoreEntities;
      local1_1_m8428a1e127e9ef4d.boundingBox = this.boundingBox;
      local1_1_m8428a1e127e9ef4d.liquidSettings = this.liquidSettings;
      local1_1_m8428a1e127e9ef4d.random = this.random;
      local1_1_m8428a1e127e9ef4d.palette = this.palette;
      local1_1_m8428a1e127e9ef4d.processors.addAll(this.processors);
      local1_1_m8428a1e127e9ef4d.knownShape = this.knownShape;
      local1_1_m8428a1e127e9ef4d.finalizeEntities = this.finalizeEntities;
      return local1_1_m8428a1e127e9ef4d;
   }

   public StructurePlaceSettings setRotationPivot(BlockPos arg0_m82c3764b9a26579f) {
      this.rotationPivot = arg0_m82c3764b9a26579f;
      return this;
   }

   public StructurePlaceSettings setRotation(Rotation arg0_md94f5edca67092ed) {
      this.rotation = arg0_md94f5edca67092ed;
      return this;
   }

   public BlockPos getRotationPivot() {
      return this.rotationPivot;
   }

   public boolean isIgnoreEntities() {
      return this.ignoreEntities;
   }

   public RandomSource getRandom(@Nullable BlockPos arg0_md6422d7fc0ff0ae7) {
      if (this.random != null) {
         return this.random;
      } else {
         return arg0_md6422d7fc0ff0ae7 == null ? RandomSource.create(Util.getMillis()) : RandomSource.create(Mth.getSeed(arg0_md6422d7fc0ff0ae7));
      }
   }

   public StructureTemplate.Palette getRandomPalette(List<StructureTemplate.Palette> arg0_mc49ecfd27ec03356, @Nullable BlockPos arg1_mc49ecfd27ec03356) {
      int local3_1_mc49ecfd27ec03356 = arg0_mc49ecfd27ec03356.size();
      if (local3_1_mc49ecfd27ec03356 == 0) {
         throw new IllegalStateException("No palettes");
      } else {
         return arg0_mc49ecfd27ec03356.get(this.getRandom(arg1_mc49ecfd27ec03356).nextInt(local3_1_mc49ecfd27ec03356));
      }
   }

   public Mirror getMirror() {
      return this.mirror;
   }

   public StructurePlaceSettings setKnownShape(boolean arg0_m3c33272640a09915) {
      this.knownShape = arg0_m3c33272640a09915;
      return this;
   }

   public StructurePlaceSettings addProcessor(StructureProcessor arg0_ma89939d14e79e59b) {
      this.processors.add(arg0_ma89939d14e79e59b);
      return this;
   }

   public boolean shouldApplyWaterlogging() {
      return this.liquidSettings == LiquidSettings.APPLY_WATERLOGGING;
   }

   @Nullable
   public BoundingBox getBoundingBox() {
      return this.boundingBox;
   }

   public Rotation getRotation() {
      return this.rotation;
   }

   public StructurePlaceSettings setIgnoreEntities(boolean arg0_m527a4cb122a1afd4) {
      this.ignoreEntities = arg0_m527a4cb122a1afd4;
      return this;
   }

   public StructurePlaceSettings clearProcessors() {
      this.processors.clear();
      return this;
   }

   public StructurePlaceSettings setMirror(Mirror arg0_m930657d29cf859ae) {
      this.mirror = arg0_m930657d29cf859ae;
      return this;
   }

   public StructurePlaceSettings setFinalizeEntities(boolean arg0_maa9d488a0b4a1955) {
      this.finalizeEntities = arg0_maa9d488a0b4a1955;
      return this;
   }

   public StructurePlaceSettings setBoundingBox(BoundingBox arg0_mc4d2ab1f8c8cf4de) {
      this.boundingBox = arg0_mc4d2ab1f8c8cf4de;
      return this;
   }

   public boolean shouldFinalizeEntities() {
      return this.finalizeEntities;
   }

   public boolean getKnownShape() {
      return this.knownShape;
   }

   public StructurePlaceSettings setLiquidSettings(LiquidSettings arg0_m652bb2d2950a93c0) {
      this.liquidSettings = arg0_m652bb2d2950a93c0;
      return this;
   }

   public StructurePlaceSettings setRandom(@Nullable RandomSource arg0_mad4e475476eb2e8d) {
      this.random = arg0_mad4e475476eb2e8d;
      return this;
   }

   public List<StructureProcessor> getProcessors() {
      return this.processors;
   }
}
