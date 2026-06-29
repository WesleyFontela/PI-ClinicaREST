CREATE DATABASE IF NOT EXISTS clinicarest_db;
USE clinicarest_db;

-- Tabela de usuários
CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(50) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL,
    perfil VARCHAR(20) NOT NULL
);

-- Tabela de médicos
CREATE TABLE IF NOT EXISTS medico (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    especialidade VARCHAR(100),
    crm VARCHAR(20) UNIQUE NOT NULL,
    usuario_id INT UNIQUE,
    CONSTRAINT fk_medico_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuario(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- Tabela de pacientes
CREATE TABLE IF NOT EXISTS paciente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    telefone VARCHAR(20)
);

-- Tabela de consultas
CREATE TABLE IF NOT EXISTS consulta (
    id INT AUTO_INCREMENT PRIMARY KEY,
    paciente_id INT NOT NULL,
    medico_id INT NOT NULL,
    data_agendada DATE NOT NULL,
    hora_agendada TIME NOT NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT fk_consulta_paciente
        FOREIGN KEY (paciente_id) REFERENCES paciente(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_consulta_medico
        FOREIGN KEY (medico_id) REFERENCES medico(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    UNIQUE KEY uq_medico_data_hora (medico_id, data_agendada, hora_agendada)
);

-- Índices úteis
CREATE INDEX idx_consulta_paciente ON consulta(paciente_id);
CREATE INDEX idx_consulta_medico  ON consulta(medico_id);
CREATE INDEX idx_paciente_cpf     ON paciente(cpf);
CREATE INDEX idx_medico_crm      ON medico(crm);
CREATE INDEX idx_medico_usuario_id ON medico(usuario_id);

-- Seed de dados
-- Senhas em texto plano para facilitar avaliação
INSERT INTO usuario (login, senha, perfil) VALUES
('admin', '123', 'ADMIN'),
('ana', '123', 'MEDICO'),
('carlos', '123', 'MEDICO'),
('roberto', '123', 'MEDICO'),
('recep', '123', 'RECEPCIONISTA');

INSERT INTO medico (nome, especialidade, crm, usuario_id) VALUES
('Dra. Ana', 'Pediatria', 'CRM456', 2),
('Dr. Carlos', 'Cardiologia', 'CRM123', 3),
('Dr. Roberto', 'Ortopedia', 'CRM789', 4);

INSERT INTO paciente (nome, cpf, telefone) VALUES
('João Silva', '111.111.111-11', '99999-1111'),
('Maria Souza', '222.222.222-22', '99999-2222'),
('Carlos Pereira', '333.333.333-33', '99999-3333');

INSERT INTO consulta (paciente_id, medico_id, data_agendada, hora_agendada, status) VALUES
(1, 1, '2025-11-25', '10:00:00', 'AGENDADA'),
(2, 2, '2025-11-26', '14:30:00', 'AGENDADA'),
(3, 3, '2025-11-27', '09:00:00', 'REALIZADA'),
(1, 2, '2025-11-28', '11:15:00', 'CANCELADA');