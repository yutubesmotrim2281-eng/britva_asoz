package net.minecraft.world.level.levelgen.structure;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import java.util.function.Function;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.slf4j.Logger;

public abstract class TemplateStructurePiece extends StructurePiece {
   private static final Logger LOGGER = LogUtils.getLogger();
   protected final String templateName;
   protected StructureTemplate template;
   protected StructurePlaceSettings placeSettings;
   protected BlockPos templatePosition;

   @Override
   public void postProcess(
      WorldGenLevel arg0_m7da088401518df1f,
      StructureManager arg1_m7da088401518df1f,
      ChunkGenerator arg2_m7da088401518df1f,
      RandomSource arg3_m7da088401518df1f,
      BoundingBox arg4_m7da088401518df1f,
      ChunkPos arg5_m7da088401518df1f,
      BlockPos arg6_m7da088401518df1f
   ) {
      this.placeSettings.setBoundingBox(arg4_m7da088401518df1f);
      this.boundingBox = this.template.getBoundingBox(this.placeSettings, this.templatePosition);
      if (this.template.placeInWorld(arg0_m7da088401518df1f, this.templatePosition, arg6_m7da088401518df1f, this.placeSettings, arg3_m7da088401518df1f, 2)) {
         for (StructureTemplate.StructureBlockInfo local9_2_m7da088401518df1f : this.template
            .filterBlocks(this.templatePosition, this.placeSettings, Blocks.STRUCTURE_BLOCK)) {
            if (local9_2_m7da088401518df1f.nbt() != null) {
               StructureMode local10_3_m7da088401518df1f = StructureMode.valueOf(local9_2_m7da088401518df1f.nbt().getString("mode"));
               if (local10_3_m7da088401518df1f == StructureMode.DATA) {
                  this.handleDataMarker(
                     local9_2_m7da088401518df1f.nbt().getString("metadata"),
                     local9_2_m7da088401518df1f.pos(),
                     arg0_m7da088401518df1f,
                     arg3_m7da088401518df1f,
                     arg4_m7da088401518df1f
                  );
               }
            }
         }

         for (StructureTemplate.StructureBlockInfo local9_7_m7da088401518df1f : this.template
            .filterBlocks(this.templatePosition, this.placeSettings, Blocks.JIGSAW)) {
            if (local9_7_m7da088401518df1f.nbt() != null) {
               String local10_8_m7da088401518df1f = local9_7_m7da088401518df1f.nbt().getString("final_state");
               BlockState local11_9_m7da088401518df1f = Blocks.AIR.defaultBlockState();

               try {
                  local11_9_m7da088401518df1f = BlockStateParser.parseForBlock(
                        arg0_m7da088401518df1f.holderLookup(Registries.BLOCK), local10_8_m7da088401518df1f, true
                     )
                     .blockState();
               } catch (CommandSyntaxException local12_12_m7da088401518df1f) {
                  LOGGER.error("Error while parsing blockstate {} in jigsaw block @ {}", local10_8_m7da088401518df1f, local9_7_m7da088401518df1f.pos());
               }

               arg0_m7da088401518df1f.setBlock(local9_7_m7da088401518df1f.pos(), local11_9_m7da088401518df1f, 3);
            }
         }
      }
   }

   public TemplateStructurePiece(
      StructurePieceType arg0_m4de04f3fe86d1760,
      int arg1_m4de04f3fe86d1760,
      StructureTemplateManager arg2_m4de04f3fe86d1760,
      ResourceLocation arg3_m4de04f3fe86d1760,
      String arg4_m4de04f3fe86d1760,
      StructurePlaceSettings arg5_m4de04f3fe86d1760,
      BlockPos arg6_m4de04f3fe86d1760
   ) {
      super(
         arg0_m4de04f3fe86d1760,
         arg1_m4de04f3fe86d1760,
         arg2_m4de04f3fe86d1760.getOrCreate(arg3_m4de04f3fe86d1760).getBoundingBox(arg5_m4de04f3fe86d1760, arg6_m4de04f3fe86d1760)
      );
      this.setOrientation(Direction.NORTH);
      this.templateName = arg4_m4de04f3fe86d1760;
      this.templatePosition = arg6_m4de04f3fe86d1760;
      this.template = arg2_m4de04f3fe86d1760.getOrCreate(arg3_m4de04f3fe86d1760);
      this.placeSettings = arg5_m4de04f3fe86d1760;
   }

   @Deprecated
   @Override
   public void move(int arg0_m3313b704896d9035, int arg1_m3313b704896d9035, int arg2_m3313b704896d9035) {
      super.move(arg0_m3313b704896d9035, arg1_m3313b704896d9035, arg2_m3313b704896d9035);
      this.templatePosition = this.templatePosition.offset(arg0_m3313b704896d9035, arg1_m3313b704896d9035, arg2_m3313b704896d9035);
   }

   protected abstract void handleDataMarker(String var1, BlockPos var2, ServerLevelAccessor var3, RandomSource var4, BoundingBox var5);

   @Override
   public Rotation getRotation() {
      return this.placeSettings.getRotation();
   }

   protected ResourceLocation makeTemplateLocation() {
      return ResourceLocation.parse(this.templateName);
   }

   public StructurePlaceSettings placeSettings() {
      return this.placeSettings;
   }

   public BlockPos templatePosition() {
      return this.templatePosition;
   }

   @Override
   protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_mcc6ef5234114fe0b, CompoundTag arg1_mcc6ef5234114fe0b) {
      arg1_mcc6ef5234114fe0b.putInt("TPX", this.templatePosition.getX());
      arg1_mcc6ef5234114fe0b.putInt("TPY", this.templatePosition.getY());
      arg1_mcc6ef5234114fe0b.putInt("TPZ", this.templatePosition.getZ());
      arg1_mcc6ef5234114fe0b.putString("Template", this.templateName);
   }

   public StructureTemplate template() {
      return this.template;
   }

   public TemplateStructurePiece(
      StructurePieceType arg0_mb23e7db6f2942f48,
      CompoundTag arg1_mb23e7db6f2942f48,
      StructureTemplateManager arg2_mb23e7db6f2942f48,
      Function<ResourceLocation, StructurePlaceSettings> arg3_mb23e7db6f2942f48
   ) {
      super(arg0_mb23e7db6f2942f48, arg1_mb23e7db6f2942f48);
      this.setOrientation(Direction.NORTH);
      this.templateName = arg1_mb23e7db6f2942f48.getString("Template");
      this.templatePosition = new BlockPos(arg1_mb23e7db6f2942f48.getInt("TPX"), arg1_mb23e7db6f2942f48.getInt("TPY"), arg1_mb23e7db6f2942f48.getInt("TPZ"));
      ResourceLocation local5_1_mb23e7db6f2942f48 = this.makeTemplateLocation();
      this.template = arg2_mb23e7db6f2942f48.getOrCreate(local5_1_mb23e7db6f2942f48);
      this.placeSettings = arg3_mb23e7db6f2942f48.apply(local5_1_mb23e7db6f2942f48);
      this.boundingBox = this.template.getBoundingBox(this.placeSettings, this.templatePosition);
   }
}
