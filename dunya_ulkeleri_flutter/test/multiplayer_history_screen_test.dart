import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:dunya_ulkeleri_flutter/models/multiplayer_match.dart';
import 'package:dunya_ulkeleri_flutter/screens/multiplayer_history_screen.dart';

void main() {
  testWidgets('loading then empty history is visible on a small screen', (
    tester,
  ) async {
    tester.view.physicalSize = const Size(320, 640);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);
    final response = Completer<List<MultiplayerMatch>>();
    await tester.pumpWidget(
      MaterialApp(
        home: MultiplayerHistoryScreen(loadMatches: () => response.future),
      ),
    );
    expect(find.byType(CircularProgressIndicator), findsOneWidget);
    response.complete([]);
    await tester.pumpAndSettle();
    expect(find.text('Henüz çevrim içi maçın yok.'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });

  testWidgets('failed history request can be retried', (tester) async {
    var attempts = 0;
    await tester.pumpWidget(
      MaterialApp(
        home: MultiplayerHistoryScreen(
          loadMatches: () async {
            if (attempts++ == 0) throw Exception('Bağlantı kesildi');
            return [];
          },
        ),
      ),
    );
    await tester.pumpAndSettle();
    expect(find.text('Bağlantı kesildi'), findsOneWidget);
    await tester.tap(find.text('Tekrar dene'));
    await tester.pumpAndSettle();
    expect(find.text('Henüz çevrim içi maçın yok.'), findsOneWidget);
  });

  testWidgets(
    'active match resumes while finished match has no resume button',
    (tester) async {
      final active = MultiplayerMatch.fromJson({
        'sessionId': 'room',
        'game': 'duel',
        'status': 'STARTED',
        'playerId': 'player',
        'score': 100,
        'updatedAt': '2026-12-06T12:00:00Z',
        'canResume': true,
      });
      final finished = MultiplayerMatch.fromJson({
        'sessionId': 'done',
        'game': 'conquest',
        'status': 'FINISHED',
        'playerId': 'player',
        'score': 200,
        'updatedAt': '2026-12-05T12:00:00Z',
        'canResume': false,
      });
      MultiplayerMatch? resumed;
      await tester.pumpWidget(
        MaterialApp(
          home: MultiplayerHistoryScreen(
            loadMatches: () async => [active, finished],
            onResume: (match) async {
              resumed = match;
            },
          ),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.text('Devam et'), findsOneWidget);
      await tester.tap(find.text('Devam et'));
      await tester.pumpAndSettle();
      expect(resumed, same(active));
    },
  );
}
