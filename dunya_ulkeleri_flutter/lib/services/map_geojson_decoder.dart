import 'dart:convert';
import 'package:flutter/foundation.dart';

Future<Object?> decodeMapGeoJson(Uint8List bytes) =>
    compute(_decodeMapGeoJson, bytes);

Object? _decodeMapGeoJson(Uint8List bytes) => jsonDecode(utf8.decode(bytes));
