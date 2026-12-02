package net.minecraft.client.resources;

import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record PlayerSkin(
   ResourceLocation texture,
   @Nullable String textureUrl,
   @Nullable ResourceLocation capeTexture,
   @Nullable ResourceLocation elytraTexture,
   PlayerSkin.Model model,
   boolean secure
) {
   @OnlyIn(Dist.CLIENT)
   public enum Model {
      SLIM("slim"),
      WIDE("default");

      private final String id;

      Model(String arg2_m7b3f49620b2a1306) {
         this.id = arg2_m7b3f49620b2a1306;
      }

      public static PlayerSkin.Model byName(@Nullable String arg0_m17b391ef95140cfd) {
         if (arg0_m17b391ef95140cfd == null) {
            return WIDE;
         }

         return switch (arg0_m17b391ef95140cfd) {
            case "slim" -> SLIM;
            default -> WIDE;
         };
      }

      public String id() {
         return this.id;
      }
   }
}
