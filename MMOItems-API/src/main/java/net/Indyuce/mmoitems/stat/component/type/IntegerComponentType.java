package net.Indyuce.mmoitems.stat.component.type;

public class IntegerComponentType {

    /**
     * Are higher values of this component better or worse? Debuff stats
     * should set this to false, otherwise should be true by default for
     * most stats.
     */
    boolean moreIsBetter = true;

    /**
     * Should components be displayed using roman integer format.
     */
    boolean useRoman;
}
