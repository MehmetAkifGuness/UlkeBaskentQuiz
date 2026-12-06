// lib/screens/login_screen.dart
import 'dart:async';

import 'package:dunya_ulkeleri_flutter/utils/page_trasitions.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:google_sign_in/google_sign_in.dart';
import 'package:provider/provider.dart';
import '../providers/auth_provider.dart';
import '../providers/settings_provider.dart';
import '../utils/legal_links.dart';
import 'register_screen.dart';
import 'forgot_password_dialog.dart';
import 'main_screen.dart';
import '../widgets/google_button.dart';

class LoginScreen extends StatefulWidget {
  const LoginScreen({super.key});

  @override
  LoginScreenState createState() => LoginScreenState();
}

class LoginScreenState extends State<LoginScreen> {
  final TextEditingController _usernameController = TextEditingController();
  final TextEditingController _passwordController = TextEditingController();
  StreamSubscription<GoogleSignInAuthenticationEvent>? _googleEvents;
  bool _googleReady = false;
  bool _handlingGoogle = false;

  @override
  void initState() {
    super.initState();
    _initializeGoogleSignIn();
  }

  Future<void> _initializeGoogleSignIn() async {
    const configuredId = String.fromEnvironment('GOOGLE_WEB_CLIENT_ID');
    final clientId = configuredId.isNotEmpty
        ? configuredId
        : (dotenv.env['GOOGLE_WEB_CLIENT_ID'] ?? '').trim();
    if (clientId.isEmpty) return;
    try {
      await GoogleSignIn.instance.initialize(
        clientId: kIsWeb ? clientId : null,
        serverClientId: kIsWeb ? null : clientId,
      );
      if (!mounted) return;
      _googleEvents = GoogleSignIn.instance.authenticationEvents.listen((
        event,
      ) {
        if (event is GoogleSignInAuthenticationEventSignIn) {
          _finishGoogleSignIn(event.user.authentication.idToken);
        }
      });
      setState(() => _googleReady = true);
    } catch (error) {
      debugPrint('Google ile giriş başlatılamadı: $error');
    }
  }

  Future<void> _finishGoogleSignIn(String? idToken) async {
    if (_handlingGoogle || !mounted) return;
    if (idToken == null || idToken.isEmpty) {
      _showGoogleError('Google oturumu doğrulanamadı. Tekrar deneyin.');
      return;
    }
    _handlingGoogle = true;
    final auth = context.read<AuthProvider>();
    final result = await auth.loginWithGoogle(idToken);
    if (mounted) {
      if (result.token != null) {
        Navigator.pushReplacement(
          context,
          FadePageRoute(page: const MainScreen()),
        );
      } else {
        _showGoogleError(result.message ?? 'Google ile giriş başarısız.');
      }
    }
    _handlingGoogle = false;
  }

  void _showGoogleError(String message) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(message), backgroundColor: Colors.red),
    );
  }

  @override
  void dispose() {
    _googleEvents?.cancel();
    _usernameController.dispose();
    _passwordController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final authProvider = Provider.of<AuthProvider>(context);

    return Scaffold(
      appBar: AppBar(title: Text("Dünya Ülkeleri - Giriş"), centerTitle: true),
      bottomNavigationBar: SafeArea(
        child: TextButton(
          onPressed: () => openPrivacyPolicy(context),
          child: const Text('Gizlilik Politikası'),
        ),
      ),
      body: LayoutBuilder(
        builder: (context, constraints) => SingleChildScrollView(
          padding: const EdgeInsets.all(16.0),
          child: ConstrainedBox(
            constraints: BoxConstraints(
              minHeight: (constraints.maxHeight - 32).clamp(
                0.0,
                double.infinity,
              ),
            ),
            child: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                TextField(
                  controller: _usernameController,
                  decoration: InputDecoration(
                    labelText: "Kullanıcı Adı",
                    border: OutlineInputBorder(),
                    prefixIcon: Icon(Icons.person),
                  ),
                ),
                SizedBox(height: 10),
                TextField(
                  controller: _passwordController,
                  obscureText: true,
                  decoration: InputDecoration(
                    labelText: "Şifre",
                    border: OutlineInputBorder(),
                    prefixIcon: Icon(Icons.lock),
                  ),
                ),

                // --- ŞİFREMİ UNUTTUM BUTONU ---
                Align(
                  alignment: Alignment.centerRight,
                  child: TextButton(
                    onPressed: () {
                      Provider.of<SettingsProvider>(
                        context,
                        listen: false,
                      ).triggerButtonVibration();
                      showDialog(
                        context: context,
                        builder: (context) => ForgotPasswordDialog(),
                      );
                    },
                    child: Text(
                      "Şifremi Unuttum",
                      style: TextStyle(fontWeight: FontWeight.bold),
                    ),
                  ),
                ),
                SizedBox(height: 10),

                authProvider.isLoading
                    ? CircularProgressIndicator()
                    : Column(
                        children: [
                          // NORMAL GİRİŞ YAP BUTONU
                          ElevatedButton(
                            style: ElevatedButton.styleFrom(
                              minimumSize: Size(double.infinity, 50),
                            ),
                            onPressed: () async {
                              Provider.of<SettingsProvider>(
                                context,
                                listen: false,
                              ).triggerButtonVibration();

                              final result = await authProvider.login(
                                _usernameController.text,
                                _passwordController.text,
                              );

                              // 🚨 DÜZELTME BURADA: Asenkron işlem sonrası context kontrolü
                              if (!context.mounted) return;

                              if (authProvider.token != null) {
                                Navigator.pushReplacement(
                                  context,
                                  FadePageRoute(page: MainScreen()),
                                );
                              } else {
                                ScaffoldMessenger.of(context).showSnackBar(
                                  SnackBar(
                                    content: Text(
                                      result.message ?? "Giriş başarısız!",
                                    ),
                                    backgroundColor: Colors.red,
                                  ),
                                );
                              }
                            },
                            child: Text(
                              "Giriş Yap",
                              style: TextStyle(fontSize: 18),
                            ),
                          ),
                          SizedBox(height: 15),

                          if (_googleReady) ...[
                            const SizedBox(height: 15),
                            if (GoogleSignIn.instance.supportsAuthenticate())
                              OutlinedButton.icon(
                                onPressed: () async {
                                  try {
                                    await GoogleSignIn.instance.authenticate();
                                  } on GoogleSignInException catch (error) {
                                    if (error.code !=
                                            GoogleSignInExceptionCode
                                                .canceled &&
                                        context.mounted) {
                                      _showGoogleError(
                                        'Google ile giriş başlatılamadı.',
                                      );
                                    }
                                  }
                                },
                                icon: const Icon(Icons.login),
                                label: const Text('Google ile Giriş Yap'),
                                style: OutlinedButton.styleFrom(
                                  minimumSize: const Size(double.infinity, 50),
                                ),
                              )
                            else if (kIsWeb)
                              googleSignInButton(),
                          ],
                        ],
                      ),
                SizedBox(height: 20),
                TextButton(
                  onPressed: () {
                    Provider.of<SettingsProvider>(
                      context,
                      listen: false,
                    ).triggerButtonVibration();
                    Navigator.push(
                      context,
                      FadePageRoute(page: RegisterScreen()),
                    );
                  },
                  child: Text("Hesabın yok mu? Kayıt Ol"),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
