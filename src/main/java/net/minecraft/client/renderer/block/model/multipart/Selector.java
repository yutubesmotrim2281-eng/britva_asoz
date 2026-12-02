package net.minecraft.client.renderer.block.model.multipart;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Streams;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.block.model.MultiVariant;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Selector {
   private final Condition condition;
   private final MultiVariant variant;

   public MultiVariant getVariant() {
      return this.variant;
   }

   public Predicate<BlockState> getPredicate(StateDefinition<Block, BlockState> var1) {
      return this.condition.getPredicate(var1);
   }

   public Selector(Condition var1, MultiVariant var2) {
      this.condition = var1;
      this.variant = var2;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Deserializer implements JsonDeserializer<Selector> {
      private Condition getSelector(JsonObject var1) {
         return var1.has("when") ? getCondition(GsonHelper.getAsJsonObject(var1, "when")) : Condition.TRUE;
      }

      private static Condition getKeyValueCondition(Entry<String, JsonElement> var0) {
         return new KeyValueCondition((String)var0.getKey(), ((JsonElement)var0.getValue()).getAsString());
      }

      public Selector deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
         JsonObject var4 = var1.getAsJsonObject();
         return new Selector(this.getSelector(var4), var3.deserialize(var4.get("apply"), MultiVariant.class));
      }

      @VisibleForTesting
      static Condition getCondition(JsonObject var0) {
         java.util.Set<java.util.Map.Entry<java.lang.String,com.google.gson.JsonElement>> var1 = var0.entrySet();
         if (var1.isEmpty()) {
            throw new JsonParseException("No elements found in selector");
         }

         if (var1.size() == 1) {
            if (var0.has("OR")) {
               java.util.List<net.minecraft.client.renderer.block.model.multipart.Condition> var3 = Streams.stream(GsonHelper.getAsJsonArray(var0, "OR"))
                  .map(var0x -> getCondition(var0x.getAsJsonObject()))
                  .collect(Collectors.toList());
               return new OrCondition(var3);
            } else if (var0.has("AND")) {
               java.util.List<net.minecraft.client.renderer.block.model.multipart.Condition> var2 = Streams.stream(GsonHelper.getAsJsonArray(var0, "AND"))
                  .map(var0x -> getCondition(var0x.getAsJsonObject()))
                  .collect(Collectors.toList());
               return new AndCondition(var2);
            } else {
               return getKeyValueCondition((Entry<String, JsonElement>)var1.iterator().next());
            }
         } else {
            return new AndCondition(var1.stream().map(Selector.Deserializer::getKeyValueCondition).collect(Collectors.toList()));
         }
      }
   }
}
