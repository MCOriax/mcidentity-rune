package io.github.mcoriax.mcidentityrune.tools;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Exposes a {@link PluginTool} to MCAgents as an {@code AITool}.
 *
 * <p>This plugin does not compile against MCAgents. Instead the adapter builds a
 * {@link Proxy} implementing the {@code AITool} interface loaded from the
 * MCAgents plugin's own classloader, and forwards each call to the plugin tool.
 * The {@code AIAccount} argument of {@code execute} is read reflectively, through
 * its {@code accountType()} and {@code accountUuid()} record accessors, into a
 * {@link ToolCaller}.</p>
 *
 * <p>A tool that throws, returns null, or completes exceptionally answers the AI
 * with an error string rather than failing the MCAgents request.</p>
 */
public final class MCAgentsToolAdapter {

    /**
     * The fully qualified name of the MCAgents tool interface.
     */
    public static final String AI_TOOL_CLASS = "io.github.mcpaimon.mcagents.tools.AITool";

    private MCAgentsToolAdapter() {
    }

    /**
     * Builds an {@code AITool} proxy from the MCAgents classloader.
     *
     * @param mcAgentsLoader The MCAgents plugin's classloader.
     * @param tool           The tool to expose.
     * @return An object implementing {@code AITool}.
     * @throws ClassNotFoundException When the loader has no {@code AITool}.
     */
    public static Object adapt(ClassLoader mcAgentsLoader, PluginTool tool) throws ClassNotFoundException {
        return adapt(Class.forName(AI_TOOL_CLASS, false, mcAgentsLoader), tool);
    }

    /**
     * Builds a proxy implementing the given tool interface.
     *
     * @param aiToolInterface The {@code AITool} interface, or a test stand-in of the same shape.
     * @param tool            The tool to expose.
     * @return An object implementing {@code aiToolInterface}.
     * @throws IllegalArgumentException When {@code aiToolInterface} is not an interface.
     */
    public static Object adapt(Class<?> aiToolInterface, PluginTool tool) {
        Objects.requireNonNull(aiToolInterface, "aiToolInterface");
        Objects.requireNonNull(tool, "tool");
        if (!aiToolInterface.isInterface()) {
            throw new IllegalArgumentException(aiToolInterface.getName() + " is not an interface");
        }
        return Proxy.newProxyInstance(aiToolInterface.getClassLoader(),
                new Class<?>[]{aiToolInterface}, new Handler(tool));
    }

    /**
     * Reads the caller off an MCAgents {@code AIAccount}.
     *
     * <p>Any field that cannot be read becomes null, which the tools treat as
     * "not a player" and refuse.</p>
     *
     * @param account The account object MCAgents passed, possibly null.
     * @return The caller.
     */
    public static ToolCaller toCaller(Object account) {
        return new ToolCaller(readString(account, "accountType"), readString(account, "accountUuid"));
    }

    /**
     * Invokes a public no-argument accessor and returns its value as a string.
     * @param target   The object to read, possibly null.
     * @param accessor The accessor name.
     * @return The value, or null when it cannot be read.
     */
    private static String readString(Object target, String accessor) {
        if (target == null) {
            return null;
        }
        try {
            Object value = target.getClass().getMethod(accessor).invoke(target);
            return value == null ? null : value.toString();
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    /**
     * Forwards {@code AITool} calls to a {@link PluginTool}.
     */
    private static final class Handler implements InvocationHandler {

        private final PluginTool tool;

        private Handler(PluginTool tool) {
            this.tool = tool;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            int arity = method.getParameterCount();
            switch (method.getName()) {
                case "getName":
                    if (arity == 0) return tool.getName();
                    break;
                case "getDescription":
                    if (arity == 0) return tool.getDescription();
                    break;
                case "getParametersJsonSchema":
                    if (arity == 0) return tool.getParametersJsonSchema();
                    break;
                case "getPermission":
                    if (arity == 0) return tool.getPermission();
                    break;
                case "getCategories":
                    if (arity == 0) return List.copyOf(tool.getCategories());
                    break;
                case "execute":
                    if (arity == 2) return execute(args[0], args[1]);
                    break;
                case "equals":
                    if (arity == 1) return proxy == args[0];
                    break;
                case "hashCode":
                    if (arity == 0) return System.identityHashCode(proxy);
                    break;
                case "toString":
                    if (arity == 0) return "MCIdentityRune AITool[" + tool.getName() + "]";
                    break;
                default:
                    break;
            }
            if (method.isDefault()) {
                return InvocationHandler.invokeDefault(proxy, method, args);
            }
            throw new UnsupportedOperationException(method.toString());
        }

        /**
         * Runs the tool, turning every failure into an error string for the AI.
         * @param arguments The arguments map MCAgents passed.
         * @param account   The {@code AIAccount} MCAgents passed.
         * @return A future containing the tool's answer.
         */
        @SuppressWarnings("unchecked")
        private CompletableFuture<String> execute(Object arguments, Object account) {
            Map<String, Object> args = arguments instanceof Map<?, ?> map
                    ? (Map<String, Object>) map : Map.of();
            String failure = "Error: " + tool.getName() + " failed. Please try again later.";
            try {
                CompletableFuture<String> result = tool.execute(args, toCaller(account));
                if (result == null) {
                    return CompletableFuture.completedFuture(failure);
                }
                return result.handle((value, error) -> error != null || value == null ? failure : value);
            } catch (RuntimeException e) {
                return CompletableFuture.completedFuture(failure);
            }
        }
    }
}
