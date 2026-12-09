import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:geskitinfo/app.dart';

void main() {
  testWidgets('A app arranca na tela de acesso', (tester) async {
    await tester.pumpWidget(const GesKitInfoApp());
    await tester.pumpAndSettle();
    expect(find.byType(MaterialApp), findsOneWidget);
  });
}
