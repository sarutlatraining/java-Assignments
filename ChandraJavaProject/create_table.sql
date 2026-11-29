CREATE DATABASE IF NOT EXISTS thirdbatchdb;
USE thirdbatchdb;

CREATE TABLE IF NOT EXISTS sms_student (
    stdid INT PRIMARY KEY,
    stdname VARCHAR(40) NOT NULL,
    stdmobileno BIGINT UNIQUE,
    stdemailid VARCHAR(50) UNIQUE,
    stdcourse VARCHAR(40),
    stdm1marks INT CHECK (stdm1marks BETWEEN 0 AND 100),
    stdm2marks INT CHECK (stdm2marks BETWEEN 0 AND 100),
    stdm3marks INT CHECK (stdm3marks BETWEEN 0 AND 100),
    stdtotalmarks INT,
    stdpercentage DOUBLE,
    stdgrade VARCHAR(2) DEFAULT 'F',
    stdjoindate DATE
);
