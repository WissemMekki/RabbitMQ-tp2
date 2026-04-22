package tp2;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import com.rabbitmq.client.MessageProperties;

import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class BO2Publisher {

    private static final String EXCHANGE     = "sales_exchange";
    private static final String ROUTING_KEY  = "west";
    private static final String QUEUE        = "west_queue";

    private static final String DB_URL  = "jdbc:mysql://localhost:3306/bo2_db?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "motdepasse0";

    public static void main(String[] args) throws Exception {

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");

        try (Connection conn = factory.newConnection();
             Channel channel  = conn.createChannel()) {

            channel.exchangeDeclare(EXCHANGE, "direct", true);

            channel.queueDeclare(QUEUE, true, false, false, null);
            channel.queueBind(QUEUE, EXCHANGE, ROUTING_KEY);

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
                    System.out.println("[BO2 Publisher] Sent -> " + message);
                    count++;
                }
                System.out.println("[BO2 Publisher] Done. " + count + " records published to exchange '"
                    + EXCHANGE + "' with routing key '" + ROUTING_KEY + "'");
            }
        } finally {
            AbandonedConnectionCleanupThread.checkedShutdown();
        }
    }
}

//  mvn exec:java "-Dexec.mainClass=tp2.BO2Publisher"