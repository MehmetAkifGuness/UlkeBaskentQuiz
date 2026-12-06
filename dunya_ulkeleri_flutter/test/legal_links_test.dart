import 'package:flutter_test/flutter_test.dart';
import 'package:dunya_ulkeleri_flutter/utils/legal_links.dart';

void main() {
  test('privacy URL uses the production API origin', () {
    expect(
      privacyPolicyUri('https://89.168.24.228/api?x=1'),
      Uri.parse('https://89.168.24.228/privacy'),
    );
  });

  test('privacy URL rejects missing and insecure API origins', () {
    expect(privacyPolicyUri(null), isNull);
    expect(privacyPolicyUri('http://localhost:8081/api'), isNull);
    expect(privacyPolicyUri('/api'), isNull);
  });
}
