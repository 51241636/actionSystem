package lk.auction_system;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.net.URL;
import java.util.ResourceBundle;

public class BidderController implements Initializable {

    Socket socket;
    DataInputStream dataInputStream;

    @FXML
    private Label itemName;

    @FXML
    private Label bidAmount;

    @FXML
    private TextField bidAmountClient;

    @FXML
    private TextArea txtArea;
    @FXML
    private TextField userName;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        try {
            socket = new Socket("127.0.0.1", 6000);
            dataInputStream = new DataInputStream(socket.getInputStream());
            new Thread(() -> {
                while (true) {
                    try {
                        String msg = dataInputStream.readUTF();
                        if ("REJECTED".equalsIgnoreCase(msg)) {
                            Platform.runLater(() ->
                                    txtArea.appendText("Bid Rejected\n"));

                        } else {
                            double currentBid = dataInputStream.readDouble();
                            Platform.runLater(() -> {
                                itemName.setText(msg);
                                bidAmount.setText(
                                        String.valueOf(currentBid));
                                txtArea.appendText(
                                        "Current Bid : " + currentBid + "\n"
                                );
                            });
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        break;
                    }
                }

            }).start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void bidBtn() {
        String txtUserName = userName.getText();
        String amountClient = bidAmountClient.getText();
        try {
            DataOutputStream dataOutputStream = new DataOutputStream(socket.getOutputStream());
            dataOutputStream.writeUTF(amountClient);
            dataOutputStream.writeUTF(txtUserName);
            dataOutputStream.flush();
            bidAmountClient.clear();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}