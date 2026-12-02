package net.minecraft.commands.arguments;

import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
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
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

public class ResourceOrTagArgument<T> implements ArgumentType<ResourceOrTagArgument.Result<T>> {
   private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo:bar", "012", "#skeletons", "#minecraft:skeletons");
   private static final Dynamic2CommandExceptionType ERROR_UNKNOWN_TAG = new Dynamic2CommandExceptionType(
      (arg0_md7467a35465c1181, arg1_md7467a35465c1181) -> Component.translatableEscape(
         "argument.resource_tag.not_found", arg0_md7467a35465c1181, arg1_md7467a35465c1181
      )
   );
   private static final Dynamic3CommandExceptionType ERROR_INVALID_TAG_TYPE = new Dynamic3CommandExceptionType(
      (arg0_m98c5f4f0b9a37323, arg1_m98c5f4f0b9a37323, arg2_m98c5f4f0b9a37323) -> Component.translatableEscape(
         "argument.resource_tag.invalid_type", arg0_m98c5f4f0b9a37323, arg1_m98c5f4f0b9a37323, arg2_m98c5f4f0b9a37323
      )
   );
   private final HolderLookup<T> registryLookup;
   final ResourceKey<? extends Registry<T>> registryKey;

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> arg0_m7b6e5911d10129dc, SuggestionsBuilder arg1_m7b6e5911d10129dc) {
      SharedSuggestionProvider.suggestResource(this.registryLookup.listTagIds().map(TagKey::location), arg1_m7b6e5911d10129dc, "#");
      return SharedSuggestionProvider.suggestResource(this.registryLookup.listElementIds().map(ResourceKey::location), arg1_m7b6e5911d10129dc);
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public ResourceOrTagArgument.Result<T> parse(StringReader arg0_mc9fdd69e4d1d68d1) throws CommandSyntaxException {
      if (arg0_mc9fdd69e4d1d68d1.canRead() && arg0_mc9fdd69e4d1d68d1.peek() == '#') {
         int local2_1_mc9fdd69e4d1d68d1 = arg0_mc9fdd69e4d1d68d1.getCursor();

         try {
            arg0_mc9fdd69e4d1d68d1.skip();
            ResourceLocation local3_2_mc9fdd69e4d1d68d1 = ResourceLocation.read(arg0_mc9fdd69e4d1d68d1);
            TagKey<T> local4_3_mc9fdd69e4d1d68d1 = TagKey.create(this.registryKey, local3_2_mc9fdd69e4d1d68d1);
            HolderSet.Named<T> local5_4_mc9fdd69e4d1d68d1 = this.registryLookup
               .get(local4_3_mc9fdd69e4d1d68d1)
               .orElseThrow(() -> ERROR_UNKNOWN_TAG.createWithContext(arg0_mc9fdd69e4d1d68d1, local3_2_mc9fdd69e4d1d68d1, this.registryKey.location()));
            return new ResourceOrTagArgument.TagResult<>(local5_4_mc9fdd69e4d1d68d1);
         } catch (CommandSyntaxException local3_7_mc9fdd69e4d1d68d1) {
            arg0_mc9fdd69e4d1d68d1.setCursor(local2_1_mc9fdd69e4d1d68d1);
            throw local3_7_mc9fdd69e4d1d68d1;
         }
      } else {
         ResourceLocation local2_9_mc9fdd69e4d1d68d1 = ResourceLocation.read(arg0_mc9fdd69e4d1d68d1);
         ResourceKey<T> local3_10_mc9fdd69e4d1d68d1 = ResourceKey.create(this.registryKey, local2_9_mc9fdd69e4d1d68d1);
         Holder.Reference<T> local4_11_mc9fdd69e4d1d68d1 = this.registryLookup
            .get(local3_10_mc9fdd69e4d1d68d1)
            .orElseThrow(
               () -> ResourceArgument.ERROR_UNKNOWN_RESOURCE.createWithContext(arg0_mc9fdd69e4d1d68d1, local2_9_mc9fdd69e4d1d68d1, this.registryKey.location())
            );
         return new ResourceOrTagArgument.ResourceResult<>(local4_11_mc9fdd69e4d1d68d1);
      }
   }

   public static <T> ResourceOrTagArgument<T> resourceOrTag(
      CommandBuildContext arg0_mc76d4e8e6b937b22, ResourceKey<? extends Registry<T>> arg1_mc76d4e8e6b937b22
   ) {
      return new ResourceOrTagArgument<>(arg0_mc76d4e8e6b937b22, arg1_mc76d4e8e6b937b22);
   }

   public static <T> ResourceOrTagArgument.Result<T> getResourceOrTag(
      CommandContext<CommandSourceStack> arg0_m24ef0f75b6b0a38b, String arg1_m24ef0f75b6b0a38b, ResourceKey<Registry<T>> arg2_m24ef0f75b6b0a38b
   ) throws CommandSyntaxException {
      ResourceOrTagArgument.Result<?> local3_1_m24ef0f75b6b0a38b = arg0_m24ef0f75b6b0a38b.getArgument(
         arg1_m24ef0f75b6b0a38b, ResourceOrTagArgument.Result.class
      );
      Optional<ResourceOrTagArgument.Result<T>> local4_2_m24ef0f75b6b0a38b = local3_1_m24ef0f75b6b0a38b.cast(arg2_m24ef0f75b6b0a38b);
      return local4_2_m24ef0f75b6b0a38b.orElseThrow(
         () -> local3_1_m24ef0f75b6b0a38b.unwrap()
            .map(
               arg1_mb0b9ccec028db9a2 -> {
                  ResourceKey<?> local2_1_mb0b9ccec028db9a2 = arg1_mb0b9ccec028db9a2.key();
                  return ResourceArgument.ERROR_INVALID_RESOURCE_TYPE
                     .create(local2_1_mb0b9ccec028db9a2.location(), local2_1_mb0b9ccec028db9a2.registry(), arg2_m24ef0f75b6b0a38b.location());
               },
               arg1_mbb485aa8497ccb44 -> {
                  TagKey<?> local2_1_mbb485aa8497ccb44 = arg1_mbb485aa8497ccb44.key();
                  return ERROR_INVALID_TAG_TYPE.create(
                     local2_1_mbb485aa8497ccb44.location(), local2_1_mbb485aa8497ccb44.registry(), arg2_m24ef0f75b6b0a38b.location()
                  );
               }
            )
      );
   }

   public ResourceOrTagArgument(CommandBuildContext arg0_m59c1c2e3ee7162e1, ResourceKey<? extends Registry<T>> arg1_m59c1c2e3ee7162e1) {
      this.registryKey = arg1_m59c1c2e3ee7162e1;
      this.registryLookup = arg0_m59c1c2e3ee7162e1.lookupOrThrow(arg1_m59c1c2e3ee7162e1);
   }

   public static class Info<T> implements ArgumentTypeInfo<ResourceOrTagArgument<T>, ResourceOrTagArgument.Info<T>.Template> {
      public ResourceOrTagArgument.Info<T>.Template deserializeFromNetwork(FriendlyByteBuf var1) {
         return new ResourceOrTagArgument.Info.Template(var1.readRegistryKey());
      }

      public ResourceOrTagArgument.Info<T>.Template unpack(ResourceOrTagArgument<T> var1) {
         return new ResourceOrTagArgument.Info.Template(var1.registryKey);
      }

      public void serializeToJson(ResourceOrTagArgument.Info<T>.Template var1, JsonObject var2) {
         var2.addProperty("registry", var1.registryKey.location().toString());
      }

      public void serializeToNetwork(ResourceOrTagArgument.Info<T>.Template var1, FriendlyByteBuf var2) {
         var2.writeResourceKey(var1.registryKey);
      }

      public final class Template implements ArgumentTypeInfo.Template<ResourceOrTagArgument<T>> {
         final ResourceKey<? extends Registry<T>> registryKey;

         public ResourceOrTagArgument<T> instantiate(CommandBuildContext var1) {
            return new ResourceOrTagArgument<>(var1, this.registryKey);
         }

         Template(ResourceKey<? extends Registry<T>> var2) {
            this.registryKey = var2;
         }

         @Override
         public ArgumentTypeInfo<ResourceOrTagArgument<T>, ?> type() {
            return Info.this;
         }
      }
   }

   record ResourceResult<T>(Holder.Reference<T> value) implements ResourceOrTagArgument.Result<T> {
      public boolean test(Holder<T> var1) {
         return var1.equals(this.value);
      }

      @Override
      public <E> Optional<ResourceOrTagArgument.Result<E>> cast(ResourceKey<? extends Registry<E>> var1) {
         return this.value.key().isFor(var1) ? Optional.of((ResourceOrTagArgument.Result<E>)this) : Optional.empty();
      }

      @Override
      public Either<Holder.Reference<T>, HolderSet.Named<T>> unwrap() {
         return Either.left(this.value);
      }

      @Override
      public String asPrintable() {
         return this.value.key().location().toString();
      }
   }

   public interface Result<T> extends Predicate<Holder<T>> {
      <E> Optional<ResourceOrTagArgument.Result<E>> cast(ResourceKey<? extends Registry<E>> var1);

      Either<Holder.Reference<T>, HolderSet.Named<T>> unwrap();

      String asPrintable();
   }

   record TagResult<T>(HolderSet.Named<T> tag) implements ResourceOrTagArgument.Result<T> {
      @Override
      public String asPrintable() {
         return "#" + this.tag.key().location();
      }

      public boolean test(Holder<T> var1) {
         return this.tag.contains(var1);
      }

      @Override
      public Either<Holder.Reference<T>, HolderSet.Named<T>> unwrap() {
         return Either.right(this.tag);
      }

      @Override
      public <E> Optional<ResourceOrTagArgument.Result<E>> cast(ResourceKey<? extends Registry<E>> var1) {
         return this.tag.key().isFor(var1) ? Optional.of((ResourceOrTagArgument.Result<E>)this) : Optional.empty();
      }
   }
}
