package net.minecraft.commands.arguments;

import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.datafixers.util.Either;
import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

public class ResourceOrTagKeyArgument<T> implements ArgumentType<ResourceOrTagKeyArgument.Result<T>> {
   private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo:bar", "012", "#skeletons", "#minecraft:skeletons");
   final ResourceKey<? extends Registry<T>> registryKey;

   public static <T> ResourceOrTagKeyArgument.Result<T> getResourceOrTagKey(
      CommandContext<CommandSourceStack> arg0_m39ede37c9e915106,
      String arg1_m39ede37c9e915106,
      ResourceKey<Registry<T>> arg2_m39ede37c9e915106,
      DynamicCommandExceptionType arg3_m39ede37c9e915106
   ) throws CommandSyntaxException {
      ResourceOrTagKeyArgument.Result<?> local4_1_m39ede37c9e915106 = arg0_m39ede37c9e915106.getArgument(
         arg1_m39ede37c9e915106, ResourceOrTagKeyArgument.Result.class
      );
      Optional<ResourceOrTagKeyArgument.Result<T>> local5_2_m39ede37c9e915106 = local4_1_m39ede37c9e915106.cast(arg2_m39ede37c9e915106);
      return local5_2_m39ede37c9e915106.orElseThrow(() -> arg3_m39ede37c9e915106.create(local4_1_m39ede37c9e915106));
   }

   public static <T> ResourceOrTagKeyArgument<T> resourceOrTagKey(ResourceKey<? extends Registry<T>> arg0_mc5ffa4a77ebd8013) {
      return new ResourceOrTagKeyArgument<>(arg0_mc5ffa4a77ebd8013);
   }

   public ResourceOrTagKeyArgument(ResourceKey<? extends Registry<T>> arg0_mcd06e66bd9017226) {
      this.registryKey = arg0_mcd06e66bd9017226;
   }

   public ResourceOrTagKeyArgument.Result<T> parse(StringReader arg0_m02e3b1bc2fe4de91) throws CommandSyntaxException {
      if (arg0_m02e3b1bc2fe4de91.canRead() && arg0_m02e3b1bc2fe4de91.peek() == '#') {
         int local2_1_m02e3b1bc2fe4de91 = arg0_m02e3b1bc2fe4de91.getCursor();

         try {
            arg0_m02e3b1bc2fe4de91.skip();
            ResourceLocation local3_2_m02e3b1bc2fe4de91 = ResourceLocation.read(arg0_m02e3b1bc2fe4de91);
            return new ResourceOrTagKeyArgument.TagResult<>(TagKey.create(this.registryKey, local3_2_m02e3b1bc2fe4de91));
         } catch (CommandSyntaxException local3_5_m02e3b1bc2fe4de91) {
            arg0_m02e3b1bc2fe4de91.setCursor(local2_1_m02e3b1bc2fe4de91);
            throw local3_5_m02e3b1bc2fe4de91;
         }
      } else {
         ResourceLocation local2_7_m02e3b1bc2fe4de91 = ResourceLocation.read(arg0_m02e3b1bc2fe4de91);
         return new ResourceOrTagKeyArgument.ResourceResult<>(ResourceKey.create(this.registryKey, local2_7_m02e3b1bc2fe4de91));
      }
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> arg0_mbb96f4f0963ef58e, SuggestionsBuilder arg1_mbb96f4f0963ef58e) {
      return arg0_mbb96f4f0963ef58e.getSource() instanceof SharedSuggestionProvider local3_1_mbb96f4f0963ef58e
         ? local3_1_mbb96f4f0963ef58e.suggestRegistryElements(
            this.registryKey, SharedSuggestionProvider.ElementSuggestionType.ALL, arg1_mbb96f4f0963ef58e, arg0_mbb96f4f0963ef58e
         )
         : arg1_mbb96f4f0963ef58e.buildFuture();
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public static class Info<T> implements ArgumentTypeInfo<ResourceOrTagKeyArgument<T>, ResourceOrTagKeyArgument.Info<T>.Template> {
      public void serializeToNetwork(ResourceOrTagKeyArgument.Info<T>.Template var1, FriendlyByteBuf var2) {
         var2.writeResourceKey(var1.registryKey);
      }

      public void serializeToJson(ResourceOrTagKeyArgument.Info<T>.Template var1, JsonObject var2) {
         var2.addProperty("registry", var1.registryKey.location().toString());
      }

      public ResourceOrTagKeyArgument.Info<T>.Template unpack(ResourceOrTagKeyArgument<T> var1) {
         return new ResourceOrTagKeyArgument.Info.Template(var1.registryKey);
      }

      public ResourceOrTagKeyArgument.Info<T>.Template deserializeFromNetwork(FriendlyByteBuf var1) {
         return new ResourceOrTagKeyArgument.Info.Template(var1.readRegistryKey());
      }

      public final class Template implements ArgumentTypeInfo.Template<ResourceOrTagKeyArgument<T>> {
         final ResourceKey<? extends Registry<T>> registryKey;

         Template(ResourceKey<? extends Registry<T>> var2) {
            this.registryKey = var2;
         }

         public ResourceOrTagKeyArgument<T> instantiate(CommandBuildContext var1) {
            return new ResourceOrTagKeyArgument<>(this.registryKey);
         }

         @Override
         public ArgumentTypeInfo<ResourceOrTagKeyArgument<T>, ?> type() {
            return Info.this;
         }
      }
   }

   record ResourceResult<T>(ResourceKey<T> key) implements ResourceOrTagKeyArgument.Result<T> {
      public boolean test(Holder<T> var1) {
         return var1.is(this.key);
      }

      @Override
      public Either<ResourceKey<T>, TagKey<T>> unwrap() {
         return Either.left(this.key);
      }

      @Override
      public <E> Optional<ResourceOrTagKeyArgument.Result<E>> cast(ResourceKey<? extends Registry<E>> var1) {
         return this.key.<E>cast(var1).map(ResourceOrTagKeyArgument.ResourceResult::new);
      }

      @Override
      public String asPrintable() {
         return this.key.location().toString();
      }
   }

   public interface Result<T> extends Predicate<Holder<T>> {
      <E> Optional<ResourceOrTagKeyArgument.Result<E>> cast(ResourceKey<? extends Registry<E>> var1);

      Either<ResourceKey<T>, TagKey<T>> unwrap();

      String asPrintable();
   }

   record TagResult<T>(TagKey<T> key) implements ResourceOrTagKeyArgument.Result<T> {
      @Override
      public String asPrintable() {
         return "#" + this.key.location();
      }

      public boolean test(Holder<T> var1) {
         return var1.is(this.key);
      }

      @Override
      public Either<ResourceKey<T>, TagKey<T>> unwrap() {
         return Either.right(this.key);
      }

      @Override
      public <E> Optional<ResourceOrTagKeyArgument.Result<E>> cast(ResourceKey<? extends Registry<E>> var1) {
         return this.key.<E>cast(var1).map(ResourceOrTagKeyArgument.TagResult::new);
      }
   }
}
