CREATE TABLE IF NOT EXISTS student (
    stdid INT PRIMARY KEY,
    stdname VARCHAR(40) NOT NULL,
    stdmobileno BIGINT UNIQUE,
    stdemailid VARCHAR(50) UNIQUE,
    stdm1marks INT CHECK (stdm1marks >= 0),
    stdm2marks INT,
    stdm3marks INT,
    stdtotalmarks INT,
    stdpercentage DOUBLE,
    stdgrade VARCHAR(1) DEFAULT 'F'
);
