package net.Indyuce.mmoitems.stat.history;

/**
 * TODO sortof supposed to decide how stat history behaves. some internal stats are meant to have no stat history at
 * all, like "Item Level" or "Current Item Durability" or anything related to item progression.
 * <p>
 * in MI7, the problem is no longer stats being non-Mergeable, all stats since all component types are mergeable.
 * problem is, do we really want to save stat history for a certain stat?
 */
public enum HistoryPolicy {

    /**
     * Any stat managed by MMOItems has a classic
     */
    CLASSIC,

    /**
     * No stat history at all
     */
    NONE,


}
