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
    STANDARD,

    /**
     * Always save base item data stat history, even when it is empty. This is necessary
     * for options like enchants or item name, which are stats which can be modified by
     * the player in-game without notifying MMOItems. For instance:
     * - renaming an item through the anvil modifies its display name
     * - enchanting an item through the anvil/enchanting table modifies its enchants
     */
    VANILLA_EDITABLE,

    /**
     * No stat history whatsoever will be saved. This is useful for dynamic stats like
     * durability, item level or experience... Or even stats which could have stat history,
     * but don't, for sake of simplicity.
     */
    NONE;
}
