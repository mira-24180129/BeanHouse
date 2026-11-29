IF DB_ID(N'BeanHouseCoursework') IS NULL
    CREATE DATABASE BeanHouseCoursework;
GO
USE BeanHouseCoursework;
GO
IF OBJECT_ID(N'dbo.MenuItem', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.MenuItem (
        id INT IDENTITY PRIMARY KEY,
        name NVARCHAR(80) NOT NULL,
        category NVARCHAR(20) NOT NULL,
        price DECIMAL(8,2) NOT NULL CHECK (price > 0)
    );
END;
GO
