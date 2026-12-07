import 'package:dunya_ulkeleri_flutter/models/game_status_model.dart';
import 'package:dunya_ulkeleri_flutter/providers/auth_provider.dart';
import 'package:dunya_ulkeleri_flutter/providers/game_provider.dart';
import 'package:dunya_ulkeleri_flutter/providers/settings_provider.dart';
import 'package:dunya_ulkeleri_flutter/screens/game_screen.dart';
import 'package:flutter/material.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:provider/provider.dart';
import 'package:shared_preferences/shared_preferences.dart';

class _FlagGameProvider extends GameProvider {
  @override
  GameStatusModel get status => GameStatusModel(
    currentScore: 100,
    remainingLives: 3,
    countryName: 'Almanya',
    questionText: 'Bu bayrak hangi ülkeye ait?',
    options: const [
      'Almanya',
      'Birleşik Krallık',
      'Kuzey Makedonya',
      'Belarus',
    ],
    message: 'Oyun Devam Ediyor...',
    ghostName: 'Rakip',
    ghostScore: 200,
    totalQuestions: 44,
    remainingQuestions: 43,
  );
}

void main() {
  testWidgets('flag question fits a compact phone viewport', (tester) async {
    SharedPreferences.setMockInitialValues({});
    dotenv.testLoad(fileInput: 'API_BASE_URL=http://localhost/api');
    tester.view.physicalSize = const Size(360, 780);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(
      MultiProvider(
        providers: [
          ChangeNotifierProvider<GameProvider>(
            create: (_) => _FlagGameProvider(),
          ),
          ChangeNotifierProvider(create: (_) => AuthProvider()),
          ChangeNotifierProvider(create: (_) => SettingsProvider()),
        ],
        child: const MaterialApp(
          home: GameScreen(
            category: 'Avrupa',
            mode: 'FLAG_TO_COUNTRY',
            isContinuing: true,
          ),
        ),
      ),
    );
    await tester.pump();
    expect(tester.takeException(), isNull);
  });
}
