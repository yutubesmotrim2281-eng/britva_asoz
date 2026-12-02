package net.minecraft.world.level.levelgen.structure.structures;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlackstoneReplaceProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockAgeProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.LavaSubmergedBlockProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProtectedBlockProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.RandomBlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.slf4j.Logger;

public class RuinedPortalPiece extends TemplateStructurePiece {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final float PROBABILITY_OF_GOLD_GONE = 0.3F;
   private static final float PROBABILITY_OF_MAGMA_INSTEAD_OF_NETHERRACK = 0.07F;
   private static final float PROBABILITY_OF_MAGMA_INSTEAD_OF_LAVA = 0.2F;
   private final RuinedPortalPiece.VerticalPlacement verticalPlacement;
   private final RuinedPortalPiece.Properties properties;

   @Override
   protected void handleDataMarker(
      String arg0_m91fdb1ab94a11153,
      BlockPos arg1_m91fdb1ab94a11153,
      ServerLevelAccessor arg2_m91fdb1ab94a11153,
      RandomSource arg3_m91fdb1ab94a11153,
      BoundingBox arg4_m91fdb1ab94a11153
   ) {
   }

   private static ProcessorRule getBlockReplaceRule(Block arg0_ma21c084462084617, float arg1_ma21c084462084617, Block arg2_ma21c084462084617) {
      return new ProcessorRule(
         new RandomBlockMatchTest(arg0_ma21c084462084617, arg1_ma21c084462084617), AlwaysTrueTest.INSTANCE, arg2_ma21c084462084617.defaultBlockState()
      );
   }

   @Override
   protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_mb84cd782cc73b5e0, CompoundTag arg1_mb84cd782cc73b5e0) {
      super.addAdditionalSaveData(arg0_mb84cd782cc73b5e0, arg1_mb84cd782cc73b5e0);
      arg1_mb84cd782cc73b5e0.putString("Rotation", this.placeSettings.getRotation().name());
      arg1_mb84cd782cc73b5e0.putString("Mirror", this.placeSettings.getMirror().name());
      arg1_mb84cd782cc73b5e0.putString("VerticalPlacement", this.verticalPlacement.getName());
      RuinedPortalPiece.Properties.CODEC
         .encodeStart(NbtOps.INSTANCE, this.properties)
         .resultOrPartial(LOGGER::error)
         .ifPresent(arg1_m9995ce4f4cc6de45 -> arg1_mb84cd782cc73b5e0.put("Properties", arg1_m9995ce4f4cc6de45));
   }

   private static int getSurfaceY(
      LevelAccessor arg0_md3d60e88a329022e, int arg1_md3d60e88a329022e, int arg2_md3d60e88a329022e, RuinedPortalPiece.VerticalPlacement arg3_md3d60e88a329022e
   ) {
      return arg0_md3d60e88a329022e.getHeight(getHeightMapType(arg3_md3d60e88a329022e), arg1_md3d60e88a329022e, arg2_md3d60e88a329022e) - 1;
   }

   private static StructurePlaceSettings makeSettings(
      Mirror arg0_md625e2628bac7c94,
      Rotation arg1_md625e2628bac7c94,
      RuinedPortalPiece.VerticalPlacement arg2_md625e2628bac7c94,
      BlockPos arg3_md625e2628bac7c94,
      RuinedPortalPiece.Properties arg4_md625e2628bac7c94
   ) {
      BlockIgnoreProcessor local5_3_md625e2628bac7c94 = arg4_md625e2628bac7c94.airPocket
         ? BlockIgnoreProcessor.STRUCTURE_BLOCK
         : BlockIgnoreProcessor.STRUCTURE_AND_AIR;
      List<ProcessorRule> local6_4_md625e2628bac7c94 = Lists.newArrayList();
      local6_4_md625e2628bac7c94.add(getBlockReplaceRule(Blocks.GOLD_BLOCK, 0.3F, Blocks.AIR));
      local6_4_md625e2628bac7c94.add(getLavaProcessorRule(arg2_md625e2628bac7c94, arg4_md625e2628bac7c94));
      if (!arg4_md625e2628bac7c94.cold) {
         local6_4_md625e2628bac7c94.add(getBlockReplaceRule(Blocks.NETHERRACK, 0.07F, Blocks.MAGMA_BLOCK));
      }

      StructurePlaceSettings local7_6_md625e2628bac7c94 = new StructurePlaceSettings()
         .setRotation(arg1_md625e2628bac7c94)
         .setMirror(arg0_md625e2628bac7c94)
         .setRotationPivot(arg3_md625e2628bac7c94)
         .addProcessor(local5_3_md625e2628bac7c94)
         .addProcessor(new RuleProcessor(local6_4_md625e2628bac7c94))
         .addProcessor(new BlockAgeProcessor(arg4_md625e2628bac7c94.mossiness))
         .addProcessor(new ProtectedBlockProcessor(BlockTags.FEATURES_CANNOT_REPLACE))
         .addProcessor(new LavaSubmergedBlockProcessor());
      if (arg4_md625e2628bac7c94.replaceWithBlackstone) {
         local7_6_md625e2628bac7c94.addProcessor(BlackstoneReplaceProcessor.INSTANCE);
      }

      return local7_6_md625e2628bac7c94;
   }

   private static ProcessorRule getBlockReplaceRule(Block arg0_ma5172e615164d0a2, Block arg1_ma5172e615164d0a2) {
      return new ProcessorRule(new BlockMatchTest(arg0_ma5172e615164d0a2), AlwaysTrueTest.INSTANCE, arg1_ma5172e615164d0a2.defaultBlockState());
   }

   public static Heightmap.Types getHeightMapType(RuinedPortalPiece.VerticalPlacement arg0_m6fac199f06ab0ca4) {
      return arg0_m6fac199f06ab0ca4 == RuinedPortalPiece.VerticalPlacement.ON_OCEAN_FLOOR ? Heightmap.Types.OCEAN_FLOOR_WG : Heightmap.Types.WORLD_SURFACE_WG;
   }

   private boolean canBlockBeReplacedByNetherrackOrMagma(LevelAccessor arg0_m4504ab6ef7f756f4, BlockPos arg1_m4504ab6ef7f756f4) {
      BlockState local3_1_m4504ab6ef7f756f4 = arg0_m4504ab6ef7f756f4.getBlockState(arg1_m4504ab6ef7f756f4);
      return !local3_1_m4504ab6ef7f756f4.is(Blocks.AIR)
         && !local3_1_m4504ab6ef7f756f4.is(Blocks.OBSIDIAN)
         && !local3_1_m4504ab6ef7f756f4.is(BlockTags.FEATURES_CANNOT_REPLACE)
         && (this.verticalPlacement == RuinedPortalPiece.VerticalPlacement.IN_NETHER || !local3_1_m4504ab6ef7f756f4.is(Blocks.LAVA));
   }

   private void addNetherrackDripColumn(RandomSource arg0_mfc0e13f8a0ab784d, LevelAccessor arg1_mfc0e13f8a0ab784d, BlockPos arg2_mfc0e13f8a0ab784d) {
      BlockPos.MutableBlockPos local4_1_mfc0e13f8a0ab784d = arg2_mfc0e13f8a0ab784d.mutable();
      this.placeNetherrackOrMagma(arg0_mfc0e13f8a0ab784d, arg1_mfc0e13f8a0ab784d, local4_1_mfc0e13f8a0ab784d);
      int local5_2_mfc0e13f8a0ab784d = 8;

      while (local5_2_mfc0e13f8a0ab784d > 0 && arg0_mfc0e13f8a0ab784d.nextFloat() < 0.5F) {
         local4_1_mfc0e13f8a0ab784d.move(Direction.DOWN);
         local5_2_mfc0e13f8a0ab784d--;
         this.placeNetherrackOrMagma(arg0_mfc0e13f8a0ab784d, arg1_mfc0e13f8a0ab784d, local4_1_mfc0e13f8a0ab784d);
      }
   }

   public RuinedPortalPiece(
      StructureTemplateManager arg0_m5dd8e995209c2fc6,
      BlockPos arg1_m5dd8e995209c2fc6,
      RuinedPortalPiece.VerticalPlacement arg2_m5dd8e995209c2fc6,
      RuinedPortalPiece.Properties arg3_m5dd8e995209c2fc6,
      ResourceLocation arg4_m5dd8e995209c2fc6,
      StructureTemplate arg5_m5dd8e995209c2fc6,
      Rotation arg6_m5dd8e995209c2fc6,
      Mirror arg7_m5dd8e995209c2fc6,
      BlockPos arg8_m5dd8e995209c2fc6
   ) {
      super(
         StructurePieceType.RUINED_PORTAL,
         0,
         arg0_m5dd8e995209c2fc6,
         arg4_m5dd8e995209c2fc6,
         arg4_m5dd8e995209c2fc6.toString(),
         makeSettings(arg7_m5dd8e995209c2fc6, arg6_m5dd8e995209c2fc6, arg2_m5dd8e995209c2fc6, arg8_m5dd8e995209c2fc6, arg3_m5dd8e995209c2fc6),
         arg1_m5dd8e995209c2fc6
      );
      this.verticalPlacement = arg2_m5dd8e995209c2fc6;
      this.properties = arg3_m5dd8e995209c2fc6;
   }

   private void spreadNetherrack(RandomSource arg0_m4abcd8a51467cc47, LevelAccessor arg1_m4abcd8a51467cc47) {
      boolean local3_4_m4abcd8a51467cc47 = this.verticalPlacement == RuinedPortalPiece.VerticalPlacement.ON_LAND_SURFACE
         || this.verticalPlacement == RuinedPortalPiece.VerticalPlacement.ON_OCEAN_FLOOR;
      BlockPos local4_5_m4abcd8a51467cc47 = this.boundingBox.getCenter();
      int local5_6_m4abcd8a51467cc47 = local4_5_m4abcd8a51467cc47.getX();
      int local6_7_m4abcd8a51467cc47 = local4_5_m4abcd8a51467cc47.getZ();
      float[] local7_8_m4abcd8a51467cc47 = new float[]{1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.9F, 0.9F, 0.8F, 0.7F, 0.6F, 0.4F, 0.2F};
      int local8_9_m4abcd8a51467cc47 = local7_8_m4abcd8a51467cc47.length;
      int local9_10_m4abcd8a51467cc47 = (this.boundingBox.getXSpan() + this.boundingBox.getZSpan()) / 2;
      int local10_11_m4abcd8a51467cc47 = arg0_m4abcd8a51467cc47.nextInt(Math.max(1, 8 - local9_10_m4abcd8a51467cc47 / 2));
      int local11_12_m4abcd8a51467cc47 = 3;
      BlockPos.MutableBlockPos local12_13_m4abcd8a51467cc47 = BlockPos.ZERO.mutable();

      for (int local13_14_m4abcd8a51467cc47 = local5_6_m4abcd8a51467cc47 - local8_9_m4abcd8a51467cc47;
         local13_14_m4abcd8a51467cc47 <= local5_6_m4abcd8a51467cc47 + local8_9_m4abcd8a51467cc47;
         local13_14_m4abcd8a51467cc47++
      ) {
         for (int local14_15_m4abcd8a51467cc47 = local6_7_m4abcd8a51467cc47 - local8_9_m4abcd8a51467cc47;
            local14_15_m4abcd8a51467cc47 <= local6_7_m4abcd8a51467cc47 + local8_9_m4abcd8a51467cc47;
            local14_15_m4abcd8a51467cc47++
         ) {
            int local15_16_m4abcd8a51467cc47 = Math.abs(local13_14_m4abcd8a51467cc47 - local5_6_m4abcd8a51467cc47)
               + Math.abs(local14_15_m4abcd8a51467cc47 - local6_7_m4abcd8a51467cc47);
            int local16_17_m4abcd8a51467cc47 = Math.max(0, local15_16_m4abcd8a51467cc47 + local10_11_m4abcd8a51467cc47);
            if (local16_17_m4abcd8a51467cc47 < local8_9_m4abcd8a51467cc47) {
               float local17_18_m4abcd8a51467cc47 = local7_8_m4abcd8a51467cc47[local16_17_m4abcd8a51467cc47];
               if (arg0_m4abcd8a51467cc47.nextDouble() < local17_18_m4abcd8a51467cc47) {
                  int local18_19_m4abcd8a51467cc47 = getSurfaceY(
                     arg1_m4abcd8a51467cc47, local13_14_m4abcd8a51467cc47, local14_15_m4abcd8a51467cc47, this.verticalPlacement
                  );
                  int local19_22_m4abcd8a51467cc47 = local3_4_m4abcd8a51467cc47
                     ? local18_19_m4abcd8a51467cc47
                     : Math.min(this.boundingBox.minY(), local18_19_m4abcd8a51467cc47);
                  local12_13_m4abcd8a51467cc47.set(local13_14_m4abcd8a51467cc47, local19_22_m4abcd8a51467cc47, local14_15_m4abcd8a51467cc47);
                  if (Math.abs(local19_22_m4abcd8a51467cc47 - this.boundingBox.minY()) <= 3
                     && this.canBlockBeReplacedByNetherrackOrMagma(arg1_m4abcd8a51467cc47, local12_13_m4abcd8a51467cc47)) {
                     this.placeNetherrackOrMagma(arg0_m4abcd8a51467cc47, arg1_m4abcd8a51467cc47, local12_13_m4abcd8a51467cc47);
                     if (this.properties.overgrown) {
                        this.maybeAddLeavesAbove(arg0_m4abcd8a51467cc47, arg1_m4abcd8a51467cc47, local12_13_m4abcd8a51467cc47);
                     }

                     this.addNetherrackDripColumn(arg0_m4abcd8a51467cc47, arg1_m4abcd8a51467cc47, local12_13_m4abcd8a51467cc47.below());
                  }
               }
            }
         }
      }
   }

   private static StructurePlaceSettings makeSettings(
      StructureTemplateManager arg0_mdcb6cd7c779de160, CompoundTag arg1_mdcb6cd7c779de160, ResourceLocation arg2_mdcb6cd7c779de160
   ) {
      StructureTemplate local3_1_mdcb6cd7c779de160 = arg0_mdcb6cd7c779de160.getOrCreate(arg2_mdcb6cd7c779de160);
      BlockPos local4_2_mdcb6cd7c779de160 = new BlockPos(local3_1_mdcb6cd7c779de160.getSize().getX() / 2, 0, local3_1_mdcb6cd7c779de160.getSize().getZ() / 2);
      return makeSettings(
         Mirror.valueOf(arg1_mdcb6cd7c779de160.getString("Mirror")),
         Rotation.valueOf(arg1_mdcb6cd7c779de160.getString("Rotation")),
         RuinedPortalPiece.VerticalPlacement.byName(arg1_mdcb6cd7c779de160.getString("VerticalPlacement")),
         local4_2_mdcb6cd7c779de160,
         RuinedPortalPiece.Properties.CODEC.parse(new Dynamic<>(NbtOps.INSTANCE, arg1_mdcb6cd7c779de160.get("Properties"))).getPartialOrThrow()
      );
   }

   public RuinedPortalPiece(StructureTemplateManager arg0_m116b7f5e3cd56a0b, CompoundTag arg1_m116b7f5e3cd56a0b) {
      super(
         StructurePieceType.RUINED_PORTAL,
         arg1_m116b7f5e3cd56a0b,
         arg0_m116b7f5e3cd56a0b,
         arg2_m401b65d17f8b6826 -> makeSettings(arg0_m116b7f5e3cd56a0b, arg1_m116b7f5e3cd56a0b, arg2_m401b65d17f8b6826)
      );
      this.verticalPlacement = RuinedPortalPiece.VerticalPlacement.byName(arg1_m116b7f5e3cd56a0b.getString("VerticalPlacement"));
      this.properties = RuinedPortalPiece.Properties.CODEC.parse(new Dynamic<>(NbtOps.INSTANCE, arg1_m116b7f5e3cd56a0b.get("Properties"))).getPartialOrThrow();
   }

   private void placeNetherrackOrMagma(RandomSource arg0_mf862bbe6281f1f92, LevelAccessor arg1_mf862bbe6281f1f92, BlockPos arg2_mf862bbe6281f1f92) {
      if (!this.properties.cold && arg0_mf862bbe6281f1f92.nextFloat() < 0.07F) {
         arg1_mf862bbe6281f1f92.setBlock(arg2_mf862bbe6281f1f92, Blocks.MAGMA_BLOCK.defaultBlockState(), 3);
      } else {
         arg1_mf862bbe6281f1f92.setBlock(arg2_mf862bbe6281f1f92, Blocks.NETHERRACK.defaultBlockState(), 3);
      }
   }

   private void addNetherrackDripColumnsBelowPortal(RandomSource arg0_m849becc940305c22, LevelAccessor arg1_m849becc940305c22) {
      for (int local3_1_m849becc940305c22 = this.boundingBox.minX() + 1; local3_1_m849becc940305c22 < this.boundingBox.maxX(); local3_1_m849becc940305c22++) {
         for (int local4_2_m849becc940305c22 = this.boundingBox.minZ() + 1; local4_2_m849becc940305c22 < this.boundingBox.maxZ(); local4_2_m849becc940305c22++) {
            BlockPos local5_3_m849becc940305c22 = new BlockPos(local3_1_m849becc940305c22, this.boundingBox.minY(), local4_2_m849becc940305c22);
            if (arg1_m849becc940305c22.getBlockState(local5_3_m849becc940305c22).is(Blocks.NETHERRACK)) {
               this.addNetherrackDripColumn(arg0_m849becc940305c22, arg1_m849becc940305c22, local5_3_m849becc940305c22.below());
            }
         }
      }
   }

   private void maybeAddLeavesAbove(RandomSource arg0_mb1ff9df6a7ce4368, LevelAccessor arg1_mb1ff9df6a7ce4368, BlockPos arg2_mb1ff9df6a7ce4368) {
      if (arg0_mb1ff9df6a7ce4368.nextFloat() < 0.5F
         && arg1_mb1ff9df6a7ce4368.getBlockState(arg2_mb1ff9df6a7ce4368).is(Blocks.NETHERRACK)
         && arg1_mb1ff9df6a7ce4368.getBlockState(arg2_mb1ff9df6a7ce4368.above()).isAir()) {
         arg1_mb1ff9df6a7ce4368.setBlock(arg2_mb1ff9df6a7ce4368.above(), Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true), 3);
      }
   }

   private void maybeAddVines(RandomSource arg0_mbd5739dc25c7e1cc, LevelAccessor arg1_mbd5739dc25c7e1cc, BlockPos arg2_mbd5739dc25c7e1cc) {
      BlockState local4_1_mbd5739dc25c7e1cc = arg1_mbd5739dc25c7e1cc.getBlockState(arg2_mbd5739dc25c7e1cc);
      if (!local4_1_mbd5739dc25c7e1cc.isAir() && !local4_1_mbd5739dc25c7e1cc.is(Blocks.VINE)) {
         Direction local5_2_mbd5739dc25c7e1cc = getRandomHorizontalDirection(arg0_mbd5739dc25c7e1cc);
         BlockPos local6_3_mbd5739dc25c7e1cc = arg2_mbd5739dc25c7e1cc.relative(local5_2_mbd5739dc25c7e1cc);
         BlockState local7_4_mbd5739dc25c7e1cc = arg1_mbd5739dc25c7e1cc.getBlockState(local6_3_mbd5739dc25c7e1cc);
         if (local7_4_mbd5739dc25c7e1cc.isAir()
            && Block.isFaceFull(local4_1_mbd5739dc25c7e1cc.getCollisionShape(arg1_mbd5739dc25c7e1cc, arg2_mbd5739dc25c7e1cc), local5_2_mbd5739dc25c7e1cc)) {
            BooleanProperty local8_5_mbd5739dc25c7e1cc = VineBlock.getPropertyForFace(local5_2_mbd5739dc25c7e1cc.getOpposite());
            arg1_mbd5739dc25c7e1cc.setBlock(local6_3_mbd5739dc25c7e1cc, Blocks.VINE.defaultBlockState().setValue(local8_5_mbd5739dc25c7e1cc, true), 3);
         }
      }
   }

   private static ProcessorRule getLavaProcessorRule(
      RuinedPortalPiece.VerticalPlacement arg0_mf57a273c4b9c1c70, RuinedPortalPiece.Properties arg1_mf57a273c4b9c1c70
   ) {
      if (arg0_mf57a273c4b9c1c70 == RuinedPortalPiece.VerticalPlacement.ON_OCEAN_FLOOR) {
         return getBlockReplaceRule(Blocks.LAVA, Blocks.MAGMA_BLOCK);
      } else {
         return arg1_mf57a273c4b9c1c70.cold ? getBlockReplaceRule(Blocks.LAVA, Blocks.NETHERRACK) : getBlockReplaceRule(Blocks.LAVA, 0.2F, Blocks.MAGMA_BLOCK);
      }
   }

   @Override
   public void postProcess(
      WorldGenLevel arg0_mdfa9a5ff6dd20b9e,
      StructureManager arg1_mdfa9a5ff6dd20b9e,
      ChunkGenerator arg2_mdfa9a5ff6dd20b9e,
      RandomSource arg3_mdfa9a5ff6dd20b9e,
      BoundingBox arg4_mdfa9a5ff6dd20b9e,
      ChunkPos arg5_mdfa9a5ff6dd20b9e,
      BlockPos arg6_mdfa9a5ff6dd20b9e
   ) {
      BoundingBox local8_1_mdfa9a5ff6dd20b9e = this.template.getBoundingBox(this.placeSettings, this.templatePosition);
      if (arg4_mdfa9a5ff6dd20b9e.isInside(local8_1_mdfa9a5ff6dd20b9e.getCenter())) {
         arg4_mdfa9a5ff6dd20b9e.encapsulate(local8_1_mdfa9a5ff6dd20b9e);
         super.postProcess(
            arg0_mdfa9a5ff6dd20b9e,
            arg1_mdfa9a5ff6dd20b9e,
            arg2_mdfa9a5ff6dd20b9e,
            arg3_mdfa9a5ff6dd20b9e,
            arg4_mdfa9a5ff6dd20b9e,
            arg5_mdfa9a5ff6dd20b9e,
            arg6_mdfa9a5ff6dd20b9e
         );
         this.spreadNetherrack(arg3_mdfa9a5ff6dd20b9e, arg0_mdfa9a5ff6dd20b9e);
         this.addNetherrackDripColumnsBelowPortal(arg3_mdfa9a5ff6dd20b9e, arg0_mdfa9a5ff6dd20b9e);
         if (this.properties.vines || this.properties.overgrown) {
            BlockPos.betweenClosedStream(this.getBoundingBox()).forEach(arg2_mbf5ff216cdff4c27 -> {
               if (this.properties.vines) {
                  this.maybeAddVines(arg3_mdfa9a5ff6dd20b9e, arg0_mdfa9a5ff6dd20b9e, arg2_mbf5ff216cdff4c27);
               }

               if (this.properties.overgrown) {
                  this.maybeAddLeavesAbove(arg3_mdfa9a5ff6dd20b9e, arg0_mdfa9a5ff6dd20b9e, arg2_mbf5ff216cdff4c27);
               }
            });
         }
      }
   }

   public static class Properties {
      public static final Codec<RuinedPortalPiece.Properties> CODEC = RecordCodecBuilder.create(
         arg0_mb40bae0ef5b17c6c -> arg0_mb40bae0ef5b17c6c.group(
               Codec.BOOL.fieldOf("cold").forGetter(arg0_m0183eeed40cd1a32 -> arg0_m0183eeed40cd1a32.cold),
               Codec.FLOAT.fieldOf("mossiness").forGetter(arg0_m7d11cc8deee75e6a -> arg0_m7d11cc8deee75e6a.mossiness),
               Codec.BOOL.fieldOf("air_pocket").forGetter(arg0_m2593fc18b823b8e9 -> arg0_m2593fc18b823b8e9.airPocket),
               Codec.BOOL.fieldOf("overgrown").forGetter(arg0_mbe3342c8f5476052 -> arg0_mbe3342c8f5476052.overgrown),
               Codec.BOOL.fieldOf("vines").forGetter(arg0_mb848064f92d20ded -> arg0_mb848064f92d20ded.vines),
               Codec.BOOL.fieldOf("replace_with_blackstone").forGetter(arg0_m8f1a388bd468d3c6 -> arg0_m8f1a388bd468d3c6.replaceWithBlackstone)
            )
            .apply(arg0_mb40bae0ef5b17c6c, RuinedPortalPiece.Properties::new)
      );
      public boolean cold;
      public float mossiness;
      public boolean airPocket;
      public boolean overgrown;
      public boolean vines;
      public boolean replaceWithBlackstone;

      public Properties(
         boolean arg0_mb2f207bde2ccd9cf,
         float arg1_mb2f207bde2ccd9cf,
         boolean arg2_mb2f207bde2ccd9cf,
         boolean arg3_mb2f207bde2ccd9cf,
         boolean arg4_mb2f207bde2ccd9cf,
         boolean arg5_mb2f207bde2ccd9cf
      ) {
         this.cold = arg0_mb2f207bde2ccd9cf;
         this.mossiness = arg1_mb2f207bde2ccd9cf;
         this.airPocket = arg2_mb2f207bde2ccd9cf;
         this.overgrown = arg3_mb2f207bde2ccd9cf;
         this.vines = arg4_mb2f207bde2ccd9cf;
         this.replaceWithBlackstone = arg5_mb2f207bde2ccd9cf;
      }

      public Properties() {
      }
   }

   public enum VerticalPlacement implements StringRepresentable {
      ON_LAND_SURFACE("on_land_surface"),
      PARTLY_BURIED("partly_buried"),
      ON_OCEAN_FLOOR("on_ocean_floor"),
      IN_MOUNTAIN("in_mountain"),
      UNDERGROUND("underground"),
      IN_NETHER("in_nether");

      public static final StringRepresentable.EnumCodec<RuinedPortalPiece.VerticalPlacement> CODEC = StringRepresentable.fromEnum(
         RuinedPortalPiece.VerticalPlacement::values
      );
      private final String name;

      VerticalPlacement(String var3) {
         this.name = var3;
      }

      public String getName() {
         return this.name;
      }

      public static RuinedPortalPiece.VerticalPlacement byName(String var0) {
         return CODEC.byName(var0);
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
