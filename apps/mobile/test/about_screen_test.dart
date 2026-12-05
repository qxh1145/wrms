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

    await tester.tap(find.text('Mã nguồn (AGPL-3.0)'));
    await tester.pumpAndSettle();
    expect(opened, Uri.parse('https://git.example/wrms'));
  });
}
