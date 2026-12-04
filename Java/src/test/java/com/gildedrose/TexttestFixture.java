package com.gildedrose;

public class TexttestFixture {
    private static final int DEFAULT_DAYS = 2;
    private static final String HEADER = "OMGHAI!";

    public static void main(String[] args) {
        int days = DEFAULT_DAYS;
        if (args.length > 0) {
            days = Integer.parseInt(args[0]) + 1;
        }

        System.out.print(renderOutput(days));
    }

    static String renderOutput(int days) {
        StringBuilder output = new StringBuilder();
        output.append(HEADER).append(System.lineSeparator());

        Item[] items = createItems();
        GildedRose app = new GildedRose(items);

        for (int i = 0; i < days; i++) {
            output.append("-------- day ").append(i).append(" --------").append(System.lineSeparator());
            output.append("name, sellIn, quality").append(System.lineSeparator());
            for (Item item : items) {
                output.append(item).append(System.lineSeparator());
            }
            output.append(System.lineSeparator());
            app.updateQuality();
        }

        return output.toString();
    }

    private static Item[] createItems() {
        return new Item[] {
                new Item("+5 Dexterity Vest", 10, 20),
                new Item("Aged Brie", 2, 0),
                new Item("Elixir of the Mongoose", 5, 7),
                new Item("Sulfuras, Hand of Ragnaros", 0, 80),
                new Item("Sulfuras, Hand of Ragnaros", -1, 80),
                new Item("Backstage passes to a TAFKAL80ETC concert", 15, 20),
                new Item("Backstage passes to a TAFKAL80ETC concert", 10, 49),
                new Item("Backstage passes to a TAFKAL80ETC concert", 5, 49),
                new Item("Conjured Mana Cake", 3, 6)
        };
    }
}
