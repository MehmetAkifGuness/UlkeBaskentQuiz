import 'package:dunya_ulkeleri_flutter/models/user_profile_model.dart';
import 'package:dunya_ulkeleri_flutter/providers/auth_provider.dart';
import 'package:dunya_ulkeleri_flutter/providers/profile_provider.dart';
import 'package:dunya_ulkeleri_flutter/screens/setup_screen/leaderboard_name_preference.dart';
import 'package:flutter/material.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:provider/provider.dart';

class _SignedInAuthProvider extends AuthProvider {
  @override
  String? get username => 'oyuncu';

  @override
  String? get token => 'test-token';
}

void main() {
  setUpAll(() => dotenv.testLoad(fileInput: 'API_BASE_URL=http://localhost/api'));

  testWidgets('leaderboard name stays private when disclosure is canceled',
      (tester) async {
    final profile = ProfileProvider()
      ..setProfile(UserProfileModel.fromJson(const {'username': 'oyuncu'}));
    await tester.pumpWidget(
      MultiProvider(
        providers: [
          ChangeNotifierProvider<AuthProvider>(create: (_) => _SignedInAuthProvider()),
          ChangeNotifierProvider<ProfileProvider>.value(value: profile),
        ],
        child: const MaterialApp(
          home: Scaffold(body: LeaderboardNamePreference()),
        ),
      ),
    );

    await tester.tap(find.byType(SwitchListTile).first);
    await tester.pumpAndSettle();
    expect(find.text('Kullanıcı adını göster?'), findsOneWidget);
    expect(profile.profile!.showUsernameOnLeaderboard, isFalse);

    await tester.tap(find.text('Vazgeç'));
    await tester.pumpAndSettle();
    expect(profile.profile!.showUsernameOnLeaderboard, isFalse);
    expect(tester.widget<SwitchListTile>(find.byType(SwitchListTile).first).value,
        isFalse);
    expect(tester.widget<SwitchListTile>(find.byType(SwitchListTile).last).onChanged,
        isNull);
  });
}
