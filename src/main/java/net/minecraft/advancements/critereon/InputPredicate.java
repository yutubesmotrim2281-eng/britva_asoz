package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.world.entity.player.Input;

public record InputPredicate(
   Optional<Boolean> forward,
   Optional<Boolean> backward,
   Optional<Boolean> left,
   Optional<Boolean> right,
   Optional<Boolean> jump,
   Optional<Boolean> sneak,
   Optional<Boolean> sprint
) {
   public static final Codec<InputPredicate> CODEC = RecordCodecBuilder.create(
      arg0_m7e2d1d47daf1c0ad -> arg0_m7e2d1d47daf1c0ad.group(
            Codec.BOOL.optionalFieldOf("forward").forGetter(InputPredicate::forward),
            Codec.BOOL.optionalFieldOf("backward").forGetter(InputPredicate::backward),
            Codec.BOOL.optionalFieldOf("left").forGetter(InputPredicate::left),
            Codec.BOOL.optionalFieldOf("right").forGetter(InputPredicate::right),
            Codec.BOOL.optionalFieldOf("jump").forGetter(InputPredicate::jump),
            Codec.BOOL.optionalFieldOf("sneak").forGetter(InputPredicate::sneak),
            Codec.BOOL.optionalFieldOf("sprint").forGetter(InputPredicate::sprint)
         )
         .apply(arg0_m7e2d1d47daf1c0ad, InputPredicate::new)
   );

   private boolean matches(Optional<Boolean> arg0_m5f5b1f3c7391dec0, boolean arg1_m5f5b1f3c7391dec0) {
      return arg0_m5f5b1f3c7391dec0.<Boolean>map(arg1_m8b6195a9c0922d40 -> arg1_m8b6195a9c0922d40 == arg1_m5f5b1f3c7391dec0).orElse(true);
   }

   public boolean matches(Input arg0_m2e0d9e84b3d99792) {
      return this.matches(this.forward, arg0_m2e0d9e84b3d99792.forward())
         && this.matches(this.backward, arg0_m2e0d9e84b3d99792.backward())
         && this.matches(this.left, arg0_m2e0d9e84b3d99792.left())
         && this.matches(this.right, arg0_m2e0d9e84b3d99792.right())
         && this.matches(this.jump, arg0_m2e0d9e84b3d99792.jump())
         && this.matches(this.sneak, arg0_m2e0d9e84b3d99792.shift())
         && this.matches(this.sprint, arg0_m2e0d9e84b3d99792.sprint());
   }
}
