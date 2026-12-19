package dev.arix.client.util;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;

/**
 * Polls mouse buttons directly through GLFW. Used for CPS counting and for the GUI,
 * so the screens do not depend on Screen mouse-callback signatures that change between versions.
 */
public final class Input {
    private static final boolean[] prev = new boolean[3], now = new boolean[3];
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();

    private Input() {}

    public static void poll() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getWindow() == null) return;
        long handle = mc.getWindow().getHandle();
        for (int i = 0; i < 3; i++) {
            prev[i] = now[i];
            now[i] = GLFW.glfwGetMouseButton(handle, i) == GLFW.GLFW_PRESS;
            if (now[i] && !prev[i]) {
                if (i == 0) LEFT.addLast(System.currentTimeMillis());
                else if (i == 1) RIGHT.addLast(System.currentTimeMillis());
            }
        }
    }

    public static boolean pressed(int b) { return now[b] && !prev[b]; }
    public static boolean down(int b) { return now[b]; }

    public static int cps(int b) {
        long t = System.currentTimeMillis();
        ArrayDeque<Long> q = b == 0 ? LEFT : RIGHT;
        while (!q.isEmpty() && t - q.peekFirst() > 1000) q.removeFirst();
        return q.size();
    }
}
