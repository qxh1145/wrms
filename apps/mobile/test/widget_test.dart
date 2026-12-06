import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/app.dart';
import 'package:wrms/shell/config/app_config.dart';
import 'package:wrms/shell/session/memory_session_store.dart';
import 'package:wrms/shell/shell_scope.dart';

void main() {
  testWidgets('shell home renders without About when logged out', (tester) async {
    final scope = ShellScope.create(
      baseUrl: 'http://example.test',
      sessionStore: MemorySessionStore(),
      configSource: FakeAppConfigSource(),
    );
    await tester.pumpWidget(WrmsApp(scope: scope));
    await tester.pumpAndSettle();
    expect(find.textContaining('Vỏ mobile sẵn sàng'), findsOneWidget);
    expect(find.byTooltip('Giới thiệu'), findsNothing);
  });

  testWidgets('shell home shows About after session is written', (tester) async {
    final store = MemorySessionStore();
    final scope = ShellScope.create(
      baseUrl: 'http://example.test',
      sessionStore: store,
      configSource: FakeAppConfigSource(
        sourceUrl: 'https://git.example/wrms',
        commit: 'deadbeef',
      ),
    );
    await tester.pumpWidget(WrmsApp(scope: scope));
    await tester.pumpAndSettle();
    expect(find.byTooltip('Giới thiệu'), findsNothing);

    await store.writeToken('tok');
    await tester.pumpAndSettle();
    expect(find.byTooltip('Giới thiệu'), findsOneWidget);

    await tester.tap(find.byTooltip('Giới thiệu'));
    await tester.pumpAndSettle();
    expect(find.text('deadbeef'), findsOneWidget);
  });
}
