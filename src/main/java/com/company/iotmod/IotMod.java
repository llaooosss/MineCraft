package com.company.iotmod;

import com.company.iotmod.Config;
import com.company.iotmod.proto.MessagesProto;
import com.company.iotmod.repository.MessageRepository;
import com.company.iotmod.db.JdbcMessageRepository;
import com.company.iotmod.db.config.DbConfig;
import com.company.iotmod.util.HibernateUtil;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class IotMod implements ModInitializer {
    public static final String MODID = "iotmod";
    public static final ResourceLocation MSG_ID = ResourceLocation.fromNamespaceAndPath(MODID, "msg");

    public static final class MsgPayload implements CustomPacketPayload {
        private final byte[] data;

        public static final Type<MsgPayload> TYPE = new Type<>(MSG_ID);
        public static final StreamCodec<FriendlyByteBuf, MsgPayload> STREAM_CODEC =
                CustomPacketPayload.codec(MsgPayload::write, MsgPayload::new);

        public MsgPayload(byte[] data) {
            this.data = data;
        }

        private MsgPayload(FriendlyByteBuf buf) {
            this.data = buf.readByteArray();
        }

        public byte[] data() {
            return data;
        }

        private void write(FriendlyByteBuf buf) {
            buf.writeByteArray(data);
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private static final Logger LOG = LoggerFactory.getLogger("IOTMOD");

    @Override
    public void onInitialize() {
        LOG.info("IOT Proto Mod initializing");

        PayloadTypeRegistry.playC2S().register(MsgPayload.TYPE, MsgPayload.STREAM_CODEC);

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            if (Config.getBool("flyway.enabled")) {
                try {
                    Flyway.configure()
                            .dataSource(Config.get("db.url"), Config.get("db.user"), Config.get("db.password"))
                            .locations("classpath:db/migration")
                            .baselineOnMigrate(true)
                            .load()
                            .migrate();
                    LOG.info("Flyway migrations applied");
                } catch (Exception e) {
                    LOG.error("Flyway migration failed", e);
                }
            }

            try {
                HibernateUtil.start();
                LOG.info("Hibernate started");
            } catch (Exception e) {
                LOG.error("Hibernate start failed", e);
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            try {
                HibernateUtil.stop();
            } catch (Exception ignored) {}

            try {
                DbConfig.close();
            } catch (Exception ignored) {}
        });

        ServerPlayNetworking.registerGlobalReceiver(MsgPayload.TYPE, (payload, context) -> {
            var player = context.player();
            context.server().execute(() -> handleIncoming(payload, player.getUUID()));
        });
    }

    /**
     * Серверная логика: парсинг protobuf, валидация и сохранение
     */
    private static void handleIncoming(MsgPayload payload, UUID playerUuid) {
        try {
            var proto = MessagesProto.Message.parseFrom(payload.data());
            var text = sanitize(proto.getText());

            if (text.isEmpty()) {
                LOG.debug("Skip empty message from {}", playerUuid);
                return;
            }

            if (Config.getBool("storage.useJdbc")) {
                Long id = JdbcMessageRepository.save(playerUuid, text);
                LOG.info("Saved via Jdbi id={} from {}: {}", id, playerUuid, text);
            } else {
                MessageRepository.save(playerUuid, text);
                LOG.info("Saved via JPA from {}: {}", playerUuid, text);
            }
        } catch (Exception e) {
            LOG.error("Failed to handle payload from {}", playerUuid, e);
        }
    }

    private static String sanitize(String s) {
        if (s == null) return "";
        s = s.trim();
        return (s.length() > 256) ? s.substring(0, 256) : s;
    }
}