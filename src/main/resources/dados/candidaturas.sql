-- Frente 3 · as quatro candidaturas iniciais (Rosane Neckel).
--
-- Os ids saem do e-mail da pessoa e do título da vaga, nunca escritos à mão.
-- Só entra com a tabela vazia: senão, uma candidatura apagada voltaria na
-- próxima subida.
INSERT INTO candidatura (pessoa_id, vaga_id, criada_em)
SELECT p.id, v.id, carga.criada_em
FROM (VALUES
          ('ana@exemplo.com',   'Pessoa Desenvolvedora Front-end Júnior', TIMESTAMP '2026-10-05 09:30:00'),
          ('ana@exemplo.com',   'Pessoa Desenvolvedora React Júnior',     TIMESTAMP '2026-10-06 14:10:00'),
          ('bruno@exemplo.com', 'Pessoa Desenvolvedora Java Júnior',      TIMESTAMP '2026-10-07 11:00:00'),
          ('carla@exemplo.com', 'Estágio em Dados',                       TIMESTAMP '2026-10-08 16:45:00')
     ) AS carga (email, titulo, criada_em)
         JOIN pessoa p ON p.email = carga.email
         JOIN vaga v ON v.titulo = carga.titulo
WHERE NOT EXISTS (SELECT 1 FROM candidatura)
ORDER BY carga.criada_em;