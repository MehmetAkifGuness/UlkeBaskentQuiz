part of '../conquest_online_entry_screen.dart';

class _ConquestOnlineEntryContent extends StatelessWidget {
  final bool isBusy;
  final bool isUsernameLocked;
  final List<String> continentFilters;
  final String selectedContinent;
  final ValueChanged<String> onContinentChanged;
  final TextEditingController createUsernameController;
  final TextEditingController joinUsernameController;
  final TextEditingController roomCodeController;
  final VoidCallback onQuickGame;
  final VoidCallback onCreateRoom;
  final VoidCallback onJoinRoom;

  const _ConquestOnlineEntryContent({
    required this.isBusy,
    required this.isUsernameLocked,
    required this.continentFilters,
    required this.selectedContinent,
    required this.onContinentChanged,
    required this.createUsernameController,
    required this.joinUsernameController,
    required this.roomCodeController,
    required this.onQuickGame,
    required this.onCreateRoom,
    required this.onJoinRoom,
  });

  @override
  Widget build(BuildContext context) {
    return ListView(
      padding: const EdgeInsets.fromLTRB(16, 12, 16, 18),
      physics: const BouncingScrollPhysics(),
      children: [
        _QuickGameCard(isBusy: isBusy, onPressed: onQuickGame),
        const Padding(
          padding: EdgeInsets.symmetric(vertical: 10),
          child: Text(
            'Oyuncu renkleri eşleşmede otomatik atanır.',
            style: TextStyle(color: AppColors.textMuted),
          ),
        ),
        const SizedBox(height: 14),
        _CreateRoomCard(
          isBusy: isBusy,
          isUsernameLocked: isUsernameLocked,
          usernameController: createUsernameController,
          continentFilters: continentFilters,
          selectedContinent: selectedContinent,
          onContinentChanged: onContinentChanged,
          onCreateRoom: onCreateRoom,
        ),
        const SizedBox(height: 14),
        _JoinRoomCard(
          isBusy: isBusy,
          isUsernameLocked: isUsernameLocked,
          usernameController: joinUsernameController,
          roomCodeController: roomCodeController,
          onJoinRoom: onJoinRoom,
        ),
      ],
    );
  }
}
