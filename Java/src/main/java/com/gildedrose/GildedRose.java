package com.gildedrose;

class GildedRose {
    private static final String AGED_BRIE = "Aged Brie";
    private static final String BACKSTAGE_PASSES = "Backstage passes to a TAFKAL80ETC concert";
    private static final String SULFURAS = "Sulfuras, Hand of Ragnaros";

    private static final int MIN_QUALITY = 0;
    private static final int MAX_QUALITY = 50;
    private static final int QUALITY_CHANGE = 1;
    private static final int SELL_IN_CHANGE = 1;

    private static final int BACKSTAGE_DOUBLE_BONUS_THRESHOLD = 11;
    private static final int BACKSTAGE_TRIPLE_BONUS_THRESHOLD = 6;

    final Item[] items;

    public GildedRose(Item[] items) {
        this.items = items;
    }

    public void updateQuality() {
        for (Item item : items) {
            updateItem(item);
        }
    }

    private void updateItem(Item item) {
        if (isSulfuras(item)) {
            return;
        }

        updateQualityBeforeSellByDate(item);
        item.sellIn = item.sellIn - SELL_IN_CHANGE;

        if (item.sellIn < 0) {
            updateQualityAfterSellByDate(item);
        }
    }

    private void updateQualityBeforeSellByDate(Item item) {
        if (isAgedBrie(item)) {
            increaseQuality(item);
        } else if (isBackstagePass(item)) {
            increaseQualityForBackstagePass(item);
        } else {
            decreaseQuality(item);
        }
    }

    private void increaseQualityForBackstagePass(Item item) {
        increaseQuality(item);

        if (item.sellIn < BACKSTAGE_DOUBLE_BONUS_THRESHOLD) {
            increaseQuality(item);
        }

        if (item.sellIn < BACKSTAGE_TRIPLE_BONUS_THRESHOLD) {
            increaseQuality(item);
        }
    }

    private void updateQualityAfterSellByDate(Item item) {
        if (isAgedBrie(item)) {
            increaseQuality(item);
        } else if (isBackstagePass(item)) {
            item.quality = MIN_QUALITY;
        } else {
            decreaseQuality(item);
        }
    }

    private static void increaseQuality(Item item) {
        if (item.quality < MAX_QUALITY) {
            item.quality = item.quality + QUALITY_CHANGE;
        }
    }

    private static void decreaseQuality(Item item) {
        if (item.quality > MIN_QUALITY) {
            item.quality = item.quality - QUALITY_CHANGE;
        }
    }

    private static boolean isAgedBrie(Item item) {
        return item.name.equals(AGED_BRIE);
    }

    private static boolean isBackstagePass(Item item) {
        return item.name.equals(BACKSTAGE_PASSES);
    }

    private static boolean isSulfuras(Item item) {
        return item.name.equals(SULFURAS);
    }
}
