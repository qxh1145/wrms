import 'session_store.dart';

/// In-memory store for unit tests.
class MemorySessionStore extends SessionStore {
  String? _token;

  @override
  Future<String?> readToken() async => _token;

  @override
  Future<void> writeToken(String token) async {
    _token = token;
    notifyListeners();
  }

  @override
  Future<void> clear() async {
    _token = null;
    notifyListeners();
  }
}
