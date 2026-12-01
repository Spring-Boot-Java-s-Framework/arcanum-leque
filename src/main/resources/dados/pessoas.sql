-- Frente 3 · as seis pessoas iniciais (Rosane Neckel).
--
-- Roda a cada subida. O e-mail é único, então o ON CONFLICT pula quem já existe.
-- A senioridade vai pelo nome da constante do enum (JUNIOR, PLENO...), que é
-- como a entidade Pessoa grava. Num banco novo, a Ana é a /pessoas/1.
INSERT INTO pessoa (nome, email, area, senioridade) VALUES
                                                        ('Ana Nogueira',      'ana@exemplo.com',   'Front-end', 'JUNIOR'),
                                                        ('Bruno Sales',       'bruno@exemplo.com', 'Back-end',  'JUNIOR'),
                                                        ('Carla Menezes',     'carla@exemplo.com', 'Dados',     'ESTAGIARIO'),
                                                        ('Diego Tavares',     'diego@exemplo.com', 'Front-end', 'PLENO'),
                                                        ('Elisa Prado',       'elisa@exemplo.com', 'Mobile',    'JUNIOR'),
                                                        ('Fábio Vasconcelos', 'fabio@exemplo.com', 'Back-end',  'PLENO')
    ON CONFLICT (email) DO NOTHING;