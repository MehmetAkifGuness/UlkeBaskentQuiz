import 'package:dunya_ulkeleri_flutter/services/multiplayer_history_service.dart';
import 'package:dunya_ulkeleri_flutter/services/api_exception.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  test(
    '401 is recognized even when response bytes are not valid JSON or UTF8',
    () async {
      dotenv.testLoad(fileInput: 'API_BASE_URL=http://localhost/api');
      final client = MockClient((_) async => http.Response.bytes([255], 401));
      addTearDown(client.close);
      final service = MultiplayerHistoryService(client: client);
      await expectLater(
        service.list('token'),
        throwsA(isA<ApiException>().having((e) => e.statusCode, 'status', 401)),
      );
    },
  );
}
