package com.tto.backend.listeners;

import lombok.extern.log4j.Log4j2;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.TopicPartition;
import org.springframework.stereotype.Component;

@Log4j2
@Component
public class StrConsumerListener {

    //Con esto escucho todas las particiones
    @KafkaListener(groupId = "group-2", topics = "str-topic", containerFactory = "validMessageContainerFactory")
    public void listener1(String message){
        log.info("LISTENER 1 ::: Recibiendo un mensaje {}", message );

    }

    //Con esto escucho una particion en especifico
    @KafkaListener(groupId = "group-1",
            topicPartitions = @TopicPartition(topic = "str-topic", partitions = {"0"})
            , containerFactory = "validMessageContainerFactory")
    public void listener2(String message){
        log.info("LISTENER 2 ::: Recibiendo un mensaje {}", message );

    }

    @KafkaListener(groupId = "group-1",
            topicPartitions = @TopicPartition(topic = "str-topic", partitions = {"1"})
            , containerFactory = "validMessageContainerFactory")
    public void listener3(String message){
        log.info("LISTENER 3 ::: Recibiendo un mensaje {}", message );

    }

}
