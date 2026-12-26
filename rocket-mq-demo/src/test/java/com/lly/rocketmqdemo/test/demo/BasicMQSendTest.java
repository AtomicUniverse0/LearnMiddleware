package com.lly.rocketmqdemo.test.demo;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.apis.ClientConfiguration;
import org.apache.rocketmq.client.apis.ClientException;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.consumer.*;
import org.apache.rocketmq.client.apis.message.Message;
import org.apache.rocketmq.client.apis.message.MessageView;
import org.apache.rocketmq.client.apis.producer.Producer;
import org.apache.rocketmq.client.apis.producer.SendReceipt;
import org.apache.rocketmq.client.java.impl.Client;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

@Slf4j
@SpringBootTest
public class BasicMQSendTest {
    public static final String EndPoint = "127.0.0.1:8181";
    public static final String testTopic = "testTopic";
    public static final String consumerGroup = "testConsumerGroup";

    @Test
    public void basicSendTest() throws ClientException, IOException {
        // 新建消息发送者，使用gRPC
        ClientConfiguration clientConfiguration = ClientConfiguration.newBuilder()
                .setEndpoints(EndPoint)
                .enableSsl(false)
                .build();

        // ClientServiceProvider 只是一个接口
        ClientServiceProvider provider = ClientServiceProvider.loadService();

        try(Producer producer = provider.newProducerBuilder()
                .setTopics(testTopic)
                .setClientConfiguration(clientConfiguration)
                .build()
        ){
            Message msg = provider.newMessageBuilder()
                    .setTopic(testTopic)
                    .setKeys("order-1001") // 业务索引 Key
                    .setTag("create") // 消息标签，用于消费端过滤
                    .setBody("Hello rocket mq 5.5!".getBytes(StandardCharsets.UTF_8))
                    .build();

            SendReceipt sendReceipt = producer.send(msg);
            log.info("发送成功: {}", sendReceipt);
        }
    }

    @Test
    public void basicConsumeTest() throws ClientException, IOException, InterruptedException {
        ClientConfiguration clientConfiguration = ClientConfiguration.newBuilder()
                .setEndpoints(EndPoint)
                .enableSsl(false)
                .build();

        FilterExpression filterExpression = new FilterExpression("*", FilterExpressionType.TAG);

        ClientServiceProvider clientServiceProvider = ClientServiceProvider.loadService();
        try(PushConsumer pushConsumer = clientServiceProvider.newPushConsumerBuilder()
                .setClientConfiguration(clientConfiguration)
                .setConsumerGroup(consumerGroup)
                .setSubscriptionExpressions(Collections.singletonMap(testTopic, filterExpression))
                .setMessageListener(new MessageListener() {
                    @Override
                    public ConsumeResult consume(MessageView messageView) {
                        log.info("消费者收到消息: {}", messageView);
                        log.info("消息内容: {}", StandardCharsets.UTF_8.decode(messageView.getBody()));
                        return ConsumeResult.SUCCESS;
                    }
                })
                .build())
        {

            log.info("消费者阻塞一段时间等待消费。。。");
            TimeUnit.SECONDS.sleep(30);
        }
    }
}
