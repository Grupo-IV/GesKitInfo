-- Dados sem os quais o servidor não funciona: áreas do ISPTEC e o balcão do DTI.
-- Só se inserem se faltarem; alterações feitas depois não são repostas.
INSERT INTO area (id, nome)
SELECT v.id, v.nome FROM (VALUES
    ('DTI', 'DTI — Tecnologias de Informação'),
    ('DET', 'DET — Engenharias e Tecnologias'),
    ('det-ei', 'DET — Engenharia Informática'),
    ('det-ee', 'DET — Engenharia Electrotécnica'),
    ('det-ec', 'DET — Engenharia Civil'),
    ('dcsa', 'DCSA — Ciências Sociais Aplicadas')
) AS v (id, nome)
WHERE NOT EXISTS (SELECT 1 FROM area a WHERE a.id = v.id);

INSERT INTO local_ssid (local_id, ssid)
SELECT 'loc-dti', 'ISPTEC-DTI' FROM FINAL TABLE (
    INSERT INTO local_registado (id, nome, tipo, lat, lng, raio)
    SELECT 'loc-dti', 'DTI Central • Bloco A', 'DTI', -8.9178, 13.2036, 25
    WHERE NOT EXISTS (SELECT 1 FROM local_registado WHERE id = 'loc-dti')
);
