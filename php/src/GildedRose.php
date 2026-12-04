<?php

declare(strict_types=1);

namespace GildedRose;

final class GildedRose
{
    private const AGED_BRIE = 'Aged Brie';

    private const BACKSTAGE_PASSES = 'Backstage passes to a TAFKAL80ETC concert';

    private const SULFURAS = 'Sulfuras, Hand of Ragnaros';

    private const CONJURED_PREFIX = 'Conjured';

    private const MIN_QUALITY = 0;

    private const MAX_QUALITY = 50;

    private const QUALITY_CHANGE = 1;

    private const SELL_IN_CHANGE = 1;

    private const CONJURED_DEGRADATION_MULTIPLIER = 2;

    private const BACKSTAGE_DOUBLE_BONUS_THRESHOLD = 11;

    private const BACKSTAGE_TRIPLE_BONUS_THRESHOLD = 6;

    /**
     * @param Item[] $items
     */
    public function __construct(
        private array $items
    ) {
    }

    public function updateQuality(): void
    {
        foreach ($this->items as $item) {
            $this->updateItem($item);
        }
    }

    private function updateItem(Item $item): void
    {
        if (self::isSulfuras($item)) {
            return;
        }

        $this->updateQualityBeforeSellByDate($item);
        $item->sellIn = $item->sellIn - self::SELL_IN_CHANGE;

        if ($item->sellIn < 0) {
            $this->updateQualityAfterSellByDate($item);
        }
    }

    private function updateQualityBeforeSellByDate(Item $item): void
    {
        if (self::isAgedBrie($item)) {
            self::increaseQuality($item);
        } elseif (self::isBackstagePass($item)) {
            $this->increaseQualityForBackstagePass($item);
        } else {
            self::decreaseQualityForNormalOrConjuredItem($item);
        }
    }

    private function increaseQualityForBackstagePass(Item $item): void
    {
        self::increaseQuality($item);

        if ($item->sellIn < self::BACKSTAGE_DOUBLE_BONUS_THRESHOLD) {
            self::increaseQuality($item);
        }

        if ($item->sellIn < self::BACKSTAGE_TRIPLE_BONUS_THRESHOLD) {
            self::increaseQuality($item);
        }
    }

    private function updateQualityAfterSellByDate(Item $item): void
    {
        if (self::isAgedBrie($item)) {
            self::increaseQuality($item);
        } elseif (self::isBackstagePass($item)) {
            $item->quality = self::MIN_QUALITY;
        } else {
            self::decreaseQualityForNormalOrConjuredItem($item);
        }
    }

    private static function increaseQuality(Item $item): void
    {
        if ($item->quality < self::MAX_QUALITY) {
            $item->quality = $item->quality + self::QUALITY_CHANGE;
        }
    }

    private static function decreaseQualityForNormalOrConjuredItem(Item $item): void
    {
        $qualityDecrease = self::isConjured($item)
            ? self::QUALITY_CHANGE * self::CONJURED_DEGRADATION_MULTIPLIER
            : self::QUALITY_CHANGE;

        self::decreaseQuality($item, $qualityDecrease);
    }

    private static function decreaseQuality(Item $item, int $amount): void
    {
        if ($item->quality > self::MIN_QUALITY) {
            $item->quality = max(self::MIN_QUALITY, $item->quality - $amount);
        }
    }

    private static function isAgedBrie(Item $item): bool
    {
        return $item->name === self::AGED_BRIE;
    }

    private static function isBackstagePass(Item $item): bool
    {
        return $item->name === self::BACKSTAGE_PASSES;
    }

    private static function isSulfuras(Item $item): bool
    {
        return $item->name === self::SULFURAS;
    }

    private static function isConjured(Item $item): bool
    {
        return str_starts_with($item->name, self::CONJURED_PREFIX);
    }
}
