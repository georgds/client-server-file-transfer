# Client-Server File Transfer

Java TCP client and multi-threaded server that download DASH video segments (`.m4s`) in batches from two servers and time each one. Built for the "Wireless Networks & Mobile Communications" university course.

## How it works

- `MasterServer` listens on a port (default `5000`) and starts one thread per connection (`ActionsForMaster`).
- The client sends a comma-separated list of file names, e.g. `s001.m4s,s002.m4s`.
- For each name the server replies with `FILE:<name>`, the file length, and the raw bytes, or `ERROR:<name>` if the file doesn't exist. The reply ends with `END`.
- `Client` requests the 160 segments (`s001.m4s` to `s160.m4s`), alternating batches between server A (port `5000`) and server B (port `5001`), and prints the time spent on each server and in total.

## Build

Requires JDK 11 or newer.

```bash
javac -d out src/main/java/org/networks/*.java
```

## Run

Run everything from the repository root so the `resources/` folder is found.

Start the two servers (on the same or different machines):

```bash
# server A
java -cp out org.networks.MasterServer 5000 resources

# server B
java -cp out org.networks.MasterServer 5001 resources
```

Then run the client:

```bash
java -cp out org.networks.Client <filesFromA> <filesFromB> <serverA_ip> <serverB_ip>

# example: 10 segments per request to A, 5 per request to B, both on localhost
java -cp out org.networks.Client 10 5 127.0.0.1 127.0.0.1
```

Downloaded segments are saved to `clientFiles/`.

## Project layout

```
src/main/java/org/networks/
  MasterServer.java       accepts connections
  ActionsForMaster.java   serves requested files (one thread per client)
  Client.java             requests and times downloads
resources/                the .m4s segments served by the servers
```
