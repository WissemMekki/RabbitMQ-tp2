package tp2;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import com.rabbitmq.client.MessageProperties;

import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class BO1Publisher {

    private static final String EXCHANGE     = "sales_exchange";
    private static final String ROUTING_KEY  = "east";
    private static final String QUEUE        = "east_queue";

    private static final String DB_URL  = "jdbc:mysql://localhost:3306/bo1_db?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "motdepasse0";

    public static void main(String[] args) throws Exception {

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");

        try (Connection conn = factory.newConnection();
             Channel channel  = conn.createChannel()) {

            // declare a direct exchange
            channel.exchangeDeclare(EXCHANGE, "direct", true);

            // declare the queue and bind it to the exchange with routing key "east"
            channel.queueDeclare(QUEUE, true, false, false, null);
            channel.queueBind(QUEUE, EXCHANGE, ROUTING_KEY);

            // read all sales rows from bo1_db
            try (java.sql.Connection db = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 Statement stmt         = db.createStatement();
                 ResultSet rs           = stmt.executeQuery("SELECT * FROM product_sales")) {

                int count = 0;
                while (rs.next()) {
                    SalesRecord record = new SalesRecord(
                        rs.getString("sale_date"),
                        rs.getString("product"),
                        rs.getInt("qty"),
                        rs.getDouble("cost"),
                        rs.getDouble("amt"),
                        rs.getDouble("tax"),
                        rs.getDouble("total")
                    );

                    String message = record.toMessage();
                    channel.basicPublish(EXCHANGE, ROUTING_KEY, MessageProperties.PERSISTENT_TEXT_PLAIN, message.getBytes());
                    System.out.println("[BO1 Publisher] Sent -> " + message);
                    count++;
                }
                System.out.println("[BO1 Publisher] Done. " + count + " records published to exchange '"
                    + EXCHANGE + "' with routing key '" + ROUTING_KEY + "'");
            }
        } finally {
            // stops the MySQL background cleanup thread so the JVM exits cleanly
            AbandonedConnectionCleanupThread.checkedShutdown();
        }
    }
}

//  mvn exec:java "-Dexec.mainClass=tp2.BO1Publisher"