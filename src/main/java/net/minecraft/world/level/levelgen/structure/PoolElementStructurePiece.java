package net.minecraft.world.level.levelgen.structure;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.slf4j.Logger;

public class PoolElementStructurePiece extends StructurePiece {
   private static final Logger LOGGER = LogUtils.getLogger();
   protected final StructurePoolElement element;
   protected BlockPos position;
   private final int groundLevelDelta;
   protected final Rotation rotation;
   private final List<JigsawJunction> junctions = Lists.newArrayList();
   private final StructureTemplateManager structureTemplateManager;
   private final LiquidSettings liquidSettings;

   public void place(
      WorldGenLevel arg0_m99f48007320bd80f,
      StructureManager arg1_m99f48007320bd80f,
      ChunkGenerator arg2_m99f48007320bd80f,
      RandomSource arg3_m99f48007320bd80f,
      BoundingBox arg4_m99f48007320bd80f,
      BlockPos arg5_m99f48007320bd80f,
      boolean arg6_m99f48007320bd80f
   ) {
      this.element
         .place(
            this.structureTemplateManager,
            arg0_m99f48007320bd80f,
            arg1_m99f48007320bd80f,
            arg2_m99f48007320bd80f,
            this.position,
            arg5_m99f48007320bd80f,
            this.rotation,
            arg4_m99f48007320bd80f,
            arg3_m99f48007320bd80f,
            this.liquidSettings,
            arg6_m99f48007320bd80f
         );
   }

   public PoolElementStructurePiece(StructurePieceSerializationContext arg0_m49f81921d6f2775e, CompoundTag arg1_m49f81921d6f2775e) {
      super(StructurePieceType.JIGSAW, arg1_m49f81921d6f2775e);
      this.structureTemplateManager = arg0_m49f81921d6f2775e.structureTemplateManager();
      this.position = new BlockPos(arg1_m49f81921d6f2775e.getInt("PosX"), arg1_m49f81921d6f2775e.getInt("PosY"), arg1_m49f81921d6f2775e.getInt("PosZ"));
      this.groundLevelDelta = arg1_m49f81921d6f2775e.getInt("ground_level_delta");
      DynamicOps<Tag> local3_1_m49f81921d6f2775e = arg0_m49f81921d6f2775e.registryAccess().createSerializationContext(NbtOps.INSTANCE);
      this.element = StructurePoolElement.CODEC
         .parse(local3_1_m49f81921d6f2775e, arg1_m49f81921d6f2775e.getCompound("pool_element"))
         .getPartialOrThrow(arg0_mbb64a1ccf986ec7d -> new IllegalStateException("Invalid pool element found: " + arg0_mbb64a1ccf986ec7d));
      this.rotation = Rotation.valueOf(arg1_m49f81921d6f2775e.getString("rotation"));
      this.boundingBox = this.element.getBoundingBox(this.structureTemplateManager, this.position, this.rotation);
      ListTag local4_2_m49f81921d6f2775e = arg1_m49f81921d6f2775e.getList("junctions", 10);
      this.junctions.clear();
      local4_2_m49f81921d6f2775e.forEach(
         arg1_md11605ad47ae3c7e -> this.junctions.add(JigsawJunction.deserialize(new Dynamic<>(local3_1_m49f81921d6f2775e, arg1_md11605ad47ae3c7e)))
      );
      this.liquidSettings = LiquidSettings.CODEC
         .parse(NbtOps.INSTANCE, arg1_m49f81921d6f2775e.get("liquid_settings"))
         .result()
         .orElse(JigsawStructure.DEFAULT_LIQUID_SETTINGS);
   }

   public int getGroundLevelDelta() {
      return this.groundLevelDelta;
   }

   public void addJunction(JigsawJunction arg0_m393734f7fd902087) {
      this.junctions.add(arg0_m393734f7fd902087);
   }

   public BlockPos getPosition() {
      return this.position;
   }

   @Override
   public Rotation getRotation() {
      return this.rotation;
   }

   public PoolElementStructurePiece(
      StructureTemplateManager arg0_mdbf9379113c28a70,
      StructurePoolElement arg1_mdbf9379113c28a70,
      BlockPos arg2_mdbf9379113c28a70,
      int arg3_mdbf9379113c28a70,
      Rotation arg4_mdbf9379113c28a70,
      BoundingBox arg5_mdbf9379113c28a70,
      LiquidSettings arg6_mdbf9379113c28a70
   ) {
      super(StructurePieceType.JIGSAW, 0, arg5_mdbf9379113c28a70);
      this.structureTemplateManager = arg0_mdbf9379113c28a70;
      this.element = arg1_mdbf9379113c28a70;
      this.position = arg2_mdbf9379113c28a70;
      this.groundLevelDelta = arg3_mdbf9379113c28a70;
      this.rotation = arg4_mdbf9379113c28a70;
      this.liquidSettings = arg6_mdbf9379113c28a70;
   }

   @Override
   public void move(int arg0_m9f7b680445361f51, int arg1_m9f7b680445361f51, int arg2_m9f7b680445361f51) {
      super.move(arg0_m9f7b680445361f51, arg1_m9f7b680445361f51, arg2_m9f7b680445361f51);
      this.position = this.position.offset(arg0_m9f7b680445361f51, arg1_m9f7b680445361f51, arg2_m9f7b680445361f51);
   }

   @Override
   public void postProcess(
      WorldGenLevel arg0_m61b236477ca3bfdb,
      StructureManager arg1_m61b236477ca3bfdb,
      ChunkGenerator arg2_m61b236477ca3bfdb,
      RandomSource arg3_m61b236477ca3bfdb,
      BoundingBox arg4_m61b236477ca3bfdb,
      ChunkPos arg5_m61b236477ca3bfdb,
      BlockPos arg6_m61b236477ca3bfdb
   ) {
      this.place(
         arg0_m61b236477ca3bfdb, arg1_m61b236477ca3bfdb, arg2_m61b236477ca3bfdb, arg3_m61b236477ca3bfdb, arg4_m61b236477ca3bfdb, arg6_m61b236477ca3bfdb, false
      );
   }

   public StructurePoolElement getElement() {
      return this.element;
   }

   @Override
   public String toString() {
      return String.format(Locale.ROOT, "<%s | %s | %s | %s>", this.getClass().getSimpleName(), this.position, this.rotation, this.element);
   }

   public List<JigsawJunction> getJunctions() {
      return this.junctions;
   }

   @Override
   protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m464bdeca0a236991, CompoundTag arg1_m464bdeca0a236991) {
      arg1_m464bdeca0a236991.putInt("PosX", this.position.getX());
      arg1_m464bdeca0a236991.putInt("PosY", this.position.getY());
      arg1_m464bdeca0a236991.putInt("PosZ", this.position.getZ());
      arg1_m464bdeca0a236991.putInt("ground_level_delta", this.groundLevelDelta);
      DynamicOps<Tag> local3_1_m464bdeca0a236991 = arg0_m464bdeca0a236991.registryAccess().createSerializationContext(NbtOps.INSTANCE);
      StructurePoolElement.CODEC
         .encodeStart(local3_1_m464bdeca0a236991, this.element)
         .resultOrPartial(LOGGER::error)
         .ifPresent(arg1_mb477a0299bb32195 -> arg1_m464bdeca0a236991.put("pool_element", arg1_mb477a0299bb32195));
      arg1_m464bdeca0a236991.putString("rotation", this.rotation.name());
      ListTag local4_2_m464bdeca0a236991 = new ListTag();

      for (JigsawJunction local6_4_m464bdeca0a236991 : this.junctions) {
         local4_2_m464bdeca0a236991.add(local6_4_m464bdeca0a236991.serialize(local3_1_m464bdeca0a236991).getValue());
      }

      arg1_m464bdeca0a236991.put("junctions", local4_2_m464bdeca0a236991);
      if (this.liquidSettings != JigsawStructure.DEFAULT_LIQUID_SETTINGS) {
         arg1_m464bdeca0a236991.put("liquid_settings", LiquidSettings.CODEC.encodeStart(NbtOps.INSTANCE, this.liquidSettings).getOrThrow());
      }
   }
}
