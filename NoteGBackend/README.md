# Note G# (Ada Web) - Back-End Java Web

Projeto de Back-End Web construído com **Java Web (Jakarta EE 11 / Servlet 6.1)**, **Apache Tomcat 11** e **MariaDB**.

---

## 🏛️ Arquitetura do Sistema

O projeto adota a arquitetura desacoplada **RESTful Web Services + SPA (Single Page Application)**.

```
NoteGBackend/
├── nbproject/                 # Configurações do Apache NetBeans (Ant Web Project)
├── lib/                       # Bibliotecas locais (JSON-B, Yasson, MariaDB Connector, JSTL)
│   ├── JSON/                  # jakarta.json.bind-api, yasson 3.0.4, parsson
│   └── MariaDB-ConnectorJ/    # mariadb-java-client 3.5.6
├── pom.xml                    # Configuração para compilação via Apache Maven
├── build.xml                  # Script Ant de build e empacotamento
├── sql/
│   └── noteg_schema.sql       # Script DDL e DML completo (tabelas e seed data)
├── src/java/noteg/
│   ├── jdbc/
│   │   └── ConnectionFactory.java    # Fábrica de conexões com driver MariaDB
│   ├── dao/
│   │   ├── DAO.java                  # DAO genérico abstrato implementando AutoCloseable
│   │   ├── UsuarioDAO.java           # Persistência e consultas de Usuários
│   │   ├── ArtigoDAO.java            # Artigos, colaboradores, curtidas e comentários
│   │   ├── ComentarioDAO.java        # Comentários de artigos
│   │   ├── ForumDAO.java             # Fóruns de discussão
│   │   ├── TopicoDAO.java            # Tópicos vinculados a fóruns
│   │   ├── DenunciaDAO.java          # Moderação e denúncias de artigos
│   │   └── NotificacaoDAO.java       # Notificações de usuários
│   ├── entidades/
│   │   ├── Usuario.java              # Entidade Usuário (UC03-UC12, UC26, UC28, UC29)
│   │   ├── Artigo.java               # Entidade Artigo (UC13-UC15, UC18-UC20)
│   │   ├── Comentario.java           # Entidade Comentário (UC14, UC15)
│   │   ├── Forum.java                # Entidade Fórum (UC21, UC23, UC24)
│   │   ├── Topico.java               # Entidade Tópico (UC21, UC22)
│   │   ├── Denuncia.java             # Entidade Denúncia (UC16, UC25-UC27)
│   │   └── Notificacao.java          # Entidade Notificação (UC17)
│   ├── servicos/                     # Camada de Serviços de Negócio
│   │   ├── UsuarioServices.java
│   │   ├── ArtigoServices.java
│   │   ├── ForumServices.java
│   │   └── DenunciaServices.java
│   ├── excecoes/
│   │   ├── ValidacaoException.java   # Exceção para regras de negócio/validação
│   │   └── NaoEncontradoException.java # Exceção 404
│   ├── utils/
│   │   └── Utils.java                # Leitura de JSON do request e conversões
│   ├── controladores/
│   │   ├── filtros/
│   │   │   ├── CORSFilter.java               # Habilita CORS para requisições SPA
│   │   │   └── ConfigurarEncodingFilter.java # Garante UTF-8 nas requisições
│   │   └── restful/
│   │       ├── Resposta.java                 # Record padronizado (mensagem, dados)
│   │       ├── AuthRestfulServlet.java       # /api/auth/*
│   │       ├── UsuarioRestfulServlet.java    # /api/usuarios/*
│   │       ├── ArtigoRestfulServlet.java     # /api/artigos/*
│   │       ├── ForumRestfulServlet.java      # /api/foruns/*
│   │       ├── AdminRestfulServlet.java      # /api/admin/*
│   │       └── NotificacaoRestfulServlet.java# /api/notificacoes/*
│   └── testes/
│       ├── TesteConnectionFactory.java       # Teste de conexão JDBC
│       ├── TesteArtigoDAO.java               # Teste de consultas de artigos
│       └── TesteUsuarioDAO.java              # Teste de usuários e autenticação
└── web/
    ├── WEB-INF/web.xml                       # Descritor de implantação Jakarta Servlet 6.1
    └── index.html                            # Página de boas-vindas da API no Tomcat
```

---

## 🗄️ Banco de Dados MariaDB

O banco de dados é inicializado através do script [`sql/noteg_schema.sql`].

### Executar o script no terminal:
```bash
mariadb -u root < sql/noteg_schema.sql
```

### Tabelas Criadas:
1. `usuario`: Dados cadastrais, senhas, papéis (VISITANTE, NAO_CIENTISTA, CIENTISTA, ADMIN), status (ATIVO, BANIDO), documentação, vínculo Lattes e data de suspensão.
2. `artigo`: Título, categoria, status (Rascunho, Publicado, Em Revisão), resumo, conteúdo completo, tempo de leitura, curtidas e autor.
3. `artigo_colaborador`: Tabela associativa de coautores e colaboradores de artigos.
4. `artigo_curtida`: Chaves compostas (artigo_id, usuario_id) para controle único de curtidas.
5. `comentario`: Mensagens e comentários vinculados a artigos e usuários.
6. `forum`: Fóruns temáticos e seus status (Ativo / Inativo).
7. `topico`: Tópicos de discussão vinculados aos fóruns.
8. `denuncia`: Denúncias de artigos para o painel administrativo de moderação.
9. `notificacao`: Notificações enviadas aos usuários.

---

## 🚀 Como Executar

### Opção 1: Via Apache NetBeans (Recomendado)
1. Abra o **Apache NetBeans**.
2. Clique em **File > Open Project...** e selecione a pasta `NoteGBackend` (ou através do atalho em `~/NetBeansProjects/NoteGBackend`).
3. Clique com o botão direito no projeto e selecione **Run** (ou pressione `F6`).
4. O NetBeans compilará o projeto com o Ant, implantará o WAR no Apache Tomcat 11 e abrirá `http://localhost:8080/NoteGBackend/`.

### Opção 2: Linha de comando com Apache Ant
```bash
cd NoteGBackend
/usr/lib/netbeans/extide/ant/bin/ant dist
# Copiar para a pasta webapps do Tomcat:
cp dist/NoteGBackend.war /home/feer/Downloads/apache-tomcat-11.0.24/webapps/
```

### Opção 3: Linha de comando com Apache Maven
```bash
cd NoteGBackend
mvn clean package
```

---

## 📋 Mapeamento Completo dos 29 Casos de Uso (UC01 a UC29)

| Caso de Uso | Nome | Camada / Endpoint RESTful | Método HTTP |
|---|---|---|---|
| **UC01** | Sobre nós | SPA Front-end (`pages/comum/sobrenos.html`) | - |
| **UC02** | Personalizar tema | SPA Front-end (`context/theme.js`) | Local |
| **UC03** | Gerenciar conta | `GET /api/usuarios/{id}` / Navbar | `GET` |
| **UC04** | Cadastro de visitante | `/api/auth/register` (`AuthRestfulServlet`) | `POST` |
| **UC05** | Login | `/api/auth/login` (`AuthRestfulServlet`) | `POST` |
| **UC06** | Sair da conta | `/api/auth/logout` (`AuthRestfulServlet`) | `POST` |
| **UC07** | Recuperar senha | `/api/auth/recover` e `/api/auth/reset` | `POST` |
| **UC08** | Gestão de perfil | `/api/usuarios/{id}` (`UsuarioRestfulServlet`) | `GET` |
| **UC09** | Alterar dados | `/api/usuarios/{id}` (`UsuarioRestfulServlet`) | `PUT` |
| **UC10** | Atualizar documentação | `/api/usuarios/{id}/documentacao` | `PUT` |
| **UC11** | Candidatura a cientista | `/api/usuarios/{id}/candidatura` | `PUT` |
| **UC12** | Excluir conta | `/api/usuarios/{id}` (`UsuarioRestfulServlet`) | `DELETE` |
| **UC13** | Pesquisar artigos | `/api/artigos?busca=...&categoria=...` | `GET` |
| **UC14** | Ler artigos | `/api/artigos/{id}` (`ArtigoRestfulServlet`) | `GET` |
| **UC15** | Interagir com artigo (curtir/comentar) | `/api/artigos/{id}/curtir` e `/api/artigos/{id}/comentarios` | `POST` |
| **UC16** | Denunciar artigos | `/api/artigos/{id}/denunciar` (`ArtigoRestfulServlet`) | `POST` |
| **UC17** | Acessar notificações | `/api/notificacoes` e `/api/notificacoes/{id}/lida` | `GET`, `PUT` |
| **UC18** | Criar postagem / artigo | `/api/artigos` (`ArtigoRestfulServlet`) | `POST` |
| **UC19** | Editar postagem | `/api/artigos/{id}` (`ArtigoRestfulServlet`) | `PUT` |
| **UC20** | Gerenciar artigos | `/api/artigos?autorId={id}` e `/api/artigos/{id}` | `GET`, `DELETE` |
| **UC21** | Gerenciar fóruns | `/api/foruns` (`ForumRestfulServlet`) | `GET`, `POST` |
| **UC22** | Criar tópico | `/api/foruns/{id}/topicos` (`ForumRestfulServlet`) | `POST` |
| **UC23** | Editar fórum | `/api/foruns/{id}` (`ForumRestfulServlet`) | `PUT` |
| **UC24** | Fechar / reabrir fórum | `/api/foruns/{id}/status` (`ForumRestfulServlet`) | `PUT` |
| **UC25** | Listar denúncias | `/api/admin/denuncias` (`AdminRestfulServlet`) | `GET` |
| **UC26** | Banir usuários | `/api/admin/denuncias/{id}/banir` ou `/api/admin/banir/{id}` | `POST` |
| **UC27** | Rejeitar denúncia | `/api/admin/denuncias/{id}/rejeitar` (`AdminRestfulServlet`) | `POST` |
| **UC28** | Visualizar usuários banidos | `/api/admin/banidos` (`AdminRestfulServlet`) | `GET` |
| **UC29** | Revogar banimento / Desbanir | `/api/admin/banidos/{id}/desbanir` | `POST` |
