/// Atraso que simula a ida ao servidor central (~400 ms).
Future<void> serverDelay() =>
    Future<void>.delayed(const Duration(milliseconds: 400));
