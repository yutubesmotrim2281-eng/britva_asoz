package net.minecraft.commands;

import com.google.common.base.CharMatcher;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.Level;

public interface SharedSuggestionProvider {
   CharMatcher MATCH_SPLITTER = CharMatcher.anyOf("._/");

   static CompletableFuture<Suggestions> suggestResource(Stream<ResourceLocation> arg0_m92ed3edcd31f0fb3, SuggestionsBuilder arg1_m92ed3edcd31f0fb3) {
      return suggestResource(arg0_m92ed3edcd31f0fb3::iterator, arg1_m92ed3edcd31f0fb3);
   }

   static CompletableFuture<Suggestions> suggest2DCoordinates(
      String arg0_m505754b2336e7bad,
      Collection<SharedSuggestionProvider.TextCoordinates> arg1_m505754b2336e7bad,
      SuggestionsBuilder arg2_m505754b2336e7bad,
      Predicate<String> arg3_m505754b2336e7bad
   ) {
      List<String> local4_1_m505754b2336e7bad = Lists.newArrayList();
      if (Strings.isNullOrEmpty(arg0_m505754b2336e7bad)) {
         for (SharedSuggestionProvider.TextCoordinates local6_3_m505754b2336e7bad : arg1_m505754b2336e7bad) {
            String local7_4_m505754b2336e7bad = local6_3_m505754b2336e7bad.x + " " + local6_3_m505754b2336e7bad.z;
            if (arg3_m505754b2336e7bad.test(local7_4_m505754b2336e7bad)) {
               local4_1_m505754b2336e7bad.add(local6_3_m505754b2336e7bad.x);
               local4_1_m505754b2336e7bad.add(local7_4_m505754b2336e7bad);
            }
         }
      } else {
         String[] local5_8_m505754b2336e7bad = arg0_m505754b2336e7bad.split(" ");
         if (local5_8_m505754b2336e7bad.length == 1) {
            for (SharedSuggestionProvider.TextCoordinates local7_10_m505754b2336e7bad : arg1_m505754b2336e7bad) {
               String local8_11_m505754b2336e7bad = local5_8_m505754b2336e7bad[0] + " " + local7_10_m505754b2336e7bad.z;
               if (arg3_m505754b2336e7bad.test(local8_11_m505754b2336e7bad)) {
                  local4_1_m505754b2336e7bad.add(local8_11_m505754b2336e7bad);
               }
            }
         }
      }

      return suggest(local4_1_m505754b2336e7bad, arg2_m505754b2336e7bad);
   }

   Collection<String> getAllTeams();

   static boolean matchesSubStr(String arg0_m601d0d29af697366, String arg1_m601d0d29af697366) {
      int local2_1_m601d0d29af697366 = 0;

      while (!arg1_m601d0d29af697366.startsWith(arg0_m601d0d29af697366, local2_1_m601d0d29af697366)) {
         int local3_2_m601d0d29af697366 = MATCH_SPLITTER.indexIn(arg1_m601d0d29af697366, local2_1_m601d0d29af697366);
         if (local3_2_m601d0d29af697366 < 0) {
            return false;
         }

         local2_1_m601d0d29af697366 = local3_2_m601d0d29af697366 + 1;
      }

      return true;
   }

   CompletableFuture<Suggestions> customSuggestion(CommandContext<?> var1);

   CompletableFuture<Suggestions> suggestRegistryElements(
      ResourceKey<? extends Registry<?>> var1, SharedSuggestionProvider.ElementSuggestionType var2, SuggestionsBuilder var3, CommandContext<?> var4
   );

   static <T> CompletableFuture<Suggestions> suggest(
      Iterable<T> arg0_m5b4dad0cde676bd4,
      SuggestionsBuilder arg1_m5b4dad0cde676bd4,
      Function<T, String> arg2_m5b4dad0cde676bd4,
      Function<T, Message> arg3_m5b4dad0cde676bd4
   ) {
      String local4_1_m5b4dad0cde676bd4 = arg1_m5b4dad0cde676bd4.getRemaining().toLowerCase(Locale.ROOT);

      for (T local6_3_m5b4dad0cde676bd4 : arg0_m5b4dad0cde676bd4) {
         String local7_4_m5b4dad0cde676bd4 = arg2_m5b4dad0cde676bd4.apply(local6_3_m5b4dad0cde676bd4);
         if (matchesSubStr(local4_1_m5b4dad0cde676bd4, local7_4_m5b4dad0cde676bd4.toLowerCase(Locale.ROOT))) {
            arg1_m5b4dad0cde676bd4.suggest(local7_4_m5b4dad0cde676bd4, arg3_m5b4dad0cde676bd4.apply(local6_3_m5b4dad0cde676bd4));
         }
      }

      return arg1_m5b4dad0cde676bd4.buildFuture();
   }

   default Collection<SharedSuggestionProvider.TextCoordinates> getAbsoluteCoordinates() {
      return Collections.singleton(SharedSuggestionProvider.TextCoordinates.DEFAULT_GLOBAL);
   }

   FeatureFlagSet enabledFeatures();

   static <T> void filterResources(
      Iterable<T> arg0_m7cb0c2c4e7626061,
      String arg1_m7cb0c2c4e7626061,
      String arg2_m7cb0c2c4e7626061,
      Function<T, ResourceLocation> arg3_m7cb0c2c4e7626061,
      Consumer<T> arg4_m7cb0c2c4e7626061
   ) {
      if (arg1_m7cb0c2c4e7626061.isEmpty()) {
         arg0_m7cb0c2c4e7626061.forEach(arg4_m7cb0c2c4e7626061);
      } else {
         String local5_2_m7cb0c2c4e7626061 = Strings.commonPrefix(arg1_m7cb0c2c4e7626061, arg2_m7cb0c2c4e7626061);
         if (!local5_2_m7cb0c2c4e7626061.isEmpty()) {
            String local6_3_m7cb0c2c4e7626061 = arg1_m7cb0c2c4e7626061.substring(local5_2_m7cb0c2c4e7626061.length());
            filterResources(arg0_m7cb0c2c4e7626061, local6_3_m7cb0c2c4e7626061, arg3_m7cb0c2c4e7626061, arg4_m7cb0c2c4e7626061);
         }
      }
   }

   default void suggestRegistryElements(
      Registry<?> arg0_me06e3c46c12c8141, SharedSuggestionProvider.ElementSuggestionType arg1_me06e3c46c12c8141, SuggestionsBuilder arg2_me06e3c46c12c8141
   ) {
      if (arg1_me06e3c46c12c8141.shouldSuggestTags()) {
         suggestResource(arg0_me06e3c46c12c8141.getTags().map(arg0_m4cc7aa005d8ef81e -> arg0_m4cc7aa005d8ef81e.key().location()), arg2_me06e3c46c12c8141, "#");
      }

      if (arg1_me06e3c46c12c8141.shouldSuggestElements()) {
         suggestResource(arg0_me06e3c46c12c8141.keySet(), arg2_me06e3c46c12c8141);
      }
   }

   static CompletableFuture<Suggestions> suggestCoordinates(
      String arg0_mb2228f5b0671b034,
      Collection<SharedSuggestionProvider.TextCoordinates> arg1_mb2228f5b0671b034,
      SuggestionsBuilder arg2_mb2228f5b0671b034,
      Predicate<String> arg3_mb2228f5b0671b034
   ) {
      List<String> local4_1_mb2228f5b0671b034 = Lists.newArrayList();
      if (Strings.isNullOrEmpty(arg0_mb2228f5b0671b034)) {
         for (SharedSuggestionProvider.TextCoordinates local6_3_mb2228f5b0671b034 : arg1_mb2228f5b0671b034) {
            String local7_4_mb2228f5b0671b034 = local6_3_mb2228f5b0671b034.x + " " + local6_3_mb2228f5b0671b034.y + " " + local6_3_mb2228f5b0671b034.z;
            if (arg3_mb2228f5b0671b034.test(local7_4_mb2228f5b0671b034)) {
               local4_1_mb2228f5b0671b034.add(local6_3_mb2228f5b0671b034.x);
               local4_1_mb2228f5b0671b034.add(local6_3_mb2228f5b0671b034.x + " " + local6_3_mb2228f5b0671b034.y);
               local4_1_mb2228f5b0671b034.add(local7_4_mb2228f5b0671b034);
            }
         }
      } else {
         String[] local5_8_mb2228f5b0671b034 = arg0_mb2228f5b0671b034.split(" ");
         if (local5_8_mb2228f5b0671b034.length == 1) {
            for (SharedSuggestionProvider.TextCoordinates local7_10_mb2228f5b0671b034 : arg1_mb2228f5b0671b034) {
               String local8_11_mb2228f5b0671b034 = local5_8_mb2228f5b0671b034[0] + " " + local7_10_mb2228f5b0671b034.y + " " + local7_10_mb2228f5b0671b034.z;
               if (arg3_mb2228f5b0671b034.test(local8_11_mb2228f5b0671b034)) {
                  local4_1_mb2228f5b0671b034.add(local5_8_mb2228f5b0671b034[0] + " " + local7_10_mb2228f5b0671b034.y);
                  local4_1_mb2228f5b0671b034.add(local8_11_mb2228f5b0671b034);
               }
            }
         } else if (local5_8_mb2228f5b0671b034.length == 2) {
            for (SharedSuggestionProvider.TextCoordinates local7_16_mb2228f5b0671b034 : arg1_mb2228f5b0671b034) {
               String local8_17_mb2228f5b0671b034 = local5_8_mb2228f5b0671b034[0] + " " + local5_8_mb2228f5b0671b034[1] + " " + local7_16_mb2228f5b0671b034.z;
               if (arg3_mb2228f5b0671b034.test(local8_17_mb2228f5b0671b034)) {
                  local4_1_mb2228f5b0671b034.add(local8_17_mb2228f5b0671b034);
               }
            }
         }
      }

      return suggest(local4_1_mb2228f5b0671b034, arg2_mb2228f5b0671b034);
   }

   default Collection<String> getSelectedEntities() {
      return Collections.emptyList();
   }

   static CompletableFuture<Suggestions> suggest(Stream<String> arg0_m93692a4d52ef1e59, SuggestionsBuilder arg1_m93692a4d52ef1e59) {
      String local2_1_m93692a4d52ef1e59 = arg1_m93692a4d52ef1e59.getRemaining().toLowerCase(Locale.ROOT);
      arg0_m93692a4d52ef1e59.filter(arg1_m1b6db0f2f5fa8a16 -> matchesSubStr(local2_1_m93692a4d52ef1e59, arg1_m1b6db0f2f5fa8a16.toLowerCase(Locale.ROOT)))
         .forEach(arg1_m93692a4d52ef1e59::suggest);
      return arg1_m93692a4d52ef1e59.buildFuture();
   }

   boolean hasPermission(int var1);

   Stream<ResourceLocation> getAvailableSounds();

   RegistryAccess registryAccess();

   Collection<String> getOnlinePlayerNames();

   default Collection<SharedSuggestionProvider.TextCoordinates> getRelevantCoordinates() {
      return Collections.singleton(SharedSuggestionProvider.TextCoordinates.DEFAULT_GLOBAL);
   }

   static <T> void filterResources(
      Iterable<T> arg0_m62db14d589f27b30,
      String arg1_m62db14d589f27b30,
      Function<T, ResourceLocation> arg2_m62db14d589f27b30,
      Consumer<T> arg3_m62db14d589f27b30
   ) {
      boolean local4_3_m62db14d589f27b30 = arg1_m62db14d589f27b30.indexOf(58) > -1;

      for (T local6_5_m62db14d589f27b30 : arg0_m62db14d589f27b30) {
         ResourceLocation local7_6_m62db14d589f27b30 = arg2_m62db14d589f27b30.apply(local6_5_m62db14d589f27b30);
         if (local4_3_m62db14d589f27b30) {
            String local8_7_m62db14d589f27b30 = local7_6_m62db14d589f27b30.toString();
            if (matchesSubStr(arg1_m62db14d589f27b30, local8_7_m62db14d589f27b30)) {
               arg3_m62db14d589f27b30.accept(local6_5_m62db14d589f27b30);
            }
         } else if (matchesSubStr(arg1_m62db14d589f27b30, local7_6_m62db14d589f27b30.getNamespace())
            || local7_6_m62db14d589f27b30.getNamespace().equals("minecraft") && matchesSubStr(arg1_m62db14d589f27b30, local7_6_m62db14d589f27b30.getPath())) {
            arg3_m62db14d589f27b30.accept(local6_5_m62db14d589f27b30);
         }
      }
   }

   static CompletableFuture<Suggestions> suggestResource(
      Iterable<ResourceLocation> arg0_me5b90bea4179a332, SuggestionsBuilder arg1_me5b90bea4179a332, String arg2_me5b90bea4179a332
   ) {
      String local3_1_me5b90bea4179a332 = arg1_me5b90bea4179a332.getRemaining().toLowerCase(Locale.ROOT);
      filterResources(
         arg0_me5b90bea4179a332,
         local3_1_me5b90bea4179a332,
         arg2_me5b90bea4179a332,
         arg0_m45b62d5f47d863aa -> arg0_m45b62d5f47d863aa,
         arg2_m064937799571fde3 -> arg1_me5b90bea4179a332.suggest(arg2_me5b90bea4179a332 + arg2_m064937799571fde3)
      );
      return arg1_me5b90bea4179a332.buildFuture();
   }

   static <T> CompletableFuture<Suggestions> suggestResource(
      Stream<T> arg0_m12a68167fae2184d,
      SuggestionsBuilder arg1_m12a68167fae2184d,
      Function<T, ResourceLocation> arg2_m12a68167fae2184d,
      Function<T, Message> arg3_m12a68167fae2184d
   ) {
      return suggestResource(arg0_m12a68167fae2184d::iterator, arg1_m12a68167fae2184d, arg2_m12a68167fae2184d, arg3_m12a68167fae2184d);
   }

   static <T> CompletableFuture<Suggestions> suggestResource(
      Iterable<T> arg0_m9fb0e9402e39248a,
      SuggestionsBuilder arg1_m9fb0e9402e39248a,
      Function<T, ResourceLocation> arg2_m9fb0e9402e39248a,
      Function<T, Message> arg3_m9fb0e9402e39248a
   ) {
      String local4_1_m9fb0e9402e39248a = arg1_m9fb0e9402e39248a.getRemaining().toLowerCase(Locale.ROOT);
      filterResources(
         arg0_m9fb0e9402e39248a,
         local4_1_m9fb0e9402e39248a,
         arg2_m9fb0e9402e39248a,
         arg3_m44b3ca74b497eb7f -> arg1_m9fb0e9402e39248a.suggest(
            arg2_m9fb0e9402e39248a.apply(arg3_m44b3ca74b497eb7f).toString(), arg3_m9fb0e9402e39248a.apply(arg3_m44b3ca74b497eb7f)
         )
      );
      return arg1_m9fb0e9402e39248a.buildFuture();
   }

   static CompletableFuture<Suggestions> suggest(String[] arg0_m4c9a0d6cb221c655, SuggestionsBuilder arg1_m4c9a0d6cb221c655) {
      String local2_1_m4c9a0d6cb221c655 = arg1_m4c9a0d6cb221c655.getRemaining().toLowerCase(Locale.ROOT);

      for (String local6_3_m4c9a0d6cb221c655 : arg0_m4c9a0d6cb221c655) {
         if (matchesSubStr(local2_1_m4c9a0d6cb221c655, local6_3_m4c9a0d6cb221c655.toLowerCase(Locale.ROOT))) {
            arg1_m4c9a0d6cb221c655.suggest(local6_3_m4c9a0d6cb221c655);
         }
      }

      return arg1_m4c9a0d6cb221c655.buildFuture();
   }

   static CompletableFuture<Suggestions> suggestResource(Iterable<ResourceLocation> arg0_mebf1f8f418bb18d8, SuggestionsBuilder arg1_mebf1f8f418bb18d8) {
      String local2_1_mebf1f8f418bb18d8 = arg1_mebf1f8f418bb18d8.getRemaining().toLowerCase(Locale.ROOT);
      filterResources(
         arg0_mebf1f8f418bb18d8,
         local2_1_mebf1f8f418bb18d8,
         arg0_m26e8d70bd4e47162 -> arg0_m26e8d70bd4e47162,
         arg1_mea2819618e456442 -> arg1_mebf1f8f418bb18d8.suggest(arg1_mea2819618e456442.toString())
      );
      return arg1_mebf1f8f418bb18d8.buildFuture();
   }

   default Collection<String> getCustomTabSugggestions() {
      return this.getOnlinePlayerNames();
   }

   Set<ResourceKey<Level>> levels();

   static CompletableFuture<Suggestions> suggest(Iterable<String> arg0_m0850e4b872d2e988, SuggestionsBuilder arg1_m0850e4b872d2e988) {
      String local2_1_m0850e4b872d2e988 = arg1_m0850e4b872d2e988.getRemaining().toLowerCase(Locale.ROOT);

      for (String local4_3_m0850e4b872d2e988 : arg0_m0850e4b872d2e988) {
         if (matchesSubStr(local2_1_m0850e4b872d2e988, local4_3_m0850e4b872d2e988.toLowerCase(Locale.ROOT))) {
            arg1_m0850e4b872d2e988.suggest(local4_3_m0850e4b872d2e988);
         }
      }

      return arg1_m0850e4b872d2e988.buildFuture();
   }

   static CompletableFuture<Suggestions> suggestResource(
      Stream<ResourceLocation> arg0_m0e4243f8d44ed3a2, SuggestionsBuilder arg1_m0e4243f8d44ed3a2, String arg2_m0e4243f8d44ed3a2
   ) {
      return suggestResource(arg0_m0e4243f8d44ed3a2::iterator, arg1_m0e4243f8d44ed3a2, arg2_m0e4243f8d44ed3a2);
   }

   enum ElementSuggestionType {
      TAGS,
      ELEMENTS,
      ALL;

      public boolean shouldSuggestTags() {
         return this == TAGS || this == ALL;
      }

      public boolean shouldSuggestElements() {
         return this == ELEMENTS || this == ALL;
      }
   }

   class TextCoordinates {
      public static final SharedSuggestionProvider.TextCoordinates DEFAULT_LOCAL = new SharedSuggestionProvider.TextCoordinates("^", "^", "^");
      public static final SharedSuggestionProvider.TextCoordinates DEFAULT_GLOBAL = new SharedSuggestionProvider.TextCoordinates("~", "~", "~");
      public final String x;
      public final String y;
      public final String z;

      public TextCoordinates(String var1, String var2, String var3) {
         this.x = var1;
         this.y = var2;
         this.z = var3;
      }
   }
}
