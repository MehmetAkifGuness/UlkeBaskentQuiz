class MultiplayerMatch {
  final String sessionId;
  final String game;
  final String status;
  final String playerId;
  final int score;
  final DateTime updatedAt;
  final bool canResume;

  const MultiplayerMatch({
    required this.sessionId,
    required this.game,
    required this.status,
    required this.playerId,
    required this.score,
    required this.updatedAt,
    required this.canResume,
  });

  factory MultiplayerMatch.fromJson(Map<String, dynamic> json) {
    final game = json['game'] as String;
    if (game != 'duel' && game != 'conquest') {
      throw const FormatException('Bilinmeyen maç türü.');
    }
    return MultiplayerMatch(
      sessionId: json['sessionId'] as String,
      game: game,
      status: json['status'] as String,
      playerId: json['playerId'] as String,
      score: (json['score'] as num).toInt(),
      updatedAt: DateTime.parse(json['updatedAt'] as String).toLocal(),
      canResume: json['canResume'] == true,
    );
  }

  String get title => game == 'duel' ? 'Düello' : 'Fetih';
  String get statusText => switch (status) {
    'WAITING' => 'Rakip bekleniyor',
    'STARTED' => 'Devam ediyor',
    'PAUSED' => 'Duraklatıldı',
    'FINISHED' => 'Tamamlandı',
    'CANCELLED' => 'İptal edildi',
    _ => status,
  };
}
