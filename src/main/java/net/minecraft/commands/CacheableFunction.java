package net.minecraft.commands;

import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerFunctionManager;

public class CacheableFunction {
   public static final Codec<CacheableFunction> CODEC = ResourceLocation.CODEC.xmap(CacheableFunction::new, CacheableFunction::getId);
   private final ResourceLocation id;
   private boolean resolved;
   private Optional<CommandFunction<CommandSourceStack>> function = Optional.empty();

   @Override
   public boolean equals(Object var1) {
      return var1 == this ? true : var1 instanceof CacheableFunction var2 && this.getId().equals(var2.getId());
   }

   public ResourceLocation getId() {
      return this.id;
   }

   public CacheableFunction(ResourceLocation var1) {
      this.id = var1;
   }

   public Optional<CommandFunction<CommandSourceStack>> get(ServerFunctionManager var1) {
      if (!this.resolved) {
         this.function = var1.get(this.id);
         this.resolved = true;
      }

      return this.function;
   }
}
