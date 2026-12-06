/// Subset of `GET /config` needed by the shell About screen (AD-23 rule 2).
///
/// Full `/config` projection is Story 0.9 — until then [FakeAppConfigSource]
/// supplies values for UI wiring.
class AppConfig {
  const AppConfig({
    required this.sourceUrl,
    required this.commit,
  });

  final String sourceUrl;
  final String commit;

  factory AppConfig.fromJson(Map<String, dynamic> json) {
    return AppConfig(
      sourceUrl: json['sourceUrl']?.toString() ?? '',
      commit: json['commit']?.toString() ?? '',
    );
  }
}

abstract class AppConfigSource {
  Future<AppConfig> load();
}

class FakeAppConfigSource implements AppConfigSource {
  FakeAppConfigSource({
    this.sourceUrl = 'https://example.invalid/wrms',
    this.commit = 'deadbeef',
  });

  final String sourceUrl;
  final String commit;

  @override
  Future<AppConfig> load() async =>
      AppConfig(sourceUrl: sourceUrl, commit: commit);
}

/// Real HTTP source — ready when Story 0.9 exposes `GET /api/v1/config`.
class HttpAppConfigSource implements AppConfigSource {
  HttpAppConfigSource(this._getJson);

  final Future<Map<String, dynamic>> Function() _getJson;

  @override
  Future<AppConfig> load() async => AppConfig.fromJson(await _getJson());
}
