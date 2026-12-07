package hospital.network;

import hospital.menu.ActionRunner.Answer;
import hospital.menu.ActionRunner.Result;
import hospital.util.Input;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.List;

/** Opens a console login session or an authenticated connection for shared records. */
public final class LoginClient {
    private LoginClient() {}

    public static Session login(String host, int port) {
        String username = Input.text("Username: ");
        String password = Input.text("Password: ");
        LoginResult result = login(host, port, username, password);
        System.out.println(result.message());
        return result.session();
    }

    public record LoginResult(Session session, String message) {}

    public static LoginResult login(String host, int port, String username, String password) {
        return connect(host, port, username, password, "LOGIN");
    }

    public static LoginResult connectShared(
            String host, int port, String username, String password) {
        return connect(host, port, username, password, ActionProtocol.SHARED_LOGIN);
    }

    private static LoginResult connect(
            String host, int port, String username, String password, String loginCommand) {
        Socket socket = new Socket();
        boolean keepOpen = false;
        try {
            socket.connect(new InetSocketAddress(host, port), 5000);
            socket.setSoTimeout(5000);
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            DataInputStream input = new DataInputStream(socket.getInputStream());
            output.writeUTF(loginCommand);
            output.writeUTF(username);
            output.writeUTF(password);
            output.flush();
            boolean success = input.readBoolean();
            String message = input.readUTF();
            String role = input.readUTF();
            if (!success) return new LoginResult(null, message);
            socket.setSoTimeout(15_000);
            keepOpen = true;
            return new LoginResult(
                    new Session(
                            socket,
                            input,
                            output,
                            username,
                            role,
                            loginCommand.equals(ActionProtocol.SHARED_LOGIN)),
                    message);
        } catch (IOException e) {
            return new LoginResult(
                    null,
                    "Could not reach login server at "
                            + host
                            + ":"
                            + port
                            + ". Start it first with: java -cp bin hospital.Main server");
        } finally {
            if (!keepOpen) {
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    public static final class Session implements AutoCloseable {
        private final Socket socket;
        private final DataInputStream input;
        private final DataOutputStream output;
        private final String username;
        private final String role;
        private final boolean shared;

        private Session(
                Socket socket,
                DataInputStream input,
                DataOutputStream output,
                String username,
                String role,
                boolean shared) {
            this.socket = socket;
            this.input = input;
            this.output = output;
            this.username = username;
            this.role = role;
            this.shared = shared;
        }

        public String username() {
            return username;
        }

        public String role() {
            return role;
        }

        public synchronized Result execute(String department, String action, List<Answer> answers) {
            if (!shared || socket.isClosed()) {
                return Result.failure("Sign in to the shared workspace to reconnect.");
            }
            ActionProtocol.Request request =
                    new ActionProtocol.Request(department, action, answers);
            if (!request.fits()) {
                return Result.failure("This form is too large. Shorten the entries and try again.");
            }
            try {
                ActionProtocol.writeRequest(output, request);
                return ActionProtocol.readResult(input);
            } catch (IOException e) {
                disconnect();
                return Result.failure(
                        "Connection lost. Sign in again and check the records before retrying.");
            }
        }

        @Override
        public synchronized void close() {
            if (socket.isClosed()) return;
            try {
                output.writeUTF("LOGOUT");
                output.flush();
            } catch (IOException ignored) {
            }
            disconnect();
        }

        private void disconnect() {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }
}
