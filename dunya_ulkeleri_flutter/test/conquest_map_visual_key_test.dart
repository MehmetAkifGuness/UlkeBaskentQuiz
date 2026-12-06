import 'package:dunya_ulkeleri_flutter/models/conquest_session_dto.dart';
import 'package:dunya_ulkeleri_flutter/providers/conquest_multiplayer_provider.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';

void main() {
  setUpAll(() => dotenv.testLoad(fileInput: 'API_BASE_URL=http://localhost/api'));

  test('map visual key changes only for map data', () {
    final provider = ConquestMultiplayerProvider();
    provider.sessionState = ConquestSessionState.fromJson({
      'status': 'STARTED',
      'playableIsoCodes': ['TUR'],
      'conqueredCountryColors': <String, String>{},
    });
    final initial = provider.mapVisualKey;

    provider.sessionState = ConquestSessionState.fromJson({
      'status': 'PAUSED',
      'playableIsoCodes': ['TUR'],
      'conqueredCountryColors': <String, String>{},
    });
    expect(provider.mapVisualKey, initial);

    provider.sessionState = ConquestSessionState.fromJson({
      'status': 'STARTED',
      'playableIsoCodes': ['TUR'],
      'conqueredCountryColors': {'TUR': '#FF0000'},
    });
    expect(provider.mapVisualKey, isNot(initial));
  });
}
