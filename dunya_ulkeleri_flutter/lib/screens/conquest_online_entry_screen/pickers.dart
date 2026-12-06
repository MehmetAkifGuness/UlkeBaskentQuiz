part of '../conquest_online_entry_screen.dart';

class _ContinentPicker extends StatelessWidget {
  final List<String> filters;
  final String selected;
  final bool enabled;
  final ValueChanged<String> onChanged;

  const _ContinentPicker({
    required this.filters,
    required this.selected,
    required this.enabled,
    required this.onChanged,
  });

  @override
  Widget build(BuildContext context) {
    return Wrap(
      spacing: 8,
      runSpacing: 8,
      children: filters.map((filter) {
        final isSelected = filter == selected;
        return ChoiceChip(
          label: Text(filter),
          selected: isSelected,
          onSelected: enabled ? (_) => onChanged(filter) : null,
          selectedColor: AppColors.primaryBlue.withValues(alpha: 0.25),
          labelStyle: TextStyle(
            color: isSelected ? AppColors.textDark : AppColors.textMuted,
            fontWeight: FontWeight.w800,
          ),
          side: const BorderSide(color: AppColors.borderLight),
          backgroundColor: AppColors.surface2.withValues(alpha: 0.45),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(12),
          ),
        );
      }).toList(),
    );
  }
}
