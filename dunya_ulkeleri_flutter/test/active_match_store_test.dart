import 'package:dunya_ulkeleri_flutter/services/active_match_store.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('active match restores its mode and player identity', () {
    const match = ActiveMatch(
      kind: ActiveMatchKind.conquest,
      sessionId: 'session-1',
      playerId: 'player-1',
    );

    expect(ActiveMatch.fromJson(match.toJson()), match);
  });

  test('incomplete active match is rejected', () {
    expect(
      ActiveMatch.fromJson({
        'kind': 'duel',
        'sessionId': 'session-1',
        'playerId': '',
      }),
      isNull,
    );
  });
}
