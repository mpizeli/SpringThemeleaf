-- Run this to completely reset the database
USE videoclub;
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS movies;
DROP TABLE IF EXISTS directors;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;
