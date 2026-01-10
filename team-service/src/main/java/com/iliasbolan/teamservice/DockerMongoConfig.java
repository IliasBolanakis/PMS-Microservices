package com.iliasbolan.teamservice;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;

/**
 * MongoDB configuration class specifically designed for the Docker container environment.
 * <p>
 * This class extends {@link AbstractMongoClientConfiguration} to programmatically define
 * the connection details to the MongoDB instance. It overrides the default behavior to ensure
 * the application connects to the Docker service name ('pms-mongo') rather than 'localhost'.
 * </p>
 */
@Configuration
public class DockerMongoConfig extends AbstractMongoClientConfiguration {

    /**
     * Specifies the name of the database to use.
     *
     * @return The database name, "team_db".
     */
    @Override
    protected String getDatabaseName() {
        return "team_db";
    }

    /**
     * Creates and configures the MongoDB client bean.
     * <p>
     * This method explicitly defines the connection string as "mongodb://pms-mongo:27017".
     * By using the Docker service name "pms-mongo", we ensure that the Task Service container
     * can successfully resolve and connect to the MongoDB container within the Docker network.
     * </p>
     *
     * @return A {@link MongoClient} instance connected to the Dockerized MongoDB.
     */
    @Override
    @Bean
    public MongoClient mongoClient() {
        // FORCE the connection string here. No "localhost" allowed!
        return MongoClients.create("mongodb://pms-mongo:27017");
    }
}