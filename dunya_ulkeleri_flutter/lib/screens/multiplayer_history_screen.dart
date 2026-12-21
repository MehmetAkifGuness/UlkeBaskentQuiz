// Development prompts: docs/pdd/README.md.
// PDD-16
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../models/multiplayer_match.dart';
import '../providers/auth_provider.dart';
import '../providers/conquest_multiplayer_provider.dart';
import '../providers/duel_provider.dart';
import '../services/active_match_store.dart';
import '../services/api_exception.dart';
import '../services/multiplayer_history_service.dart';
import '../utils/error_message_utils.dart';
import '../utils/page_trasitions.dart';
import 'conquest_online_game_screen.dart';
import 'conquest_online_lobby_screen.dart';
import 'duel_game_screen.dart';
import 'login_screen.dart';

class MultiplayerHistoryScreen extends StatefulWidget {
  final Future<List<MultiplayerMatch>> Function()? loadMatches;
  final Future<void> Function(MultiplayerMatch)? onResume;

  const MultiplayerHistoryScreen({super.key, this.loadMatches, this.onResume});

  @override
  State<MultiplayerHistoryScreen> createState() =>
      _MultiplayerHistoryScreenState();
}

class _MultiplayerHistoryScreenState extends State<MultiplayerHistoryScreen> {
  Future<List<MultiplayerMatch>>? _future;
  bool _resuming = false;

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    _future ??= _load();
  }

  Future<List<MultiplayerMatch>> _load() async {
    final requestedToken = widget.loadMatches == null
        ? context.read<AuthProvider>().token
        : null;
    try {
      if (widget.loadMatches != null) return await widget.loadMatches!();
      if (requestedToken == null) {
        throw Exception('Maç geçmişi için giriş yapın.');
      }
      return await MultiplayerHistoryService().list(requestedToken);
    } on ApiException catch (error) {
      if (error.statusCode == 401 && mounted) {
        final auth = context.read<AuthProvider>();
        if (requestedToken == null || auth.token == requestedToken) {
          await auth.logout();
          if (mounted) {
            Navigator.of(context).pushAndRemoveUntil(
              FadePageRoute(page: const LoginScreen()),
              (_) => false,
            );
          }
        }
      }
      rethrow;
    }
  }

  Future<void> _refresh() async {
    final future = _load();
    setState(() {
      _future = future;
    });
    try {
      await future;
    } catch (_) {
      /* FutureBuilder displays the error. */
    }
  }

  Future<void> _resume(MultiplayerMatch match) async {
    setState(() => _resuming = true);
    try {
      if (widget.onResume != null) {
        await widget.onResume!(match);
      } else {
        await _restore(match);
      }
    } catch (error) {
      if (mounted) {
        ScaffoldMessenger.of(
          context,
        ).showSnackBar(SnackBar(content: Text(errorMessageFrom(error))));
      }
    } finally {
      if (mounted) setState(() => _resuming = false);
    }
  }

  Future<void> _restore(MultiplayerMatch match) async {
    final auth = context.read<AuthProvider>();
    final token = auth.token;
    final username = auth.username;
    if (token == null || username == null) {
      throw Exception('Tekrar giriş yapın.');
    }
    final active = ActiveMatch(
      kind: match.game == 'duel'
          ? ActiveMatchKind.duel
          : ActiveMatchKind.conquest,
      sessionId: match.sessionId,
      playerId: match.playerId,
    );
    final duel = context.read<DuelProvider>();
    final conquest = context.read<ConquestMultiplayerProvider>();
    final restored = match.game == 'duel'
        ? await duel.restoreSession(active, token: token, username: username)
        : await conquest.restoreSession(
            active,
            token: token,
            username: username,
          );
    if (restored != true) {
      throw Exception(
        restored == false
            ? 'Bu maç artık devam ettirilemiyor. Listeyi yenileyin.'
            : 'Maça bağlanılamadı. Tekrar deneyin.',
      );
    }
    await ActiveMatchStore().save(active);
    if (!mounted) return;
    final Widget page = match.game == 'duel'
        ? const DuelGameScreen()
        : conquest.isGameStarted
        ? const ConquestOnlineGameScreen()
        : const ConquestOnlineLobbyScreen(autoNavigateToGame: false);
    await Navigator.of(context).push(FadePageRoute(page: page));
    if (mounted) await _refresh();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Çevrim İçi Maçlarım')),
      body: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 760),
          child: FutureBuilder<List<MultiplayerMatch>>(
            future: _future,
            builder: (context, snapshot) {
              if (snapshot.connectionState == ConnectionState.waiting) {
                return const Center(child: CircularProgressIndicator());
              }
              if (snapshot.hasError) {
                return Center(
                  child: Padding(
                    padding: const EdgeInsets.all(24),
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Text(
                          errorMessageFrom(snapshot.error!),
                          textAlign: TextAlign.center,
                        ),
                        const SizedBox(height: 16),
                        FilledButton(
                          onPressed: _refresh,
                          child: const Text('Tekrar dene'),
                        ),
                      ],
                    ),
                  ),
                );
              }
              final matches = snapshot.data ?? [];
              return RefreshIndicator(
                onRefresh: _refresh,
                child: ListView(
                  physics: const AlwaysScrollableScrollPhysics(),
                  padding: const EdgeInsets.all(16),
                  children: matches.isEmpty
                      ? [
                          const Padding(
                            padding: EdgeInsets.all(32),
                            child: Text(
                              'Henüz çevrim içi maçın yok.',
                              textAlign: TextAlign.center,
                            ),
                          ),
                        ]
                      : matches.map((match) {
                          final date = match.updatedAt;
                          final dateText =
                              '${date.day.toString().padLeft(2, '0')}.${date.month.toString().padLeft(2, '0')}.${date.year}';
                          return Card(
                            child: ListTile(
                              title: Text(
                                '${match.title} · ${match.score} puan',
                              ),
                              subtitle: Text('${match.statusText}\n$dateText'),
                              isThreeLine: true,
                              trailing: match.canResume
                                  ? TextButton(
                                      onPressed: _resuming
                                          ? null
                                          : () => _resume(match),
                                      child: const Text('Devam et'),
                                    )
                                  : null,
                            ),
                          );
                        }).toList(),
                ),
              );
            },
          ),
        ),
      ),
    );
  }
}
