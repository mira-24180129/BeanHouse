# Bean House Coffee menu manager

## Run your first window

Install a JDK (17 or newer) and the Extension Pack for Java in VS Code. Extract the ZIP. Open the BeanHouse folder in VS Code, open src/BeanHouse.java, then click Run above main. Leave BEAN_DB_URL unset for demo mode. Two sample items appear.

In Windows PowerShell, you can also launch from the extracted BeanHouse folder:

    javac -d out src/*.java
    java -cp out BeanHouse

Try adding Latte, Coffee, 3.20. Select its row, click Delete selected, then confirm. Try entering a negative price to see the validation. Demo mode resets when you close the window.

## Connect your own SQL Server (Task UI 6)

1. In SQL Server Management Studio, connect to your SQL Server instance and execute setup.sql. It creates BeanHouseCoursework and dbo.MenuItem. Use a login with SELECT, INSERT and DELETE rights on this table.
2. Download the Microsoft JDBC Driver for SQL Server as described in Task UI 6. Put one compatible mssql-jdbc-...jre11.jar in lib (for JDK 17+). The JDBC driver is a separate download.
3. Enable TCP/IP for your instance and check its actual listening port in SQL Server Configuration Manager. Restart the SQL Server service if you changed its configuration. Substitute your host and port below. The certificate setting shown is for a local classroom instance.
4. From the BeanHouse folder, run these PowerShell commands using your own SQL login. Enter the password at the hidden prompt.

    $env:BEAN_DB_URL = 'jdbc:sqlserver://localhost:1433;databaseName=BeanHouseCoursework;encrypt=true;trustServerCertificate=true;loginTimeout=5'
    $env:BEAN_DB_USER = Read-Host 'SQL username'
    $env:BEAN_DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'SQL password' -AsSecureString)).Password
    javac -d out src/*.java
    java -cp "out;lib/*" BeanHouse

The SQL menu starts empty on a new database. Add a product, close the app, then launch again from the same PowerShell window to check persistence. To switch back to demo mode, close the app and remove the settings:

    Remove-Item Env:BEAN_DB_URL, Env:BEAN_DB_USER, Env:BEAN_DB_PASSWORD

## Understand and adapt the project

Start with addItem() in BeanHouse.java. The Add item button calls it through an ActionListener. It reads the fields, validates the name and price, and sends the values to the store. The table reloads from the store after the operation.

MenuStore.java contains the Product record and the two implementations of the same three operations. DemoStore uses a list. SqlStore uses JDBC and passes input through PreparedStatement parameters. The database generates the ID so two products can have the same name and still be selected independently.

First change to make yourself: add "Cold drinks" to the category list in BeanHouse.java. Restart the app, add an iced tea, and check the category in the table. Trace the value from category.getSelectedItem() to the second parameter of the INSERT.

Task UI 2 introduces event handling, Tasks UI 3 and 4 introduce Swing and tables, and Tasks UI 5 and 6 cover JDBC and database-backed actions.
