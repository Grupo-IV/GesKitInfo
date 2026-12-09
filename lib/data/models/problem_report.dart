/// Tipos de problema que podem ser relatados num equipamento (S4).
enum ProblemType {
  ecra,
  bateria,
  cabos,
  fisico,
  ligacao,
  outro;

  String get label => switch (this) {
        ProblemType.ecra => 'Ecrã / imagem',
        ProblemType.bateria => 'Bateria / energia',
        ProblemType.cabos => 'Cabos / acessórios em falta',
        ProblemType.fisico => 'Dano físico',
        ProblemType.ligacao => 'Não liga / avaria',
        ProblemType.outro => 'Outro',
      };
}

/// Problema relatado sobre um equipamento de um pedido.
class ProblemReport {
  const ProblemReport({
    required this.equipmentCode,
    required this.type,
    required this.description,
    required this.reportedAt,
  });

  final String equipmentCode;
  final ProblemType type;
  final String description;
  final DateTime reportedAt;
}
