import 'package:flutter/foundation.dart';

/// Persists the opaque session token for mobile (AD-5; A6).
///
/// Notifies listeners after [writeToken] / [clear] so UI (e.g. About button)
/// can show or hide without a full auth guard.
abstract class SessionStore extends ChangeNotifier {
  Future<String?> readToken();

  Future<void> writeToken(String token);

  Future<void> clear();
}
