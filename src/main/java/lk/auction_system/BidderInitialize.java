package lk.auction_system;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class BidderInitialize extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        for(int i=0; i<2; i++){
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("bidder_view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 600, 400);
            Stage stage1=new Stage();
            stage1.setTitle("Client!"+ (i+1));
            stage1.setScene(scene);
            stage1.show();
        }

    }
}
