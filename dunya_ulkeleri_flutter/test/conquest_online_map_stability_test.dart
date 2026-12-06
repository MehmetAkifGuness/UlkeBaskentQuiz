import 'package:flutter/material.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:provider/provider.dart';
import 'package:syncfusion_flutter_maps/maps.dart';

import 'package:dunya_ulkeleri_flutter/models/conquest_session_dto.dart';
import 'package:dunya_ulkeleri_flutter/providers/conquest_multiplayer_provider.dart';
import 'package:dunya_ulkeleri_flutter/screens/conquest_online_game_screen.dart';

void main() {
  setUpAll(
    () => dotenv.testLoad(fileInput: 'API_BASE_URL=http://localhost/api'),
  );

  testWidgets('conquest update keeps the base map and its screen position', (
    tester,
  ) async {
    tester.view.physicalSize = const Size(1000, 1200);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    final provider = ConquestMultiplayerProvider();
    addTearDown(provider.dispose);
    provider.sessionState = _state(colors: const {});

    await tester.pumpWidget(
      ChangeNotifierProvider.value(
        value: provider,
        child: const MaterialApp(home: ConquestOnlineGameScreen()),
      ),
    );
    await tester.drag(find.byType(ListView), const Offset(0, -1000));
    await tester.pump();
    await tester.runAsync(
      () => Future<void>.delayed(const Duration(seconds: 1)),
    );
    for (
      var attempt = 0;
      attempt < 20 && find.byType(MapShapeLayer).evaluate().isEmpty;
      attempt++
    ) {
      await tester.pump(const Duration(milliseconds: 100));
    }
    await tester.pump(const Duration(seconds: 1));

    expect(
      find.byType(MapShapeLayer),
      findsOneWidget,
      reason: tester
          .widgetList<Text>(find.byType(Text))
          .map((text) => text.data)
          .join(' | '),
    );
    final layerBefore = tester.widget<MapShapeLayer>(
      find.byType(MapShapeLayer),
    );
    final baseSource = layerBefore.source;
    final zoomBehavior = layerBefore.zoomPanBehavior;
    final mapTop = tester.getTopLeft(find.byType(SfMaps));
    zoomBehavior!.zoomLevel = 3;
    zoomBehavior.focalLatLng = const MapLatLng(39, 35);
    await tester.pump(const Duration(seconds: 1));
    expect(layerBefore.sublayers, hasLength(1));
    final initialColorLayer = layerBefore.sublayers!.single as MapShapeSublayer;
    expect(initialColorLayer.source.dataCount, baseSource.dataCount);

    provider.sessionState = _state(
      colors: const {'TR': '#FF0000'},
      message: 'Türkiye fethedildi',
    );
    provider.notifyListeners();
    await tester.pump(const Duration(seconds: 1));

    final layerAfter = tester.widget<MapShapeLayer>(find.byType(MapShapeLayer));
    expect(identical(layerAfter.source, baseSource), isTrue);
    expect(identical(layerAfter.zoomPanBehavior, zoomBehavior), isTrue);
    expect(zoomBehavior.zoomLevel, 3);
    expect(zoomBehavior.focalLatLng!.latitude, 39);
    expect(zoomBehavior.focalLatLng!.longitude, 35);
    final conqueredLayer = layerAfter.sublayers!.single as MapShapeSublayer;
    expect(conqueredLayer.source.dataCount, baseSource.dataCount);
    final colored = [
      for (var index = 0; index < conqueredLayer.source.dataCount; index++)
        conqueredLayer.source.shapeColorValueMapper!(index)!,
    ].where((color) => color.a > 0).toList();
    expect(colored, isNotEmpty);
    for (final color in colored) {
      expect(color.r, 1);
      expect(color.g, 0);
      expect(color.b, 0);
      expect(color.a, closeTo(0.85, 0.001));
    }
    expect(tester.getTopLeft(find.byType(SfMaps)), mapTop);
  });
}

ConquestSessionState _state({
  required Map<String, String> colors,
  String? message,
}) => ConquestSessionState.fromJson({
  'status': 'STARTED',
  'playableIsoCodes': ['TR'],
  'conqueredCountryColors': colors,
  'lastEventMessage': message,
});
