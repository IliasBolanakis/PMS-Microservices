package com.iliasbolan.taskservice;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;

@Configuration
public class DockerMongoConfig extends AbstractMongoClientConfiguration {

    @Override
    protected String getDatabaseName() {
        return "task_db";
    }

    @Override
    @Bean
    public MongoClient mongoClient() {
        // We FORCE the connection string here. No "localhost" allowed!
        return MongoClients.create("mongodb://pms-mongo:27017");
    }
}