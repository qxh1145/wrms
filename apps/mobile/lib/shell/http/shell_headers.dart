import '../app_version.dart';

/// Standard headers every shell request carries (except `/files` and `/health`
/// may omit auth; version and client still go on authenticated calls).
Map<String, String> shellHeaders({String? bearerToken}) {
  final headers = <String, String>{
    'X-Client': kClientType,
    'X-App-Version': kAppVersion,
    'Accept': 'application/json',
  };
  if (bearerToken != null && bearerToken.isNotEmpty) {
    headers['Authorization'] = 'Bearer $bearerToken';
  }
  return headers;
}
