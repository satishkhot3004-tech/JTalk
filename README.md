# Java Client-Server Chat Application

## 1. Project Name
**Java Client-Server Chat Application**

## 2. Project Description
This project is a simple real-time chat application developed using Java Socket Programming and Java Swing.

It allows two users, Client and Server, to communicate with each other by sending and receiving text messages.

The application uses socket programming to establish a connection between Client and Server. It provides a graphical user interface (GUI) for easy communication.

## 3. Technologies Used
- **Programming Language:** Java
- **GUI:** Java Swing
- **Networking:** Socket Programming
- **Multithreading:** Java Threads
- **Input Stream:** BufferedReader
- **Output Stream:** PrintWriter
- **IDE:** VS Code

## 4. Features
- User-friendly graphical interface.
- Real-time message communication.
- Client and Server communication.
- Send messages using the Send button.
- Send messages by pressing the Enter key.
- Display sent and received messages.
- Connection status indicator.
- Automatic scrolling to the latest message.
- Exit option to terminate the chat.
- Separate threads for background communication.

## 5. Project Files

The project contains two Java files:

**1. Server.java**
- Creates the server using ServerSocket.
- Waits for client connections.
- Accepts client requests.
- Sends and receives messages.
- Manages client disconnection.

**2. Client.java**
- Connects to the server using Socket.
- Sends messages to the server.
- Receives messages from the server.
- Displays messages in the GUI.
- Manages connection status.

## 6. How to Run the Project

**Step 1: Open the Project**

Open the project folder in VS Code.

**Step 2: Compile Server.java**

Open the first terminal and execute:

```bash
javac Server.java
```

**Step 3: Run Server.java**

```bash
java Server
```

**Step 4: Compile Client.java**

Open a second terminal and execute:

```bash
javac Client.java
```

**Step 5: Run Client.java**

```bash
java Client
```

**Step 6: Start Chatting**

- First, start the Server application.
- Then, start the Client application.
- Both applications will establish a connection.
- Now, send and receive messages.

## 7. Connection Details

- IP Address: 127.0.0.1
- Port Number: 7777
- Protocol: TCP
- Connection Type: Localhost

## 8. Working of the Project

1. The Server starts and waits for a client connection.
2. The Client connects to the Server.
3. The Server accepts the client connection.
4. Both applications establish communication.
5. The Client can send messages to the Server.
6. The Server can send messages to the Client.
7. Messages are displayed in their respective chat windows.
8. The user can type "exit" to terminate the chat.
9. The socket connection is closed.

## 9. Concepts Used

- Java Socket Programming
- Client-Server Architecture
- Java Swing
- Multithreading
- Input and Output Streams
- Exception Handling
- Event Handling
- TCP Communication

## 10. Conclusion

This project demonstrates communication between two applications using Java Socket Programming.

It helps understand Client-Server Architecture, networking concepts, multithreading and GUI development in Java. It provides a simple and effective way to exchange messages between two users.
