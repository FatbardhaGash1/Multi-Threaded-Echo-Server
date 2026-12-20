# Multi-Threaded Echo Server

A Java-based Echo Server project that demonstrates the difference between single-threaded and multi-threaded client communication. The project uses Java sockets, `Runnable`, and `ExecutorService` to handle client connections and includes automated testing and performance benchmarking.

## Project Information

- **University:** University of Prishtina
- **Faculty:** Faculty of Electrical and Computer Engineering
- **Course:** Operating Systems
- **Chapter:** Chapter 4 – Threads & Concurrency
- **Exercise:** 4.29
- **Direction:** IKS
- **Group:** 7

### Group Members
- Fatbardha Gashi
- Jona Elezi
- Jona Mehmeti

---

## 1. Project Description

The purpose of this project is to implement and compare two types of Echo Servers:

- **Single-Threaded Echo Server:** Handles one client at a time. Other clients must wait until the current client finishes communication.
- **Multi-Threaded Echo Server:** Handles multiple clients concurrently using a fixed thread pool implemented with Java's `ExecutorService`.

An Echo Server receives messages from clients and sends the same messages back to them.

The project demonstrates how multithreading improves server responsiveness and performance when multiple clients connect simultaneously.

## 2. Technologies Used

- **Java** – Programming language.
- **Java Sockets** – Communication between clients and servers.
- **Runnable** – Defines client-handling tasks.
- **ExecutorService** – Manages a fixed pool of worker threads.
- **Visual Studio Code** – Development environment.
- **Windows** – Operating system used for development and testing.

## 3. Project Structure

```text
MultiThreadedEchoServer/
│
├── src/
│   ├── ClientHandler.java
│   ├── EchoClient.java
│   ├── MultiThreadedEchoServer.java
│   ├── PerformanceTest.java
│   ├── ServerTest.java
│   └── SingleThreadedEchoServer.java
│
├── out/ 
│
├── results/
│   └── performance_results.csv
│
├── .gitignore
└── README.md
```

## 4. Implementation

### SingleThreadedEchoServer

The single-threaded server listens on port **5002** and handles clients sequentially. It processes one client before accepting the next client's communication.

### MultiThreadedEchoServer

The multi-threaded server listens on port **5003** and uses `ExecutorService` with a fixed thread pool of **20 worker threads**. Each accepted client is submitted to the thread pool, allowing multiple clients to be handled concurrently.

### ClientHandler

The `ClientHandler` class implements the `Runnable` interface. It handles communication with an individual client by reading incoming messages and sending the same messages back. The communication ends when the client sends `/quit`.

### EchoClient

The `EchoClient` class connects to a server using its host and port. It allows the user to enter messages through the keyboard and displays the server's responses.

### ServerTest

The `ServerTest` class performs automated tests to verify that both servers correctly echo messages. It also tests multiple concurrent clients against the multi-threaded server.

### PerformanceTest

The `PerformanceTest` class compares the performance of the single-threaded and multi-threaded servers. It measures:

- Total execution time.
- Average message-response latency.
- Number of messages processed per second.

The results are saved in `results/performance_results.csv`.

## 5. How to Compile and Run

### Requirements

- Java Development Kit (JDK) installed.
- Visual Studio Code or another Java-compatible IDE.
- Terminal or Command Prompt.

### Step 1: Compile the Project

Open a terminal in the project's root directory and execute:

```bash
mkdir out
javac -d out src/*.java
```

On Windows PowerShell, if the `out` directory already exists, you can compile directly using:

```powershell
javac -d out src\*.java
```

### Step 2: Start the Single-Threaded Server

Open a terminal and run:

```bash
java -cp out SingleThreadedEchoServer 5002
```

### Step 3: Start the Multi-Threaded Server

Open another terminal and run:

```bash
java -cp out MultiThreadedEchoServer 5003 20
```

The second argument specifies the number of worker threads.

### Step 4: Run the Client

Open another terminal and connect to the multi-threaded server:

```bash
java -cp out EchoClient localhost 5003
```

To connect to the single-threaded server, use:

```bash
java -cp out EchoClient localhost 5002
```

Enter a message and the server will return the same message. Type `/quit` to close the client connection.

## 6. Testing

To run