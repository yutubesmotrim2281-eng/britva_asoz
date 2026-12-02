package net.minecraft.util.parsing.packrat.commands;

import com.mojang.brigadier.StringReader;
import java.util.Optional;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Rule;

public class TagParseRule implements Rule<StringReader, Tag> {
   public static final Rule<StringReader, Tag> INSTANCE = new TagParseRule();

   @Override
   public Optional<Tag> parse(ParseState<StringReader> arg0_m0761b9ae44f2a08b) {
      arg0_m0761b9ae44f2a08b.input().skipWhitespace();
      int local2_1_m0761b9ae44f2a08b = arg0_m0761b9ae44f2a08b.mark();

      try {
         return Optional.of(new TagParser(arg0_m0761b9ae44f2a08b.input()).readValue());
      } catch (Exception local3_4_m0761b9ae44f2a08b) {
         arg0_m0761b9ae44f2a08b.errorCollector().store(local2_1_m0761b9ae44f2a08b, local3_4_m0761b9ae44f2a08b);
         return Optional.empty();
      }
   }

   private TagParseRule() {
   }
}
