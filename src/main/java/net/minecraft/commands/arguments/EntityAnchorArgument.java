package net.minecraft.commands.arguments;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class EntityAnchorArgument implements ArgumentType<EntityAnchorArgument.Anchor> {
   private static final Collection<String> EXAMPLES = Arrays.asList("eyes", "feet");
   private static final DynamicCommandExceptionType ERROR_INVALID = new DynamicCommandExceptionType(
      arg0_mb6dab3d6e4d6ed05 -> Component.translatableEscape("argument.anchor.invalid", arg0_mb6dab3d6e4d6ed05)
   );

   public EntityAnchorArgument.Anchor parse(StringReader arg0_ma38a0496413a9ef4) throws CommandSyntaxException {
      int local2_1_ma38a0496413a9ef4 = arg0_ma38a0496413a9ef4.getCursor();
      String local3_2_ma38a0496413a9ef4 = arg0_ma38a0496413a9ef4.readUnquotedString();
      EntityAnchorArgument.Anchor local4_3_ma38a0496413a9ef4 = EntityAnchorArgument.Anchor.getByName(local3_2_ma38a0496413a9ef4);
      if (local4_3_ma38a0496413a9ef4 == null) {
         arg0_ma38a0496413a9ef4.setCursor(local2_1_ma38a0496413a9ef4);
         throw ERROR_INVALID.createWithContext(arg0_ma38a0496413a9ef4, local3_2_ma38a0496413a9ef4);
      } else {
         return local4_3_ma38a0496413a9ef4;
      }
   }

   public static EntityAnchorArgument.Anchor getAnchor(CommandContext<CommandSourceStack> arg0_mc1d1ce42d13e39ae, String arg1_mc1d1ce42d13e39ae) {
      return arg0_mc1d1ce42d13e39ae.getArgument(arg1_mc1d1ce42d13e39ae, EntityAnchorArgument.Anchor.class);
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> arg0_m31331719c8119396, SuggestionsBuilder arg1_m31331719c8119396) {
      return SharedSuggestionProvider.suggest(EntityAnchorArgument.Anchor.BY_NAME.keySet(), arg1_m31331719c8119396);
   }

   public static EntityAnchorArgument anchor() {
      return new EntityAnchorArgument();
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public enum Anchor {
      FEET("feet", (var0, var1) -> var0),
      EYES("eyes", (var0, var1) -> new Vec3(var0.x, var0.y + var1.getEyeHeight(), var0.z));

      static final Map<String, EntityAnchorArgument.Anchor> BY_NAME = Util.make(Maps.newHashMap(), var0 -> {
         for (EntityAnchorArgument.Anchor var4 : values()) {
            var0.put(var4.name, var4);
         }
      });
      private final String name;
      private final BiFunction<Vec3, Entity, Vec3> transform;

      Anchor(String var3, BiFunction<Vec3, Entity, Vec3> var4) {
         this.name = var3;
         this.transform = var4;
      }

      @Nullable
      public static EntityAnchorArgument.Anchor getByName(String var0) {
         return BY_NAME.get(var0);
      }

      public Vec3 apply(Entity var1) {
         return this.transform.apply(var1.position(), var1);
      }

      public Vec3 apply(CommandSourceStack var1) {
         Entity var2 = var1.getEntity();
         return var2 == null ? var1.getPosition() : this.transform.apply(var1.getPosition(), var2);
      }
   }
}
