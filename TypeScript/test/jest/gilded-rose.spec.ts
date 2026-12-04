import { Item, GildedRose } from '@/gilded-rose';

const AGED_BRIE = 'Aged Brie';
const SULFURAS = 'Sulfuras, Hand of Ragnaros';
const BACKSTAGE_PASSES = 'Backstage passes to a TAFKAL80ETC concert';
const NORMAL_ITEM = '+5 Dexterity Vest';
const CONJURED_ITEM = 'Conjured Mana Cake';

function itemAfterUpdates(name: string, sellIn: number, quality: number, days: number): Item {
  const item = new Item(name, sellIn, quality);
  const gildedRose = new GildedRose([item]);

  for (let day = 0; day < days; day++) {
    gildedRose.updateQuality();
  }

  return item;
}

function expectItem(item: Item, expectedName: string, expectedSellIn: number, expectedQuality: number): void {
  expect(item.name).toBe(expectedName);
  expect(item.sellIn).toBe(expectedSellIn);
  expect(item.quality).toBe(expectedQuality);
}

describe('Gilded Rose', () => {
  describe('normal items', () => {
    it('lose one quality per day before the sell-by date', () => {
      const item = itemAfterUpdates(NORMAL_ITEM, 10, 20, 1);

      expectItem(item, NORMAL_ITEM, 9, 19);
    });

    it('lose two quality per day on the expiry day', () => {
      const item = itemAfterUpdates(NORMAL_ITEM, 0, 10, 1);

      expectItem(item, NORMAL_ITEM, -1, 8);
    });

    it('lose two quality per day after the sell-by date', () => {
      const item = itemAfterUpdates(NORMAL_ITEM, -2, 10, 1);

      expectItem(item, NORMAL_ITEM, -3, 8);
    });

    it('degrade across several days including the sell-by date', () => {
      const item = itemAfterUpdates(NORMAL_ITEM, 2, 10, 4);

      expectItem(item, NORMAL_ITEM, -2, 4);
    });

    it('never drop quality below zero before the sell-by date', () => {
      const item = itemAfterUpdates(NORMAL_ITEM, 5, 0, 1);

      expectItem(item, NORMAL_ITEM, 4, 0);
    });

    it('never drop quality below zero on the expiry day', () => {
      const item = itemAfterUpdates(NORMAL_ITEM, 0, 1, 1);

      expectItem(item, NORMAL_ITEM, -1, 0);
    });

    it('never drop quality below zero after the sell-by date', () => {
      const item = itemAfterUpdates(NORMAL_ITEM, -1, 0, 1);

      expectItem(item, NORMAL_ITEM, -2, 0);
    });

    it('still decrease quality when starting at fifty', () => {
      const item = itemAfterUpdates(NORMAL_ITEM, 10, 50, 1);

      expectItem(item, NORMAL_ITEM, 9, 49);
    });
  });

  describe('Aged Brie', () => {
    it('increases quality by one per day before the sell-by date', () => {
      const item = itemAfterUpdates(AGED_BRIE, 2, 0, 1);

      expectItem(item, AGED_BRIE, 1, 1);
    });

    it('increases quality by two on the expiry day', () => {
      const item = itemAfterUpdates(AGED_BRIE, 0, 10, 1);

      expectItem(item, AGED_BRIE, -1, 12);
    });

    it('increases quality by two per day after the sell-by date', () => {
      const item = itemAfterUpdates(AGED_BRIE, -1, 10, 1);

      expectItem(item, AGED_BRIE, -2, 12);
    });

    it('never exceeds quality fifty before the sell-by date', () => {
      const item = itemAfterUpdates(AGED_BRIE, 5, 49, 2);

      expectItem(item, AGED_BRIE, 3, 50);
    });

    it('never exceeds quality fifty on the expiry day', () => {
      const item = itemAfterUpdates(AGED_BRIE, 0, 49, 1);

      expectItem(item, AGED_BRIE, -1, 50);
    });

    it('does not change quality when starting at fifty', () => {
      const item = itemAfterUpdates(AGED_BRIE, 5, 50, 1);

      expectItem(item, AGED_BRIE, 4, 50);
    });
  });

  describe('Sulfuras', () => {
    it('never changes quality or sell-in', () => {
      const item = itemAfterUpdates(SULFURAS, 0, 80, 30);

      expectItem(item, SULFURAS, 0, 80);
    });

    it('never changes quality or sell-in with a negative sell-in', () => {
      const item = itemAfterUpdates(SULFURAS, -1, 80, 1);

      expectItem(item, SULFURAS, -1, 80);
    });

    it('preserves an unexpected quality value', () => {
      const item = itemAfterUpdates(SULFURAS, 5, 10, 1);

      expectItem(item, SULFURAS, 5, 10);
    });
  });

  describe('backstage passes', () => {
    it('increase quality by one when more than ten days remain', () => {
      const item = itemAfterUpdates(BACKSTAGE_PASSES, 15, 20, 1);

      expectItem(item, BACKSTAGE_PASSES, 14, 21);
    });

    it('increase quality by one when eleven days remain', () => {
      const item = itemAfterUpdates(BACKSTAGE_PASSES, 11, 20, 1);

      expectItem(item, BACKSTAGE_PASSES, 10, 21);
    });

    it('increase quality by two when ten days remain', () => {
      const item = itemAfterUpdates(BACKSTAGE_PASSES, 10, 20, 1);

      expectItem(item, BACKSTAGE_PASSES, 9, 22);
    });

    it('increase quality by two when six days remain', () => {
      const item = itemAfterUpdates(BACKSTAGE_PASSES, 6, 20, 1);

      expectItem(item, BACKSTAGE_PASSES, 5, 22);
    });

    it('increase quality by three when five days remain', () => {
      const item = itemAfterUpdates(BACKSTAGE_PASSES, 5, 20, 1);

      expectItem(item, BACKSTAGE_PASSES, 4, 23);
    });

    it('increase quality by three when one day remains', () => {
      const item = itemAfterUpdates(BACKSTAGE_PASSES, 1, 20, 1);

      expectItem(item, BACKSTAGE_PASSES, 0, 23);
    });

    it('drop to zero on the expiry day', () => {
      const item = itemAfterUpdates(BACKSTAGE_PASSES, 0, 20, 1);

      expectItem(item, BACKSTAGE_PASSES, -1, 0);
    });

    it('stay at zero after the concert', () => {
      const item = itemAfterUpdates(BACKSTAGE_PASSES, -1, 20, 1);

      expectItem(item, BACKSTAGE_PASSES, -2, 0);
    });

    it('never exceed quality fifty even with the bonus increase', () => {
      const item = itemAfterUpdates(BACKSTAGE_PASSES, 5, 49, 1);

      expectItem(item, BACKSTAGE_PASSES, 4, 50);
    });

    it('follow the whole lifecycle from eleven days to the concert day', () => {
      const item = itemAfterUpdates(BACKSTAGE_PASSES, 11, 20, 11);

      expectItem(item, BACKSTAGE_PASSES, 0, 46);
    });

    it('drop to zero the day after the last concert day', () => {
      const item = itemAfterUpdates(BACKSTAGE_PASSES, 11, 20, 12);

      expectItem(item, BACKSTAGE_PASSES, -1, 0);
    });
  });

  describe('conjured items', () => {
    it('lose two quality per day before the sell-by date', () => {
      const item = itemAfterUpdates(CONJURED_ITEM, 3, 6, 1);

      expectItem(item, CONJURED_ITEM, 2, 4);
    });

    it('lose four quality on the expiry day', () => {
      const item = itemAfterUpdates(CONJURED_ITEM, 0, 6, 1);

      expectItem(item, CONJURED_ITEM, -1, 2);
    });

    it('lose four quality per day after the sell-by date', () => {
      const item = itemAfterUpdates(CONJURED_ITEM, -1, 10, 1);

      expectItem(item, CONJURED_ITEM, -2, 6);
    });

    it('never drop quality below zero before the sell-by date', () => {
      const item = itemAfterUpdates(CONJURED_ITEM, 3, 1, 1);

      expectItem(item, CONJURED_ITEM, 2, 0);
    });

    it('never drop quality below zero on the expiry day', () => {
      const item = itemAfterUpdates(CONJURED_ITEM, 0, 3, 1);

      expectItem(item, CONJURED_ITEM, -1, 0);
    });

    it('never drop quality below zero after the sell-by date', () => {
      const item = itemAfterUpdates(CONJURED_ITEM, -1, 1, 1);

      expectItem(item, CONJURED_ITEM, -2, 0);
    });

    it('degrade across several days including the sell-by date', () => {
      const item = itemAfterUpdates(CONJURED_ITEM, 2, 10, 4);

      expectItem(item, CONJURED_ITEM, -2, 0);
    });

    it('still decrease quality when starting at fifty', () => {
      const item = itemAfterUpdates(CONJURED_ITEM, 10, 50, 1);

      expectItem(item, CONJURED_ITEM, 9, 48);
    });
  });

  describe('inventory-level behavior', () => {
    it('updates every item independently', () => {
      const items = [
        new Item(NORMAL_ITEM, 10, 20),
        new Item(AGED_BRIE, 2, 0),
        new Item(SULFURAS, 0, 80),
        new Item(BACKSTAGE_PASSES, 15, 20),
        new Item(CONJURED_ITEM, 3, 6),
      ];

      new GildedRose(items).updateQuality();

      expectItem(items[0], NORMAL_ITEM, 9, 19);
      expectItem(items[1], AGED_BRIE, 1, 1);
      expectItem(items[2], SULFURAS, 0, 80);
      expectItem(items[3], BACKSTAGE_PASSES, 14, 21);
      expectItem(items[4], CONJURED_ITEM, 2, 4);
    });

    it('does not fail on an empty inventory', () => {
      const gildedRose = new GildedRose([]);

      expect(() => gildedRose.updateQuality()).not.toThrow();
    });

    it('returns the updated items', () => {
      const items = [new Item(NORMAL_ITEM, 10, 20)];

      const updatedItems = new GildedRose(items).updateQuality();

      expect(updatedItems).toBe(items);
    });
  });
});
