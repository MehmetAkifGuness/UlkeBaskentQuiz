// Development prompts: docs/pdd/README.md.
// PDD-09
import 'dart:convert';

import 'package:flutter_secure_storage/flutter_secure_storage.dart';

enum ActiveMatchKind { conquest, duel }

class ActiveMatch {
  final ActiveMatchKind kind;
  final String sessionId;
  final String playerId;

  const ActiveMatch({
    required this.kind,
    required this.sessionId,
    required this.playerId,
  });

  Map<String, String> toJson() => {
    'kind': kind.name,
    'sessionId': sessionId,
    'playerId': playerId,
  };

  static ActiveMatch? fromJson(Map<String, dynamic> json) {
    final kind = ActiveMatchKind.values.where((e) => e.name == json['kind']);
    final sessionId = json['sessionId'];
    final playerId = json['playerId'];
    if (kind.isEmpty ||
        sessionId is! String ||
        sessionId.trim().isEmpty ||
        playerId is! String ||
        playerId.trim().isEmpty) {
      return null;
    }
    return ActiveMatch(
      kind: kind.first,
      sessionId: sessionId,
      playerId: playerId,
    );
  }

  @override
  bool operator ==(Object other) =>
      other is ActiveMatch &&
      other.kind == kind &&
      other.sessionId == sessionId &&
      other.playerId == playerId;

  @override
  int get hashCode => Object.hash(kind, sessionId, playerId);
}

class ActiveMatchStore {
  static const _key = 'active_multiplayer_match';
  final FlutterSecureStorage _storage;

  const ActiveMatchStore([this._storage = const FlutterSecureStorage()]);

  Future<void> save(ActiveMatch match) =>
      _storage.write(key: _key, value: jsonEncode(match.toJson()));

  Future<ActiveMatch?> read() async {
    final raw = await _storage.read(key: _key);
    if (raw == null) return null;
    try {
      final decoded = jsonDecode(raw);
      if (decoded is Map<String, dynamic>) return ActiveMatch.fromJson(decoded);
    } catch (_) {
      // Bozuk yerel kayıt geri yüklenmez.
    }
    await clear();
    return null;
  }

  Future<void> clear() => _storage.delete(key: _key);
}
