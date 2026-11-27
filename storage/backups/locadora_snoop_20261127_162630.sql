/*M!999999\- enable the sandbox mode */ 
-- MariaDB dump 10.19  Distrib 10.11.19-MariaDB, for Win64 (AMD64)
--
-- Host: localhost    Database: locadora_snoop
-- ------------------------------------------------------
-- Server version	10.11.19-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `locadora_snoop`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `locadora_snoop` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;

USE `locadora_snoop`;

--
-- Table structure for table `backup_historico`
--

DROP TABLE IF EXISTS `backup_historico`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_historico` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `usuario_id` int(11) DEFAULT NULL,
  `caminho` varchar(500) NOT NULL,
  `tipo` varchar(30) NOT NULL DEFAULT 'COMPLETO',
  `tamanho_bytes` bigint(20) NOT NULL DEFAULT 0,
  `data_backup` datetime NOT NULL DEFAULT current_timestamp(),
  `status` varchar(30) NOT NULL DEFAULT 'SUCESSO',
  `observacoes` text DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_bkp_usuario` (`usuario_id`),
  KEY `idx_bkp_data` (`data_backup`),
  CONSTRAINT `fk_bkp_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `backup_historico`
--

LOCK TABLES `backup_historico` WRITE;
/*!40000 ALTER TABLE `backup_historico` DISABLE KEYS */;
INSERT INTO `backup_historico` VALUES
(1,1,'C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_143827.sql','COMPLETO',29048,'2026-11-27 14:38:27','SUCESSO','Backup gerado pelo módulo administrativo.'),
(2,1,'C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_143919.sql','COMPLETO',36402,'2026-11-27 14:39:19','SUCESSO','Backup gerado pelo módulo administrativo.'),
(3,1,'C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_143953.sql','COMPLETO',44415,'2026-11-27 14:39:53','SUCESSO','Backup gerado pelo módulo administrativo.'),
(4,1,'C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_151822.sql','COMPLETO',55582,'2026-11-27 15:18:22','SUCESSO','Backup gerado pelo módulo administrativo.'),
(5,1,'C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_153129.sql','COMPLETO',64556,'2026-11-27 15:31:30','SUCESSO','Backup gerado pelo módulo administrativo.'),
(6,1,'C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_154556.sql','COMPLETO',74075,'2026-11-27 15:45:56','SUCESSO','Backup gerado pelo módulo administrativo.'),
(7,1,'C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_160409.sql','COMPLETO',86832,'2026-11-27 16:04:09','SUCESSO','Backup gerado pelo módulo administrativo.'),
(8,1,'C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_160709.sql','COMPLETO',96168,'2026-11-27 16:07:10','SUCESSO','Backup gerado pelo módulo administrativo.'),
(9,1,'C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_160822.sql','COMPLETO',105408,'2026-11-27 16:08:22','SUCESSO','Backup gerado pelo módulo administrativo.'),
(10,1,'C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_162529.sql','COMPLETO',114963,'2026-11-27 16:25:30','SUCESSO','Backup gerado pelo módulo administrativo.');
/*!40000 ALTER TABLE `backup_historico` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `caixa`
--

DROP TABLE IF EXISTS `caixa`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `caixa` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `data_abertura` datetime NOT NULL DEFAULT current_timestamp(),
  `data_fechamento` datetime DEFAULT NULL,
  `usuario_id` int(11) NOT NULL,
  `valor_abertura` decimal(10,2) NOT NULL DEFAULT 0.00,
  `valor_fechamento` decimal(10,2) DEFAULT NULL,
  `total_entradas` decimal(10,2) NOT NULL DEFAULT 0.00,
  `total_saidas` decimal(10,2) NOT NULL DEFAULT 0.00,
  `status` enum('ABERTO','FECHADO') NOT NULL DEFAULT 'ABERTO',
  `observacoes` text DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_caixa_usuario` (`usuario_id`),
  KEY `idx_caixa_status` (`status`),
  CONSTRAINT `fk_caixa_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `caixa`
--

LOCK TABLES `caixa` WRITE;
/*!40000 ALTER TABLE `caixa` DISABLE KEYS */;
INSERT INTO `caixa` VALUES
(1,'2026-11-27 14:38:27','2026-11-27 14:38:27',1,50.00,50.00,0.00,0.00,'FECHADO','Fechamento do teste'),
(2,'2026-11-27 14:39:19','2026-11-27 14:39:19',1,50.00,56.00,6.00,0.00,'FECHADO','Fechamento do teste'),
(3,'2026-11-27 14:39:53','2026-11-27 14:39:53',1,50.00,56.00,6.00,0.00,'FECHADO','Fechamento do teste'),
(4,'2026-11-27 15:18:22','2026-11-27 15:18:22',1,50.00,56.00,6.00,0.00,'FECHADO','Fechamento do teste'),
(5,'2026-11-27 15:31:29','2026-11-27 15:31:29',1,50.00,66.00,16.00,0.00,'FECHADO','Fechamento do teste'),
(6,'2026-11-27 15:45:55','2026-11-27 15:45:55',1,50.00,66.00,16.00,0.00,'FECHADO','Fechamento do teste'),
(7,'2026-11-27 16:04:09','2026-11-27 16:04:09',1,50.00,50.00,0.00,0.00,'FECHADO','Fechamento do teste'),
(8,'2026-11-27 16:07:09','2026-11-27 16:07:09',1,50.00,66.00,16.00,0.00,'FECHADO','Fechamento do teste'),
(9,'2026-11-27 16:08:22','2026-11-27 16:08:22',1,50.00,56.00,6.00,0.00,'FECHADO','Fechamento do teste'),
(10,'2026-11-27 16:25:29','2026-11-27 16:25:29',1,50.00,66.00,16.00,0.00,'FECHADO','Fechamento do teste'),
(11,'2026-11-27 16:26:30','2026-11-27 16:26:30',1,50.00,50.00,0.00,0.00,'FECHADO','Fechamento do teste');
/*!40000 ALTER TABLE `caixa` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categorias`
--

DROP TABLE IF EXISTS `categorias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `categorias` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nome` varchar(100) NOT NULL,
  `descricao` text DEFAULT NULL,
  `ativo` tinyint(1) NOT NULL DEFAULT 1,
  `criado_em` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `nome` (`nome`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categorias`
--

LOCK TABLES `categorias` WRITE;
/*!40000 ALTER TABLE `categorias` DISABLE KEYS */;
INSERT INTO `categorias` VALUES
(1,'C091ED5D9BE0F','Categoria do teste',1,'2026-11-27 14:38:26'),
(2,'C3FCDA2C2685B','Categoria do teste',1,'2026-11-27 14:39:18'),
(3,'C41EF4A69DA29','Categoria do teste',1,'2026-11-27 14:39:52'),
(4,'C6D52A5A9A85A','Categoria do teste',1,'2026-11-27 15:18:21'),
(5,'CEC359F24BBFC','Categoria do teste',1,'2026-11-27 15:31:28'),
(6,'C272E36740CEF','Categoria do teste',1,'2026-11-27 15:45:54'),
(7,'CFE54136994F7','Categoria do teste',1,'2026-11-27 16:04:08'),
(8,'C6DFE5D50E6D8','Categoria do teste',1,'2026-11-27 16:07:08'),
(9,'C491230C0828C','Categoria do teste',1,'2026-11-27 16:08:21'),
(10,'C944514984224','Categoria do teste',1,'2026-11-27 16:25:28'),
(11,'CB7CC88D92184','Categoria do teste',1,'2026-11-27 16:26:29');
/*!40000 ALTER TABLE `categorias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `clientes`
--

DROP TABLE IF EXISTS `clientes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `clientes` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nome` varchar(180) NOT NULL,
  `cpf` varchar(14) NOT NULL,
  `rg` varchar(20) DEFAULT NULL,
  `data_nascimento` date DEFAULT NULL,
  `telefone` varchar(20) DEFAULT NULL,
  `whatsapp` varchar(20) DEFAULT NULL,
  `email` varchar(180) DEFAULT NULL,
  `cep` varchar(10) DEFAULT NULL,
  `endereco` varchar(200) DEFAULT NULL,
  `numero` varchar(20) DEFAULT NULL,
  `bairro` varchar(100) DEFAULT NULL,
  `cidade` varchar(100) DEFAULT NULL,
  `estado` char(2) DEFAULT NULL,
  `data_cadastro` datetime NOT NULL DEFAULT current_timestamp(),
  `observacoes` text DEFAULT NULL,
  `situacao` enum('ATIVO','BLOQUEADO','INADIMPLENTE','INATIVO') NOT NULL DEFAULT 'ATIVO',
  `excluido` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `cpf` (`cpf`),
  KEY `idx_cliente_nome` (`nome`),
  KEY `idx_cliente_situacao` (`situacao`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `clientes`
--

LOCK TABLES `clientes` WRITE;
/*!40000 ALTER TABLE `clientes` DISABLE KEYS */;
INSERT INTO `clientes` VALUES
(1,'Cliente CLI-3FCDA2C2685B','048.701.734-09','RG3FCDA2C2685B','1990-01-01','11988887777','11988887777','cli-3fcda2c2685b@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 14:39:18','Cadastro de teste','ATIVO',0),
(2,'Cliente DEV-3FCDA2C2685B','944.492.770-90','RG3FCDA2C2685B','1990-01-01','11988887777','11988887777','dev-3fcda2c2685b@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 14:39:19','Cadastro de teste','ATIVO',0),
(3,'Cliente RES-3FCDA2C2685B','392.957.943-03','RG3FCDA2C2685B','1990-01-01','11988887777','11988887777','res-3fcda2c2685b@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 14:39:19','Cadastro de teste','ATIVO',0),
(4,'Cliente CLI-41EF4A69DA29','356.493.006-07','RG41EF4A69DA29','1990-01-01','11988887777','11988887777','cli-41ef4a69da29@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 14:39:52','Cadastro de teste','ATIVO',0),
(5,'Cliente DEV-41EF4A69DA29','071.785.277-65','RG41EF4A69DA29','1990-01-01','11988887777','11988887777','dev-41ef4a69da29@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 14:39:52','Cadastro de teste','ATIVO',0),
(6,'Cliente RES-41EF4A69DA29','907.344.351-26','RG41EF4A69DA29','1990-01-01','11988887777','11988887777','res-41ef4a69da29@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 14:39:53','Cadastro de teste','ATIVO',0),
(7,'Cliente CLI-6D52A5A9A85A','256.823.915-86','RG6D52A5A9A85A','1990-01-01','11988887777','11988887777','cli-6d52a5a9a85a@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 15:18:21','Cadastro de teste','ATIVO',0),
(8,'Cliente DEV-6D52A5A9A85A','417.487.485-99','RG6D52A5A9A85A','1990-01-01','11988887777','11988887777','dev-6d52a5a9a85a@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 15:18:21','Cadastro de teste','ATIVO',0),
(9,'Cliente RES-6D52A5A9A85A','300.133.489-49','RG6D52A5A9A85A','1990-01-01','11988887777','11988887777','res-6d52a5a9a85a@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 15:18:22','Cadastro de teste','ATIVO',0),
(10,'Cliente CLI-EC359F24BBFC','944.962.456-98','RGEC359F24BBFC','1990-01-01','11988887777','11988887777','cli-ec359f24bbfc@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 15:31:28','Cadastro de teste','ATIVO',0),
(11,'Cliente DEV-EC359F24BBFC','140.087.017-88','RGEC359F24BBFC','1990-01-01','11988887777','11988887777','dev-ec359f24bbfc@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 15:31:29','Cadastro de teste','ATIVO',0),
(12,'Cliente RES-EC359F24BBFC','228.152.066-84','RGEC359F24BBFC','1990-01-01','11988887777','11988887777','res-ec359f24bbfc@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 15:31:29','Cadastro de teste','ATIVO',0),
(13,'Cliente CLI-272E36740CEF','996.252.061-40','RG272E36740CEF','1990-01-01','11988887777','11988887777','cli-272e36740cef@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 15:45:54','Cadastro de teste','ATIVO',0),
(14,'Cliente DEV-272E36740CEF','907.508.882-53','RG272E36740CEF','1990-01-01','11988887777','11988887777','dev-272e36740cef@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 15:45:55','Cadastro de teste','ATIVO',0),
(15,'Cliente RES-272E36740CEF','302.235.017-19','RG272E36740CEF','1990-01-01','11988887777','11988887777','res-272e36740cef@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 15:45:55','Cadastro de teste','ATIVO',0),
(16,'Cliente CLI-FE54136994F7','518.168.847-07','RGFE54136994F7','1990-01-01','11988887777','11988887777','cli-fe54136994f7@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:04:08','Cadastro de teste','ATIVO',0),
(17,'Cliente DEV-FE54136994F7','007.106.589-07','RGFE54136994F7','1990-01-01','11988887777','11988887777','dev-fe54136994f7@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:04:08','Cadastro de teste','ATIVO',0),
(18,'Cliente RES-FE54136994F7','228.806.423-45','RGFE54136994F7','1990-01-01','11988887777','11988887777','res-fe54136994f7@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:04:08','Cadastro de teste','ATIVO',0),
(19,'Cliente CLI-6DFE5D50E6D8','219.700.145-04','RG6DFE5D50E6D8','1990-01-01','11988887777','11988887777','cli-6dfe5d50e6d8@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:07:08','Cadastro de teste','ATIVO',0),
(20,'Cliente DEV-6DFE5D50E6D8','499.502.377-18','RG6DFE5D50E6D8','1990-01-01','11988887777','11988887777','dev-6dfe5d50e6d8@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:07:09','Cadastro de teste','ATIVO',0),
(21,'Cliente RES-6DFE5D50E6D8','839.521.343-33','RG6DFE5D50E6D8','1990-01-01','11988887777','11988887777','res-6dfe5d50e6d8@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:07:09','Cadastro de teste','ATIVO',0),
(22,'Cliente CLI-491230C0828C','494.621.259-02','RG491230C0828C','1990-01-01','11988887777','11988887777','cli-491230c0828c@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:08:21','Cadastro de teste','ATIVO',0),
(23,'Cliente DEV-491230C0828C','358.636.740-67','RG491230C0828C','1990-01-01','11988887777','11988887777','dev-491230c0828c@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:08:21','Cadastro de teste','ATIVO',0),
(24,'Cliente RES-491230C0828C','207.482.516-18','RG491230C0828C','1990-01-01','11988887777','11988887777','res-491230c0828c@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:08:22','Cadastro de teste','ATIVO',0),
(25,'Cliente CLI-944514984224','446.888.213-10','RG944514984224','1990-01-01','11988887777','11988887777','cli-944514984224@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:25:28','Cadastro de teste','ATIVO',0),
(26,'Cliente DEV-944514984224','244.919.159-38','RG944514984224','1990-01-01','11988887777','11988887777','dev-944514984224@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:25:29','Cadastro de teste','ATIVO',0),
(27,'Cliente RES-944514984224','054.620.673-56','RG944514984224','1990-01-01','11988887777','11988887777','res-944514984224@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:25:29','Cadastro de teste','ATIVO',0),
(28,'Cliente CLI-B7CC88D92184','139.860.111-02','RGB7CC88D92184','1990-01-01','11988887777','11988887777','cli-b7cc88d92184@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:26:29','Cadastro de teste','ATIVO',0),
(29,'Cliente DEV-B7CC88D92184','158.840.397-19','RGB7CC88D92184','1990-01-01','11988887777','11988887777','dev-b7cc88d92184@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:26:29','Cadastro de teste','ATIVO',0),
(30,'Cliente RES-B7CC88D92184','888.375.051-91','RGB7CC88D92184','1990-01-01','11988887777','11988887777','res-b7cc88d92184@teste.com','01001000','Rua Teste','100','Centro','Sao Paulo','SP','2026-11-27 16:26:29','Cadastro de teste','ATIVO',0);
/*!40000 ALTER TABLE `clientes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `configuracoes`
--

DROP TABLE IF EXISTS `configuracoes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `configuracoes` (
  `chave` varchar(100) NOT NULL,
  `valor` text DEFAULT NULL,
  `descricao` varchar(200) DEFAULT NULL,
  `atualizado_em` datetime NOT NULL DEFAULT current_timestamp(),
  `atualizado_por` int(11) DEFAULT NULL,
  PRIMARY KEY (`chave`),
  KEY `fk_cfg_usuario` (`atualizado_por`),
  CONSTRAINT `fk_cfg_usuario` FOREIGN KEY (`atualizado_por`) REFERENCES `usuarios` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `configuracoes`
--

LOCK TABLES `configuracoes` WRITE;
/*!40000 ALTER TABLE `configuracoes` DISABLE KEYS */;
INSERT INTO `configuracoes` VALUES
('backup_dir','storage/backups','Diretório de backups','2026-11-27 09:57:18',NULL),
('dashboard_logo','','Logo exibido no dashboard','2026-11-27 16:25:33',1),
('multa_diaria','2.00','Valor da multa por dia de atraso','2026-11-27 09:57:18',NULL),
('prazo_reserva_dias','2','Prazo padrão de retirada de reservas','2026-11-27 09:57:18',NULL),
('tema','dark','Tema da interface (dark/light)','2026-11-27 09:57:18',NULL);
/*!40000 ALTER TABLE `configuracoes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `despesas`
--

DROP TABLE IF EXISTS `despesas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `despesas` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `descricao` varchar(200) NOT NULL,
  `categoria` varchar(100) DEFAULT NULL,
  `valor` decimal(10,2) NOT NULL DEFAULT 0.00,
  `data_despesa` datetime NOT NULL DEFAULT current_timestamp(),
  `usuario_id` int(11) NOT NULL,
  `observacoes` text DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_desp_usuario` (`usuario_id`),
  KEY `idx_desp_data` (`data_despesa`),
  CONSTRAINT `fk_desp_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `despesas`
--

LOCK TABLES `despesas` WRITE;
/*!40000 ALTER TABLE `despesas` DISABLE KEYS */;
/*!40000 ALTER TABLE `despesas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `devolucoes`
--

DROP TABLE IF EXISTS `devolucoes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `devolucoes` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `locacao_id` int(11) NOT NULL,
  `usuario_id` int(11) NOT NULL,
  `data_devolucao` datetime NOT NULL DEFAULT current_timestamp(),
  `dias_atraso` int(11) NOT NULL DEFAULT 0,
  `valor_multa` decimal(10,2) NOT NULL DEFAULT 0.00,
  `valor_pago` decimal(10,2) NOT NULL DEFAULT 0.00,
  `observacoes` text DEFAULT NULL,
  `comprovante` varchar(60) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dev_locacao` (`locacao_id`),
  KEY `fk_dev_usuario` (`usuario_id`),
  CONSTRAINT `fk_dev_loc` FOREIGN KEY (`locacao_id`) REFERENCES `locacoes` (`id`),
  CONSTRAINT `fk_dev_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `devolucoes`
--

LOCK TABLES `devolucoes` WRITE;
/*!40000 ALTER TABLE `devolucoes` DISABLE KEYS */;
INSERT INTO `devolucoes` VALUES
(1,2,1,'2026-11-27 14:39:19',3,6.00,6.00,'Atraso simulado','DEV-1795801159156-TJ5Y'),
(2,4,1,'2026-11-27 14:39:53',3,6.00,6.00,'Atraso simulado','DEV-1795801193003-2FJX'),
(3,7,1,'2026-11-27 15:18:22',3,6.00,6.00,'Atraso simulado','DEV-1795803502028-DM2C'),
(4,10,1,'2026-11-27 15:31:29',3,6.00,6.00,'Atraso simulado','DEV-1795804289300-5X7A'),
(5,13,1,'2026-11-27 15:45:55',3,6.00,6.00,'Atraso simulado','DEV-1795805155436-R3JF'),
(6,16,1,'2026-11-27 16:04:08',3,6.00,6.00,'Atraso simulado','DEV-1795806248673-R6RK'),
(7,19,1,'2026-11-27 16:07:09',3,6.00,6.00,'Atraso simulado','DEV-1795806429236-9YBQ'),
(8,22,1,'2026-11-27 16:08:22',3,6.00,6.00,'Atraso simulado','DEV-1795806502021-DPG8'),
(9,25,1,'2026-11-27 16:25:29',3,6.00,6.00,'Atraso simulado','DEV-1795807529329-UNEP'),
(10,28,1,'2026-11-27 16:26:29',3,6.00,6.00,'Atraso simulado','DEV-1795807589867-ZCHY');
/*!40000 ALTER TABLE `devolucoes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `exemplares`
--

DROP TABLE IF EXISTS `exemplares`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `exemplares` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `filme_id` int(11) NOT NULL,
  `codigo` varchar(40) NOT NULL,
  `status` enum('DISPONIVEL','LOCADO','RESERVADO','MANUTENCAO') NOT NULL DEFAULT 'DISPONIVEL',
  `observacoes` text DEFAULT NULL,
  `criado_em` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `codigo` (`codigo`),
  KEY `idx_exemplar_filme` (`filme_id`),
  KEY `idx_exemplar_status` (`status`),
  CONSTRAINT `fk_exemplar_filme` FOREIGN KEY (`filme_id`) REFERENCES `filmes` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=54 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `exemplares`
--

LOCK TABLES `exemplares` WRITE;
/*!40000 ALTER TABLE `exemplares` DISABLE KEYS */;
INSERT INTO `exemplares` VALUES
(2,1,'EX-1-B7A67DF4','DISPONIVEL',NULL,'2026-11-27 14:38:26'),
(3,1,'EX-1-CC9527E2','DISPONIVEL',NULL,'2026-11-27 14:38:27'),
(4,2,'EX-2-4EFAD4AC','LOCADO',NULL,'2026-11-27 14:39:18'),
(6,2,'EX-2-8574CD28','DISPONIVEL',NULL,'2026-11-27 14:39:18'),
(7,3,'EX-3-B9D8C78A','DISPONIVEL',NULL,'2026-11-27 14:39:19'),
(8,4,'EX-4-4CB0268B','DISPONIVEL',NULL,'2026-11-27 14:39:19'),
(10,5,'EX-5-897ACCB9','LOCADO',NULL,'2026-11-27 14:39:52'),
(11,5,'EX-5-DBC98554','DISPONIVEL',NULL,'2026-11-27 14:39:52'),
(12,6,'EX-6-043BC116','DISPONIVEL',NULL,'2026-11-27 14:39:52'),
(13,7,'EX-7-6255BC85','LOCADO',NULL,'2026-11-27 14:39:53'),
(14,8,'EX-8-BE6A0E70','LOCADO',NULL,'2026-11-27 15:18:21'),
(16,8,'EX-8-81C902A9','DISPONIVEL',NULL,'2026-11-27 15:18:21'),
(17,9,'EX-9-3C189C5C','DISPONIVEL',NULL,'2026-11-27 15:18:21'),
(18,10,'EX-10-4572068B','LOCADO',NULL,'2026-11-27 15:18:22'),
(20,11,'EX-11-B1796106','LOCADO',NULL,'2026-11-27 15:31:28'),
(21,11,'EX-11-E6C0171C','DISPONIVEL',NULL,'2026-11-27 15:31:28'),
(22,12,'EX-12-C3E72535','DISPONIVEL',NULL,'2026-11-27 15:31:29'),
(23,13,'EX-13-7C70C7D5','LOCADO',NULL,'2026-11-27 15:31:29'),
(24,14,'EX-14-A35B5903','LOCADO',NULL,'2026-11-27 15:45:55'),
(26,14,'EX-14-DB82E846','DISPONIVEL',NULL,'2026-11-27 15:45:55'),
(27,15,'EX-15-19F9961C','DISPONIVEL',NULL,'2026-11-27 15:45:55'),
(28,16,'EX-16-2B83D94A','LOCADO',NULL,'2026-11-27 15:45:55'),
(29,17,'EX-17-ED331988','LOCADO',NULL,'2026-11-27 16:04:08'),
(31,17,'EX-17-FFD6252F','DISPONIVEL',NULL,'2026-11-27 16:04:08'),
(32,18,'EX-18-9CB4BBE6','DISPONIVEL',NULL,'2026-11-27 16:04:08'),
(33,19,'EX-19-866EE2AD','LOCADO',NULL,'2026-11-27 16:04:08'),
(35,20,'EX-20-6EB074D0','LOCADO',NULL,'2026-11-27 16:07:08'),
(36,20,'EX-20-C8F4F570','DISPONIVEL',NULL,'2026-11-27 16:07:08'),
(37,21,'EX-21-9E5E0057','DISPONIVEL',NULL,'2026-11-27 16:07:09'),
(38,22,'EX-22-D569DF18','LOCADO',NULL,'2026-11-27 16:07:09'),
(39,23,'EX-23-68253BFD','LOCADO',NULL,'2026-11-27 16:08:21'),
(41,23,'EX-23-42014E6F','DISPONIVEL',NULL,'2026-11-27 16:08:21'),
(42,24,'EX-24-B7ABAA53','DISPONIVEL',NULL,'2026-11-27 16:08:21'),
(43,25,'EX-25-9BC94B15','LOCADO',NULL,'2026-11-27 16:08:22'),
(44,26,'EX-26-C48D99B9','LOCADO',NULL,'2026-11-27 16:25:28'),
(46,26,'EX-26-B604440A','DISPONIVEL',NULL,'2026-11-27 16:25:29'),
(47,27,'EX-27-9522F4C0','DISPONIVEL',NULL,'2026-11-27 16:25:29'),
(48,28,'EX-28-0B73C9D4','LOCADO',NULL,'2026-11-27 16:25:29'),
(49,29,'EX-29-F5111A4D','LOCADO',NULL,'2026-11-27 16:26:29'),
(51,29,'EX-29-73B4E934','DISPONIVEL',NULL,'2026-11-27 16:26:29'),
(52,30,'EX-30-EC32A23E','DISPONIVEL',NULL,'2026-11-27 16:26:29'),
(53,31,'EX-31-A10CDD0A','LOCADO',NULL,'2026-11-27 16:26:29');
/*!40000 ALTER TABLE `exemplares` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `filmes`
--

DROP TABLE IF EXISTS `filmes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `filmes` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `titulo` varchar(200) NOT NULL,
  `sinopse` text DEFAULT NULL,
  `genero_id` int(11) DEFAULT NULL,
  `categoria_id` int(11) DEFAULT NULL,
  `diretor` varchar(150) DEFAULT NULL,
  `elenco` text DEFAULT NULL,
  `ano_lancamento` int(11) DEFAULT NULL,
  `duracao_min` int(11) DEFAULT NULL,
  `classificacao` varchar(10) DEFAULT NULL,
  `idioma` varchar(60) DEFAULT NULL,
  `legenda` varchar(60) DEFAULT NULL,
  `distribuidora` varchar(150) DEFAULT NULL,
  `capa_path` varchar(255) DEFAULT NULL,
  `quantidade` int(11) NOT NULL DEFAULT 0,
  `disponivel` int(11) NOT NULL DEFAULT 0,
  `valor_locacao` decimal(10,2) NOT NULL DEFAULT 0.00,
  `status` enum('DISPONIVEL','INDISPONIVEL','MANUTENCAO') NOT NULL DEFAULT 'DISPONIVEL',
  `ativo` tinyint(1) NOT NULL DEFAULT 1,
  `criado_em` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `fk_filme_genero` (`genero_id`),
  KEY `fk_filme_categoria` (`categoria_id`),
  KEY `idx_filme_titulo` (`titulo`),
  KEY `idx_filme_status` (`status`),
  CONSTRAINT `fk_filme_categoria` FOREIGN KEY (`categoria_id`) REFERENCES `categorias` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_filme_genero` FOREIGN KEY (`genero_id`) REFERENCES `generos` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `filmes`
--

LOCK TABLES `filmes` WRITE;
/*!40000 ALTER TABLE `filmes` DISABLE KEYS */;
INSERT INTO `filmes` VALUES
(1,'FILME 091ED5D9BE0F','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,2,2,12.50,'DISPONIVEL',1,'2026-11-27 14:38:26'),
(2,'FILME 3FCDA2C2685B','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,2,1,12.50,'DISPONIVEL',1,'2026-11-27 14:39:18'),
(3,'OS IMORTAIS','Filme de teste',1,1,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,1,9.00,'DISPONIVEL',1,'2026-11-27 14:39:19'),
(4,'RES 3FCDA2C2685B','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,1,7.00,'DISPONIVEL',1,'2026-11-27 14:39:19'),
(5,'FILME 41EF4A69DA29','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,2,1,12.50,'DISPONIVEL',1,'2026-11-27 14:39:52'),
(6,'DEV 41EF4A69DA29','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,1,9.00,'DISPONIVEL',1,'2026-11-27 14:39:52'),
(7,'RES 41EF4A69DA29','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,0,7.00,'INDISPONIVEL',1,'2026-11-27 14:39:53'),
(8,'FILME 6D52A5A9A85A','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,2,1,12.50,'DISPONIVEL',1,'2026-11-27 15:18:21'),
(9,'DEV 6D52A5A9A85A','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,1,9.00,'DISPONIVEL',1,'2026-11-27 15:18:21'),
(10,'RES 6D52A5A9A85A','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,0,7.00,'INDISPONIVEL',1,'2026-11-27 15:18:22'),
(11,'FILME EC359F24BBFC','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,2,1,12.50,'DISPONIVEL',1,'2026-11-27 15:31:28'),
(12,'DEV EC359F24BBFC','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,1,9.00,'DISPONIVEL',1,'2026-11-27 15:31:29'),
(13,'RES EC359F24BBFC','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,0,7.00,'INDISPONIVEL',1,'2026-11-27 15:31:29'),
(14,'FILME 272E36740CEF','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,2,1,12.50,'DISPONIVEL',1,'2026-11-27 15:45:54'),
(15,'DEV 272E36740CEF','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,1,9.00,'DISPONIVEL',1,'2026-11-27 15:45:55'),
(16,'RES 272E36740CEF','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,0,7.00,'INDISPONIVEL',1,'2026-11-27 15:45:55'),
(17,'FILME FE54136994F7','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,2,1,12.50,'DISPONIVEL',1,'2026-11-27 16:04:08'),
(18,'DEV FE54136994F7','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,1,9.00,'DISPONIVEL',1,'2026-11-27 16:04:08'),
(19,'RES FE54136994F7','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,0,7.00,'INDISPONIVEL',1,'2026-11-27 16:04:08'),
(20,'FILME 6DFE5D50E6D8','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,2,1,12.50,'DISPONIVEL',1,'2026-11-27 16:07:08'),
(21,'DEV 6DFE5D50E6D8','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,1,9.00,'DISPONIVEL',1,'2026-11-27 16:07:09'),
(22,'RES 6DFE5D50E6D8','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,0,7.00,'INDISPONIVEL',1,'2026-11-27 16:07:09'),
(23,'FILME 491230C0828C','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,2,1,12.50,'DISPONIVEL',1,'2026-11-27 16:08:21'),
(24,'DEV 491230C0828C','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,1,9.00,'DISPONIVEL',1,'2026-11-27 16:08:21'),
(25,'RES 491230C0828C','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,0,7.00,'INDISPONIVEL',1,'2026-11-27 16:08:22'),
(26,'FILME 944514984224','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,2,1,12.50,'DISPONIVEL',1,'2026-11-27 16:25:28'),
(27,'DEV 944514984224','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,1,9.00,'DISPONIVEL',1,'2026-11-27 16:25:29'),
(28,'RES 944514984224','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,0,7.00,'INDISPONIVEL',1,'2026-11-27 16:25:29'),
(29,'FILME B7CC88D92184','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,2,1,12.50,'DISPONIVEL',1,'2026-11-27 16:26:29'),
(30,'DEV B7CC88D92184','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,1,9.00,'DISPONIVEL',1,'2026-11-27 16:26:29'),
(31,'RES B7CC88D92184','Filme de teste',NULL,NULL,'Diretor Teste','Elenco Teste',2024,100,'L','Portugues',NULL,'Distribuidora Teste',NULL,1,0,7.00,'INDISPONIVEL',1,'2026-11-27 16:26:29');
/*!40000 ALTER TABLE `filmes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `generos`
--

DROP TABLE IF EXISTS `generos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `generos` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nome` varchar(100) NOT NULL,
  `descricao` text DEFAULT NULL,
  `ativo` tinyint(1) NOT NULL DEFAULT 1,
  `criado_em` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `nome` (`nome`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `generos`
--

LOCK TABLES `generos` WRITE;
/*!40000 ALTER TABLE `generos` DISABLE KEYS */;
INSERT INTO `generos` VALUES
(1,'G091ED5D9BE0F','Gênero do teste',1,'2026-11-27 14:38:26'),
(2,'G3FCDA2C2685B','Gênero do teste',1,'2026-11-27 14:39:18'),
(3,'G41EF4A69DA29','Gênero do teste',1,'2026-11-27 14:39:52'),
(4,'G6D52A5A9A85A','Gênero do teste',1,'2026-11-27 15:18:21'),
(5,'GEC359F24BBFC','Gênero do teste',1,'2026-11-27 15:31:28'),
(6,'G272E36740CEF','Gênero do teste',1,'2026-11-27 15:45:54'),
(7,'GFE54136994F7','Gênero do teste',1,'2026-11-27 16:04:08'),
(8,'G6DFE5D50E6D8','Gênero do teste',1,'2026-11-27 16:07:08'),
(9,'G491230C0828C','Gênero do teste',1,'2026-11-27 16:08:21'),
(10,'G944514984224','Gênero do teste',1,'2026-11-27 16:25:28'),
(11,'GB7CC88D92184','Gênero do teste',1,'2026-11-27 16:26:29');
/*!40000 ALTER TABLE `generos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `historico_licencas`
--

DROP TABLE IF EXISTS `historico_licencas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `historico_licencas` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `licenca_id` int(11) NOT NULL,
  `acao` varchar(60) NOT NULL,
  `dias_adicionais` int(11) NOT NULL DEFAULT 0,
  `validade_anterior` date DEFAULT NULL,
  `validade_nova` date DEFAULT NULL,
  `usuario_id` int(11) DEFAULT NULL,
  `data_acao` datetime NOT NULL DEFAULT current_timestamp(),
  `observacoes` text DEFAULT NULL,
  `hash_anterior` varchar(128) DEFAULT NULL,
  `hash_novo` varchar(128) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_hist_usuario` (`usuario_id`),
  KEY `idx_hist_lic_data` (`licenca_id`,`data_acao`),
  CONSTRAINT `fk_hist_lic` FOREIGN KEY (`licenca_id`) REFERENCES `licencas` (`id`),
  CONSTRAINT `fk_hist_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `historico_licencas`
--

LOCK TABLES `historico_licencas` WRITE;
/*!40000 ALTER TABLE `historico_licencas` DISABLE KEYS */;
INSERT INTO `historico_licencas` VALUES
(1,1,'ATIVACAO',2,NULL,'2026-11-29',1,'2026-11-27 14:38:29','Ativação automática','bWyP5QKF0GuyfszFg5SvzRtFnfFDQKYMIyEgPrYJ320=','wpSfYCk+V3WFY9/4V1ZChDXnYZ66ahebvW0A5LrYBBQ='),
(2,1,'ATIVACAO',2,NULL,'2026-11-29',1,'2026-11-27 14:39:21','Ativação automática','bWyP5QKF0GuyfszFg5SvzRtFnfFDQKYMIyEgPrYJ320=','lXsVYSHOIofDlNuwM1or7ifriucVN78p5NGrzkMPQBI='),
(3,1,'RENOVACAO',3,'2026-11-29','2026-12-02',1,'2026-11-27 14:39:21','Renovação automática','lXsVYSHOIofDlNuwM1or7ifriucVN78p5NGrzkMPQBI=','8akIrP68Qovu3+xbQa+nInK/ST0YYU2WjKl8EKse3Js='),
(4,1,'ATIVACAO',2,NULL,'2026-11-29',1,'2026-11-27 14:39:55','Ativação automática','bWyP5QKF0GuyfszFg5SvzRtFnfFDQKYMIyEgPrYJ320=','m5a8Fs3jLD+JT4fxV5NQjE0ssqkQYILEUHyLVaYZPes='),
(5,1,'RENOVACAO',3,'2026-11-29','2026-12-02',1,'2026-11-27 14:39:55','Renovação automática','m5a8Fs3jLD+JT4fxV5NQjE0ssqkQYILEUHyLVaYZPes=','4dlMQyQYBrsdpzgMdygUFsgm5Lgpf8qKfBiDld0V6GA='),
(6,1,'ALTERACAO_ADMIN',0,NULL,NULL,1,'2026-11-27 15:06:20',NULL,'bWyP5QKF0GuyfszFg5SvzRtFnfFDQKYMIyEgPrYJ320=','TR70ZfAA861pP4WEH1gUwJ/8VVDcW6QCdQqwFi7E8rA='),
(7,1,'ATIVACAO',30,NULL,'2026-12-27',1,'2026-11-27 15:08:30',NULL,'TR70ZfAA861pP4WEH1gUwJ/8VVDcW6QCdQqwFi7E8rA=','9WyYrrOQX5tFXOJrVmMiN62QsVJN951zOjN/BN4bWnA='),
(8,1,'ATIVACAO',2,'2026-12-27','2026-11-29',1,'2026-11-27 15:18:24','Ativação automática','9WyYrrOQX5tFXOJrVmMiN62QsVJN951zOjN/BN4bWnA=','/+IOtC1ITWLhz186uOwrYQ8m23+bc3hivfGc31MgjeI='),
(9,1,'RENOVACAO',3,'2026-11-29','2026-12-02',1,'2026-11-27 15:18:24','Renovação automática','/+IOtC1ITWLhz186uOwrYQ8m23+bc3hivfGc31MgjeI=','hcpFl5NJId5+eQePKT49lar4uPgsISJ/5Y+/dZNzEDE='),
(10,1,'ATIVACAO',2,'2026-12-27','2026-11-29',1,'2026-11-27 15:31:32','Ativação automática','9WyYrrOQX5tFXOJrVmMiN62QsVJN951zOjN/BN4bWnA=','m9uKpqeXnVkiWkIG9ZI7/ePNxtV17gvEgwrgNNzu21I='),
(11,1,'RENOVACAO',3,'2026-11-29','2026-12-02',1,'2026-11-27 15:31:32','Renovação automática','m9uKpqeXnVkiWkIG9ZI7/ePNxtV17gvEgwrgNNzu21I=','qFI/OQH/X6XaASKnR52OzXxc7Je+uAdNUVZruEydP4s='),
(12,1,'ATIVACAO',2,'2026-12-27','2026-11-29',1,'2026-11-27 15:46:00','Ativação automática','9WyYrrOQX5tFXOJrVmMiN62QsVJN951zOjN/BN4bWnA=','xQEowvPE8Pnirzc5+iIObA1Afx40vv/PhqQ//1Xt8po='),
(13,1,'RENOVACAO',3,'2026-11-29','2026-12-02',1,'2026-11-27 15:46:01','Renovação automática','xQEowvPE8Pnirzc5+iIObA1Afx40vv/PhqQ//1Xt8po=','HdtP4BFkBVf8uCGFOx8ODBzItMdu7+fRkmqmvlSjWPM='),
(14,1,'ATIVACAO',1,'2026-12-27','2026-11-28',1,'2026-11-27 15:51:36',NULL,'9WyYrrOQX5tFXOJrVmMiN62QsVJN951zOjN/BN4bWnA=','XU1jTvSRQD/7zypG+vJ/NQOHgg657DLZvcRhQsIcTcc='),
(15,1,'RENOVACAO',1,'2026-11-28','2026-11-29',1,'2026-11-27 15:51:49',NULL,'XU1jTvSRQD/7zypG+vJ/NQOHgg657DLZvcRhQsIcTcc=','6g+63tef9WA6KnlLPbCrJBakE0xLdKhI/tUAjAp4AJc='),
(16,1,'ATIVACAO',1,'2026-11-29','2026-11-28',1,'2026-11-27 15:51:57',NULL,'6g+63tef9WA6KnlLPbCrJBakE0xLdKhI/tUAjAp4AJc=','dhv/A9FHWKbnThyX/w/VxEe8Gwr1aEB6lmt+SqWfmIE='),
(17,1,'ATIVACAO',2,'2026-11-28','2026-11-29',1,'2026-11-27 16:04:12','Ativação automática','dhv/A9FHWKbnThyX/w/VxEe8Gwr1aEB6lmt+SqWfmIE=','Ar7wYWLW9CYrrxP9Fw/GqhU0SBP6Cs2dZNgzdfpbDcs='),
(18,1,'RENOVACAO',3,'2026-11-29','2026-12-02',1,'2026-11-27 16:04:12','Renovação automática','Ar7wYWLW9CYrrxP9Fw/GqhU0SBP6Cs2dZNgzdfpbDcs=','RQOy4FFOSCr+8ndMPYJcyW9rwsvWZLbOufUgjpAGUzo='),
(19,1,'ATIVACAO',2,'2026-11-28','2026-11-29',1,'2026-11-27 16:07:13','Ativação automática','dhv/A9FHWKbnThyX/w/VxEe8Gwr1aEB6lmt+SqWfmIE=','qfyXrEOFS57ZjIQ5yyQrUQD7MYqHt5/gAijOWvGew4I='),
(20,1,'RENOVACAO',3,'2026-11-29','2026-12-02',1,'2026-11-27 16:07:13','Renovação automática','qfyXrEOFS57ZjIQ5yyQrUQD7MYqHt5/gAijOWvGew4I=','xa5wsX1bEJ+36eM0kJrWSxDfKT5laf0jHQh6Jyw1yn8='),
(21,1,'ATIVACAO',2,'2026-11-28','2026-11-29',1,'2026-11-27 16:08:26','Ativação automática','dhv/A9FHWKbnThyX/w/VxEe8Gwr1aEB6lmt+SqWfmIE=','ac3XrCk8K04z5Wafu986OW1nVPKgsC0wce5punDnoFE='),
(22,1,'RENOVACAO',3,'2026-11-29','2026-12-02',1,'2026-11-27 16:08:26','Renovação automática','ac3XrCk8K04z5Wafu986OW1nVPKgsC0wce5punDnoFE=','OLuZ3F67YSbxoaG4gbQZkHKEgWK3PfgHMdZ75xD87NM='),
(23,1,'ATIVACAO',2,'2026-11-28','2026-11-29',1,'2026-11-27 16:25:33','Ativação automática','dhv/A9FHWKbnThyX/w/VxEe8Gwr1aEB6lmt+SqWfmIE=','2PCwCTxEmjCNl5G/kyD6CkS1EXABsCsulwtiX6Xx7JM='),
(24,1,'RENOVACAO',3,'2026-11-29','2026-12-02',1,'2026-11-27 16:25:33','Renovação automática','2PCwCTxEmjCNl5G/kyD6CkS1EXABsCsulwtiX6Xx7JM=','IlQnjTi216X5SdNUOPr3oh3CDRPGs5zMUFR8JpcH5z4=');
/*!40000 ALTER TABLE `historico_licencas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `itens_locacao`
--

DROP TABLE IF EXISTS `itens_locacao`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `itens_locacao` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `locacao_id` int(11) NOT NULL,
  `exemplar_id` int(11) NOT NULL,
  `filme_id` int(11) NOT NULL,
  `valor_unitario` decimal(10,2) NOT NULL DEFAULT 0.00,
  `data_devolucao` datetime DEFAULT NULL,
  `status` enum('LOCADO','DEVOLVIDO') NOT NULL DEFAULT 'LOCADO',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_item_exemplar` (`locacao_id`,`exemplar_id`),
  KEY `fk_item_exemplar` (`exemplar_id`),
  KEY `idx_item_filme` (`filme_id`),
  CONSTRAINT `fk_item_exemplar` FOREIGN KEY (`exemplar_id`) REFERENCES `exemplares` (`id`),
  CONSTRAINT `fk_item_filme` FOREIGN KEY (`filme_id`) REFERENCES `filmes` (`id`),
  CONSTRAINT `fk_item_loc` FOREIGN KEY (`locacao_id`) REFERENCES `locacoes` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `itens_locacao`
--

LOCK TABLES `itens_locacao` WRITE;
/*!40000 ALTER TABLE `itens_locacao` DISABLE KEYS */;
INSERT INTO `itens_locacao` VALUES
(1,1,4,2,12.50,NULL,'LOCADO'),
(2,2,7,3,9.00,'2026-11-27 14:39:19','DEVOLVIDO'),
(3,3,10,5,12.50,NULL,'LOCADO'),
(4,4,12,6,9.00,'2026-11-27 14:39:53','DEVOLVIDO'),
(5,5,13,7,7.00,NULL,'LOCADO'),
(6,6,14,8,12.50,NULL,'LOCADO'),
(7,7,17,9,9.00,'2026-11-27 15:18:22','DEVOLVIDO'),
(8,8,18,10,7.00,NULL,'LOCADO'),
(9,9,20,11,12.50,NULL,'LOCADO'),
(10,10,22,12,9.00,'2026-11-27 15:31:29','DEVOLVIDO'),
(11,11,23,13,7.00,NULL,'LOCADO'),
(12,12,24,14,12.50,NULL,'LOCADO'),
(13,13,27,15,9.00,'2026-11-27 15:45:55','DEVOLVIDO'),
(14,14,28,16,7.00,NULL,'LOCADO'),
(15,15,29,17,12.50,NULL,'LOCADO'),
(16,16,32,18,9.00,'2026-11-27 16:04:08','DEVOLVIDO'),
(17,17,33,19,7.00,NULL,'LOCADO'),
(18,18,35,20,12.50,NULL,'LOCADO'),
(19,19,37,21,9.00,'2026-11-27 16:07:09','DEVOLVIDO'),
(20,20,38,22,7.00,NULL,'LOCADO'),
(21,21,39,23,12.50,NULL,'LOCADO'),
(22,22,42,24,9.00,'2026-11-27 16:08:22','DEVOLVIDO'),
(23,23,43,25,7.00,NULL,'LOCADO'),
(24,24,44,26,12.50,NULL,'LOCADO'),
(25,25,47,27,9.00,'2026-11-27 16:25:29','DEVOLVIDO'),
(26,26,48,28,7.00,NULL,'LOCADO'),
(27,27,49,29,12.50,NULL,'LOCADO'),
(28,28,52,30,9.00,'2026-11-27 16:26:29','DEVOLVIDO'),
(29,29,53,31,7.00,NULL,'LOCADO');
/*!40000 ALTER TABLE `itens_locacao` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `licencas`
--

DROP TABLE IF EXISTS `licencas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `licencas` (
  `id` int(11) NOT NULL,
  `proprietario` varchar(180) DEFAULT NULL,
  `empresa` varchar(180) DEFAULT NULL,
  `codigo_licenca` varchar(80) NOT NULL,
  `data_ativacao` datetime DEFAULT NULL,
  `data_vencimento` date DEFAULT NULL,
  `dias_contratados` int(11) NOT NULL DEFAULT 0,
  `status` enum('INATIVA','ATIVA','VENCIDA','SUSPENSA') NOT NULL DEFAULT 'INATIVA',
  `observacoes` text DEFAULT NULL,
  `hash_integridade` varchar(128) DEFAULT NULL,
  `atualizado_em` datetime NOT NULL DEFAULT current_timestamp(),
  `atualizado_por` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_lic_usuario` (`atualizado_por`),
  CONSTRAINT `fk_lic_usuario` FOREIGN KEY (`atualizado_por`) REFERENCES `usuarios` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `licencas`
--

LOCK TABLES `licencas` WRITE;
/*!40000 ALTER TABLE `licencas` DISABLE KEYS */;
INSERT INTO `licencas` VALUES
(1,'EVANEI WILLIAM NASCIMENTO DE FREITAS','WDINFORMATICA','SNOOP-V9Q5-HKTY-HL22','2026-11-27 15:51:57','2026-11-28',1,'ATIVA',NULL,'dhv/A9FHWKbnThyX/w/VxEe8Gwr1aEB6lmt+SqWfmIE=','2026-11-27 15:51:57',1);
/*!40000 ALTER TABLE `licencas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `locacoes`
--

DROP TABLE IF EXISTS `locacoes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `locacoes` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `cliente_id` int(11) NOT NULL,
  `usuario_id` int(11) NOT NULL,
  `data_locacao` datetime NOT NULL DEFAULT current_timestamp(),
  `data_devolucao_prevista` date NOT NULL,
  `data_devolucao_real` datetime DEFAULT NULL,
  `valor_total` decimal(10,2) NOT NULL DEFAULT 0.00,
  `desconto` decimal(10,2) NOT NULL DEFAULT 0.00,
  `valor_pago` decimal(10,2) NOT NULL DEFAULT 0.00,
  `status` enum('ABERTA','DEVOLVIDA','ATRASADA','CANCELADA') NOT NULL DEFAULT 'ABERTA',
  `observacoes` text DEFAULT NULL,
  `comprovante` varchar(60) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_loc_usuario` (`usuario_id`),
  KEY `idx_loc_cliente` (`cliente_id`),
  KEY `idx_loc_status` (`status`),
  KEY `idx_loc_prevista` (`data_devolucao_prevista`),
  CONSTRAINT `fk_loc_cliente` FOREIGN KEY (`cliente_id`) REFERENCES `clientes` (`id`),
  CONSTRAINT `fk_loc_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `locacoes`
--

LOCK TABLES `locacoes` WRITE;
/*!40000 ALTER TABLE `locacoes` DISABLE KEYS */;
INSERT INTO `locacoes` VALUES
(1,1,1,'2026-11-27 14:39:18','2026-11-29',NULL,10.00,2.50,10.00,'ABERTA','Teste de locação','LOC-1795801158950-HXFK'),
(2,2,1,'2026-11-27 14:39:19','2026-11-24','2026-11-27 14:39:19',9.00,0.00,0.00,'DEVOLVIDA','Teste de devolução','LOC-1795801159104-VZZZ'),
(3,4,1,'2026-11-27 14:39:52','2026-11-29',NULL,10.00,2.50,10.00,'ABERTA','Teste de locação','LOC-1795801192759-W7A7'),
(4,5,1,'2026-11-27 14:39:52','2026-11-24','2026-11-27 14:39:53',9.00,0.00,0.00,'DEVOLVIDA','Teste de devolução','LOC-1795801192939-XS63'),
(5,6,1,'2026-11-27 14:39:53','2026-11-29',NULL,7.00,0.00,0.00,'ABERTA','Retirada da reserva #1','LOC-1795801193229-4YTV'),
(6,7,1,'2026-11-27 15:18:21','2026-11-29',NULL,10.00,2.50,10.00,'ABERTA','Teste de locação','LOC-1795803501773-86LK'),
(7,8,1,'2026-11-27 15:18:21','2026-11-24','2026-11-27 15:18:22',9.00,0.00,0.00,'DEVOLVIDA','Teste de devolução','LOC-1795803501971-UEX4'),
(8,9,1,'2026-11-27 15:18:22','2026-11-29',NULL,7.00,0.00,0.00,'ABERTA','Retirada da reserva #2','LOC-1795803502258-CGLQ'),
(9,10,1,'2026-11-27 15:31:29','2026-11-29',NULL,10.00,2.50,10.00,'ABERTA','Teste de locação','LOC-1795804289069-42NK'),
(10,11,1,'2026-11-27 15:31:29','2026-11-24','2026-11-27 15:31:29',9.00,0.00,0.00,'DEVOLVIDA','Teste de devolução','LOC-1795804289254-8WNH'),
(11,12,1,'2026-11-27 15:31:29','2026-11-29',NULL,7.00,0.00,0.00,'ABERTA','Retirada da reserva #3','LOC-1795804289528-KQBQ'),
(12,13,1,'2026-11-27 15:45:55','2026-11-29',NULL,10.00,2.50,10.00,'ABERTA','Teste de locação','LOC-1795805155177-985C'),
(13,14,1,'2026-11-27 15:45:55','2026-11-24','2026-11-27 15:45:55',9.00,0.00,0.00,'DEVOLVIDA','Teste de devolução','LOC-1795805155375-EK5Q'),
(14,15,1,'2026-11-27 15:45:55','2026-11-29',NULL,7.00,0.00,0.00,'ABERTA','Retirada da reserva #4','LOC-1795805155704-KRRE'),
(15,16,1,'2026-11-27 16:04:08','2026-11-29',NULL,10.00,2.50,10.00,'ABERTA','Teste de locação','LOC-1795806248470-G77N'),
(16,17,1,'2026-11-27 16:04:08','2026-11-24','2026-11-27 16:04:08',9.00,0.00,0.00,'DEVOLVIDA','Teste de devolução','LOC-1795806248625-JSGH'),
(17,18,1,'2026-11-27 16:04:08','2026-11-29',NULL,7.00,0.00,0.00,'ABERTA','Retirada da reserva #5','LOC-1795806248919-DHX4'),
(18,19,1,'2026-11-27 16:07:09','2026-11-29',NULL,10.00,2.50,10.00,'ABERTA','Teste de locação','LOC-1795806429003-HSFB'),
(19,20,1,'2026-11-27 16:07:09','2026-11-24','2026-11-27 16:07:09',9.00,0.00,0.00,'DEVOLVIDA','Teste de devolução','LOC-1795806429179-L6EQ'),
(20,21,1,'2026-11-27 16:07:09','2026-11-29',NULL,7.00,0.00,0.00,'ABERTA','Retirada da reserva #6','LOC-1795806429542-XK3U'),
(21,22,1,'2026-11-27 16:08:21','2026-11-29',NULL,10.00,2.50,10.00,'ABERTA','Teste de locação','LOC-1795806501728-A5CS'),
(22,23,1,'2026-11-27 16:08:21','2026-11-24','2026-11-27 16:08:22',9.00,0.00,0.00,'DEVOLVIDA','Teste de devolução','LOC-1795806501961-NJ7Y'),
(23,24,1,'2026-11-27 16:08:22','2026-11-29',NULL,7.00,0.00,0.00,'ABERTA','Retirada da reserva #7','LOC-1795806502227-FE6N'),
(24,25,1,'2026-11-27 16:25:29','2026-11-29',NULL,10.00,2.50,10.00,'ABERTA','Teste de locação','LOC-1795807529101-JS24'),
(25,26,1,'2026-11-27 16:25:29','2026-11-24','2026-11-27 16:25:29',9.00,0.00,0.00,'DEVOLVIDA','Teste de devolução','LOC-1795807529274-RT6D'),
(26,27,1,'2026-11-27 16:25:29','2026-11-29',NULL,7.00,0.00,0.00,'ABERTA','Retirada da reserva #8','LOC-1795807529542-Q6HN'),
(27,28,1,'2026-11-27 16:26:29','2026-11-29',NULL,10.00,2.50,10.00,'ABERTA','Teste de locação','LOC-1795807589620-GHZ6'),
(28,29,1,'2026-11-27 16:26:29','2026-11-24','2026-11-27 16:26:29',9.00,0.00,0.00,'DEVOLVIDA','Teste de devolução','LOC-1795807589798-J94A'),
(29,30,1,'2026-11-27 16:26:30','2026-11-29',NULL,7.00,0.00,0.00,'ABERTA','Retirada da reserva #9','LOC-1795807590100-QL7C');
/*!40000 ALTER TABLE `locacoes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `logs_sistema`
--

DROP TABLE IF EXISTS `logs_sistema`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `logs_sistema` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `usuario_id` int(11) DEFAULT NULL,
  `acao` varchar(120) NOT NULL,
  `modulo` varchar(60) NOT NULL,
  `detalhes` text DEFAULT NULL,
  `ip` varchar(45) DEFAULT NULL,
  `nivel` enum('INFO','AVISO','ERRO','SEGURANCA') NOT NULL DEFAULT 'INFO',
  `data_acao` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_log_data` (`data_acao`),
  KEY `idx_log_nivel` (`nivel`)
) ENGINE=InnoDB AUTO_INCREMENT=509 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `logs_sistema`
--

LOCK TABLES `logs_sistema` WRITE;
/*!40000 ALTER TABLE `logs_sistema` DISABLE KEYS */;
INSERT INTO `logs_sistema` VALUES
(1,NULL,'INTEGRIDADE_INICIADA','LICENCIAMENTO','Hash inicial da licença registrado.',NULL,'SEGURANCA','2026-11-27 14:38:26'),
(2,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 14:38:26'),
(3,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 14:38:26'),
(4,1,'LOGIN_FALHA','SEGURANCA','Tentativa de login com senha inválida: admin',NULL,'SEGURANCA','2026-11-27 14:38:26'),
(5,1,'GENERO_CADASTRO','FILMES','Gênero G091ED5D9BE0F cadastrado.',NULL,'INFO','2026-11-27 14:38:26'),
(6,1,'CATEGORIA_CADASTRO','FILMES','Categoria C091ED5D9BE0F cadastrada.',NULL,'INFO','2026-11-27 14:38:26'),
(7,1,'CADASTRO','FILMES','Filme FILME 091ED5D9BE0F cadastrado com 2 exemplar(es).',NULL,'INFO','2026-11-27 14:38:26'),
(8,1,'EXEMPLAR_ADICIONADO','FILMES','Exemplar adicionado ao filme #1.',NULL,'INFO','2026-11-27 14:38:27'),
(9,1,'EXEMPLAR_REMOVIDO','FILMES','Exemplar EX-1-3EBD0743 removido.',NULL,'AVISO','2026-11-27 14:38:27'),
(10,1,'DESPESA','FINANCEIRO','Despesa R$ 15,75 registrada.',NULL,'INFO','2026-11-27 14:38:27'),
(11,1,'CAIXA_ABERTURA','FINANCEIRO','Caixa #1 aberto.',NULL,'INFO','2026-11-27 14:38:27'),
(12,1,'CAIXA_FECHAMENTO','FINANCEIRO','Caixa #1 fechado. Saldo R$ 50,00',NULL,'INFO','2026-11-27 14:38:27'),
(13,1,'DESPESA_EXCLUSAO','FINANCEIRO','Despesa #1 excluída.',NULL,'AVISO','2026-11-27 14:38:27'),
(14,1,'BACKUP_CRIADO','BACKUP','Backup: C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_143827.sql',NULL,'INFO','2026-11-27 14:38:27'),
(15,1,'CRIACAO','USUARIOS','Usuário usr_091ed5d9be0f criado com perfil ATENDENTE.',NULL,'SEGURANCA','2026-11-27 14:38:28'),
(16,1,'LOGOUT','SEGURANCA','Usuário admin saiu do sistema.',NULL,'INFO','2026-11-27 14:38:28'),
(17,2,'LOGIN','SEGURANCA','Usuário usr_091ed5d9be0f entrou no sistema.',NULL,'INFO','2026-11-27 14:38:28'),
(18,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 14:38:28'),
(19,1,'BLOQUEIO','USUARIOS','Usuário usr_091ed5d9be0f.',NULL,'SEGURANCA','2026-11-27 14:38:28'),
(20,1,'LOGOUT','SEGURANCA','Usuário admin saiu do sistema.',NULL,'INFO','2026-11-27 14:38:28'),
(21,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 14:38:28'),
(22,1,'ALTERACAO','CONFIGURACOES','teste_091ed5d9be0f = 1',NULL,'INFO','2026-11-27 14:38:29'),
(23,1,'ATIVACAO','LICENCIAMENTO','Licença ativada até 2026-11-29.',NULL,'SEGURANCA','2026-11-27 14:38:29'),
(24,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 14:38:29'),
(25,NULL,'INTEGRIDADE_INICIADA','LICENCIAMENTO','Hash inicial da licença registrado.',NULL,'SEGURANCA','2026-11-27 14:39:17'),
(26,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 14:39:17'),
(27,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 14:39:18'),
(28,1,'LOGIN_FALHA','SEGURANCA','Tentativa de login com senha inválida: admin',NULL,'SEGURANCA','2026-11-27 14:39:18'),
(29,1,'CADASTRO','CLIENTES','Cliente Cliente CLI-3FCDA2C2685B cadastrado.',NULL,'INFO','2026-11-27 14:39:18'),
(30,1,'GENERO_CADASTRO','FILMES','Gênero G3FCDA2C2685B cadastrado.',NULL,'INFO','2026-11-27 14:39:18'),
(31,1,'CATEGORIA_CADASTRO','FILMES','Categoria C3FCDA2C2685B cadastrada.',NULL,'INFO','2026-11-27 14:39:18'),
(32,1,'CADASTRO','FILMES','Filme FILME 3FCDA2C2685B cadastrado com 2 exemplar(es).',NULL,'INFO','2026-11-27 14:39:18'),
(33,1,'EXEMPLAR_ADICIONADO','FILMES','Exemplar adicionado ao filme #2.',NULL,'INFO','2026-11-27 14:39:18'),
(34,1,'EXEMPLAR_REMOVIDO','FILMES','Exemplar EX-2-3E0EF46D removido.',NULL,'AVISO','2026-11-27 14:39:18'),
(35,1,'LOCACAO','LOCACOES','Locação #1 para Cliente CLI-3FCDA2C2685B - R$ 10,00',NULL,'INFO','2026-11-27 14:39:18'),
(36,1,'CADASTRO','CLIENTES','Cliente Cliente DEV-3FCDA2C2685B cadastrado.',NULL,'INFO','2026-11-27 14:39:19'),
(37,1,'CADASTRO','FILMES','Filme DEV 3FCDA2C2685B cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 14:39:19'),
(38,1,'LOCACAO','LOCACOES','Locação #2 para Cliente DEV-3FCDA2C2685B - R$ 9,00',NULL,'INFO','2026-11-27 14:39:19'),
(39,1,'DEVOLUCAO','DEVOLUCOES','Devolução #1 da locação #2 (Cliente DEV-3FCDA2C2685B). Multa R$ 6,00',NULL,'INFO','2026-11-27 14:39:19'),
(40,1,'CADASTRO','CLIENTES','Cliente Cliente RES-3FCDA2C2685B cadastrado.',NULL,'INFO','2026-11-27 14:39:19'),
(41,1,'CADASTRO','FILMES','Filme RES 3FCDA2C2685B cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 14:39:19'),
(42,1,'DESPESA','FINANCEIRO','Despesa R$ 15,75 registrada.',NULL,'INFO','2026-11-27 14:39:19'),
(43,1,'CAIXA_ABERTURA','FINANCEIRO','Caixa #2 aberto.',NULL,'INFO','2026-11-27 14:39:19'),
(44,1,'CAIXA_FECHAMENTO','FINANCEIRO','Caixa #2 fechado. Saldo R$ 56,00',NULL,'INFO','2026-11-27 14:39:19'),
(45,1,'DESPESA_EXCLUSAO','FINANCEIRO','Despesa #2 excluída.',NULL,'AVISO','2026-11-27 14:39:19'),
(46,1,'BACKUP_CRIADO','BACKUP','Backup: C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_143919.sql',NULL,'INFO','2026-11-27 14:39:19'),
(47,1,'CRIACAO','USUARIOS','Usuário usr_3fcda2c2685b criado com perfil ATENDENTE.',NULL,'SEGURANCA','2026-11-27 14:39:20'),
(48,1,'LOGOUT','SEGURANCA','Usuário admin saiu do sistema.',NULL,'INFO','2026-11-27 14:39:20'),
(49,3,'LOGIN','SEGURANCA','Usuário usr_3fcda2c2685b entrou no sistema.',NULL,'INFO','2026-11-27 14:39:20'),
(50,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 14:39:20'),
(51,1,'BLOQUEIO','USUARIOS','Usuário usr_3fcda2c2685b.',NULL,'SEGURANCA','2026-11-27 14:39:20'),
(52,1,'LOGOUT','SEGURANCA','Usuário admin saiu do sistema.',NULL,'INFO','2026-11-27 14:39:20'),
(53,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 14:39:21'),
(54,1,'ALTERACAO','CONFIGURACOES','teste_3fcda2c2685b = 1',NULL,'INFO','2026-11-27 14:39:21'),
(55,1,'ATIVACAO','LICENCIAMENTO','Licença ativada até 2026-11-29.',NULL,'SEGURANCA','2026-11-27 14:39:21'),
(56,1,'RENOVACAO','LICENCIAMENTO','Validade anterior=2026-11-29, nova=2026-12-02, dias=3',NULL,'SEGURANCA','2026-11-27 14:39:21'),
(57,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 14:39:21'),
(58,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 14:39:21'),
(59,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 14:39:51'),
(60,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 14:39:52'),
(61,1,'LOGIN_FALHA','SEGURANCA','Tentativa de login com senha inválida: admin',NULL,'SEGURANCA','2026-11-27 14:39:52'),
(62,1,'CADASTRO','CLIENTES','Cliente Cliente CLI-41EF4A69DA29 cadastrado.',NULL,'INFO','2026-11-27 14:39:52'),
(63,1,'GENERO_CADASTRO','FILMES','Gênero G41EF4A69DA29 cadastrado.',NULL,'INFO','2026-11-27 14:39:52'),
(64,1,'CATEGORIA_CADASTRO','FILMES','Categoria C41EF4A69DA29 cadastrada.',NULL,'INFO','2026-11-27 14:39:52'),
(65,1,'CADASTRO','FILMES','Filme FILME 41EF4A69DA29 cadastrado com 2 exemplar(es).',NULL,'INFO','2026-11-27 14:39:52'),
(66,1,'EXEMPLAR_ADICIONADO','FILMES','Exemplar adicionado ao filme #5.',NULL,'INFO','2026-11-27 14:39:52'),
(67,1,'EXEMPLAR_REMOVIDO','FILMES','Exemplar EX-5-2ECF1025 removido.',NULL,'AVISO','2026-11-27 14:39:52'),
(68,1,'LOCACAO','LOCACOES','Locação #3 para Cliente CLI-41EF4A69DA29 - R$ 10,00',NULL,'INFO','2026-11-27 14:39:52'),
(69,1,'CADASTRO','CLIENTES','Cliente Cliente DEV-41EF4A69DA29 cadastrado.',NULL,'INFO','2026-11-27 14:39:52'),
(70,1,'CADASTRO','FILMES','Filme DEV 41EF4A69DA29 cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 14:39:52'),
(71,1,'LOCACAO','LOCACOES','Locação #4 para Cliente DEV-41EF4A69DA29 - R$ 9,00',NULL,'INFO','2026-11-27 14:39:52'),
(72,1,'DEVOLUCAO','DEVOLUCOES','Devolução #2 da locação #4 (Cliente DEV-41EF4A69DA29). Multa R$ 6,00',NULL,'INFO','2026-11-27 14:39:53'),
(73,1,'CADASTRO','CLIENTES','Cliente Cliente RES-41EF4A69DA29 cadastrado.',NULL,'INFO','2026-11-27 14:39:53'),
(74,1,'CADASTRO','FILMES','Filme RES 41EF4A69DA29 cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 14:39:53'),
(75,1,'RESERVA','RESERVAS','Reserva #1 criada para Cliente RES-41EF4A69DA29.',NULL,'INFO','2026-11-27 14:39:53'),
(76,1,'CONFIRMACAO','RESERVAS','Reserva #1 confirmada.',NULL,'INFO','2026-11-27 14:39:53'),
(77,1,'LOCACAO','LOCACOES','Locação #5 para Cliente RES-41EF4A69DA29 - R$ 7,00',NULL,'INFO','2026-11-27 14:39:53'),
(78,1,'RETIRADA','RESERVAS','Reserva #1 convertida na locação #5.',NULL,'INFO','2026-11-27 14:39:53'),
(79,1,'DESPESA','FINANCEIRO','Despesa R$ 15,75 registrada.',NULL,'INFO','2026-11-27 14:39:53'),
(80,1,'CAIXA_ABERTURA','FINANCEIRO','Caixa #3 aberto.',NULL,'INFO','2026-11-27 14:39:53'),
(81,1,'CAIXA_FECHAMENTO','FINANCEIRO','Caixa #3 fechado. Saldo R$ 56,00',NULL,'INFO','2026-11-27 14:39:53'),
(82,1,'DESPESA_EXCLUSAO','FINANCEIRO','Despesa #3 excluída.',NULL,'AVISO','2026-11-27 14:39:53'),
(83,1,'BACKUP_CRIADO','BACKUP','Backup: C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_143953.sql',NULL,'INFO','2026-11-27 14:39:53'),
(84,1,'CRIACAO','USUARIOS','Usuário usr_41ef4a69da29 criado com perfil ATENDENTE.',NULL,'SEGURANCA','2026-11-27 14:39:54'),
(85,1,'LOGOUT','SEGURANCA','Usuário admin saiu do sistema.',NULL,'INFO','2026-11-27 14:39:54'),
(86,4,'LOGIN','SEGURANCA','Usuário usr_41ef4a69da29 entrou no sistema.',NULL,'INFO','2026-11-27 14:39:54'),
(87,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 14:39:54'),
(88,1,'BLOQUEIO','USUARIOS','Usuário usr_41ef4a69da29.',NULL,'SEGURANCA','2026-11-27 14:39:54'),
(89,1,'LOGOUT','SEGURANCA','Usuário admin saiu do sistema.',NULL,'INFO','2026-11-27 14:39:54'),
(90,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 14:39:55'),
(91,1,'ALTERACAO','CONFIGURACOES','teste_41ef4a69da29 = 1',NULL,'INFO','2026-11-27 14:39:55'),
(92,1,'ATIVACAO','LICENCIAMENTO','Licença ativada até 2026-11-29.',NULL,'SEGURANCA','2026-11-27 14:39:55'),
(93,1,'RENOVACAO','LICENCIAMENTO','Validade anterior=2026-11-29, nova=2026-12-02, dias=3',NULL,'SEGURANCA','2026-11-27 14:39:55'),
(94,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 14:39:55'),
(95,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 14:39:55'),
(96,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 14:40:20'),
(97,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 14:44:10'),
(98,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 14:51:53'),
(99,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 14:52:37'),
(100,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 14:59:38'),
(101,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 15:02:38'),
(102,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 15:03:35'),
(103,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 15:03:46'),
(104,1,'LOGOUT','SEGURANCA','Usuário admin saiu do sistema.',NULL,'INFO','2026-11-27 15:03:46'),
(105,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 15:04:33'),
(106,1,'LOGOUT','SEGURANCA','Usuário admin saiu do sistema.',NULL,'INFO','2026-11-27 15:04:33'),
(107,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 15:05:07'),
(108,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 15:05:25'),
(109,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 15:06:20'),
(110,1,'ALTERACAO_ADMIN','LICENCIAMENTO','Dados cadastrais da licença alterados.',NULL,'SEGURANCA','2026-11-27 15:06:20'),
(111,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 15:06:33'),
(112,1,'LOGOUT','SEGURANCA','Usuário admin saiu do sistema.',NULL,'INFO','2026-11-27 15:06:33'),
(113,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 15:08:13'),
(114,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 15:08:30'),
(115,1,'ATIVACAO','LICENCIAMENTO','Licença ativada até 2026-12-27.',NULL,'SEGURANCA','2026-11-27 15:08:30'),
(116,1,'LOGIN','SEGURANCA','Usuário admin entrou no sistema.',NULL,'INFO','2026-11-27 15:08:42'),
(117,1,'EDICAO','FILMES','Filme Os Trapalhos na ilha do sururu atualizado. Estoque: 1 -> 1',NULL,'INFO','2026-11-27 15:10:28'),
(118,1,'EDICAO','FILMES','Filme OS IMORTAIS atualizado. Estoque: 1 -> 1',NULL,'INFO','2026-11-27 15:10:56'),
(119,1,'EDICAO','USUARIOS','Usuário admin atualizado.',NULL,'SEGURANCA','2026-11-27 15:14:00'),
(120,1,'REDEFINICAO_SENHA','USUARIOS','Senha redefinida para admin.',NULL,'SEGURANCA','2026-11-27 15:14:12'),
(121,1,'LOGOUT','SEGURANCA','Usuário admin saiu do sistema.',NULL,'INFO','2026-11-27 15:14:34'),
(122,NULL,'LOGIN_FALHA','SEGURANCA','Tentativa de login com senha inválida: admin',NULL,'SEGURANCA','2026-11-27 15:15:20'),
(123,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 15:18:20'),
(124,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:18:21'),
(125,1,'LOGIN_FALHA','SEGURANCA','Tentativa de login com senha inválida: Evanei Freitas',NULL,'SEGURANCA','2026-11-27 15:18:21'),
(126,1,'CADASTRO','CLIENTES','Cliente Cliente CLI-6D52A5A9A85A cadastrado.',NULL,'INFO','2026-11-27 15:18:21'),
(127,1,'GENERO_CADASTRO','FILMES','Gênero G6D52A5A9A85A cadastrado.',NULL,'INFO','2026-11-27 15:18:21'),
(128,1,'CATEGORIA_CADASTRO','FILMES','Categoria C6D52A5A9A85A cadastrada.',NULL,'INFO','2026-11-27 15:18:21'),
(129,1,'CADASTRO','FILMES','Filme FILME 6D52A5A9A85A cadastrado com 2 exemplar(es).',NULL,'INFO','2026-11-27 15:18:21'),
(130,1,'EXEMPLAR_ADICIONADO','FILMES','Exemplar adicionado ao filme #8.',NULL,'INFO','2026-11-27 15:18:21'),
(131,1,'EXEMPLAR_REMOVIDO','FILMES','Exemplar EX-8-3DEF60D4 removido.',NULL,'AVISO','2026-11-27 15:18:21'),
(132,1,'LOCACAO','LOCACOES','Locação #6 para Cliente CLI-6D52A5A9A85A - R$ 10,00',NULL,'INFO','2026-11-27 15:18:21'),
(133,1,'CADASTRO','CLIENTES','Cliente Cliente DEV-6D52A5A9A85A cadastrado.',NULL,'INFO','2026-11-27 15:18:21'),
(134,1,'CADASTRO','FILMES','Filme DEV 6D52A5A9A85A cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 15:18:21'),
(135,1,'LOCACAO','LOCACOES','Locação #7 para Cliente DEV-6D52A5A9A85A - R$ 9,00',NULL,'INFO','2026-11-27 15:18:21'),
(136,1,'DEVOLUCAO','DEVOLUCOES','Devolução #3 da locação #7 (Cliente DEV-6D52A5A9A85A). Multa R$ 6,00',NULL,'INFO','2026-11-27 15:18:22'),
(137,1,'CADASTRO','CLIENTES','Cliente Cliente RES-6D52A5A9A85A cadastrado.',NULL,'INFO','2026-11-27 15:18:22'),
(138,1,'CADASTRO','FILMES','Filme RES 6D52A5A9A85A cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 15:18:22'),
(139,1,'RESERVA','RESERVAS','Reserva #2 criada para Cliente RES-6D52A5A9A85A.',NULL,'INFO','2026-11-27 15:18:22'),
(140,1,'CONFIRMACAO','RESERVAS','Reserva #2 confirmada.',NULL,'INFO','2026-11-27 15:18:22'),
(141,1,'LOCACAO','LOCACOES','Locação #8 para Cliente RES-6D52A5A9A85A - R$ 7,00',NULL,'INFO','2026-11-27 15:18:22'),
(142,1,'RETIRADA','RESERVAS','Reserva #2 convertida na locação #8.',NULL,'INFO','2026-11-27 15:18:22'),
(143,1,'DESPESA','FINANCEIRO','Despesa R$ 15,75 registrada.',NULL,'INFO','2026-11-27 15:18:22'),
(144,1,'CAIXA_ABERTURA','FINANCEIRO','Caixa #4 aberto.',NULL,'INFO','2026-11-27 15:18:22'),
(145,1,'CAIXA_FECHAMENTO','FINANCEIRO','Caixa #4 fechado. Saldo R$ 56,00',NULL,'INFO','2026-11-27 15:18:22'),
(146,1,'DESPESA_EXCLUSAO','FINANCEIRO','Despesa #4 excluída.',NULL,'AVISO','2026-11-27 15:18:22'),
(147,1,'BACKUP_CRIADO','BACKUP','Backup: C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_151822.sql',NULL,'INFO','2026-11-27 15:18:22'),
(148,1,'CRIACAO','USUARIOS','Usuário usr_6d52a5a9a85a criado com perfil ATENDENTE.',NULL,'SEGURANCA','2026-11-27 15:18:23'),
(149,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:18:23'),
(150,5,'LOGIN','SEGURANCA','Usuário usr_6d52a5a9a85a entrou no sistema.',NULL,'INFO','2026-11-27 15:18:23'),
(151,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:18:23'),
(152,1,'BLOQUEIO','USUARIOS','Usuário usr_6d52a5a9a85a.',NULL,'SEGURANCA','2026-11-27 15:18:23'),
(153,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:18:23'),
(154,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:18:24'),
(155,1,'ALTERACAO','CONFIGURACOES','teste_6d52a5a9a85a = 1',NULL,'INFO','2026-11-27 15:18:24'),
(156,1,'ATIVACAO','LICENCIAMENTO','Licença ativada até 2026-11-29.',NULL,'SEGURANCA','2026-11-27 15:18:24'),
(157,1,'RENOVACAO','LICENCIAMENTO','Validade anterior=2026-11-29, nova=2026-12-02, dias=3',NULL,'SEGURANCA','2026-11-27 15:18:24'),
(158,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 15:18:24'),
(159,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 15:18:24'),
(160,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 15:18:42'),
(161,1,'LOGIN','SEGURANCA','Usuário EVANEI FREITAS entrou no sistema.',NULL,'INFO','2026-11-27 15:18:57'),
(162,1,'EDICAO','USUARIOS','Usuário usr_091ed5d9be0f atualizado.',NULL,'SEGURANCA','2026-11-27 15:20:33'),
(163,1,'REDEFINICAO_SENHA','USUARIOS','Senha redefinida para usr_091ed5d9be0f.',NULL,'SEGURANCA','2026-11-27 15:20:54'),
(164,1,'EDICAO','USUARIOS','Usuário usr_091ed5d9be0f atualizado.',NULL,'SEGURANCA','2026-11-27 15:21:06'),
(165,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:21:18'),
(166,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:21:55'),
(167,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:22:46'),
(168,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 15:31:27'),
(169,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:31:28'),
(170,1,'LOGIN_FALHA','SEGURANCA','Tentativa de login com senha inválida: Evanei Freitas',NULL,'SEGURANCA','2026-11-27 15:31:28'),
(171,1,'CADASTRO','CLIENTES','Cliente Cliente CLI-EC359F24BBFC cadastrado.',NULL,'INFO','2026-11-27 15:31:28'),
(172,1,'GENERO_CADASTRO','FILMES','Gênero GEC359F24BBFC cadastrado.',NULL,'INFO','2026-11-27 15:31:28'),
(173,1,'CATEGORIA_CADASTRO','FILMES','Categoria CEC359F24BBFC cadastrada.',NULL,'INFO','2026-11-27 15:31:28'),
(174,1,'CADASTRO','FILMES','Filme FILME EC359F24BBFC cadastrado com 2 exemplar(es).',NULL,'INFO','2026-11-27 15:31:28'),
(175,1,'EXEMPLAR_ADICIONADO','FILMES','Exemplar adicionado ao filme #11.',NULL,'INFO','2026-11-27 15:31:28'),
(176,1,'EXEMPLAR_REMOVIDO','FILMES','Exemplar EX-11-33FBBF31 removido.',NULL,'AVISO','2026-11-27 15:31:29'),
(177,1,'LOCACAO','LOCACOES','Locação #9 para Cliente CLI-EC359F24BBFC - R$ 10,00',NULL,'INFO','2026-11-27 15:31:29'),
(178,1,'CADASTRO','CLIENTES','Cliente Cliente DEV-EC359F24BBFC cadastrado.',NULL,'INFO','2026-11-27 15:31:29'),
(179,1,'CADASTRO','FILMES','Filme DEV EC359F24BBFC cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 15:31:29'),
(180,1,'LOCACAO','LOCACOES','Locação #10 para Cliente DEV-EC359F24BBFC - R$ 9,00',NULL,'INFO','2026-11-27 15:31:29'),
(181,1,'DEVOLUCAO','DEVOLUCOES','Devolução #4 da locação #10 (Cliente DEV-EC359F24BBFC). Multa R$ 6,00',NULL,'INFO','2026-11-27 15:31:29'),
(182,1,'CADASTRO','CLIENTES','Cliente Cliente RES-EC359F24BBFC cadastrado.',NULL,'INFO','2026-11-27 15:31:29'),
(183,1,'CADASTRO','FILMES','Filme RES EC359F24BBFC cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 15:31:29'),
(184,1,'RESERVA','RESERVAS','Reserva #3 criada para Cliente RES-EC359F24BBFC.',NULL,'INFO','2026-11-27 15:31:29'),
(185,1,'CONFIRMACAO','RESERVAS','Reserva #3 confirmada.',NULL,'INFO','2026-11-27 15:31:29'),
(186,1,'LOCACAO','LOCACOES','Locação #11 para Cliente RES-EC359F24BBFC - R$ 7,00',NULL,'INFO','2026-11-27 15:31:29'),
(187,1,'RETIRADA','RESERVAS','Reserva #3 convertida na locação #11.',NULL,'INFO','2026-11-27 15:31:29'),
(188,1,'DESPESA','FINANCEIRO','Despesa R$ 15,75 registrada.',NULL,'INFO','2026-11-27 15:31:29'),
(189,1,'CAIXA_ABERTURA','FINANCEIRO','Caixa #5 aberto.',NULL,'INFO','2026-11-27 15:31:29'),
(190,1,'CAIXA_FECHAMENTO','FINANCEIRO','Caixa #5 fechado. Saldo R$ 66,00',NULL,'INFO','2026-11-27 15:31:29'),
(191,1,'DESPESA_EXCLUSAO','FINANCEIRO','Despesa #5 excluída.',NULL,'AVISO','2026-11-27 15:31:29'),
(192,1,'BACKUP_CRIADO','BACKUP','Backup: C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_153129.sql',NULL,'INFO','2026-11-27 15:31:30'),
(193,1,'CRIACAO','USUARIOS','Usuário usr_ec359f24bbfc criado com perfil ATENDENTE.',NULL,'SEGURANCA','2026-11-27 15:31:30'),
(194,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:31:30'),
(195,6,'LOGIN','SEGURANCA','Usuário usr_ec359f24bbfc entrou no sistema.',NULL,'INFO','2026-11-27 15:31:30'),
(196,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:31:31'),
(197,1,'EDICAO','USUARIOS','Usuário usr_ed_ec359f24bbfc atualizado.',NULL,'SEGURANCA','2026-11-27 15:31:31'),
(198,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:31:31'),
(199,6,'LOGIN','SEGURANCA','Usuário usr_ed_ec359f24bbfc entrou no sistema.',NULL,'INFO','2026-11-27 15:31:31'),
(200,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:31:32'),
(201,1,'BLOQUEIO','USUARIOS','Usuário usr_ed_ec359f24bbfc.',NULL,'SEGURANCA','2026-11-27 15:31:32'),
(202,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:31:32'),
(203,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:31:32'),
(204,1,'ALTERACAO','CONFIGURACOES','teste_ec359f24bbfc = 1',NULL,'INFO','2026-11-27 15:31:32'),
(205,1,'ATIVACAO','LICENCIAMENTO','Licença ativada até 2026-11-29.',NULL,'SEGURANCA','2026-11-27 15:31:32'),
(206,1,'RENOVACAO','LICENCIAMENTO','Validade anterior=2026-11-29, nova=2026-12-02, dias=3',NULL,'SEGURANCA','2026-11-27 15:31:32'),
(207,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 15:31:32'),
(208,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 15:31:32'),
(209,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 15:31:48'),
(210,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:32:27'),
(211,1,'REDEFINICAO_SENHA','USUARIOS','Senha redefinida para usr_091ed5d9be0f.',NULL,'SEGURANCA','2026-11-27 15:32:44'),
(212,1,'EDICAO','USUARIOS','Usuário usr_091ed5d9be0f atualizado.',NULL,'SEGURANCA','2026-11-27 15:32:59'),
(213,1,'EDICAO','USUARIOS','Usuário binha123 atualizado.',NULL,'SEGURANCA','2026-11-27 15:34:02'),
(214,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:34:08'),
(215,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:34:40'),
(216,1,'EDICAO','USUARIOS','Usuário binha123 atualizado.',NULL,'SEGURANCA','2026-11-27 15:35:02'),
(217,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:35:04'),
(218,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 15:45:53'),
(219,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:45:54'),
(220,1,'LOGIN_FALHA','SEGURANCA','Tentativa de login com senha inválida: Evanei Freitas',NULL,'SEGURANCA','2026-11-27 15:45:54'),
(221,1,'CADASTRO','CLIENTES','Cliente Cliente CLI-272E36740CEF cadastrado.',NULL,'INFO','2026-11-27 15:45:54'),
(222,1,'GENERO_CADASTRO','FILMES','Gênero G272E36740CEF cadastrado.',NULL,'INFO','2026-11-27 15:45:54'),
(223,1,'CATEGORIA_CADASTRO','FILMES','Categoria C272E36740CEF cadastrada.',NULL,'INFO','2026-11-27 15:45:54'),
(224,1,'CADASTRO','FILMES','Filme FILME 272E36740CEF cadastrado com 2 exemplar(es).',NULL,'INFO','2026-11-27 15:45:55'),
(225,1,'EXEMPLAR_ADICIONADO','FILMES','Exemplar adicionado ao filme #14.',NULL,'INFO','2026-11-27 15:45:55'),
(226,1,'EXEMPLAR_REMOVIDO','FILMES','Exemplar EX-14-5F9AA290 removido.',NULL,'AVISO','2026-11-27 15:45:55'),
(227,1,'LOCACAO','LOCACOES','Locação #12 para Cliente CLI-272E36740CEF - R$ 10,00',NULL,'INFO','2026-11-27 15:45:55'),
(228,1,'CADASTRO','CLIENTES','Cliente Cliente DEV-272E36740CEF cadastrado.',NULL,'INFO','2026-11-27 15:45:55'),
(229,1,'CADASTRO','FILMES','Filme DEV 272E36740CEF cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 15:45:55'),
(230,1,'LOCACAO','LOCACOES','Locação #13 para Cliente DEV-272E36740CEF - R$ 9,00',NULL,'INFO','2026-11-27 15:45:55'),
(231,1,'DEVOLUCAO','DEVOLUCOES','Devolução #5 da locação #13 (Cliente DEV-272E36740CEF). Multa R$ 6,00',NULL,'INFO','2026-11-27 15:45:55'),
(232,1,'CADASTRO','CLIENTES','Cliente Cliente RES-272E36740CEF cadastrado.',NULL,'INFO','2026-11-27 15:45:55'),
(233,1,'CADASTRO','FILMES','Filme RES 272E36740CEF cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 15:45:55'),
(234,1,'RESERVA','RESERVAS','Reserva #4 criada para Cliente RES-272E36740CEF.',NULL,'INFO','2026-11-27 15:45:55'),
(235,1,'CONFIRMACAO','RESERVAS','Reserva #4 confirmada.',NULL,'INFO','2026-11-27 15:45:55'),
(236,1,'LOCACAO','LOCACOES','Locação #14 para Cliente RES-272E36740CEF - R$ 7,00',NULL,'INFO','2026-11-27 15:45:55'),
(237,1,'RETIRADA','RESERVAS','Reserva #4 convertida na locação #14.',NULL,'INFO','2026-11-27 15:45:55'),
(238,1,'DESPESA','FINANCEIRO','Despesa R$ 15,75 registrada.',NULL,'INFO','2026-11-27 15:45:55'),
(239,1,'CAIXA_ABERTURA','FINANCEIRO','Caixa #6 aberto.',NULL,'INFO','2026-11-27 15:45:55'),
(240,1,'CAIXA_FECHAMENTO','FINANCEIRO','Caixa #6 fechado. Saldo R$ 66,00',NULL,'INFO','2026-11-27 15:45:55'),
(241,1,'DESPESA_EXCLUSAO','FINANCEIRO','Despesa #6 excluída.',NULL,'AVISO','2026-11-27 15:45:55'),
(242,1,'BACKUP_CRIADO','BACKUP','Backup: C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_154556.sql',NULL,'INFO','2026-11-27 15:45:56'),
(243,1,'CRIACAO','USUARIOS','Usuário usr_272e36740cef criado com perfil ATENDENTE.',NULL,'SEGURANCA','2026-11-27 15:45:56'),
(244,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:45:56'),
(245,7,'LOGIN','SEGURANCA','Usuário usr_272e36740cef entrou no sistema.',NULL,'INFO','2026-11-27 15:45:57'),
(246,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:45:57'),
(247,1,'EDICAO','USUARIOS','Usuário usr_ed_272e36740cef atualizado.',NULL,'SEGURANCA','2026-11-27 15:45:58'),
(248,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:45:58'),
(249,7,'LOGIN','SEGURANCA','Usuário usr_ed_272e36740cef entrou no sistema.',NULL,'INFO','2026-11-27 15:45:58'),
(250,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:45:59'),
(251,1,'BLOQUEIO','USUARIOS','Usuário usr_ed_272e36740cef.',NULL,'SEGURANCA','2026-11-27 15:45:59'),
(252,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:45:59'),
(253,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:45:59'),
(254,1,'EDICAO','USUARIOS','Usuário admin_tmp_272e36740cef atualizado.',NULL,'SEGURANCA','2026-11-27 15:45:59'),
(255,1,'LOGOUT','SEGURANCA','Usuário admin_tmp_272e36740cef saiu do sistema.',NULL,'INFO','2026-11-27 15:45:59'),
(256,1,'LOGIN','SEGURANCA','Usuário admin_tmp_272e36740cef entrou no sistema.',NULL,'INFO','2026-11-27 15:46:00'),
(257,1,'LOGOUT','SEGURANCA','Usuário admin_tmp_272e36740cef saiu do sistema.',NULL,'INFO','2026-11-27 15:46:00'),
(258,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:46:00'),
(259,1,'ALTERACAO','CONFIGURACOES','teste_272e36740cef = 1',NULL,'INFO','2026-11-27 15:46:00'),
(260,1,'ATIVACAO','LICENCIAMENTO','Licença ativada até 2026-11-29.',NULL,'SEGURANCA','2026-11-27 15:46:01'),
(261,1,'RENOVACAO','LICENCIAMENTO','Validade anterior=2026-11-29, nova=2026-12-02, dias=3',NULL,'SEGURANCA','2026-11-27 15:46:01'),
(262,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 15:46:01'),
(263,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 15:46:01'),
(264,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 15:46:38'),
(265,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:46:57'),
(266,1,'EDICAO','USUARIOS','Usuário Debora Freitas atualizado.',NULL,'SEGURANCA','2026-11-27 15:47:34'),
(267,1,'REDEFINICAO_SENHA','USUARIOS','Senha redefinida para Debora Freitas.',NULL,'SEGURANCA','2026-11-27 15:47:48'),
(268,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:47:51'),
(269,2,'LOGIN','SEGURANCA','Usuário Debora Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:48:02'),
(270,2,'LOGOUT','SEGURANCA','Usuário Debora Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:49:06'),
(271,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 15:50:57'),
(272,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:51:10'),
(273,1,'ATIVACAO','LICENCIAMENTO','Licença ativada até 2026-11-28.',NULL,'SEGURANCA','2026-11-27 15:51:36'),
(274,1,'RENOVACAO','LICENCIAMENTO','Validade anterior=2026-11-28, nova=2026-11-29, dias=1',NULL,'SEGURANCA','2026-11-27 15:51:49'),
(275,1,'ATIVACAO','LICENCIAMENTO','Licença ativada até 2026-11-28.',NULL,'SEGURANCA','2026-11-27 15:51:57'),
(276,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:52:24'),
(277,2,'LOGIN','SEGURANCA','Usuário Debora Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:52:38'),
(278,2,'EXCLUSAO','USUARIOS','Usuário usr_ed_272e36740cef excluído logicamente.',NULL,'SEGURANCA','2026-11-27 15:53:10'),
(279,2,'EXCLUSAO','USUARIOS','Usuário usr_ed_ec359f24bbfc excluído logicamente.',NULL,'SEGURANCA','2026-11-27 15:53:14'),
(280,2,'EXCLUSAO','USUARIOS','Usuário usr_6d52a5a9a85a excluído logicamente.',NULL,'SEGURANCA','2026-11-27 15:53:17'),
(281,2,'EXCLUSAO','USUARIOS','Usuário usr_41ef4a69da29 excluído logicamente.',NULL,'SEGURANCA','2026-11-27 15:53:19'),
(282,2,'EDICAO','USUARIOS','Usuário gerente atualizado.',NULL,'SEGURANCA','2026-11-27 15:54:34'),
(283,2,'EDICAO','USUARIOS','Usuário Debora Freitas atualizado.',NULL,'SEGURANCA','2026-11-27 15:54:56'),
(284,2,'LOGOUT','SEGURANCA','Usuário Debora Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:55:04'),
(285,3,'LOGIN','SEGURANCA','Usuário gerente entrou no sistema.',NULL,'INFO','2026-11-27 15:55:20'),
(286,3,'LOGOUT','SEGURANCA','Usuário gerente saiu do sistema.',NULL,'INFO','2026-11-27 15:56:05'),
(287,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 15:56:17'),
(288,1,'EDICAO','USUARIOS','Usuário gerente atualizado.',NULL,'SEGURANCA','2026-11-27 15:57:01'),
(289,1,'EDICAO','USUARIOS','Usuário Gerente atualizado.',NULL,'SEGURANCA','2026-11-27 15:57:23'),
(290,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 15:57:30'),
(291,3,'LOGIN','SEGURANCA','Usuário Gerente entrou no sistema.',NULL,'INFO','2026-11-27 15:57:41'),
(292,3,'LOGOUT','SEGURANCA','Usuário Gerente saiu do sistema.',NULL,'INFO','2026-11-27 15:58:53'),
(293,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 16:04:07'),
(294,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:04:07'),
(295,1,'LOGIN_FALHA','SEGURANCA','Tentativa de login com senha inválida: Evanei Freitas',NULL,'SEGURANCA','2026-11-27 16:04:08'),
(296,1,'CADASTRO','CLIENTES','Cliente Cliente CLI-FE54136994F7 cadastrado.',NULL,'INFO','2026-11-27 16:04:08'),
(297,1,'GENERO_CADASTRO','FILMES','Gênero GFE54136994F7 cadastrado.',NULL,'INFO','2026-11-27 16:04:08'),
(298,1,'CATEGORIA_CADASTRO','FILMES','Categoria CFE54136994F7 cadastrada.',NULL,'INFO','2026-11-27 16:04:08'),
(299,1,'CADASTRO','FILMES','Filme FILME FE54136994F7 cadastrado com 2 exemplar(es).',NULL,'INFO','2026-11-27 16:04:08'),
(300,1,'EXEMPLAR_ADICIONADO','FILMES','Exemplar adicionado ao filme #17.',NULL,'INFO','2026-11-27 16:04:08'),
(301,1,'EXEMPLAR_REMOVIDO','FILMES','Exemplar EX-17-D9B5D459 removido.',NULL,'AVISO','2026-11-27 16:04:08'),
(302,1,'LOCACAO','LOCACOES','Locação #15 para Cliente CLI-FE54136994F7 - R$ 10,00',NULL,'INFO','2026-11-27 16:04:08'),
(303,1,'CADASTRO','CLIENTES','Cliente Cliente DEV-FE54136994F7 cadastrado.',NULL,'INFO','2026-11-27 16:04:08'),
(304,1,'CADASTRO','FILMES','Filme DEV FE54136994F7 cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 16:04:08'),
(305,1,'LOCACAO','LOCACOES','Locação #16 para Cliente DEV-FE54136994F7 - R$ 9,00',NULL,'INFO','2026-11-27 16:04:08'),
(306,1,'DEVOLUCAO','DEVOLUCOES','Devolução #6 da locação #16 (Cliente DEV-FE54136994F7). Multa R$ 6,00',NULL,'INFO','2026-11-27 16:04:08'),
(307,1,'CADASTRO','CLIENTES','Cliente Cliente RES-FE54136994F7 cadastrado.',NULL,'INFO','2026-11-27 16:04:08'),
(308,1,'CADASTRO','FILMES','Filme RES FE54136994F7 cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 16:04:08'),
(309,1,'RESERVA','RESERVAS','Reserva #5 criada para Cliente RES-FE54136994F7.',NULL,'INFO','2026-11-27 16:04:08'),
(310,1,'CONFIRMACAO','RESERVAS','Reserva #5 confirmada.',NULL,'INFO','2026-11-27 16:04:08'),
(311,1,'LOCACAO','LOCACOES','Locação #17 para Cliente RES-FE54136994F7 - R$ 7,00',NULL,'INFO','2026-11-27 16:04:08'),
(312,1,'RETIRADA','RESERVAS','Reserva #5 convertida na locação #17.',NULL,'INFO','2026-11-27 16:04:08'),
(313,1,'DESPESA','FINANCEIRO','Despesa R$ 15,75 registrada.',NULL,'INFO','2026-11-27 16:04:08'),
(314,1,'CAIXA_ABERTURA','FINANCEIRO','Caixa #7 aberto.',NULL,'INFO','2026-11-27 16:04:09'),
(315,1,'CAIXA_FECHAMENTO','FINANCEIRO','Caixa #7 fechado. Saldo R$ 50,00',NULL,'INFO','2026-11-27 16:04:09'),
(316,1,'DESPESA_EXCLUSAO','FINANCEIRO','Despesa #7 excluída.',NULL,'AVISO','2026-11-27 16:04:09'),
(317,1,'BACKUP_CRIADO','BACKUP','Backup: C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_160409.sql',NULL,'INFO','2026-11-27 16:04:09'),
(318,1,'CRIACAO','USUARIOS','Usuário usr_fe54136994f7 criado com perfil ATENDENTE.',NULL,'SEGURANCA','2026-11-27 16:04:09'),
(319,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 16:04:09'),
(320,8,'LOGIN','SEGURANCA','Usuário usr_fe54136994f7 entrou no sistema.',NULL,'INFO','2026-11-27 16:04:10'),
(321,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:04:10'),
(322,1,'EDICAO','USUARIOS','Usuário usr_ed_fe54136994f7 atualizado.',NULL,'SEGURANCA','2026-11-27 16:04:10'),
(323,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 16:04:10'),
(324,8,'LOGIN','SEGURANCA','Usuário usr_ed_fe54136994f7 entrou no sistema.',NULL,'INFO','2026-11-27 16:04:11'),
(325,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:04:11'),
(326,1,'BLOQUEIO','USUARIOS','Usuário usr_ed_fe54136994f7.',NULL,'SEGURANCA','2026-11-27 16:04:11'),
(327,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 16:04:11'),
(328,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:04:11'),
(329,1,'EDICAO','USUARIOS','Usuário admin_tmp_fe54136994f7 atualizado.',NULL,'SEGURANCA','2026-11-27 16:04:12'),
(330,1,'LOGOUT','SEGURANCA','Usuário admin_tmp_fe54136994f7 saiu do sistema.',NULL,'INFO','2026-11-27 16:04:12'),
(331,1,'LOGIN','SEGURANCA','Usuário admin_tmp_fe54136994f7 entrou no sistema.',NULL,'INFO','2026-11-27 16:04:12'),
(332,1,'LOGOUT','SEGURANCA','Usuário admin_tmp_fe54136994f7 saiu do sistema.',NULL,'INFO','2026-11-27 16:04:12'),
(333,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:04:12'),
(334,1,'ALTERACAO','CONFIGURACOES','teste_fe54136994f7 = 1',NULL,'INFO','2026-11-27 16:04:12'),
(335,1,'ATIVACAO','LICENCIAMENTO','Licença ativada até 2026-11-29.',NULL,'SEGURANCA','2026-11-27 16:04:12'),
(336,1,'RENOVACAO','LICENCIAMENTO','Validade anterior=2026-11-29, nova=2026-12-02, dias=3',NULL,'SEGURANCA','2026-11-27 16:04:12'),
(337,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 16:04:12'),
(338,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 16:04:12'),
(339,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 16:05:08'),
(340,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 16:06:20'),
(341,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 16:07:07'),
(342,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:07:08'),
(343,1,'LOGIN_FALHA','SEGURANCA','Tentativa de login com senha inválida: Evanei Freitas',NULL,'SEGURANCA','2026-11-27 16:07:08'),
(344,1,'CADASTRO','CLIENTES','Cliente Cliente CLI-6DFE5D50E6D8 cadastrado.',NULL,'INFO','2026-11-27 16:07:08'),
(345,1,'GENERO_CADASTRO','FILMES','Gênero G6DFE5D50E6D8 cadastrado.',NULL,'INFO','2026-11-27 16:07:08'),
(346,1,'CATEGORIA_CADASTRO','FILMES','Categoria C6DFE5D50E6D8 cadastrada.',NULL,'INFO','2026-11-27 16:07:08'),
(347,1,'CADASTRO','FILMES','Filme FILME 6DFE5D50E6D8 cadastrado com 2 exemplar(es).',NULL,'INFO','2026-11-27 16:07:08'),
(348,1,'EXEMPLAR_ADICIONADO','FILMES','Exemplar adicionado ao filme #20.',NULL,'INFO','2026-11-27 16:07:08'),
(349,1,'EXEMPLAR_REMOVIDO','FILMES','Exemplar EX-20-01104FED removido.',NULL,'AVISO','2026-11-27 16:07:08'),
(350,1,'LOCACAO','LOCACOES','Locação #18 para Cliente CLI-6DFE5D50E6D8 - R$ 10,00',NULL,'INFO','2026-11-27 16:07:09'),
(351,1,'CADASTRO','CLIENTES','Cliente Cliente DEV-6DFE5D50E6D8 cadastrado.',NULL,'INFO','2026-11-27 16:07:09'),
(352,1,'CADASTRO','FILMES','Filme DEV 6DFE5D50E6D8 cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 16:07:09'),
(353,1,'LOCACAO','LOCACOES','Locação #19 para Cliente DEV-6DFE5D50E6D8 - R$ 9,00',NULL,'INFO','2026-11-27 16:07:09'),
(354,1,'DEVOLUCAO','DEVOLUCOES','Devolução #7 da locação #19 (Cliente DEV-6DFE5D50E6D8). Multa R$ 6,00',NULL,'INFO','2026-11-27 16:07:09'),
(355,1,'CADASTRO','CLIENTES','Cliente Cliente RES-6DFE5D50E6D8 cadastrado.',NULL,'INFO','2026-11-27 16:07:09'),
(356,1,'CADASTRO','FILMES','Filme RES 6DFE5D50E6D8 cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 16:07:09'),
(357,1,'RESERVA','RESERVAS','Reserva #6 criada para Cliente RES-6DFE5D50E6D8.',NULL,'INFO','2026-11-27 16:07:09'),
(358,1,'CONFIRMACAO','RESERVAS','Reserva #6 confirmada.',NULL,'INFO','2026-11-27 16:07:09'),
(359,1,'LOCACAO','LOCACOES','Locação #20 para Cliente RES-6DFE5D50E6D8 - R$ 7,00',NULL,'INFO','2026-11-27 16:07:09'),
(360,1,'RETIRADA','RESERVAS','Reserva #6 convertida na locação #20.',NULL,'INFO','2026-11-27 16:07:09'),
(361,1,'DESPESA','FINANCEIRO','Despesa R$ 15,75 registrada.',NULL,'INFO','2026-11-27 16:07:09'),
(362,1,'CAIXA_ABERTURA','FINANCEIRO','Caixa #8 aberto.',NULL,'INFO','2026-11-27 16:07:09'),
(363,1,'CAIXA_FECHAMENTO','FINANCEIRO','Caixa #8 fechado. Saldo R$ 66,00',NULL,'INFO','2026-11-27 16:07:09'),
(364,1,'DESPESA_EXCLUSAO','FINANCEIRO','Despesa #8 excluída.',NULL,'AVISO','2026-11-27 16:07:09'),
(365,1,'BACKUP_CRIADO','BACKUP','Backup: C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_160709.sql',NULL,'INFO','2026-11-27 16:07:10'),
(366,1,'CRIACAO','USUARIOS','Usuário usr_6dfe5d50e6d8 criado com perfil ATENDENTE.',NULL,'SEGURANCA','2026-11-27 16:07:10'),
(367,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 16:07:10'),
(368,9,'LOGIN','SEGURANCA','Usuário usr_6dfe5d50e6d8 entrou no sistema.',NULL,'INFO','2026-11-27 16:07:10'),
(369,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:07:11'),
(370,1,'EDICAO','USUARIOS','Usuário usr_ed_6dfe5d50e6d8 atualizado.',NULL,'SEGURANCA','2026-11-27 16:07:11'),
(371,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 16:07:11'),
(372,9,'LOGIN','SEGURANCA','Usuário usr_ed_6dfe5d50e6d8 entrou no sistema.',NULL,'INFO','2026-11-27 16:07:11'),
(373,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:07:12'),
(374,1,'BLOQUEIO','USUARIOS','Usuário usr_ed_6dfe5d50e6d8.',NULL,'SEGURANCA','2026-11-27 16:07:12'),
(375,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 16:07:12'),
(376,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:07:12'),
(377,1,'EDICAO','USUARIOS','Usuário admin_tmp_6dfe5d50e6d8 atualizado.',NULL,'SEGURANCA','2026-11-27 16:07:12'),
(378,1,'LOGOUT','SEGURANCA','Usuário admin_tmp_6dfe5d50e6d8 saiu do sistema.',NULL,'INFO','2026-11-27 16:07:12'),
(379,1,'LOGIN','SEGURANCA','Usuário admin_tmp_6dfe5d50e6d8 entrou no sistema.',NULL,'INFO','2026-11-27 16:07:13'),
(380,1,'LOGOUT','SEGURANCA','Usuário admin_tmp_6dfe5d50e6d8 saiu do sistema.',NULL,'INFO','2026-11-27 16:07:13'),
(381,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:07:13'),
(382,1,'ALTERACAO','CONFIGURACOES','teste_6dfe5d50e6d8 = 1',NULL,'INFO','2026-11-27 16:07:13'),
(383,1,'ATIVACAO','LICENCIAMENTO','Licença ativada até 2026-11-29.',NULL,'SEGURANCA','2026-11-27 16:07:13'),
(384,1,'RENOVACAO','LICENCIAMENTO','Validade anterior=2026-11-29, nova=2026-12-02, dias=3',NULL,'SEGURANCA','2026-11-27 16:07:13'),
(385,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 16:07:13'),
(386,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 16:07:13'),
(387,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 16:07:25'),
(388,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 16:08:20'),
(389,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:08:21'),
(390,1,'LOGIN_FALHA','SEGURANCA','Tentativa de login com senha inválida: Evanei Freitas',NULL,'SEGURANCA','2026-11-27 16:08:21'),
(391,1,'CADASTRO','CLIENTES','Cliente Cliente CLI-491230C0828C cadastrado.',NULL,'INFO','2026-11-27 16:08:21'),
(392,1,'GENERO_CADASTRO','FILMES','Gênero G491230C0828C cadastrado.',NULL,'INFO','2026-11-27 16:08:21'),
(393,1,'CATEGORIA_CADASTRO','FILMES','Categoria C491230C0828C cadastrada.',NULL,'INFO','2026-11-27 16:08:21'),
(394,1,'CADASTRO','FILMES','Filme FILME 491230C0828C cadastrado com 2 exemplar(es).',NULL,'INFO','2026-11-27 16:08:21'),
(395,1,'EXEMPLAR_ADICIONADO','FILMES','Exemplar adicionado ao filme #23.',NULL,'INFO','2026-11-27 16:08:21'),
(396,1,'EXEMPLAR_REMOVIDO','FILMES','Exemplar EX-23-3EE90FA9 removido.',NULL,'AVISO','2026-11-27 16:08:21'),
(397,1,'LOCACAO','LOCACOES','Locação #21 para Cliente CLI-491230C0828C - R$ 10,00',NULL,'INFO','2026-11-27 16:08:21'),
(398,1,'CADASTRO','CLIENTES','Cliente Cliente DEV-491230C0828C cadastrado.',NULL,'INFO','2026-11-27 16:08:21'),
(399,1,'CADASTRO','FILMES','Filme DEV 491230C0828C cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 16:08:21'),
(400,1,'LOCACAO','LOCACOES','Locação #22 para Cliente DEV-491230C0828C - R$ 9,00',NULL,'INFO','2026-11-27 16:08:21'),
(401,1,'DEVOLUCAO','DEVOLUCOES','Devolução #8 da locação #22 (Cliente DEV-491230C0828C). Multa R$ 6,00',NULL,'INFO','2026-11-27 16:08:22'),
(402,1,'CADASTRO','CLIENTES','Cliente Cliente RES-491230C0828C cadastrado.',NULL,'INFO','2026-11-27 16:08:22'),
(403,1,'CADASTRO','FILMES','Filme RES 491230C0828C cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 16:08:22'),
(404,1,'RESERVA','RESERVAS','Reserva #7 criada para Cliente RES-491230C0828C.',NULL,'INFO','2026-11-27 16:08:22'),
(405,1,'CONFIRMACAO','RESERVAS','Reserva #7 confirmada.',NULL,'INFO','2026-11-27 16:08:22'),
(406,1,'LOCACAO','LOCACOES','Locação #23 para Cliente RES-491230C0828C - R$ 7,00',NULL,'INFO','2026-11-27 16:08:22'),
(407,1,'RETIRADA','RESERVAS','Reserva #7 convertida na locação #23.',NULL,'INFO','2026-11-27 16:08:22'),
(408,1,'DESPESA','FINANCEIRO','Despesa R$ 15,75 registrada.',NULL,'INFO','2026-11-27 16:08:22'),
(409,1,'CAIXA_ABERTURA','FINANCEIRO','Caixa #9 aberto.',NULL,'INFO','2026-11-27 16:08:22'),
(410,1,'CAIXA_FECHAMENTO','FINANCEIRO','Caixa #9 fechado. Saldo R$ 56,00',NULL,'INFO','2026-11-27 16:08:22'),
(411,1,'DESPESA_EXCLUSAO','FINANCEIRO','Despesa #9 excluída.',NULL,'AVISO','2026-11-27 16:08:22'),
(412,1,'BACKUP_CRIADO','BACKUP','Backup: C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_160822.sql',NULL,'INFO','2026-11-27 16:08:22'),
(413,1,'CRIACAO','USUARIOS','Usuário usr_491230c0828c criado com perfil ATENDENTE.',NULL,'SEGURANCA','2026-11-27 16:08:23'),
(414,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 16:08:23'),
(415,10,'LOGIN','SEGURANCA','Usuário usr_491230c0828c entrou no sistema.',NULL,'INFO','2026-11-27 16:08:23'),
(416,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:08:24'),
(417,1,'EDICAO','USUARIOS','Usuário usr_ed_491230c0828c atualizado.',NULL,'SEGURANCA','2026-11-27 16:08:24'),
(418,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 16:08:24'),
(419,10,'LOGIN','SEGURANCA','Usuário usr_ed_491230c0828c entrou no sistema.',NULL,'INFO','2026-11-27 16:08:24'),
(420,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:08:25'),
(421,1,'BLOQUEIO','USUARIOS','Usuário usr_ed_491230c0828c.',NULL,'SEGURANCA','2026-11-27 16:08:25'),
(422,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 16:08:25'),
(423,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:08:25'),
(424,1,'EDICAO','USUARIOS','Usuário admin_tmp_491230c0828c atualizado.',NULL,'SEGURANCA','2026-11-27 16:08:25'),
(425,1,'LOGOUT','SEGURANCA','Usuário admin_tmp_491230c0828c saiu do sistema.',NULL,'INFO','2026-11-27 16:08:25'),
(426,1,'LOGIN','SEGURANCA','Usuário admin_tmp_491230c0828c entrou no sistema.',NULL,'INFO','2026-11-27 16:08:26'),
(427,1,'LOGOUT','SEGURANCA','Usuário admin_tmp_491230c0828c saiu do sistema.',NULL,'INFO','2026-11-27 16:08:26'),
(428,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:08:26'),
(429,1,'ALTERACAO','CONFIGURACOES','teste_491230c0828c = 1',NULL,'INFO','2026-11-27 16:08:26'),
(430,1,'ATIVACAO','LICENCIAMENTO','Licença ativada até 2026-11-29.',NULL,'SEGURANCA','2026-11-27 16:08:26'),
(431,1,'RENOVACAO','LICENCIAMENTO','Validade anterior=2026-11-29, nova=2026-12-02, dias=3',NULL,'SEGURANCA','2026-11-27 16:08:26'),
(432,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 16:08:26'),
(433,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 16:08:26'),
(434,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 16:08:41'),
(435,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:09:04'),
(436,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 16:12:42'),
(437,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 16:25:28'),
(438,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:25:28'),
(439,1,'LOGIN_FALHA','SEGURANCA','Tentativa de login com senha inválida: Evanei Freitas',NULL,'SEGURANCA','2026-11-27 16:25:28'),
(440,1,'CADASTRO','CLIENTES','Cliente Cliente CLI-944514984224 cadastrado.',NULL,'INFO','2026-11-27 16:25:28'),
(441,1,'GENERO_CADASTRO','FILMES','Gênero G944514984224 cadastrado.',NULL,'INFO','2026-11-27 16:25:28'),
(442,1,'CATEGORIA_CADASTRO','FILMES','Categoria C944514984224 cadastrada.',NULL,'INFO','2026-11-27 16:25:28'),
(443,1,'CADASTRO','FILMES','Filme FILME 944514984224 cadastrado com 2 exemplar(es).',NULL,'INFO','2026-11-27 16:25:28'),
(444,1,'EXEMPLAR_ADICIONADO','FILMES','Exemplar adicionado ao filme #26.',NULL,'INFO','2026-11-27 16:25:29'),
(445,1,'EXEMPLAR_REMOVIDO','FILMES','Exemplar EX-26-467BCB0C removido.',NULL,'AVISO','2026-11-27 16:25:29'),
(446,1,'LOCACAO','LOCACOES','Locação #24 para Cliente CLI-944514984224 - R$ 10,00',NULL,'INFO','2026-11-27 16:25:29'),
(447,1,'CADASTRO','CLIENTES','Cliente Cliente DEV-944514984224 cadastrado.',NULL,'INFO','2026-11-27 16:25:29'),
(448,1,'CADASTRO','FILMES','Filme DEV 944514984224 cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 16:25:29'),
(449,1,'LOCACAO','LOCACOES','Locação #25 para Cliente DEV-944514984224 - R$ 9,00',NULL,'INFO','2026-11-27 16:25:29'),
(450,1,'DEVOLUCAO','DEVOLUCOES','Devolução #9 da locação #25 (Cliente DEV-944514984224). Multa R$ 6,00',NULL,'INFO','2026-11-27 16:25:29'),
(451,1,'CADASTRO','CLIENTES','Cliente Cliente RES-944514984224 cadastrado.',NULL,'INFO','2026-11-27 16:25:29'),
(452,1,'CADASTRO','FILMES','Filme RES 944514984224 cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 16:25:29'),
(453,1,'RESERVA','RESERVAS','Reserva #8 criada para Cliente RES-944514984224.',NULL,'INFO','2026-11-27 16:25:29'),
(454,1,'CONFIRMACAO','RESERVAS','Reserva #8 confirmada.',NULL,'INFO','2026-11-27 16:25:29'),
(455,1,'LOCACAO','LOCACOES','Locação #26 para Cliente RES-944514984224 - R$ 7,00',NULL,'INFO','2026-11-27 16:25:29'),
(456,1,'RETIRADA','RESERVAS','Reserva #8 convertida na locação #26.',NULL,'INFO','2026-11-27 16:25:29'),
(457,1,'DESPESA','FINANCEIRO','Despesa R$ 15,75 registrada.',NULL,'INFO','2026-11-27 16:25:29'),
(458,1,'CAIXA_ABERTURA','FINANCEIRO','Caixa #10 aberto.',NULL,'INFO','2026-11-27 16:25:29'),
(459,1,'CAIXA_FECHAMENTO','FINANCEIRO','Caixa #10 fechado. Saldo R$ 66,00',NULL,'INFO','2026-11-27 16:25:29'),
(460,1,'DESPESA_EXCLUSAO','FINANCEIRO','Despesa #10 excluída.',NULL,'AVISO','2026-11-27 16:25:29'),
(461,1,'BACKUP_CRIADO','BACKUP','Backup: C:\\xampp\\htdocs\\LocadoraSnoop\\.\\storage\\backups\\locadora_snoop_20261127_162529.sql',NULL,'INFO','2026-11-27 16:25:30'),
(462,1,'CRIACAO','USUARIOS','Usuário usr_944514984224 criado com perfil ATENDENTE.',NULL,'SEGURANCA','2026-11-27 16:25:30'),
(463,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 16:25:30'),
(464,11,'LOGIN','SEGURANCA','Usuário usr_944514984224 entrou no sistema.',NULL,'INFO','2026-11-27 16:25:30'),
(465,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:25:31'),
(466,1,'EDICAO','USUARIOS','Usuário usr_ed_944514984224 atualizado.',NULL,'SEGURANCA','2026-11-27 16:25:31'),
(467,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 16:25:31'),
(468,11,'LOGIN','SEGURANCA','Usuário usr_ed_944514984224 entrou no sistema.',NULL,'INFO','2026-11-27 16:25:31'),
(469,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:25:32'),
(470,1,'BLOQUEIO','USUARIOS','Usuário usr_ed_944514984224.',NULL,'SEGURANCA','2026-11-27 16:25:32'),
(471,1,'LOGOUT','SEGURANCA','Usuário Evanei Freitas saiu do sistema.',NULL,'INFO','2026-11-27 16:25:32'),
(472,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:25:32'),
(473,1,'EDICAO','USUARIOS','Usuário admin_tmp_944514984224 atualizado.',NULL,'SEGURANCA','2026-11-27 16:25:32'),
(474,1,'LOGOUT','SEGURANCA','Usuário admin_tmp_944514984224 saiu do sistema.',NULL,'INFO','2026-11-27 16:25:32'),
(475,1,'LOGIN','SEGURANCA','Usuário admin_tmp_944514984224 entrou no sistema.',NULL,'INFO','2026-11-27 16:25:33'),
(476,1,'LOGOUT','SEGURANCA','Usuário admin_tmp_944514984224 saiu do sistema.',NULL,'INFO','2026-11-27 16:25:33'),
(477,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:25:33'),
(478,1,'ALTERACAO','CONFIGURACOES','teste_944514984224 = 1',NULL,'INFO','2026-11-27 16:25:33'),
(479,1,'ALTERACAO','CONFIGURACOES','dashboard_logo = storage/logo/logo.png',NULL,'INFO','2026-11-27 16:25:33'),
(480,1,'ALTERACAO','CONFIGURACOES','dashboard_logo = ',NULL,'INFO','2026-11-27 16:25:33'),
(481,1,'ATIVACAO','LICENCIAMENTO','Licença ativada até 2026-11-29.',NULL,'SEGURANCA','2026-11-27 16:25:33'),
(482,1,'RENOVACAO','LICENCIAMENTO','Validade anterior=2026-11-29, nova=2026-12-02, dias=3',NULL,'SEGURANCA','2026-11-27 16:25:33'),
(483,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 16:25:33'),
(484,1,'ADULTERACAO_DETECTADA','LICENCIAMENTO','Divergência entre os dados da licença e o hash de integridade.',NULL,'SEGURANCA','2026-11-27 16:25:33'),
(485,NULL,'INICIO','SISTEMA','Sistema LOCADORA SNOOP iniciado.',NULL,'INFO','2026-11-27 16:26:28'),
(486,1,'LOGIN','SEGURANCA','Usuário Evanei Freitas entrou no sistema.',NULL,'INFO','2026-11-27 16:26:28'),
(487,1,'LOGIN_FALHA','SEGURANCA','Tentativa de login com senha inválida: Evanei Freitas',NULL,'SEGURANCA','2026-11-27 16:26:29'),
(488,1,'CADASTRO','CLIENTES','Cliente Cliente CLI-B7CC88D92184 cadastrado.',NULL,'INFO','2026-11-27 16:26:29'),
(489,1,'GENERO_CADASTRO','FILMES','Gênero GB7CC88D92184 cadastrado.',NULL,'INFO','2026-11-27 16:26:29'),
(490,1,'CATEGORIA_CADASTRO','FILMES','Categoria CB7CC88D92184 cadastrada.',NULL,'INFO','2026-11-27 16:26:29'),
(491,1,'CADASTRO','FILMES','Filme FILME B7CC88D92184 cadastrado com 2 exemplar(es).',NULL,'INFO','2026-11-27 16:26:29'),
(492,1,'EXEMPLAR_ADICIONADO','FILMES','Exemplar adicionado ao filme #29.',NULL,'INFO','2026-11-27 16:26:29'),
(493,1,'EXEMPLAR_REMOVIDO','FILMES','Exemplar EX-29-CF05BC41 removido.',NULL,'AVISO','2026-11-27 16:26:29'),
(494,1,'LOCACAO','LOCACOES','Locação #27 para Cliente CLI-B7CC88D92184 - R$ 10,00',NULL,'INFO','2026-11-27 16:26:29'),
(495,1,'CADASTRO','CLIENTES','Cliente Cliente DEV-B7CC88D92184 cadastrado.',NULL,'INFO','2026-11-27 16:26:29'),
(496,1,'CADASTRO','FILMES','Filme DEV B7CC88D92184 cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 16:26:29'),
(497,1,'LOCACAO','LOCACOES','Locação #28 para Cliente DEV-B7CC88D92184 - R$ 9,00',NULL,'INFO','2026-11-27 16:26:29'),
(498,1,'DEVOLUCAO','DEVOLUCOES','Devolução #10 da locação #28 (Cliente DEV-B7CC88D92184). Multa R$ 6,00',NULL,'INFO','2026-11-27 16:26:29'),
(499,1,'CADASTRO','CLIENTES','Cliente Cliente RES-B7CC88D92184 cadastrado.',NULL,'INFO','2026-11-27 16:26:29'),
(500,1,'CADASTRO','FILMES','Filme RES B7CC88D92184 cadastrado com 1 exemplar(es).',NULL,'INFO','2026-11-27 16:26:29'),
(501,1,'RESERVA','RESERVAS','Reserva #9 criada para Cliente RES-B7CC88D92184.',NULL,'INFO','2026-11-27 16:26:30'),
(502,1,'CONFIRMACAO','RESERVAS','Reserva #9 confirmada.',NULL,'INFO','2026-11-27 16:26:30'),
(503,1,'LOCACAO','LOCACOES','Locação #29 para Cliente RES-B7CC88D92184 - R$ 7,00',NULL,'INFO','2026-11-27 16:26:30'),
(504,1,'RETIRADA','RESERVAS','Reserva #9 convertida na locação #29.',NULL,'INFO','2026-11-27 16:26:30'),
(505,1,'DESPESA','FINANCEIRO','Despesa R$ 15,75 registrada.',NULL,'INFO','2026-11-27 16:26:30'),
(506,1,'CAIXA_ABERTURA','FINANCEIRO','Caixa #11 aberto.',NULL,'INFO','2026-11-27 16:26:30'),
(507,1,'CAIXA_FECHAMENTO','FINANCEIRO','Caixa #11 fechado. Saldo R$ 50,00',NULL,'INFO','2026-11-27 16:26:30'),
(508,1,'DESPESA_EXCLUSAO','FINANCEIRO','Despesa #11 excluída.',NULL,'AVISO','2026-11-27 16:26:30');
/*!40000 ALTER TABLE `logs_sistema` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `multas`
--

DROP TABLE IF EXISTS `multas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `multas` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `locacao_id` int(11) NOT NULL,
  `cliente_id` int(11) NOT NULL,
  `valor` decimal(10,2) NOT NULL DEFAULT 0.00,
  `dias_atraso` int(11) NOT NULL DEFAULT 0,
  `status` enum('PENDENTE','PAGA','CANCELADA') NOT NULL DEFAULT 'PENDENTE',
  `data_criacao` datetime NOT NULL DEFAULT current_timestamp(),
  `data_pagamento` datetime DEFAULT NULL,
  `pagamento_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_multa_loc` (`locacao_id`),
  KEY `fk_multa_cliente` (`cliente_id`),
  KEY `fk_multa_pag` (`pagamento_id`),
  KEY `idx_multa_status` (`status`),
  CONSTRAINT `fk_multa_cliente` FOREIGN KEY (`cliente_id`) REFERENCES `clientes` (`id`),
  CONSTRAINT `fk_multa_loc` FOREIGN KEY (`locacao_id`) REFERENCES `locacoes` (`id`),
  CONSTRAINT `fk_multa_pag` FOREIGN KEY (`pagamento_id`) REFERENCES `pagamentos` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `multas`
--

LOCK TABLES `multas` WRITE;
/*!40000 ALTER TABLE `multas` DISABLE KEYS */;
INSERT INTO `multas` VALUES
(1,2,2,6.00,3,'PAGA','2026-11-27 14:39:19','2026-11-27 14:39:19',2),
(2,4,5,6.00,3,'PAGA','2026-11-27 14:39:53','2026-11-27 14:39:53',4),
(3,7,8,6.00,3,'PAGA','2026-11-27 15:18:22','2026-11-27 15:18:22',6),
(4,10,11,6.00,3,'PAGA','2026-11-27 15:31:29','2026-11-27 15:31:29',8),
(5,13,14,6.00,3,'PAGA','2026-11-27 15:45:55','2026-11-27 15:45:55',10),
(6,16,17,6.00,3,'PAGA','2026-11-27 16:04:08','2026-11-27 16:04:08',12),
(7,19,20,6.00,3,'PAGA','2026-11-27 16:07:09','2026-11-27 16:07:09',14),
(8,22,23,6.00,3,'PAGA','2026-11-27 16:08:22','2026-11-27 16:08:22',16),
(9,25,26,6.00,3,'PAGA','2026-11-27 16:25:29','2026-11-27 16:25:29',18),
(10,28,29,6.00,3,'PAGA','2026-11-27 16:26:29','2026-11-27 16:26:29',20);
/*!40000 ALTER TABLE `multas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pagamentos`
--

DROP TABLE IF EXISTS `pagamentos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `pagamentos` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `locacao_id` int(11) DEFAULT NULL,
  `cliente_id` int(11) NOT NULL,
  `usuario_id` int(11) NOT NULL,
  `tipo` enum('LOCACAO','MULTA','RESERVA','OUTRO') NOT NULL DEFAULT 'LOCACAO',
  `forma_pagamento` enum('DINHEIRO','PIX','CARTAO','BOLETO') NOT NULL DEFAULT 'DINHEIRO',
  `valor` decimal(10,2) NOT NULL DEFAULT 0.00,
  `desconto` decimal(10,2) NOT NULL DEFAULT 0.00,
  `data_pagamento` datetime NOT NULL DEFAULT current_timestamp(),
  `comprovante` varchar(60) DEFAULT NULL,
  `observacoes` text DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_pag_loc` (`locacao_id`),
  KEY `fk_pag_cliente` (`cliente_id`),
  KEY `fk_pag_usuario` (`usuario_id`),
  KEY `idx_pag_data` (`data_pagamento`),
  KEY `idx_pag_tipo` (`tipo`),
  CONSTRAINT `fk_pag_cliente` FOREIGN KEY (`cliente_id`) REFERENCES `clientes` (`id`),
  CONSTRAINT `fk_pag_loc` FOREIGN KEY (`locacao_id`) REFERENCES `locacoes` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_pag_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pagamentos`
--

LOCK TABLES `pagamentos` WRITE;
/*!40000 ALTER TABLE `pagamentos` DISABLE KEYS */;
INSERT INTO `pagamentos` VALUES
(1,1,1,1,'LOCACAO','DINHEIRO',10.00,2.50,'2026-11-27 14:39:18','LOC-1795801158950-HXFK','Pagamento na locação'),
(2,2,2,1,'MULTA','DINHEIRO',6.00,0.00,'2026-11-27 14:39:19','DEV-1795801159156-TJ5Y','Multa por atraso'),
(3,3,4,1,'LOCACAO','DINHEIRO',10.00,2.50,'2026-11-27 14:39:52','LOC-1795801192759-W7A7','Pagamento na locação'),
(4,4,5,1,'MULTA','DINHEIRO',6.00,0.00,'2026-11-27 14:39:53','DEV-1795801193003-2FJX','Multa por atraso'),
(5,6,7,1,'LOCACAO','DINHEIRO',10.00,2.50,'2026-11-27 15:18:21','LOC-1795803501773-86LK','Pagamento na locação'),
(6,7,8,1,'MULTA','DINHEIRO',6.00,0.00,'2026-11-27 15:18:22','DEV-1795803502028-DM2C','Multa por atraso'),
(7,9,10,1,'LOCACAO','DINHEIRO',10.00,2.50,'2026-11-27 15:31:29','LOC-1795804289069-42NK','Pagamento na locação'),
(8,10,11,1,'MULTA','DINHEIRO',6.00,0.00,'2026-11-27 15:31:29','DEV-1795804289300-5X7A','Multa por atraso'),
(9,12,13,1,'LOCACAO','DINHEIRO',10.00,2.50,'2026-11-27 15:45:55','LOC-1795805155177-985C','Pagamento na locação'),
(10,13,14,1,'MULTA','DINHEIRO',6.00,0.00,'2026-11-27 15:45:55','DEV-1795805155436-R3JF','Multa por atraso'),
(11,15,16,1,'LOCACAO','DINHEIRO',10.00,2.50,'2026-11-27 16:04:08','LOC-1795806248470-G77N','Pagamento na locação'),
(12,16,17,1,'MULTA','DINHEIRO',6.00,0.00,'2026-11-27 16:04:08','DEV-1795806248673-R6RK','Multa por atraso'),
(13,18,19,1,'LOCACAO','DINHEIRO',10.00,2.50,'2026-11-27 16:07:09','LOC-1795806429003-HSFB','Pagamento na locação'),
(14,19,20,1,'MULTA','DINHEIRO',6.00,0.00,'2026-11-27 16:07:09','DEV-1795806429236-9YBQ','Multa por atraso'),
(15,21,22,1,'LOCACAO','DINHEIRO',10.00,2.50,'2026-11-27 16:08:21','LOC-1795806501728-A5CS','Pagamento na locação'),
(16,22,23,1,'MULTA','DINHEIRO',6.00,0.00,'2026-11-27 16:08:22','DEV-1795806502021-DPG8','Multa por atraso'),
(17,24,25,1,'LOCACAO','DINHEIRO',10.00,2.50,'2026-11-27 16:25:29','LOC-1795807529101-JS24','Pagamento na locação'),
(18,25,26,1,'MULTA','DINHEIRO',6.00,0.00,'2026-11-27 16:25:29','DEV-1795807529329-UNEP','Multa por atraso'),
(19,27,28,1,'LOCACAO','DINHEIRO',10.00,2.50,'2026-11-27 16:26:29','LOC-1795807589620-GHZ6','Pagamento na locação'),
(20,28,29,1,'MULTA','DINHEIRO',6.00,0.00,'2026-11-27 16:26:29','DEV-1795807589867-ZCHY','Multa por atraso');
/*!40000 ALTER TABLE `pagamentos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `permissoes`
--

DROP TABLE IF EXISTS `permissoes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `permissoes` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `usuario_id` int(11) NOT NULL,
  `modulo` varchar(50) NOT NULL,
  `permitido` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_perm_usuario_modulo` (`usuario_id`,`modulo`),
  CONSTRAINT `fk_perm_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=432 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `permissoes`
--

LOCK TABLES `permissoes` WRITE;
/*!40000 ALTER TABLE `permissoes` DISABLE KEYS */;
INSERT INTO `permissoes` VALUES
(1,1,'DASHBOARD',1),
(2,1,'FILMES',1),
(3,1,'CLIENTES',1),
(4,1,'LOCACOES',1),
(5,1,'DEVOLUCOES',1),
(6,1,'RESERVAS',1),
(7,1,'FINANCEIRO',1),
(8,1,'USUARIOS',1),
(9,1,'RELATORIOS',1),
(10,1,'LICENCIAMENTO',1),
(11,1,'BACKUP',1),
(12,1,'CONFIGURACOES',1),
(13,1,'LOGS',1),
(16,2,'DASHBOARD',1),
(17,2,'FILMES',1),
(18,2,'CLIENTES',1),
(19,2,'LOCACOES',1),
(20,2,'DEVOLUCOES',1),
(21,2,'RESERVAS',1),
(22,2,'FINANCEIRO',1),
(23,2,'USUARIOS',1),
(24,2,'RELATORIOS',1),
(25,2,'LICENCIAMENTO',1),
(26,2,'BACKUP',1),
(27,2,'CONFIGURACOES',1),
(28,2,'LOGS',1),
(29,3,'DASHBOARD',1),
(30,3,'FILMES',1),
(31,3,'CLIENTES',1),
(32,3,'LOCACOES',1),
(33,3,'DEVOLUCOES',1),
(34,3,'RESERVAS',1),
(35,3,'FINANCEIRO',0),
(36,3,'USUARIOS',0),
(37,3,'RELATORIOS',0),
(38,3,'LICENCIAMENTO',0),
(39,3,'BACKUP',0),
(40,3,'CONFIGURACOES',0),
(41,3,'LOGS',0),
(42,4,'DASHBOARD',0),
(43,4,'FILMES',1),
(44,4,'CLIENTES',1),
(45,4,'LOCACOES',0),
(46,4,'DEVOLUCOES',0),
(47,4,'RESERVAS',0),
(48,4,'FINANCEIRO',0),
(49,4,'USUARIOS',0),
(50,4,'RELATORIOS',0),
(51,4,'LICENCIAMENTO',0),
(52,4,'BACKUP',0),
(53,4,'CONFIGURACOES',0),
(54,4,'LOGS',0),
(68,5,'DASHBOARD',0),
(69,5,'FILMES',1),
(70,5,'CLIENTES',1),
(71,5,'LOCACOES',0),
(72,5,'DEVOLUCOES',0),
(73,5,'RESERVAS',0),
(74,5,'FINANCEIRO',0),
(75,5,'USUARIOS',0),
(76,5,'RELATORIOS',0),
(77,5,'LICENCIAMENTO',0),
(78,5,'BACKUP',0),
(79,5,'CONFIGURACOES',0),
(80,5,'LOGS',0),
(107,6,'DASHBOARD',0),
(108,6,'FILMES',1),
(109,6,'CLIENTES',1),
(110,6,'LOCACOES',0),
(111,6,'DEVOLUCOES',0),
(112,6,'RESERVAS',0),
(113,6,'FINANCEIRO',0),
(114,6,'USUARIOS',0),
(115,6,'RELATORIOS',0),
(116,6,'LICENCIAMENTO',0),
(117,6,'BACKUP',0),
(118,6,'CONFIGURACOES',0),
(119,6,'LOGS',0),
(172,7,'DASHBOARD',0),
(173,7,'FILMES',1),
(174,7,'CLIENTES',1),
(175,7,'LOCACOES',0),
(176,7,'DEVOLUCOES',0),
(177,7,'RESERVAS',0),
(178,7,'FINANCEIRO',0),
(179,7,'USUARIOS',0),
(180,7,'RELATORIOS',0),
(181,7,'LICENCIAMENTO',0),
(182,7,'BACKUP',0),
(183,7,'CONFIGURACOES',0),
(184,7,'LOGS',0),
(276,8,'DASHBOARD',0),
(277,8,'FILMES',1),
(278,8,'CLIENTES',1),
(279,8,'LOCACOES',0),
(280,8,'DEVOLUCOES',0),
(281,8,'RESERVAS',0),
(282,8,'FINANCEIRO',0),
(283,8,'USUARIOS',0),
(284,8,'RELATORIOS',0),
(285,8,'LICENCIAMENTO',0),
(286,8,'BACKUP',0),
(287,8,'CONFIGURACOES',0),
(288,8,'LOGS',0),
(315,9,'DASHBOARD',0),
(316,9,'FILMES',1),
(317,9,'CLIENTES',1),
(318,9,'LOCACOES',0),
(319,9,'DEVOLUCOES',0),
(320,9,'RESERVAS',0),
(321,9,'FINANCEIRO',0),
(322,9,'USUARIOS',0),
(323,9,'RELATORIOS',0),
(324,9,'LICENCIAMENTO',0),
(325,9,'BACKUP',0),
(326,9,'CONFIGURACOES',0),
(327,9,'LOGS',0),
(354,10,'DASHBOARD',0),
(355,10,'FILMES',1),
(356,10,'CLIENTES',1),
(357,10,'LOCACOES',0),
(358,10,'DEVOLUCOES',0),
(359,10,'RESERVAS',0),
(360,10,'FINANCEIRO',0),
(361,10,'USUARIOS',0),
(362,10,'RELATORIOS',0),
(363,10,'LICENCIAMENTO',0),
(364,10,'BACKUP',0),
(365,10,'CONFIGURACOES',0),
(366,10,'LOGS',0),
(393,11,'DASHBOARD',0),
(394,11,'FILMES',1),
(395,11,'CLIENTES',1),
(396,11,'LOCACOES',0),
(397,11,'DEVOLUCOES',0),
(398,11,'RESERVAS',0),
(399,11,'FINANCEIRO',0),
(400,11,'USUARIOS',0),
(401,11,'RELATORIOS',0),
(402,11,'LICENCIAMENTO',0),
(403,11,'BACKUP',0),
(404,11,'CONFIGURACOES',0),
(405,11,'LOGS',0);
/*!40000 ALTER TABLE `permissoes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reservas`
--

DROP TABLE IF EXISTS `reservas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `reservas` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `cliente_id` int(11) NOT NULL,
  `filme_id` int(11) NOT NULL,
  `usuario_id` int(11) NOT NULL,
  `data_reserva` datetime NOT NULL DEFAULT current_timestamp(),
  `data_retirada_prevista` date NOT NULL,
  `status` enum('PENDENTE','CONFIRMADA','CANCELADA','EXPIRADA','RETIRADA') NOT NULL DEFAULT 'PENDENTE',
  `observacoes` text DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_res_cliente` (`cliente_id`),
  KEY `fk_res_filme` (`filme_id`),
  KEY `fk_res_usuario` (`usuario_id`),
  KEY `idx_res_status` (`status`),
  KEY `idx_res_retirada` (`data_retirada_prevista`),
  CONSTRAINT `fk_res_cliente` FOREIGN KEY (`cliente_id`) REFERENCES `clientes` (`id`),
  CONSTRAINT `fk_res_filme` FOREIGN KEY (`filme_id`) REFERENCES `filmes` (`id`),
  CONSTRAINT `fk_res_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reservas`
--

LOCK TABLES `reservas` WRITE;
/*!40000 ALTER TABLE `reservas` DISABLE KEYS */;
INSERT INTO `reservas` VALUES
(1,6,7,1,'2026-11-27 14:39:53','2026-11-28','RETIRADA','Teste de reserva'),
(2,9,10,1,'2026-11-27 15:18:22','2026-11-28','RETIRADA','Teste de reserva'),
(3,12,13,1,'2026-11-27 15:31:29','2026-11-28','RETIRADA','Teste de reserva'),
(4,15,16,1,'2026-11-27 15:45:55','2026-11-28','RETIRADA','Teste de reserva'),
(5,18,19,1,'2026-11-27 16:04:08','2026-11-28','RETIRADA','Teste de reserva'),
(6,21,22,1,'2026-11-27 16:07:09','2026-11-28','RETIRADA','Teste de reserva'),
(7,24,25,1,'2026-11-27 16:08:22','2026-11-28','RETIRADA','Teste de reserva'),
(8,27,28,1,'2026-11-27 16:25:29','2026-11-28','RETIRADA','Teste de reserva'),
(9,30,31,1,'2026-11-27 16:26:30','2026-11-28','RETIRADA','Teste de reserva');
/*!40000 ALTER TABLE `reservas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuarios`
--

DROP TABLE IF EXISTS `usuarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuarios` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nome` varchar(150) NOT NULL,
  `login` varchar(60) NOT NULL,
  `senha_hash` varchar(100) NOT NULL,
  `perfil` enum('ADMINISTRADOR','GERENTE','ATENDENTE') NOT NULL DEFAULT 'ATENDENTE',
  `email` varchar(180) DEFAULT NULL,
  `telefone` varchar(20) DEFAULT NULL,
  `ativo` tinyint(1) NOT NULL DEFAULT 1,
  `ultimo_acesso` datetime DEFAULT NULL,
  `criado_em` datetime NOT NULL DEFAULT current_timestamp(),
  `excluido` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `login` (`login`),
  KEY `idx_usuario_login` (`login`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuarios`
--

LOCK TABLES `usuarios` WRITE;
/*!40000 ALTER TABLE `usuarios` DISABLE KEYS */;
INSERT INTO `usuarios` VALUES
(1,'Evanei Freitas','Evanei Freitas','$2a$12$9mYBGp2TFZTQaPpDMCCaKeWaFmG8SL1MVK0ZCQINpTJY61DAJr3Gu','ADMINISTRADOR','prwilliannascimento@hotmail.com','21975655434',1,'2026-11-27 16:26:28','2026-11-27 09:57:18',0),
(2,'Debora Freitas','Debora Freitas','$2a$12$O5lqf/1G6Oy8krIaLQUcq.WGHy86OZUl6jsb332DlMi.3FfToLybe','ADMINISTRADOR','binhafreitas@gmail.com','11999999999',1,'2026-11-27 15:52:38','2026-11-27 14:38:27',0),
(3,'Gerente','Gerente','$2a$12$tuW59Kr4eM.LWNyn3yx7aOYvZdwhbhn4fdsK6T6aPJDuQ/vV2zJay','GERENTE','gerente@gmail.com','11999999999',1,'2026-11-27 15:57:41','2026-11-27 14:39:20',0),
(4,'Usuario 41EF4A69DA29','usr_41ef4a69da29','$2a$12$MhCOGeMCP8aXD9jf04GUUuQ6p0i13WNBD2eEeXBxpR6VUvkDitWpm','ATENDENTE','usuario41ef4a69da29@teste.com','11999999999',0,'2026-11-27 14:39:54','2026-11-27 14:39:54',1),
(5,'Usuario 6D52A5A9A85A','usr_6d52a5a9a85a','$2a$12$dYMQJ5z7xb4oH6gzYY8xee.X35RNKyUo0wwpMUb8pnZl4eiiChG.G','ATENDENTE','usuario6d52a5a9a85a@teste.com','11999999999',0,'2026-11-27 15:18:23','2026-11-27 15:18:23',1),
(6,'Usuario Editado','usr_ed_ec359f24bbfc','$2a$12$SGm11rmseD3dN3Bnjkd7Je58W.i/WBQ7a/.z/fqL8SEP62oipgHmq','ATENDENTE','editadoec359f24bbfc@teste.com','11988888888',0,'2026-11-27 15:31:31','2026-11-27 15:31:30',1),
(7,'Usuario Editado','usr_ed_272e36740cef','$2a$12$A01ewGhQD.exMyVSFCkV1ukd4MZCSgLar0Um1mzC5X4VFgV7rWe6.','ATENDENTE','editado272e36740cef@teste.com','11988888888',0,'2026-11-27 15:45:58','2026-11-27 15:45:56',1),
(8,'Usuario Editado','usr_ed_fe54136994f7','$2a$12$8uxnTfq.GEAAkVzuG6xg/eYKbP4tTENh6asB.oP0pMi8vfmN7SwFK','ATENDENTE','editadofe54136994f7@teste.com','11988888888',0,'2026-11-27 16:04:11','2026-11-27 16:04:09',0),
(9,'Usuario Editado','usr_ed_6dfe5d50e6d8','$2a$12$.xZnSvcOuGRyx9TAqZU1M.PPcCfGtOSNb.DuEiMmXdA.t.jNzFOf2','ATENDENTE','editado6dfe5d50e6d8@teste.com','11988888888',0,'2026-11-27 16:07:11','2026-11-27 16:07:10',0),
(10,'Usuario Editado','usr_ed_491230c0828c','$2a$12$uYfUCtoAZJsxFah4xi6/.Oi1kF/R5TX3zQF24k3xOUMrgX6mQVutS','ATENDENTE','editado491230c0828c@teste.com','11988888888',0,'2026-11-27 16:08:24','2026-11-27 16:08:23',0),
(11,'Usuario Editado','usr_ed_944514984224','$2a$12$7W.9Tz8AMyY5PmQGceUZwe45M9c6R/DOsMN6Z.vC3o.ITxK.U4Vii','ATENDENTE','editado944514984224@teste.com','11988888888',0,'2026-11-27 16:25:31','2026-11-27 16:25:30',0);
/*!40000 ALTER TABLE `usuarios` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'locadora_snoop'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-27 16:26:30
