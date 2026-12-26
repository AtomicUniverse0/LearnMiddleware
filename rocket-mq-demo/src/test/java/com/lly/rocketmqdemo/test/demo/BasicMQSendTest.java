package com.lly.rocketmqdemo.test.demo;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.apis.ClientConfiguration;
import org.apache.rocketmq.client.apis.ClientException;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.message.Message;
import org.apache.rocketmq.client.apis.producer.Producer;
import org.apache.rocketmq.client.apis.producer.SendReceipt;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@SpringBootTest
public class BasicMQSendTest {
    public static final String EndPoint = "127.0.0.1:8081";
    public static final String testTopic = "testTopic";

    @Test
    public void basicSendTest() throws ClientException, IOException {
        // 新建消息发送者，使用gRPC
        // ClientServiceProvider 只是一个接口
        ClientServiceProvider provider = ClientServiceProvider.loadService();
        ClientConfiguration clientConfiguration = ClientConfiguration.newBuilder()
                .setEndpoints(EndPoint)
                .enableSsl(false)
                .build();

        try(Producer producer = provider.newProducerBuilder()
                .setTopics(testTopic)
                .setClientConfiguration(clientConfiguration)
                .build()
        ){
            Message msg = provider.newMessageBuilder()
                    .setTopic(testTopic)
                    .setKeys("order-1001") // 业务索引 Key
                    .setTag("create") // 消息标签，用于消费端过滤
                    .setBody("Hello rocketmq 5.5!".getBytes(StandardCharsets.UTF_8))
                    .build();

            SendReceipt sendReceipt = producer.send(msg);
            log.info("发送成功: {}", sendReceipt);
        }

        // 构造消息，进行发送

        // 停止消费。
    }
}
