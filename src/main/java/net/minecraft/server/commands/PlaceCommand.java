package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.TemplateMirrorArgument;
import net.minecraft.commands.arguments.TemplateRotationArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockRotProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.ResourceLocationException;

public class PlaceCommand {
   private static final SimpleCommandExceptionType ERROR_FEATURE_FAILED = new SimpleCommandExceptionType(
      Component.translatable("commands.place.feature.failed")
   );
   private static final SimpleCommandExceptionType ERROR_JIGSAW_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.place.jigsaw.failed"));
   private static final SimpleCommandExceptionType ERROR_STRUCTURE_FAILED = new SimpleCommandExceptionType(
      Component.translatable("commands.place.structure.failed")
   );
   private static final DynamicCommandExceptionType ERROR_TEMPLATE_INVALID = new DynamicCommandExceptionType(
      arg0_m1cb8749b5e2cedbe -> Component.translatableEscape("commands.place.template.invalid", arg0_m1cb8749b5e2cedbe)
   );
   private static final SimpleCommandExceptionType ERROR_TEMPLATE_FAILED = new SimpleCommandExceptionType(
      Component.translatable("commands.place.template.failed")
   );
   private static final SuggestionProvider<CommandSourceStack> SUGGEST_TEMPLATES = (arg0_m3803bc6dce80d46a, arg1_m3803bc6dce80d46a) -> {
      StructureTemplateManager local2_1_m3803bc6dce80d46a = arg0_m3803bc6dce80d46a.getSource().getLevel().getStructureManager();
      return SharedSuggestionProvider.suggestResource(local2_1_m3803bc6dce80d46a.listTemplates(), arg1_m3803bc6dce80d46a);
   };

   public static int placeStructure(
      CommandSourceStack arg0_mabc8ad8777ea3a3f, Holder.Reference<Structure> arg1_mabc8ad8777ea3a3f, BlockPos arg2_mabc8ad8777ea3a3f
   ) throws CommandSyntaxException {
      ServerLevel local3_1_mabc8ad8777ea3a3f = arg0_mabc8ad8777ea3a3f.getLevel();
      Structure local4_2_mabc8ad8777ea3a3f = arg1_mabc8ad8777ea3a3f.value();
      ChunkGenerator local5_3_mabc8ad8777ea3a3f = local3_1_mabc8ad8777ea3a3f.getChunkSource().getGenerator();
      StructureStart local6_4_mabc8ad8777ea3a3f = local4_2_mabc8ad8777ea3a3f.generate(
         arg1_mabc8ad8777ea3a3f,
         local3_1_mabc8ad8777ea3a3f.dimension(),
         arg0_mabc8ad8777ea3a3f.registryAccess(),
         local5_3_mabc8ad8777ea3a3f,
         local5_3_mabc8ad8777ea3a3f.getBiomeSource(),
         local3_1_mabc8ad8777ea3a3f.getChunkSource().randomState(),
         local3_1_mabc8ad8777ea3a3f.getStructureManager(),
         local3_1_mabc8ad8777ea3a3f.getSeed(),
         new ChunkPos(arg2_mabc8ad8777ea3a3f),
         0,
         local3_1_mabc8ad8777ea3a3f,
         arg0_m9df9c73ac31beaaf -> true
      );
      if (!local6_4_mabc8ad8777ea3a3f.isValid()) {
         throw ERROR_STRUCTURE_FAILED.create();
      }

      BoundingBox local7_6_mabc8ad8777ea3a3f = local6_4_mabc8ad8777ea3a3f.getBoundingBox();
      ChunkPos local8_7_mabc8ad8777ea3a3f = new ChunkPos(
         SectionPos.blockToSectionCoord(local7_6_mabc8ad8777ea3a3f.minX()), SectionPos.blockToSectionCoord(local7_6_mabc8ad8777ea3a3f.minZ())
      );
      ChunkPos local9_8_mabc8ad8777ea3a3f = new ChunkPos(
         SectionPos.blockToSectionCoord(local7_6_mabc8ad8777ea3a3f.maxX()), SectionPos.blockToSectionCoord(local7_6_mabc8ad8777ea3a3f.maxZ())
      );
      checkLoaded(local3_1_mabc8ad8777ea3a3f, local8_7_mabc8ad8777ea3a3f, local9_8_mabc8ad8777ea3a3f);
      ChunkPos.rangeClosed(local8_7_mabc8ad8777ea3a3f, local9_8_mabc8ad8777ea3a3f)
         .forEach(
            arg3_m85579b81e73f309d -> local6_4_mabc8ad8777ea3a3f.placeInChunk(
               local3_1_mabc8ad8777ea3a3f,
               local3_1_mabc8ad8777ea3a3f.structureManager(),
               local5_3_mabc8ad8777ea3a3f,
               local3_1_mabc8ad8777ea3a3f.getRandom(),
               new BoundingBox(
                  arg3_m85579b81e73f309d.getMinBlockX(),
                  local3_1_mabc8ad8777ea3a3f.getMinY(),
                  arg3_m85579b81e73f309d.getMinBlockZ(),
                  arg3_m85579b81e73f309d.getMaxBlockX(),
                  local3_1_mabc8ad8777ea3a3f.getMaxY() + 1,
                  arg3_m85579b81e73f309d.getMaxBlockZ()
               ),
               arg3_m85579b81e73f309d
            )
         );
      String local10_9_mabc8ad8777ea3a3f = arg1_mabc8ad8777ea3a3f.key().location().toString();
      arg0_mabc8ad8777ea3a3f.sendSuccess(
         () -> Component.translatable(
            "commands.place.structure.success",
            local10_9_mabc8ad8777ea3a3f,
            arg2_mabc8ad8777ea3a3f.getX(),
            arg2_mabc8ad8777ea3a3f.getY(),
            arg2_mabc8ad8777ea3a3f.getZ()
         ),
         true
      );
      return 1;
   }

   public static int placeJigsaw(
      CommandSourceStack arg0_mc430810da1a710c5,
      Holder<StructureTemplatePool> arg1_mc430810da1a710c5,
      ResourceLocation arg2_mc430810da1a710c5,
      int arg3_mc430810da1a710c5,
      BlockPos arg4_mc430810da1a710c5
   ) throws CommandSyntaxException {
      ServerLevel local5_1_mc430810da1a710c5 = arg0_mc430810da1a710c5.getLevel();
      ChunkPos local6_2_mc430810da1a710c5 = new ChunkPos(arg4_mc430810da1a710c5);
      checkLoaded(local5_1_mc430810da1a710c5, local6_2_mc430810da1a710c5, local6_2_mc430810da1a710c5);
      if (!JigsawPlacement.generateJigsaw(
         local5_1_mc430810da1a710c5, arg1_mc430810da1a710c5, arg2_mc430810da1a710c5, arg3_mc430810da1a710c5, arg4_mc430810da1a710c5, false
      )) {
         throw ERROR_JIGSAW_FAILED.create();
      }

      arg0_mc430810da1a710c5.sendSuccess(
         () -> Component.translatable(
            "commands.place.jigsaw.success", arg4_mc430810da1a710c5.getX(), arg4_mc430810da1a710c5.getY(), arg4_mc430810da1a710c5.getZ()
         ),
         true
      );
      return 1;
   }

   public static int placeFeature(
      CommandSourceStack arg0_m20e72bcb2bfbc567, Holder.Reference<ConfiguredFeature<?, ?>> arg1_m20e72bcb2bfbc567, BlockPos arg2_m20e72bcb2bfbc567
   ) throws CommandSyntaxException {
      ServerLevel local3_1_m20e72bcb2bfbc567 = arg0_m20e72bcb2bfbc567.getLevel();
      ConfiguredFeature<?, ?> local4_2_m20e72bcb2bfbc567 = arg1_m20e72bcb2bfbc567.value();
      ChunkPos local5_3_m20e72bcb2bfbc567 = new ChunkPos(arg2_m20e72bcb2bfbc567);
      checkLoaded(
         local3_1_m20e72bcb2bfbc567,
         new ChunkPos(local5_3_m20e72bcb2bfbc567.x - 1, local5_3_m20e72bcb2bfbc567.z - 1),
         new ChunkPos(local5_3_m20e72bcb2bfbc567.x + 1, local5_3_m20e72bcb2bfbc567.z + 1)
      );
      if (!local4_2_m20e72bcb2bfbc567.place(
         local3_1_m20e72bcb2bfbc567, local3_1_m20e72bcb2bfbc567.getChunkSource().getGenerator(), local3_1_m20e72bcb2bfbc567.getRandom(), arg2_m20e72bcb2bfbc567
      )) {
         throw ERROR_FEATURE_FAILED.create();
      }

      String local6_5_m20e72bcb2bfbc567 = arg1_m20e72bcb2bfbc567.key().location().toString();
      arg0_m20e72bcb2bfbc567.sendSuccess(
         () -> Component.translatable(
            "commands.place.feature.success",
            local6_5_m20e72bcb2bfbc567,
            arg2_m20e72bcb2bfbc567.getX(),
            arg2_m20e72bcb2bfbc567.getY(),
            arg2_m20e72bcb2bfbc567.getZ()
         ),
         true
      );
      return 1;
   }

   private static void checkLoaded(ServerLevel arg0_mef5facc9468960bc, ChunkPos arg1_mef5facc9468960bc, ChunkPos arg2_mef5facc9468960bc) throws CommandSyntaxException {
      if (ChunkPos.rangeClosed(arg1_mef5facc9468960bc, arg2_mef5facc9468960bc)
         .filter(arg1_m5fa70894c5dbc970 -> !arg0_mef5facc9468960bc.isLoaded(arg1_m5fa70894c5dbc970.getWorldPosition()))
         .findAny()
         .isPresent()) {
         throw BlockPosArgument.ERROR_NOT_LOADED.create();
      }
   }

   public static int placeTemplate(
      CommandSourceStack arg0_md968ebcc7cfa243a,
      ResourceLocation arg1_md968ebcc7cfa243a,
      BlockPos arg2_md968ebcc7cfa243a,
      Rotation arg3_md968ebcc7cfa243a,
      Mirror arg4_md968ebcc7cfa243a,
      float arg5_md968ebcc7cfa243a,
      int arg6_md968ebcc7cfa243a
   ) throws CommandSyntaxException {
      ServerLevel local7_1_md968ebcc7cfa243a = arg0_md968ebcc7cfa243a.getLevel();
      StructureTemplateManager local8_2_md968ebcc7cfa243a = local7_1_md968ebcc7cfa243a.getStructureManager();

      Optional<StructureTemplate> local9_3_md968ebcc7cfa243a;
      try {
         local9_3_md968ebcc7cfa243a = local8_2_md968ebcc7cfa243a.get(arg1_md968ebcc7cfa243a);
      } catch (net.minecraft.ResourceLocationException local10_5_md968ebcc7cfa243a) {
         throw ERROR_TEMPLATE_INVALID.create(arg1_md968ebcc7cfa243a);
      }

      if (local9_3_md968ebcc7cfa243a.isEmpty()) {
         throw ERROR_TEMPLATE_INVALID.create(arg1_md968ebcc7cfa243a);
      }

      StructureTemplate local10_8_md968ebcc7cfa243a = local9_3_md968ebcc7cfa243a.get();
      checkLoaded(
         local7_1_md968ebcc7cfa243a, new ChunkPos(arg2_md968ebcc7cfa243a), new ChunkPos(arg2_md968ebcc7cfa243a.offset(local10_8_md968ebcc7cfa243a.getSize()))
      );
      StructurePlaceSettings local11_9_md968ebcc7cfa243a = new StructurePlaceSettings().setMirror(arg4_md968ebcc7cfa243a).setRotation(arg3_md968ebcc7cfa243a);
      if (arg5_md968ebcc7cfa243a < 1.0F) {
         local11_9_md968ebcc7cfa243a.clearProcessors()
            .addProcessor(new BlockRotProcessor(arg5_md968ebcc7cfa243a))
            .setRandom(StructureBlockEntity.createRandom(arg6_md968ebcc7cfa243a));
      }

      boolean local12_11_md968ebcc7cfa243a = local10_8_md968ebcc7cfa243a.placeInWorld(
         local7_1_md968ebcc7cfa243a,
         arg2_md968ebcc7cfa243a,
         arg2_md968ebcc7cfa243a,
         local11_9_md968ebcc7cfa243a,
         StructureBlockEntity.createRandom(arg6_md968ebcc7cfa243a),
         2
      );
      if (!local12_11_md968ebcc7cfa243a) {
         throw ERROR_TEMPLATE_FAILED.create();
      }

      arg0_md968ebcc7cfa243a.sendSuccess(
         () -> Component.translatable(
            "commands.place.template.success",
            Component.translationArg(arg1_md968ebcc7cfa243a),
            arg2_md968ebcc7cfa243a.getX(),
            arg2_md968ebcc7cfa243a.getY(),
            arg2_md968ebcc7cfa243a.getZ()
         ),
         true
      );
      return 1;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mda9944712ec9eed6) {
      arg0_mda9944712ec9eed6.register(
         Commands.literal("place")
            .requires(arg0_m024b80ceb95d3673 -> arg0_m024b80ceb95d3673.hasPermission(2))
            .then(
               Commands.literal("feature")
                  .then(
                     Commands.argument("feature", ResourceKeyArgument.key(Registries.CONFIGURED_FEATURE))
                        .executes(
                           arg0_mc8aae5f4d64cd342 -> placeFeature(
                              arg0_mc8aae5f4d64cd342.getSource(),
                              ResourceKeyArgument.getConfiguredFeature(arg0_mc8aae5f4d64cd342, "feature"),
                              BlockPos.containing(arg0_mc8aae5f4d64cd342.getSource().getPosition())
                           )
                        )
                        .then(
                           Commands.argument("pos", BlockPosArgument.blockPos())
                              .executes(
                                 arg0_m423c35381309336f -> placeFeature(
                                    arg0_m423c35381309336f.getSource(),
                                    ResourceKeyArgument.getConfiguredFeature(arg0_m423c35381309336f, "feature"),
                                    BlockPosArgument.getLoadedBlockPos(arg0_m423c35381309336f, "pos")
                                 )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("jigsaw")
                  .then(
                     Commands.argument("pool", ResourceKeyArgument.key(Registries.TEMPLATE_POOL))
                        .then(
                           Commands.argument("target", ResourceLocationArgument.id())
                              .then(
                                 Commands.argument("max_depth", IntegerArgumentType.integer(1, 20))
                                    .executes(
                                       arg0_mf52aa1aaea05a050 -> placeJigsaw(
                                          arg0_mf52aa1aaea05a050.getSource(),
                                          ResourceKeyArgument.getStructureTemplatePool(arg0_mf52aa1aaea05a050, "pool"),
                                          ResourceLocationArgument.getId(arg0_mf52aa1aaea05a050, "target"),
                                          IntegerArgumentType.getInteger(arg0_mf52aa1aaea05a050, "max_depth"),
                                          BlockPos.containing(arg0_mf52aa1aaea05a050.getSource().getPosition())
                                       )
                                    )
                                    .then(
                                       Commands.argument("position", BlockPosArgument.blockPos())
                                          .executes(
                                             arg0_mafc29ec975d60123 -> placeJigsaw(
                                                arg0_mafc29ec975d60123.getSource(),
                                                ResourceKeyArgument.getStructureTemplatePool(arg0_mafc29ec975d60123, "pool"),
                                                ResourceLocationArgument.getId(arg0_mafc29ec975d60123, "target"),
                                                IntegerArgumentType.getInteger(arg0_mafc29ec975d60123, "max_depth"),
                                                BlockPosArgument.getLoadedBlockPos(arg0_mafc29ec975d60123, "position")
                                             )
                                          )
                                    )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("structure")
                  .then(
                     Commands.argument("structure", ResourceKeyArgument.key(Registries.STRUCTURE))
                        .executes(
                           arg0_m7c73b31dc67c6926 -> placeStructure(
                              arg0_m7c73b31dc67c6926.getSource(),
                              ResourceKeyArgument.getStructure(arg0_m7c73b31dc67c6926, "structure"),
                              BlockPos.containing(arg0_m7c73b31dc67c6926.getSource().getPosition())
                           )
                        )
                        .then(
                           Commands.argument("pos", BlockPosArgument.blockPos())
                              .executes(
                                 arg0_m4f8bedf3e85d2c12 -> placeStructure(
                                    arg0_m4f8bedf3e85d2c12.getSource(),
                                    ResourceKeyArgument.getStructure(arg0_m4f8bedf3e85d2c12, "structure"),
                                    BlockPosArgument.getLoadedBlockPos(arg0_m4f8bedf3e85d2c12, "pos")
                                 )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("template")
                  .then(
                     Commands.argument("template", ResourceLocationArgument.id())
                        .suggests(SUGGEST_TEMPLATES)
                        .executes(
                           arg0_mf35ae243014beb49 -> placeTemplate(
                              arg0_mf35ae243014beb49.getSource(),
                              ResourceLocationArgument.getId(arg0_mf35ae243014beb49, "template"),
                              BlockPos.containing(arg0_mf35ae243014beb49.getSource().getPosition()),
                              Rotation.NONE,
                              Mirror.NONE,
                              1.0F,
                              0
                           )
                        )
                        .then(
                           Commands.argument("pos", BlockPosArgument.blockPos())
                              .executes(
                                 arg0_mcee383279d7fa6bf -> placeTemplate(
                                    arg0_mcee383279d7fa6bf.getSource(),
                                    ResourceLocationArgument.getId(arg0_mcee383279d7fa6bf, "template"),
                                    BlockPosArgument.getLoadedBlockPos(arg0_mcee383279d7fa6bf, "pos"),
                                    Rotation.NONE,
                                    Mirror.NONE,
                                    1.0F,
                                    0
                                 )
                              )
                              .then(
                                 Commands.argument("rotation", TemplateRotationArgument.templateRotation())
                                    .executes(
                                       arg0_mf33bee3f85d0f614 -> placeTemplate(
                                          arg0_mf33bee3f85d0f614.getSource(),
                                          ResourceLocationArgument.getId(arg0_mf33bee3f85d0f614, "template"),
                                          BlockPosArgument.getLoadedBlockPos(arg0_mf33bee3f85d0f614, "pos"),
                                          TemplateRotationArgument.getRotation(arg0_mf33bee3f85d0f614, "rotation"),
                                          Mirror.NONE,
                                          1.0F,
                                          0
                                       )
                                    )
                                    .then(
                                       Commands.argument("mirror", TemplateMirrorArgument.templateMirror())
                                          .executes(
                                             arg0_m8c6c3ac53dbb8efa -> placeTemplate(
                                                arg0_m8c6c3ac53dbb8efa.getSource(),
                                                ResourceLocationArgument.getId(arg0_m8c6c3ac53dbb8efa, "template"),
                                                BlockPosArgument.getLoadedBlockPos(arg0_m8c6c3ac53dbb8efa, "pos"),
                                                TemplateRotationArgument.getRotation(arg0_m8c6c3ac53dbb8efa, "rotation"),
                                                TemplateMirrorArgument.getMirror(arg0_m8c6c3ac53dbb8efa, "mirror"),
                                                1.0F,
                                                0
                                             )
                                          )
                                          .then(
                                             Commands.argument("integrity", FloatArgumentType.floatArg(0.0F, 1.0F))
                                                .executes(
                                                   arg0_mc1506b7b964e28ff -> placeTemplate(
                                                      arg0_mc1506b7b964e28ff.getSource(),
                                                      ResourceLocationArgument.getId(arg0_mc1506b7b964e28ff, "template"),
                                                      BlockPosArgument.getLoadedBlockPos(arg0_mc1506b7b964e28ff, "pos"),
                                                      TemplateRotationArgument.getRotation(arg0_mc1506b7b964e28ff, "rotation"),
                                                      TemplateMirrorArgument.getMirror(arg0_mc1506b7b964e28ff, "mirror"),
                                                      FloatArgumentType.getFloat(arg0_mc1506b7b964e28ff, "integrity"),
                                                      0
                                                   )
                                                )
                                                .then(
                                                   Commands.argument("seed", IntegerArgumentType.integer())
                                                      .executes(
                                                         arg0_meb81f4349f4466ff -> placeTemplate(
                                                            arg0_meb81f4349f4466ff.getSource(),
                                                            ResourceLocationArgument.getId(arg0_meb81f4349f4466ff, "template"),
                                                            BlockPosArgument.getLoadedBlockPos(arg0_meb81f4349f4466ff, "pos"),
                                                            TemplateRotationArgument.getRotation(arg0_meb81f4349f4466ff, "rotation"),
                                                            TemplateMirrorArgument.getMirror(arg0_meb81f4349f4466ff, "mirror"),
                                                            FloatArgumentType.getFloat(arg0_meb81f4349f4466ff, "integrity"),
                                                            IntegerArgumentType.getInteger(arg0_meb81f4349f4466ff, "seed")
                                                         )
                                                      )
                                                )
                                          )
                                    )
                              )
                        )
                  )
            )
      );
   }
}
