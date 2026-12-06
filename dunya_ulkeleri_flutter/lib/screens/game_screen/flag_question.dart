part of '../game_screen.dart';

class _FlagQuestion extends StatefulWidget {
  final String countryName;

  const _FlagQuestion({required this.countryName});

  @override
  State<_FlagQuestion> createState() => _FlagQuestionState();
}

class _FlagQuestionState extends State<_FlagQuestion> {
  late Future<CountryCatalogEntry?> _country;

  @override
  void initState() {
    super.initState();
    _country = CountryCatalogService().findByCountryName(widget.countryName);
  }

  @override
  void didUpdateWidget(covariant _FlagQuestion oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.countryName != widget.countryName) {
      _country = CountryCatalogService().findByCountryName(widget.countryName);
    }
  }

  @override
  Widget build(BuildContext context) {
    return FutureBuilder<CountryCatalogEntry?>(
      future: _country,
      builder: (context, snapshot) {
        final alpha2 = snapshot.data?.alpha2;
        if (alpha2 == null || alpha2.isEmpty) {
          return const Icon(
            Icons.flag_rounded,
            size: 44,
            color: AppColors.textMuted,
          );
        }
        return ClipRRect(
          borderRadius: BorderRadius.circular(12),
          child: Flag.fromString(
            alpha2,
            width: 160,
            height: 100,
            fit: BoxFit.cover,
          ),
        );
      },
    );
  }
}
