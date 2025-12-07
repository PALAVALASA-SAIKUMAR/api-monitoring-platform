package com.leap.collector

import com.mongodb.client.MongoClient
import com.mongodb.client.MongoClients
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.mongodb.MongoTransactionManager
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory

@Configuration
class MongoConfig(

    @Value("\${collector.mongodb.logs.uri}")
    private val logsUri: String,

    @Value("\${collector.mongodb.logs.database:logsdb}")
    private val logsDb: String,

    @Value("\${collector.mongodb.metadata.uri}")
    private val metadataUri: String,

    @Value("\${collector.mongodb.metadata.database:metadb}")
    private val metadataDb: String
) {

    @Bean
    fun logsMongoClient(): MongoClient = MongoClients.create(logsUri)

    @Bean
    fun logsMongoTemplate(): MongoTemplate =
        MongoTemplate(logsMongoClient(), logsDb)

    @Bean
    fun logsTransactionManager(): MongoTransactionManager =
        MongoTransactionManager(SimpleMongoClientDatabaseFactory(logsUri))

    @Bean
    fun metadataMongoClient(): MongoClient = MongoClients.create(metadataUri)

    @Bean
    fun metadataMongoTemplate(): MongoTemplate =
        MongoTemplate(metadataMongoClient(), metadataDb)

    @Bean
    fun metadataTransactionManager(): MongoTransactionManager =
        MongoTransactionManager(SimpleMongoClientDatabaseFactory(metadataUri))
}
