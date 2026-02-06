module lab03.barber.system {
    requires transitive java.sql;
    requires static lombok;
    requires org.xerial.sqlitejdbc;

    exports ovh.ramus;
    exports ovh.ramus.models;
    exports ovh.ramus.dao;
    exports ovh.ramus.dao_imp.sqlite;
    exports ovh.ramus.services;
    exports ovh.ramus.apps;
    exports ovh.ramus.utils;
    exports ovh.ramus.database;
    exports ovh.ramus.exceptions;
    
    // Open packages for reflection (needed for JDBC and runtime access)
    opens ovh.ramus.models;
    opens ovh.ramus.dao_imp.sqlite;
}
