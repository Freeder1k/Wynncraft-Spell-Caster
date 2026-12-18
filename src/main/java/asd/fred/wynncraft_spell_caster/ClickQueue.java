package asd.fred.wynncraft_spell_caster;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;

import java.util.Collection;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class ClickQueue {
    private static final AtomicBoolean running = new AtomicBoolean(true);
    private static final BlockingQueue<Boolean> queue = new LinkedBlockingQueue<>(); // 0 = left click, 1 = right click

    public ClickQueue(Minecraft client) {
        Thread click_thread = new Thread(new ClickExecutor(client));
        click_thread.setDaemon(true);
        click_thread.start();
    }

    public int size() {
        return queue.size();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public int time_remaining() {
        Minecraft client = Minecraft.getInstance();

        int time = 0;
        for (boolean click : queue.stream().toList()) {
            if (click ^ Utils.isArcher(client)) {
                time += WynncraftSpellCasterClient.config_data.right_interval_ms;
            } else {
                time += WynncraftSpellCasterClient.config_data.left_interval_ms;
            }
        }
        return time;
    }

    public void add_clicks(Collection<Boolean> clicks) {
        queue.addAll(clicks);
    }

    public void stop() {
        running.set(false);
    }


    private static class ClickExecutor implements Runnable {
        private final Minecraft client;

        public ClickExecutor(Minecraft client) {
            this.client = client;
        }

        private void sendPacket(Packet<?> packet) {
            ClientPacketListener network_handler = client.getConnection();
            if (network_handler == null)
                WynncraftSpellCasterClient.logger.error("network handler is null");
            else
                network_handler.send(packet);
        }

        private void sendAttackPacket() {
            sendPacket(ServerboundPunchPacket.INSTANCE);
        }

        private void sendUsePacket() {
            sendPacket(new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, 0, client.player.getYRot(), client.player.getXRot()));
        }

        private void execute_next_click(boolean next_click) throws InterruptedException {
            if (client.player != null) {
                if (next_click ^ Utils.isArcher(client)) {
                    sendUsePacket();
                    Thread.sleep(WynncraftSpellCasterClient.config_data.right_interval_ms);
                } else {
                    sendAttackPacket();
                    Thread.sleep(WynncraftSpellCasterClient.config_data.left_interval_ms);
                }
            }
        }

        public void run() {
            while (running.get()) {
                try {
                    execute_next_click(queue.take());
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
