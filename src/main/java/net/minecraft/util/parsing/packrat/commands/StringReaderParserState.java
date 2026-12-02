package net.minecraft.util.parsing.packrat.commands;

import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.Dictionary;
import net.minecraft.util.parsing.packrat.ErrorCollector;
import net.minecraft.util.parsing.packrat.ParseState;

public class StringReaderParserState extends ParseState<StringReader> {
   private final StringReader input;

   @Override
   public int mark() {
      return this.input.getCursor();
   }

   @Override
   public void restore(int arg0_m2ff03420d87139e3) {
      this.input.setCursor(arg0_m2ff03420d87139e3);
   }

   public StringReader input() {
      return this.input;
   }

   public StringReaderParserState(
      Dictionary<StringReader> arg0_madfbe4714bad7966, ErrorCollector<StringReader> arg1_madfbe4714bad7966, StringReader arg2_madfbe4714bad7966
   ) {
      super(arg0_madfbe4714bad7966, arg1_madfbe4714bad7966);
      this.input = arg2_madfbe4714bad7966;
   }
}
