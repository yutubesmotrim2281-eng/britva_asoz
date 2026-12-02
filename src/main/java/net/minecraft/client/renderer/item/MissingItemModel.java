package net.minecraft.client.renderer.item;

import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MissingItemModel implements ItemModel {
   private final BakedModel model;

   @Override
   public void update(
      ItemStackRenderState arg0_mf67168f42c752e5a,
      ItemStack arg1_mf67168f42c752e5a,
      ItemModelResolver arg2_mf67168f42c752e5a,
      ItemDisplayContext arg3_mf67168f42c752e5a,
      @Nullable ClientLevel arg4_mf67168f42c752e5a,
      @Nullable LivingEntity arg5_mf67168f42c752e5a,
      int arg6_mf67168f42c752e5a
   ) {
      arg0_mf67168f42c752e5a.newLayer().setupBlockModel(this.model, Sheets.cutoutBlockSheet());
   }

   public MissingItemModel(BakedModel arg0_m29f607b14b818ceb) {
      this.model = arg0_m29f607b14b818ceb;
   }
}
