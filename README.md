# LibSockets

A Java library for managing socket connections.

## Maven Dependency

Include the library in your project by adding the following dependency to your pom.xml

```
<dependency>
	<groupId>com.mclarkdev.tools</groupId>
	<artifactId>libsockets</artifactId>
	<version>1.7.1-SNAPSHOT</version>
</dependency>
```

## Line protocol

Pass the socket first and the callback second to LibSocketConnection. Each write adds one newline. Send UTF-8 payloads without a trailing newline. The reader reports a clean peer close to onDisconnect with an EOFException.

# License

Open source & free for all. ❤
