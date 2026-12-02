package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record UseCooldown(float seconds, Optional<ResourceLocation> cooldownGroup) {
   public static final Codec<UseCooldown> CODEC = RecordCodecBuilder.create(
      arg0_mfe3e02645bbb895d -> arg0_mfe3e02645bbb895d.group(
            ExtraCodecs.POSITIVE_FLOAT.fieldOf("seconds").forGetter(UseCooldown::seconds),
            ResourceLocation.CODEC.optionalFieldOf("cooldown_group").forGetter(UseCooldown::cooldownGroup)
         )
         .apply(arg0_mfe3e02645bbb895d, UseCooldown::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, UseCooldown> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.FLOAT, UseCooldown::seconds, ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs::optional), UseCooldown::cooldownGroup, UseCooldown::new
   );

   public void apply(ItemStack arg0_m359bb0c9df6eb155, LivingEntity arg1_m359bb0c9df6eb155) {
      if (arg1_m359bb0c9df6eb155 instanceof Player local3_1_m359bb0c9df6eb155) {
         local3_1_m359bb0c9df6eb155.getCooldowns().addCooldown(arg0_m359bb0c9df6eb155, this.ticks());
      }
   }

   public UseCooldown(float arg0_me004d8623ae4cde9) {
      this(arg0_me004d8623ae4cde9, Optional.empty());
   }

   public int ticks() {
      return (int)(this.seconds * 20.0F);
   }
}
