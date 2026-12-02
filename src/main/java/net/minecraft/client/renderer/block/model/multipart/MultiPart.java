package net.minecraft.client.renderer.block.model.multipart;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.block.model.MultiVariant;
import net.minecraft.client.renderer.block.model.UnbakedBlockStateModel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.MultiPartBakedModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MultiPart implements UnbakedBlockStateModel {
   private final List<MultiPart.InstantiatedSelector> selectors;

   @Override
   public void resolveDependencies(ResolvableModel.Resolver arg0_mba6b29dfb1f6c6e2) {
      this.selectors.forEach(arg1_m6ef12d9da756f244 -> arg1_m6ef12d9da756f244.variant.resolveDependencies(arg0_mba6b29dfb1f6c6e2));
   }

   @Override
   public BakedModel bake(ModelBaker arg0_mfb6d570c322e9509) {
      List<MultiPartBakedModel.Selector> local2_1_mfb6d570c322e9509 = new ArrayList<>(this.selectors.size());

      for (MultiPart.InstantiatedSelector local4_3_mfb6d570c322e9509 : this.selectors) {
         BakedModel local5_4_mfb6d570c322e9509 = local4_3_mfb6d570c322e9509.variant.bake(arg0_mfb6d570c322e9509);
         local2_1_mfb6d570c322e9509.add(new MultiPartBakedModel.Selector(local4_3_mfb6d570c322e9509.predicate, local5_4_mfb6d570c322e9509));
      }

      return new MultiPartBakedModel(local2_1_mfb6d570c322e9509);
   }

   MultiPart(List<MultiPart.InstantiatedSelector> arg0_mbd1eb2ce1214d6b4) {
      this.selectors = arg0_mbd1eb2ce1214d6b4;
   }

   @Override
   public Object visualEqualityGroup(BlockState arg0_mf06db91e824b1fca) {
      IntList local2_1_mf06db91e824b1fca = new IntArrayList();

      for (int local3_2_mf06db91e824b1fca = 0; local3_2_mf06db91e824b1fca < this.selectors.size(); local3_2_mf06db91e824b1fca++) {
         if (this.selectors.get(local3_2_mf06db91e824b1fca).predicate.test(arg0_mf06db91e824b1fca)) {
            local2_1_mf06db91e824b1fca.add(local3_2_mf06db91e824b1fca);
         }
      }

      @OnlyIn(Dist.CLIENT)
      record Key(MultiPart model, IntList selectors) {
      }

      return new Key(this, local2_1_mf06db91e824b1fca);
   }

   @OnlyIn(Dist.CLIENT)
   public record Definition(List<Selector> selectors) {
      public MultiPart instantiate(StateDefinition<Block, BlockState> var1) {
         java.util.List<net.minecraft.client.renderer.block.model.multipart.MultiPart.InstantiatedSelector> var2 = this.selectors.stream().map(var1x -> new MultiPart.InstantiatedSelector(var1x.getPredicate(var1), var1x.getVariant())).toList();
         return new MultiPart(var2);
      }

      public Set<MultiVariant> getMultiVariants() {
         return this.selectors.stream().map(Selector::getVariant).collect(Collectors.toSet());
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Deserializer implements JsonDeserializer<MultiPart.Definition> {
      private List<Selector> getSelectors(JsonDeserializationContext var1, JsonArray var2) {
         ArrayList var3 = new ArrayList();
         if (var2.isEmpty()) {
            throw new JsonSyntaxException("Empty selector array");
         }

         for (JsonElement var5 : var2) {
            var3.add((Selector)var1.deserialize(var5, Selector.class));
         }

         return var3;
      }

      public MultiPart.Definition deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
         return new MultiPart.Definition(this.getSelectors(var3, var1.getAsJsonArray()));
      }
   }

   @OnlyIn(Dist.CLIENT)
   record InstantiatedSelector(Predicate<BlockState> predicate, MultiVariant variant) {
   }
}
