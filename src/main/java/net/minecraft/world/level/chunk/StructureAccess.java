package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public interface StructureAccess {
   LongSet getReferencesForStructure(Structure var1);

   Map<Structure, LongSet> getAllReferences();

   void setStartForStructure(Structure var1, StructureStart var2);

   void addReferenceForStructure(Structure var1, long var2);

   void setAllReferences(Map<Structure, LongSet> var1);

   @Nullable
   StructureStart getStartForStructure(Structure var1);
}
