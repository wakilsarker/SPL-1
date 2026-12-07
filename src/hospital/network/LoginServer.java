package hospital.network;

import hospital.auth.AuthService;
import hospital.auth.UserAccount;
import hospital.menu.ActionRunner;
import hospital.menu.ActionRunner.Result;
import hospital.menu.HospitalActions;
import hospital.menu.HospitalActions.Department;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Hosts signed-in clients and the shared CSV workspace. */
public final class LoginServer {
    public static final int DEFAULT_PORT = 5050;
    private final AuthService auth = new AuthService();
    private final Set<String> activeUsers = new HashSet<>();
    private final List<Department> departments = HospitalActions.departments();
    private final Object workspaceLock = new Object();

    private LoginServer() {}

    public static void start(int port) {
        new LoginServer().serve(port);
    }

    private void serve(int port) {
        auth.seedDefaultAccounts();
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println(
                    "CarePlus login server is listening on port " + server.getLocalPort() + ".");
            System.out.println(
                    "Demo accounts: admin/admin123, doctor/doctor123, reception/reception123");
            while (true) {
                Socket client = server.accept();
                Thread handler = new Thread(() -> handle(client), "careplus-login-client");
                handler.start();
            }
        } catch (IOException e) {
            System.out.println("Could not start login server: " + e.getMessage());
        }
    }

    private void handle(Socket socket) {
        String activeUsername = null;
        try (Socket client = socket;
                DataInputStream input = new DataInputStream(client.getInputStream());
                DataOutputStream output = new DataOutputStream(client.getOutputStream())) {
            client.setSoTimeout(10_000);
            String loginCommand = input.readUTF();
            boolean shared = ActionProtocol.SHARED_LOGIN.equals(loginCommand);
            if (!shared && !"LOGIN".equals(loginCommand)) return;
            String username = input.readUTF().trim();
            String password = input.readUTF();
            UserAccount account = auth.authenticate(username, password);
            if (account == null) {
                reply(output, false, "Invalid username or password.", "");
                return;
            }
            String usernameKey = account.username().toLowerCase(Locale.ROOT);
            synchronized (activeUsers) {
                if (activeUsers.contains(usernameKey)) {
                    reply(output, false, "This account is already logged in.", "");
                    return;
                }
                activeUsers.add(usernameKey);
                activeUsername = usernameKey;
            }
            reply(output, true, "Login successful.", account.role());
            client.setSoTimeout(0);
            System.out.println(
                    account.username() + " logged in from " + client.getRemoteSocketAddress());
            while (true) {
                String command = input.readUTF();
                if ("LOGOUT".equals(command)) break;
                if (!shared || !ActionProtocol.RUN_ACTION.equals(command)) break;
                ActionProtocol.Request request = ActionProtocol.readRequest(input);
                Result result = execute(request);
                ActionProtocol.writeResult(output, result);
            }
        } catch (IOException ignored) {
            // A closed terminal ends its session; cleanup occurs below.
        } finally {
            if (activeUsername != null) {
                synchronized (activeUsers) {
                    activeUsers.remove(activeUsername);
                }
                System.out.println(activeUsername + " logged out.");
            }
        }
    }

    private Result execute(ActionProtocol.Request request) {
        for (Department department : departments) {
            if (!department.name().equals(request.department())) continue;
            for (var action : department.actions()) {
                if (!action.name().equals(request.action())) continue;
                // Keep each complete operation together, including any ID allocation or update.
                synchronized (workspaceLock) {
                    try {
                        return ActionRunner.run(action, request.answers());
                    } catch (RuntimeException e) {
                        System.err.println(
                                "Could not run "
                                        + action.name()
                                        + ": "
                                        + e.getClass().getSimpleName());
                        return Result.failure(
                                "The server could not finish this operation. Check the records"
                                    + " before retrying.");
                    }
                }
            }
        }
        return Result.failure(
                "This action is unavailable on the server. Use the same CarePlus version on both"
                    + " computers.");
    }

    private void reply(DataOutputStream output, boolean success, String message, String role)
            throws IOException {
        output.writeBoolean(success);
        output.writeUTF(message);
        output.writeUTF(role);
        output.flush();
    }
}
