import 'package:flutter/foundation.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:google_sign_in/google_sign_in.dart';

class GoogleSignInSession {
  static Future<void>? _initialization;

  static Future<void> initialize() => _initialization ??= _initialize();

  static Future<void> _initialize() async {
    const configuredId = String.fromEnvironment('GOOGLE_WEB_CLIENT_ID');
    final clientId = configuredId.isNotEmpty
        ? configuredId
        : (dotenv.env['GOOGLE_WEB_CLIENT_ID'] ?? '').trim();
    if (clientId.isEmpty) throw StateError('Google Web Client ID eksik.');
    try {
      await GoogleSignIn.instance.initialize(
        clientId: kIsWeb ? clientId : null,
        serverClientId: kIsWeb ? null : clientId,
      );
    } catch (_) {
      _initialization = null;
      rethrow;
    }
  }

  static Future<void> signOut() async {
    await initialize();
    await GoogleSignIn.instance.signOut();
  }
}
