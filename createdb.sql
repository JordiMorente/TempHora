-- Script de creación de la base de datos TEMPHORA para MySQL
-- Generado a partir de las migraciones de Entity Framework Core

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 1. Crear base de datos si no existe
CREATE DATABASE IF NOT EXISTS `TEMPHORA` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `TEMPHORA`;

-- 2. Eliminar tablas si existen (opcional, comentar si se prefiere no borrar datos)
DROP TABLE IF EXISTS `TEMPHORA_USER_CONCEPTS`;
DROP TABLE IF EXISTS `TEMPHORA_CONCEPTS`;
DROP TABLE IF EXISTS `USER_ANNUAL_HOURS`;
DROP TABLE IF EXISTS `TEMPHORA_VACATION_REQUESTS`;
DROP TABLE IF EXISTS `REGISTROS`;
DROP TABLE IF EXISTS `USERS`;
DROP TABLE IF EXISTS `TEMPHORA_VACATIONS`;
DROP TABLE IF EXISTS `TEMPHORA_LABOR_DAYS`;
DROP TABLE IF EXISTS `MOTIVOS`;
DROP TABLE IF EXISTS `LOGIN_LOGS`;
DROP TABLE IF EXISTS `EMPRESA`;

-- 3. Crear Tabla EMPRESA
CREATE TABLE `EMPRESA` (
    `Id` int(11) NOT NULL AUTO_INCREMENT,
    `Name` varchar(200) NOT NULL,
    `Language` varchar(10) NOT NULL DEFAULT 'es',
    PRIMARY KEY (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Crear Tabla LOGIN_LOGS
CREATE TABLE `LOGIN_LOGS` (
    `Id` int(11) NOT NULL AUTO_INCREMENT,
    `EmpresaId` int(11) NOT NULL,
    `EmpresaName` longtext DEFAULT NULL,
    `UserId` int(11) NOT NULL,
    `UserName` longtext DEFAULT NULL,
    `Role` longtext DEFAULT NULL,
    `FechaHora` datetime(6) NOT NULL,
    `Latitud` longtext DEFAULT NULL,
    `Longitud` longtext DEFAULT NULL,
    `IpPublica` longtext DEFAULT NULL,
    PRIMARY KEY (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. Crear Tabla MOTIVOS
CREATE TABLE `MOTIVOS` (
    `Id` int(11) NOT NULL AUTO_INCREMENT,
    `Codigo` varchar(20) NOT NULL,
    `Texto_ES` varchar(100) NOT NULL,
    `Texto_CA` varchar(100) NOT NULL,
    `Texto_EN` varchar(100) NOT NULL,
    `Texto_EU` varchar(100) NOT NULL,
    `Texto_GL` varchar(100) NOT NULL,
    `Texto_FR` varchar(100) NOT NULL,
    `Texto_IT` varchar(100) NOT NULL,
    PRIMARY KEY (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. Crear Tabla TEMPHORA_LABOR_DAYS
CREATE TABLE `TEMPHORA_LABOR_DAYS` (
    `Id` int(11) NOT NULL AUTO_INCREMENT,
    `Date` datetime(6) NOT NULL,
    `Type` varchar(20) NOT NULL,
    `EmpresaId` int(11) NOT NULL,
    PRIMARY KEY (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. Crear Tabla TEMPHORA_VACATIONS
CREATE TABLE `TEMPHORA_VACATIONS` (
    `Id` int(11) NOT NULL AUTO_INCREMENT,
    `Date` datetime(6) NOT NULL,
    `UsuarioId` int(11) NOT NULL,
    PRIMARY KEY (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. Crear Tabla USERS
CREATE TABLE `USERS` (
    `Id` int(11) NOT NULL AUTO_INCREMENT,
    `Username` varchar(100) NOT NULL,
    `Email` varchar(200) NOT NULL,
    `PasswordHash` longtext NOT NULL,
    `Date_Created` datetime(6) NOT NULL,
    `Role` varchar(50) DEFAULT NULL,
    `EmpresaId` int(11) NOT NULL,
    `BiometricToken` varchar(255) DEFAULT NULL,
    `Pin` varchar(255) DEFAULT NULL,
    `IsNotActive` tinyint(1) NOT NULL DEFAULT 0,
    `Language` varchar(10) NOT NULL DEFAULT 'es',
    PRIMARY KEY (`Id`),
    UNIQUE KEY `IX_USERS_Email` (`Email`),
    UNIQUE KEY `IX_USERS_Pin` (`Pin`),
    CONSTRAINT `FK_USERS_EMPRESA_EmpresaId` FOREIGN KEY (`EmpresaId`) REFERENCES `EMPRESA` (`Id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9. Crear Tabla REGISTROS
CREATE TABLE `REGISTROS` (
    `Id` int(11) NOT NULL AUTO_INCREMENT,
    `Tipo` varchar(20) NOT NULL,
    `FechaHoraOriginal` datetime(6) NOT NULL,
    `FechaHoraModificada` datetime(6) NOT NULL,
    `LatitudOriginal` varchar(50) DEFAULT NULL,
    `LongitudOriginal` varchar(50) DEFAULT NULL,
    `LatitudModificada` varchar(50) DEFAULT NULL,
    `LongitudModificada` varchar(50) DEFAULT NULL,
    `EmpresaId` int(11) NOT NULL,
    `UsuarioId` int(11) NOT NULL,
    `MotivoId` int(11) DEFAULT NULL,
    `IsNotUpdated` tinyint(1) NOT NULL DEFAULT 0,
    PRIMARY KEY (`Id`),
    CONSTRAINT `FK_REGISTROS_EMPRESA_EmpresaId` FOREIGN KEY (`EmpresaId`) REFERENCES `EMPRESA` (`Id`) ON DELETE CASCADE,
    CONSTRAINT `FK_REGISTROS_MOTIVOS_MotivoId` FOREIGN KEY (`MotivoId`) REFERENCES `MOTIVOS` (`Id`),
    CONSTRAINT `FK_REGISTROS_USERS_UsuarioId` FOREIGN KEY (`UsuarioId`) REFERENCES `USERS` (`Id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 10. Crear Tabla TEMPHORA_VACATION_REQUESTS
CREATE TABLE `TEMPHORA_VACATION_REQUESTS` (
    `Id` int(11) NOT NULL AUTO_INCREMENT,
    `Date` datetime(6) NOT NULL,
    `UsuarioId` int(11) NOT NULL,
    `Status` varchar(20) NOT NULL,
    `DateRequested` datetime(6) NOT NULL,
    PRIMARY KEY (`Id`),
    CONSTRAINT `FK_TEMPHORA_VACATION_REQUESTS_USERS_UsuarioId` FOREIGN KEY (`UsuarioId`) REFERENCES `USERS` (`Id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 11. Crear Tabla USER_ANNUAL_HOURS
CREATE TABLE `USER_ANNUAL_HOURS` (
    `Id` int(11) NOT NULL AUTO_INCREMENT,
    `UserId` int(11) NOT NULL,
    `Year` int(11) NOT NULL,
    `TotalHours` decimal(18,2) NOT NULL,
    PRIMARY KEY (`Id`),
    CONSTRAINT `FK_USER_ANNUAL_HOURS_USERS_UserId` FOREIGN KEY (`UserId`) REFERENCES `USERS` (`Id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 12. Crear Tabla TEMPHORA_CONCEPTS
CREATE TABLE `TEMPHORA_CONCEPTS` (
    `Id` int(11) NOT NULL AUTO_INCREMENT,
    `Nombre` varchar(100) NOT NULL,
    `Horas` decimal(18,2) NOT NULL,
    `Color` varchar(20) NOT NULL,
    `EmpresaId` int(11) NOT NULL,
    PRIMARY KEY (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 13. Crear Tabla TEMPHORA_USER_CONCEPTS
CREATE TABLE `TEMPHORA_USER_CONCEPTS` (
    `Id` int(11) NOT NULL AUTO_INCREMENT,
    `ConceptoId` int(11) NOT NULL,
    `UsuarioId` int(11) NOT NULL,
    `Date` datetime(6) NOT NULL,
    PRIMARY KEY (`Id`),
    CONSTRAINT `FK_USER_CONCEPTS_CONCEPTO` FOREIGN KEY (`ConceptoId`) REFERENCES `TEMPHORA_CONCEPTS` (`Id`),
    CONSTRAINT `FK_USER_CONCEPTS_USER` FOREIGN KEY (`UsuarioId`) REFERENCES `USERS` (`Id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 14. Insertar Datos de Semilla (Motivos)
INSERT INTO `MOTIVOS` (`Id`, `Codigo`, `Texto_ES`, `Texto_CA`, `Texto_EN`, `Texto_EU`, `Texto_GL`, `Texto_FR`, `Texto_IT`) VALUES
(1, 'INICIO', 'Inicio jornada', 'Inici jornada', 'Start shift', 'Junaldi hasiera', 'Inicio xornada', 'Début de journée', 'Inizio giornata'),
(2, 'FINAL', 'Final jornada', 'Final jornada', 'End shift', 'Junaldi amaiera', 'Final xornada', 'Fin de journée', 'Fine giornata'),
(3, 'MEDICO', 'Salida al médico', 'Sortida al metge', 'Doctor visit', 'Medikuarengana', 'Saída ao médico', 'Sortie chez le médecin', 'Uscita dal medico'),
(4, 'OTROS', 'Otros...', 'Altres...', 'Others...', 'Beste batzuk...', 'Outros...', 'Autres...', 'Altri...');

-- 13. Insertar Empresa por defecto (Ejemplo)
INSERT INTO `EMPRESA` (`Id`, `Name`, `Language`) VALUES (1, 'Empresa 1', 'es');

-- 14. Insertar Usuario Administrador SUPER
-- Username: SUPER, Email: jmorente@touware.com, Pass: 1111, PIN: 1234
INSERT INTO `USERS` (`Id`, `Username`, `Email`, `PasswordHash`, `Date_Created`, `Role`, `EmpresaId`, `IsNotActive`, `Language`, `Pin`) 
VALUES (1, 'SUPER', 'jmorente@touware.com', 
'AQAAAAIAAYagAAAAEO8+x4qG9vqcyrbRMcrDBwflghsnCKngQjym2RoqoqZ7rjUQVdGZCO7gzMxjp3CXcg==', 
NOW(), 'ADMIN', 1, 0, 'es', 
'AQAAAAIAAYagAAAAEIv9vamtqRM4IvyFOvaPfXNp7NlfJ2/mHAw5bjkqqoqZ7rjUQVdGZCO7gzMxjp3CXcg==');

SET FOREIGN_KEY_CHECKS = 1;
