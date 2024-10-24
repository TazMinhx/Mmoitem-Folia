package net.Indyuce.mmoitems.stat.component;

import io.lumine.mythic.lib.util.annotation.NotUsed;

public interface Mergeable<T extends StatComponent> {

    public void merge(T t);
}
