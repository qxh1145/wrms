import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/app.dart';
import 'package:wrms/shell/config/app_config.dart';
import 'package:wrms/shell/session/memory_session_store.dart';
import 'package:wrms/shell/shell_scope.dart';

void main() {
  testWidgets('shell home renders', (tester) async {
    final scope = ShellScope.create(
      baseUrl: 'http://example.test',
      sessionStore: MemorySessionStore(),
      configSource: FakeAppConfigSource(),
    );
    await tester.pumpWidget(WrmsApp(scope: scope));
    expect(find.textContaining('Vỏ mobile sẵn sàng'), findsOneWidget);
  });
}
