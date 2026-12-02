package net.minecraft.world.level.storage.loot;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.context.ContextKey;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;

public class LootParams {
   private final ServerLevel level;
   private final ContextMap params;
   private final Map<ResourceLocation, LootParams.DynamicDrop> dynamicDrops;
   private final float luck;

   public float getLuck() {
      return this.luck;
   }

   public LootParams(
      ServerLevel arg0_mfa1bfef82b7be730,
      ContextMap arg1_mfa1bfef82b7be730,
      Map<ResourceLocation, LootParams.DynamicDrop> arg2_mfa1bfef82b7be730,
      float arg3_mfa1bfef82b7be730
   ) {
      this.level = arg0_mfa1bfef82b7be730;
      this.params = arg1_mfa1bfef82b7be730;
      this.dynamicDrops = arg2_mfa1bfef82b7be730;
      this.luck = arg3_mfa1bfef82b7be730;
   }

   public ContextMap contextMap() {
      return this.params;
   }

   public void addDynamicDrops(ResourceLocation arg0_m27ab94d3eedc2ccf, Consumer<ItemStack> arg1_m27ab94d3eedc2ccf) {
      LootParams.DynamicDrop local3_1_m27ab94d3eedc2ccf = this.dynamicDrops.get(arg0_m27ab94d3eedc2ccf);
      if (local3_1_m27ab94d3eedc2ccf != null) {
         local3_1_m27ab94d3eedc2ccf.add(arg1_m27ab94d3eedc2ccf);
      }
   }

   public ServerLevel getLevel() {
      return this.level;
   }

   public static class Builder {
      private final ServerLevel level;
      private final ContextMap.Builder params = new ContextMap.Builder();
      private final Map<ResourceLocation, LootParams.DynamicDrop> dynamicDrops = Maps.newHashMap();
      private float luck;

      public LootParams.Builder withLuck(float arg0_m0ec519eeaeb1e3b4) {
         this.luck = arg0_m0ec519eeaeb1e3b4;
         return this;
      }

      public LootParams.Builder withDynamicDrop(ResourceLocation arg0_m5ac95cedd8eb8899, LootParams.DynamicDrop arg1_m5ac95cedd8eb8899) {
         LootParams.DynamicDrop local3_1_m5ac95cedd8eb8899 = this.dynamicDrops.put(arg0_m5ac95cedd8eb8899, arg1_m5ac95cedd8eb8899);
         if (local3_1_m5ac95cedd8eb8899 != null) {
            throw new IllegalStateException("Duplicated dynamic drop '" + this.dynamicDrops + "'");
         } else {
            return this;
         }
      }

      public ServerLevel getLevel() {
         return this.level;
      }

      public LootParams create(ContextKeySet arg0_m9a6727b26003153b) {
         ContextMap local2_1_m9a6727b26003153b = this.params.create(arg0_m9a6727b26003153b);
         return new LootParams(this.level, local2_1_m9a6727b26003153b, this.dynamicDrops, this.luck);
      }

      public <T> T getParameter(ContextKey<T> arg0_m63b26be5ca1b23ae) {
         return this.params.getParameter(arg0_m63b26be5ca1b23ae);
      }

      public Builder(ServerLevel arg0_m8b9bb1bf85f65c43) {
         this.level = arg0_m8b9bb1bf85f65c43;
      }

      @Nullable
      public <T> T getOptionalParameter(ContextKey<T> arg0_m98b6924f91ba7f8a) {
         return this.params.getOptionalParameter(arg0_m98b6924f91ba7f8a);
      }

      public <T> LootParams.Builder withParameter(ContextKey<T> arg0_m1cb6a3de5a1139bf, T arg1_m1cb6a3de5a1139bf) {
         this.params.withParameter(arg0_m1cb6a3de5a1139bf, arg1_m1cb6a3de5a1139bf);
         return this;
      }

      public <T> LootParams.Builder withOptionalParameter(ContextKey<T> arg0_mebee4f60c3bc63a0, @Nullable T arg1_mebee4f60c3bc63a0) {
         this.params.withOptionalParameter(arg0_mebee4f60c3bc63a0, arg1_mebee4f60c3bc63a0);
         return this;
      }
   }

   @FunctionalInterface
   public interface DynamicDrop {
      void add(Consumer<ItemStack> var1);
   }
}
