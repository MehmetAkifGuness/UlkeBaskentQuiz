part of '../conquest_online_game_screen.dart';

class _ConquestOnlineGameMapSection extends StatelessWidget {
  final _ConquestOnlineGameScreenState state;
  final ConquestMultiplayerProvider provider;

  const _ConquestOnlineGameMapSection({
    required this.state,
    required this.provider,
  });

  @override
  Widget build(BuildContext context) {
    context.select<ConquestMultiplayerProvider, int>((p) => p.mapVisualKey);
    return FutureBuilder<_OnlineMapLoadResult>(
      future: state._loadFuture,
      builder: (context, snapshot) {
        if (snapshot.connectionState == ConnectionState.waiting) {
          return const Center(
            child: Padding(
              padding: EdgeInsets.all(24),
              child: CircularProgressIndicator(),
            ),
          );
        }

        if (snapshot.hasError) {
          final message = snapshot.error.toString();
          final isMissingAsset = message.contains('Unable to load asset');
          return _MapErrorCard(
            title: 'Harita yüklenemedi',
            message: isMissingAsset
                ? 'Harita verisi bulunamadı. Lütfen assets/maps/world_map_simplified.json dosyasını ekleyin.'
                : 'Dünya haritası verisi okunamadı. Dosya formatını kontrol edin.',
            onRetry: state._retryLoadGeoJson,
          );
        }

        final result = snapshot.data;
        if (result == null) {
          return _MapErrorCard(
            title: 'Harita yüklenemedi',
            message: 'Harita verisi hazır değil.',
            onRetry: state._retryLoadGeoJson,
          );
        }

        final mapCountries = result.mapCountries;
        final playableIso =
            provider.sessionState?.playableIsoCodes ?? const <String>[];

        final signature = '${playableIso.join(',')}_${mapCountries.length}';
        if (state._shapePlayableKeys == null ||
            state._shapePlayableKeys!.length != mapCountries.length ||
            state._shapePlayableSignature != signature) {
          state._shapePlayableKeys =
              _ConquestOnlineGameScreenState._buildShapePlayableKeys(
                mapCountries: mapCountries,
                playableIsoCodes: playableIso,
              );
          state._shapePlayableSignature = signature;
        }

        final shapeKeys =
            state._shapePlayableKeys ??
            List<String?>.filled(mapCountries.length, null, growable: false);
        final colorKeys = List<String?>.generate(mapCountries.length, (index) {
          if (shapeKeys[index] case final matchedKey?) return matchedKey;
          final iso = mapCountries[index].isoCode.trim().toUpperCase();
          return iso.isEmpty || iso == '-99' ? null : iso;
        }, growable: false);

        final colors =
            provider.sessionState?.conqueredCountryColors ??
            const <String, String>{};
        final visualKey = Object.hash(
          Object.hashAll(colorKeys),
          Object.hashAllUnordered(
            colors.entries.map((entry) => Object.hash(entry.key, entry.value)),
          ),
        );

        final geometryKey = Object.hash(result.bytes, mapCountries);
        if (state._mapSource == null ||
            state._mapSourceGeometryKey != geometryKey) {
          state._mapSource = MapShapeSource.memory(
            result.bytes,
            shapeDataField: result.shapeDataField,
            dataCount: mapCountries.length,
            primaryValueMapper: (int index) => mapCountries[index].name,
            shapeColorValueMapper: (int index) =>
                AppColors.surface2.withValues(alpha: 0.70),
          );
          state._mapSourceGeometryKey = geometryKey;
          state._conqueredSource = null;
        }
        if (state._conqueredSourceVisualKey != visualKey) {
          final colorByIndex = List<Color>.filled(
            mapCountries.length,
            Colors.transparent,
            growable: false,
          );
          for (var index = 0; index < colorKeys.length; index++) {
            final key = colorKeys[index];
            final value = key == null ? null : colors[key];
            if (value != null) {
              colorByIndex[index] = hexToColor(value).withValues(alpha: 0.85);
            }
          }
          state._conqueredSource = MapShapeSource.memory(
            result.bytes,
            shapeDataField: result.shapeDataField,
            dataCount: mapCountries.length,
            primaryValueMapper: (int index) => mapCountries[index].name,
            shapeColorValueMapper: (int index) => colorByIndex[index],
          );
          state._conqueredSourceVisualKey = visualKey;
        }
        final source = state._mapSource!;

        Future<void> submitShape(int shapeIndex) async {
          if (shapeIndex < 0 || shapeIndex >= mapCountries.length) return;
          final now = DateTime.now();
          if (state._lastSubmittedShapeIndex == shapeIndex &&
              state._lastAnswerDispatchAt != null &&
              now.difference(state._lastAnswerDispatchAt!) <
                  const Duration(milliseconds: 200)) {
            return;
          }
          state._lastSubmittedShapeIndex = shapeIndex;
          state._lastAnswerDispatchAt = now;
          state._lastTappedShapeIndex = shapeIndex;
          context.read<SettingsProvider>().triggerButtonVibration();
          final key = colorKeys[shapeIndex];
          if (key == null) {
            state._showSnackOnce('Bu bölge maç kapsamında değil.');
            return;
          }
          final props =
              mapCountries[shapeIndex].extra ?? const <String, dynamic>{};
          await provider.submitOnlineAnswerFromMapProperties(props);
        }

        Future<void> handleSelection(int index) async {
          final effectiveIndex = index >= 0
              ? index
              : state._lastTappedShapeIndex;
          if (effectiveIndex == null ||
              effectiveIndex < 0 ||
              effectiveIndex >= mapCountries.length) {
            return;
          }
          await submitShape(effectiveIndex);
        }

        return Padding(
          padding: const EdgeInsets.fromLTRB(0, 0, 0, 6),
          child: ClipRRect(
            borderRadius: BorderRadius.circular(18),
            child: DecoratedBox(
              decoration: BoxDecoration(
                border: Border.all(color: AppColors.borderLight),
                color: AppColors.surface.withValues(alpha: 0.35),
              ),
              child: SfMaps(
                layers: [
                  MapShapeLayer(
                    source: source,
                    zoomPanBehavior: state._zoomPanBehavior,
                    sublayers: [
                      MapShapeSublayer(
                        source: state._conqueredSource!,
                        strokeWidth: 0,
                        selectionSettings: MapSelectionSettings(
                          color: Colors.transparent,
                          strokeColor: Colors.transparent,
                          strokeWidth: 0,
                        ),
                        onSelectionChanged: handleSelection,
                      ),
                    ],
                    strokeColor: AppColors.borderLight,
                    strokeWidth: 0.55,
                    selectionSettings: MapSelectionSettings(
                      color: Colors.transparent,
                      strokeColor: Colors.transparent,
                      strokeWidth: 0,
                    ),
                    onSelectionChanged: handleSelection,
                  ),
                ],
              ),
            ),
          ),
        );
      },
    );
  }
}
