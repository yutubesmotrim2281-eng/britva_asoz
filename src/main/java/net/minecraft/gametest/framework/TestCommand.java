package net.minecraft.gametest.framework;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.FileUtil;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.structures.NbtToSnbt;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.commons.lang3.mutable.MutableInt;
import org.slf4j.Logger;

public class TestCommand {
   public static final int STRUCTURE_BLOCK_NEARBY_SEARCH_RADIUS = 15;
   public static final int STRUCTURE_BLOCK_FULL_SEARCH_RADIUS = 200;
   public static final int VERIFY_TEST_GRID_AXIS_SIZE = 10;
   public static final int VERIFY_TEST_BATCH_SIZE = 100;
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int DEFAULT_CLEAR_RADIUS = 200;
   private static final int MAX_CLEAR_RADIUS = 1024;
   private static final int TEST_POS_Z_OFFSET_FROM_PLAYER = 3;
   private static final int SHOW_POS_DURATION_MS = 10000;
   private static final int DEFAULT_X_SIZE = 5;
   private static final int DEFAULT_Y_SIZE = 5;
   private static final int DEFAULT_Z_SIZE = 5;
   private static final String STRUCTURE_BLOCK_ENTITY_COULD_NOT_BE_FOUND = "Structure block entity could not be found";
   private static final TestFinder.Builder<TestCommand.Runner> testFinder = new TestFinder.Builder<>(TestCommand.Runner::new);

   private static int importTestStructure(CommandSourceStack arg0_m1be6bb67ac1a63bc, String arg1_m1be6bb67ac1a63bc) {
      Path local2_1_m1be6bb67ac1a63bc = Paths.get(StructureUtils.testStructuresDir, arg1_m1be6bb67ac1a63bc + ".snbt");
      ResourceLocation local3_2_m1be6bb67ac1a63bc = ResourceLocation.withDefaultNamespace(arg1_m1be6bb67ac1a63bc);
      Path local4_3_m1be6bb67ac1a63bc = arg0_m1be6bb67ac1a63bc.getLevel()
         .getStructureManager()
         .createAndValidatePathToGeneratedStructure(local3_2_m1be6bb67ac1a63bc, ".nbt");

      try {
         BufferedReader local5_4_m1be6bb67ac1a63bc = Files.newBufferedReader(local2_1_m1be6bb67ac1a63bc);
         String local6_5_m1be6bb67ac1a63bc = IOUtils.toString(local5_4_m1be6bb67ac1a63bc);
         Files.createDirectories(local4_3_m1be6bb67ac1a63bc.getParent());

         try (OutputStream local7_6_m1be6bb67ac1a63bc = Files.newOutputStream(local4_3_m1be6bb67ac1a63bc)) {
            NbtIo.writeCompressed(NbtUtils.snbtToStructure(local6_5_m1be6bb67ac1a63bc), local7_6_m1be6bb67ac1a63bc);
         }

         arg0_m1be6bb67ac1a63bc.getLevel().getStructureManager().remove(local3_2_m1be6bb67ac1a63bc);
         say(arg0_m1be6bb67ac1a63bc, "Imported to " + local4_3_m1be6bb67ac1a63bc.toAbsolutePath());
         return 0;
      } catch (CommandSyntaxException | IOException local5_16_m1be6bb67ac1a63bc) {
         LOGGER.error("Failed to load structure {}", arg1_m1be6bb67ac1a63bc, local5_16_m1be6bb67ac1a63bc);
         return 1;
      }
   }

   private static int createNewStructure(
      CommandSourceStack arg0_mca8e8618b348e29c,
      String arg1_mca8e8618b348e29c,
      int arg2_mca8e8618b348e29c,
      int arg3_mca8e8618b348e29c,
      int arg4_mca8e8618b348e29c
   ) {
      if (arg2_mca8e8618b348e29c <= 48 && arg3_mca8e8618b348e29c <= 48 && arg4_mca8e8618b348e29c <= 48) {
         ServerLevel local5_1_mca8e8618b348e29c = arg0_mca8e8618b348e29c.getLevel();
         BlockPos local6_2_mca8e8618b348e29c = createTestPositionAround(arg0_mca8e8618b348e29c).below();
         StructureUtils.createNewEmptyStructureBlock(
            arg1_mca8e8618b348e29c.toLowerCase(),
            local6_2_mca8e8618b348e29c,
            new Vec3i(arg2_mca8e8618b348e29c, arg3_mca8e8618b348e29c, arg4_mca8e8618b348e29c),
            Rotation.NONE,
            local5_1_mca8e8618b348e29c
         );
         BlockPos local7_3_mca8e8618b348e29c = local6_2_mca8e8618b348e29c.above();
         BlockPos local8_4_mca8e8618b348e29c = local7_3_mca8e8618b348e29c.offset(arg2_mca8e8618b348e29c - 1, 0, arg4_mca8e8618b348e29c - 1);
         BlockPos.betweenClosedStream(local7_3_mca8e8618b348e29c, local8_4_mca8e8618b348e29c)
            .forEach(arg1_m6decd422ddf44593 -> local5_1_mca8e8618b348e29c.setBlockAndUpdate(arg1_m6decd422ddf44593, Blocks.BEDROCK.defaultBlockState()));
         StructureUtils.addCommandBlockAndButtonToStartTest(local6_2_mca8e8618b348e29c, new BlockPos(1, 0, -1), Rotation.NONE, local5_1_mca8e8618b348e29c);
         return 0;
      } else {
         throw new IllegalArgumentException("The structure must be less than 48 blocks big in each axis");
      }
   }

   private static int exportTestStructure(CommandSourceStack arg0_mec4ea68b5be858d0, String arg1_mec4ea68b5be858d0) {
      Path local2_1_mec4ea68b5be858d0 = Paths.get(StructureUtils.testStructuresDir);
      ResourceLocation local3_2_mec4ea68b5be858d0 = ResourceLocation.parse(arg1_mec4ea68b5be858d0);
      Path local4_3_mec4ea68b5be858d0 = arg0_mec4ea68b5be858d0.getLevel()
         .getStructureManager()
         .createAndValidatePathToGeneratedStructure(local3_2_mec4ea68b5be858d0, ".nbt");
      Path local5_4_mec4ea68b5be858d0 = NbtToSnbt.convertStructure(
         CachedOutput.NO_CACHE, local4_3_mec4ea68b5be858d0, local3_2_mec4ea68b5be858d0.getPath(), local2_1_mec4ea68b5be858d0
      );
      if (local5_4_mec4ea68b5be858d0 == null) {
         say(arg0_mec4ea68b5be858d0, "Failed to export " + local4_3_mec4ea68b5be858d0);
         return 1;
      }

      try {
         FileUtil.createDirectoriesSafe(local5_4_mec4ea68b5be858d0.getParent());
      } catch (IOException local6_8_mec4ea68b5be858d0) {
         say(arg0_mec4ea68b5be858d0, "Could not create folder " + local5_4_mec4ea68b5be858d0.getParent());
         LOGGER.error("Could not create export folder", local6_8_mec4ea68b5be858d0);
         return 1;
      }

      say(arg0_mec4ea68b5be858d0, "Exported " + arg1_mec4ea68b5be858d0 + " to " + local5_4_mec4ea68b5be858d0.toAbsolutePath());
      return 0;
   }

   static BlockPos createTestPositionAround(CommandSourceStack arg0_mafff78cb74ba842c) {
      BlockPos local1_1_mafff78cb74ba842c = BlockPos.containing(arg0_mafff78cb74ba842c.getPosition());
      int local2_2_mafff78cb74ba842c = arg0_mafff78cb74ba842c.getLevel().getHeightmapPos(Heightmap.Types.WORLD_SURFACE, local1_1_mafff78cb74ba842c).getY();
      return new BlockPos(local1_1_mafff78cb74ba842c.getX(), local2_2_mafff78cb74ba842c + 1, local1_1_mafff78cb74ba842c.getZ() + 3);
   }

   static int trackAndStartRunner(CommandSourceStack arg0_m82b8b2d8ee2ee10e, ServerLevel arg1_m82b8b2d8ee2ee10e, GameTestRunner arg2_m82b8b2d8ee2ee10e) {
      arg2_m82b8b2d8ee2ee10e.addListener(new TestCommand.TestBatchSummaryDisplayer(arg0_m82b8b2d8ee2ee10e));
      MultipleTestTracker local3_1_m82b8b2d8ee2ee10e = new MultipleTestTracker(arg2_m82b8b2d8ee2ee10e.getTestInfos());
      local3_1_m82b8b2d8ee2ee10e.addListener(new TestCommand.TestSummaryDisplayer(arg1_m82b8b2d8ee2ee10e, local3_1_m82b8b2d8ee2ee10e));
      local3_1_m82b8b2d8ee2ee10e.addFailureListener(arg0_m12e62139ba7d13b7 -> GameTestRegistry.rememberFailedTest(arg0_m12e62139ba7d13b7.getTestFunction()));
      arg2_m82b8b2d8ee2ee10e.start();
      return 1;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m62f0d0eae2a104b6) {
      ArgumentBuilder<CommandSourceStack, ?> local1_1_m62f0d0eae2a104b6 = runWithRetryOptionsAndBuildInfo(
         Commands.argument("onlyRequiredTests", BoolArgumentType.bool()),
         arg0_md4df3739d9b31608 -> testFinder.failedTests(arg0_md4df3739d9b31608, BoolArgumentType.getBool(arg0_md4df3739d9b31608, "onlyRequiredTests"))
      );
      ArgumentBuilder<CommandSourceStack, ?> local2_2_m62f0d0eae2a104b6 = runWithRetryOptionsAndBuildInfo(
         Commands.argument("testClassName", TestClassNameArgument.testClassName()),
         arg0_m7cfd79d649889f67 -> testFinder.allTestsInClass(
            arg0_m7cfd79d649889f67, TestClassNameArgument.getTestClassName(arg0_m7cfd79d649889f67, "testClassName")
         )
      );
      arg0_m62f0d0eae2a104b6.register(
         Commands.literal("test")
            .then(
               Commands.literal("run")
                  .then(
                     runWithRetryOptionsAndBuildInfo(
                        Commands.argument("testName", TestFunctionArgument.testFunctionArgument()),
                        arg0_mb8925457ffd1529d -> testFinder.byArgument(arg0_mb8925457ffd1529d, "testName")
                     )
                  )
            )
            .then(
               Commands.literal("runmultiple")
                  .then(
                     Commands.argument("testName", TestFunctionArgument.testFunctionArgument())
                        .executes(arg0_m64f772e5a888e78f -> testFinder.byArgument(arg0_m64f772e5a888e78f, "testName").run())
                        .then(
                           Commands.argument("amount", IntegerArgumentType.integer())
                              .executes(
                                 arg0_mb1380753b7b395c9 -> testFinder.createMultipleCopies(IntegerArgumentType.getInteger(arg0_mb1380753b7b395c9, "amount"))
                                    .byArgument(arg0_mb1380753b7b395c9, "testName")
                                    .run()
                              )
                        )
                  )
            )
            .then(runWithRetryOptionsAndBuildInfo(Commands.literal("runall").then(local2_2_m62f0d0eae2a104b6), testFinder::allTests))
            .then(runWithRetryOptions(Commands.literal("runthese"), testFinder::allNearby))
            .then(runWithRetryOptions(Commands.literal("runclosest"), testFinder::nearest))
            .then(runWithRetryOptions(Commands.literal("runthat"), testFinder::lookedAt))
            .then(runWithRetryOptionsAndBuildInfo(Commands.literal("runfailed").then(local1_1_m62f0d0eae2a104b6), testFinder::failedTests))
            .then(
               Commands.literal("verify")
                  .then(
                     Commands.argument("testName", TestFunctionArgument.testFunctionArgument())
                        .executes(arg0_mf5d044d5b564e5a6 -> testFinder.byArgument(arg0_mf5d044d5b564e5a6, "testName").verify())
                  )
            )
            .then(
               Commands.literal("verifyclass")
                  .then(
                     Commands.argument("testClassName", TestClassNameArgument.testClassName())
                        .executes(
                           arg0_m645e3d7d8026d174 -> testFinder.allTestsInClass(
                                 arg0_m645e3d7d8026d174, TestClassNameArgument.getTestClassName(arg0_m645e3d7d8026d174, "testClassName")
                              )
                              .verify()
                        )
                  )
            )
            .then(
               Commands.literal("locate")
                  .then(
                     Commands.argument("testName", TestFunctionArgument.testFunctionArgument())
                        .executes(
                           arg0_mf866770015fa275c -> testFinder.locateByName(
                                 arg0_mf866770015fa275c,
                                 "minecraft:" + TestFunctionArgument.getTestFunction(arg0_mf866770015fa275c, "testName").structureName()
                              )
                              .locate()
                        )
                  )
            )
            .then(Commands.literal("resetclosest").executes(arg0_mb3f8a958ace50a47 -> testFinder.nearest(arg0_mb3f8a958ace50a47).reset()))
            .then(Commands.literal("resetthese").executes(arg0_m92057360709b22b7 -> testFinder.allNearby(arg0_m92057360709b22b7).reset()))
            .then(Commands.literal("resetthat").executes(arg0_m93acbb1a44c9d152 -> testFinder.lookedAt(arg0_m93acbb1a44c9d152).reset()))
            .then(
               Commands.literal("export")
                  .then(
                     Commands.argument("testName", StringArgumentType.word())
                        .executes(
                           arg0_mf0eeb043abb3c995 -> exportTestStructure(
                              arg0_mf0eeb043abb3c995.getSource(), "minecraft:" + StringArgumentType.getString(arg0_mf0eeb043abb3c995, "testName")
                           )
                        )
                  )
            )
            .then(Commands.literal("exportclosest").executes(arg0_mf157a55fe0122200 -> testFinder.nearest(arg0_mf157a55fe0122200).export()))
            .then(Commands.literal("exportthese").executes(arg0_m4edac1c985eaaafe -> testFinder.allNearby(arg0_m4edac1c985eaaafe).export()))
            .then(Commands.literal("exportthat").executes(arg0_mb1419b867e3daee6 -> testFinder.lookedAt(arg0_mb1419b867e3daee6).export()))
            .then(Commands.literal("clearthat").executes(arg0_m7537316a32f3e925 -> testFinder.lookedAt(arg0_m7537316a32f3e925).clear()))
            .then(Commands.literal("clearthese").executes(arg0_m4cdde54b757f1bcb -> testFinder.allNearby(arg0_m4cdde54b757f1bcb).clear()))
            .then(
               Commands.literal("clearall")
                  .executes(arg0_mbe36201a2d5f8761 -> testFinder.radius(arg0_mbe36201a2d5f8761, 200).clear())
                  .then(
                     Commands.argument("radius", IntegerArgumentType.integer())
                        .executes(
                           arg0_m221d7cc6f4d7658d -> testFinder.radius(
                                 arg0_m221d7cc6f4d7658d, Mth.clamp(IntegerArgumentType.getInteger(arg0_m221d7cc6f4d7658d, "radius"), 0, 1024)
                              )
                              .clear()
                        )
                  )
            )
            .then(
               Commands.literal("import")
                  .then(
                     Commands.argument("testName", StringArgumentType.word())
                        .executes(
                           arg0_md904681d6f588e0b -> importTestStructure(
                              arg0_md904681d6f588e0b.getSource(), StringArgumentType.getString(arg0_md904681d6f588e0b, "testName")
                           )
                        )
                  )
            )
            .then(Commands.literal("stop").executes(arg0_m9a3dedecb419bdb3 -> stopTests()))
            .then(
               Commands.literal("pos")
                  .executes(arg0_m9801f4f6833cffdb -> showPos(arg0_m9801f4f6833cffdb.getSource(), "pos"))
                  .then(
                     Commands.argument("var", StringArgumentType.word())
                        .executes(
                           arg0_mf75b2d74e2025270 -> showPos(arg0_mf75b2d74e2025270.getSource(), StringArgumentType.getString(arg0_mf75b2d74e2025270, "var"))
                        )
                  )
            )
            .then(
               Commands.literal("create")
                  .then(
                     Commands.argument("testName", StringArgumentType.word())
                        .suggests(TestFunctionArgument::suggestTestFunction)
                        .executes(
                           arg0_m1e3f03a0706d9d54 -> createNewStructure(
                              arg0_m1e3f03a0706d9d54.getSource(), StringArgumentType.getString(arg0_m1e3f03a0706d9d54, "testName"), 5, 5, 5
                           )
                        )
                        .then(
                           Commands.argument("width", IntegerArgumentType.integer())
                              .executes(
                                 arg0_mafc2969828758d3b -> createNewStructure(
                                    arg0_mafc2969828758d3b.getSource(),
                                    StringArgumentType.getString(arg0_mafc2969828758d3b, "testName"),
                                    IntegerArgumentType.getInteger(arg0_mafc2969828758d3b, "width"),
                                    IntegerArgumentType.getInteger(arg0_mafc2969828758d3b, "width"),
                                    IntegerArgumentType.getInteger(arg0_mafc2969828758d3b, "width")
                                 )
                              )
                              .then(
                                 Commands.argument("height", IntegerArgumentType.integer())
                                    .then(
                                       Commands.argument("depth", IntegerArgumentType.integer())
                                          .executes(
                                             arg0_m8051355c3ef7bba9 -> createNewStructure(
                                                arg0_m8051355c3ef7bba9.getSource(),
                                                StringArgumentType.getString(arg0_m8051355c3ef7bba9, "testName"),
                                                IntegerArgumentType.getInteger(arg0_m8051355c3ef7bba9, "width"),
                                                IntegerArgumentType.getInteger(arg0_m8051355c3ef7bba9, "height"),
                                                IntegerArgumentType.getInteger(arg0_m8051355c3ef7bba9, "depth")
                                             )
                                          )
                                    )
                              )
                        )
                  )
            )
      );
   }

   private static ArgumentBuilder<CommandSourceStack, ?> runWithRetryOptions(
      ArgumentBuilder<CommandSourceStack, ?> arg0_mab7f0726f470a6ff,
      Function<CommandContext<CommandSourceStack>, TestCommand.Runner> arg1_mab7f0726f470a6ff,
      Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> arg2_mab7f0726f470a6ff
   ) {
      return arg0_mab7f0726f470a6ff.executes(arg1_m4f6bd2554b8169f9 -> arg1_mab7f0726f470a6ff.apply(arg1_m4f6bd2554b8169f9).run())
         .then(
            Commands.argument("numberOfTimes", IntegerArgumentType.integer(0))
               .executes(
                  arg1_mfff9529e4fc98e44 -> arg1_mab7f0726f470a6ff.apply(arg1_mfff9529e4fc98e44)
                     .run(new RetryOptions(IntegerArgumentType.getInteger(arg1_mfff9529e4fc98e44, "numberOfTimes"), false))
               )
               .then(
                  arg2_mab7f0726f470a6ff.apply(
                     Commands.argument("untilFailed", BoolArgumentType.bool())
                        .executes(
                           arg1_m20de1a8ada8a862b -> arg1_mab7f0726f470a6ff.apply(arg1_m20de1a8ada8a862b)
                              .run(
                                 new RetryOptions(
                                    IntegerArgumentType.getInteger(arg1_m20de1a8ada8a862b, "numberOfTimes"),
                                    BoolArgumentType.getBool(arg1_m20de1a8ada8a862b, "untilFailed")
                                 )
                              )
                        )
                  )
               )
         );
   }

   static void say(CommandSourceStack arg0_me11bce1dbab3b469, String arg1_me11bce1dbab3b469) {
      arg0_me11bce1dbab3b469.sendSuccess(() -> Component.literal(arg1_me11bce1dbab3b469), false);
   }

   private static int resetGameTestInfo(GameTestInfo arg0_m0824cf52789550d7) {
      arg0_m0824cf52789550d7.getLevel()
         .getEntities(null, arg0_m0824cf52789550d7.getStructureBounds())
         .stream()
         .forEach(arg0_m7792a8bd2222236d -> arg0_m7792a8bd2222236d.remove(Entity.RemovalReason.DISCARDED));
      arg0_m0824cf52789550d7.getStructureBlockEntity().placeStructure(arg0_m0824cf52789550d7.getLevel());
      StructureUtils.removeBarriers(arg0_m0824cf52789550d7.getStructureBounds(), arg0_m0824cf52789550d7.getLevel());
      say(arg0_m0824cf52789550d7.getLevel(), "Reset succeded for: " + arg0_m0824cf52789550d7.getTestName(), ChatFormatting.GREEN);
      return 1;
   }

   private static Optional<GameTestInfo> createGameTestInfo(
      BlockPos arg0_m3458d5b5b63c2a11, ServerLevel arg1_m3458d5b5b63c2a11, RetryOptions arg2_m3458d5b5b63c2a11
   ) {
      StructureBlockEntity local3_1_m3458d5b5b63c2a11 = (StructureBlockEntity)arg1_m3458d5b5b63c2a11.getBlockEntity(arg0_m3458d5b5b63c2a11);
      if (local3_1_m3458d5b5b63c2a11 == null) {
         say(arg1_m3458d5b5b63c2a11, "Structure block entity could not be found", ChatFormatting.RED);
         return Optional.empty();
      } else {
         String local4_3_m3458d5b5b63c2a11 = local3_1_m3458d5b5b63c2a11.getMetaData();
         Optional<TestFunction> local5_4_m3458d5b5b63c2a11 = GameTestRegistry.findTestFunction(local4_3_m3458d5b5b63c2a11);
         if (local5_4_m3458d5b5b63c2a11.isEmpty()) {
            say(arg1_m3458d5b5b63c2a11, "Test function for test " + local4_3_m3458d5b5b63c2a11 + " could not be found", ChatFormatting.RED);
            return Optional.empty();
         } else {
            TestFunction local6_6_m3458d5b5b63c2a11 = local5_4_m3458d5b5b63c2a11.get();
            GameTestInfo local7_7_m3458d5b5b63c2a11 = new GameTestInfo(
               local6_6_m3458d5b5b63c2a11, local3_1_m3458d5b5b63c2a11.getRotation(), arg1_m3458d5b5b63c2a11, arg2_m3458d5b5b63c2a11
            );
            local7_7_m3458d5b5b63c2a11.setStructureBlockPos(arg0_m3458d5b5b63c2a11);
            return !verifyStructureExists(arg1_m3458d5b5b63c2a11, local7_7_m3458d5b5b63c2a11.getStructureName())
               ? Optional.empty()
               : Optional.of(local7_7_m3458d5b5b63c2a11);
         }
      }
   }

   static int stopTests() {
      GameTestTicker.SINGLETON.clear();
      return 1;
   }

   static Stream<GameTestInfo> toGameTestInfo(
      CommandSourceStack arg0_m4484ad55ae14a2d6, RetryOptions arg1_m4484ad55ae14a2d6, TestFunctionFinder arg2_m4484ad55ae14a2d6, int arg3_m4484ad55ae14a2d6
   ) {
      return arg2_m4484ad55ae14a2d6.findTestFunctions()
         .filter(arg1_mc610319ca12b14a0 -> verifyStructureExists(arg0_m4484ad55ae14a2d6.getLevel(), arg1_mc610319ca12b14a0.structureName()))
         .map(
            arg3_ma054821be7644c7b -> new GameTestInfo(
               arg3_ma054821be7644c7b,
               StructureUtils.getRotationForRotationSteps(arg3_m4484ad55ae14a2d6),
               arg0_m4484ad55ae14a2d6.getLevel(),
               arg1_m4484ad55ae14a2d6
            )
         );
   }

   static Stream<GameTestInfo> toGameTestInfos(
      CommandSourceStack arg0_m3d95b831ea83e001, RetryOptions arg1_m3d95b831ea83e001, StructureBlockPosFinder arg2_m3d95b831ea83e001
   ) {
      return arg2_m3d95b831ea83e001.findStructureBlockPos()
         .map(arg2_m7ed8fffb849932d1 -> createGameTestInfo(arg2_m7ed8fffb849932d1, arg0_m3d95b831ea83e001.getLevel(), arg1_m3d95b831ea83e001))
         .flatMap(Optional::stream);
   }

   private static int showPos(CommandSourceStack arg0_m67137e89ce399da1, String arg1_m67137e89ce399da1) throws CommandSyntaxException {
      BlockHitResult local2_1_m67137e89ce399da1 = (BlockHitResult)arg0_m67137e89ce399da1.getPlayerOrException().pick(10.0, 1.0F, false);
      BlockPos local3_2_m67137e89ce399da1 = local2_1_m67137e89ce399da1.getBlockPos();
      ServerLevel local4_3_m67137e89ce399da1 = arg0_m67137e89ce399da1.getLevel();
      Optional<BlockPos> local5_4_m67137e89ce399da1 = StructureUtils.findStructureBlockContainingPos(local3_2_m67137e89ce399da1, 15, local4_3_m67137e89ce399da1);
      if (local5_4_m67137e89ce399da1.isEmpty()) {
         local5_4_m67137e89ce399da1 = StructureUtils.findStructureBlockContainingPos(local3_2_m67137e89ce399da1, 200, local4_3_m67137e89ce399da1);
      }

      if (local5_4_m67137e89ce399da1.isEmpty()) {
         arg0_m67137e89ce399da1.sendFailure(Component.literal("Can't find a structure block that contains the targeted pos " + local3_2_m67137e89ce399da1));
         return 0;
      } else {
         StructureBlockEntity local6_7_m67137e89ce399da1 = (StructureBlockEntity)local4_3_m67137e89ce399da1.getBlockEntity(local5_4_m67137e89ce399da1.get());
         if (local6_7_m67137e89ce399da1 == null) {
            say(local4_3_m67137e89ce399da1, "Structure block entity could not be found", ChatFormatting.RED);
            return 0;
         } else {
            BlockPos local7_9_m67137e89ce399da1 = local3_2_m67137e89ce399da1.subtract(local5_4_m67137e89ce399da1.get());
            String local8_10_m67137e89ce399da1 = local7_9_m67137e89ce399da1.getX()
               + ", "
               + local7_9_m67137e89ce399da1.getY()
               + ", "
               + local7_9_m67137e89ce399da1.getZ();
            String local9_11_m67137e89ce399da1 = local6_7_m67137e89ce399da1.getMetaData();
            Component local10_12_m67137e89ce399da1 = Component.literal(local8_10_m67137e89ce399da1)
               .setStyle(
                  Style.EMPTY
                     .withBold(true)
                     .withColor(ChatFormatting.GREEN)
                     .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Click to copy to clipboard")))
                     .withClickEvent(
                        new ClickEvent(
                           ClickEvent.Action.COPY_TO_CLIPBOARD,
                           "final BlockPos " + arg1_m67137e89ce399da1 + " = new BlockPos(" + local8_10_m67137e89ce399da1 + ");"
                        )
                     )
               );
            arg0_m67137e89ce399da1.sendSuccess(
               () -> Component.literal("Position relative to " + local9_11_m67137e89ce399da1 + ": ").append(local10_12_m67137e89ce399da1), false
            );
            DebugPackets.sendGameTestAddMarker(
               local4_3_m67137e89ce399da1, new BlockPos(local3_2_m67137e89ce399da1), local8_10_m67137e89ce399da1, -2147418368, 10000
            );
            return 1;
         }
      }
   }

   private static boolean verifyStructureExists(ServerLevel arg0_m183aa01b89f7e7e7, String arg1_m183aa01b89f7e7e7) {
      if (arg0_m183aa01b89f7e7e7.getStructureManager().get(ResourceLocation.parse(arg1_m183aa01b89f7e7e7)).isEmpty()) {
         say(arg0_m183aa01b89f7e7e7, "Test structure " + arg1_m183aa01b89f7e7e7 + " could not be found", ChatFormatting.RED);
         return false;
      } else {
         return true;
      }
   }

   static void say(ServerLevel arg0_m43bae77ed88fcebc, String arg1_m43bae77ed88fcebc, ChatFormatting arg2_m43bae77ed88fcebc) {
      arg0_m43bae77ed88fcebc.getPlayers(arg0_m8babe0a042628d78 -> true)
         .forEach(
            arg2_ma9c2b3a6d7da6e77 -> arg2_ma9c2b3a6d7da6e77.sendSystemMessage(Component.literal(arg1_m43bae77ed88fcebc).withStyle(arg2_m43bae77ed88fcebc))
         );
   }

   private static ArgumentBuilder<CommandSourceStack, ?> runWithRetryOptions(
      ArgumentBuilder<CommandSourceStack, ?> arg0_m28f032df410cf4a1, Function<CommandContext<CommandSourceStack>, TestCommand.Runner> arg1_m28f032df410cf4a1
   ) {
      return runWithRetryOptions(arg0_m28f032df410cf4a1, arg1_m28f032df410cf4a1, arg0_mb898f3e303771906 -> arg0_mb898f3e303771906);
   }

   static int saveAndExportTestStructure(CommandSourceStack arg0_m1dafa34f687481eb, StructureBlockEntity arg1_m1dafa34f687481eb) {
      String local2_1_m1dafa34f687481eb = arg1_m1dafa34f687481eb.getStructureName();
      if (!arg1_m1dafa34f687481eb.saveStructure(true)) {
         say(arg0_m1dafa34f687481eb, "Failed to save structure " + local2_1_m1dafa34f687481eb);
      }

      return exportTestStructure(arg0_m1dafa34f687481eb, local2_1_m1dafa34f687481eb);
   }

   private static ArgumentBuilder<CommandSourceStack, ?> runWithRetryOptionsAndBuildInfo(
      ArgumentBuilder<CommandSourceStack, ?> arg0_mb45fc314934ad685, Function<CommandContext<CommandSourceStack>, TestCommand.Runner> arg1_mb45fc314934ad685
   ) {
      return runWithRetryOptions(
         arg0_mb45fc314934ad685,
         arg1_mb45fc314934ad685,
         arg1_m18908708492ed4c2 -> arg1_m18908708492ed4c2.then(
            Commands.argument("rotationSteps", IntegerArgumentType.integer())
               .executes(
                  arg1_mcd38ef2c887a9449 -> arg1_mb45fc314934ad685.apply(arg1_mcd38ef2c887a9449)
                     .run(
                        new RetryOptions(
                           IntegerArgumentType.getInteger(arg1_mcd38ef2c887a9449, "numberOfTimes"),
                           BoolArgumentType.getBool(arg1_mcd38ef2c887a9449, "untilFailed")
                        ),
                        IntegerArgumentType.getInteger(arg1_mcd38ef2c887a9449, "rotationSteps")
                     )
               )
               .then(
                  Commands.argument("testsPerRow", IntegerArgumentType.integer())
                     .executes(
                        arg1_m6ea76cb6cdbb6234 -> arg1_mb45fc314934ad685.apply(arg1_m6ea76cb6cdbb6234)
                           .run(
                              new RetryOptions(
                                 IntegerArgumentType.getInteger(arg1_m6ea76cb6cdbb6234, "numberOfTimes"),
                                 BoolArgumentType.getBool(arg1_m6ea76cb6cdbb6234, "untilFailed")
                              ),
                              IntegerArgumentType.getInteger(arg1_m6ea76cb6cdbb6234, "rotationSteps"),
                              IntegerArgumentType.getInteger(arg1_m6ea76cb6cdbb6234, "testsPerRow")
                           )
                     )
               )
         )
      );
   }

   public static class Runner {
      private final TestFinder<TestCommand.Runner> finder;

      public int export() {
         MutableBoolean local1_1_mcce1a4b627bcf6ca = new MutableBoolean(true);
         CommandSourceStack local2_2_mcce1a4b627bcf6ca = this.finder.source();
         ServerLevel local3_3_mcce1a4b627bcf6ca = local2_2_mcce1a4b627bcf6ca.getLevel();
         this.logAndRun(
            this.finder.findStructureBlockPos(),
            arg3_m70d9e86e48c86ccf -> {
               StructureBlockEntity local4_1_m70d9e86e48c86ccf = (StructureBlockEntity)local3_3_mcce1a4b627bcf6ca.getBlockEntity(arg3_m70d9e86e48c86ccf);
               if (local4_1_m70d9e86e48c86ccf == null) {
                  TestCommand.say(local3_3_mcce1a4b627bcf6ca, "Structure block entity could not be found", ChatFormatting.RED);
                  local1_1_mcce1a4b627bcf6ca.setFalse();
                  return 0;
               }

               if (TestCommand.saveAndExportTestStructure(local2_2_mcce1a4b627bcf6ca, local4_1_m70d9e86e48c86ccf) != 0) {
                  local1_1_mcce1a4b627bcf6ca.setFalse();
               }

               return 1;
            },
            () -> TestCommand.say(local3_3_mcce1a4b627bcf6ca, "Could not find any structures to export", ChatFormatting.RED),
            arg1_mfcd400592cd39480 -> TestCommand.say(local2_2_mcce1a4b627bcf6ca, "Exported " + arg1_mfcd400592cd39480 + " structures")
         );
         return local1_1_mcce1a4b627bcf6ca.getValue() ? 0 : 1;
      }

      private <T> void logAndRun(
         Stream<T> arg0_m31d3a4bdc1257cab, ToIntFunction<T> arg1_m31d3a4bdc1257cab, Runnable arg2_m31d3a4bdc1257cab, Consumer<Integer> arg3_m31d3a4bdc1257cab
      ) {
         int local5_1_m31d3a4bdc1257cab = arg0_m31d3a4bdc1257cab.mapToInt(arg1_m31d3a4bdc1257cab).sum();
         if (local5_1_m31d3a4bdc1257cab == 0) {
            arg2_m31d3a4bdc1257cab.run();
         } else {
            arg3_m31d3a4bdc1257cab.accept(local5_1_m31d3a4bdc1257cab);
         }
      }

      public int run(int arg0_mb729c24b1b67c9e5) {
         return this.run(RetryOptions.noRetries(), arg0_mb729c24b1b67c9e5, 8);
      }

      public int run(RetryOptions arg0_m36fb8257b2ef5a93, int arg1_m36fb8257b2ef5a93) {
         return this.run(arg0_m36fb8257b2ef5a93, arg1_m36fb8257b2ef5a93, 8);
      }

      public int clear() {
         TestCommand.stopTests();
         CommandSourceStack local1_1_m887e445e30796058 = this.finder.source();
         ServerLevel local2_2_m887e445e30796058 = local1_1_m887e445e30796058.getLevel();
         GameTestRunner.clearMarkers(local2_2_m887e445e30796058);
         this.logAndRun(
            this.finder.findStructureBlockPos(),
            arg1_m043149cce11351c5 -> {
               StructureBlockEntity local2_1_m043149cce11351c5 = (StructureBlockEntity)local2_2_m887e445e30796058.getBlockEntity(arg1_m043149cce11351c5);
               if (local2_1_m043149cce11351c5 == null) {
                  return 0;
               }

               BoundingBox local3_3_m043149cce11351c5 = StructureUtils.getStructureBoundingBox(local2_1_m043149cce11351c5);
               StructureUtils.clearSpaceForStructure(local3_3_m043149cce11351c5, local2_2_m887e445e30796058);
               return 1;
            },
            () -> TestCommand.say(local2_2_m887e445e30796058, "Could not find any structures to clear", ChatFormatting.RED),
            arg1_mb256c0fc5eb21973 -> TestCommand.say(local1_1_m887e445e30796058, "Cleared " + arg1_mb256c0fc5eb21973 + " structures")
         );
         return 1;
      }

      public int locate() {
         TestCommand.say(this.finder.source(), "Started locating test structures, this might take a while..");
         MutableInt local1_1_ma9ae4a4f0aad72d0 = new MutableInt(0);
         BlockPos local2_2_ma9ae4a4f0aad72d0 = BlockPos.containing(this.finder.source().getPosition());
         this.finder
            .findStructureBlockPos()
            .forEach(
               arg2_m31b5e545c41d4703 -> {
                  StructureBlockEntity local4_1_m31b5e545c41d4703 = (StructureBlockEntity)this.finder
                     .source()
                     .getLevel()
                     .getBlockEntity(arg2_m31b5e545c41d4703);
                  if (local4_1_m31b5e545c41d4703 != null) {
                     Direction local5_2_m31b5e545c41d4703 = local4_1_m31b5e545c41d4703.getRotation().rotate(Direction.NORTH);
                     BlockPos local6_3_m31b5e545c41d4703 = local4_1_m31b5e545c41d4703.getBlockPos().relative(local5_2_m31b5e545c41d4703, 2);
                     int local7_4_m31b5e545c41d4703 = (int)local5_2_m31b5e545c41d4703.getOpposite().toYRot();
                     String local8_5_m31b5e545c41d4703 = String.format(
                        "/tp @s %d %d %d %d 0",
                        local6_3_m31b5e545c41d4703.getX(),
                        local6_3_m31b5e545c41d4703.getY(),
                        local6_3_m31b5e545c41d4703.getZ(),
                        local7_4_m31b5e545c41d4703
                     );
                     int local9_6_m31b5e545c41d4703 = local2_2_ma9ae4a4f0aad72d0.getX() - arg2_m31b5e545c41d4703.getX();
                     int local10_7_m31b5e545c41d4703 = local2_2_ma9ae4a4f0aad72d0.getZ() - arg2_m31b5e545c41d4703.getZ();
                     int local11_8_m31b5e545c41d4703 = Mth.floor(
                        Mth.sqrt(local9_6_m31b5e545c41d4703 * local9_6_m31b5e545c41d4703 + local10_7_m31b5e545c41d4703 * local10_7_m31b5e545c41d4703)
                     );
                     Component local12_9_m31b5e545c41d4703 = ComponentUtils.wrapInSquareBrackets(
                           Component.translatable(
                              "chat.coordinates", arg2_m31b5e545c41d4703.getX(), arg2_m31b5e545c41d4703.getY(), arg2_m31b5e545c41d4703.getZ()
                           )
                        )
                        .withStyle(
                           arg1_m73c5e26aedbe9ff2 -> arg1_m73c5e26aedbe9ff2.withColor(ChatFormatting.GREEN)
                              .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, local8_5_m31b5e545c41d4703))
                              .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("chat.coordinates.tooltip")))
                        );
                     Component local13_10_m31b5e545c41d4703 = Component.literal("Found structure at: ")
                        .append(local12_9_m31b5e545c41d4703)
                        .append(" (distance: " + local11_8_m31b5e545c41d4703 + ")");
                     this.finder.source().sendSuccess(() -> local13_10_m31b5e545c41d4703, false);
                     local1_1_ma9ae4a4f0aad72d0.increment();
                  }
               }
            );
         int local3_3_ma9ae4a4f0aad72d0 = local1_1_ma9ae4a4f0aad72d0.intValue();
         if (local3_3_ma9ae4a4f0aad72d0 == 0) {
            TestCommand.say(this.finder.source().getLevel(), "No such test structure found", ChatFormatting.RED);
            return 0;
         } else {
            TestCommand.say(this.finder.source().getLevel(), "Finished locating, found " + local3_3_ma9ae4a4f0aad72d0 + " structure(s)", ChatFormatting.GREEN);
            return 1;
         }
      }

      int verify() {
         TestCommand.stopTests();
         CommandSourceStack local1_1_mda4268ad51d443c2 = this.finder.source();
         ServerLevel local2_2_mda4268ad51d443c2 = local1_1_mda4268ad51d443c2.getLevel();
         BlockPos local3_3_mda4268ad51d443c2 = TestCommand.createTestPositionAround(local1_1_mda4268ad51d443c2);
         Collection<GameTestInfo> local4_4_mda4268ad51d443c2 = Stream.concat(
               TestCommand.toGameTestInfos(local1_1_mda4268ad51d443c2, RetryOptions.noRetries(), this.finder),
               TestCommand.toGameTestInfo(local1_1_mda4268ad51d443c2, RetryOptions.noRetries(), this.finder, 0)
            )
            .toList();
         GameTestRunner.clearMarkers(local2_2_mda4268ad51d443c2);
         GameTestRegistry.forgetFailedTests();
         Collection<GameTestBatch> local5_5_mda4268ad51d443c2 = new ArrayList<>();

         for (GameTestInfo local7_7_mda4268ad51d443c2 : local4_4_mda4268ad51d443c2) {
            for (Rotation local11_9_mda4268ad51d443c2 : Rotation.values()) {
               Collection<GameTestInfo> local12_10_mda4268ad51d443c2 = new ArrayList<>();

               for (int local13_11_mda4268ad51d443c2 = 0; local13_11_mda4268ad51d443c2 < 100; local13_11_mda4268ad51d443c2++) {
                  GameTestInfo local14_12_mda4268ad51d443c2 = new GameTestInfo(
                     local7_7_mda4268ad51d443c2.getTestFunction(), local11_9_mda4268ad51d443c2, local2_2_mda4268ad51d443c2, new RetryOptions(1, true)
                  );
                  local12_10_mda4268ad51d443c2.add(local14_12_mda4268ad51d443c2);
               }

               GameTestBatch local13_15_mda4268ad51d443c2 = GameTestBatchFactory.toGameTestBatch(
                  local12_10_mda4268ad51d443c2, local7_7_mda4268ad51d443c2.getTestFunction().batchName(), local11_9_mda4268ad51d443c2.ordinal()
               );
               local5_5_mda4268ad51d443c2.add(local13_15_mda4268ad51d443c2);
            }
         }

         StructureGridSpawner local6_19_mda4268ad51d443c2 = new StructureGridSpawner(local3_3_mda4268ad51d443c2, 10, true);
         GameTestRunner local7_20_mda4268ad51d443c2 = GameTestRunner.Builder.fromBatches(local5_5_mda4268ad51d443c2, local2_2_mda4268ad51d443c2)
            .batcher(GameTestBatchFactory.fromGameTestInfo(100))
            .newStructureSpawner(local6_19_mda4268ad51d443c2)
            .existingStructureSpawner(local6_19_mda4268ad51d443c2)
            .haltOnError(true)
            .build();
         return TestCommand.trackAndStartRunner(local1_1_mda4268ad51d443c2, local2_2_mda4268ad51d443c2, local7_20_mda4268ad51d443c2);
      }

      public int reset() {
         TestCommand.stopTests();
         return TestCommand.toGameTestInfos(this.finder.source(), RetryOptions.noRetries(), this.finder).map(TestCommand::resetGameTestInfo).toList().isEmpty()
            ? 0
            : 1;
      }

      public int run(RetryOptions arg0_mcaa6737c0c52d8b3) {
         return this.run(arg0_mcaa6737c0c52d8b3, 0, 8);
      }

      public int run(int arg0_m47a87b478ae9c948, int arg1_m47a87b478ae9c948) {
         return this.run(RetryOptions.noRetries(), arg0_m47a87b478ae9c948, arg1_m47a87b478ae9c948);
      }

      public Runner(TestFinder<TestCommand.Runner> arg0_m1b2015be2610a2ac) {
         this.finder = arg0_m1b2015be2610a2ac;
      }

      public int run(RetryOptions arg0_m6c48cbde997c674f, int arg1_m6c48cbde997c674f, int arg2_m6c48cbde997c674f) {
         TestCommand.stopTests();
         CommandSourceStack local4_1_m6c48cbde997c674f = this.finder.source();
         ServerLevel local5_2_m6c48cbde997c674f = local4_1_m6c48cbde997c674f.getLevel();
         BlockPos local6_3_m6c48cbde997c674f = TestCommand.createTestPositionAround(local4_1_m6c48cbde997c674f);
         Collection<GameTestInfo> local7_4_m6c48cbde997c674f = Stream.concat(
               TestCommand.toGameTestInfos(local4_1_m6c48cbde997c674f, arg0_m6c48cbde997c674f, this.finder),
               TestCommand.toGameTestInfo(local4_1_m6c48cbde997c674f, arg0_m6c48cbde997c674f, this.finder, arg1_m6c48cbde997c674f)
            )
            .toList();
         if (local7_4_m6c48cbde997c674f.isEmpty()) {
            TestCommand.say(local4_1_m6c48cbde997c674f, "No tests found");
            return 0;
         } else {
            GameTestRunner.clearMarkers(local5_2_m6c48cbde997c674f);
            GameTestRegistry.forgetFailedTests();
            TestCommand.say(local4_1_m6c48cbde997c674f, "Running " + local7_4_m6c48cbde997c674f.size() + " tests...");
            GameTestRunner local8_6_m6c48cbde997c674f = GameTestRunner.Builder.fromInfo(local7_4_m6c48cbde997c674f, local5_2_m6c48cbde997c674f)
               .newStructureSpawner(new StructureGridSpawner(local6_3_m6c48cbde997c674f, arg2_m6c48cbde997c674f, false))
               .build();
            return TestCommand.trackAndStartRunner(local4_1_m6c48cbde997c674f, local5_2_m6c48cbde997c674f, local8_6_m6c48cbde997c674f);
         }
      }

      public int run() {
         return this.run(RetryOptions.noRetries());
      }
   }

   record TestBatchSummaryDisplayer(CommandSourceStack source) implements GameTestBatchListener {
      @Override
      public void testBatchFinished(GameTestBatch var1) {
      }

      @Override
      public void testBatchStarting(GameTestBatch var1) {
         TestCommand.say(this.source, "Starting batch: " + var1.name());
      }
   }

   public record TestSummaryDisplayer(ServerLevel level, MultipleTestTracker tracker) implements GameTestListener {
      @Override
      public void testStructureLoaded(GameTestInfo var1) {
      }

      @Override
      public void testAddedForRerun(GameTestInfo var1, GameTestInfo var2, GameTestRunner var3) {
         this.tracker.addTestToTrack(var2);
      }

      private static void showTestSummaryIfAllDone(ServerLevel var0, MultipleTestTracker var1) {
         if (var1.isDone()) {
            TestCommand.say(var0, "GameTest done! " + var1.getTotalCount() + " tests were run", ChatFormatting.WHITE);
            if (var1.hasFailedRequired()) {
               TestCommand.say(var0, var1.getFailedRequiredCount() + " required tests failed :(", ChatFormatting.RED);
            } else {
               TestCommand.say(var0, "All required tests passed :)", ChatFormatting.GREEN);
            }

            if (var1.hasFailedOptional()) {
               TestCommand.say(var0, var1.getFailedOptionalCount() + " optional tests failed", ChatFormatting.GRAY);
            }
         }
      }

      @Override
      public void testFailed(GameTestInfo var1, GameTestRunner var2) {
         showTestSummaryIfAllDone(this.level, this.tracker);
      }

      @Override
      public void testPassed(GameTestInfo var1, GameTestRunner var2) {
         showTestSummaryIfAllDone(this.level, this.tracker);
      }
   }
}
