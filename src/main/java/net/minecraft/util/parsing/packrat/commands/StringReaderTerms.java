package net.minecraft.util.parsing.packrat.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.stream.Stream;
import net.minecraft.util.parsing.packrat.Control;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Scope;
import net.minecraft.util.parsing.packrat.Term;

public interface StringReaderTerms {
   static Term<StringReader> word(String arg0_mc8c3524c970f0439) {
      return new StringReaderTerms.TerminalWord(arg0_mc8c3524c970f0439);
   }

   static Term<StringReader> character(char arg0_m0df6aab404127901) {
      return new StringReaderTerms.TerminalCharacter(arg0_m0df6aab404127901);
   }

   record TerminalCharacter(char value) implements Term<StringReader> {
      @Override
      public boolean parse(ParseState<StringReader> arg0_ma945f0ccbee33019, Scope arg1_ma945f0ccbee33019, Control arg2_ma945f0ccbee33019) {
         arg0_ma945f0ccbee33019.input().skipWhitespace();
         int local4_1_ma945f0ccbee33019 = arg0_ma945f0ccbee33019.mark();
         if (arg0_ma945f0ccbee33019.input().canRead() && arg0_ma945f0ccbee33019.input().read() == this.value) {
            return true;
         }

         arg0_ma945f0ccbee33019.errorCollector()
            .store(
               local4_1_ma945f0ccbee33019,
               arg0_m15db36117ee34bc9 -> Stream.of(String.valueOf(this.value)),
               CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect().create(this.value)
            );
         return false;
      }
   }

   record TerminalWord(String value) implements Term<StringReader> {
      @Override
      public boolean parse(ParseState<StringReader> arg0_m00f59f18a39eb995, Scope arg1_m00f59f18a39eb995, Control arg2_m00f59f18a39eb995) {
         arg0_m00f59f18a39eb995.input().skipWhitespace();
         int local4_1_m00f59f18a39eb995 = arg0_m00f59f18a39eb995.mark();
         String local5_2_m00f59f18a39eb995 = arg0_m00f59f18a39eb995.input().readUnquotedString();
         if (!local5_2_m00f59f18a39eb995.equals(this.value)) {
            arg0_m00f59f18a39eb995.errorCollector()
               .store(
                  local4_1_m00f59f18a39eb995,
                  arg0_mf885e3bdeacd0b00 -> Stream.of(this.value),
                  CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect().create(this.value)
               );
            return false;
         } else {
            return true;
         }
      }
   }
}
