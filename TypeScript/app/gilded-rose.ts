export class Item {
  name: string;
  sellIn: number;
  quality: number;

  constructor(name, sellIn, quality) {
    this.name = name;
    this.sellIn = sellIn;
    this.quality = quality;
  }
}

const AGED_BRIE = 'Aged Brie';
const BACKSTAGE_PASSES = 'Backstage passes to a TAFKAL80ETC concert';
const SULFURAS = 'Sulfuras, Hand of Ragnaros';

const MIN_QUALITY = 0;
const MAX_QUALITY = 50;
const QUALITY_CHANGE = 1;
const SELL_IN_CHANGE = 1;

const BACKSTAGE_DOUBLE_BONUS_THRESHOLD = 11;
const BACKSTAGE_TRIPLE_BONUS_THRESHOLD = 6;

export class GildedRose {
  items: Array<Item>;

  constructor(items = [] as Array<Item>) {
    this.items = items;
  }

  updateQuality(): Array<Item> {
    for (const item of this.items) {
      this.updateItem(item);
    }

    return this.items;
  }

  private updateItem(item: Item): void {
    if (GildedRose.isSulfuras(item)) {
      return;
    }

    this.updateQualityBeforeSellByDate(item);
    item.sellIn = item.sellIn - SELL_IN_CHANGE;

    if (item.sellIn < 0) {
      this.updateQualityAfterSellByDate(item);
    }
  }

  private updateQualityBeforeSellByDate(item: Item): void {
    if (GildedRose.isAgedBrie(item)) {
      GildedRose.increaseQuality(item);
    } else if (GildedRose.isBackstagePass(item)) {
      this.increaseQualityForBackstagePass(item);
    } else {
      GildedRose.decreaseQuality(item);
    }
  }

  private increaseQualityForBackstagePass(item: Item): void {
    GildedRose.increaseQuality(item);

    if (item.sellIn < BACKSTAGE_DOUBLE_BONUS_THRESHOLD) {
      GildedRose.increaseQuality(item);
    }

    if (item.sellIn < BACKSTAGE_TRIPLE_BONUS_THRESHOLD) {
      GildedRose.increaseQuality(item);
    }
  }

  private updateQualityAfterSellByDate(item: Item): void {
    if (GildedRose.isAgedBrie(item)) {
      GildedRose.increaseQuality(item);
    } else if (GildedRose.isBackstagePass(item)) {
      item.quality = MIN_QUALITY;
    } else {
      GildedRose.decreaseQuality(item);
    }
  }

  private static increaseQuality(item: Item): void {
    if (item.quality < MAX_QUALITY) {
      item.quality = item.quality + QUALITY_CHANGE;
    }
  }

  private static decreaseQuality(item: Item): void {
    if (item.quality > MIN_QUALITY) {
      item.quality = item.quality - QUALITY_CHANGE;
    }
  }

  private static isAgedBrie(item: Item): boolean {
    return item.name === AGED_BRIE;
  }

  private static isBackstagePass(item: Item): boolean {
    return item.name === BACKSTAGE_PASSES;
  }

  private static isSulfuras(item: Item): boolean {
    return item.name === SULFURAS;
  }
}
