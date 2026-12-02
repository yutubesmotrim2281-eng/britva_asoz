package net.minecraft.commands.functions;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.execution.UnboundEntryAction;
import net.minecraft.commands.execution.tasks.BuildContexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public interface CommandFunction<T> {
   ResourceLocation id();

   static void checkCommandLineLength(CharSequence arg0_m99726d917c08d17e) {
      if (arg0_m99726d917c08d17e.length() > 2000000) {
         CharSequence local1_1_m99726d917c08d17e = arg0_m99726d917c08d17e.subSequence(0, Math.min(512, 2000000));
         throw new IllegalStateException(
            "Command too long: " + arg0_m99726d917c08d17e.length() + " characters, contents: " + local1_1_m99726d917c08d17e + "..."
         );
      }
   }

   static <T extends ExecutionCommandSource<T>> CommandFunction<T> fromLines(
      ResourceLocation arg0_m9157eb6f3ece03b1, CommandDispatcher<T> arg1_m9157eb6f3ece03b1, T arg2_m9157eb6f3ece03b1, List<String> arg3_m9157eb6f3ece03b1
   ) {
      FunctionBuilder<T> local4_1_m9157eb6f3ece03b1 = new FunctionBuilder<>();

      for (int local5_2_m9157eb6f3ece03b1 = 0; local5_2_m9157eb6f3ece03b1 < arg3_m9157eb6f3ece03b1.size(); local5_2_m9157eb6f3ece03b1++) {
         int local6_3_m9157eb6f3ece03b1 = local5_2_m9157eb6f3ece03b1 + 1;
         String local7_4_m9157eb6f3ece03b1 = arg3_m9157eb6f3ece03b1.get(local5_2_m9157eb6f3ece03b1).trim();
         String local8_9_m9157eb6f3ece03b1;
         if (shouldConcatenateNextLine(local7_4_m9157eb6f3ece03b1)) {
            StringBuilder local9_5_m9157eb6f3ece03b1 = new StringBuilder(local7_4_m9157eb6f3ece03b1);

            do {
               if (++local5_2_m9157eb6f3ece03b1 == arg3_m9157eb6f3ece03b1.size()) {
                  throw new IllegalArgumentException("Line continuation at end of file");
               }

               local9_5_m9157eb6f3ece03b1.deleteCharAt(local9_5_m9157eb6f3ece03b1.length() - 1);
               String local10_7_m9157eb6f3ece03b1 = arg3_m9157eb6f3ece03b1.get(local5_2_m9157eb6f3ece03b1).trim();
               local9_5_m9157eb6f3ece03b1.append(local10_7_m9157eb6f3ece03b1);
               checkCommandLineLength(local9_5_m9157eb6f3ece03b1);
            } while (shouldConcatenateNextLine(local9_5_m9157eb6f3ece03b1));

            local8_9_m9157eb6f3ece03b1 = local9_5_m9157eb6f3ece03b1.toString();
         } else {
            local8_9_m9157eb6f3ece03b1 = local7_4_m9157eb6f3ece03b1;
         }

         checkCommandLineLength(local8_9_m9157eb6f3ece03b1);
         StringReader local9_12_m9157eb6f3ece03b1 = new StringReader(local8_9_m9157eb6f3ece03b1);
         if (local9_12_m9157eb6f3ece03b1.canRead() && local9_12_m9157eb6f3ece03b1.peek() != '#') {
            if (local9_12_m9157eb6f3ece03b1.peek() == '/') {
               local9_12_m9157eb6f3ece03b1.skip();
               if (local9_12_m9157eb6f3ece03b1.peek() == '/') {
                  throw new IllegalArgumentException(
                     "Unknown or invalid command '"
                        + local8_9_m9157eb6f3ece03b1
                        + "' on line "
                        + local6_3_m9157eb6f3ece03b1
                        + " (if you intended to make a comment, use '#' not '//')"
                  );
               }

               String local10_14_m9157eb6f3ece03b1 = local9_12_m9157eb6f3ece03b1.readUnquotedString();
               throw new IllegalArgumentException(
                  "Unknown or invalid command '"
                     + local8_9_m9157eb6f3ece03b1
                     + "' on line "
                     + local6_3_m9157eb6f3ece03b1
                     + " (did you mean '"
                     + local10_14_m9157eb6f3ece03b1
                     + "'? Do not use a preceding forwards slash.)"
               );
            }

            if (local9_12_m9157eb6f3ece03b1.peek() == '$') {
               local4_1_m9157eb6f3ece03b1.addMacro(local8_9_m9157eb6f3ece03b1.substring(1), local6_3_m9157eb6f3ece03b1, arg2_m9157eb6f3ece03b1);
            } else {
               try {
                  local4_1_m9157eb6f3ece03b1.addCommand(parseCommand(arg1_m9157eb6f3ece03b1, arg2_m9157eb6f3ece03b1, local9_12_m9157eb6f3ece03b1));
               } catch (CommandSyntaxException local10_19_m9157eb6f3ece03b1) {
                  throw new IllegalArgumentException(
                     "Whilst parsing command on line " + local6_3_m9157eb6f3ece03b1 + ": " + local10_19_m9157eb6f3ece03b1.getMessage()
                  );
               }
            }
         }
      }

      return local4_1_m9157eb6f3ece03b1.build(arg0_m9157eb6f3ece03b1);
   }

   private static boolean shouldConcatenateNextLine(CharSequence arg0_m4c8c6f6d3194fa27) {
      int local1_1_m4c8c6f6d3194fa27 = arg0_m4c8c6f6d3194fa27.length();
      return local1_1_m4c8c6f6d3194fa27 > 0 && arg0_m4c8c6f6d3194fa27.charAt(local1_1_m4c8c6f6d3194fa27 - 1) == '\\';
   }

   static <T extends ExecutionCommandSource<T>> UnboundEntryAction<T> parseCommand(
      CommandDispatcher<T> arg0_m264c36e1d55841a3, T arg1_m264c36e1d55841a3, StringReader arg2_m264c36e1d55841a3
   ) throws CommandSyntaxException {
      ParseResults<T> local3_1_m264c36e1d55841a3 = arg0_m264c36e1d55841a3.parse(arg2_m264c36e1d55841a3, arg1_m264c36e1d55841a3);
      Commands.validateParseResults(local3_1_m264c36e1d55841a3);
      Optional<ContextChain<T>> local4_2_m264c36e1d55841a3 = ContextChain.tryFlatten(
         local3_1_m264c36e1d55841a3.getContext().build(arg2_m264c36e1d55841a3.getString())
      );
      if (local4_2_m264c36e1d55841a3.isEmpty()) {
         throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().createWithContext(local3_1_m264c36e1d55841a3.getReader());
      } else {
         return new BuildContexts.Unbound<>(arg2_m264c36e1d55841a3.getString(), local4_2_m264c36e1d55841a3.get());
      }
   }

   InstantiatedFunction<T> instantiate(@Nullable CompoundTag var1, CommandDispatcher<T> var2) throws FunctionInstantiationException;
}
