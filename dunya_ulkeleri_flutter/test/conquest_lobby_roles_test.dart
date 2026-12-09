import 'package:dunya_ulkeleri_flutter/models/conquest_session_dto.dart';
import 'package:dunya_ulkeleri_flutter/providers/conquest_multiplayer_provider.dart';
import 'package:dunya_ulkeleri_flutter/providers/settings_provider.dart';
import 'package:dunya_ulkeleri_flutter/screens/conquest_online_lobby_screen.dart';
import 'package:flutter/material.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:provider/provider.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  setUp(() {
    dotenv.testLoad(fileInput: 'API_BASE_URL=http://localhost/api');
    SharedPreferences.setMockInitialValues({});
  });

  Future<void> showLobby(
    WidgetTester tester, {
    required bool host,
    String status = 'WAITING',
    bool connected = true,
    bool ready = true,
  }) async {
    tester.view.physicalSize = const Size(320, 640);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);
    final provider = ConquestMultiplayerProvider()
      ..isConnected = connected
      ..playerId = host ? 'host' : 'participant'
      ..sessionState = ConquestSessionState.fromJson({
        'hostPlayerId': 'host',
        'status': status,
        'roomCode': 'ABC123',
        'players': [
          {'playerId': 'host', 'username': 'Oyuncu', 'ready': ready},
          {'playerId': 'participant', 'username': 'Rakip', 'ready': ready},
        ],
      });
    addTearDown(provider.dispose);
    await tester.pumpWidget(
      MultiProvider(
        providers: [
          ChangeNotifierProvider.value(value: provider),
          ChangeNotifierProvider(create: (_) => SettingsProvider()),
        ],
        child: const MaterialApp(
          home: ConquestOnlineLobbyScreen(autoNavigateToGame: false),
        ),
      ),
    );
    await tester.pump();
  }

  testWidgets('ready host can start in compact lobby', (tester) async {
    await showLobby(tester, host: true);
    final button = tester.widget<ElevatedButton>(
      find.widgetWithText(ElevatedButton, 'Oyunu Başlat'),
    );
    expect(button.onPressed, isNotNull);
    expect(find.text('Rolün: Oda sahibi'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });

  testWidgets('participant cannot start or resume host game', (tester) async {
    await showLobby(tester, host: false);
    expect(find.text('Oyunu Başlat'), findsNothing);
    expect(
      tester
          .widget<ElevatedButton>(
            find.widgetWithText(ElevatedButton, 'Oda sahibini bekle'),
          )
          .onPressed,
      isNull,
    );
    expect(tester.takeException(), isNull);
    await showLobby(tester, host: false, status: 'PAUSED');
    expect(find.text('Oyuna Dön'), findsNothing);
    expect(
      find.text('Oda sahibinin oyunu devam ettirmesi bekleniyor.'),
      findsOneWidget,
    );
    expect(tester.takeException(), isNull);
  });

  for (final connected in [true, false]) {
    testWidgets('unready or disconnected host cannot start ($connected)', (
      tester,
    ) async {
      await showLobby(
        tester,
        host: true,
        connected: connected,
        ready: !connected,
      );
      expect(
        tester
            .widget<ElevatedButton>(
              find.widgetWithText(ElevatedButton, 'Oyunu Başlat'),
            )
            .onPressed,
        isNull,
      );
      expect(tester.takeException(), isNull);
    });
  }
}
