import 'package:flutter/foundation.dart';
import 'package:package_info_plus/package_info_plus.dart';

/// Client type for this shell (AD-5).
const String kClientType = 'mobile';

/// Git commit SHA passed at release build time (`--dart-define=BUILD_COMMIT=<sha>`).
const String kBuildCommit = String.fromEnvironment(
  'BUILD_COMMIT',
  defaultValue: 'local-dev',
);

String? _appVersion;

/// App version sent as `X-App-Version` (AD-1 / Conventions Route).
///
/// Loaded from `PackageInfo.fromPlatform()` (`pubspec.yaml` `version` name
/// before `+build`) so it stays in sync without hard-coding.
String? get appVersion => _appVersion;

/// Loads and caches [appVersion] from platform package metadata.
Future<String> loadAppVersion() async {
  final cached = _appVersion;
  if (cached != null && cached.isNotEmpty) {
    return cached;
  }
  final info = await PackageInfo.fromPlatform();
  _appVersion = info.version;
  return info.version;
}

@visibleForTesting
void setAppVersionForTest(String? version) {
  _appVersion = version;
}
