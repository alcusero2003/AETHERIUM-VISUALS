package com.aetherium.visuals.client.integration;

import com.aetherium.visuals.client.AetheriumVisualsClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointException;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;

/** Optional bridge to AETHERIUM-CORE; visual features work without CORE. */
public final class AetheriumCoreLink {
    private static Object module;
    private static Class<?> moduleApi;
    private static Class<?> coreClientApi;
    private static boolean connected;

    private AetheriumCoreLink() {}

    public static void connect() {
        if (!FabricLoader.getInstance().isModLoaded("aetherium")) {
            AetheriumVisualsClient.LOGGER.info("AETHERIUM-CORE no está instalado; VISUALS funciona independiente.");
            return;
        }
        try {
            Object coreEntrypoint = FabricLoader.getInstance()
                    .getEntrypoints("client", Object.class).stream()
                    .filter(entry -> entry.getClass().getName().equals(
                            "io.aetherium.core.fabric.AetheriumFabricClient"))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No se encontró el entrypoint cliente de CORE"));
            ClassLoader loader = coreEntrypoint.getClass().getClassLoader();
            moduleApi = Class.forName("io.aetherium.api.AetheriumModule", true, loader);
            Class<?> descriptorApi = Class.forName("io.aetherium.api.ModuleDescriptor", true, loader);
            Class<?> platformApi = Class.forName("io.aetherium.api.ModulePlatform", true, loader);
            @SuppressWarnings({"rawtypes", "unchecked"})
            Object fabric = Enum.valueOf((Class<? extends Enum>) platformApi.asSubclass(Enum.class), "FABRIC");

            String version = FabricLoader.getInstance().getModContainer(AetheriumVisualsClient.MOD_ID)
                    .orElseThrow().getMetadata().getVersion().getFriendlyString();
            Constructor<?> constructor = descriptorApi.getConstructor(
                    String.class, String.class, platformApi, String.class, List.class);
            Object descriptor = constructor.newInstance(
                    "aetherium:visuals", version, fabric, "^0.4.0", List.of());
            InvocationHandler handler = (proxy, method, args) -> switch (method.getName()) {
                case "descriptor" -> descriptor;
                case "onEnable", "onDisable" -> null;
                case "toString" -> "AETHERIUM module aetherium:visuals";
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> proxy == (args == null ? null : args[0]);
                default -> throw new UnsupportedOperationException(method.getName());
            };
            module = Proxy.newProxyInstance(loader, new Class<?>[]{moduleApi}, handler);
            coreClientApi = Class.forName(
                    "io.aetherium.core.fabric.AetheriumFabricClient", true, loader);
            coreClientApi.getMethod("registerModule", moduleApi).invoke(null, module);
            connected = true;
            AetheriumVisualsClient.LOGGER.info("VISUALS registrado en AETHERIUM-CORE como aetherium:visuals.");
            ClientLifecycleEvents.CLIENT_STOPPING.register(client -> disconnect());
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            AetheriumVisualsClient.LOGGER.warn(
                    "No se pudo registrar VISUALS en AETHERIUM-CORE; se mantienen las funciones independientes.",
                    rootCause(failure));
            disconnect();
        }
    }

    private static Throwable rootCause(Throwable failure) {
        Throwable current = failure;
        while (current.getCause() != null) current = current.getCause();
        return current;
    }

    private static void disconnect() {
        if (!connected || module == null || coreClientApi == null) return;
        try {
            coreClientApi.getMethod("unregisterModule", moduleApi).invoke(null, module);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            AetheriumVisualsClient.LOGGER.warn("No se pudo desregistrar VISUALS de AETHERIUM-CORE.", rootCause(failure));
        } finally {
            connected = false;
            module = null;
            moduleApi = null;
            coreClientApi = null;
        }
    }
}
