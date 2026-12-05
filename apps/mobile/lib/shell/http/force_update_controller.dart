import 'package:flutter/foundation.dart';

/// Holds whether the shell must block the UI after a 426 (AD-1 rule 6).
class ForceUpdateController extends ChangeNotifier {
  bool _blocked = false;
  String? _message;

  bool get isBlocked => _blocked;

  String? get message => _message;

  void block({String? message}) {
    _blocked = true;
    _message = message;
    notifyListeners();
  }

  void resetForTests() {
    _blocked = false;
    _message = null;
    notifyListeners();
  }
}
