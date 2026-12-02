package net.minecraft.world.item.component;

import java.util.List;
import net.minecraft.server.network.Filterable;

public interface BookContent<T, C> {
   C withReplacedPages(List<Filterable<T>> var1);

   List<Filterable<T>> pages();
}
