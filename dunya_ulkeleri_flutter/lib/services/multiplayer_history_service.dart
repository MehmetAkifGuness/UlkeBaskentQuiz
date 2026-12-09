import 'dart:convert';

import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:http/http.dart' as http;

import '../models/multiplayer_match.dart';
import 'api_exception.dart';

class MultiplayerHistoryService {
  final http.Client? _client;
  MultiplayerHistoryService({http.Client? client}) : _client = client;
  Future<List<MultiplayerMatch>> list(String token) async {
    final response = await (_client?.get ?? http.get)(
      Uri.parse('${dotenv.env['API_BASE_URL']}/user/multiplayer-history'),
      headers: {'Authorization': 'Bearer ${token.trim()}'},
    ).timeout(const Duration(seconds: 15));
    if (response.statusCode == 401) {
      throw const ApiException(
        statusCode: 401,
        message: 'Oturum süresi doldu. Tekrar giriş yapın.',
      );
    }
    if (response.statusCode != 200) throw ApiException.fromResponse(response);
    final rows = jsonDecode(utf8.decode(response.bodyBytes)) as List<dynamic>;
    return rows
        .map((row) => MultiplayerMatch.fromJson(row as Map<String, dynamic>))
        .toList();
  }
}
