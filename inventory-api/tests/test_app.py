import os
import sys
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

import app

CONFIG = {"warehouse": "north", "catalog_size": 50, "reserved_per_item": 2}


class InventoryTest(unittest.TestCase):

    def setUp(self):
        self.index = app.build_index(CONFIG)

    def test_index_has_one_entry_per_item(self):
        self.assertEqual(50, len(self.index))

    def test_available_subtracts_reserved(self):
        self.assertEqual(8, app.available(10, 2))

    def test_available_is_never_negative(self):
        self.assertEqual(0, app.available(1, 2))

    def test_health_is_ok_with_stock(self):
        self.assertEqual(200, app.health(self.index)[0])

    def test_unknown_sku(self):
        self.assertEqual(404, app.stock(self.index, CONFIG, "SKU-99999")[0])


if __name__ == "__main__":
    unittest.main()
