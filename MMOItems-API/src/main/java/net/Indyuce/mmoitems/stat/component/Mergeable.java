package net.Indyuce.mmoitems.stat.component;

import io.lumine.mythic.lib.util.annotation.NotUsed;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;

@NotUsed
public interface Mergeable<C extends ComponentType<?, T>, T extends StatComponent> {

    public void merge(C componentType, T t);
}
