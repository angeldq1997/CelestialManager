-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: astronomy
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `assign`
--

DROP TABLE IF EXISTS `assign`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `assign` (
  `idAssignment` int unsigned NOT NULL AUTO_INCREMENT,
  `idAstronaut` int unsigned NOT NULL,
  `idRocket` int unsigned NOT NULL,
  `plannedDate` date NOT NULL DEFAULT (curdate()),
  `leaderID` int unsigned NOT NULL,
  PRIMARY KEY (`idAssignment`),
  KEY `fk_Astronaut` (`idAstronaut`),
  KEY `fk_Rocket_Assign` (`idRocket`),
  CONSTRAINT `fk_Astronaut` FOREIGN KEY (`idAstronaut`) REFERENCES `astronaut` (`idAstronaut`),
  CONSTRAINT `fk_Rocket_Assign` FOREIGN KEY (`idRocket`) REFERENCES `rocket` (`idRocket`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `assign`
--

LOCK TABLES `assign` WRITE;
/*!40000 ALTER TABLE `assign` DISABLE KEYS */;
INSERT INTO `assign` VALUES (1,1,1,'2027-12-10',1),(2,4,1,'2027-12-10',1),(3,7,1,'2027-12-10',1),(4,5,2,'2028-08-03',8),(5,8,2,'2028-08-03',8),(6,3,5,'2030-05-10',3),(7,10,6,'2059-04-22',9),(8,9,6,'2059-04-22',9),(9,11,6,'2059-04-22',9),(10,4,4,'2026-10-01',5),(11,5,4,'2026-10-01',5);
/*!40000 ALTER TABLE `assign` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `astronaut`
--

DROP TABLE IF EXISTS `astronaut`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `astronaut` (
  `idAstronaut` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(70) NOT NULL,
  `nationality` enum('American','Russian','Japanese','Chinese','German','Canadian','French','Italian') NOT NULL,
  `onActive` tinyint(1) DEFAULT '1',
  `training_complete` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`idAstronaut`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `astronaut`
--

LOCK TABLES `astronaut` WRITE;
/*!40000 ALTER TABLE `astronaut` DISABLE KEYS */;
INSERT INTO `astronaut` VALUES (1,'James R','American',1,1),(2,'Jessie R','American',1,1),(3,'Chris','American',1,1),(4,'Dimitri','Russian',1,1),(5,'Shinichi','Japanese',1,1),(6,'Ran Mouri','Japanese',1,0),(7,'Fa Mulán','Chinese',0,1),(8,'Edward Elric','German',1,1),(9,'Simón','Japanese',1,1),(10,'Yomako Ritona','Japanese',1,1),(11,'Leeron','Japanese',1,1);
/*!40000 ALTER TABLE `astronaut` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `celestialbody`
--

DROP TABLE IF EXISTS `celestialbody`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `celestialbody` (
  `celestialBodyName` varchar(80) NOT NULL,
  `mass` int DEFAULT NULL,
  `radius` int DEFAULT NULL,
  `category` enum('Dwarf_planet','Giant_planet','Terrestrial_planet','Gas_planet','Asteroid','Star','Satellite','Not_specified') DEFAULT 'Not_specified',
  `orbit` enum('GEO','LEO','PO','SSO','MEO','HEO','GTO','L_points','Heliocentric','Not_specified') DEFAULT 'Not_specified',
  `celestialbodycol` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`celestialBodyName`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `celestialbody`
--

LOCK TABLES `celestialbody` WRITE;
/*!40000 ALTER TABLE `celestialbody` DISABLE KEYS */;
INSERT INTO `celestialbody` VALUES ('Earth',5972,6371,'Terrestrial_planet','Heliocentric',NULL),('International Space Station',NULL,NULL,'Satellite','LEO',NULL),('Jupiter',1898125,69886,'Gas_planet','Heliocentric',NULL),('Mars',641,3389,'Terrestrial_planet','Heliocentric',NULL),('Mercury',330,2439,'Terrestrial_planet','Heliocentric',NULL),('Moon',73,1737,'Satellite','GEO',NULL),('Neptune',102409,24622,'Terrestrial_planet','Heliocentric',NULL),('Phobos',NULL,NULL,'Satellite','GEO',NULL),('Pluto',13,1188,'Dwarf_planet','Heliocentric',NULL),('Saturn',568317,58232,'Terrestrial_planet','Heliocentric',NULL),('Sun',1988475000,695700,'Star','Not_specified',NULL),('Uranus',86809,25362,'Terrestrial_planet','Heliocentric',NULL),('Venus',4867,6051,'Terrestrial_planet','Heliocentric',NULL);
/*!40000 ALTER TABLE `celestialbody` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `project`
--

DROP TABLE IF EXISTS `project`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `project` (
  `idProject` int unsigned NOT NULL AUTO_INCREMENT,
  `objective` varchar(100) DEFAULT NULL,
  `office` enum('CIEES','Greifswalder','Andoya','Plesetsk','White_Sands','Poker_Flat','Churchill','Nellis','Vandenberg') DEFAULT NULL,
  `celestialBodyName` varchar(80) NOT NULL,
  PRIMARY KEY (`idProject`),
  KEY `fk_CelestialBody` (`celestialBodyName`),
  CONSTRAINT `fk_CelestialBody` FOREIGN KEY (`celestialBodyName`) REFERENCES `celestialbody` (`celestialBodyName`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `project`
--

LOCK TABLES `project` WRITE;
/*!40000 ALTER TABLE `project` DISABLE KEYS */;
INSERT INTO `project` VALUES (1,'Put a shield near Mars orbit, with the purpose of protecting it to Solar radiation','CIEES','Mars'),(2,'Take Phobos to Earth','Plesetsk','Phobos'),(3,'Make a Dyson Sphere: create mirrors and place them pointing to the Sun to collect it\'s energy','Poker_Flat','Sun'),(4,'Terraform Mars: first smelting C02 polar caps','Nellis','Mars'),(5,'Investigate Uranus atmosphere and take pictures','White_Sands','Uranus');
/*!40000 ALTER TABLE `project` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rocket`
--

DROP TABLE IF EXISTS `rocket`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rocket` (
  `idRocket` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(70) NOT NULL,
  `fuelTank` int DEFAULT '0',
  `moduleList` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`idRocket`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rocket`
--

LOCK TABLES `rocket` WRITE;
/*!40000 ALTER TABLE `rocket` DISABLE KEYS */;
INSERT INTO `rocket` VALUES (1,'Apollo 17',8000,'GPS, Navegation, AutoLanding, Coupling-help'),(2,'SerpisX',10000,'AutoLanding, Coupling-help, Solar panels'),(3,'Persefone 1',6000,'Reaction control, AutoLanding, Coupling-help'),(4,'Hermes III',0,'AutoLanding, Propulsion adjust'),(5,'Dart 2',7000,'Reaction control'),(6,'Gurren Ark',20000,'Mining drill, Oxygen recycler, Solar panels'),(7,'Bennu',2000,'Asteroid Catching');
/*!40000 ALTER TABLE `rocket` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `takeoff`
--

DROP TABLE IF EXISTS `takeoff`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `takeoff` (
  `idTakeOff` int unsigned NOT NULL AUTO_INCREMENT,
  `idProject` int unsigned NOT NULL,
  `idRocket` int unsigned NOT NULL,
  `takeOffDate` date NOT NULL,
  `returnDate` date DEFAULT NULL,
  PRIMARY KEY (`idTakeOff`),
  KEY `fk_Project` (`idProject`),
  KEY `fk_Rocket_Take_Off` (`idRocket`),
  CONSTRAINT `fk_Project` FOREIGN KEY (`idProject`) REFERENCES `project` (`idProject`),
  CONSTRAINT `fk_Rocket_Take_Off` FOREIGN KEY (`idRocket`) REFERENCES `rocket` (`idRocket`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `takeoff`
--

LOCK TABLES `takeoff` WRITE;
/*!40000 ALTER TABLE `takeoff` DISABLE KEYS */;
INSERT INTO `takeoff` VALUES (1,3,6,'2059-04-22',NULL),(2,1,1,'2027-12-10',NULL),(3,2,2,'2028-08-03',NULL),(4,5,4,'2026-10-01',NULL);
/*!40000 ALTER TABLE `takeoff` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `idUser` int NOT NULL AUTO_INCREMENT,
  `username` varchar(60) NOT NULL,
  `password` varchar(65) NOT NULL,
  PRIMARY KEY (`idUser`),
  UNIQUE KEY `idUser_UNIQUE` (`idUser`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'Angel','360d7ed256f4a11f8e19d9c8881997550196116f12862cca89547401ca194d6a');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-08 21:07:25
