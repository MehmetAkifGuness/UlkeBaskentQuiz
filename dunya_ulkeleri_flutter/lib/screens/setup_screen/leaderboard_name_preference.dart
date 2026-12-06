import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../providers/auth_provider.dart';
import '../../providers/profile_provider.dart';
import '../../services/user.service.dart';
import '../../theme/app_theme.dart';
import '../../utils/error_message_utils.dart';
import '../../widgets/glass_card.dart';

class LeaderboardNamePreference extends StatefulWidget {
  const LeaderboardNamePreference({super.key});

  @override
  State<LeaderboardNamePreference> createState() =>
      _LeaderboardNamePreferenceState();
}

class _LeaderboardNamePreferenceState extends State<LeaderboardNamePreference> {
  final UserService _userService = UserService();
  bool _saving = false;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (!mounted) return;
      final token = context.read<AuthProvider>().token;
      final username = context.read<AuthProvider>().username;
      final profile = context.read<ProfileProvider>().profile;
      if (token != null && (profile == null || profile.username != username)) {
        context.read<ProfileProvider>().refresh(token);
      }
    });
  }

  Future<void> _changeVisibility(bool visible) async {
    if (_saving) return;
    if (visible) {
      final approved = await showDialog<bool>(
        context: context,
        builder: (dialogContext) => AlertDialog(
          title: const Text('Kullanıcı adını göster?'),
          content: const Text(
            'Kullanıcı adın tüm oyuncuların sıralama ekranında görünecek. '
            'Gerçek ad veya iletişim bilgisi içeren bir kullanıcı adı kullanma. '
            'Bu seçimi istediğin zaman kapatabilirsin.',
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(dialogContext, false),
              child: const Text('Vazgeç'),
            ),
            FilledButton(
              onPressed: () => Navigator.pop(dialogContext, true),
              child: const Text('Göster'),
            ),
          ],
        ),
      );
      if (approved != true || !mounted) return;
    }

    final token = context.read<AuthProvider>().token;
    final profileProvider = context.read<ProfileProvider>();
    if (token == null || profileProvider.profile == null) return;
    setState(() => _saving = true);
    try {
      final updated = await _userService.updateLeaderboardNameVisibility(
        token,
        visible,
      );
      if (!mounted) return;
      final current = profileProvider.profile;
      if (current != null && current.username == updated.username) {
        profileProvider.setProfile(
          current.copyWith(
            showUsernameOnLeaderboard: updated.showUsernameOnLeaderboard,
            showAvatarOnLeaderboard: updated.showAvatarOnLeaderboard,
          ),
        );
      }
    } catch (error) {
      if (mounted) {
        ScaffoldMessenger.of(
          context,
        ).showSnackBar(SnackBar(content: Text(errorMessageFrom(error))));
      }
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }

  Future<void> _changeAvatarVisibility(bool visible) async {
    if (_saving) return;
    if (visible) {
      final approved = await showDialog<bool>(
        context: context,
        builder: (dialogContext) => AlertDialog(
          title: const Text('Profil fotoğrafını göster?'),
          content: const Text(
            'Seçtiğin avatar veya yüklediğin profil fotoğrafı sıralama ekranında '
            'diğer oyunculara görünecek. İzni istediğin zaman kapatabilirsin.',
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(dialogContext, false),
              child: const Text('Vazgeç'),
            ),
            FilledButton(
              onPressed: () => Navigator.pop(dialogContext, true),
              child: const Text('Göster'),
            ),
          ],
        ),
      );
      if (approved != true || !mounted) return;
    }
    final token = context.read<AuthProvider>().token;
    final profileProvider = context.read<ProfileProvider>();
    if (token == null || profileProvider.profile == null) return;
    setState(() => _saving = true);
    try {
      final updated = await _userService.updateLeaderboardAvatarVisibility(
        token,
        visible,
      );
      if (!mounted) return;
      final current = profileProvider.profile;
      if (current != null && current.username == updated.username) {
        profileProvider.setProfile(
          current.copyWith(
            showAvatarOnLeaderboard: updated.showAvatarOnLeaderboard,
          ),
        );
      }
    } catch (error) {
      if (mounted) {
        ScaffoldMessenger.of(
          context,
        ).showSnackBar(SnackBar(content: Text(errorMessageFrom(error))));
      }
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final authUsername = context.watch<AuthProvider>().username;
    final loadedProfile = context.watch<ProfileProvider>().profile;
    final profile = loadedProfile?.username == authUsername
        ? loadedProfile
        : null;

    return GlassCard(
      padding: const EdgeInsets.all(8),
      child: Column(
        children: [
          SwitchListTile(
            title: const Text('Sıralamada kullanıcı adımı göster'),
            subtitle: Text(
              profile == null
                  ? 'Profil yükleniyor'
                  : 'Kapalıyken diğer oyuncular takma ad görür; profil fotoğrafın gizli kalır.',
            ),
            secondary: const Icon(
              Icons.visibility_outlined,
              color: AppColors.primaryBlue,
            ),
            activeThumbColor: AppColors.primaryBlue,
            value: profile?.showUsernameOnLeaderboard ?? false,
            onChanged: profile == null || _saving ? null : _changeVisibility,
          ),
          const Divider(height: 1),
          SwitchListTile(
            title: const Text('Sıralamada profil fotoğrafımı göster'),
            subtitle: Text(
              profile?.showUsernameOnLeaderboard == true
                  ? 'Diğer oyuncular seçtiğin avatarı veya yüklediğin fotoğrafı görür.'
                  : 'Önce kullanıcı adını gösterme iznini aç.',
            ),
            secondary: const Icon(
              Icons.account_circle_outlined,
              color: AppColors.primaryBlue,
            ),
            activeThumbColor: AppColors.primaryBlue,
            value: profile?.showAvatarOnLeaderboard ?? false,
            onChanged:
                profile == null || _saving || !profile.showUsernameOnLeaderboard
                ? null
                : _changeAvatarVisibility,
          ),
        ],
      ),
    );
  }
}
