import 'package:flutter/material.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:url_launcher/url_launcher.dart';

Uri? privacyPolicyUri(String? apiBaseUrl) {
  final base = Uri.tryParse(apiBaseUrl?.trim() ?? '');
  if (base == null || base.scheme != 'https' || base.host.isEmpty) return null;
  return Uri.parse('${base.origin}/privacy');
}

Future<void> openPrivacyPolicy(BuildContext context) async {
  final uri = privacyPolicyUri(dotenv.env['API_BASE_URL']);
  try {
    if (uri != null &&
        await launchUrl(uri, mode: LaunchMode.externalApplication)) {
      return;
    }
  } catch (_) {
    // A missing browser or platform failure is shown below.
  }
  if (context.mounted) {
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('Gizlilik politikası açılamadı.')),
    );
  }
}
