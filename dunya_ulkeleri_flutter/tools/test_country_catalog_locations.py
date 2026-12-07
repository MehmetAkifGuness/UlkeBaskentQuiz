import json
import re
import unittest
from pathlib import Path


ASSETS = Path(__file__).resolve().parents[1] / "assets"
BACKEND_RESOURCES = Path(__file__).resolve().parents[2] / "DunyaUlkeleri/src/main/resources"


def point_in_ring(longitude, latitude, ring):
    inside = False
    for start, end in zip(ring, ring[1:]):
        x1, y1 = start[:2]
        x2, y2 = end[:2]
        if (y1 > latitude) != (y2 > latitude):
            edge_x = x1 + (x2 - x1) * (latitude - y1) / (y2 - y1)
            if longitude < edge_x:
                inside = not inside
    return inside


def point_in_feature(longitude, latitude, feature):
    geometry = feature["geometry"]
    polygons = (
        [geometry["coordinates"]]
        if geometry["type"] == "Polygon"
        else geometry["coordinates"]
    )
    return any(
        point_in_ring(longitude, latitude, polygon[0])
        and not any(
            point_in_ring(longitude, latitude, hole) for hole in polygon[1:]
        )
        for polygon in polygons
        if polygon
    )


class CountryCatalogLocationsTest(unittest.TestCase):
    def test_conquest_questions_match_catalog_capitals(self):
        catalog = json.loads(
            (ASSETS / "countries/country_catalog.json").read_text(encoding="utf-8")
        )
        dictionary = json.loads(
            (BACKEND_RESOURCES / "iso/dictionary_tr.json").read_text(encoding="utf-8")
        )
        sql = (BACKEND_RESOURCES / "db/migration/postgresql/V2__question_seed.sql").read_text(encoding="utf-8")
        rows = re.findall(
            r"INSERT INTO question \(country_name, capital_name, continent\) VALUES "
            r"\('((?:[^']|'')*)', '((?:[^']|'')*)', '((?:[^']|'')*)'\)",
            sql,
        )
        questions = {
            tuple(value.replace("''", "'") for value in row) for row in rows
        }
        expected = {
            (entry["countryName"], entry["capitalName"], entry["continent"])
            for entry in catalog
        }
        dictionary_entries = {
            (entry["countryName"], entry["capitalName"], entry["continent"])
            for entry in dictionary
        }
        self.assertEqual(expected, dictionary_entries)
        self.assertEqual(expected, questions)

    def test_every_marker_is_on_its_country_shape(self):
        catalog = json.loads(
            (ASSETS / "countries/country_catalog.json").read_text(encoding="utf-8")
        )
        features = json.loads(
            (ASSETS / "maps/world_map_simplified.json").read_text(encoding="utf-8")
        )["features"]
        by_code = {
            feature["properties"].get("ISO3166-1-Alpha-2"): feature
            for feature in features
        }
        by_name = {feature["properties"].get("name"): feature for feature in features}
        fallback_names = {"FR": "France", "NO": "Norway"}

        outside = []
        for entry in catalog:
            code = entry["alpha2"]
            feature = by_code.get(code) or by_name.get(fallback_names.get(code))
            self.assertIsNotNone(feature, f"Missing map shape for {code}")
            latitude, longitude = entry["latitude"], entry["longitude"]
            self.assertIsNotNone(latitude, f"Missing latitude for {code}")
            self.assertIsNotNone(longitude, f"Missing longitude for {code}")
            if not point_in_feature(longitude, latitude, feature):
                outside.append(code)

        self.assertGreaterEqual(len(catalog), 190)
        self.assertEqual([], outside, f"Markers outside their country: {outside}")


if __name__ == "__main__":
    unittest.main()
