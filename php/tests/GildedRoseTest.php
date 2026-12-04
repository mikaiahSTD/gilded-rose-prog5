<?php

declare(strict_types=1);

namespace Tests;

use GildedRose\GildedRose;
use GildedRose\Item;
use PHPUnit\Framework\TestCase;

class GildedRoseTest extends TestCase
{
    private const AGED_BRIE = 'Aged Brie';

    private const SULFURAS = 'Sulfuras, Hand of Ragnaros';

    private const BACKSTAGE_PASSES = 'Backstage passes to a TAFKAL80ETC concert';

    private const NORMAL_ITEM = '+5 Dexterity Vest';

    private const CONJURED_ITEM = 'Conjured Mana Cake';

    public function testNormalItemLosesOneQualityPerDayBeforeSellByDate(): void
    {
        $item = $this->itemAfterUpdates(self::NORMAL_ITEM, 10, 20, 1);

        $this->assertItem($item, self::NORMAL_ITEM, 9, 19);
    }

    public function testNormalItemLosesTwoQualityOnExpiryDay(): void
    {
        $item = $this->itemAfterUpdates(self::NORMAL_ITEM, 0, 10, 1);

        $this->assertItem($item, self::NORMAL_ITEM, -1, 8);
    }

    public function testNormalItemLosesTwoQualityPerDayAfterSellByDate(): void
    {
        $item = $this->itemAfterUpdates(self::NORMAL_ITEM, -2, 10, 1);

        $this->assertItem($item, self::NORMAL_ITEM, -3, 8);
    }

    public function testNormalItemDegradesAcrossSeveralDaysIncludingSellByDate(): void
    {
        $item = $this->itemAfterUpdates(self::NORMAL_ITEM, 2, 10, 4);

        $this->assertItem($item, self::NORMAL_ITEM, -2, 4);
    }

    public function testNormalItemQualityNeverDropsBelowZeroBeforeSellByDate(): void
    {
        $item = $this->itemAfterUpdates(self::NORMAL_ITEM, 5, 0, 1);

        $this->assertItem($item, self::NORMAL_ITEM, 4, 0);
    }

    public function testNormalItemQualityNeverDropsBelowZeroOnExpiryDay(): void
    {
        $item = $this->itemAfterUpdates(self::NORMAL_ITEM, 0, 1, 1);

        $this->assertItem($item, self::NORMAL_ITEM, -1, 0);
    }

    public function testNormalItemQualityNeverDropsBelowZeroAfterSellByDate(): void
    {
        $item = $this->itemAfterUpdates(self::NORMAL_ITEM, -1, 0, 1);

        $this->assertItem($item, self::NORMAL_ITEM, -2, 0);
    }

    public function testNormalItemQualityAtFiftyStillDecreases(): void
    {
        $item = $this->itemAfterUpdates(self::NORMAL_ITEM, 10, 50, 1);

        $this->assertItem($item, self::NORMAL_ITEM, 9, 49);
    }

    public function testAgedBrieIncreasesQualityByOnePerDayBeforeSellByDate(): void
    {
        $item = $this->itemAfterUpdates(self::AGED_BRIE, 2, 0, 1);

        $this->assertItem($item, self::AGED_BRIE, 1, 1);
    }

    public function testAgedBrieIncreasesQualityByTwoOnExpiryDay(): void
    {
        $item = $this->itemAfterUpdates(self::AGED_BRIE, 0, 10, 1);

        $this->assertItem($item, self::AGED_BRIE, -1, 12);
    }

    public function testAgedBrieIncreasesQualityByTwoPerDayAfterSellByDate(): void
    {
        $item = $this->itemAfterUpdates(self::AGED_BRIE, -1, 10, 1);

        $this->assertItem($item, self::AGED_BRIE, -2, 12);
    }

    public function testAgedBrieQualityNeverExceedsFiftyBeforeSellByDate(): void
    {
        $item = $this->itemAfterUpdates(self::AGED_BRIE, 5, 49, 2);

        $this->assertItem($item, self::AGED_BRIE, 3, 50);
    }

    public function testAgedBrieQualityNeverExceedsFiftyOnExpiryDay(): void
    {
        $item = $this->itemAfterUpdates(self::AGED_BRIE, 0, 49, 1);

        $this->assertItem($item, self::AGED_BRIE, -1, 50);
    }

    public function testAgedBrieQualityAtFiftyDoesNotChange(): void
    {
        $item = $this->itemAfterUpdates(self::AGED_BRIE, 5, 50, 1);

        $this->assertItem($item, self::AGED_BRIE, 4, 50);
    }

    public function testSulfurasQualityAndSellInNeverChange(): void
    {
        $item = $this->itemAfterUpdates(self::SULFURAS, 0, 80, 30);

        $this->assertItem($item, self::SULFURAS, 0, 80);
    }

    public function testSulfurasQualityAndSellInNeverChangeWithNegativeSellIn(): void
    {
        $item = $this->itemAfterUpdates(self::SULFURAS, -1, 80, 1);

        $this->assertItem($item, self::SULFURAS, -1, 80);
    }

    public function testSulfurasUnexpectedQualityIsPreserved(): void
    {
        $item = $this->itemAfterUpdates(self::SULFURAS, 5, 10, 1);

        $this->assertItem($item, self::SULFURAS, 5, 10);
    }

    public function testBackstagePassIncreasesQualityByOneWhenMoreThanTenDaysRemain(): void
    {
        $item = $this->itemAfterUpdates(self::BACKSTAGE_PASSES, 15, 20, 1);

        $this->assertItem($item, self::BACKSTAGE_PASSES, 14, 21);
    }

    public function testBackstagePassIncreasesQualityByOneWhenElevenDaysRemain(): void
    {
        $item = $this->itemAfterUpdates(self::BACKSTAGE_PASSES, 11, 20, 1);

        $this->assertItem($item, self::BACKSTAGE_PASSES, 10, 21);
    }

    public function testBackstagePassIncreasesQualityByTwoWhenTenDaysRemain(): void
    {
        $item = $this->itemAfterUpdates(self::BACKSTAGE_PASSES, 10, 20, 1);

        $this->assertItem($item, self::BACKSTAGE_PASSES, 9, 22);
    }

    public function testBackstagePassIncreasesQualityByTwoWhenSixDaysRemain(): void
    {
        $item = $this->itemAfterUpdates(self::BACKSTAGE_PASSES, 6, 20, 1);

        $this->assertItem($item, self::BACKSTAGE_PASSES, 5, 22);
    }

    public function testBackstagePassIncreasesQualityByThreeWhenFiveDaysRemain(): void
    {
        $item = $this->itemAfterUpdates(self::BACKSTAGE_PASSES, 5, 20, 1);

        $this->assertItem($item, self::BACKSTAGE_PASSES, 4, 23);
    }

    public function testBackstagePassIncreasesQualityByThreeWhenOneDayRemains(): void
    {
        $item = $this->itemAfterUpdates(self::BACKSTAGE_PASSES, 1, 20, 1);

        $this->assertItem($item, self::BACKSTAGE_PASSES, 0, 23);
    }

    public function testBackstagePassDropsToZeroOnExpiryDay(): void
    {
        $item = $this->itemAfterUpdates(self::BACKSTAGE_PASSES, 0, 20, 1);

        $this->assertItem($item, self::BACKSTAGE_PASSES, -1, 0);
    }

    public function testBackstagePassStaysAtZeroAfterConcert(): void
    {
        $item = $this->itemAfterUpdates(self::BACKSTAGE_PASSES, -1, 20, 1);

        $this->assertItem($item, self::BACKSTAGE_PASSES, -2, 0);
    }

    public function testBackstagePassQualityNeverExceedsFiftyWithBonus(): void
    {
        $item = $this->itemAfterUpdates(self::BACKSTAGE_PASSES, 5, 49, 1);

        $this->assertItem($item, self::BACKSTAGE_PASSES, 4, 50);
    }

    public function testBackstagePassFollowsWholeLifecycleFromElevenDays(): void
    {
        $item = $this->itemAfterUpdates(self::BACKSTAGE_PASSES, 11, 20, 11);

        $this->assertItem($item, self::BACKSTAGE_PASSES, 0, 46);
    }

    public function testBackstagePassDropsToZeroDayAfterLastConcertDay(): void
    {
        $item = $this->itemAfterUpdates(self::BACKSTAGE_PASSES, 11, 20, 12);

        $this->assertItem($item, self::BACKSTAGE_PASSES, -1, 0);
    }

    public function testConjuredItemLosesTwoQualityPerDayBeforeSellByDate(): void
    {
        $item = $this->itemAfterUpdates(self::CONJURED_ITEM, 3, 6, 1);

        $this->assertItem($item, self::CONJURED_ITEM, 2, 4);
    }

    public function testConjuredItemLosesFourQualityOnExpiryDay(): void
    {
        $item = $this->itemAfterUpdates(self::CONJURED_ITEM, 0, 6, 1);

        $this->assertItem($item, self::CONJURED_ITEM, -1, 2);
    }

    public function testConjuredItemLosesFourQualityPerDayAfterSellByDate(): void
    {
        $item = $this->itemAfterUpdates(self::CONJURED_ITEM, -1, 10, 1);

        $this->assertItem($item, self::CONJURED_ITEM, -2, 6);
    }

    public function testConjuredItemQualityNeverDropsBelowZeroBeforeSellByDate(): void
    {
        $item = $this->itemAfterUpdates(self::CONJURED_ITEM, 3, 1, 1);

        $this->assertItem($item, self::CONJURED_ITEM, 2, 0);
    }

    public function testConjuredItemQualityNeverDropsBelowZeroOnExpiryDay(): void
    {
        $item = $this->itemAfterUpdates(self::CONJURED_ITEM, 0, 3, 1);

        $this->assertItem($item, self::CONJURED_ITEM, -1, 0);
    }

    public function testConjuredItemQualityNeverDropsBelowZeroAfterSellByDate(): void
    {
        $item = $this->itemAfterUpdates(self::CONJURED_ITEM, -1, 1, 1);

        $this->assertItem($item, self::CONJURED_ITEM, -2, 0);
    }

    public function testConjuredItemDegradesAcrossSeveralDaysIncludingSellByDate(): void
    {
        $item = $this->itemAfterUpdates(self::CONJURED_ITEM, 2, 10, 4);

        $this->assertItem($item, self::CONJURED_ITEM, -2, 0);
    }

    public function testConjuredItemQualityAtFiftyStillDecreases(): void
    {
        $item = $this->itemAfterUpdates(self::CONJURED_ITEM, 10, 50, 1);

        $this->assertItem($item, self::CONJURED_ITEM, 9, 48);
    }

    public function testUpdatesEveryItemIndependently(): void
    {
        $items = [
            new Item(self::NORMAL_ITEM, 10, 20),
            new Item(self::AGED_BRIE, 2, 0),
            new Item(self::SULFURAS, 0, 80),
            new Item(self::BACKSTAGE_PASSES, 15, 20),
            new Item(self::CONJURED_ITEM, 3, 6),
        ];

        $gildedRose = new GildedRose($items);
        $gildedRose->updateQuality();

        $this->assertItem($items[0], self::NORMAL_ITEM, 9, 19);
        $this->assertItem($items[1], self::AGED_BRIE, 1, 1);
        $this->assertItem($items[2], self::SULFURAS, 0, 80);
        $this->assertItem($items[3], self::BACKSTAGE_PASSES, 14, 21);
        $this->assertItem($items[4], self::CONJURED_ITEM, 2, 4);
    }

    public function testEmptyInventoryDoesNotFail(): void
    {
        $gildedRose = new GildedRose([]);

        $this->expectNotToPerformAssertions();
        $gildedRose->updateQuality();
    }

    private function itemAfterUpdates(string $name, int $sellIn, int $quality, int $days): Item
    {
        $item = new Item($name, $sellIn, $quality);
        $gildedRose = new GildedRose([$item]);

        for ($day = 0; $day < $days; $day++) {
            $gildedRose->updateQuality();
        }

        return $item;
    }

    private function assertItem(Item $item, string $expectedName, int $expectedSellIn, int $expectedQuality): void
    {
        $this->assertSame($expectedName, $item->name);
        $this->assertSame($expectedSellIn, $item->sellIn);
        $this->assertSame($expectedQuality, $item->quality);
    }
}
