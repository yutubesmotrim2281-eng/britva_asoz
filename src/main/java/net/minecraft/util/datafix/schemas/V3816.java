package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V3816 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mbc932925ef98c4d3) {
      Map<String, Supplier<TypeTemplate>> local2_1_mbc932925ef98c4d3 = super.registerEntities(arg0_mbc932925ef98c4d3);
      arg0_mbc932925ef98c4d3.register(local2_1_mbc932925ef98c4d3, "minecraft:bogged", () -> V100.equipment(arg0_mbc932925ef98c4d3));
      return local2_1_mbc932925ef98c4d3;
   }

   public V3816(int arg0_md3ddac1920163950, Schema arg1_md3ddac1920163950) {
      super(arg0_md3ddac1920163950, arg1_md3ddac1920163950);
   }
}
