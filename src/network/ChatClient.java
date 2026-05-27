package network;

import java.io.*;
import java.net.*;
import ui.ChatPanel; // ✅ changed from ChatFrame
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.ArrayList;

public class ChatClient {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private int currentUserId;
    private ChatPanel chatPanel;

    public static final Map<Integer, String> userCache = new ConcurrentHashMap<>();

    private ui.HomeFrame homeFrame;

    public void setChatPanel(ChatPanel chatPanel) {
        this.chatPanel = chatPanel;
    }

    public void setHomeFrame(ui.HomeFrame homeFrame) {
        this.homeFrame = homeFrame;
    }

    public ChatClient(String serverAddress, int port, int currentUserId) throws IOException {
        System.out.println("Connecting to Chat Server at " + serverAddress + ":" + port + "...");
        this.currentUserId = currentUserId;
        socket = new Socket(serverAddress, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);

        // Register the chat connection with the server
        registerUser();

        // Thread to listen for messages
        new Thread(() -> {
            try {
                String message;
                while ((message = in.readLine()) != null) {
                    // System.out.println("DEBUG: Received: " + message); // Optional debug

                    // Routing Logic
                    if (message.startsWith("FRIEND_REQUEST_") || message.startsWith("NEW_FRIEND_REQUEST")) {
                        if (homeFrame != null) {
                            homeFrame.handleServerEvent(message);
                        }
                    } else {
                        // Default to ChatPanel for chat messages
                        if (chatPanel != null) {
                            chatPanel.receiveMessage(message);
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void registerUser() {
        out.println("REGISTER_CHAT " + currentUserId);
    }

    public void sendMessage(int senderId, int receiverId, String msg) {
        out.println("SEND_MESSAGE " + senderId + " " + receiverId + " " + msg);
    }

    public void requestChatHistory(int userId, int partnerId) {
        out.println("GET_HISTORY " + userId + " " + partnerId);
    }

    // Static methods for non-chat commands
    public static model.User login(String username, String password) {
        try {
            String serverIp = utils.ConfigLoader.getServerIp();
            int port = utils.ConfigLoader.getServerPort();
            System.out.println("Connecting to Server at " + serverIp + ":" + port + " for Login...");
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(serverIp, port), 5000); // 5 sec timeout
                try (PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

                    out.println("LOGIN " + username + " " + password);
                    String response = in.readLine();
                    if (response != null && response.startsWith("LOGIN_SUCCESS")) {
                        String[] parts = response.split(" ", 4);
                        if (parts.length == 4) {
                            return new model.User(Integer.parseInt(parts[1]), parts[2], parts[3], password);
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Failed to connect to server: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public static boolean register(String username, String email, String password) {
        try {
            String serverIp = utils.ConfigLoader.getServerIp();
            int port = utils.ConfigLoader.getServerPort();
            System.out.println("Connecting to Server at " + serverIp + ":" + port + " for Registration...");
            try (Socket socket = new Socket(serverIp, port);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

                out.println("REGISTER " + username + " " + email + " " + password);
                String response = in.readLine();
                return response != null && response.equals("REGISTER_SUCCESS");
            }
        } catch (IOException e) {
            System.out.println("Failed to connect to server: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public static model.User searchUser(String username) {
        try {
            String serverIp = utils.ConfigLoader.getServerIp();
            int port = utils.ConfigLoader.getServerPort();
            System.out.println("Connecting to Server at " + serverIp + ":" + port + " for Search...");
            try (Socket socket = new Socket(serverIp, port);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

                out.println("SEARCH " + username);
                String response = in.readLine();
                System.out.println("DEBUG: Server sent for SEARCH: " + response);

                if (response != null && response.startsWith("SEARCH_SUCCESS")) {
                    String[] parts = response.split(" ", 3);
                    if (parts.length == 3) {
                        try {
                            int id = Integer.parseInt(parts[1]);
                            String foundName = parts[2];
                            userCache.put(id, foundName); // Populate cache
                            return new model.User(id, foundName, "", "");
                        } catch (NumberFormatException e) {
                            System.out.println("Error parsing user ID from server: " + parts[1]);
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    // --- New Methods for Friend Requests ---

    public static boolean sendFriendRequest(int senderId, int receiverId) {
        try {
            String serverIp = utils.ConfigLoader.getServerIp();
            int port = utils.ConfigLoader.getServerPort();
            try (Socket socket = new Socket(serverIp, port);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

                System.out.println("DEBUG: Sending SEND_REQUEST|" + senderId + "|" + receiverId);
                out.println("SEND_REQUEST|" + senderId + "|" + receiverId);
                String response = in.readLine();
                System.out.println("DEBUG: Server response for SEND_REQUEST: " + response);
                return "REQUEST_SENT".equals(response);
            }
        } catch (IOException e) {
            System.out.println("DEBUG: Connection failed for SEND_REQUEST");
            e.printStackTrace();
            return false;
        }
    }

    // Helper to generic call with ID
    private static List<model.User> fetchUsersList(String commandPrefix, int userId) {
        List<model.User> users = new ArrayList<>();
        try {
            String serverIp = utils.ConfigLoader.getServerIp();
            int port = utils.ConfigLoader.getServerPort();
            try (Socket socket = new Socket(serverIp, port);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

                out.println(commandPrefix + "|" + userId);
                String response = in.readLine();

                // Expected: RESPONSE_PREFIX|id:name,id:name... or RESPONSE_PREFIX| (empty)
                if (response != null && response.contains("|")) {
                    String[] mainParts = response.split("\\|", 2);
                    if (mainParts.length > 1 && !mainParts[1].isEmpty()) {
                        String[] userEntries = mainParts[1].split(",");
                        for (String entry : userEntries) {
                            String[] uParts = entry.split(":");
                            if (uParts.length == 2) {
                                try {
                                    int uId = Integer.parseInt(uParts[0]);
                                    String uName = uParts[1];
                                    userCache.put(uId, uName); // Populate cache
                                    users.add(new model.User(uId, uName, "", ""));
                                } catch (Exception e) {
                                }
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return users;
    }

    public static List<model.User> getPendingRequestsSafely(int userId) {
        return fetchUsersList("GET_PENDING_REQUESTS", userId);
    }

    public static List<model.User> getFriendsSafely(int userId) {
        return fetchUsersList("GET_FRIENDS", userId);
    }

    public static boolean respondToRequest(int senderId, int receiverId, boolean accept) {
        try {
            String serverIp = utils.ConfigLoader.getServerIp();
            int port = utils.ConfigLoader.getServerPort();
            try (Socket socket = new Socket(serverIp, port);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

                String cmd = accept ? "ACCEPT_REQUEST" : "REJECT_REQUEST";
                System.out.println("DEBUG: Sending " + cmd + "|" + senderId + "|" + receiverId);
                out.println(cmd + "|" + senderId + "|" + receiverId);

                String response = in.readLine();
                System.out.println("DEBUG: Server response for " + cmd + ": " + response);

                if (accept) {
                    return "REQUEST_ACCEPTED".equals(response);
                } else {
                    return "REQUEST_REJECTED".equals(response);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<model.Group> getGroupsSafely(int userId) {
        List<model.Group> groups = new ArrayList<>();
        try {
            String serverIp = utils.ConfigLoader.getServerIp();
            int port = utils.ConfigLoader.getServerPort();
            try (Socket socket = new Socket(serverIp, port);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

                out.println("GET_GROUPS|" + userId);
                String response = in.readLine();

                // Expected: GROUPS_LIST|id:name,id:name...
                if (response != null && response.startsWith("GROUPS_LIST|")) {
                    String[] mainParts = response.split("\\|", 2);
                    if (mainParts.length > 1 && !mainParts[1].isEmpty()) {
                        String[] groupEntries = mainParts[1].split(",");
                        for (String entry : groupEntries) {
                            String[] gParts = entry.split(":");
                            if (gParts.length == 2) {
                                try {
                                    int gId = Integer.parseInt(gParts[0]);
                                    String gName = gParts[1];
                                    groups.add(new model.Group(gId, gName));
                                } catch (Exception e) {
                                }
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return groups;
    }

    public void sendGroupMessage(int senderId, int groupId, String msg) {
        out.println("SEND_GROUP_MESSAGE " + senderId + " " + groupId + " " + msg);
    }

    public void requestGroupChatHistory(int userId, int groupId) {
        out.println("GET_GROUP_HISTORY " + userId + " " + groupId);
    }

    public static boolean createGroup(String groupName, int creatorId, List<Integer> memberIds) {
        try {
            String serverIp = utils.ConfigLoader.getServerIp();
            int port = utils.ConfigLoader.getServerPort();
            try (Socket socket = new Socket(serverIp, port);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

                StringBuilder sb = new StringBuilder();
                if (memberIds != null && !memberIds.isEmpty()) {
                    for (int i = 0; i < memberIds.size(); i++) {
                        sb.append(memberIds.get(i));
                        if (i < memberIds.size() - 1)
                            sb.append(",");
                    }
                }

                String membersStr = sb.toString();
                // Command: CREATE_GROUP|groupName|creatorId[|memberIds]
                String cmd = "CREATE_GROUP|" + groupName + "|" + creatorId;
                if (!membersStr.isEmpty()) {
                    cmd += "|" + membersStr;
                }

                System.out.println("DEBUG: Sending: " + cmd);
                out.println(cmd);

                String response = in.readLine();
                System.out.println("DEBUG: Response: " + response);
                return "CREATE_GROUP_SUCCESS".equals(response);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
