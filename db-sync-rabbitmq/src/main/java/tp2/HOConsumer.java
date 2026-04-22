package tp2;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;

import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class HOConsumer {

    private static final String EXCHANGE   = "sales_exchange";
    private static final String QUEUE_EAST = "east_queue";
    private static final String QUEUE_WEST = "west_queue";

    private static final String DB_URL  = "jdbc:mysql://localhost:3306/ho_db?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "motdepasse0";

    private static final String INSERT_SQL =
        "INSERT INTO product_sales (sale_date, region, product, qty, cost, amt, tax, total, source_bo) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    public static void main(String[] args) throws Exception {

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");

        // connection and channel stay open — consumer runs until you stop it
        Connection conn    = factory.newConnection();
        Channel channel    = conn.createChannel();

        // declare same exchange and both queues, bind with their routing keys
        channel.exchangeDeclare(EXCHANGE, "direct", true);

        channel.queueDeclare(QUEUE_EAST, true, false, false, null);
        channel.queueBind(QUEUE_EAST, EXCHANGE, "east");

        channel.queueDeclare(QUEUE_WEST, true, false, false, null);
        channel.queueBind(QUEUE_WEST, EXCHANGE, "west");

        java.sql.Connection db = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

        // callback shared by both queues — region is determined by routing key in the envelope
        DeliverCallback onMessage = (consumerTag, delivery) -> {
            String routingKey = delivery.getEnvelope().getRoutingKey();          // "east" or "west"
            String region     = routingKey.substring(0, 1).toUpperCase()         // "East" or "West"
                              + routingKey.substring(1);
            String sourceBo   = routingKey.equals("east") ? "BO1" : "BO2";

            String body = new String(delivery.getBody(), "UTF-8");
            SalesRecord record = SalesRecord.fromMessage(body);

            try (PreparedStatement pst = db.prepareStatement(INSERT_SQL)) {
                pst.setString(1, record.getSaleDate());
                pst.setString(2, region);
                pst.setString(3, record.getProduct());
                pst.setInt   (4, record.getQty());
                pst.setDouble(5, record.getCost());
                pst.setDouble(6, record.getAmt());
                pst.setDouble(7, record.getTax());
                pst.setDouble(8, record.getTotal());
                pst.setString(9, sourceBo);
                pst.executeUpdate();

                System.out.println("[HO Consumer] Saved [" + sourceBo + " | " + region + "] " + body);
                channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
            } catch (java.sql.SQLException e) {
                throw new java.io.IOException("DB insert failed: " + e.getMessage(), e);
            }
        };

        // consume from both queues using the same callback
        channel.basicConsume(QUEUE_EAST, false, onMessage, ct -> {});
        channel.basicConsume(QUEUE_WEST, false, onMessage, ct -> {});

        System.out.println("[HO Consumer] Listening on east_queue and west_queue via '" + EXCHANGE + "'...");
        System.out.println("Press CTRL+C to stop.");
    }
}

//   mvn exec:java "-Dexec.mainClass=tp2.HOConsumer"