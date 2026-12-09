/// Departamento/área do ISPTEC a que um utilizador está afecto.
class Department {
  const Department({required this.id, required this.name});

  final String id;
  final String name;

  @override
  String toString() => name;
}

/// Departamentos disponíveis no registo (A2).
abstract final class Departments {
  static const detInformatica = Department(id: 'det-ei', name: 'DET — Engenharia Informática');
  static const detElectrotecnica = Department(id: 'det-ee', name: 'DET — Engenharia Electrotécnica');
  static const detCivil = Department(id: 'det-ec', name: 'DET — Engenharia Civil');
  static const dti = Department(id: 'dti', name: 'DTI — Tecnologias de Informação');
  static const dcsa = Department(id: 'dcsa', name: 'DCSA — Ciências Sociais Aplicadas');
  static const reitoria = Department(id: 'reitoria', name: 'Reitoria e Serviços Administrativos');

  static const all = <Department>[
    detInformatica,
    detElectrotecnica,
    detCivil,
    dti,
    dcsa,
    reitoria,
  ];
}
