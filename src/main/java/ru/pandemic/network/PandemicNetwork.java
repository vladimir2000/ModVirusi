package ru.pandemic.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.Identifier;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.SimpleChannel;
import ru.pandemic.PandemicMod;
import ru.pandemic.client.ClientLook;

/** Сеть мода: сервер сообщает клиентам, как выглядит больной игрок. */
public final class PandemicNetwork {
    private PandemicNetwork() {}

    public record LookPacket(int entityId, int[] looks) {
        static void encode(LookPacket m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.entityId);
            buf.writeVarInt(m.looks.length);
            for (int l : m.looks) buf.writeInt(l);
        }

        static LookPacket decode(FriendlyByteBuf buf) {
            int id = buf.readVarInt();
            int n = Math.min(buf.readVarInt(), 16);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = buf.readInt();
            return new LookPacket(id, a);
        }

        static void handle(LookPacket m, CustomPayloadEvent.Context ctx) {
            ClientLook.put(m.entityId, m.looks);
            ctx.setPacketHandled(true);
        }
    }

    public static final SimpleChannel CHANNEL = ChannelBuilder
            .named(Identifier.fromNamespaceAndPath(PandemicMod.MODID, "main"))
            .networkProtocolVersion(2)
            .optional()
            .simpleChannel()
            .messageBuilder(LookPacket.class)
            .direction(PacketFlow.CLIENTBOUND)
            .encoder(LookPacket::encode)
            .decoder(LookPacket::decode)
            .consumerMainThread(LookPacket::handle)
            .add();

    public static void init() {
        // загрузка класса регистрирует канал
    }
}
