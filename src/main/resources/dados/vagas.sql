-- Frente 1 · as 12 vagas iniciais (Carlos Neto).
-- Doze vagas, quatro áreas, três senioridades, sete aceitando iniciante: é o
-- que faz /estatisticas e a busca mostrarem diferença.
--
-- Sem a coluna id: quem numera é o banco, na ordem dos INSERT, então a
-- primeira vaga é a /vagas/1 e o primeiro POST recebe o 13.
--
-- Roda a cada subida. A vaga não tem campo único para um ON CONFLICT olhar,
-- então o WHERE NOT EXISTS só insere com a tabela vazia.
--
-- A empresa entra pelo slug e vira o id dela (empresa_id), achado na tabela
-- empresa, que a carga empresas.sql preenche antes. Sem a empresa, o id sai
-- nulo, o banco recusa a linha e a aplicação não sobe: o erro aparece na hora.
INSERT INTO vaga (titulo, descricao, area, senioridade, local, aceita_iniciante, empresa_id)
SELECT carga.titulo, carga.descricao, carga.area, carga.senioridade, carga.local, carga.aceita_iniciante,
       (SELECT e.id FROM empresa e WHERE e.slug = carga.empresa_slug)
FROM (VALUES
    ('Pessoa Desenvolvedora Front-end Júnior', 'Telas do produto em React e Next.js, pareando com gente mais experiente.', 'Front-end', 'Júnior', 'Remoto', TRUE, 'aurora-tech'),
    ('Estágio em Front-end', 'Primeiro contato com HTML, CSS e JavaScript num time de agência.', 'Front-end', 'Estágio', 'Presencial · Olinda', TRUE, 'mareh-digital'),
    ('Pessoa Desenvolvedora Front-end Pleno', 'Dono de features inteiras, do desenho à publicação.', 'Front-end', 'Pleno', 'Remoto', FALSE, 'nuvem-rosa'),
    ('Pessoa Desenvolvedora React Júnior', 'Interface da plataforma de cursos, com foco em acessibilidade.', 'Front-end', 'Júnior', 'Híbrido · Recife', TRUE, 'coral-labs'),
    ('Pessoa Desenvolvedora Java Júnior', 'APIs REST com Spring Boot, integrando transportadoras.', 'Back-end', 'Júnior', 'Remoto', TRUE, 'tucano-systems'),
    ('Pessoa Desenvolvedora Back-end Pleno', 'Serviços de agendamento e faturamento, com fila e cache.', 'Back-end', 'Pleno', 'Remoto', FALSE, 'aurora-tech'),
    ('Pessoa Desenvolvedora Node Pleno', 'Serviço de trilhas e progresso, em TypeScript.', 'Back-end', 'Pleno', 'Híbrido · Recife', FALSE, 'coral-labs'),
    ('Analista de Dados Júnior', 'SQL, planilhas e construção de painéis para clientes do varejo.', 'Dados', 'Júnior', 'Híbrido · Recife', TRUE, 'nuvem-rosa'),
    ('Estágio em Dados', 'Limpeza de base e primeiros painéis, com acompanhamento semanal.', 'Dados', 'Estágio', 'Remoto', TRUE, 'nuvem-rosa'),
    ('Pessoa Engenheira de Dados Pleno', 'Pipelines de rastreamento de carga, em Python e SQL.', 'Dados', 'Pleno', 'Remoto', FALSE, 'tucano-systems'),
    ('Pessoa Desenvolvedora Mobile Júnior', 'Aplicativos em React Native para clientes da agência.', 'Mobile', 'Júnior', 'Remoto', TRUE, 'mareh-digital'),
    ('Pessoa Desenvolvedora Android Júnior', 'Aplicativo de agenda para as clínicas parceiras.', 'Mobile', 'Júnior', 'Presencial · Recife', FALSE, 'aurora-tech')
) AS carga (titulo, descricao, area, senioridade, local, aceita_iniciante, empresa_slug)
WHERE NOT EXISTS (SELECT 1 FROM vaga);
