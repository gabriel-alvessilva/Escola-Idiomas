-- Script de referência. A aplicação executa isto sozinha ao iniciar.
CREATE DATABASE IF NOT EXISTS escola_idiomas
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE escola_idiomas;

CREATE TABLE IF NOT EXISTS professor (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    nome             VARCHAR(100) NOT NULL,
    cpf              CHAR(11)     NOT NULL UNIQUE,
    email            VARCHAR(120) NOT NULL,
    telefone         VARCHAR(11)  NOT NULL,
    idioma_principal VARCHAR(30)  NOT NULL,
    cep              CHAR(8)      NOT NULL,
    logradouro       VARCHAR(150) NOT NULL,
    numero           VARCHAR(10)  NOT NULL,
    bairro           VARCHAR(100) NOT NULL,
    cidade           VARCHAR(100) NOT NULL,
    uf               CHAR(2)      NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS turma (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nome          VARCHAR(80)   NOT NULL,
    idioma        VARCHAR(30)   NOT NULL,
    nivel         VARCHAR(20)   NOT NULL,
    capacidade    INT           NOT NULL,
    valor_base    DECIMAL(10,2) NOT NULL,
    tipo          VARCHAR(10)   NOT NULL,
    sala          VARCHAR(30)   NULL,
    taxa_material DECIMAL(10,2) NULL,
    plataforma    VARCHAR(40)   NULL,
    link_aula     VARCHAR(200)  NULL,
    professor_id  INT           NOT NULL,
    CONSTRAINT fk_turma_professor FOREIGN KEY (professor_id) REFERENCES professor(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
