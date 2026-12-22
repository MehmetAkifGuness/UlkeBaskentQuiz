// Development prompts: docs/pdd/README.md.
// PDD-09
// lib/services/user.service.dart
import 'dart:convert';
import 'dart:typed_data';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:http/http.dart' as http;
import 'package:http_parser/http_parser.dart';
import '../models/auth_model.dart';
import '../models/user_profile_model.dart';
import '../models/league_leaderboard_model.dart';
import '../models/recent_session_model.dart';
import 'api_exception.dart';

// 🚨 YENİ İMPORTLAR: Yönlendirme ve yetki temizliği için gerekli
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../providers/auth_provider.dart';
import '../app/navigation.dart'; // navigatorKey için
import '../screens/login_screen.dart';

class UserService {
  final String baseUrl = "${dotenv.env['API_BASE_URL']}/user";

  // 🚨 YENİ EKLENDİ: Token süresi dolduğunda tüm sistemi temizleyip Login'e atan fonksiyon
  void _handleUnauthorized(String rejectedToken) {
    final context = navigatorKey.currentContext;
    if (context == null) return;
    final auth = Provider.of<AuthProvider>(context, listen: false);
    // A delayed response from an older token must not close a newer session.
    if (auth.token != rejectedToken) return;

    auth.logout();
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(
        content: Text("Oturum süresi doldu. Lütfen tekrar giriş yapın."),
        backgroundColor: Colors.redAccent,
        duration: Duration(seconds: 3),
      ),
    );
    navigatorKey.currentState?.pushAndRemoveUntil(
      MaterialPageRoute(builder: (context) => LoginScreen()),
      (route) => false,
    );
  }

  Future<UserProfileModel?> getUserProfile(String token) async {
    final response = await http.get(
      Uri.parse('$baseUrl/profile'),
      headers: {'Authorization': 'Bearer $token'},
    );

    // 🚨 YENİ EKLENDİ
    if (response.statusCode == 401) {
      _handleUnauthorized(token);
      return null;
    }

    if (response.statusCode == 200) {
      return UserProfileModel.fromJson(
        json.decode(utf8.decode(response.bodyBytes)),
      );
    } else {
      return null;
    }
  }

  Future<UserProfileModel> updateLeaderboardNameVisibility(
    String token,
    bool visible,
  ) async {
    final response = await http.put(
      Uri.parse('$baseUrl/leaderboard-name-visibility'),
      headers: {
        'Authorization': 'Bearer $token',
        'Content-Type': 'application/json',
      },
      body: jsonEncode(visible),
    );
    if (response.statusCode == 401) {
      _handleUnauthorized(token);
    }
    if (response.statusCode != 200) {
      throw ApiException.fromResponse(response);
    }
    return UserProfileModel.fromJson(
      Map<String, dynamic>.from(json.decode(utf8.decode(response.bodyBytes))),
    );
  }

  Future<UserProfileModel> updateLeaderboardAvatarVisibility(
    String token,
    bool visible,
  ) async {
    final response = await http.put(
      Uri.parse('$baseUrl/leaderboard-avatar-visibility'),
      headers: {
        'Authorization': 'Bearer $token',
        'Content-Type': 'application/json',
      },
      body: jsonEncode(visible),
    );
    if (response.statusCode == 401) _handleUnauthorized(token);
    if (response.statusCode != 200) throw ApiException.fromResponse(response);
    return UserProfileModel.fromJson(
      Map<String, dynamic>.from(json.decode(utf8.decode(response.bodyBytes))),
    );
  }

  Future<Uint8List?> getCustomAvatarBytes(String token, String username) async {
    final response = await http.get(
      Uri.parse('$baseUrl/avatar/image/${Uri.encodeComponent(username)}'),
      headers: {'Authorization': 'Bearer $token'},
    );

    if (response.statusCode == 401) {
      _handleUnauthorized(token);
      return null;
    }

    if (response.statusCode == 200) {
      return response.bodyBytes;
    }

    if (response.statusCode == 404) {
      return null;
    }

    throw ApiException.fromResponse(response);
  }

  // 1. Profil için Kendi Kategori Skorlarımı Getir
  Future<Map<String, int>> getMyCategoryScores(String token) async {
    final response = await http.get(
      Uri.parse('$baseUrl/my-category-scores'),
      headers: {'Authorization': 'Bearer $token'},
    );

    // 🚨 YENİ EKLENDİ
    if (response.statusCode == 401) {
      _handleUnauthorized(token);
      throw ApiException.fromResponse(response);
    }

    if (response.statusCode == 200) {
      Map<String, dynamic> jsonResponse = json.decode(
        utf8.decode(response.bodyBytes),
      );
      return jsonResponse.map((key, value) => MapEntry(key, value as int));
    }

    throw ApiException.fromResponse(response);
  }

  Future<List<RecentSessionModel>> getRecentSessions(
    String token, {
    int limit = 3,
  }) async {
    final response = await http.get(
      Uri.parse('$baseUrl/recent-sessions?limit=$limit'),
      headers: {'Authorization': 'Bearer $token'},
    );

    if (response.statusCode == 401) {
      _handleUnauthorized(token);
      throw ApiException.fromResponse(response);
    }

    if (response.statusCode == 200) {
      final List<dynamic> jsonResponse = json.decode(
        utf8.decode(response.bodyBytes),
      );
      return jsonResponse
          .whereType<Map>()
          .map((e) => RecentSessionModel.fromJson(Map<String, dynamic>.from(e)))
          .toList();
    }

    throw ApiException.fromResponse(response);
  }

  // 2. Seçilen Kategoriye Göre Liderlik Tablosunu Getir
  // --- LİDERLİK TABLOSUNU ÇEK ---
  // 🚨 YENİ: mode parametresini ekledik
  Future<List<Map<String, dynamic>>> getCategoryLeaderboard(
    String token,
    String category,
    String mode,
  ) async {
    final response = await http.get(
      Uri.parse('$baseUrl/leaderboard/$category?mode=$mode'),
      headers: {'Authorization': 'Bearer $token'},
    );

    if (response.statusCode == 401) {
      _handleUnauthorized(token);
      throw ApiException.fromResponse(response);
    }

    if (response.statusCode == 200) {
      List jsonResponse = json.decode(utf8.decode(response.bodyBytes));
      return List<Map<String, dynamic>>.from(jsonResponse);
    }

    throw ApiException.fromResponse(response);
  }

  Future<LeagueLeaderboardModel> getLeagueLeaderboard(String token) async {
    final response = await http.get(
      Uri.parse('$baseUrl/league-leaderboard'),
      headers: {'Authorization': 'Bearer $token'},
    );

    if (response.statusCode == 401) {
      _handleUnauthorized(token);
      throw ApiException.fromResponse(response);
    }

    if (response.statusCode == 200) {
      return LeagueLeaderboardModel.fromJson(
        Map<String, dynamic>.from(json.decode(utf8.decode(response.bodyBytes))),
      );
    }

    throw ApiException.fromResponse(response);
  }

  // Hata Defterini Getir
  Future<List<dynamic>> getMistakes(String token) async {
    final response = await http
        .get(
          Uri.parse('$baseUrl/mistakes'),
          headers: {'Authorization': 'Bearer $token'},
        )
        .timeout(const Duration(seconds: 15));

    if (response.statusCode == 401) {
      _handleUnauthorized(token);
      throw ApiException.fromResponse(response);
    }

    if (response.statusCode == 200) {
      return json.decode(utf8.decode(response.bodyBytes));
    }

    throw ApiException.fromResponse(response);
  }

  // Öğrenilen Hatayı Sil
  Future<bool> removeMistake(String token, int questionId) async {
    final response = await http.delete(
      Uri.parse('$baseUrl/mistakes/$questionId'),
      headers: {'Authorization': 'Bearer $token'},
    );

    if (response.statusCode == 401) {
      _handleUnauthorized(token);
      throw ApiException.fromResponse(response);
    }

    if (response.statusCode == 200) {
      return true;
    }

    throw ApiException.fromResponse(response);
  }

  // --- 🚨 AVATAR GÜNCELLEME SERVİSİ ---
  Future<bool> updateAvatar(String token, int avatarId) async {
    final response = await http.put(
      Uri.parse('$baseUrl/avatar/$avatarId'),
      headers: {'Authorization': 'Bearer $token'},
    );

    if (response.statusCode == 401) {
      _handleUnauthorized(token);
      throw ApiException.fromResponse(response);
    }

    if (response.statusCode == 200) {
      return true;
    }

    throw ApiException.fromResponse(response);
  }

  Future<AuthModel> updateUsername(String token, String newUsername) async {
    final response = await http.put(
      Uri.parse('$baseUrl/username'),
      headers: {
        'Authorization': 'Bearer $token',
        'Content-Type': 'application/json',
      },
      body: jsonEncode({'username': newUsername}),
    );

    if (response.statusCode == 401) {
      _handleUnauthorized(token);
      throw ApiException.fromResponse(response);
    }

    if (response.statusCode == 200) {
      return AuthModel.fromJson(json.decode(utf8.decode(response.bodyBytes)));
    }

    throw ApiException.fromResponse(response);
  }

  Future<bool> uploadCustomAvatar(
    String token,
    Uint8List bytes, {
    required String filename,
    required String contentType,
  }) async {
    final uri = Uri.parse('$baseUrl/avatar/upload');

    final request = http.MultipartRequest('POST', uri);
    request.headers['Authorization'] = 'Bearer $token';

    request.files.add(
      http.MultipartFile.fromBytes(
        'avatar',
        bytes,
        filename: filename,
        contentType: MediaType.parse(contentType),
      ),
    );

    final streamed = await request.send();
    final response = await http.Response.fromStream(streamed);

    if (response.statusCode == 401) {
      _handleUnauthorized(token);
      return false;
    }

    if (response.statusCode == 200) {
      return true;
    }

    throw ApiException.fromResponse(response);
  }

  Future<bool> clearCustomAvatar(String token) async {
    final response = await http.delete(
      Uri.parse('$baseUrl/avatar/custom'),
      headers: {'Authorization': 'Bearer $token'},
    );

    if (response.statusCode == 401) {
      _handleUnauthorized(token);
      return false;
    }

    return response.statusCode == 204;
  }

  Future<void> deleteAccount(String token) async {
    final response = await http.delete(
      Uri.parse('$baseUrl/account'),
      headers: {'Authorization': 'Bearer $token'},
    );

    if (response.statusCode == 401) {
      _handleUnauthorized(token);
      throw ApiException.fromResponse(response);
    }

    if (response.statusCode == 204) {
      return;
    }

    throw ApiException.fromResponse(response);
  }
}
