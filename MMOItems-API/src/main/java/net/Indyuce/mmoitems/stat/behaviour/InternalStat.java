package net.Indyuce.mmoitems.stat.behaviour;

import net.Indyuce.mmoitems.stat.data.random.RandomStatData;
import net.Indyuce.mmoitems.stat.data.type.StatData;

/**
 * Internal stats can be used to store specific item data and cannot be
 * edited in the item edition GUI since they only exist once the item is
 * physically generated.
 */
public interface InternalStat<R extends RandomStatData<S>, S extends StatData> {
}
