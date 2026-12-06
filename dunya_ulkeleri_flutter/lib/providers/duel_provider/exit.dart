part of '../duel_provider.dart';

extension DuelProviderExit on DuelProvider {
  Future<bool> leaveSession({String? token}) async {
    final sid = sessionId;
    final pid = playerId;

    if (sid != null && pid != null) {
      final effectiveToken = token?.trim();
      if (effectiveToken == null || effectiveToken.isEmpty) {
        errorMessage = 'Çıkış için oturum bilgisi gerekli.';
        _emit();
        return false;
      }
      try {
        await _apiService.leaveSession(
          sessionId: sid,
          playerId: pid,
          token: effectiveToken,
        );
      } catch (e) {
        errorMessage = errorMessageFrom(e);
        _emit();
        return false;
      }
    }

    _stopQuickMatchPolling();
    try {
      await _activeMatchStore.clear();
    } catch (_) {
      // The server has already accepted the exit; stale recovery is checked on launch.
    }
    _wsService.disconnect();
    isConnected = false;
    isLoading = false;
    _connectingSessionId = null;

    sessionId = null;
    roomCode = null;
    playerId = null;
    category = null;
    mode = null;
    sessionState = null;
    errorMessage = null;
    isQuickMatchMode = false;
    _myAnswerCorrectByRound.clear();

    _emit();
    return true;
  }
}
