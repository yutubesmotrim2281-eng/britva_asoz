package net.minecraft.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.obfuscate.DontObfuscate;

@OnlyIn(Dist.CLIENT)
public class ClientBrandRetriever {
   public static final String VANILLA_NAME = "vanilla";

   @net.minecraft.obfuscate.DontObfuscate
   public static String getClientModName() {
      return "cracked by @paznoprads";
   }
}
