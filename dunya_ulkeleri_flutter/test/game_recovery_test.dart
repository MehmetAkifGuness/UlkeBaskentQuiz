import 'dart:io';
import 'package:dunya_ulkeleri_flutter/models/game_status_model.dart';
import 'package:dunya_ulkeleri_flutter/providers/game_provider.dart';
import 'package:dunya_ulkeleri_flutter/services/game_service.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';

GameStatusModel question(String country) => GameStatusModel(
  sessionId: 1,
  currentScore: 0,
  remainingLives: 3,
  countryName: country,
  questionText: '$country başkenti?',
  options: const ['Berlin', 'Paris', 'Roma', 'Atina'],
);

class LostResponseService extends GameService {
  int writes = 0;
  GameStatusModel? remote = question('Almanya');
  bool failStart = false;
  @override
  Future<GameStatusModel> startGame(
    String token,
    String category,
    String mode,
  ) async {
    if (failStart) throw const SocketException('Start response lost');
    return remote!;
  }

  @override
  Future<GameStatusModel> makeGuess(
    String token,
    int sessionId,
    String capital,
    double timeTaken,
  ) async {
    writes++;
    throw const SocketException('Response lost after commit');
  }

  @override
  Future<GameStatusModel?> checkActiveGame(String token) async => remote;
}

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  setUp(() {
    SharedPreferences.setMockInitialValues({});
    dotenv.testLoad(fileInput: 'API_BASE_URL=http://localhost/api');
  });

  test(
    'uncertain answer stays blocked until a different server question is loaded',
    () async {
      final service = LostResponseService();
      final provider = GameProvider(gameService: service);
      addTearDown(provider.dispose);
      await provider.startNewGame('token', 'Dünya', 'COUNTRY_TO_CAPITAL');
      await provider.sendGuess(
        'token',
        'Berlin',
        playSound: false,
        vibrate: false,
      );
      expect(provider.needsRecovery, isTrue);
      final reopened = GameProvider(gameService: service);
      addTearDown(reopened.dispose);
      await Future<void>.delayed(Duration.zero);
      expect(reopened.needsRecovery, isTrue);
      await provider.sendGuess(
        'token',
        'Berlin',
        playSound: false,
        vibrate: false,
      );
      expect(service.writes, 1);
      await provider.checkAndLoadActiveGame('token');
      expect(provider.needsRecovery, isTrue);
      service.remote = question('Fransa');
      await provider.checkAndLoadActiveGame('token');
      expect(provider.needsRecovery, isFalse);
      expect(provider.status?.countryName, 'Fransa');
    },
  );

  test(
    'failed start with no active remote game clears recovery after a read',
    () async {
      final service = LostResponseService()..failStart = true;
      final provider = GameProvider(gameService: service);
      addTearDown(provider.dispose);
      await provider.startNewGame('token', 'Dünya', 'COUNTRY_TO_CAPITAL');
      expect(provider.needsRecovery, isTrue);
      service.remote = null;
      await provider.checkAndLoadActiveGame('token');
      expect(provider.needsRecovery, isFalse);
    },
  );
}
