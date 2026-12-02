package net.minecraft.commands.functions;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntLists;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.execution.UnboundEntryAction;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class MacroFunction<T extends ExecutionCommandSource<T>> implements CommandFunction<T> {
   private static final DecimalFormat DECIMAL_FORMAT = Util.make(new DecimalFormat("#"), arg0_mcafcfa23a28a660a -> {
      arg0_mcafcfa23a28a660a.setMaximumFractionDigits(15);
      arg0_mcafcfa23a28a660a.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.US));
   });
   private static final int MAX_CACHE_ENTRIES = 8;
   private final List<String> parameters;
   private final Object2ObjectLinkedOpenHashMap<List<String>, InstantiatedFunction<T>> cache = new Object2ObjectLinkedOpenHashMap<>(8, 0.25F);
   private final ResourceLocation id;
   private final List<MacroFunction.Entry<T>> entries;

   @Override
   public InstantiatedFunction<T> instantiate(@Nullable CompoundTag arg0_m28a636106072f2dc, CommandDispatcher<T> arg1_m28a636106072f2dc) throws FunctionInstantiationException {
      if (arg0_m28a636106072f2dc == null) {
         throw new FunctionInstantiationException(Component.translatable("commands.function.error.missing_arguments", Component.translationArg(this.id())));
      }

      List<String> local3_2_m28a636106072f2dc = new ArrayList<>(this.parameters.size());

      for (String local5_4_m28a636106072f2dc : this.parameters) {
         Tag local6_5_m28a636106072f2dc = arg0_m28a636106072f2dc.get(local5_4_m28a636106072f2dc);
         if (local6_5_m28a636106072f2dc == null) {
            throw new FunctionInstantiationException(
               Component.translatable("commands.function.error.missing_argument", Component.translationArg(this.id()), local5_4_m28a636106072f2dc)
            );
         }

         local3_2_m28a636106072f2dc.add(stringify(local6_5_m28a636106072f2dc));
      }

      InstantiatedFunction<T> local4_9_m28a636106072f2dc = this.cache.getAndMoveToLast(local3_2_m28a636106072f2dc);
      if (local4_9_m28a636106072f2dc != null) {
         return local4_9_m28a636106072f2dc;
      }

      if (this.cache.size() >= 8) {
         this.cache.removeFirst();
      }

      InstantiatedFunction<T> local5_12_m28a636106072f2dc = this.substituteAndParse(this.parameters, local3_2_m28a636106072f2dc, arg1_m28a636106072f2dc);
      this.cache.put(local3_2_m28a636106072f2dc, local5_12_m28a636106072f2dc);
      return local5_12_m28a636106072f2dc;
   }

   public MacroFunction(ResourceLocation arg0_m2c314ccca62cb9fc, List<MacroFunction.Entry<T>> arg1_m2c314ccca62cb9fc, List<String> arg2_m2c314ccca62cb9fc) {
      this.id = arg0_m2c314ccca62cb9fc;
      this.entries = arg1_m2c314ccca62cb9fc;
      this.parameters = arg2_m2c314ccca62cb9fc;
   }

   private static String stringify(Tag arg0_m92ec190308d9f1bb) {
      if (arg0_m92ec190308d9f1bb instanceof FloatTag local1_1_m92ec190308d9f1bb) {
         return DECIMAL_FORMAT.format(local1_1_m92ec190308d9f1bb.getAsFloat());
      } else if (arg0_m92ec190308d9f1bb instanceof DoubleTag local2_3_m92ec190308d9f1bb) {
         return DECIMAL_FORMAT.format(local2_3_m92ec190308d9f1bb.getAsDouble());
      } else if (arg0_m92ec190308d9f1bb instanceof ByteTag local3_5_m92ec190308d9f1bb) {
         return String.valueOf(local3_5_m92ec190308d9f1bb.getAsByte());
      } else if (arg0_m92ec190308d9f1bb instanceof ShortTag local4_7_m92ec190308d9f1bb) {
         return String.valueOf(local4_7_m92ec190308d9f1bb.getAsShort());
      } else {
         return arg0_m92ec190308d9f1bb instanceof LongTag local5_9_m92ec190308d9f1bb
            ? String.valueOf(local5_9_m92ec190308d9f1bb.getAsLong())
            : arg0_m92ec190308d9f1bb.getAsString();
      }
   }

   @Override
   public ResourceLocation id() {
      return this.id;
   }

   private static void lookupValues(List<String> arg0_m826f28cc1bbf2fe0, IntList arg1_m826f28cc1bbf2fe0, List<String> arg2_m826f28cc1bbf2fe0) {
      arg2_m826f28cc1bbf2fe0.clear();
      arg1_m826f28cc1bbf2fe0.forEach(arg2_m8252e93091c146af -> arg2_m826f28cc1bbf2fe0.add(arg0_m826f28cc1bbf2fe0.get(arg2_m8252e93091c146af)));
   }

   private InstantiatedFunction<T> substituteAndParse(
      List<String> arg0_m2531586ab5adc141, List<String> arg1_m2531586ab5adc141, CommandDispatcher<T> arg2_m2531586ab5adc141
   ) throws FunctionInstantiationException {
      List<UnboundEntryAction<T>> local4_1_m2531586ab5adc141 = new ArrayList<>(this.entries.size());
      List<String> local5_2_m2531586ab5adc141 = new ArrayList<>(arg1_m2531586ab5adc141.size());

      for (MacroFunction.Entry<T> local7_4_m2531586ab5adc141 : this.entries) {
         lookupValues(arg1_m2531586ab5adc141, local7_4_m2531586ab5adc141.parameters(), local5_2_m2531586ab5adc141);
         local4_1_m2531586ab5adc141.add(local7_4_m2531586ab5adc141.instantiate(local5_2_m2531586ab5adc141, arg2_m2531586ab5adc141, this.id));
      }

      return new PlainTextFunction<>(
         this.id().withPath(arg1_m3aaa9a90dfcef50e -> arg1_m3aaa9a90dfcef50e + "/" + arg0_m2531586ab5adc141.hashCode()), local4_1_m2531586ab5adc141
      );
   }

   interface Entry<T> {
      UnboundEntryAction<T> instantiate(List<String> var1, CommandDispatcher<T> var2, ResourceLocation var3) throws FunctionInstantiationException;

      IntList parameters();
   }

   static class MacroEntry<T extends ExecutionCommandSource<T>> implements MacroFunction.Entry<T> {
      private final StringTemplate template;
      private final IntList parameters;
      private final T compilationContext;

      @Override
      public IntList parameters() {
         return this.parameters;
      }

      public MacroEntry(StringTemplate var1, IntList var2, T var3) {
         this.template = var1;
         this.parameters = var2;
         this.compilationContext = (T)var3;
      }

      @Override
      public UnboundEntryAction<T> instantiate(List<String> var1, CommandDispatcher<T> var2, ResourceLocation var3) throws FunctionInstantiationException {
         String var4 = this.template.substitute(var1);

         try {
            return CommandFunction.parseCommand(var2, this.compilationContext, new StringReader(var4));
         } catch (CommandSyntaxException var6) {
            throw new FunctionInstantiationException(
               Component.translatable("commands.function.error.parse", Component.translationArg(var3), var4, var6.getMessage())
            );
         }
      }
   }

   static class PlainTextEntry<T> implements MacroFunction.Entry<T> {
      private final UnboundEntryAction<T> compiledAction;

      @Override
      public UnboundEntryAction<T> instantiate(List<String> var1, CommandDispatcher<T> var2, ResourceLocation var3) {
         return this.compiledAction;
      }

      public PlainTextEntry(UnboundEntryAction<T> var1) {
         this.compiledAction = var1;
      }

      @Override
      public IntList parameters() {
         return IntLists.emptyList();
      }
   }
}
