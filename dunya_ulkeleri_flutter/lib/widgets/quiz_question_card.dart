import 'package:flutter/material.dart';

import '../theme/app_theme.dart';

class QuizQuestionCard extends StatelessWidget {
  final String question;
  final Widget illustration;

  const QuizQuestionCard({
    super.key,
    required this.question,
    required this.illustration,
  });

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final compact = constraints.maxHeight < 180;
        final text = Text(
          question,
          textAlign: compact ? TextAlign.start : TextAlign.center,
          style: TextStyle(
            fontSize: compact ? 18 : 22,
            color: AppColors.textDark,
            fontWeight: FontWeight.bold,
          ),
        );
        return Center(
          child: SingleChildScrollView(
            child: Container(
              width: double.infinity,
              padding: EdgeInsets.all(compact ? 12 : 24),
              decoration: BoxDecoration(
                color: AppColors.surface2.withValues(alpha: 0.65),
                borderRadius: BorderRadius.circular(16),
                border: Border.all(color: AppColors.borderLight, width: 1.5),
                boxShadow: [
                  BoxShadow(
                    color: AppColors.primaryBlue.withValues(alpha: 0.10),
                    blurRadius: 18,
                    offset: const Offset(0, 14),
                  ),
                ],
              ),
              child: compact
                  ? Row(
                      children: [
                        SizedBox(
                          width: 72,
                          height: 48,
                          child: FittedBox(
                            fit: BoxFit.scaleDown,
                            child: illustration,
                          ),
                        ),
                        const SizedBox(width: 12),
                        Expanded(child: text),
                      ],
                    )
                  : Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        illustration,
                        const SizedBox(height: 16),
                        text,
                      ],
                    ),
            ),
          ),
        );
      },
    );
  }
}
