-- DUBLÊ TEMPORÁRIO da carga da #25 (Ian): as cinco empresas que as vagas
-- iniciais usam, para a chave estrangeira da Vaga ter a quem apontar. Sai
-- quando a #25 for mergeada.
--
-- Roda a cada subida e antes de vagas.sql. O slug é único: o ON CONFLICT
-- pula a empresa que já existe.
INSERT INTO empresa (nome, slug) VALUES
  ('Aurora Tech', 'aurora-tech'),
  ('Mareh Digital', 'mareh-digital'),
  ('Nuvem Rosa', 'nuvem-rosa'),
  ('Coral Labs', 'coral-labs'),
  ('Tucano Systems', 'tucano-systems')
ON CONFLICT (slug) DO NOTHING;
