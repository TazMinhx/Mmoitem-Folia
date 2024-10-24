package net.Indyuce.mmoitems.stat.component;


public class IntegerComponent extends StatComponent implements Mergeable<IntegerComponent> {
    private int value;

    public IntegerComponent() {
    }

    @Override
    public void merge(IntegerComponent component) {
        value += component.value;
    }
}
