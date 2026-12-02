package net.minecraft.nbt.visitors;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.TagType;

public record FieldTree(int depth, Map<String, TagType<?>> selectedFields, Map<String, FieldTree> fieldsToRecurse) {
   public static FieldTree createRoot() {
      return new FieldTree(1);
   }

   public boolean isSelected(TagType<?> arg0_mcfd9c2609798a007, String arg1_mcfd9c2609798a007) {
      return arg0_mcfd9c2609798a007.equals(this.selectedFields().get(arg1_mcfd9c2609798a007));
   }

   public void addEntry(FieldSelector arg0_m7185870c221f7009) {
      if (this.depth <= arg0_m7185870c221f7009.path().size()) {
         this.fieldsToRecurse
            .computeIfAbsent(arg0_m7185870c221f7009.path().get(this.depth - 1), arg0_m64bdd79fdc156f41 -> new FieldTree(this.depth + 1))
            .addEntry(arg0_m7185870c221f7009);
      } else {
         this.selectedFields.put(arg0_m7185870c221f7009.name(), arg0_m7185870c221f7009.type());
      }
   }

   private FieldTree(int arg0_mc039e04655f51cf8) {
      this(arg0_mc039e04655f51cf8, new HashMap<>(), new HashMap<>());
   }
}
