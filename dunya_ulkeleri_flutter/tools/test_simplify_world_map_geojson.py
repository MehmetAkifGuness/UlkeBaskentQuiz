import unittest
import json
import math
from pathlib import Path

from simplify_world_map_geojson import filter_playable_features


class FilterPlayableFeaturesTest(unittest.TestCase):
    def test_keeps_playable_islands_and_name_only_countries(self):
        features = [
            {"properties": {"name": "Palau", "ISO3166-1-Alpha-2": "PW"}},
            {"properties": {"name": "France", "ISO3166-1-Alpha-2": "-99"}},
            {"properties": {"name": "Antarctica", "ISO3166-1-Alpha-2": "AQ"}},
            {"properties": {"name": "Coral Sea Islands", "ISO3166-1-Alpha-2": "-99"}},
        ]

        selected = filter_playable_features(features, {"PW", "FR"})

        self.assertEqual(["Palau", "France"], [f["properties"]["name"] for f in selected])

    def test_display_map_contains_only_catalog_countries_in_flat_projection(self):
        root = Path(__file__).resolve().parents[1] / "assets"
        catalog = json.loads((root / "countries/country_catalog.json").read_text(encoding="utf-8"))
        source = json.loads((root / "maps/world_map.json").read_text(encoding="utf-8"))
        display = json.loads((root / "maps/world_map_display.json").read_text(encoding="utf-8"))
        expected = filter_playable_features(source["features"], {entry["alpha2"] for entry in catalog})

        self.assertEqual(
            [feature["properties"]["name"] for feature in expected],
            [feature["properties"]["name"] for feature in display["features"]],
        )
        for name in ("Turkey", "Canada", "Indonesia"):
            original = next(feature for feature in expected if feature["properties"]["name"] == name)
            visual = next(feature for feature in display["features"] if feature["properties"]["name"] == name)
            source_ring = original["geometry"]["coordinates"]
            visual_ring = visual["geometry"]["coordinates"]
            if original["geometry"]["type"] == "MultiPolygon":
                source_ring, visual_ring = source_ring[0], visual_ring[0]
            source_lon, source_lat = source_ring[0][0][:2]
            visual_lon, visual_lat = visual_ring[0][0][:2]
            angle = math.radians(visual_lat)
            rendered_y = 0.5 - math.log((1 + math.sin(angle)) / (1 - math.sin(angle))) / (4 * math.pi)
            self.assertAlmostEqual(source_lon, visual_lon, places=4)
            self.assertAlmostEqual(0.5 - source_lat / 360, rendered_y, places=4)


if __name__ == "__main__":
    unittest.main()
