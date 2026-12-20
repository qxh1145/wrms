import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/shell/config/app_config.dart';
import 'package:wrms/shell/ui/about_screen.dart';

void main() {
  testWidgets('About shows sourceUrl and commit from config', (tester) async {
    Uri? opened;
    await tester.pumpWidget(
      MaterialApp(
        home: AboutScreen(
          config: const AppConfig(
            sourceUrl: 'https://git.example/wrms',
            commit: 'abc1234',
          ),
          onOpenUrl: (uri) async {
            opened = uri;
          },
        ),
      ),
    );

    expect(find.text('Mã nguồn (AGPL-3.0)'), findsOneWidget);
    expect(find.text('https://git.example/wrms'), findsOneWidget);
    expect(find.text('abc1234'), findsOneWidget);
    expect(find.text('Commit bản build ứng dụng'), findsOneWidget);
    expect(find.text('local-dev'), findsOneWidget);

    await tester.tap(find.text('Mã nguồn (AGPL-3.0)'));
    await tester.pumpAndSettle();
    expect(opened, Uri.parse('https://git.example/wrms'));
  });

  testWidgets('About indicates matching and mismatching client build commit', (tester) async {
    await tester.pumpWidget(
      const MaterialApp(
        home: AboutScreen(
          config: AppConfig(
            sourceUrl: 'https://git.example/wrms',
            commit: 'abc1234',
          ),
          clientCommit: 'abc1234',
        ),
      ),
    );
    expect(find.text('abc1234 (khớp với máy chủ)'), findsOneWidget);

    await tester.pumpWidget(
      const MaterialApp(
        home: AboutScreen(
          config: AppConfig(
            sourceUrl: 'https://git.example/wrms',
            commit: 'abc1234',
          ),
          clientCommit: 'def5678',
        ),
      ),
    );
    expect(find.text('def5678 (lệch với máy chủ)'), findsOneWidget);
  });
}
