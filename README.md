# Blogging App Spring Boot

Este projeto é uma aplicação de Blog desenvolvida com Java, Spring Boot, JWT e H2 Database. Ele permite o cadastro de usuários, autenticação via JWT, publicação, atualização, exclusão e consulta de posts, além de integração com Swagger para documentação da API.

## Funcionalidades
- Cadastro de usuário
- Login com autenticação JWT
- Publicação de posts
- Atualização e exclusão de posts
- Consulta de posts por usuário e por ID
- Contagem de posts
- Proteção de endpoints com JWT
- Testes automatizados (JUnit)
- Banco de dados H2 em memória
- Documentação Swagger

## Estrutura do Projeto
```
blog/
├── src/
│   ├── main/
│   │   ├── java/com/app/blog/
│   │   │   ├── controllers/
│   │   │   ├── dto/
│   │   │   ├── models/
│   │   │   ├── repository/
│   │   │   ├── util/
│   │   │   ├── BlogApplication.java
│   │   │   ├── JwtFilter.java
│   │   │   ├── SwaggerConfig.java
│   │   ├── resources/
│   │   │   ├── application.properties
│   │   │   ├── schema.sql
│   │   │   ├── static/
│   │   │   ├── templates/
│   ├── test/
│   │   ├── java/com/app/blog/BlogApplicationTests.java
├── pom.xml
├── HELP.md
├── .gitignore
```

## Principais Tecnologias
- Java 8+
- Spring Boot 2.2.6
- Spring Data JPA
- Spring Security
- JWT (JSON Web Token)
- H2 Database
- Swagger (Springfox)
- JUnit

## Como rodar o projeto
1. Clone o repositório:
   ```sh
   git clone https://github.com/galencar1/blogging-app-spring-boot.git
   ```
2. Entre na pasta do projeto:
   ```sh
   cd blogging-app-spring-boot
   ```
3. Execute a aplicação:
   ```sh
   ./mvnw spring-boot:run
   ```
4. Acesse a documentação Swagger:
   - Normalmente disponível em: `http://localhost:8080/swagger-ui.html`

## Testes
Para rodar os testes automatizados:
```sh
./mvnw test
```

## Segurança
- As senhas dos usuários devem ser criptografadas antes de salvar no banco (recomenda-se BCrypt).
- Os endpoints protegidos exigem JWT válido no header `Authorization`.
- Não exponha dados sensíveis em arquivos versionados.

## Observações
- O banco H2 é usado apenas para desenvolvimento/teste.
- O arquivo `.gitignore` está configurado para evitar o versionamento de arquivos de build, IDE, banco local e dados sensíveis.

## Autor
- Gabriel Alencar
- github.com/galencar1
