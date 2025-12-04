package com.leap.apm.collector.config

import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import com.mongodb.client.MongoClients
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.data.mongodb.MongoDatabaseFactory
import org.springframework.data.mongodb.MongoTransactionManager
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory

/**
 * We keep log storage (high volume) separate from metadata/alerts to isolate workloads and scale independently.
 */
@Configuration
class MongoConfig {

    @Bean
    @ConfigurationProperties("mongo.primary")
    fun primaryProps() = MongoProps()

    @Bean
    @ConfigurationProperties("mongo.secondary")
    fun secondaryProps() = MongoProps()

    @Bean
    @Primary
    fun primaryMongoTemplate(@Qualifier("primaryFactory") factory: MongoDatabaseFactory): MongoTemplate = MongoTemplate(factory)

    @Bean("secondaryTemplate")
    fun secondaryMongoTemplate(@Qualifier("secondaryFactory") factory: MongoDatabaseFactory): MongoTemplate = MongoTemplate(factory)

    @Bean("primaryFactory")
    @Primary
    fun primaryFactory(primaryProps: MongoProps): MongoDatabaseFactory = buildFactory(primaryProps)

    @Bean("secondaryFactory")
    fun secondaryFactory(secondaryProps: MongoProps): MongoDatabaseFactory = buildFactory(secondaryProps)

    @Bean
    fun secondaryTxManager(@Qualifier("secondaryFactory") factory: MongoDatabaseFactory): MongoTransactionManager = MongoTransactionManager(factory)

    private fun buildFactory(props: MongoProps): MongoDatabaseFactory {
        val connectionString = ConnectionString(props.uri)
        val settings = MongoClientSettings.builder()
            .applyConnectionString(connectionString)
            .applyToConnectionPoolSettings { builder -> builder.maxSize(props.maxPoolSize) }
            .build()
        val client = MongoClients.create(settings)
        val database = connectionString.database
            ?: throw IllegalArgumentException("Mongo URI must contain database name: ${props.uri}")
        return SimpleMongoClientDatabaseFactory(client, database)
    }
}

data class MongoProps(
    var uri: String = "mongodb://localhost:27017/api-observability",
    var maxPoolSize: Int = 50
)
