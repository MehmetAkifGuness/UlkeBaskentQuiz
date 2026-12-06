import 'dart:math' as math;

class GeoPoint {
  final double longitude;
  final double latitude;

  const GeoPoint(this.longitude, this.latitude);
}

GeoPoint? representativePoint(Map geometry) {
  final coordinates = geometry['coordinates'];
  final polygons = switch (geometry['type']) {
    'Polygon' => [coordinates],
    'MultiPolygon' when coordinates is List => coordinates,
    _ => null,
  };
  if (polygons == null) return null;

  List<List<GeoPoint>>? largestPolygon;
  var largestArea = 0.0;
  for (final rawPolygon in polygons) {
    final polygon = _parsePolygon(rawPolygon);
    if (polygon == null) continue;
    final outer = polygon.first;
    final area =
        _signedArea(outer).abs() *
        math.cos(_averageLatitude(outer) * math.pi / 180).abs();
    if (area > largestArea) {
      largestArea = area;
      largestPolygon = polygon;
    }
  }
  if (largestPolygon == null) return null;

  final polygon = largestPolygon;
  final outer = polygon.first;
  final centroid = _centroid(outer);
  if (centroid != null && _contains(polygon, centroid)) {
    return GeoPoint(_normalizeLongitude(centroid.longitude), centroid.latitude);
  }

  final latitudes = outer.map((point) => point.latitude);
  final minLatitude = latitudes.reduce(math.min);
  final maxLatitude = latitudes.reduce(math.max);
  final candidateLatitudes = [
    if (centroid != null) centroid.latitude,
    (minLatitude + maxLatitude) / 2,
    minLatitude + (maxLatitude - minLatitude) / 4,
    minLatitude + 3 * (maxLatitude - minLatitude) / 4,
  ];

  GeoPoint? best;
  var widestInterval = 0.0;
  for (final latitude in candidateLatitudes) {
    final intersections = <double>[];
    for (final ring in polygon) {
      for (var i = 0; i < ring.length - 1; i++) {
        final start = ring[i];
        final end = ring[i + 1];
        if ((start.latitude > latitude) == (end.latitude > latitude)) {
          continue;
        }
        intersections.add(
          start.longitude +
              (end.longitude - start.longitude) *
                  (latitude - start.latitude) /
                  (end.latitude - start.latitude),
        );
      }
    }
    intersections.sort();
    for (var i = 0; i < intersections.length - 1; i++) {
      final width = intersections[i + 1] - intersections[i];
      if (width <= widestInterval) continue;
      final candidate = GeoPoint(
        (intersections[i] + intersections[i + 1]) / 2,
        latitude,
      );
      if (_contains(polygon, candidate)) {
        widestInterval = width;
        best = candidate;
      }
    }
  }
  return best == null
      ? null
      : GeoPoint(_normalizeLongitude(best.longitude), best.latitude);
}

List<List<GeoPoint>>? _parsePolygon(dynamic rawPolygon) {
  if (rawPolygon is! List || rawPolygon.isEmpty) return null;
  final rings = <List<GeoPoint>>[];
  for (final rawRing in rawPolygon) {
    if (rawRing is! List) continue;
    final ring = <GeoPoint>[];
    for (final rawPoint in rawRing) {
      if (rawPoint is! List ||
          rawPoint.length < 2 ||
          rawPoint[0] is! num ||
          rawPoint[1] is! num) {
        continue;
      }
      var longitude = (rawPoint[0] as num).toDouble();
      if (ring.isNotEmpty) {
        while (longitude - ring.last.longitude > 180) {
          longitude -= 360;
        }
        while (longitude - ring.last.longitude < -180) {
          longitude += 360;
        }
      }
      ring.add(GeoPoint(longitude, (rawPoint[1] as num).toDouble()));
    }
    if (ring.length >= 4) rings.add(ring);
  }
  return rings.isEmpty ? null : rings;
}

double _signedArea(List<GeoPoint> ring) {
  var twiceArea = 0.0;
  for (var i = 0; i < ring.length - 1; i++) {
    final start = ring[i];
    final end = ring[i + 1];
    twiceArea +=
        start.longitude * end.latitude - end.longitude * start.latitude;
  }
  return twiceArea / 2;
}

double _averageLatitude(List<GeoPoint> ring) =>
    ring.map((point) => point.latitude).reduce((a, b) => a + b) / ring.length;

GeoPoint? _centroid(List<GeoPoint> ring) {
  final area = _signedArea(ring);
  if (area.abs() < 1e-12) return null;
  var longitude = 0.0;
  var latitude = 0.0;
  for (var i = 0; i < ring.length - 1; i++) {
    final start = ring[i];
    final end = ring[i + 1];
    final cross =
        start.longitude * end.latitude - end.longitude * start.latitude;
    longitude += (start.longitude + end.longitude) * cross;
    latitude += (start.latitude + end.latitude) * cross;
  }
  return GeoPoint(longitude / (6 * area), latitude / (6 * area));
}

bool _contains(List<List<GeoPoint>> polygon, GeoPoint point) {
  if (!_inRing(polygon.first, point)) return false;
  return !polygon.skip(1).any((hole) => _inRing(hole, point));
}

bool _inRing(List<GeoPoint> ring, GeoPoint point) {
  var inside = false;
  var longitude = point.longitude;
  while (longitude - ring.first.longitude > 180) {
    longitude -= 360;
  }
  while (longitude - ring.first.longitude < -180) {
    longitude += 360;
  }
  for (var i = 0; i < ring.length - 1; i++) {
    final start = ring[i];
    final end = ring[i + 1];
    if ((start.latitude > point.latitude) != (end.latitude > point.latitude)) {
      final edgeLongitude =
          start.longitude +
          (end.longitude - start.longitude) *
              (point.latitude - start.latitude) /
              (end.latitude - start.latitude);
      if (longitude < edgeLongitude) inside = !inside;
    }
  }
  return inside;
}

double _normalizeLongitude(double longitude) {
  while (longitude > 180) {
    longitude -= 360;
  }
  while (longitude < -180) {
    longitude += 360;
  }
  return longitude;
}
