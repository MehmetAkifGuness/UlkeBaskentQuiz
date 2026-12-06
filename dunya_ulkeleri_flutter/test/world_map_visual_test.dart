import 'package:dunya_ulkeleri_flutter/providers/world_map_provider.dart';
import 'package:dunya_ulkeleri_flutter/screens/world_map_screen.dart';
import 'package:dunya_ulkeleri_flutter/theme/app_theme.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:provider/provider.dart';
import 'package:syncfusion_flutter_maps/maps.dart';

class _OfflineWorldMapProvider extends WorldMapProvider {
  @override
  Future<void> loadAvailableCountries() async {}
}

void main() {
  setUpAll(
    () => dotenv.testLoad(fileInput: 'API_BASE_URL=http://localhost/api'),
  );

  testWidgets('world map shows catalog countries without overflowing labels', (
    tester,
  ) async {
    final provider = _OfflineWorldMapProvider();
    await tester.pumpWidget(
      ChangeNotifierProvider<WorldMapProvider>.value(
        value: provider,
        child: const MaterialApp(home: WorldMapScreen()),
      ),
    );

    await tester.pump(const Duration(seconds: 2));
    await tester.runAsync(
      () => Future<void>.delayed(const Duration(seconds: 1)),
    );
    await tester.pump();

    final map = tester.widget<SfMaps>(find.byType(SfMaps));
    final layer = map.layers.single as MapShapeLayer;
    expect(layer.source.dataCount, 195);
    expect(layer.showDataLabels, isFalse);
    expect(layer.strokeColor, AppColors.borderLight);
    expect(
      layer.source.shapeColorValueMapper!(0),
      AppColors.surface2.withValues(alpha: 0.70),
    );
    expect(layer.source.dataLabelMapper, isNull);
    expect(
      Iterable<int>.generate(
        layer.source.dataCount,
      ).map(layer.source.primaryValueMapper!).contains('Antarctica'),
      isFalse,
    );
    expect(layer.sublayers ?? [], isEmpty);
    expect(
      find.byWidgetPredicate(
        (widget) =>
            widget is DecoratedBox &&
            widget.decoration is BoxDecoration &&
            (widget.decoration as BoxDecoration).color ==
                AppColors.surface.withValues(alpha: 0.35),
      ),
      findsOneWidget,
    );
  });
}
