-- Frente 1 · o catálogo de tecnologias e quais vagas pedem cada uma (Carlos Neto).
--
-- Roda a cada subida. O catálogo pula o nome que já existe (nome é unique).
-- Os pares vaga-tecnologia só entram com a tabela do meio vazia: senão, tirar
-- uma tecnologia de uma vaga pelo PUT durava só até a próxima subida.
-- Os ids saem do título da vaga e do nome da tecnologia, nunca escritos à mão.
INSERT INTO tecnologia (nome) VALUES
  ('Java'), ('Spring Boot'), ('React'), ('Next.js'), ('TypeScript'),
  ('SQL'), ('Python'), ('React Native'), ('Kotlin'), ('HTML e CSS'), ('Node.js')
ON CONFLICT (nome) DO NOTHING;

INSERT INTO vaga_tecnologia (vaga_id, tecnologia_id)
SELECT v.id, t.id FROM vaga v JOIN tecnologia t ON
     (v.titulo = 'Pessoa Desenvolvedora Front-end Júnior'  AND t.nome IN ('React', 'Next.js', 'TypeScript'))
  OR (v.titulo = 'Estágio em Front-end'                    AND t.nome IN ('HTML e CSS'))
  OR (v.titulo = 'Pessoa Desenvolvedora Front-end Pleno'   AND t.nome IN ('React', 'TypeScript'))
  OR (v.titulo = 'Pessoa Desenvolvedora React Júnior'      AND t.nome IN ('React', 'HTML e CSS'))
  OR (v.titulo = 'Pessoa Desenvolvedora Java Júnior'       AND t.nome IN ('Java', 'Spring Boot', 'SQL'))
  OR (v.titulo = 'Pessoa Desenvolvedora Back-end Pleno'    AND t.nome IN ('Java', 'Spring Boot', 'SQL'))
  OR (v.titulo = 'Pessoa Desenvolvedora Node Pleno'        AND t.nome IN ('Node.js', 'TypeScript'))
  OR (v.titulo = 'Analista de Dados Júnior'                AND t.nome IN ('SQL', 'Python'))
  OR (v.titulo = 'Estágio em Dados'                        AND t.nome IN ('SQL'))
  OR (v.titulo = 'Pessoa Engenheira de Dados Pleno'        AND t.nome IN ('Python', 'SQL'))
  OR (v.titulo = 'Pessoa Desenvolvedora Mobile Júnior'     AND t.nome IN ('React Native', 'TypeScript'))
  OR (v.titulo = 'Pessoa Desenvolvedora Android Júnior'    AND t.nome IN ('Kotlin'))
WHERE NOT EXISTS (SELECT 1 FROM vaga_tecnologia);
