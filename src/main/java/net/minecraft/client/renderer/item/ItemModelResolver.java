package net.minecraft.client.renderer.item;

import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ItemModelResolver {
   private final Function<ResourceLocation, ItemModel> modelGetter;
   private final Function<ResourceLocation, ClientItem.Properties> clientProperties;

   public void updateForNonLiving(
      ItemStackRenderState arg0_m2e53d37268fe6b44, ItemStack arg1_m2e53d37268fe6b44, ItemDisplayContext arg2_m2e53d37268fe6b44, Entity arg3_m2e53d37268fe6b44
   ) {
      this.updateForTopItem(
         arg0_m2e53d37268fe6b44, arg1_m2e53d37268fe6b44, arg2_m2e53d37268fe6b44, false, arg3_m2e53d37268fe6b44.level(), null, arg3_m2e53d37268fe6b44.getId()
      );
   }

   public ItemModelResolver(ModelManager arg0_m9e9f85308512576d) {
      this.modelGetter = arg0_m9e9f85308512576d::getItemModel;
      this.clientProperties = arg0_m9e9f85308512576d::getItemProperties;
   }

   public void appendItemLayers(
      ItemStackRenderState arg0_m5f0907d83dd80e24,
      ItemStack arg1_m5f0907d83dd80e24,
      ItemDisplayContext arg2_m5f0907d83dd80e24,
      @Nullable Level arg3_m5f0907d83dd80e24,
      @Nullable LivingEntity arg4_m5f0907d83dd80e24,
      int arg5_m5f0907d83dd80e24
   ) {
      fixupSkullProfile(arg1_m5f0907d83dd80e24);
      ResourceLocation local7_1_m5f0907d83dd80e24 = arg1_m5f0907d83dd80e24.get(DataComponents.ITEM_MODEL);
      if (local7_1_m5f0907d83dd80e24 != null) {
         this.modelGetter
            .apply(local7_1_m5f0907d83dd80e24)
            .update(
               arg0_m5f0907d83dd80e24,
               arg1_m5f0907d83dd80e24,
               this,
               arg2_m5f0907d83dd80e24,
               arg3_m5f0907d83dd80e24 instanceof ClientLevel local8_2_m5f0907d83dd80e24 ? local8_2_m5f0907d83dd80e24 : null,
               arg4_m5f0907d83dd80e24,
               arg5_m5f0907d83dd80e24
            );
      }
   }

   public void updateForTopItem(
      ItemStackRenderState arg0_m4fdd1f731a30011a,
      ItemStack arg1_m4fdd1f731a30011a,
      ItemDisplayContext arg2_m4fdd1f731a30011a,
      boolean arg3_m4fdd1f731a30011a,
      @Nullable Level arg4_m4fdd1f731a30011a,
      @Nullable LivingEntity arg5_m4fdd1f731a30011a,
      int arg6_m4fdd1f731a30011a
   ) {
      arg0_m4fdd1f731a30011a.clear();
      if (!arg1_m4fdd1f731a30011a.isEmpty()) {
         arg0_m4fdd1f731a30011a.displayContext = arg2_m4fdd1f731a30011a;
         arg0_m4fdd1f731a30011a.isLeftHand = arg3_m4fdd1f731a30011a;
         this.appendItemLayers(
            arg0_m4fdd1f731a30011a, arg1_m4fdd1f731a30011a, arg2_m4fdd1f731a30011a, arg4_m4fdd1f731a30011a, arg5_m4fdd1f731a30011a, arg6_m4fdd1f731a30011a
         );
      }
   }

   public boolean shouldPlaySwapAnimation(ItemStack arg0_m97a144d8a5b10d29) {
      ResourceLocation local2_1_m97a144d8a5b10d29 = arg0_m97a144d8a5b10d29.get(DataComponents.ITEM_MODEL);
      return local2_1_m97a144d8a5b10d29 == null ? true : this.clientProperties.apply(local2_1_m97a144d8a5b10d29).handAnimationOnSwap();
   }

   private static void fixupSkullProfile(ItemStack arg0_m3ea1609a3b5f94f3) {
      if (arg0_m3ea1609a3b5f94f3.getItem() instanceof BlockItem local1_1_m3ea1609a3b5f94f3
         && local1_1_m3ea1609a3b5f94f3.getBlock() instanceof AbstractSkullBlock) {
         ResolvableProfile local2_2_m3ea1609a3b5f94f3 = arg0_m3ea1609a3b5f94f3.get(DataComponents.PROFILE);
         if (local2_2_m3ea1609a3b5f94f3 != null && !local2_2_m3ea1609a3b5f94f3.isResolved()) {
            arg0_m3ea1609a3b5f94f3.remove(DataComponents.PROFILE);
            local2_2_m3ea1609a3b5f94f3.resolve()
               .thenAcceptAsync(arg1_mb87c21c729e730b9 -> arg0_m3ea1609a3b5f94f3.set(DataComponents.PROFILE, arg1_mb87c21c729e730b9), Minecraft.getInstance());
         }
      }
   }

   public void updateForLiving(
      ItemStackRenderState arg0_m7c7098ecf022aa5b,
      ItemStack arg1_m7c7098ecf022aa5b,
      ItemDisplayContext arg2_m7c7098ecf022aa5b,
      boolean arg3_m7c7098ecf022aa5b,
      LivingEntity arg4_m7c7098ecf022aa5b
   ) {
      this.updateForTopItem(
         arg0_m7c7098ecf022aa5b,
         arg1_m7c7098ecf022aa5b,
         arg2_m7c7098ecf022aa5b,
         arg3_m7c7098ecf022aa5b,
         arg4_m7c7098ecf022aa5b.level(),
         arg4_m7c7098ecf022aa5b,
         arg4_m7c7098ecf022aa5b.getId() + arg2_m7c7098ecf022aa5b.ordinal()
      );
   }
}
