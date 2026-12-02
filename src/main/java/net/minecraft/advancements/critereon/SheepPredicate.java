package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;

public record SheepPredicate(Optional<Boolean> sheared, Optional<DyeColor> color) implements EntitySubPredicate {
   public static final MapCodec<SheepPredicate> CODEC = RecordCodecBuilder.mapCodec(
      var0 -> var0.group(
            Codec.BOOL.optionalFieldOf("sheared").forGetter(SheepPredicate::sheared), DyeColor.CODEC.optionalFieldOf("color").forGetter(SheepPredicate::color)
         )
         .apply(var0, SheepPredicate::new)
   );

   @Override
   public MapCodec<SheepPredicate> codec() {
      return EntitySubPredicates.SHEEP;
   }

   public static SheepPredicate hasWool(DyeColor var0) {
      return new SheepPredicate(Optional.of(false), Optional.of(var0));
   }

   @Override
   public boolean matches(Entity var1, ServerLevel var2, @Nullable Vec3 var3) {
      if (!(var1 instanceof Sheep var4)) {
         return false;
      } else {
         return this.sheared.isPresent() && var4.isSheared() != this.sheared.get() ? false : !this.color.isPresent() || var4.getColor() == this.color.get();
      }
   }
}
