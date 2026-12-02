package net.minecraft.gametest.framework;

import com.google.common.base.MoreObjects;
import java.util.Arrays;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.apache.commons.lang3.exception.ExceptionUtils;

class ReportGameListener implements GameTestListener {
   private int attempts = 0;
   private int successes = 0;

   protected static void spawnBeacon(GameTestInfo arg0_m9d7f911fb08af235, Block arg1_m9d7f911fb08af235) {
      ServerLevel local2_1_m9d7f911fb08af235 = arg0_m9d7f911fb08af235.getLevel();
      BlockPos local3_2_m9d7f911fb08af235 = getBeaconPos(arg0_m9d7f911fb08af235);
      local2_1_m9d7f911fb08af235.setBlockAndUpdate(local3_2_m9d7f911fb08af235, Blocks.BEACON.defaultBlockState().rotate(arg0_m9d7f911fb08af235.getRotation()));
      updateBeaconGlass(arg0_m9d7f911fb08af235, arg1_m9d7f911fb08af235);

      for (int local4_3_m9d7f911fb08af235 = -1; local4_3_m9d7f911fb08af235 <= 1; local4_3_m9d7f911fb08af235++) {
         for (int local5_4_m9d7f911fb08af235 = -1; local5_4_m9d7f911fb08af235 <= 1; local5_4_m9d7f911fb08af235++) {
            BlockPos local6_5_m9d7f911fb08af235 = local3_2_m9d7f911fb08af235.offset(local4_3_m9d7f911fb08af235, -1, local5_4_m9d7f911fb08af235);
            local2_1_m9d7f911fb08af235.setBlockAndUpdate(local6_5_m9d7f911fb08af235, Blocks.IRON_BLOCK.defaultBlockState());
         }
      }
   }

   public static void reportPassed(GameTestInfo arg0_m4550c8e7a05c5529, String arg1_m4550c8e7a05c5529) {
      updateBeaconGlass(arg0_m4550c8e7a05c5529, Blocks.LIME_STAINED_GLASS);
      visualizePassedTest(arg0_m4550c8e7a05c5529, arg1_m4550c8e7a05c5529);
   }

   @Override
   public void testPassed(GameTestInfo arg0_m5bacbf6ed7fe8868, GameTestRunner arg1_m5bacbf6ed7fe8868) {
      this.successes++;
      if (arg0_m5bacbf6ed7fe8868.retryOptions().hasRetries()) {
         this.handleRetry(arg0_m5bacbf6ed7fe8868, arg1_m5bacbf6ed7fe8868, true);
      } else if (!arg0_m5bacbf6ed7fe8868.isFlaky()) {
         reportPassed(arg0_m5bacbf6ed7fe8868, arg0_m5bacbf6ed7fe8868.getTestName() + " passed! (" + arg0_m5bacbf6ed7fe8868.getRunTime() + "ms)");
      } else if (this.successes >= arg0_m5bacbf6ed7fe8868.requiredSuccesses()) {
         reportPassed(arg0_m5bacbf6ed7fe8868, arg0_m5bacbf6ed7fe8868 + " passed " + this.successes + " times of " + this.attempts + " attempts.");
      } else {
         say(
            arg0_m5bacbf6ed7fe8868.getLevel(),
            ChatFormatting.GREEN,
            "Flaky test " + arg0_m5bacbf6ed7fe8868 + " succeeded, attempt: " + this.attempts + " successes: " + this.successes
         );
         arg1_m5bacbf6ed7fe8868.rerunTest(arg0_m5bacbf6ed7fe8868);
      }
   }

   protected static void visualizeFailedTest(GameTestInfo arg0_m020b7189a77703c3, Throwable arg1_m020b7189a77703c3) {
      String local2_3_m020b7189a77703c3 = arg1_m020b7189a77703c3.getMessage()
         + (arg1_m020b7189a77703c3.getCause() == null ? "" : " cause: " + Util.describeError(arg1_m020b7189a77703c3.getCause()));
      String local3_6_m020b7189a77703c3 = (arg0_m020b7189a77703c3.isRequired() ? "" : "(optional) ")
         + arg0_m020b7189a77703c3.getTestName()
         + " failed! "
         + local2_3_m020b7189a77703c3;
      say(arg0_m020b7189a77703c3.getLevel(), arg0_m020b7189a77703c3.isRequired() ? ChatFormatting.RED : ChatFormatting.YELLOW, local3_6_m020b7189a77703c3);
      Throwable local4_9_m020b7189a77703c3 = MoreObjects.firstNonNull(ExceptionUtils.getRootCause(arg1_m020b7189a77703c3), arg1_m020b7189a77703c3);
      if (local4_9_m020b7189a77703c3 instanceof GameTestAssertPosException local5_10_m020b7189a77703c3) {
         showRedBox(arg0_m020b7189a77703c3.getLevel(), local5_10_m020b7189a77703c3.getAbsolutePos(), local5_10_m020b7189a77703c3.getMessageToShowAtBlock());
      }

      GlobalTestReporter.onTestFailed(arg0_m020b7189a77703c3);
   }

   protected static void reportFailure(GameTestInfo arg0_m7a4f98a14643a4fc, Throwable arg1_m7a4f98a14643a4fc) {
      updateBeaconGlass(arg0_m7a4f98a14643a4fc, arg0_m7a4f98a14643a4fc.isRequired() ? Blocks.RED_STAINED_GLASS : Blocks.ORANGE_STAINED_GLASS);
      spawnLectern(arg0_m7a4f98a14643a4fc, Util.describeError(arg1_m7a4f98a14643a4fc));
      visualizeFailedTest(arg0_m7a4f98a14643a4fc, arg1_m7a4f98a14643a4fc);
   }

   public ReportGameListener() {
   }

   private static BlockPos getBeaconPos(GameTestInfo arg0_ma1552968ed775789) {
      BlockPos local1_1_ma1552968ed775789 = arg0_ma1552968ed775789.getStructureBlockPos();
      BlockPos local2_2_ma1552968ed775789 = new BlockPos(-1, -2, -1);
      return StructureTemplate.transform(
         local1_1_ma1552968ed775789.offset(local2_2_ma1552968ed775789), Mirror.NONE, arg0_ma1552968ed775789.getRotation(), local1_1_ma1552968ed775789
      );
   }

   private static ItemStack createBook(String arg0_m99857d91db7412ef, boolean arg1_m99857d91db7412ef, String arg2_m99857d91db7412ef) {
      StringBuffer local3_1_m99857d91db7412ef = new StringBuffer();
      Arrays.stream(arg0_m99857d91db7412ef.split("\\."))
         .forEach(arg1_m96ab7914012d5788 -> local3_1_m99857d91db7412ef.append(arg1_m96ab7914012d5788).append('\n'));
      if (!arg1_m99857d91db7412ef) {
         local3_1_m99857d91db7412ef.append("(optional)\n");
      }

      local3_1_m99857d91db7412ef.append("-------------------\n");
      ItemStack local4_3_m99857d91db7412ef = new ItemStack(Items.WRITABLE_BOOK);
      local4_3_m99857d91db7412ef.set(
         DataComponents.WRITABLE_BOOK_CONTENT, new WritableBookContent(List.of(Filterable.passThrough(local3_1_m99857d91db7412ef + arg2_m99857d91db7412ef)))
      );
      return local4_3_m99857d91db7412ef;
   }

   @Override
   public void testStructureLoaded(GameTestInfo arg0_m8a955948979747d2) {
      spawnBeacon(arg0_m8a955948979747d2, Blocks.LIGHT_GRAY_STAINED_GLASS);
      this.attempts++;
   }

   private static void spawnLectern(GameTestInfo arg0_mc528df8106d7a916, String arg1_mc528df8106d7a916) {
      ServerLevel local2_1_mc528df8106d7a916 = arg0_mc528df8106d7a916.getLevel();
      BlockPos local3_2_mc528df8106d7a916 = arg0_mc528df8106d7a916.getStructureBlockPos();
      BlockPos local4_3_mc528df8106d7a916 = new BlockPos(-1, 0, -1);
      BlockPos local5_4_mc528df8106d7a916 = StructureTemplate.transform(
         local3_2_mc528df8106d7a916.offset(local4_3_mc528df8106d7a916), Mirror.NONE, arg0_mc528df8106d7a916.getRotation(), local3_2_mc528df8106d7a916
      );
      local2_1_mc528df8106d7a916.setBlockAndUpdate(local5_4_mc528df8106d7a916, Blocks.LECTERN.defaultBlockState().rotate(arg0_mc528df8106d7a916.getRotation()));
      BlockState local6_5_mc528df8106d7a916 = local2_1_mc528df8106d7a916.getBlockState(local5_4_mc528df8106d7a916);
      ItemStack local7_6_mc528df8106d7a916 = createBook(arg0_mc528df8106d7a916.getTestName(), arg0_mc528df8106d7a916.isRequired(), arg1_mc528df8106d7a916);
      LecternBlock.tryPlaceBook(null, local2_1_mc528df8106d7a916, local5_4_mc528df8106d7a916, local6_5_mc528df8106d7a916, local7_6_mc528df8106d7a916);
   }

   protected static void say(ServerLevel arg0_m63eedd2810d3f115, ChatFormatting arg1_m63eedd2810d3f115, String arg2_m63eedd2810d3f115) {
      arg0_m63eedd2810d3f115.getPlayers(arg0_m925834dfdcfa5a30 -> true)
         .forEach(
            arg2_m307e68ecd56f2d4b -> arg2_m307e68ecd56f2d4b.sendSystemMessage(Component.literal(arg2_m63eedd2810d3f115).withStyle(arg1_m63eedd2810d3f115))
         );
   }

   private static void visualizePassedTest(GameTestInfo arg0_m4f0ce9803ed74cb2, String arg1_m4f0ce9803ed74cb2) {
      say(arg0_m4f0ce9803ed74cb2.getLevel(), ChatFormatting.GREEN, arg1_m4f0ce9803ed74cb2);
      GlobalTestReporter.onTestSuccess(arg0_m4f0ce9803ed74cb2);
   }

   private void handleRetry(GameTestInfo arg0_mc30c76266eb8bdfa, GameTestRunner arg1_mc30c76266eb8bdfa, boolean arg2_mc30c76266eb8bdfa) {
      RetryOptions local4_1_mc30c76266eb8bdfa = arg0_mc30c76266eb8bdfa.retryOptions();
      String local5_2_mc30c76266eb8bdfa = String.format("[Run: %4d, Ok: %4d, Fail: %4d", this.attempts, this.successes, this.attempts - this.successes);
      if (!local4_1_mc30c76266eb8bdfa.unlimitedTries()) {
         local5_2_mc30c76266eb8bdfa = local5_2_mc30c76266eb8bdfa + String.format(", Left: %4d", local4_1_mc30c76266eb8bdfa.numberOfTries() - this.attempts);
      }

      local5_2_mc30c76266eb8bdfa = local5_2_mc30c76266eb8bdfa + "]";
      String local6_6_mc30c76266eb8bdfa = arg0_mc30c76266eb8bdfa.getTestName()
         + " "
         + (arg2_mc30c76266eb8bdfa ? "passed" : "failed")
         + "! "
         + arg0_mc30c76266eb8bdfa.getRunTime()
         + "ms";
      String local7_7_mc30c76266eb8bdfa = String.format("%-53s%s", local5_2_mc30c76266eb8bdfa, local6_6_mc30c76266eb8bdfa);
      if (arg2_mc30c76266eb8bdfa) {
         reportPassed(arg0_mc30c76266eb8bdfa, local7_7_mc30c76266eb8bdfa);
      } else {
         say(arg0_mc30c76266eb8bdfa.getLevel(), ChatFormatting.RED, local7_7_mc30c76266eb8bdfa);
      }

      if (local4_1_mc30c76266eb8bdfa.hasTriesLeft(this.attempts, this.successes)) {
         arg1_mc30c76266eb8bdfa.rerunTest(arg0_mc30c76266eb8bdfa);
      }
   }

   private static void showRedBox(ServerLevel arg0_m609a026e9ee15cda, BlockPos arg1_m609a026e9ee15cda, String arg2_m609a026e9ee15cda) {
      DebugPackets.sendGameTestAddMarker(arg0_m609a026e9ee15cda, arg1_m609a026e9ee15cda, arg2_m609a026e9ee15cda, -2130771968, Integer.MAX_VALUE);
   }

   private static void updateBeaconGlass(GameTestInfo arg0_m01bf9ae9c9a40f85, Block arg1_m01bf9ae9c9a40f85) {
      ServerLevel local2_1_m01bf9ae9c9a40f85 = arg0_m01bf9ae9c9a40f85.getLevel();
      BlockPos local3_2_m01bf9ae9c9a40f85 = getBeaconPos(arg0_m01bf9ae9c9a40f85);
      if (local2_1_m01bf9ae9c9a40f85.getBlockState(local3_2_m01bf9ae9c9a40f85).is(Blocks.BEACON)) {
         BlockPos local4_3_m01bf9ae9c9a40f85 = local3_2_m01bf9ae9c9a40f85.offset(0, 1, 0);
         local2_1_m01bf9ae9c9a40f85.setBlockAndUpdate(local4_3_m01bf9ae9c9a40f85, arg1_m01bf9ae9c9a40f85.defaultBlockState());
      }
   }

   @Override
   public void testFailed(GameTestInfo arg0_mdc89b0d9a54237a8, GameTestRunner arg1_mdc89b0d9a54237a8) {
      if (!arg0_mdc89b0d9a54237a8.isFlaky()) {
         reportFailure(arg0_mdc89b0d9a54237a8, arg0_mdc89b0d9a54237a8.getError());
         if (arg0_mdc89b0d9a54237a8.retryOptions().hasRetries()) {
            this.handleRetry(arg0_mdc89b0d9a54237a8, arg1_mdc89b0d9a54237a8, false);
         }
      } else {
         TestFunction local3_2_mdc89b0d9a54237a8 = arg0_mdc89b0d9a54237a8.getTestFunction();
         String local4_3_mdc89b0d9a54237a8 = "Flaky test "
            + arg0_mdc89b0d9a54237a8
            + " failed, attempt: "
            + this.attempts
            + "/"
            + local3_2_mdc89b0d9a54237a8.maxAttempts();
         if (local3_2_mdc89b0d9a54237a8.requiredSuccesses() > 1) {
            local4_3_mdc89b0d9a54237a8 = local4_3_mdc89b0d9a54237a8
               + ", successes: "
               + this.successes
               + " ("
               + local3_2_mdc89b0d9a54237a8.requiredSuccesses()
               + " required)";
         }

         say(arg0_mdc89b0d9a54237a8.getLevel(), ChatFormatting.YELLOW, local4_3_mdc89b0d9a54237a8);
         if (arg0_mdc89b0d9a54237a8.maxAttempts() - this.attempts + this.successes >= arg0_mdc89b0d9a54237a8.requiredSuccesses()) {
            arg1_mdc89b0d9a54237a8.rerunTest(arg0_mdc89b0d9a54237a8);
         } else {
            reportFailure(arg0_mdc89b0d9a54237a8, new ExhaustedAttemptsException(this.attempts, this.successes, arg0_mdc89b0d9a54237a8));
         }
      }
   }

   @Override
   public void testAddedForRerun(GameTestInfo arg0_m046fa0b11c60abaf, GameTestInfo arg1_m046fa0b11c60abaf, GameTestRunner arg2_m046fa0b11c60abaf) {
      arg1_m046fa0b11c60abaf.addListener(this);
   }
}
