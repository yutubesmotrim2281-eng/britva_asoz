package net.minecraft.client.model.geom.builders;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PartDefinition {
   private final List<CubeDefinition> cubes;
   private final PartPose partPose;
   private final Map<String, PartDefinition> children = Maps.newHashMap();

   PartDefinition(List<CubeDefinition> arg0_m315fb0b3869b055d, PartPose arg1_m315fb0b3869b055d) {
      this.cubes = arg0_m315fb0b3869b055d;
      this.partPose = arg1_m315fb0b3869b055d;
   }

   public Set<Entry<String, PartDefinition>> getChildren() {
      return this.children.entrySet();
   }

   public PartDefinition addOrReplaceChild(String arg0_med66ad4bc2f96c18, CubeListBuilder arg1_med66ad4bc2f96c18, PartPose arg2_med66ad4bc2f96c18) {
      PartDefinition local4_1_med66ad4bc2f96c18 = new PartDefinition(arg1_med66ad4bc2f96c18.getCubes(), arg2_med66ad4bc2f96c18);
      return this.addOrReplaceChild(arg0_med66ad4bc2f96c18, local4_1_med66ad4bc2f96c18);
   }

   public ModelPart bake(int arg0_m2c99dc65d91c0899, int arg1_m2c99dc65d91c0899) {
      Object2ObjectArrayMap<String, ModelPart> local3_1_m2c99dc65d91c0899 = this.children
         .entrySet()
         .stream()
         .collect(
            Collectors.toMap(
               Entry::getKey,
               arg2_m7bfd440b33497a10 -> ((PartDefinition)arg2_m7bfd440b33497a10.getValue()).bake(arg0_m2c99dc65d91c0899, arg1_m2c99dc65d91c0899),
               (arg0_md89a28596f042c26, arg1_md89a28596f042c26) -> arg0_md89a28596f042c26,
               Object2ObjectArrayMap::new
            )
         );
      List<ModelPart.Cube> local4_2_m2c99dc65d91c0899 = this.cubes
         .stream()
         .map(arg2_mfe4c7e6ec342de20 -> arg2_mfe4c7e6ec342de20.bake(arg0_m2c99dc65d91c0899, arg1_m2c99dc65d91c0899))
         .toList();
      ModelPart local5_3_m2c99dc65d91c0899 = new ModelPart(local4_2_m2c99dc65d91c0899, local3_1_m2c99dc65d91c0899);
      local5_3_m2c99dc65d91c0899.setInitialPose(this.partPose);
      local5_3_m2c99dc65d91c0899.loadPose(this.partPose);
      return local5_3_m2c99dc65d91c0899;
   }

   public PartDefinition getChild(String arg0_mc53fa1cd70945a9c) {
      return this.children.get(arg0_mc53fa1cd70945a9c);
   }

   public PartDefinition clearChild(String arg0_m1368c3a97b849fde) {
      return this.addOrReplaceChild(arg0_m1368c3a97b849fde, CubeListBuilder.create(), PartPose.ZERO);
   }

   public PartDefinition addOrReplaceChild(String arg0_m10713214354959b7, PartDefinition arg1_m10713214354959b7) {
      PartDefinition local3_1_m10713214354959b7 = this.children.put(arg0_m10713214354959b7, arg1_m10713214354959b7);
      if (local3_1_m10713214354959b7 != null) {
         arg1_m10713214354959b7.children.putAll(local3_1_m10713214354959b7.children);
      }

      return arg1_m10713214354959b7;
   }

   public PartDefinition transformed(UnaryOperator<PartPose> arg0_me51923ba6e16d127) {
      PartDefinition local2_1_me51923ba6e16d127 = new PartDefinition(this.cubes, arg0_me51923ba6e16d127.apply(this.partPose));
      local2_1_me51923ba6e16d127.children.putAll(this.children);
      return local2_1_me51923ba6e16d127;
   }
}
