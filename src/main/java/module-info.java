module lk.auction_system {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.desktop;


    opens lk.auction_system to javafx.fxml;
    exports lk.auction_system;
}