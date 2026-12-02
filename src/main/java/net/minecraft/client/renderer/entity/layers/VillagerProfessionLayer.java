package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.io.IOException;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.VillagerLikeModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.VillagerDataHolderRenderState;
import net.minecraft.client.resources.metadata.animation.VillagerMetadataSection;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VillagerProfessionLayer<S extends LivingEntityRenderState & VillagerDataHolderRenderState, M extends EntityModel<S> & VillagerLikeModel>
   extends RenderLayer<S, M> {
   private static final Int2ObjectMap<ResourceLocation> LEVEL_LOCATIONS = Util.make(new Int2ObjectOpenHashMap<>(), arg0_m4db0241ddb94d037 -> {
      arg0_m4db0241ddb94d037.put(1, ResourceLocation.withDefaultNamespace("stone"));
      arg0_m4db0241ddb94d037.put(2, ResourceLocation.withDefaultNamespace("iron"));
      arg0_m4db0241ddb94d037.put(3, ResourceLocation.withDefaultNamespace("gold"));
      arg0_m4db0241ddb94d037.put(4, ResourceLocation.withDefaultNamespace("emerald"));
      arg0_m4db0241ddb94d037.put(5, ResourceLocation.withDefaultNamespace("diamond"));
   });
   private final Object2ObjectMap<VillagerType, VillagerMetadataSection.Hat> typeHatCache = new Object2ObjectOpenHashMap<>();
   private final Object2ObjectMap<VillagerProfession, VillagerMetadataSection.Hat> professionHatCache = new Object2ObjectOpenHashMap<>();
   private final ResourceManager resourceManager;
   private final String path;

   private ResourceLocation getResourceLocation(String arg0_mf4b1133c61344674, ResourceLocation arg1_mf4b1133c61344674) {
      return arg1_mf4b1133c61344674.withPath(
         arg1_me627d560efd5d8ae -> "textures/entity/" + this.path + "/" + arg0_mf4b1133c61344674 + "/" + arg1_me627d560efd5d8ae + ".png"
      );
   }

   public <K> VillagerMetadataSection.Hat getHatData(
      Object2ObjectMap<K, VillagerMetadataSection.Hat> arg0_mefe69ad2596ffef7,
      String arg1_mefe69ad2596ffef7,
      DefaultedRegistry<K> arg2_mefe69ad2596ffef7,
      K arg3_mefe69ad2596ffef7
   ) {
      return arg0_mefe69ad2596ffef7.computeIfAbsent(
         arg3_mefe69ad2596ffef7,
         arg3_mae252207b168ad44 -> this.resourceManager
            .getResource(this.getResourceLocation(arg1_mefe69ad2596ffef7, arg2_mefe69ad2596ffef7.getKey(arg3_mefe69ad2596ffef7)))
            .flatMap(arg0_m485490b071d45c32 -> {
               try {
                  return arg0_m485490b071d45c32.metadata().getSection(VillagerMetadataSection.TYPE).map(VillagerMetadataSection::hat);
               } catch (IOException local1_3_m485490b071d45c32) {
                  return Optional.empty();
               }
            })
            .orElse(VillagerMetadataSection.Hat.NONE)
      );
   }

   public VillagerProfessionLayer(RenderLayerParent<S, M> arg0_m636bd98baeda1e6a, ResourceManager arg1_m636bd98baeda1e6a, String arg2_m636bd98baeda1e6a) {
      super(arg0_m636bd98baeda1e6a);
      this.resourceManager = arg1_m636bd98baeda1e6a;
      this.path = arg2_m636bd98baeda1e6a;
   }

   public void render(
      PoseStack arg0_m809322ab4c3371af,
      MultiBufferSource arg1_m809322ab4c3371af,
      int arg2_m809322ab4c3371af,
      S arg3_m809322ab4c3371af,
      float arg4_m809322ab4c3371af,
      float arg5_m809322ab4c3371af
   ) {
      if (!arg3_m809322ab4c3371af.isInvisible) {
         VillagerData local7_1_m809322ab4c3371af = arg3_m809322ab4c3371af.getVillagerData();
         VillagerType local8_2_m809322ab4c3371af = local7_1_m809322ab4c3371af.getType();
         VillagerProfession local9_3_m809322ab4c3371af = local7_1_m809322ab4c3371af.getProfession();
         VillagerMetadataSection.Hat local10_4_m809322ab4c3371af = this.getHatData(
            this.typeHatCache, "type", BuiltInRegistries.VILLAGER_TYPE, local8_2_m809322ab4c3371af
         );
         VillagerMetadataSection.Hat local11_5_m809322ab4c3371af = this.getHatData(
            this.professionHatCache, "profession", BuiltInRegistries.VILLAGER_PROFESSION, local9_3_m809322ab4c3371af
         );
         M local12_6_m809322ab4c3371af = this.getParentModel();
         local12_6_m809322ab4c3371af.hatVisible(
            local11_5_m809322ab4c3371af == VillagerMetadataSection.Hat.NONE
               || local11_5_m809322ab4c3371af == VillagerMetadataSection.Hat.PARTIAL && local10_4_m809322ab4c3371af != VillagerMetadataSection.Hat.FULL
         );
         ResourceLocation local13_10_m809322ab4c3371af = this.getResourceLocation("type", BuiltInRegistries.VILLAGER_TYPE.getKey(local8_2_m809322ab4c3371af));
         renderColoredCutoutModel(
            local12_6_m809322ab4c3371af,
            local13_10_m809322ab4c3371af,
            arg0_m809322ab4c3371af,
            arg1_m809322ab4c3371af,
            arg2_m809322ab4c3371af,
            arg3_m809322ab4c3371af,
            -1
         );
         local12_6_m809322ab4c3371af.hatVisible(true);
         if (local9_3_m809322ab4c3371af != VillagerProfession.NONE && !arg3_m809322ab4c3371af.isBaby) {
            ResourceLocation local14_11_m809322ab4c3371af = this.getResourceLocation(
               "profession", BuiltInRegistries.VILLAGER_PROFESSION.getKey(local9_3_m809322ab4c3371af)
            );
            renderColoredCutoutModel(
               local12_6_m809322ab4c3371af,
               local14_11_m809322ab4c3371af,
               arg0_m809322ab4c3371af,
               arg1_m809322ab4c3371af,
               arg2_m809322ab4c3371af,
               arg3_m809322ab4c3371af,
               -1
            );
            if (local9_3_m809322ab4c3371af != VillagerProfession.NITWIT) {
               ResourceLocation local15_12_m809322ab4c3371af = this.getResourceLocation(
                  "profession_level", LEVEL_LOCATIONS.get(Mth.clamp(local7_1_m809322ab4c3371af.getLevel(), 1, LEVEL_LOCATIONS.size()))
               );
               renderColoredCutoutModel(
                  local12_6_m809322ab4c3371af,
                  local15_12_m809322ab4c3371af,
                  arg0_m809322ab4c3371af,
                  arg1_m809322ab4c3371af,
                  arg2_m809322ab4c3371af,
                  arg3_m809322ab4c3371af,
                  -1
               );
            }
         }
      }
   }
}
