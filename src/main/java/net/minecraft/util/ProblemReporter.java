package net.minecraft.util;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.annotation.Nullable;

public interface ProblemReporter {
   void report(String var1);

   ProblemReporter forChild(String var1);

   class Collector implements ProblemReporter {
      private final Multimap<String, String> problems;
      private final Supplier<String> path;
      @Nullable
      private String pathCache;

      public Collector() {
         this(HashMultimap.create(), () -> "");
      }

      @Override
      public void report(String var1) {
         this.problems.put(this.getPath(), var1);
      }

      public Multimap<String, String> get() {
         return ImmutableMultimap.copyOf(this.problems);
      }

      @Override
      public ProblemReporter forChild(String var1) {
         return new ProblemReporter.Collector(this.problems, () -> this.getPath() + var1);
      }

      public Optional<String> getReport() {
         com.google.common.collect.Multimap<java.lang.String,java.lang.String> var1 = this.get();
         if (!var1.isEmpty()) {
            String var2 = var1.asMap()
               .entrySet()
               .stream()
               .map(var0 -> " at " + (String)var0.getKey() + ": " + String.join("; ", (Iterable<? extends CharSequence>)var0.getValue()))
               .collect(Collectors.joining("\n"));
            return Optional.of(var2);
         } else {
            return Optional.empty();
         }
      }

      private String getPath() {
         if (this.pathCache == null) {
            this.pathCache = this.path.get();
         }

         return this.pathCache;
      }

      private Collector(Multimap<String, String> var1, Supplier<String> var2) {
         this.problems = var1;
         this.path = var2;
      }
   }
}
