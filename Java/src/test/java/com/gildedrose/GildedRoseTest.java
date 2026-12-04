package com.gildedrose;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class GildedRoseTest {

    private static final String AGED_BRIE = "Aged Brie";
    private static final String SULFURAS = "Sulfuras, Hand of Ragnaros";
    private static final String BACKSTAGE_PASSES = "Backstage passes to a TAFKAL80ETC concert";
    private static final String NORMAL_ITEM = "+5 Dexterity Vest";
    private static final String CONJURED_ITEM = "Conjured Mana Cake";

    private static Item itemAfterUpdates(String name, int sellIn, int quality, int days) {
        Item item = new Item(name, sellIn, quality);
        GildedRose gildedRose = new GildedRose(new Item[] { item });
        for (int day = 0; day < days; day++) {
            gildedRose.updateQuality();
        }
        return item;
    }

    private static void assertItem(Item item, String expectedName, int expectedSellIn, int expectedQuality) {
        assertEquals(expectedName, item.name);
        assertEquals(expectedSellIn, item.sellIn);
        assertEquals(expectedQuality, item.quality);
    }

    @Nested
    class NormalItems {

        @Test
        void loseOneQualityPerDayBeforeTheSellByDate() {
            Item item = itemAfterUpdates(NORMAL_ITEM, 10, 20, 1);

            assertItem(item, NORMAL_ITEM, 9, 19);
        }

        @Test
        void loseTwoQualityPerDayOnTheExpiryDay() {
            Item item = itemAfterUpdates(NORMAL_ITEM, 0, 10, 1);

            assertItem(item, NORMAL_ITEM, -1, 8);
        }

        @Test
        void loseTwoQualityPerDayAfterTheSellByDate() {
            Item item = itemAfterUpdates(NORMAL_ITEM, -2, 10, 1);

            assertItem(item, NORMAL_ITEM, -3, 8);
        }

        @Test
        void degradeAcrossSeveralDaysIncludingTheSellByDate() {
            Item item = itemAfterUpdates(NORMAL_ITEM, 2, 10, 4);

            assertItem(item, NORMAL_ITEM, -2, 4);
        }

        @Test
        void qualityNeverDropsBelowZeroBeforeTheSellByDate() {
            Item item = itemAfterUpdates(NORMAL_ITEM, 5, 0, 1);

            assertItem(item, NORMAL_ITEM, 4, 0);
        }

        @Test
        void qualityNeverDropsBelowZeroOnTheExpiryDay() {
            Item item = itemAfterUpdates(NORMAL_ITEM, 0, 1, 1);

            assertItem(item, NORMAL_ITEM, -1, 0);
        }

        @Test
        void qualityNeverDropsBelowZeroAfterTheSellByDate() {
            Item item = itemAfterUpdates(NORMAL_ITEM, -1, 0, 1);

            assertItem(item, NORMAL_ITEM, -2, 0);
        }

        @Test
        void qualityAtFiftyStillDecreases() {
            Item item = itemAfterUpdates(NORMAL_ITEM, 10, 50, 1);

            assertItem(item, NORMAL_ITEM, 9, 49);
        }
    }

    @Nested
    class AgedBrie {

        @Test
        void increasesQualityByOnePerDayBeforeTheSellByDate() {
            Item item = itemAfterUpdates(AGED_BRIE, 2, 0, 1);

            assertItem(item, AGED_BRIE, 1, 1);
        }

        @Test
        void increasesQualityByTwoOnTheExpiryDay() {
            Item item = itemAfterUpdates(AGED_BRIE, 0, 10, 1);

            assertItem(item, AGED_BRIE, -1, 12);
        }

        @Test
        void increasesQualityByTwoPerDayAfterTheSellByDate() {
            Item item = itemAfterUpdates(AGED_BRIE, -1, 10, 1);

            assertItem(item, AGED_BRIE, -2, 12);
        }

        @Test
        void qualityNeverExceedsFiftyBeforeTheSellByDate() {
            Item item = itemAfterUpdates(AGED_BRIE, 5, 49, 2);

            assertItem(item, AGED_BRIE, 3, 50);
        }

        @Test
        void qualityNeverExceedsFiftyOnTheExpiryDay() {
            Item item = itemAfterUpdates(AGED_BRIE, 0, 49, 1);

            assertItem(item, AGED_BRIE, -1, 50);
        }

        @Test
        void qualityAtFiftyDoesNotChange() {
            Item item = itemAfterUpdates(AGED_BRIE, 5, 50, 1);

            assertItem(item, AGED_BRIE, 4, 50);
        }
    }

    @Nested
    class Sulfuras {

        @Test
        void qualityAndSellInNeverChange() {
            Item item = itemAfterUpdates(SULFURAS, 0, 80, 30);

            assertItem(item, SULFURAS, 0, 80);
        }

        @Test
        void qualityAndSellInNeverChangeWithNegativeSellIn() {
            Item item = itemAfterUpdates(SULFURAS, -1, 80, 1);

            assertItem(item, SULFURAS, -1, 80);
        }

        @Test
        void anUnexpectedQualityIsAlsoPreserved() {
            Item item = itemAfterUpdates(SULFURAS, 5, 10, 1);

            assertItem(item, SULFURAS, 5, 10);
        }
    }

    @Nested
    class BackstagePasses {

        @Test
        void increaseQualityByOneWhenMoreThanTenDaysRemain() {
            Item item = itemAfterUpdates(BACKSTAGE_PASSES, 15, 20, 1);

            assertItem(item, BACKSTAGE_PASSES, 14, 21);
        }

        @Test
        void increaseQualityByOneWhenElevenDaysRemain() {
            Item item = itemAfterUpdates(BACKSTAGE_PASSES, 11, 20, 1);

            assertItem(item, BACKSTAGE_PASSES, 10, 21);
        }

        @Test
        void increaseQualityByTwoWhenTenDaysRemain() {
            Item item = itemAfterUpdates(BACKSTAGE_PASSES, 10, 20, 1);

            assertItem(item, BACKSTAGE_PASSES, 9, 22);
        }

        @Test
        void increaseQualityByTwoWhenSixDaysRemain() {
            Item item = itemAfterUpdates(BACKSTAGE_PASSES, 6, 20, 1);

            assertItem(item, BACKSTAGE_PASSES, 5, 22);
        }

        @Test
        void increaseQualityByThreeWhenFiveDaysRemain() {
            Item item = itemAfterUpdates(BACKSTAGE_PASSES, 5, 20, 1);

            assertItem(item, BACKSTAGE_PASSES, 4, 23);
        }

        @Test
        void increaseQualityByThreeWhenOneDayRemains() {
            Item item = itemAfterUpdates(BACKSTAGE_PASSES, 1, 20, 1);

            assertItem(item, BACKSTAGE_PASSES, 0, 23);
        }

        @Test
        void dropToZeroOnTheExpiryDay() {
            Item item = itemAfterUpdates(BACKSTAGE_PASSES, 0, 20, 1);

            assertItem(item, BACKSTAGE_PASSES, -1, 0);
        }

        @Test
        void stayAtZeroAfterTheConcert() {
            Item item = itemAfterUpdates(BACKSTAGE_PASSES, -1, 20, 1);

            assertItem(item, BACKSTAGE_PASSES, -2, 0);
        }

        @Test
        void qualityNeverExceedsFiftyEvenWithTheBonusIncrease() {
            Item item = itemAfterUpdates(BACKSTAGE_PASSES, 5, 49, 1);

            assertItem(item, BACKSTAGE_PASSES, 4, 50);
        }

        @Test
        void followTheWholeLifecycleFromElevenDaysToAfterTheConcert() {
            Item item = itemAfterUpdates(BACKSTAGE_PASSES, 11, 20, 11);

            assertItem(item, BACKSTAGE_PASSES, 0, 46);
        }

        @Test
        void dropToZeroOnTheDayAfterTheLastConcertDay() {
            Item item = itemAfterUpdates(BACKSTAGE_PASSES, 11, 20, 12);

            assertItem(item, BACKSTAGE_PASSES, -1, 0);
        }
    }

    @Nested
    class ConjuredItems {

        @Test
        void loseTwoQualityPerDayBeforeTheSellByDate() {
            Item item = itemAfterUpdates(CONJURED_ITEM, 3, 6, 1);

            assertItem(item, CONJURED_ITEM, 2, 4);
        }

        @Test
        void loseFourQualityOnTheExpiryDay() {
            Item item = itemAfterUpdates(CONJURED_ITEM, 0, 6, 1);

            assertItem(item, CONJURED_ITEM, -1, 2);
        }

        @Test
        void loseFourQualityPerDayAfterTheSellByDate() {
            Item item = itemAfterUpdates(CONJURED_ITEM, -1, 10, 1);

            assertItem(item, CONJURED_ITEM, -2, 6);
        }

        @Test
        void qualityNeverDropsBelowZeroBeforeTheSellByDate() {
            Item item = itemAfterUpdates(CONJURED_ITEM, 3, 2, 1);

            assertItem(item, CONJURED_ITEM, 2, 0);
        }

        @Test
        void qualityNeverDropsBelowZeroOnTheExpiryDay() {
            Item item = itemAfterUpdates(CONJURED_ITEM, 0, 3, 1);

            assertItem(item, CONJURED_ITEM, -1, 0);
        }

        @Test
        void qualityNeverDropsBelowZeroAfterTheSellByDate() {
            Item item = itemAfterUpdates(CONJURED_ITEM, -1, 2, 1);

            assertItem(item, CONJURED_ITEM, -2, 0);
        }

        @Test
        void degradeAcrossSeveralDaysIncludingTheSellByDate() {
            Item item = itemAfterUpdates(CONJURED_ITEM, 2, 10, 4);

            assertItem(item, CONJURED_ITEM, -2, 0);
        }

        @Test
        void qualityAtFiftyStillDecreases() {
            Item item = itemAfterUpdates(CONJURED_ITEM, 10, 50, 1);

            assertItem(item, CONJURED_ITEM, 9, 48);
        }
    }

    @Nested
    class InventoryLevelBehavior {

        @Test
        void updatesEveryItemIndependently() {
            Item[] items = new Item[] {
                    new Item(NORMAL_ITEM, 10, 20),
                    new Item(AGED_BRIE, 2, 0),
                    new Item(SULFURAS, 0, 80),
                    new Item(BACKSTAGE_PASSES, 15, 20),
                    new Item(CONJURED_ITEM, 3, 6)
            };

            new GildedRose(items).updateQuality();

            assertItem(items[0], NORMAL_ITEM, 9, 19);
            assertItem(items[1], AGED_BRIE, 1, 1);
            assertItem(items[2], SULFURAS, 0, 80);
            assertItem(items[3], BACKSTAGE_PASSES, 14, 21);
            assertItem(items[4], CONJURED_ITEM, 2, 4);
        }

        @Test
        void anEmptyInventoryDoesNotFail() {
            GildedRose gildedRose = new GildedRose(new Item[0]);

            assertDoesNotThrow(gildedRose::updateQuality);
        }
    }
}
