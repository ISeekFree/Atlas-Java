package com.iseekfree.common.sdk.mongo;

import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.mapping.MapperOptions;
import org.bson.BsonDocument;
import org.bson.BsonDocumentReader;
import org.bson.BsonDocumentWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.assertj.core.api.Assertions.assertThat;

class AtlasMorphiaConventionTests {

    @Test
    void disablesDiscriminatorsForDirectMorphiaDatastores() {
        try (MongoClient client = mongoClient()) {
            Datastore datastore = Morphia.createDatastore(client, "atlas_codec_test", MapperOptions.builder().build());
            Codec<Record> codec = datastore.getCodecRegistry().get(Record.class);

            assertThat(datastore.getMapper().getEntityModel(Record.class).useDiscriminator()).isFalse();

            Record source = new Record("record-1", "new");
            BsonDocument encoded = new BsonDocument();
            codec.encode(new BsonDocumentWriter(encoded), source,
                    EncoderContext.builder().isEncodingCollectibleDocument(true).build());
            assertThat(encoded).doesNotContainKeys("_t", "className");

            BsonDocument legacy = encoded.clone()
                    .append("_t", new org.bson.BsonString("OldRecord"))
                    .append("className", new org.bson.BsonString("legacy.Record"));
            Record decoded = codec.decode(new BsonDocumentReader(legacy), DecoderContext.builder().build());
            assertThat(decoded.id).isEqualTo("record-1");
            assertThat(decoded.value).isEqualTo("new");
        }
    }

    private static MongoClient mongoClient() {
        MongoDatabase database = (MongoDatabase) Proxy.newProxyInstance(MongoDatabase.class.getClassLoader(),
                new Class<?>[]{MongoDatabase.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "getCodecRegistry" -> MongoClientSettings.getDefaultCodecRegistry();
                    case "getName" -> "atlas_codec_test";
                    case "withCodecRegistry" -> proxy;
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        return (MongoClient) Proxy.newProxyInstance(MongoClient.class.getClassLoader(),
                new Class<?>[]{MongoClient.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "getDatabase" -> database;
                    case "appendMetadata", "close" -> null;
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    @Entity("AtlasConventionRecord")
    private static final class Record {
        @Id
        private String id;
        private String value;

        private Record() {
        }

        private Record(String id, String value) {
            this.id = id;
            this.value = value;
        }
    }
}
