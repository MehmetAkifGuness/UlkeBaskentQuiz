part of '../conquest_online_game_screen.dart';

extension _ConquestOnlineGameNavigation on _ConquestOnlineGameScreenState {
  Future<void> _exitToMainMenu(BuildContext context) async {
    if (_isReturningToLobby) return;
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Oyundan çıkılsın mı?'),
        content: const Text('Maçtan çıkarsan hükmen mağlup sayılırsın.'),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(dialogContext).pop(false),
            child: const Text('Vazgeç'),
          ),
          TextButton(
            onPressed: () => Navigator.of(dialogContext).pop(true),
            child: const Text('Ana Menüye Çık'),
          ),
        ],
      ),
    );
    if (confirmed != true || !context.mounted) return;

    _isReturningToLobby = true;
    final provider = context.read<ConquestMultiplayerProvider>();
    final left = await provider.leaveSession(
      token: context.read<AuthProvider>().token,
    );
    if (context.mounted && left) {
      Navigator.pushAndRemoveUntil(
        context,
        FadePageRoute(page: const MainScreen()),
        (route) => false,
      );
    }
    _isReturningToLobby = false;
  }

  Future<void> _returnToLobby(BuildContext context) async {
    if (_isReturningToLobby) return;
    _isReturningToLobby = true;

    final provider = context.read<ConquestMultiplayerProvider>();
    final shouldPause = provider.isGameStarted && provider.isHost;
    final paused =
        !shouldPause ||
        await provider.pauseGame(token: context.read<AuthProvider>().token);

    if (context.mounted && paused) {
      Navigator.pushReplacement(
        context,
        FadePageRoute(
          page: const ConquestOnlineLobbyScreen(autoNavigateToGame: false),
        ),
      );
    }

    _isReturningToLobby = false;
  }
}

class _ConquestOnlineGameView extends StatelessWidget {
  final _ConquestOnlineGameScreenState state;

  const _ConquestOnlineGameView({required this.state});

  @override
  Widget build(BuildContext context) {
    final provider = context.read<ConquestMultiplayerProvider>();

    final error = context.select<ConquestMultiplayerProvider, String?>(
      (p) => p.errorMessage,
    );
    if (error != null) {
      state._showSnackOnce(error);
      provider.clearError();
    }

    final isGameFinished = context.select<ConquestMultiplayerProvider, bool>(
      (p) => p.isGameFinished,
    );
    if (isGameFinished) {
      state._showFinishedDialog(provider);
    }

    final targetName =
        context.select<ConquestMultiplayerProvider, String?>(
          (p) => p.currentTargetName,
        ) ??
        '...';
    final room =
        (context.select<ConquestMultiplayerProvider, String?>(
                  (p) => p.roomCode,
                ) ??
                '')
            .trim();
    final sessionState = context
        .select<ConquestMultiplayerProvider, ConquestSessionState?>(
          (p) => p.sessionState,
        );
    final status = (sessionState?.status ?? '').toUpperCase();
    final players = sessionState?.players ?? const [];
    final lastMessage = sessionState?.lastEventMessage?.trim();
    final isConnected = context.select<ConquestMultiplayerProvider, bool>(
      (p) => p.isConnected,
    );

    return PopScope(
      canPop: false,
      onPopInvokedWithResult: (didPop, result) async {
        if (didPop) return;
        await state._returnToLobby(context);
      },
      child: Scaffold(
        backgroundColor: Colors.transparent,
        appBar: AppBar(
          title: const Text('Online Dünya Fethi'),
          actions: [
            IconButton(
              tooltip: 'Ana Menüye Çık',
              icon: const Icon(Icons.exit_to_app_rounded),
              onPressed: () => state._exitToMainMenu(context),
            ),
            IconButton(
              tooltip: 'Lobi',
              icon: const Icon(Icons.meeting_room_outlined),
              onPressed: () => state._returnToLobby(context),
            ),
          ],
        ),
        body: GeoBackground(
          safeArea: false,
          child: ListView(
            padding: const EdgeInsets.fromLTRB(16, 12, 16, 16),
            physics: const BouncingScrollPhysics(),
            children: [
              GlassCard(
                padding: const EdgeInsets.all(14),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      'Hedef: $targetName',
                      style: const TextStyle(
                        color: AppColors.textDark,
                        fontWeight: FontWeight.w900,
                        fontSize: 18,
                      ),
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                    const SizedBox(height: 8),
                    Row(
                      children: [
                        if (room.isNotEmpty)
                          Text(
                            'Oda: $room',
                            style: const TextStyle(
                              color: AppColors.textMuted,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                        if (room.isNotEmpty) const SizedBox(width: 12),
                        Text(
                          status.isEmpty ? '...' : status,
                          style: const TextStyle(
                            color: AppColors.textMuted,
                            fontWeight: FontWeight.w800,
                          ),
                        ),
                        const Spacer(),
                        Text(
                          isConnected ? 'Bağlandı' : 'Bağlanıyor...',
                          style: TextStyle(
                            color: isConnected
                                ? Colors.greenAccent
                                : AppColors.textMuted,
                            fontWeight: FontWeight.w800,
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 10),
                    SizedBox(
                      height: 36,
                      child: Text(
                        lastMessage ?? '',
                        maxLines: 2,
                        overflow: TextOverflow.ellipsis,
                        style: const TextStyle(
                          color: AppColors.textDark,
                          fontWeight: FontWeight.w800,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 12),
              GlassCard(
                padding: const EdgeInsets.all(14),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Text(
                      'Fetih',
                      style: TextStyle(
                        color: AppColors.textDark,
                        fontWeight: FontWeight.w900,
                        fontSize: 16,
                      ),
                    ),
                    const SizedBox(height: 10),
                    if (players.isEmpty)
                      const Text(
                        'Oyuncu listesi bekleniyor...',
                        style: TextStyle(
                          color: AppColors.textMuted,
                          fontWeight: FontWeight.w700,
                        ),
                      )
                    else
                      SingleChildScrollView(
                        scrollDirection: Axis.horizontal,
                        physics: const BouncingScrollPhysics(),
                        child: Row(
                          children: [
                            for (final p in players)
                              Padding(
                                padding: const EdgeInsets.only(right: 10),
                                child: _ScoreChip(player: p),
                              ),
                          ],
                        ),
                      ),
                  ],
                ),
              ),
              const SizedBox(height: 12),
              const Text(
                'Bir ülkeye dokunarak cevabını gönder.',
                style: TextStyle(
                  color: AppColors.textMuted,
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 10),
              state._cachedMapSection ??= _ConquestOnlineGameMapSection(
                state: state,
                provider: provider,
              ),
              if (!isConnected)
                const Text(
                  'Bağlantı kuruluyor... (WebSocket)',
                  style: TextStyle(
                    color: AppColors.textMuted,
                    fontWeight: FontWeight.w700,
                  ),
                ),
            ],
          ),
        ),
      ),
    );
  }
}
