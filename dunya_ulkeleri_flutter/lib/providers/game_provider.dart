// Development prompts: docs/pdd/README.md.
// PDD-12
// lib/providers/game_provider.dart
import 'dart:async';
import 'dart:convert'; // 🚨 JSON işlemleri için
import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart'; // 🚨 Hafıza için
import '../models/game_status_model.dart';
import '../services/game_service.dart';
import 'package:audioplayers/audioplayers.dart'; // 🚨 Ses için eklendi
import 'package:vibration/vibration.dart'; // 🚨 YENİ EKLENDİ (Gerçek titreşim motoru için)
import '../app/navigation.dart'; // 🚨 YENİ: navigatorKey için eklendi
import '../utils/error_message_utils.dart';
import '../services/api_exception.dart';

class GameProvider with ChangeNotifier {
  final GameService _gameService;
  GameStatusModel? _status;
  bool _isLoading = false;
  String? _uncertainQuestion;

  bool _showResult = false;
  String? _selectedAnswer;
  String? _correctAnswer;

  // ⏱️ --- KRONOMETRE DEĞİŞKENLERİ ---
  final Stopwatch _stopwatch = Stopwatch();
  Timer? _uiTimer;
  String _formattedTime = "00.00";
  String get formattedTime => _formattedTime;
  // ----------------------------------

  GameStatusModel? get status => _status;
  bool get isLoading => _isLoading;
  bool get showResult => _showResult;
  bool get needsRecovery =>
      _uncertainQuestion != null && !_showResult && !_isLoading;
  String _questionKey(GameStatusModel? value) => jsonEncode([
    value?.sessionId,
    value?.countryName,
    value?.questionText,
    value?.currentScore,
    value?.remainingLives,
    value?.remainingQuestions,
  ]);
  String? get selectedAnswer => _selectedAnswer;
  String? get correctAnswer => _correctAnswer;

  GameProvider({GameService? gameService})
    : _gameService = gameService ?? GameService() {
    _loadSavedGame();
  }

  Future<void> _loadSavedGame() async {
    final prefs = await SharedPreferences.getInstance();
    _uncertainQuestion = prefs.getString('uncertain_game_question');
    final savedGame = prefs.getString('saved_game_status');
    if (savedGame != null) {
      try {
        _status = GameStatusModel.fromJson(jsonDecode(savedGame));
        notifyListeners();
      } catch (e) {
        debugPrint("Kayıtlı oyun yüklenirken hata: $e");
      }
    } else if (_uncertainQuestion != null) {
      notifyListeners();
    }
  }

  Future<void> _saveGameLocally() async {
    final prefs = await SharedPreferences.getInstance();
    if (_uncertainQuestion == null) {
      await prefs.remove('uncertain_game_question');
    } else {
      await prefs.setString('uncertain_game_question', _uncertainQuestion!);
    }
    if (_status == null || _status?.finished == true) {
      await prefs.remove('saved_game_status');
    } else {
      await prefs.setString('saved_game_status', jsonEncode(_status!.toJson()));
    }
  }

  void _startStopwatch({bool reset = true}) {
    if (reset) _stopwatch.reset();
    _stopwatch.start();
    _uiTimer?.cancel();

    _uiTimer = Timer.periodic(Duration(milliseconds: 30), (timer) {
      final elapsed = _stopwatch.elapsedMilliseconds;
      int seconds = (elapsed / 1000).truncate();
      int ms = (elapsed % 1000 ~/ 10);

      _formattedTime =
          '${seconds.toString().padLeft(2, '0')}.${ms.toString().padLeft(2, '0')}';
      notifyListeners();
    });
  }

  void _stopStopwatch() {
    _stopwatch.stop();
    _uiTimer?.cancel();
  }

  Future<void> startNewGame(String token, String category, String mode) async {
    _isLoading = true;
    _showResult = false;
    notifyListeners();
    try {
      _uncertainQuestion = _questionKey(_status);
      await _saveGameLocally();
      _status = await _gameService.startGame(token, category, mode);
      _uncertainQuestion = null;
      await _saveGameLocally();
      _startStopwatch();
    } catch (e) {
      debugPrint("Oyun başlatma hatası: $e");
      if (e is ApiException && [400, 403, 404, 422].contains(e.statusCode)) {
        _uncertainQuestion = null;
        await _saveGameLocally();
      }
      final message = errorMessageFrom(e);
      if (navigatorKey.currentContext != null) {
        ScaffoldMessenger.of(navigatorKey.currentContext!).showSnackBar(
          SnackBar(
            content: Text(message),
            backgroundColor: Colors.redAccent,
            behavior: SnackBarBehavior.floating,
          ),
        );
      }
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<void> sendGuess(
    String token,
    String capital, {
    bool playSound = true,
    bool vibrate = true,
  }) async {
    if (_status?.sessionId == null ||
        _showResult ||
        _isLoading ||
        _uncertainQuestion != null) {
      return;
    }

    _stopStopwatch();
    double timeTakenInSeconds = _stopwatch.elapsedMilliseconds / 1000.0;

    _selectedAnswer = capital;
    _showResult = true;
    notifyListeners();

    try {
      _uncertainQuestion = _questionKey(_status);
      await _saveGameLocally();
      var nextStatus = await _gameService.makeGuess(
        token,
        _status!.sessionId!,
        capital,
        timeTakenInSeconds,
      );

      _correctAnswer = nextStatus.lastCorrectAnswer;
      notifyListeners();

      bool isCorrect = (_selectedAnswer == _correctAnswer);

      if (playSound) {
        final player = AudioPlayer();
        if (isCorrect) {
          player.play(AssetSource('sounds/correct.mp3'));
        } else {
          player.play(AssetSource('sounds/wrong.mp3'));
        }
      }

      if (vibrate) {
        bool? hasVibrator = await Vibration.hasVibrator();
        if (hasVibrator == true) {
          if (isCorrect) {
            Vibration.vibrate(duration: 100);
          } else {
            Vibration.vibrate(duration: 400);
          }
        }
      }

      await Future.delayed(Duration(milliseconds: 1500));

      _status = nextStatus;
      _uncertainQuestion = null;
      _showResult = false;
      _selectedAnswer = null;
      _correctAnswer = null;

      await _saveGameLocally();

      if (_status?.finished == false) {
        _startStopwatch();
      }

      notifyListeners();
    } catch (e) {
      debugPrint("💥 FLUTTER HATASI (sendGuess): $e");
      if (e is ApiException && [400, 403, 404, 422].contains(e.statusCode)) {
        _uncertainQuestion = null;
        if (_status?.finished == false) _startStopwatch(reset: false);
      }
      await _saveGameLocally();

      // 🚨 ÇÖZÜM 1: İnternet koptuğunda SARI BEKLEME BUTONUNU SIFIRLA
      _showResult = false;
      _selectedAnswer = null;
      _correctAnswer = null;

      // 🚨 ÇÖZÜM 2: Ekranda bir hata mesajı göster
      if (navigatorKey.currentContext != null) {
        final message = errorMessageFrom(e);
        ScaffoldMessenger.of(navigatorKey.currentContext!).showSnackBar(
          SnackBar(
            content: Text(message),
            backgroundColor: Colors.redAccent,
            behavior: SnackBarBehavior.floating,
            duration: Duration(seconds: 3),
          ),
        );
      }

      notifyListeners();
    }
  }

  void resetGame() {
    _uncertainQuestion = null;
    _status = null;
    _isLoading = false;
    _stopStopwatch();
    _formattedTime = "00.00";
    _saveGameLocally();
    notifyListeners();
  }

  @override
  void dispose() {
    _uiTimer?.cancel();
    super.dispose();
  }

  // 🚨 YENİ EKLENDİ: Ana sayfada çağrılacak olan senkronizasyon metodu
  Future<void> checkAndLoadActiveGame(String token) async {
    try {
      final activeGame = await _gameService.checkActiveGame(token);

      if (activeGame != null) {
        final wasRecovering = _uncertainQuestion != null;
        if (_uncertainQuestion != _questionKey(activeGame)) {
          _uncertainQuestion = null;
        }
        // Backend'de yarım kalan oyun varsa, hemen ekrana yükle!
        _status = activeGame;
        await _saveGameLocally();
        if (wasRecovering && _uncertainQuestion == null) _startStopwatch();
      } else {
        _uncertainQuestion = null;
        // Backend'de oyun yoksa (bitmiş veya temizlenmişse), ve telefonda "Kaldığın yerden devam et" görünüyorsa onu SİL!
        if (_status != null) {
          _status = null;
        }
        await _saveGameLocally();
      }
      notifyListeners();
    } catch (e) {
      debugPrint("Senkronizasyon başarısız: $e");
      if (navigatorKey.currentContext != null) {
        ScaffoldMessenger.of(navigatorKey.currentContext!).showSnackBar(
          const SnackBar(
            content: Text(
              "Sunucuya ulaşılamadı. Lütfen backend'in çalıştığını ve `.env` içindeki API_BASE_URL'i kontrol edin.",
            ),
            backgroundColor: Colors.redAccent,
            behavior: SnackBarBehavior.floating,
            duration: Duration(seconds: 4),
          ),
        );
      }
    }
  }
}
