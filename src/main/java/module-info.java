module org.example.snbiblio {
    requires org.kordamp.bootstrapfx.core;
    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.persistence;
    requires jbcrypt;
    requires javafx.graphics;
    requires org.hibernate.orm.core;
    requires java.sql;

    // Déclarer l'utilisation du service JPA pour découvrir Hibernate
//    uses jakarta.persistence.spi.PersistenceProvider;

    // Ouvrir le package principal à JavaFX et JPA pour accès réflexif
    opens org.example.snbiblio to javafx.fxml, org.hibernate.orm.core, jakarta.persistence;
    exports org.example.snbiblio;

    opens org.example.snbiblio.controller to javafx.fxml;
    exports org.example.snbiblio.controller;

    opens org.example.snbiblio.model to org.hibernate.orm.core, jakarta.persistence;
}