package net.minecraft.commands.functions;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.UnboundEntryAction;
import net.minecraft.resources.ResourceLocation;

class FunctionBuilder<T extends ExecutionCommandSource<T>> {
   @Nullable
   private List<UnboundEntryAction<T>> plainEntries = new ArrayList<>();
   @Nullable
   private List<MacroFunction.Entry<T>> macroEntries;
   private final List<String> macroArguments = new ArrayList<>();

   public void addCommand(UnboundEntryAction<T> arg0_m0d129d015d6d4fc3) {
      if (this.macroEntries != null) {
         this.macroEntries.add(new MacroFunction.PlainTextEntry<>(arg0_m0d129d015d6d4fc3));
      } else {
         this.plainEntries.add(arg0_m0d129d015d6d4fc3);
      }
   }

   public CommandFunction<T> build(ResourceLocation arg0_mfc2a3f5f9cf6fc47) {
      return this.macroEntries != null
         ? new MacroFunction<>(arg0_mfc2a3f5f9cf6fc47, this.macroEntries, this.macroArguments)
         : new PlainTextFunction<>(arg0_mfc2a3f5f9cf6fc47, this.plainEntries);
   }

   public void addMacro(String arg0_mbf250d295d395df6, int arg1_mbf250d295d395df6, T arg2_mbf250d295d395df6) {
      StringTemplate local4_1_mbf250d295d395df6 = StringTemplate.fromString(arg0_mbf250d295d395df6, arg1_mbf250d295d395df6);
      if (this.plainEntries != null) {
         this.macroEntries = new ArrayList<>(this.plainEntries.size() + 1);

         for (UnboundEntryAction<T> local6_3_mbf250d295d395df6 : this.plainEntries) {
            this.macroEntries.add(new MacroFunction.PlainTextEntry<>(local6_3_mbf250d295d395df6));
         }

         this.plainEntries = null;
      }

      this.macroEntries
         .add(new MacroFunction.MacroEntry<>(local4_1_mbf250d295d395df6, this.convertToIndices(local4_1_mbf250d295d395df6.variables()), arg2_mbf250d295d395df6));
   }

   private int getArgumentIndex(String arg0_macd8907f275fe665) {
      int local2_1_macd8907f275fe665 = this.macroArguments.indexOf(arg0_macd8907f275fe665);
      if (local2_1_macd8907f275fe665 == -1) {
         local2_1_macd8907f275fe665 = this.macroArguments.size();
         this.macroArguments.add(arg0_macd8907f275fe665);
      }

      return local2_1_macd8907f275fe665;
   }

   private IntList convertToIndices(List<String> arg0_m7fac2d8c813a1401) {
      IntArrayList local2_1_m7fac2d8c813a1401 = new IntArrayList(arg0_m7fac2d8c813a1401.size());

      for (String local4_3_m7fac2d8c813a1401 : arg0_m7fac2d8c813a1401) {
         local2_1_m7fac2d8c813a1401.add(this.getArgumentIndex(local4_3_m7fac2d8c813a1401));
      }

      return local2_1_m7fac2d8c813a1401;
   }
}
