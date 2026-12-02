package net.minecraft.gametest.framework;

import com.mojang.brigadier.context.CommandContext;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;

public class TestFinder<T> implements TestFunctionFinder, StructureBlockPosFinder {
   static final TestFunctionFinder NO_FUNCTIONS = Stream::empty;
   static final StructureBlockPosFinder NO_STRUCTURES = Stream::empty;
   private final TestFunctionFinder testFunctionFinder;
   private final StructureBlockPosFinder structureBlockPosFinder;
   private final CommandSourceStack source;
   private final Function<TestFinder<T>, T> contextProvider;

   @Override
   public Stream<BlockPos> findStructureBlockPos() {
      return this.structureBlockPosFinder.findStructureBlockPos();
   }

   public CommandSourceStack source() {
      return this.source;
   }

   @Override
   public Stream<TestFunction> findTestFunctions() {
      return this.testFunctionFinder.findTestFunctions();
   }

   TestFinder(CommandSourceStack var1, Function<TestFinder<T>, T> var2, TestFunctionFinder var3, StructureBlockPosFinder var4) {
      this.source = var1;
      this.contextProvider = var2;
      this.testFunctionFinder = var3;
      this.structureBlockPosFinder = var4;
   }

   T get() {
      return this.contextProvider.apply(this);
   }

   public static class Builder<T> {
      private final Function<TestFinder<T>, T> contextProvider;
      private final UnaryOperator<Supplier<Stream<TestFunction>>> testFunctionFinderWrapper;
      private final UnaryOperator<Supplier<Stream<BlockPos>>> structureBlockPosFinderWrapper;

      public T allTests(CommandContext<CommandSourceStack> arg0_m47b1ea71bdda0bb6) {
         return this.build(
            arg0_m47b1ea71bdda0bb6.getSource(),
            () -> GameTestRegistry.getAllTestFunctions().stream().filter(arg0_mdf8a8ec81e1b22c4 -> !arg0_mdf8a8ec81e1b22c4.manualOnly()),
            TestFinder.NO_STRUCTURES
         );
      }

      private Builder(
         Function<TestFinder<T>, T> arg0_m60c42e3d56b6bb1f,
         UnaryOperator<Supplier<Stream<TestFunction>>> arg1_m60c42e3d56b6bb1f,
         UnaryOperator<Supplier<Stream<BlockPos>>> arg2_m60c42e3d56b6bb1f
      ) {
         this.contextProvider = arg0_m60c42e3d56b6bb1f;
         this.testFunctionFinderWrapper = arg1_m60c42e3d56b6bb1f;
         this.structureBlockPosFinderWrapper = arg2_m60c42e3d56b6bb1f;
      }

      public TestFinder.Builder<T> createMultipleCopies(int arg0_m433d6767c9e2ee39) {
         return new TestFinder.Builder<>(this.contextProvider, createCopies(arg0_m433d6767c9e2ee39), createCopies(arg0_m433d6767c9e2ee39));
      }

      public T lookedAt(CommandContext<CommandSourceStack> arg0_m1fa0639982c37fde) {
         CommandSourceStack local2_1_m1fa0639982c37fde = arg0_m1fa0639982c37fde.getSource();
         return this.build(
            local2_1_m1fa0639982c37fde,
            TestFinder.NO_FUNCTIONS,
            () -> StructureUtils.lookedAtStructureBlockPos(
               BlockPos.containing(local2_1_m1fa0639982c37fde.getPosition()),
               local2_1_m1fa0639982c37fde.getPlayer().getCamera(),
               local2_1_m1fa0639982c37fde.getLevel()
            )
         );
      }

      public T failedTests(CommandContext<CommandSourceStack> arg0_m9cbc26e74b2deea8) {
         return this.failedTests(arg0_m9cbc26e74b2deea8, false);
      }

      public T nearest(CommandContext<CommandSourceStack> arg0_m672a447df2f637e6) {
         CommandSourceStack local2_1_m672a447df2f637e6 = arg0_m672a447df2f637e6.getSource();
         BlockPos local3_2_m672a447df2f637e6 = BlockPos.containing(local2_1_m672a447df2f637e6.getPosition());
         return this.build(
            local2_1_m672a447df2f637e6,
            TestFinder.NO_FUNCTIONS,
            () -> StructureUtils.findNearestStructureBlock(local3_2_m672a447df2f637e6, 15, local2_1_m672a447df2f637e6.getLevel()).stream()
         );
      }

      private static <Q> UnaryOperator<Supplier<Stream<Q>>> createCopies(int arg0_m6ddcae1cbe75f785) {
         return arg1_m2efc4bc9bfb404af -> {
            List<Q> local2_1_m2efc4bc9bfb404af = new LinkedList<>();
            List<Q> local3_2_m2efc4bc9bfb404af = ((Stream)arg1_m2efc4bc9bfb404af.get()).toList();

            for (int local4_3_m2efc4bc9bfb404af = 0; local4_3_m2efc4bc9bfb404af < arg0_m6ddcae1cbe75f785; local4_3_m2efc4bc9bfb404af++) {
               local2_1_m2efc4bc9bfb404af.addAll(local3_2_m2efc4bc9bfb404af);
            }

            return local2_1_m2efc4bc9bfb404af::stream;
         };
      }

      public T failedTests(CommandContext<CommandSourceStack> arg0_m420b25e51ee25add, boolean arg1_m420b25e51ee25add) {
         return this.build(
            arg0_m420b25e51ee25add.getSource(),
            () -> GameTestRegistry.getLastFailedTests().filter(arg1_m8d530781dcdf5208 -> !arg1_m420b25e51ee25add || arg1_m8d530781dcdf5208.required()),
            TestFinder.NO_STRUCTURES
         );
      }

      private T build(CommandSourceStack arg0_m1c4cd01c72c4116f, TestFunctionFinder arg1_m1c4cd01c72c4116f, StructureBlockPosFinder arg2_m1c4cd01c72c4116f) {
         return new TestFinder<>(
               arg0_m1c4cd01c72c4116f,
               this.contextProvider,
               this.testFunctionFinderWrapper.apply(arg1_m1c4cd01c72c4116f::findTestFunctions)::get,
               this.structureBlockPosFinderWrapper.apply(arg2_m1c4cd01c72c4116f::findStructureBlockPos)::get
            )
            .get();
      }

      public T allTestsInClass(CommandContext<CommandSourceStack> arg0_mccf45e99a50057fe, String arg1_mccf45e99a50057fe) {
         return this.build(
            arg0_mccf45e99a50057fe.getSource(),
            () -> GameTestRegistry.getTestFunctionsForClassName(arg1_mccf45e99a50057fe).filter(arg0_mf332b99a496fd24b -> !arg0_mf332b99a496fd24b.manualOnly()),
            TestFinder.NO_STRUCTURES
         );
      }

      public T allNearby(CommandContext<CommandSourceStack> arg0_mb51adc1a7116756c) {
         CommandSourceStack local2_1_mb51adc1a7116756c = arg0_mb51adc1a7116756c.getSource();
         BlockPos local3_2_mb51adc1a7116756c = BlockPos.containing(local2_1_mb51adc1a7116756c.getPosition());
         return this.build(
            local2_1_mb51adc1a7116756c,
            TestFinder.NO_FUNCTIONS,
            () -> StructureUtils.findStructureBlocks(local3_2_mb51adc1a7116756c, 200, local2_1_mb51adc1a7116756c.getLevel())
         );
      }

      public Builder(Function<TestFinder<T>, T> arg0_m91e199afd91d12fc) {
         this.contextProvider = arg0_m91e199afd91d12fc;
         this.testFunctionFinderWrapper = arg0_m5e20aa857b6cd274 -> arg0_m5e20aa857b6cd274;
         this.structureBlockPosFinderWrapper = arg0_m1ea43d263aa68f62 -> arg0_m1ea43d263aa68f62;
      }

      public T radius(CommandContext<CommandSourceStack> arg0_m4a3a5e85dda0d28d, int arg1_m4a3a5e85dda0d28d) {
         CommandSourceStack local3_1_m4a3a5e85dda0d28d = arg0_m4a3a5e85dda0d28d.getSource();
         BlockPos local4_2_m4a3a5e85dda0d28d = BlockPos.containing(local3_1_m4a3a5e85dda0d28d.getPosition());
         return this.build(
            local3_1_m4a3a5e85dda0d28d,
            TestFinder.NO_FUNCTIONS,
            () -> StructureUtils.findStructureBlocks(local4_2_m4a3a5e85dda0d28d, arg1_m4a3a5e85dda0d28d, local3_1_m4a3a5e85dda0d28d.getLevel())
         );
      }

      public T byArgument(CommandContext<CommandSourceStack> arg0_md8b9273b24a1d27f, String arg1_md8b9273b24a1d27f) {
         return this.build(
            arg0_md8b9273b24a1d27f.getSource(),
            () -> Stream.of(TestFunctionArgument.getTestFunction(arg0_md8b9273b24a1d27f, arg1_md8b9273b24a1d27f)),
            TestFinder.NO_STRUCTURES
         );
      }

      public T locateByName(CommandContext<CommandSourceStack> arg0_m2588f12b129c2c49, String arg1_m2588f12b129c2c49) {
         CommandSourceStack local3_1_m2588f12b129c2c49 = arg0_m2588f12b129c2c49.getSource();
         BlockPos local4_2_m2588f12b129c2c49 = BlockPos.containing(local3_1_m2588f12b129c2c49.getPosition());
         return this.build(
            local3_1_m2588f12b129c2c49,
            TestFinder.NO_FUNCTIONS,
            () -> StructureUtils.findStructureByTestFunction(local4_2_m2588f12b129c2c49, 1024, local3_1_m2588f12b129c2c49.getLevel(), arg1_m2588f12b129c2c49)
         );
      }
   }
}
