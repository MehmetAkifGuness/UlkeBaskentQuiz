import 'package:flutter_test/flutter_test.dart';

import '../tools/geometry_representative_point.dart';

void main() {
  test('selects the largest island instead of averaging across islands', () {
    final point = representativePoint({
      'type': 'MultiPolygon',
      'coordinates': [
        [
          [
            [10, 0],
            [11, 0],
            [11, 1],
            [10, 1],
            [10, 0],
          ],
        ],
        [
          [
            [170, 0],
            [174, 0],
            [174, 4],
            [170, 4],
            [170, 0],
          ],
        ],
      ],
    });

    expect(point, isNotNull);
    expect(point!.longitude, inInclusiveRange(170, 174));
    expect(point.latitude, inInclusiveRange(0, 4));
  });

  test('returns a point in a concave polygon', () {
    final point = representativePoint({
      'type': 'Polygon',
      'coordinates': [
        [
          [0, 0],
          [4, 0],
          [4, 1],
          [1, 1],
          [1, 4],
          [0, 4],
          [0, 0],
        ],
      ],
    });

    expect(point, isNotNull);
    expect(point!.longitude < 1 || point.latitude < 1, isTrue);
  });

  test('avoids holes in a polygon', () {
    final point = representativePoint({
      'type': 'Polygon',
      'coordinates': [
        [
          [0, 0],
          [10, 0],
          [10, 10],
          [0, 10],
          [0, 0],
        ],
        [
          [4, 4],
          [6, 4],
          [6, 6],
          [4, 6],
          [4, 4],
        ],
      ],
    });

    expect(point, isNotNull);
    expect(
      point!.longitude > 4 &&
          point.longitude < 6 &&
          point.latitude > 4 &&
          point.latitude < 6,
      isFalse,
    );
  });

  test('keeps a date-line island near the date line', () {
    final point = representativePoint({
      'type': 'Polygon',
      'coordinates': [
        [
          [179, -2],
          [-179, -2],
          [-179, 2],
          [179, 2],
          [179, -2],
        ],
      ],
    });

    expect(point, isNotNull);
    expect(point!.longitude.abs(), greaterThan(178));
  });

  test('ignores unsupported or empty geometry', () {
    expect(
      representativePoint({
        'type': 'Point',
        'coordinates': [1, 2],
      }),
      isNull,
    );
    expect(representativePoint({'type': 'Polygon', 'coordinates': []}), isNull);
  });
}
