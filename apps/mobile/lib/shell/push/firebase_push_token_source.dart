import 'dart:developer' as developer;

import 'package:firebase_core/firebase_core.dart';
import 'package:firebase_messaging/firebase_messaging.dart';

import 'push_service.dart';

/// Real FCM token source (USE_REAL_FCM=true).
///
/// Firebase is initialised lazily from the native config of whichever project
/// `google-services.json` belongs to. When that file is missing, initialisation
/// fails once, is logged, and the source yields no token so the app keeps working.
class FirebasePushTokenSource implements PushTokenSource {
  Future<bool>? _ready;

  Future<bool> _ensureReady() => _ready ??= _initialize();

  Future<bool> _initialize() async {
    try {
      if (Firebase.apps.isEmpty) {
        await Firebase.initializeApp();
      }
      return true;
    } catch (error, stackTrace) {
      _log('Firebase init failed; FCM disabled for this run', error, stackTrace);
      return false;
    }
  }

  @override
  Future<String?> getToken() async {
    if (!await _ensureReady()) {
      return null;
    }
    try {
      return await FirebaseMessaging.instance.getToken();
    } catch (error, stackTrace) {
      _log('FCM getToken failed', error, stackTrace);
      return null;
    }
  }

  @override
  Stream<String> get onTokenRefresh async* {
    if (!await _ensureReady()) {
      return;
    }
    yield* FirebaseMessaging.instance.onTokenRefresh;
  }

  @override
  Future<void> deleteToken() async {
    if (!await _ensureReady()) {
      return;
    }
    await FirebaseMessaging.instance.deleteToken();
  }

  static void _log(String message, Object error, StackTrace stackTrace) {
    developer.log(message, name: 'wrms.push', error: error, stackTrace: stackTrace);
  }
}
