package lk.auction_system;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class ActionController implements Initializable {
    public static ServerSocket serverSocket;
    @FXML
    private TextField itemName;
    @FXML
    private TextField itemAmount;
    @FXML
    private TextArea textArea;
    String currentUserName;
    String itemNameText;
    String itemAmountText;
    private boolean auctionClosed = false;
    private double highestBid;
    private final List<Socket> bidders = new ArrayList<>();
    private double currentBid;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(6000);
                while (true) {
                    Socket socket = serverSocket.accept();
                    bidders.add(socket);
                    new Thread(() -> handleClients(socket)).start();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void handleClients(Socket socket) {
        try {
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            while (true) {
                if (auctionClosed) {
                    break;
                }
                double bid = Double.parseDouble(dis.readUTF());
                String userName = dis.readUTF();
                currentUserName = userName;
                if (bid > currentBid) {
                    currentBid = bid;
                    highestBid = bid;
                    Platform.runLater(() -> textArea.appendText(userName+"Bid Accepted : " + bid + "\n"));
                    for (Socket bidder : bidders) {
                        try {
                            DataOutputStream dos = new DataOutputStream(bidder.getOutputStream());
                            dos.writeUTF(itemNameText);
                            dos.writeDouble(currentBid);
                            dos.flush();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                } else {
                    Platform.runLater(() -> textArea.appendText(userName+"Bid Rejected : " + bid + "\n"));
                    DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
                    dos.writeUTF("Bid is Rejected");
                    dos.flush();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void startBid() {
        itemNameText = itemName.getText();
        itemAmountText = itemAmount.getText();
        highestBid = currentBid;
        currentBid = Double.parseDouble(itemAmountText);
        for (Socket bidder : bidders) {
            try {
                DataOutputStream dos = new DataOutputStream(bidder.getOutputStream());
                dos.writeUTF(itemNameText);
                dos.writeDouble(currentBid);
                dos.flush();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        Platform.runLater(() ->
                textArea.appendText("Auction Start now : " + itemNameText + " - " + currentBid + "\n")
        );
    }
    @FXML
    private void closeAuction() {
        auctionClosed = true;
        Platform.runLater(() ->
                textArea.appendText("[action closed]" + "Winner: "+" "+currentUserName + highestBid + "\n"));

        for (Socket bidder : bidders) {
            try {
                DataOutputStream dos = new DataOutputStream(bidder.getOutputStream());
                dos.writeUTF("action is close now");
                dos.writeDouble(highestBid);
                dos.flush();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}