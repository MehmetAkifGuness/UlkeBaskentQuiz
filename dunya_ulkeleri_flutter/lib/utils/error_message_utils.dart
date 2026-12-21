import 'dart:async';

import 'package:http/http.dart' as http;

import '../services/api_exception.dart';

String errorMessageFrom(Object error) {
  if (error is ApiException) {
    return error.message;
  }
  if (error is http.ClientException) {
    return 'Sunucuya ulaşılamadı. İnternet bağlantını kontrol edip tekrar dene.';
  }
  if (error is TimeoutException) {
    return 'Sunucu zamanında yanıt vermedi. Lütfen tekrar dene.';
  }

  final text = error.toString().trim();
  if (text.isEmpty) {
    return "Beklenmeyen bir hata oluştu. Lütfen tekrar deneyin.";
  }

  return text.replaceFirst('Exception: ', '').trim();
}

