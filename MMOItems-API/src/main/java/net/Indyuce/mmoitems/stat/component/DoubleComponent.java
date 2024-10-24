package net.Indyuce.mmoitems.stat.component;


public class DoubleComponent extends StatComponent implements Mergeable<DoubleComponent> {
    private double value;

    public DoubleComponent() {
    }

    @Override
    public void merge(DoubleComponent component) {
        value += component.value;
    }
}
