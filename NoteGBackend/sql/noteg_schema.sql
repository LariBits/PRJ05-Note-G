-- =============================================================================
-- Note G# / Ada Web - MariaDB Database Schema & Seed Data
-- Projeto: PRJ05 Note G - Sistema de Compartilhamento e Moderação de Artigos
-- Baseado no documento Casos de Uso Ágil v1.5 e no livro
-- "Desenvolvimento de Aplicações Web em Java e Outras Tecnologias" (Prof. David Buzatto)
-- =============================================================================

CREATE DATABASE IF NOT EXISTS test_noteg;
USE test_noteg;

DROP TABLE IF EXISTS notificacao;
DROP TABLE IF EXISTS denuncia;
DROP TABLE IF EXISTS topico;
DROP TABLE IF EXISTS forum;
DROP TABLE IF EXISTS comentario;
DROP TABLE IF EXISTS artigo_curtida;
DROP TABLE IF EXISTS artigo_colaborador;
DROP TABLE IF EXISTS artigo;
DROP TABLE IF EXISTS usuario;

-- -----------------------------------------------------------------------------
-- Tabela: usuario (UC04, UC05, UC08, UC09, UC10, UC11, UC12, UC26, UC28, UC29)
-- -----------------------------------------------------------------------------
CREATE TABLE usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    papel ENUM('VISITANTE', 'NAO_CIENTISTA', 'CIENTISTA', 'ADMIN') NOT NULL DEFAULT 'NAO_CIENTISTA',
    status ENUM('ATIVO', 'BANIDO') NOT NULL DEFAULT 'ATIVO',
    cpf VARCHAR(14),
    endereco VARCHAR(255),
    documento_identidade VARCHAR(255),
    link_curriculo VARCHAR(255),
    area_especialidade VARCHAR(100),
    cargo VARCHAR(100),
    avatar VARCHAR(255) DEFAULT 'assets/images/faces/face1.jpg',
    data_cadastro DATETIME DEFAULT CURRENT_TIMESTAMP,
    data_banimento DATETIME NULL,
    token_recuperacao VARCHAR(100) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- Tabela: artigo (UC13, UC14, UC18, UC19, UC20)
-- -----------------------------------------------------------------------------
CREATE TABLE artigo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    status ENUM('Rascunho', 'Publicado', 'Em Revisão') NOT NULL DEFAULT 'Rascunho',
    resumo TEXT,
    conteudo LONGTEXT NOT NULL,
    citacao TEXT,
    tempo_leitura VARCHAR(50) DEFAULT '5 minutos de leitura',
    curtidas INT NOT NULL DEFAULT 0,
    data_publicacao DATETIME DEFAULT CURRENT_TIMESTAMP,
    autor_id INT NOT NULL,
    CONSTRAINT fk_artigo_autor FOREIGN KEY (autor_id) REFERENCES usuario(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- Tabela: artigo_colaborador (UC18, UC19, UC20)
-- -----------------------------------------------------------------------------
CREATE TABLE artigo_colaborador (
    artigo_id INT NOT NULL,
    colaborador_nome VARCHAR(100) NOT NULL,
    PRIMARY KEY (artigo_id, colaborador_nome),
    CONSTRAINT fk_colab_artigo FOREIGN KEY (artigo_id) REFERENCES artigo(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- Tabela: artigo_curtida (UC15)
-- -----------------------------------------------------------------------------
CREATE TABLE artigo_curtida (
    artigo_id INT NOT NULL,
    usuario_id INT NOT NULL,
    PRIMARY KEY (artigo_id, usuario_id),
    CONSTRAINT fk_curtida_artigo FOREIGN KEY (artigo_id) REFERENCES artigo(id) ON DELETE CASCADE,
    CONSTRAINT fk_curtida_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- Tabela: comentario (UC14, UC15)
-- -----------------------------------------------------------------------------
CREATE TABLE comentario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    artigo_id INT NOT NULL,
    usuario_id INT NOT NULL,
    texto TEXT NOT NULL,
    data_comentario DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comentario_artigo FOREIGN KEY (artigo_id) REFERENCES artigo(id) ON DELETE CASCADE,
    CONSTRAINT fk_comentario_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- Tabela: forum (UC21, UC23, UC24)
-- -----------------------------------------------------------------------------
CREATE TABLE forum (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    descricao TEXT,
    status ENUM('Ativo', 'Inativo') NOT NULL DEFAULT 'Ativo',
    data_criacao DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- Tabela: topico (UC21, UC22)
-- -----------------------------------------------------------------------------
CREATE TABLE topico (
    id INT AUTO_INCREMENT PRIMARY KEY,
    forum_id INT NOT NULL,
    usuario_id INT NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    mensagem TEXT NOT NULL,
    data_criacao DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_topico_forum FOREIGN KEY (forum_id) REFERENCES forum(id) ON DELETE CASCADE,
    CONSTRAINT fk_topico_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- Tabela: denuncia (UC16, UC25, UC26, UC27)
-- -----------------------------------------------------------------------------
CREATE TABLE denuncia (
    id INT AUTO_INCREMENT PRIMARY KEY,
    artigo_id INT NOT NULL,
    usuario_denunciante_id INT NULL,
    motivo VARCHAR(100) NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    detalhes TEXT,
    status ENUM('PENDENTE', 'REJEITADA', 'ATENDIDA') NOT NULL DEFAULT 'PENDENTE',
    data_denuncia DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_denuncia_artigo FOREIGN KEY (artigo_id) REFERENCES artigo(id) ON DELETE CASCADE,
    CONSTRAINT fk_denuncia_usuario FOREIGN KEY (usuario_denunciante_id) REFERENCES usuario(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- Tabela: notificacao (UC17)
-- -----------------------------------------------------------------------------
CREATE TABLE notificacao (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    mensagem TEXT NOT NULL,
    lida BOOLEAN NOT NULL DEFAULT FALSE,
    data_envio DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- SEED DATA
-- =============================================================================

INSERT INTO usuario (id, nome, email, senha, papel, status, cargo, avatar) VALUES
(1, 'Lucas Almeida', 'lucas.almeida@noteg.com', '123456', 'CIENTISTA', 'ATIVO', 'Cientista da Computação & Pesquisador Web', 'assets/images/faces/face2.jpg'),
(2, 'Carlos Eduardo', 'carlos.eduardo@noteg.com', '123456', 'CIENTISTA', 'ATIVO', 'Especialista em Banco de Dados & Infra', 'assets/images/faces/face3.jpg'),
(3, 'Prof. Marcos Silva', 'marcos.silva@noteg.com', '123456', 'CIENTISTA', 'ATIVO', 'Professor Titular de Inteligência Artificial', 'assets/images/faces/face4.jpg'),
(4, 'Dr. Fernando Dacanal', 'fernando.dacanal@noteg.com', '123456', 'CIENTISTA', 'ATIVO', 'Doutor em Engenharia de Software', 'assets/images/faces/face5.jpg'),
(5, 'Elsa Larson', 'elsa.larson@noteg.com', '123456', 'CIENTISTA', 'ATIVO', 'Pesquisadora em Computação Aplicada', 'assets/images/faces/face10.jpg'),
(6, 'Fernando Souza', 'fernando.souza@noteg.com', '123456', 'NAO_CIENTISTA', 'ATIVO', 'Desenvolvedor Web', 'assets/images/faces/face6.jpg'),
(7, 'Mariana Dias', 'mariana.dias@noteg.com', '123456', 'NAO_CIENTISTA', 'ATIVO', 'Estudante de Engenharia', 'assets/images/faces/face7.jpg'),
(8, 'Administrador NoteG', 'admin@noteg.com', 'admin123', 'ADMIN', 'ATIVO', 'Administrador do Sistema', 'assets/images/faces/face1.jpg'),
(9, 'Gustavo Nogueira', 'gustavo@exemplo.com', '123456', 'NAO_CIENTISTA', 'BANIDO', 'Usuário Bloqueado', 'assets/images/faces/face8.jpg'),
(10, 'Camila Vilela', 'camila@exemplo.com', '123456', 'NAO_CIENTISTA', 'BANIDO', 'Usuário Bloqueado', 'assets/images/faces/face9.jpg');

UPDATE usuario SET data_banimento = '2026-05-15 10:00:00' WHERE id = 9;
UPDATE usuario SET data_banimento = '2026-05-22 14:30:00' WHERE id = 10;

INSERT INTO artigo (id, titulo, categoria, status, resumo, conteudo, citacao, tempo_leitura, curtidas, autor_id, data_publicacao) VALUES
(1, 'Introdução ao Vue 3 e o Futuro do Desenvolvimento Web', 'Front-end', 'Publicado',
 'Descubra como o ecossistema evoluiu, as melhores práticas de Composition API e o que esperar do futuro do framework.',
 'O desenvolvimento front-end tem evoluído a passos largos nos últimos anos. Com a consolidação do Vue 3, a forma como estruturamos aplicações de grande porte tornou-se muito mais limpa, performática e modular.\n\nNeste artigo, exploramos em detalhes como a reatividade moderna baseada em Proxies substituiu as limitações do Object.defineProperty do Vue 2, permitindo melhor suporte a TypeScript e eliminação de casos de borda em arrays e objetos dinâmicos.\n\n### A Revolução da Composition API\nDiferente da antiga Options API, a Composition API nos permite agrupar o código por recursos lógicos em vez de tipos de propriedades. Isso significa que se você tem uma lógica de busca ou paginação, todo o código relacionado pode ficar junto, facilitando a reutilização de código através dos chamados Composables.\n\nAlém disso, a separação de responsabilidades fica muito mais explícita, facilitando testes unitários isolados e promovendo maior manutenibilidade em times multidisciplinares.',
 'A reatividade fina do Vue 3 combinada com ferramentas modernas de build entrega a melhor experiência de desenvolvimento do mercado atual.',
 '5 minutos de leitura', 142, 1, '2026-06-21 10:00:00'),

(2, 'Guia de Otimização de Consultas SQL', 'Banco de Dados', 'Rascunho',
 'Dicas essenciais para desenvolvedores juniores e plenos otimizarem suas queries, criarem índices inteligentes e evitarem gargalos.',
 'A performance de banco de dados relacional muitas vezes define o sucesso ou gargalo de sistemas de alto tráfego.\n\n### Análise de Planos de Execução\nUtilizar EXPLAIN ANALYZE é o primeiro passo para identificar Sequential Scans em tabelas volumosas. Índices B-Tree compostos e índices parciais devem ser desenhados com base nos filtros WHERE e cláusulas ORDER BY mais frequentes.\n\n### Evitando o Problema N+1\nMuitos ORMs geram dezenas de queries desnecessárias ao carregar coleções filhas. O uso adequado de JOINs e batch queries reduz o overhead de conexão pela metade.',
 'O índice certo não apenas acelera a leitura: poupa recursos de memória e IOPS vitais para a saúde da infraestrutura.',
 '7 minutos de leitura', 89, 2, '2026-06-18 15:30:00'),

(3, 'Como a Inteligência Artificial modela o futuro', 'Inteligência Artificial', 'Publicado',
 'Uma análise abrangente sobre modelos fundacionais, automação cognitiva e os desafios éticos na ciência moderna.',
 'Os modelos fundacionais redefiniram o panorama da computação contemporânea. Modelos generativos agora aceleram desde a descoberta de novos fármacos até o desenvolvimento de código seguro.\n\n### Alinhamento e Ética em Pesquisa\nGarantir alinhamento de intenção e mitigar alucinações cognitivas permanece como um dos maiores desafios em aberto na literatura de Machine Learning.\n\nO papel das universidades e institutos de pesquisa na publicação de benchmarks abertos é o alicerce para uma tecnologia responsável.',
 'O verdadeiro poder da IA não reside em substituir a cognição humana, mas em amplificar nossa capacidade de investigação científica.',
 '10 minutos de leitura', 312, 3, '2026-06-10 11:20:00'),

(4, 'Introdução à Engenharia de Software Avançada', 'Engenharia de Software', 'Publicado',
 'Práticas de arquitetura resiliente, microsserviços orientados a eventos e governança de software corporativo.',
 'Projetar sistemas de grande porte exige uma visão holística que engloba desacoplamento arquitetural, observabilidade distribuída e cultura DevOps.\n\n### Microsserviços e Event-Driven Architecture\nA transição de monólitos para sistemas orientados a eventos permite escalabilidade independente, porém introduz complexidades de consistência eventual e tracing distribuído.',
 'Uma arquitetura bem-sucedida é aquela que evolui com os requisitos do domínio com o mínimo de atrito possível.',
 '8 minutos de leitura', 245, 4, '2026-06-05 09:00:00');

INSERT INTO artigo_colaborador (artigo_id, colaborador_nome) VALUES
(1, 'Ana Silva'),
(1, 'Breno M.'),
(3, 'Dr. Roberto Lima'),
(4, 'Daniel C.'),
(4, 'Luiz B.');

INSERT INTO comentario (artigo_id, usuario_id, texto, data_comentario) VALUES
(1, 6, 'Excelente artigo! A Composition API realmente mudou o jogo no dia a dia da nossa equipe.', '2026-06-21 12:00:00'),
(1, 7, 'Artigo muito didático para quem está saindo do Vue 2 agora. Parabéns aos envolvidos!', '2026-06-21 14:30:00'),
(2, 1, 'Muito bom, o exemplo de B-Tree ajudou bastante a resolver uma lentidão que tínhamos em produção.', '2026-06-19 09:15:00'),
(3, 5, 'A reflexão sobre alinhamento ético é fundamental. Compartilhei com meus alunos de pós-graduação.', '2026-06-11 16:45:00');

INSERT INTO forum (id, nome, categoria, descricao, status) VALUES
(1, 'Desenvolvimento Web', 'Web & Front-end', 'Discussões gerais sobre frameworks frontend, backend, arquitetura web e tendências de mercado.', 'Ativo'),
(2, 'Banco de Dados & Storage', 'Infraestrutura & Dados', 'Fórum focado em bancos relacionais, NoSQL, indexação de alta escala e modelagem de dados.', 'Ativo'),
(3, 'Inteligência Artificial & Machine Learning', 'IA & Ciência de Dados', 'Pesquisa acadêmica e aplicações práticas de redes neurais, LLMs, visão computacional e NLP.', 'Ativo'),
(4, 'Engenharia de Software & Práticas DevOps', 'Processos & Arquitetura', 'Boas práticas de código, CI/CD, microsserviços, governança e testes de software.', 'Inativo');

INSERT INTO topico (id, forum_id, usuario_id, titulo, mensagem, data_criacao) VALUES
(101, 1, 2, 'Como centralizar uma div?', 'Qual é a melhor abordagem moderna para centralizar elementos em CSS?', '2026-06-20 14:20:00'),
(102, 1, 1, 'Vale a pena migrar para Nuxt 3 em 2026?', 'Quais os prós e contras na visão de vocês sobre o ecossistema Nuxt?', '2026-06-21 09:10:00'),
(103, 1, 7, 'WebAssembly: performance real vs hype', 'Alguém já utilizou Rust compilado para Wasm em produção no navegador?', '2026-06-19 18:00:00'),
(201, 2, 2, 'PostgreSQL vs CockroachDB para distribuição global', 'Comparativo de latência e consistência ACID distribuída.', '2026-06-18 11:00:00'),
(202, 2, 6, 'Melhores estratégias de sharding em bancos relacionais', 'Como lidar com chaves de sharding em cenários multitenant?', '2026-06-17 15:40:00'),
(301, 3, 3, 'Técnicas de quantização 4-bit para inferência local', 'Resultados práticos de compressão com AWQ e GGUF.', '2026-06-20 16:00:00'),
(302, 3, 5, 'Fine-tuning supervisionado vs DPO: benchmarks recentes', 'Avaliando estabilidade e convergência em modelos instruídos.', '2026-06-18 13:20:00'),
(401, 4, 4, 'Clean Architecture em microsserviços Go', 'Organização de pastas e isolamento de camadas de domínio.', '2026-06-14 10:15:00');

INSERT INTO denuncia (id, artigo_id, usuario_denunciante_id, motivo, categoria, detalhes, status, data_denuncia) VALUES
(1, 1, 6, 'Plágio Integral', 'Plágio Integral', 'Trechos idênticos a publicação internacional sem atribuição direta.', 'PENDENTE', '2026-06-08 10:00:00'),
(2, 3, 7, 'Fake News Científica', 'Fake News Científica', 'Citações de artigos inexistentes no parágrafo 3.', 'PENDENTE', '2026-06-09 11:30:00'),
(3, 4, 6, 'Linguagem Ofensiva', 'Linguagem Ofensiva', 'Comentários inadequados anexados à publicação.', 'PENDENTE', '2026-06-09 16:45:00');

INSERT INTO notificacao (usuario_id, titulo, mensagem, lida) VALUES
(5, 'Bem-vindo ao Note G#', 'Sua conta de pesquisadora foi validada com sucesso.', FALSE),
(5, 'Novo comentário', 'Prof. Marcos Silva comentou na sua publicação recente.', FALSE);
